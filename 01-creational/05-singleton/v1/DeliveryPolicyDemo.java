package singleton.v1;

/**
 * [싱글턴 패턴 - v1: 페이지마다 배송비 정책 객체를 직접 생성하는 방식]
 *
 * 전체 처리 순서
 * 1) 상품 상세, 장바구니, 주문·결제, 관리자 페이지에서 사용할 정책 객체를 각각 생성
 * 2) 관리자와 장바구니가 같은 객체를 사용하는지 == 로 확인
 * 3) 4만원 주문의 배송비를 확인한 뒤 관리자 페이지에서 무료 배송 기준을 변경
 * 4) 같은 주문의 배송비를 각 페이지에서 다시 계산
 *
 * ---------------------------------------------------------------------
 * [크리스마스 무료 배송 이벤트를 적용하는 방법]
 *   1단계. main()에서 관리자가 무료 배송 기준을 5만원에서 3만원으로 변경
 *   2단계. 변경 후 각 페이지의 기준 금액과 배송비를 비교
 *
 * ※ 관리자는 분명히 3만원으로 바꿨는데 왜 결제할 때 3천원이 나올까요?
 *   new DeliveryPolicy()를 실행할 때마다 별도의 객체가 생깁니다.
 *   아래 adminPolicy가 바꾼 값이 어느 객체에 저장되는지 살펴보세요.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - new    : 생성자를 호출해 새 객체를 만듦
 *   - 참조   : 객체를 가리키는 값. 여기서는 각 페이지의 변수가 자기 정책 객체를 가리킴
 *   - ==     : 두 변수가 같은 객체를 가리키는지 확인할 때 사용 (프로토타입 예제 참고)
 */
public class DeliveryPolicyDemo {
    public static void main(String[] args) {
        int orderAmount = 40_000; // 숫자 사이의 밑줄은 자릿수를 읽기 쉽게 해 줍니다.

        // 각 페이지에서 새 정책을 만듭니다. 처음에는 모두 5만원 이상 무료 배송입니다.
        DeliveryPolicy detailPolicy = new DeliveryPolicy();
        DeliveryPolicy cartPolicy = new DeliveryPolicy();
        DeliveryPolicy checkoutPolicy = new DeliveryPolicy();
        DeliveryPolicy adminPolicy = new DeliveryPolicy();

        // 기준 금액이 같아도 서로 다른 객체이므로 false가 나옵니다.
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
    private int threshold = 50_000;

    // public 생성자이므로 main()에서 필요할 때마다 새 정책 객체를 만들 수 있습니다.
    public DeliveryPolicy() {
    }

    int getThreshold() {
        return threshold;
    }

    // 이 메서드를 호출한 객체의 기준만 바뀝니다. 이번에는 adminPolicy입니다.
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
