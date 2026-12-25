package adapter.v2;

/**
 * [어댑터 패턴 - v2: EasyPayAdapter가 쇼핑몰의 결제 요청을 외부 결제 방식으로 변환]
 *
 * 전체 처리 순서
 * 1) main()에서 EasyPay 객체를 만들고 EasyPayAdapter에 전달
 * 2) 주문 서비스가 기존 결제 수단과 똑같이 payment.pay(30000) 호출
 * 3) EasyPayAdapter의 pay()가 30000을 "30000"으로 변환
 * 4) 어댑터가 보관 중인 EasyPay 객체에 requestPayment("30000") 호출
 *
 * ---------------------------------------------------------------------
 * [외부 간편결제(EasyPay)를 추가하는 방법]
 *   1단계. Payment를 구현하는 EasyPayAdapter에 EasyPay 객체를 보관
 *   2단계. 어댑터의 pay() 안에서 금액을 변환하고 외부 메서드 호출
 *   3단계. main()에서 기존 checkout()에 어댑터를 전달
 *
 * ※ v1의 checkoutWithEasyPay()에서 하던 일이 어디로 갔을까요?
 *   아래 EasyPayAdapter.pay()를 보세요. OrderService는 pay()만 알면 됩니다.
 * ---------------------------------------------------------------------
 *
 * [어댑터에서 사용한 자바 표현]
 *   - implements : 쇼핑몰이 정한 Payment의 약속을 구현하겠다는 선언
 *   - @Override  : 아래 메서드가 인터페이스의 약속과 맞는지 컴파일할 때 확인하는 표시
 *   - 합성       : 여기서는 어댑터가 다른 객체(EasyPay)를 필드에 보관하고 그 기능을 사용함
 */
public class PaymentDemo {
    public static void main(String[] args) {
        int amount = 30_000;
        OrderService orders = new OrderService();

        // 같은 금액으로 각 결제 방식을 따로 실행해 봅니다. 결제 요청은 콘솔에만 출력합니다.
        orders.checkout(amount, new CreditCardPayment());
        orders.checkout(amount, new BankTransferPayment());
        orders.checkout(amount, new MobilePayment());

        // [EasyPay 추가 3단계] 외부 객체를 어댑터에 넣고, 주문 서비스에는 어댑터를 넘깁니다.
        EasyPay easyPay = new EasyPay();
        Payment payment = new EasyPayAdapter(easyPay);
        orders.checkout(amount, payment);
    }
}

// [Client] 결제 기능을 사용하는 주문 서비스. 어떤 결제 수단이 들어와도 같은 메서드를 호출합니다.
class OrderService {
    void checkout(int amount, Payment payment) {
        // payment가 EasyPayAdapter이면 아래 호출로 어댑터의 pay()가 실행됩니다.
        payment.pay(amount);
    }
}

// [Target] 쇼핑몰에서 정한 결제 약속. 정수 금액을 받는 pay()를 구현해야 합니다.
interface Payment {
    void pay(int amount);
}

// [Adapter] 쇼핑몰의 pay() 요청을 EasyPay의 requestPayment()에 연결하는 클래스
class EasyPayAdapter implements Payment {
    // [EasyPay 추가 1단계] 생성자로 전달받은 EasyPay를 보관해 두었다가 결제할 때 사용합니다.
    private final EasyPay easyPay;

    EasyPayAdapter(EasyPay easyPay) {
        // 왼쪽은 어댑터의 필드, 오른쪽은 main()에서 넘겨준 객체입니다.
        this.easyPay = easyPay;
    }

    // [EasyPay 추가 2단계] v1에서 주문 서비스가 하던 변환 작업을 여기서 처리합니다.
    @Override
    public void pay(int amount) {
        String amountText = String.valueOf(amount); // 정수 30000 → 문자열 "30000"
        easyPay.requestPayment(amountText);
    }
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

// [Adaptee] 외부 업체가 제공한 라이브러리라고 가정합니다. 문자열 금액을 받습니다.
class EasyPay {
    public void requestPayment(String amount) {
        System.out.println("EasyPay | 결제 요청 " + amount + "원");
    }
}
