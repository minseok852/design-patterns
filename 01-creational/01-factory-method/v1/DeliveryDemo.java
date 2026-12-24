package v1;
/* v1은 이런 케이스에서 힘들다입니다. v2부터 개선된 케이스를 보실 수 있습니다
* [팩토리 메서드 패턴 - v1 : 접수 메서드가 배송 객체를 직접 고르는 방식]
*
* 전체 처리 순서
* 1) 주문 번호 유효성 확인
* 2) 배송 종류(DeliveryType)에 따라 맞는 배송 객체 생성
* 3) 생성된 객체에 배송 요청(request) 실행
*
* ----------------------------------------------------
* [새벽 배송 요청(DAWN)을 추가하는 방법
*   1단계 : DeliveryType enum에 'DAWN' 상수 추가
*   2단계 : Delivery 인터페이스를 구현한 'DawnDelivery' 클래스 추가
*   3단계 : DeliveryOrder.place() 내부 switch 문에 'case DAWN' 분기 추가
*   4단계 : main()에서 'reception.place("A-103", DeliveryType.DAWN);' 호출
*
* ※ v1은 배송 종류가 적고 잘 바뀌지 않을 때 단순하지만,
*   새 배송 유형이 추가될 때마다 기존 DeliveryType과 DeliveryOrder.place()를
*   함께 수정해야 한다는 특징이 있습니다.
*
*  [v1에서 먼저 알아두면 좋은 객체지향 키워드]
*   - enum       : 정해진 선택지(상수) 목록을 묶어 두는 타입. 오타나 허용되지 않은 값을 막아줌
*   - interface  : 구현체가 반드시 가져야 할 메서드 형태만 적어 둔 약속(설계도)
*   - implements : 인터페이스의 약속을 실제로 구현하겠다는 선언
*   - @Override  : 부모/인터페이스의 메서드를 재정의(구현)한다는 표시 (아래 DawnDelivery 참고)
* */
public class DeliveryDemo {
    public static void main(String[] args) {
        //배송 접수를 담당하는 단일 객체 생성
        DeliveryOrder reception = new DeliveryOrder();
        //주문번호와 배송 유형을 함께 넘겨 배송 접수
        reception.place("A-101", DeliveryType.STANDARD);
        reception.place("A-102", DeliveryType.SAME_DAY);
        //만약 새벽 배송을 추가하고 싶다면? 4단계에 있는 데로 이렇게 추가합니다
        //[새벽 배송 추가 4단계] 새벽 배송 주문 접수 호출 추가
        reception.place("A-103", DeliveryType.DAWN);
    }
}
// enum: 지원하는 배송 유형처럼 정해진 선택지 목록을 정의하는 타입
//지원하는 배송 유형 목록
enum DeliveryType {
    //[새벽 배송 추가 1단계] DAWN 항목 추가
    STANDARD, SAME_DAY, DAWN
}
//주문 접수와 배송 객체 생성을 한 곳에서 처리하는 클래스
class DeliveryOrder {
    void place(String orderId, DeliveryType type) {
        // 1) 주문 번호 확인 : 비어 있으면 접수 중단
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("주문 번호가 필요합니다.");
        }
        // 2) 배송 유형에 따라 실제 배송 객체를 직접 선택해 생성
        // 새 배송 유형이 늘어나면 이 switch 문에 분기를 추가해야 함
        Delivery delivery = switch (type) {
            case STANDARD -> new ParcelDelivery();
            case SAME_DAY -> new QuickDelivery();
            //만약 새벽 배송 추가하려면 여기에 한 줄 더 작성
            // [새벽 배송 추가 3단계] DAWN 선택 시 DawnDelivery 객체를
            // 생성하도록 분기 추가
            case DAWN -> new DawnDelivery();
        };
        // 3) 선택된 객체에 배송 요청 위임
        delivery.request(orderId);
    }
}

// 모든 배송 방식이 공통으로 따라야 하는 인터페이스
// interface: 모든 배송 방식이 공통으로 제공해야 할 메서드(약속)만 정의
interface Delivery {
    void request(String orderId);
}
// implements: Delivery 인터페이스의 request()를 실제로 구현하겠다는 선언
// 일반 배송(택배) 처리 구현체 (@Override는 생략 가능하지만, 아래 DawnDelivery처럼 붙이는 게 권장됨)
// 일반 배송(택배) 처리 구현체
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
//새벽 배송 추가 시 클래스 추가한다
class DawnDelivery implements Delivery {
    // @Override: 부모 클래스나 인터페이스(여기서는 Delivery)에 선언된 메서드를 재정의/구현한다는 표시
    // - 없어도 실행은 되지만(위 ParcelDelivery, QuickDelivery 참고), 붙이면 메서드 이름·매개변수 오타를
    //   컴파일 단계에서 바로 잡아 주고, 읽는 사람도 "약속된 메서드를 구현한 것"임을 한눈에 알 수 있음
    // - v2에서도 같은 의미로 사용됨
    @Override
    public void request(String orderId) {
        System.out.println(orderId + " | 새벽 배송 요청");
    }
}
