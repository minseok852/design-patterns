package bridge.v2;

/**
 * [브리지 패턴 - v2: 무엇을 알릴지와 어떻게 보낼지를 따로 정한 뒤 연결하는 방식]
 *
 * 전체 처리 순서 (주문 완료 알림을 카카오톡으로 보내는 경우)
 * 1) main()에서 카카오톡 전송 객체(KakaoSender)를 만들어 주문 알림에 전달
 * 2) OrderNotification이 super(sender)로 전송 객체를 부모의 생성자에 전달
 * 3) 부모에게 물려받은 send()가 자식의 createMessage()를 호출해 주문 완료 문구를 받음
 * 4) 부모가 보관한 전송 객체의 send(message)를 호출하면 KakaoSender가 결과를 출력
 *
 * ---------------------------------------------------------------------
 * [앱 푸시 알림을 추가하는 방법]
 *   1단계. MessageSender를 구현하는 PushSender 클래스 하나 추가
 *   2단계. main()에서 같은 PushSender 객체를 기존 주문, 배송, 환불 알림에 각각 전달
 *
 * ※ v1에서는 앱 푸시 전용 알림 클래스 3개를 만들었습니다.
 *   v2에서는 문구를 작성하는 클래스와 전송 클래스가 따로 있어 각자 확장할 수 있습니다.
 * ---------------------------------------------------------------------
 *
 * [브리지 패턴에서 사용한 자바 표현]
 *   - 상속(extends)    : 주문 알림이 부모인 Notification의 send()를 물려받음
 *   - 합성             : Notification이 MessageSender 객체를 보관하고 전송을 맡김
 *   - super(sender)   : 부모 클래스의 생성자를 호출하면서 전송 객체를 넘김
 *   - implements      : 전송 클래스가 MessageSender의 send(String message)를 구현함
 */
public class NotificationDemo {
    public static void main(String[] args) {
        // 전송 방식은 한 번씩 준비하고 서로 다른 알림에 다시 사용합니다.
        MessageSender sms = new SmsSender();
        MessageSender email = new EmailSender();
        MessageSender kakao = new KakaoSender();

        // 전송 결과는 콘솔로 확인합니다.
        System.out.println("[기존 알림]");
        new OrderNotification(sms).send();
        new OrderNotification(email).send();
        // 실행 순서도에서 따라갈 주문 완료 카카오톡 알림
        Notification orderKakao = new OrderNotification(kakao);
        orderKakao.send();

        new DeliveryNotification(sms).send();
        new DeliveryNotification(email).send();
        new DeliveryNotification(kakao).send();

        new RefundNotification(sms).send();
        new RefundNotification(email).send();
        new RefundNotification(kakao).send();

        // [앱 푸시 추가 2단계] 기존 알림 세 종류에 같은 전송 객체를 연결합니다.
        System.out.println("[앱 푸시 추가 후]");
        MessageSender push = new PushSender();
        new OrderNotification(push).send();
        new DeliveryNotification(push).send();
        new RefundNotification(push).send();
    }
}

// [Abstraction] 알림의 공통 처리 순서를 정하고 전송 객체를 보관하는 부모 클래스
abstract class Notification {
    // [Bridge] 알림과 전송을 연결하는 부분입니다. SMS, 이메일 등 어떤 전송 방식이든 받을 수 있습니다.
    private final MessageSender sender;

    Notification(MessageSender sender) {
        // 왼쪽은 부모 클래스의 필드, 오른쪽은 자식이 super(sender)로 넘긴 전송 객체입니다.
        this.sender = sender;
    }

    // 자식 클래스가 물려받는 공통 동작입니다. final이므로 자식이 이 순서를 재정의할 수 없습니다.
    final void send() {
        String message = createMessage(); // 1) 어떤 알림인지에 따라 문구를 가져옵니다.
        sender.send(message);             // 2) 처음에 받아 둔 전송 객체에 문구를 넘깁니다.
    }

    // 어떤 문구를 보낼지는 아래 자식 클래스가 정합니다.
    abstract String createMessage();
}

// [Refined Abstraction] 알림 종류별로 문구를 한 곳에서 작성합니다.
class OrderNotification extends Notification {
    OrderNotification(MessageSender sender) {
        super(sender); // 주문 알림에 kakao를 넘겼다면 부모가 그 객체를 보관합니다.
    }

    @Override
    String createMessage() {
        return "고객님의 주문이 완료되었습니다.";
    }
}

class DeliveryNotification extends Notification {
    DeliveryNotification(MessageSender sender) {
        super(sender);
    }

    @Override
    String createMessage() {
        return "고객님의 상품 배송이 시작되었습니다.";
    }
}

class RefundNotification extends Notification {
    RefundNotification(MessageSender sender) {
        super(sender);
    }

    @Override
    String createMessage() {
        return "고객님의 환불이 완료되었습니다.";
    }
}

// [Implementor] 모든 전송 방식이 지킬 약속입니다. 완성된 문구 한 개를 전달받습니다.
interface MessageSender {
    void send(String message);
}

// [Concrete Implementor] 전송 방식별로 문구를 보내는 방법을 구현합니다.
class SmsSender implements MessageSender {
    @Override
    public void send(String message) {
        System.out.println("SMS | " + message);
    }
}

class EmailSender implements MessageSender {
    @Override
    public void send(String message) {
        System.out.println("이메일 | " + message);
    }
}

class KakaoSender implements MessageSender {
    @Override
    public void send(String message) {
        System.out.println("카카오톡 | " + message);
    }
}

// [앱 푸시 추가 1단계] 어떤 알림이든 받은 문구를 앱 푸시로 보냅니다.
class PushSender implements MessageSender {
    @Override
    public void send(String message) {
        System.out.println("앱 푸시 | " + message);
    }
}
