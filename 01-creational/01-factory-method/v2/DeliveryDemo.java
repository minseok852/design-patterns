package v2;
/* 기존 v1을 개선했다고 생각하면 됩니다!
[팩토리 메서드 - v2 : 접수 유형별 자식 클래스가 배송 객체를 결정하는 방식]
*전체 처리 순서:
    1) 원하는 배송 유형의 접수 객체 생성 (예 : new StandardDeliveryOrder())
    2) 부모 클래스 DeliveryOrder.place()가 주문 번호 확인
    3) place()가 팩토리 메서드 createDelivery() 호출 -> 자식 ㅋ르래스가 맞는 배송 객체
    생성, 반환
    4) 반환된 배송 객체에 request(orderId) 실행

-------------------------------------------------
[새벽 배송 요청(DAWN)을 추가하는 방법]
 *   1단계. Delivery 인터페이스를 구현한 `DawnDelivery` 클래스 추가
 *   2단계. DeliveryOrder를 상속받아 createDelivery()에서 `new DawnDelivery()`를
 *          반환하는 `DawnDeliveryOrder` 클래스 추가
 *   3단계. main()에서 `new DawnDeliveryOrder().place("A-103");` 호출 추가
 *
 * ※ v1과 달리 기존 `DeliveryOrder.place()`나 enum 분기문을 수정할 필요가 없습니다.
 *   새 배송 유형에 맞는 클래스만 추가하면 기존 코드를 건드리지 않고 확장할 수 있지만,
 *   그만큼 클래스 수는 늘어납니다.
 ----------------------------------------------------------------
 * [v2에서 새로 등장하는 객체지향 키워드] (@Override, interface, implements는 v1 참고)
 *   - abstract class : 직접 객체를 만들 수 없고(new 불가), 공통 코드와 빈칸 메서드를 함께 두는 부모 클래스
 *   - final 메서드   : 자식 클래스가 덮어쓰지(@Override) 못하도록 고정하는 키워드
 *   - abstract 메서드: 본문 없이 형태만 선언한 빈칸 메서드. 자식 클래스가 반드시 구현해야 함
 *   - extends        : 부모 클래스의 기능을 물려받아(상속) 확장하겠다는 선언
*/
public class DeliveryDemo {
    public static void main(String[] args) {
        //배송 유형별 접수 객체를 직접 생성해 공통 접수 메서드 place() 호출
        new StandardDeliveryOrder().place("A-101");
        new SameDayDeliveryOrder().place("A-102");
        //새벽 배송 추가할 때. 새벽 배송 접수 객체로 주문 접수 호출 추가
        new DawnDeliveryOrder().place("A-103");
    }
}
// abstract class(추상 클래스): 공통 접수 절차를 담는 부모 클래스
// 직접 new DeliveryOrder()로 만들 수 없고, 반드시 자식 클래스가 상속(extends)해서 사용함
//공통 접수 절차를 정의하는 부모 추상 클래스
abstract class DeliveryOrder {
    //final 선언해서 자식 클래스가 접수 순서 자체를 바꾸지 못하도록 고정한다
    // → 어떤 배송이든 "주문 번호 확인 → 객체 생성 → 배송 요청" 순서를 고정
    final void place(String orderId) {
        //1) 주문 번호 확인 : 비어 있으면 접수 중단
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("주문 번호가 필요합니다.");
        }
        //2) 실제 어떤 배송 객체를 만들지는 자식 클래스의 createDelivery()에 위임
        Delivery delivery = createDelivery();
        //3) 반환받은 배송 객체에 배송 요청 실행
        delivery.request(orderId);
    }
    //[팩토리 메서드] 어떤 배송 객체를 생성할지 자식 클래스가 재정의해 결정
    // abstract 메서드: 본문({})이 없는 빈칸 메서드. 자식 클래스가 반드시 @Override해서 구현해야 함
    abstract Delivery createDelivery();
}
// extends: DeliveryOrder(부모)를 상속받아 place()를 그대로 물려받고, createDelivery()만 채움
//일반 배송(택배) 접수 클래스
class StandardDeliveryOrder extends DeliveryOrder {
    // 부모의 abstract 메서드 createDelivery()를 구현 (@Override 설명은 v1 참고)
    @Override
    Delivery createDelivery() {
        return new ParcelDelivery();
    }
}
//당일 배송(퀵) 접수 클래스
class SameDayDeliveryOrder extends DeliveryOrder {
    @Override
    Delivery createDelivery() {
        return new QuickDelivery();
    }
}
//새벽 배송 추가할 때 클래스를 추가합니다
//부모의 place()가 호출되면 DawnDelivery 객체를 반환함
class DawnDeliveryOrder extends DeliveryOrder {
    @Override
    Delivery createDelivery() {
        return new DawnDelivery();
    }
}
//모든 배송 방식이 공통으로 따라야 하는 인터페이스 (interface, implements, @Override)
interface Delivery {
    void request(String orderId);
}
//일반 배송(택배) 처리 구현체
class ParcelDelivery implements Delivery {
    public void request(String orderId) {
        System.out.println(orderId + " | 택배 배송 요청");
    }
}
//당일 배송(퀵) 처리 구현체
class QuickDelivery implements Delivery {
    public void request(String orderId) {
        System.out.println(orderId + " | 퀵 배송 요청");
    }
}
//새벽 배송 추가할 때 구현체 클래스를 추가합니다
class DawnDelivery implements Delivery {
    @Override
    public void request(String orderId) {
        System.out.println(orderId + " | 새벽 배송 요청");
    }
}
