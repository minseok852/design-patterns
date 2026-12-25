# 팩토리 메서드 · 쇼핑몰 배송 접수

일반 배송(택배)과 당일 배송(퀵)을 제공하던 쇼핑몰에 새벽 배송을 추가했습니다. 세 배송의 접수 순서는 같습니다.

**주문 번호 확인 → 배송 객체 만들기 → 해당 객체에 배송 요청하기**

## v1 · 접수 메서드가 배송 객체를 직접 고른다

[v1 코드](v1/DeliveryDemo.java)에서 `A-101` 주문을 따라가 보세요. `main`은 주문 번호와 함께 일반 배송을 뜻하는 `STANDARD`를 넘깁니다. 접수 메서드 `place`는 아래 표를 코드로 옮긴 `switch`를 보고 객체를 만듭니다.

| 고객의 선택 | 만드는 객체 | 요청할 배송 |
| --- | --- | --- |
| 일반 배송 (`STANDARD`) | `new ParcelDelivery()` | 택배 |
| 당일 배송 (`SAME_DAY`) | `new QuickDelivery()` | 퀵 |
| 새벽 배송 (`DAWN`) | `new DawnDelivery()` | 새벽 배송 |

배송 종류와 객체의 대응 관계가 한눈에 보입니다. 이 표가 접수 메서드 안에 있으므로 새 배송 유형을 지원할 때마다 해당 메서드에 조건을 추가합니다.

## 그림을 보기 전에 · 새벽 배송 코드 한 줄 읽기

```java
new DawnDeliveryOrder().place("A-103");
```

왼쪽의 `new DawnDeliveryOrder()`는 새벽 배송을 **접수할 객체**를 만듭니다. 오른쪽의 `place("A-103")`는 그 객체에게 **“A-103 주문을 접수해 줘”**라고 요청합니다. 그런데 `DawnDeliveryOrder` 코드를 찾아보면 `place()`가 없습니다. 어떻게 호출할 수 있을까요?

```java
class DawnDeliveryOrder extends DeliveryOrder {
    @Override
    Delivery createDelivery() {
        return new DawnDelivery();
    }
}
```

- **`extends DeliveryOrder`**는 공통 접수 클래스인 `DeliveryOrder`에서 기능을 물려받는다는 뜻입니다. 그래서 새벽 배송 접수 객체도 부모 클래스에 이미 작성된 `place()`를 쓸 수 있습니다. 이렇게 물려받는 것을 **상속**이라고 합니다.
- 부모에 적힌 **`abstract Delivery createDelivery();`**는 “배송 객체 하나를 돌려줘”라는 약속입니다. 끝에 `;`만 있고 실행할 코드가 없습니다. 위 예제에서는 자식 클래스가 `return new DawnDelivery();`로 그 내용을 채웁니다. 부모 선언의 `abstract class`는 이런 미완성 부분을 둘 수 있다는 뜻이고, `new DeliveryOrder()`로 부모 객체를 직접 만들 수는 없습니다.
- **`@Override`**는 “바로 아래 메서드는 부모 쪽에 선언된 메서드에 맞춰 작성했습니다”라는 표시입니다. 자바는 메서드 이름이나 매개변수가 어긋나면 컴파일할 때 알려줍니다. 실제로 새벽 배송 객체를 만드는 줄은 `return new DawnDelivery();`입니다.
- 부모의 **`final void place(...)`**에서 `final`은 자식이 이 메서드를 물려받아 호출할 수 있지만 내용을 다시 정의할 수는 없다는 뜻입니다. 이 예제에서는 모든 배송이 **주문 번호 확인 → 배송 객체 만들기 → 배송 요청** 순서를 따르도록 했습니다.

다음 그림에서는 두 이름부터 구별해 보세요. **`DawnDeliveryOrder`는 주문을 접수**하고, 그 안에서 만든 **`DawnDelivery`는 실제 배송 요청을 처리**합니다.

## v2 · 접수 유형마다 배송 객체를 만드는 방법을 정한다

[v2 코드](v2/DeliveryDemo.java)에서 같은 `A-101` 주문은 `new StandardDeliveryOrder().place("A-101")`로 시작합니다.

1. 일반 배송 접수 객체인 `StandardDeliveryOrder`가 부모 클래스 `DeliveryOrder`에서 물려받은 `place`를 실행합니다.
2. `place`가 주문 번호를 확인하고 **`createDelivery()`** 를 호출합니다. 일반 배송 접수 객체에서 실행 중이므로 `StandardDeliveryOrder`에 적힌 구현이 택배 객체를 만들어 돌려줍니다.
3. `place`가 돌려받은 객체에 `request("A-101")`을 호출합니다. 당일 배송 접수로 시작하면 같은 자리에 퀵 객체가 들어옵니다.

여기서 **`createDelivery()`가 팩토리 메서드**입니다. 부모 클래스는 배송 객체가 필요한 시점에 이 메서드를 호출하고, 각 자식 클래스는 메서드를 재정의해 만들 객체를 정합니다.

### v1과 v2의 클래스 관계

이 UML에서 상자 하나는 코드에 나오는 클래스나 타입 하나입니다. 처음에는 **“누가 `new DawnDelivery()`를 실행할까?”**라는 질문으로 `«create»` 화살표 하나만 따라가 보세요. 왼쪽(v1)의 출발점은 공통 접수를 맡은 `DeliveryOrder`이고, 오른쪽(v2)의 출발점은 새벽 배송 접수를 맡은 `DawnDeliveryOrder`입니다. 오른쪽 그림에서 자식과 부모를 잇는 빈 삼각형 실선은 위에서 본 `extends`입니다.

![v1과 v2의 UML 클래스 다이어그램. v1에서는 DeliveryOrder가, v2에서는 자식 클래스 DawnDeliveryOrder가 DawnDelivery를 생성한다.](img/02-class-diagrams.png)

## 새벽 배송 주문 A-103을 추가하면서 고친 곳

그림 위쪽은 일반·당일 배송만 지원하던 코드이고, 아래쪽은 새벽 배송을 추가한 코드입니다. v1의 `case DAWN`과 v2의 `DawnDeliveryOrder`가 각각 어디에 들어가는지 비교해 보세요.

![새벽 배송 추가 전후 비교. v1은 enum과 switch를 수정하고 v2는 접수 클래스를 추가한다. 두 버전 모두 DawnDelivery와 주문 접수 한 줄을 추가한다.](img/01-dawn-delivery-changes.png)

**공통 변경** · 두 버전 모두 실제 새벽 배송 요청을 담당하는 클래스를 추가했습니다.

```java
class DawnDelivery implements Delivery {
    @Override
    public void request(String orderId) {
        System.out.println(orderId + " | 새벽 배송 요청");
    }
}
```

**v1** · 배송 종류 목록에 `DAWN`을 넣고 기존 `place()`의 분기를 늘렸습니다. 아래에서 `+`는 추가한 줄, `-`는 교체한 줄입니다.

```diff
 enum DeliveryType {
-    STANDARD, SAME_DAY
+    STANDARD, SAME_DAY, DAWN
 }

     Delivery delivery = switch (type) {
         case STANDARD -> new ParcelDelivery();
         case SAME_DAY -> new QuickDelivery();
+        case DAWN -> new DawnDelivery();
     };
```

**v2** · 새벽 배송용 접수 클래스를 추가했습니다. 부모의 `place()`가 `createDelivery()`를 호출하면 이 클래스가 새벽 배송 객체를 돌려줍니다.

```java
class DawnDeliveryOrder extends DeliveryOrder {
    @Override
    Delivery createDelivery() {
        return new DawnDelivery();
    }
}
```

마지막으로 두 버전의 `main`에 주문을 한 줄씩 추가했습니다.

| 버전 | A-103 접수 코드 |
| --- | --- |
| v1 | `reception.place("A-103", DeliveryType.DAWN);` |
| v2 | `new DawnDeliveryOrder().place("A-103");` |

## A-103 실행 순서 따라가기

v2에서 `main()`이 `new DawnDeliveryOrder().place("A-103")`를 호출한 순간부터 아래로 읽어 보세요. 가운데 선은 **하나의 접수 객체**입니다. 이 객체가 부모에게 물려받은 `place()`를 실행하다가 자신의 `createDelivery()`를 호출합니다. 오른쪽에 새로 생긴 `DawnDelivery` 객체가 마지막 `request("A-103")` 호출을 받아 결과를 출력합니다.

![A-103 실행 순서. place 호출, 주문 번호 확인, createDelivery 호출, DawnDelivery 생성과 반환, request 호출 순서로 새벽 배송을 요청한다.](img/03-a103-sequence.png)

## 팩토리 메서드의 장단점

두 버전 모두 `A-103 | 새벽 배송 요청`을 출력합니다. 그렇다면 v2에서 접수 클래스를 하나 더 만든 보람은 어디에 있을까요?

### 장점

- **새 배송을 추가할 때 공통 접수 코드를 그대로 쓸 수 있습니다.** v1에서는 `place()`의 `switch`에 `case DAWN`을 추가했습니다. v2에서는 `DawnDeliveryOrder`가 부모의 `place()`를 물려받으므로 주문 번호 확인부터 배송 요청까지 기존 절차를 그대로 따릅니다.
- **특정 배송 객체를 만드는 방법이 바뀌면 고칠 곳이 분명합니다.** 예를 들어 새벽 배송 객체를 만들 때만 물류센터 코드를 넘겨야 한다면, 그 코드를 넘기는 일은 `DawnDeliveryOrder.createDelivery()`가 맡습니다. 일반·당일 배송 접수 코드는 영향을 받지 않습니다.

### 단점

- **관리할 클래스가 늘어납니다.** 새벽 배송 처리를 맡는 `DawnDelivery`는 두 버전 모두 필요합니다. v2에서는 이 객체를 만들어 돌려주는 한 줄을 위해 `DawnDeliveryOrder`도 추가했습니다.
- **실행 순서를 파악하려면 여러 클래스를 오가야 합니다.** v1은 `place()`의 `switch`만 읽으면 어떤 배송 객체를 만드는지 알 수 있습니다. v2는 `main()`에서 선택한 접수 클래스와 부모의 `place()`, 자식의 `createDelivery()`를 함께 읽어야 합니다.

### 언제 쓰면 좋을까요?

**접수 순서는 같고 배송 종류가 자주 늘어나거나, 배송마다 객체를 준비하는 방법이 달라진다면** v2가 유용합니다. 지금처럼 각 객체를 만드는 코드가 한 줄이고 앞으로도 배송 종류가 거의 바뀌지 않는다면 v1이 더 간단합니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 다음 명령을 실행하세요.

```sh
cd 01-creational/01-factory-method
javac -encoding UTF-8 -d out v1/DeliveryDemo.java v2/DeliveryDemo.java
java -cp out v1.DeliveryDemo
java -cp out v2.DeliveryDemo
```

두 버전은 각각 같은 결과를 출력합니다.

```text
A-101 | 택배 배송 요청
A-102 | 퀵 배송 요청
A-103 | 새벽 배송 요청
```
