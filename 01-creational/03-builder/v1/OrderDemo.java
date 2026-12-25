package builder.v1;

/**
 * [빌더 패턴 - v1: 주문에 필요한 값 10개를 생성자에 순서대로 넘기는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 필수 정보 3개와 선택 옵션 7개를 순서대로 전달
 * 2) Order 생성자에서 상품명, 수량, 배송지, 사용 적립금 확인
 * 3) 확인한 값을 주문 객체에 저장한 뒤 printSummary()로 주문 내용 출력
 *
 * ---------------------------------------------------------------------
 * [아이폰 주문에 선물 메시지와 적립금 사용을 추가하는 방법]
 *   1단계. 아래 Order 생성자에서 giftMessage와 points가 몇 번째인지 확인
 *   2단계. main()의 new Order(...)에서 5번째 null을 "생일 축하해"로,
 *          7번째 0을 5000으로 변경
 *
 * ※ 마지막 두 값인 true, false를 반대로 넣으면 어떻게 될까요?
 *   빠른 배송은 꺼지고 안심 번호가 켜집니다. 둘 다 boolean 타입이라 컴파일은 됩니다.
 *   v2에서는 원하는 옵션을 이름으로 선택하는 방법을 살펴봅니다.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 키워드]
 *   - 생성자  : new Order(...)로 주문을 만들 때 호출되는 코드
 *   - private : 여기서는 Order 밖에서 주문의 필드에 직접 접근할 수 없도록 하는 키워드
 *   - final   : 한 번 값을 넣은 필드에 다른 값을 다시 대입할 수 없도록 하는 키워드
 *   - this    : 현재 객체 자신을 가리킴 (아래 this.product 참고)
 */
public class OrderDemo {
    public static void main(String[] args) {
        // 아이폰 한 대를 선물 포장하고 빠른 배송으로 받습니다.
        // [선물 메시지와 적립금 추가 2단계] 아래 두 번째 줄의 첫 번째 null과 0을 바꿔 보세요.
        // true(선물 포장), null(메시지), null(쿠폰), 0(적립금), null(배송 요청), true(빠른 배송), false(안심 번호)
        Order order = new Order("아이폰", 1, "서울시 강남구",
                true, null, null, 0, null, true, false);
        order.printSummary();
    }
}

// 주문 한 건의 정보를 저장하는 클래스
class Order {
    // 필수 정보 3개 (상품명, 수량, 배송지)
    private final String product;
    private final int quantity;
    private final String address;
    // 선택 옵션 7개
    private final boolean giftWrap;
    private final String giftMessage;
    private final String coupon;
    private final int points;
    private final String deliveryNote;
    private final boolean expressDelivery;
    private final boolean safeNumber;

    // [선물 메시지와 적립금 추가 1단계] product부터 세면 giftMessage는 5번째, points는 7번째
    // 선택하지 않은 옵션도 자리를 채워야 뒤에 오는 값이 제자리에 들어갑니다.
    Order(String product, int quantity, String address,
          boolean giftWrap, String giftMessage, String coupon, int points,
          String deliveryNote, boolean expressDelivery, boolean safeNumber) {
        // 1) 입력값 확인. 잘못된 값이 들어오면 예외를 던져 주문 생성을 중단합니다.
        // null은 값이 없는 경우, isBlank()는 빈 문자열이거나 공백만 있는 경우입니다.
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

        // 2) 왼쪽 this.product는 주문 객체의 필드, 오른쪽 product는 생성자로 전달받은 상품명
        // 이번 주문에서는 "아이폰"을 주문 객체의 product에 저장합니다.
        this.product = product;
        this.quantity = quantity;
        this.address = address;
        this.giftWrap = giftWrap;
        this.giftMessage = giftMessage;
        this.coupon = coupon;
        this.points = points;
        this.deliveryNote = deliveryNote;
        this.expressDelivery = expressDelivery;
        this.safeNumber = safeNumber;
    }

    // 3) 주문 내용 출력. 예를 들어 giftWrap이 true면 "사용", false면 "미사용"을 출력합니다.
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

    // 선물 메시지, 쿠폰, 배송 요청사항을 입력하지 않았을 때 화면에 "없음"으로 표시
    private String orNone(String value) {
        return value == null || value.isBlank() ? "없음" : value;
    }
}
