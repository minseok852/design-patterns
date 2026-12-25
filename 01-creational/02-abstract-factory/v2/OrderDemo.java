package abstractfactory.v2;
/**
 * [추상 팩토리 패턴 - v2: 어울리는 배송·포장·알림 조합을 공장 하나에 맡기는 방식]
 *
 * 전체 처리 순서:
 * 1) main()에서 배송 유형에 맞는 공장 객체 하나만 선택해 전달 (예: new DawnFactory())
 * 2) OrderService.place()가 같은 공장에 배송 → 포장 → 알림 객체를 차례로 요청
 * 3) 반환된 세 객체를 포장 → 배송 → 알림 순서로 사용
 *    (그래서 실행 화면에는 포장이 먼저 출력됨)
 *
 * ---------------------------------------------------------------------
 * [새벽 배송 조합(A-103)을 추가하는 방법]
 *   1단계. 세 역할(Delivery, Packaging, Notification)의 새벽 배송 구현체 추가
 *          (`DawnDelivery`, `InsulatedBox`, `SilentNotification`)
 *   2단계. `DeliveryFactory`를 구현해 위 세 객체를 한 묶음으로 반환하는 `DawnFactory` 추가
 *   3단계. main()에서 `orders.place("A-103", new DawnFactory());` 호출 추가
 *
 * ※ 기존 `OrderService.place()`는 한 줄도 수정할 필요가 없습니다. (OCP: 확장에는 열려 있고 수정에는 닫혀 있음)
 * ※ 단, 모든 배송에 새 역할(예: 송장 생성)을 추가해야 하면 `DeliveryFactory` 인터페이스와
 *   기존 공장 클래스 전체(StandardFactory, SameDayFactory, DawnFactory)를 함께 고쳐야 합니다.
 * ---------------------------------------------------------------------
 *
 * [팩토리 메서드와 핵심 차이]
 *   - 팩토리 메서드: 자식 클래스가 "배송 객체 하나"를 만드는 방법을 결정
 *   - 추상 팩토리  : 공장 객체가 "서로 어울리는 세 객체(배송·포장·알림) 한 묶음"을 생성
 */
public class OrderDemo {
    public static void main(String[] args) {
        OrderService orders = new OrderService();

        // 주문마다 세 가지를 함께 준비할 공장 하나를 고릅니다.
        // (주문하는 쪽에서 박스를 잘못 조합할 실수가 사라짐)
        orders.place("A-101", new StandardFactory());
        orders.place("A-102", new SameDayFactory());
        //새벽 배송 추가 3단계 : 새벽 배송 공장 하나만 전달하면 됨
        orders.place("A-103", new DawnFactory());
    }
}
//공장에 세 객체를 요청한 뒤 정해진 순서로 실행하는 클래스
//새 배송 유형이 늘어나도 이 클래스는 수정할 필요가 없음
class OrderService {
    void place(String orderId, DeliveryFactory factory) {
        // 같은 공장에서 세 객체를 받습니다. A-103에서는 모두 DawnFactory에 요청합니다.
        //생성 요청 순서 : 배송 -> 포장 -> 알림
        Delivery delivery = factory.createDelivery();
        Packaging packaging = factory.createPackaging();
        Notification notification = factory.createNotification();
        //실제 사용(출력) 순서 : 포장 -> 배송 -> 알림
        System.out.println("주문 " + orderId);
        packaging.pack();
        delivery.deliver();
        notification.send();
    }
}

// 추상 팩토리. 모든 공장이 무엇을 만들어 줄 수 있어야 하는지 정합니다.
interface DeliveryFactory {
    Delivery createDelivery();
    Packaging createPackaging();
    Notification createNotification();
}

// 구현 클래스. 각 공장은 자기 배송 방식에 맞는 세 가지를 돌려줍니다.
// 일반 배송 공장: 일반 배송에 맞는 세 객체를 한 묶음으로 반환
class StandardFactory implements DeliveryFactory {
    @Override
    public Delivery createDelivery() {
        return new ParcelDelivery();
    }

    @Override
    public Packaging createPackaging() {
        return new StandardBox();
    }

    @Override
    public Notification createNotification() {
        return new SmsNotification();
    }
}
// 당일 배송 공장: 당일 배송에 맞는 세 객체를 한 묶음으로 반환
class SameDayFactory implements DeliveryFactory {
    @Override
    public Delivery createDelivery() {
        return new QuickDelivery();
    }

    @Override
    public Packaging createPackaging() {
        return new SimplePackaging();
    }

    @Override
    public Notification createNotification() {
        return new RealTimeNotification();
    }
}
//새벽 배송 공장 추가
//단 이 공장에서 실수로 StandardBox를 반환하면 컴파일 되므로 공장 내부 조합은 확인 필요
class DawnFactory implements DeliveryFactory {
    @Override
    public Delivery createDelivery() {
        return new DawnDelivery();
    }

    @Override
    public Packaging createPackaging() {
        return new InsulatedBox();
    }

    @Override
    public Notification createNotification() {
        return new SilentNotification();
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

// 새벽 배송 조합 구현체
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
