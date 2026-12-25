package bridge.v1;

/**
 * [브리지 패턴 - v1: 알림 종류와 전송 방식의 조합마다 클래스를 만드는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 알림 종류와 전송 방식이 모두 정해진 객체를 생성
 * 2) 각 객체의 send()가 문구를 정하고 전송 결과를 콘솔에 출력
 * 3) 기존 9가지 조합을 실행한 뒤 새로 추가한 앱 푸시 3가지 조합 실행
 *
 * ---------------------------------------------------------------------
 * [앱 푸시 알림을 추가하는 방법]
 *   1단계. 주문, 배송, 환불에 맞춰 OrderPushNotification, DeliveryPushNotification,
 *          RefundPushNotification 클래스 3개 추가
 *   2단계. main()에서 새로 추가한 클래스의 객체를 각각 만들어 send() 호출
 *
 * ※ 주문 완료 문구를 바꾸려면 몇 군데를 고쳐야 할까요?
 *   아래에서 주문 완료 문구를 출력하는 줄을 찾아보세요.
 *   SMS, 이메일, 카카오톡, 앱 푸시 클래스에 같은 문구가 반복됩니다.
 * ---------------------------------------------------------------------
 *
 * [v1에서 다시 보는 자바 표현]
 *   - abstract : 부모가 send()의 모양만 정하고 실제 동작은 자식 클래스가 작성
 *   - extends  : Notification을 상속받아 알림의 한 종류가 된다는 뜻
 *   - @Override: 아래 메서드가 부모의 선언에 맞게 작성됐는지 컴파일할 때 확인하는 표시
 */
public class NotificationDemo {
    public static void main(String[] args) {
        // 전송 결과는 콘솔로 확인합니다.
        System.out.println("[기존 알림]");
        new OrderSmsNotification().send();
        new OrderEmailNotification().send();
        // v2의 실행 순서도와 비교할 주문 완료 카카오톡 알림
        Notification orderKakao = new OrderKakaoNotification();
        orderKakao.send();

        new DeliverySmsNotification().send();
        new DeliveryEmailNotification().send();
        new DeliveryKakaoNotification().send();

        new RefundSmsNotification().send();
        new RefundEmailNotification().send();
        new RefundKakaoNotification().send();

        // [앱 푸시 추가 2단계] 새 조합마다 다른 클래스를 사용합니다.
        System.out.println("[앱 푸시 추가 후]");
        new OrderPushNotification().send();
        new DeliveryPushNotification().send();
        new RefundPushNotification().send();
    }
}

// 모든 알림은 send()로 실행합니다. 문구와 전송 방식은 각 자식 클래스가 함께 결정합니다.
abstract class Notification {
    abstract void send();
}

// 주문 완료 알림을 전송 방식별로 구현합니다.
class OrderSmsNotification extends Notification {
    @Override
    void send() {
        System.out.println("SMS | 고객님의 주문이 완료되었습니다.");
    }
}

class OrderEmailNotification extends Notification {
    @Override
    void send() {
        System.out.println("이메일 | 고객님의 주문이 완료되었습니다.");
    }
}

class OrderKakaoNotification extends Notification {
    @Override
    void send() {
        System.out.println("카카오톡 | 고객님의 주문이 완료되었습니다.");
    }
}

// 배송 시작 알림을 전송 방식별로 구현합니다.
class DeliverySmsNotification extends Notification {
    @Override
    void send() {
        System.out.println("SMS | 고객님의 상품 배송이 시작되었습니다.");
    }
}

class DeliveryEmailNotification extends Notification {
    @Override
    void send() {
        System.out.println("이메일 | 고객님의 상품 배송이 시작되었습니다.");
    }
}

class DeliveryKakaoNotification extends Notification {
    @Override
    void send() {
        System.out.println("카카오톡 | 고객님의 상품 배송이 시작되었습니다.");
    }
}

// 환불 완료 알림을 전송 방식별로 구현합니다.
class RefundSmsNotification extends Notification {
    @Override
    void send() {
        System.out.println("SMS | 고객님의 환불이 완료되었습니다.");
    }
}

class RefundEmailNotification extends Notification {
    @Override
    void send() {
        System.out.println("이메일 | 고객님의 환불이 완료되었습니다.");
    }
}

class RefundKakaoNotification extends Notification {
    @Override
    void send() {
        System.out.println("카카오톡 | 고객님의 환불이 완료되었습니다.");
    }
}

// [앱 푸시 추가 1단계] 전송 방식 하나를 추가하려면 아래 세 클래스가 필요합니다.
class OrderPushNotification extends Notification {
    @Override
    void send() {
        System.out.println("앱 푸시 | 고객님의 주문이 완료되었습니다.");
    }
}

class DeliveryPushNotification extends Notification {
    @Override
    void send() {
        System.out.println("앱 푸시 | 고객님의 상품 배송이 시작되었습니다.");
    }
}

class RefundPushNotification extends Notification {
    @Override
    void send() {
        System.out.println("앱 푸시 | 고객님의 환불이 완료되었습니다.");
    }
}
