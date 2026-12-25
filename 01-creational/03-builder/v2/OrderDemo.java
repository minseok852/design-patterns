package builder.v2;

/**
 * [빌더 패턴 - v2: 필수 정보로 주문서 작성을 시작하고 필요한 옵션만 선택하는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 상품명, 수량, 배송지를 넘겨 Order.Builder 객체 생성
 * 2) giftWrap()으로 선물 포장 선택 → expressDelivery()로 빠른 배송 선택
 * 3) build()가 입력값을 확인한 뒤 new Order(this)로 주문 객체 생성
 * 4) 완성된 주문의 printSummary()를 호출해 주문 내용 출력
 *
 * ---------------------------------------------------------------------
 * [아이폰 주문에 선물 메시지와 적립금 사용을 추가하는 방법]
 *   1단계. main()에서 .build() 앞에 .giftMessage("생일 축하해") 추가
 *   2단계. 그 다음 줄에 .usePoints(5000) 추가
 *
 * ※ v1에서는 메시지가 5번째, 적립금이 7번째라는 걸 확인해야 했습니다.
 *   v2에서는 옵션 이름으로 선택합니다. 두 메서드의 호출 순서를 바꿔도 결과는 같습니다.
 * ---------------------------------------------------------------------
 *
 * [v2에서 새로 알아두면 좋은 표현] (private, final, this는 v1 참고)
 *   - static class Builder : Order 객체를 만들기 전에 먼저 사용할 수 있는 중첩 클래스
 *   - return this          : 지금 옵션을 설정한 빌더 자신을 돌려줌
 *   - 메서드 체이닝         : 돌려받은 빌더에 점(.)을 찍어 다음 메서드를 이어서 호출하는 방식
 *   - build()              : 작성한 내용을 확인하고 완성된 Order를 돌려주는 메서드
 */
public class OrderDemo {
    public static void main(String[] args) {
        // 1) 여기서 만드는 Order.Builder는 작성 중인 주문서입니다.
        Order order = new Order.Builder("아이폰", 1, "서울시 강남구")
                .giftWrap()          // 2) 선물 포장 선택
                .expressDelivery()   //    같은 빌더에 빠른 배송도 선택
                // [선물 메시지와 적립금 추가 1단계] .giftMessage("생일 축하해")
                // [선물 메시지와 적립금 추가 2단계] .usePoints(5000)
                .build();            // 3) 완성된 Order를 받아 왼쪽의 order에 저장
        // 4) 완성된 주문 내용 출력
        order.printSummary();
    }
}

// 완성된 주문을 보관하는 클래스. 아래 Builder에는 작성 중인 값을 따로 보관합니다.
class Order {
    private final String product;
    private final int quantity;
    private final String address;
    private final boolean giftWrap;
    private final String giftMessage;
    private final String coupon;
    private final int points;
    private final String deliveryNote;
    private final boolean expressDelivery;
    private final boolean safeNumber;

    // private 생성자이므로 main()에서 직접 호출할 수 없습니다. 아래 build()에서 호출합니다.
    // 빌더의 현재 값을 복사하므로 나중에 빌더의 옵션을 변경해도 이미 만든 주문은 그대로입니다.
    private Order(Builder builder) {
        product = builder.product;
        quantity = builder.quantity;
        address = builder.address;
        giftWrap = builder.giftWrap;
        giftMessage = builder.giftMessage;
        coupon = builder.coupon;
        points = builder.points;
        deliveryNote = builder.deliveryNote;
        expressDelivery = builder.expressDelivery;
        safeNumber = builder.safeNumber;
    }

    // static 덕분에 완성된 Order가 없어도 new Order.Builder(...)로 시작할 수 있습니다.
    static class Builder {
        private final String product;
        private final int quantity;
        private final String address;

        // 선택 옵션을 생략하면 필드의 기본값이 유지됩니다.
        // 예) 안심 번호는 false(미사용), 쿠폰은 null(없음), 사용 적립금은 0원
        private boolean giftWrap;
        private String giftMessage;
        private String coupon;
        private int points;
        private String deliveryNote;
        private boolean expressDelivery;
        private boolean safeNumber;

        // [1단계] 빌더를 만들 때 반드시 전달해야 하는 정보 3개
        Builder(String product, int quantity, String address) {
            this.product = product;
            this.quantity = quantity;
            this.address = address;
        }

        // [2단계] giftWrap() 앞의 Builder는 이 메서드가 돌려주는 값의 타입입니다.
        Builder giftWrap() {
            giftWrap = true;
            // 선물 포장을 선택한 빌더를 그대로 돌려주므로 이어서 .expressDelivery()를 호출할 수 있습니다.
            return this;
        }

        // [선물 메시지 추가] .giftMessage("생일 축하해")로 넘긴 문구를 빌더에 저장
        Builder giftMessage(String message) {
            giftMessage = message;
            return this;
        }

        Builder coupon(String code) {
            coupon = code;
            return this;
        }

        // [적립금 추가] .usePoints(5000)을 호출하면 5000을 저장하고, 금액 확인은 build()에서 합니다.
        Builder usePoints(int amount) {
            points = amount;
            return this;
        }

        Builder deliveryNote(String note) {
            deliveryNote = note;
            return this;
        }

        Builder expressDelivery() {
            expressDelivery = true;
            return this;
        }

        Builder safeNumber() {
            safeNumber = true;
            return this;
        }

        // [3단계] build() 앞의 Order는 이 메서드가 돌려주는 완성된 주문의 타입입니다.
        // v1의 생성자에서 하던 입력값 검사를 여기서 합니다. 예) 수량이 0개면 주문 생성 중단
        Order build() {
            if (product == null || product.isBlank()) {
                throw new IllegalArgumentException("상품명이 필요합니다.");
            }
            if (quantity < 1) {
                throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
            }
            if (address == null || address.isBlank()) {
                throw new IllegalArgumentException("배송지가 필요합니다.");
            }
            if (points < 0) {
                throw new IllegalArgumentException("사용할 적립금은 0원 이상이어야 합니다.");
            }

            // 여기서 this는 지금까지 옵션을 모아 둔 Builder 객체입니다.
            // 위의 private Order(Builder builder) 생성자에 이 빌더를 넘겨 새 주문을 돌려줍니다.
            return new Order(this);
        }
    }

    // [4단계] v1과 같은 형식으로 출력합니다. 두 버전에서 선택한 옵션을 비교해 보세요.
    void printSummary() {
        System.out.println("상품 | " + product + " " + quantity + "개");
        System.out.println("배송지 | " + address);
        System.out.println("선물 포장 | " + (giftWrap ? "사용" : "미사용"));
        System.out.println("선물 메시지 | " + orNone(giftMessage));
        System.out.println("할인 쿠폰 | " + orNone(coupon));
        System.out.println("적립금 | " + points + "원");
        System.out.println("배송 요청사항 | " + orNone(deliveryNote));
        System.out.println("빠른 배송 | " + (expressDelivery ? "사용" : "미사용"));
        System.out.println("안심 번호 | " + (safeNumber ? "사용" : "미사용"));
    }

    private String orNone(String value) {
        return value == null || value.isBlank() ? "없음" : value;
    }
}
