# 추상 팩토리 · 쇼핑몰 배송 준비

새벽에 받을 우유를 주문했습니다. 새벽 배송 차량이 배정됐는데 우유가 일반 박스에 담기고, 새벽 4시에 문자까지 울린다면 어떨까요? 이 쇼핑몰은 **새벽 배송을 선택하면 보냉 박스와 무음 알림도 함께 선택**되도록 정했습니다.

| 주문 | 선택 | 배송 | 포장 | 알림 |
| --- | --- | --- | --- | --- |
| A-101 | 일반 배송 | 택배 | 일반 박스 | 문자 메시지 |
| A-102 | 당일 배송 | 오토바이 퀵 | 간편 포장 | 실시간 알림 |
| A-103 | 새벽 배송 | 새벽 배송 차량 | 보냉 박스 | 무음 알림 |

**추상 팩토리(Abstract Factory)**는 서로 어울리는 객체들을 만들 수 있도록 공통 인터페이스를 정하고, 어떤 조합을 만들지는 각 공장에 맡기는 생성 패턴입니다. 여기서 공장은 다른 객체를 만들어 돌려주는 자바 객체입니다. 표의 **한 행**이 한 공장에서 만드는 조합입니다.

## v1 · 주문할 때 세 가지를 직접 고릅니다

[v1 코드](v1/OrderDemo.java)의 `main()`에서 마지막 주문을 보세요. `new`는 뒤에 적힌 클래스의 객체를 하나 만듭니다.

```java
orders.place("A-103", new DawnDelivery(), new InsulatedBox(), new SilentNotification());
```

세 자리에 각각 새벽 배송 차량, 보냉 박스, 무음 알림을 넣었습니다. 주문 처리 담당인 `OrderService`는 받은 객체를 사용해 포장하고, 배송하고, 알림을 보냅니다.

**보냉 박스 자리에 일반 박스를 넣으면 자바가 실수를 잡아 줄까요?**

```java
// 잘못된 조합이지만 컴파일됩니다.
orders.place("A-103", new DawnDelivery(), new StandardBox(), new SilentNotification());
```

`StandardBox`와 `InsulatedBox`는 둘 다 `Packaging`이라는 포장 역할을 맡을 수 있습니다. 자바는 그 자리에 포장 객체가 왔는지 확인합니다. “새벽 배송에는 보냉 박스를 쓴다”는 쇼핑몰의 규칙은 주문을 작성하는 사람이 매번 챙겨야 합니다.

![A-103 비교도. v1은 세 객체를 각각 선택해 박스만 잘못 고를 수 있고, v2는 새벽 배송 공장 하나에 세 객체를 요청한다.](img/01-dawn-delivery-comparison.png)

## v2 · 주문할 때 공장을 하나 고릅니다

[v2 코드](v2/OrderDemo.java)에서 같은 주문은 이렇게 시작합니다.

```java
orders.place("A-103", new DawnFactory());
```

이번에는 주문 번호 뒤에 **새벽 배송 공장 하나**만 넘깁니다. 공장을 만드는 순간에는 아직 보냉 박스가 없습니다. `OrderService.place()`가 아래 세 줄을 실행할 때 같은 공장에서 객체를 하나씩 받습니다.

```java
Delivery delivery = factory.createDelivery();
Packaging packaging = factory.createPackaging();
Notification notification = factory.createNotification();
```

가운데 줄을 오른쪽부터 읽어 보세요. `factory`는 앞에서 넘긴 `DawnFactory`입니다. 이 공장에 `createPackaging()`을 요청하면 `new InsulatedBox()`로 보냉 박스를 만들어 돌려줍니다. 왼쪽의 `packaging`은 그 박스를 가리키는 변수입니다. 나중에 `packaging.pack()`을 호출하면 보냉 박스로 포장합니다.

### 어떤 코드가 추상 팩토리일까요?

```java
interface DeliveryFactory {
    Delivery createDelivery();
    Packaging createPackaging();
    Notification createNotification();
}
```

- **`interface DeliveryFactory`**가 추상 팩토리입니다. 모든 배송 공장이 제공해야 할 세 가지 기능을 적은 약속입니다. 여기서는 자바의 `interface`로 표현했습니다.
- **`class DawnFactory implements DeliveryFactory`**는 “새벽 배송 공장이 이 약속을 지킵니다”라는 뜻입니다. 이 클래스에 세 메서드의 실제 코드가 들어 있습니다.
- **`@Override`**는 아래 메서드가 약속에 맞게 작성됐는지 자바가 확인하도록 붙이는 표시입니다. 예를 들어 `createPackaging()`의 이름을 잘못 쓰면 컴파일할 때 알려 줍니다.

### UML · 누가 세 객체를 만들까요?

왼쪽의 `«create»` 화살표는 `OrderDemo`에서, 오른쪽은 `DawnFactory`에서 출발합니다. 오른쪽의 빈 삼각형이 달린 점선은 `DawnFactory`가 `DeliveryFactory`의 약속을 지킨다는 뜻입니다. 같은 약속을 지키는 일반·당일 배송 공장도 `OrderService`에 넘길 수 있습니다.

![v1과 v2 클래스 관계. v1에서는 main이 세 객체를 만들고, v2에서는 OrderService가 DeliveryFactory에 요청하면 DawnFactory가 세 객체를 만든다.](img/02-class-diagrams.png)

### 실행 순서 · A-103 한 건 따라가기

`OrderService`는 배송 → 포장 → 알림 순서로 객체를 **만들어 달라고 요청**합니다. 세 객체를 모두 받은 뒤에는 포장 → 배송 → 알림 순서로 **사용**합니다. 그래서 실행 화면에는 포장이 먼저 나옵니다.

![A-103 실행 순서. 주문 처리 코드가 같은 DawnFactory에서 새벽 배송 차량, 보냉 박스, 무음 알림을 받은 뒤 pack, deliver, send를 차례로 호출한다.](img/03-a103-sequence.png)

## 앞에서 배운 팩토리 메서드와 무엇이 다를까요?

| 비교 | [팩토리 메서드 예제](../01-factory-method/README.md) | 추상 팩토리 예제 |
| --- | --- | --- |
| 무엇을 결정할까요? | 접수할 때 어떤 배송 객체를 만들까? | 어떤 배송·포장·알림을 한 조합으로 만들까? |
| 새벽 배송을 어떻게 선택할까요? | `DawnDeliveryOrder`가 부모에게 물려받은 `place()`를 실행합니다. | `OrderService`에 `DawnFactory`를 넘깁니다. |
| 어디서 만들까요? | 자식이 직접 작성한 `createDelivery()`에서 만듭니다. | 전달받은 공장의 세 메서드에서 만듭니다. |

앞 예제에서 주목할 부분은 **자식 클래스가 생성 방법을 정하는 것**이고, 이번 예제에서는 **서로 어울려야 하는 객체를 한 공장에 맡기는 것**입니다. 메서드 개수만으로 두 패턴을 구분하기는 어렵습니다.

## 장단점과 사용 기준

- **장점** — 주문하는 쪽에서 박스만 잘못 고르는 실수가 줄어듭니다. 새벽 배송 포장을 바꿀 때는 `DawnFactory.createPackaging()` 한 곳에서 바꿀 수 있습니다.
- **주의할 점** — 공장 안에서 일반 박스를 잘못 반환해도 컴파일됩니다. 조합을 확인할 곳이 각 공장으로 모이므로 공장별 결과를 위 표와 대조해 보세요.
- **단점** — 배송 유형마다 공장 클래스가 늘어납니다. 모든 배송에 송장 생성 기능까지 추가하려면 `DeliveryFactory`에 메서드를 추가하고 기존 공장 세 곳에도 각각 구현해야 합니다.

배송·포장·알림이 늘 한 묶음으로 바뀐다면 v2가 유용합니다. 고객이 세 항목을 자유롭게 조합할 수 있는 쇼핑몰이라면 v1처럼 각각 선택하는 방식이 더 자연스럽습니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 실행합니다. 실제 배송이나 알림 발송은 콘솔 출력으로 표현합니다.

```sh
cd 01-creational/02-abstract-factory
javac -encoding UTF-8 -d out v1/OrderDemo.java v2/OrderDemo.java
java -cp out abstractfactory.v1.OrderDemo
java -cp out abstractfactory.v2.OrderDemo
```

두 버전 모두 다음과 같이 출력합니다.

```text
주문 A-101
  포장 | 일반 박스
  배송 | 택배
  알림 | 문자 메시지
주문 A-102
  포장 | 간편 포장
  배송 | 오토바이 퀵
  알림 | 실시간 알림
주문 A-103
  포장 | 보냉 박스
  배송 | 새벽 배송 차량
  알림 | 무음 알림
```

### 한 줄 실습 · A-103을 일반 배송으로 바꾸면?

v2의 `main()`에서 마지막 주문을 아래처럼 바꾸고 다시 컴파일해 보세요. 실행하기 전에 포장과 알림도 어떻게 바뀔지 예상해 보세요.

```java
orders.place("A-103", new StandardFactory());
```

<details>
<summary>예상 결과 확인하기</summary>

```text
주문 A-103
  포장 | 일반 박스
  배송 | 택배
  알림 | 문자 메시지
```

주문 번호는 A-103 그대로입니다. `place()` 안의 세 요청을 모두 `StandardFactory`가 받으므로 포장과 알림도 일반 배송에 맞춰 바뀝니다.

</details>
