package abstractfactory.v1;
/**
 * [추상 팩토리 패턴 - v1: 주문할 때 배송·포장·알림 객체를 각각 직접 고르는 방식]
 *
 * 전체 처리 순서:
 * 1) main()에서 배송(Delivery), 포장(Packaging), 알림(Notification) 객체를 직접 생성해 전달
 * 2) OrderService.place()가 전달받은 세 객체로 포장 → 배송 → 알림 순서 실행
 *
 * ---------------------------------------------------------------------
 * [새벽 배송 조합(A-103)을 추가하는 방법]
 *   1단계. 세 역할 인터페이스(Delivery, Packaging, Notification)를 각각 구현한
 *          `DawnDelivery`, `InsulatedBox`, `SilentNotification` 클래스 추가
 *   2단계. main()에서 세 객체를 직접 골라 orders.place(...) 호출 추가
 *
 * ※ v1의 주의할 점 (조합 실수를 컴파일 단계에서 못 잡음):
 *   `InsulatedBox` 자리에 `StandardBox`를 잘못 넣어도 둘 다 `Packaging` 타입이라
 *   에러 없이 컴파일됩니다. "새벽 배송에는 보냉 박스와 무음 알림을 쓴다"는 규칙을
 *   주문을 작성하는 사람이 매번 직접 챙겨야 합니다.
 * ---------------------------------------------------------------------
 *
 * [사용된 객체지향 키워드] (자세한 설명은 팩토리 메서드 v1 참고)
 *   - interface  : 각 역할(배송/포장/알림)이 반드시 가져야 할 동작 약속
 *   - implements : 해당 역할의 약속을 실제로 구현하겠다는 선언
 *   - @Override  : 인터페이스 메서드를 구현한다는 표시 (오타 방지 + 가독성)
 */
public class OrderDemo {
    public static void main(String[] args) {
        OrderService orders = new OrderService();

        // 주문마다 배송, 포장, 알림 객체를 하나씩 고릅니다.
        orders.place("A-101", new ParcelDelivery(), new StandardBox(), new SmsNotification());
        orders.place("A-102", new QuickDelivery(), new SimplePackaging(), new RealTimeNotification());
        //새벽 배송 추가 2단계 : 새벽 배송 조합 객체를 직접 골라 전달
        // 여기서 InsulatedBox를 StandardBox로 바꿔도 둘 다 Packaging이라 컴파일됩니다.
        orders.place("A-103", new DawnDelivery(), new InsulatedBox(), new SilentNotification());
    }
}
//전달 받은 세 객체를 정해진 순서(포장 -> 배송 -> 알림)으로 실행만 하는 클래스
class OrderService {
    //어떤 조합으로 들어오든 역할 인터페이스(Delivery, Packaging, Notification)만 보고 동작함
    void place(String orderId, Delivery delivery, Packaging packaging, Notification notification) {
        System.out.println("주문 " + orderId);
        packaging.pack();
        delivery.deliver();
        notification.send();
    }
}

// 각 역할에 필요한 동작을 인터페이스로 정합니다.
interface Delivery {
    void deliver();
}

interface Packaging {
    void pack();
}

interface Notification {
    void send();
}

// 일반 배송 조합 구현체
class ParcelDelivery implements Delivery {
    @Override
    public void deliver() {
        System.out.println("  배송 | 택배");
    }
}

class StandardBox implements Packaging {
    @Override
    public void pack() {
        System.out.println("  포장 | 일반 박스");
    }
}

class SmsNotification implements Notification {
    @Override
    public void send() {
        System.out.println("  알림 | 문자 메시지");
    }
}

// 당일 배송 조합 구현체
class QuickDelivery implements Delivery {
    @Override
    public void deliver() {
        System.out.println("  배송 | 오토바이 퀵");
    }
}

class SimplePackaging implements Packaging {
    @Override
    public void pack() {
        System.out.println("  포장 | 간편 포장");
    }
}

class RealTimeNotification implements Notification {
    @Override
    public void send() {
        System.out.println("  알림 | 실시간 알림");
    }
}

// 새벽 배송 추가할 때, 새벽 배송 조합 구현체
class DawnDelivery implements Delivery {
    @Override
    public void deliver() {
        System.out.println("  배송 | 새벽 배송 차량");
    }
}

class InsulatedBox implements Packaging {
    @Override
    public void pack() {
        System.out.println("  포장 | 보냉 박스");
    }
}

class SilentNotification implements Notification {
    @Override
    public void send() {
        System.out.println("  알림 | 무음 알림");
    }
}
