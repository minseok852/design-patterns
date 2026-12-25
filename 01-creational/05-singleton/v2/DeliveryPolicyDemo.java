package singleton.v2;

/**
 * [싱글턴 패턴 - v2: 네 페이지가 배송비 정책 객체 하나를 공유하는 방식]
 *
 * 전체 처리 순서
 * 1) DeliveryPolicy 클래스가 처음 초기화될 때 공유할 정책 객체를 하나 생성
 * 2) 각 페이지에서 getInstance()를 호출해 같은 객체를 받아 사용
 * 3) 관리자와 장바구니가 같은 객체를 가리키는지 확인하고 이벤트 전 배송비 계산
 * 4) 관리자가 기준을 3만원으로 바꾼 뒤 같은 주문의 배송비를 다시 계산
 *
 * ---------------------------------------------------------------------
 * [크리스마스 무료 배송 이벤트를 적용하는 방법]
 *   1단계. main()에서 관리자가 공유 중인 정책의 기준을 5만원에서 3만원으로 변경
 *   2단계. 다른 페이지에서 이미 받아 둔 객체로 배송비를 다시 계산
 *
 * ※ getInstance()를 네 번 호출하면 객체도 네 개 생길까요?
 *   아래에서 new DeliveryPolicy()가 실행되는 곳과 return INSTANCE가 실행되는 곳을
 *   구분해서 보세요. 네 변수 모두 같은 정책 객체를 가리킵니다.
 * ---------------------------------------------------------------------
 *
 * [싱글턴 구현에 사용한 자바 키워드]
 *   - private 생성자 : 외부에서 new DeliveryPolicy()로 직접 생성하는 것을 제한
 *   - static         : 클래스에 속함. 객체를 먼저 만들지 않고도 클래스 이름으로 메서드 호출 가능
 *   - final 필드     : 한 번 저장한 값을 다른 값으로 다시 대입할 수 없음
 */
public class DeliveryPolicyDemo {
    public static void main(String[] args) {
        int orderAmount = 40_000; // 숫자 사이의 밑줄은 자릿수를 읽기 쉽게 해 줍니다.

        // 네 페이지가 같은 정책 객체를 받아 둡니다.
        DeliveryPolicy detailPolicy = DeliveryPolicy.getInstance();
        DeliveryPolicy cartPolicy = DeliveryPolicy.getInstance();
        DeliveryPolicy checkoutPolicy = DeliveryPolicy.getInstance();
        DeliveryPolicy adminPolicy = DeliveryPolicy.getInstance();

        // v1에서 false였던 결과가 여기서는 true로 나옵니다.
        System.out.println("관리자와 장바구니가 같은 정책 객체인가? " + (adminPolicy == cartPolicy));
        System.out.println("주문 금액 | " + orderAmount + "원");
        System.out.println("[이벤트 전]");
        printFee("주문·결제", checkoutPolicy, orderAmount);

        // [이벤트 적용 1단계] 관리자 페이지에서 한 번만 변경합니다.
        adminPolicy.changeThreshold(30_000);

        // [이벤트 적용 2단계] 각 페이지가 처음에 받아 둔 정책으로 다시 계산합니다.
        System.out.println("[이벤트 후]");
        printFee("관리자", adminPolicy, orderAmount);
        printFee("상품 상세", detailPolicy, orderAmount);
        printFee("장바구니", cartPolicy, orderAmount);
        printFee("주문·결제", checkoutPolicy, orderAmount);
    }

    // 페이지별로 현재 무료 배송 기준과 이번 주문의 배송비를 나란히 출력
    private static void printFee(String page, DeliveryPolicy policy, int orderAmount) {
        System.out.println(page + " | 무료 배송 기준 " + policy.getThreshold()
                + "원 | 배송비 " + policy.calculateFee(orderAmount) + "원");
    }
}

// 무료 배송 기준을 보관하고 주문 금액에 따라 배송비를 계산하는 클래스
class DeliveryPolicy {
    // [싱글턴 1단계] 클래스 초기화 시 한 번만 실행합니다.
    // final은 INSTANCE가 다른 객체를 가리키지 못하게 합니다. 객체 안의 기준 금액은 바꿀 수 있습니다.
    private static final DeliveryPolicy INSTANCE = new DeliveryPolicy();

    private int threshold = 50_000;

    // [싱글턴 2단계] 생성자를 private으로 두어 클래스 안에서만 객체를 만들 수 있게 합니다.
    private DeliveryPolicy() {
    }

    // [싱글턴 3단계] 요청할 때마다 위에서 만들어 둔 객체를 그대로 돌려줍니다.
    public static DeliveryPolicy getInstance() {
        return INSTANCE;
    }

    int getThreshold() {
        return threshold;
    }

    // 관리자가 공유 객체의 값을 바꾸면 다른 페이지도 다음 조회부터 새 기준을 사용합니다.
    void changeThreshold(int newThreshold) {
        if (newThreshold < 0) {
            throw new IllegalArgumentException("무료 배송 기준은 0원 이상이어야 합니다.");
        }
        threshold = newThreshold;
    }

    // 주문 금액이 기준과 같거나 크면 무료, 기준보다 작으면 기본 배송비 3천원
    int calculateFee(int orderAmount) {
        if (orderAmount >= threshold) {
            return 0;
        }
        return 3_000;
    }
}
