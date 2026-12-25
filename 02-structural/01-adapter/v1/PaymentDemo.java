package adapter.v1;

/**
 * [어댑터 패턴 - v1: 주문 서비스가 외부 결제 방식에 맞춰 금액을 직접 변환하는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 3만원을 결제 수단별로 한 번씩 테스트
 * 2) 신용카드, 계좌이체, 휴대폰 결제는 checkout()에서 pay(int amount) 호출
 * 3) EasyPay는 checkoutWithEasyPay()에서 정수를 문자열로 바꾼 뒤 requestPayment() 호출
 *
 * ---------------------------------------------------------------------
 * [외부 간편결제(EasyPay)를 추가하는 방법]
 *   1단계. OrderService에 EasyPay 전용 메서드 checkoutWithEasyPay() 추가
 *   2단계. main()에서 EasyPay 객체를 만들어 전용 메서드에 전달
 *
 * ※ 기존 checkout()에 new EasyPay()를 그대로 넘기면 왜 컴파일 오류가 날까요?
 *   checkout()은 Payment를 받는데 EasyPay에는 requestPayment(String amount)만 있습니다.
 *   외부 업체의 호출 방법이 바뀌면 주문 서비스도 함께 수정해야 합니다.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - interface      : 결제 수단들이 공통으로 제공해야 하는 기능을 적어 둔 약속
 *   - int / String   : 정수 30000과 문자열 "30000"은 화면에 비슷하게 보여도 타입이 다름
 *   - String.valueOf : 여기서는 정수 금액을 EasyPay가 받을 수 있는 문자열로 변환
 */
public class PaymentDemo {
    public static void main(String[] args) {
        int amount = 30_000;
        OrderService orders = new OrderService();

        // 같은 금액으로 각 결제 방식을 따로 실행해 봅니다. 결제 요청은 콘솔에만 출력합니다.
        orders.checkout(amount, new CreditCardPayment());
        orders.checkout(amount, new BankTransferPayment());
        orders.checkout(amount, new MobilePayment());

        // [EasyPay 추가 2단계] 외부 결제만 별도의 메서드를 호출합니다.
        orders.checkoutWithEasyPay(amount, new EasyPay());
    }
}

// 주문 서비스에 기존 결제와 외부 결제를 처리하는 메서드가 따로 있습니다.
class OrderService {
    void checkout(int amount, Payment payment) {
        payment.pay(amount);
    }

    // [EasyPay 추가 1단계] 주문 서비스가 외부 결제의 금액 형식과 호출 방법까지 직접 처리합니다.
    void checkoutWithEasyPay(int amount, EasyPay easyPay) {
        String amountText = String.valueOf(amount);
        easyPay.requestPayment(amountText);
    }
}

// 쇼핑몰에서 정한 결제 약속. 정수 금액을 받는 pay()를 구현해야 합니다.
interface Payment {
    void pay(int amount);
}

// 쇼핑몰의 기존 결제 수단 세 가지는 모두 Payment의 pay()를 구현합니다.
class CreditCardPayment implements Payment {
    @Override
    public void pay(int amount) {
        System.out.println("신용카드 | 결제 요청 " + amount + "원");
    }
}

class BankTransferPayment implements Payment {
    @Override
    public void pay(int amount) {
        System.out.println("계좌이체 | 결제 요청 " + amount + "원");
    }
}

class MobilePayment implements Payment {
    @Override
    public void pay(int amount) {
        System.out.println("휴대폰 | 결제 요청 " + amount + "원");
    }
}

// 외부 업체가 제공한 라이브러리라고 가정합니다. 문자열 금액을 받습니다.
class EasyPay {
    public void requestPayment(String amount) {
        System.out.println("EasyPay | 결제 요청 " + amount + "원");
    }
}
