# 데코레이터 패턴 · 머그컵에 선물 옵션 추가하기

10,000원짜리 머그컵에 선물 포장과 메시지 카드를 추가하면 13,000원입니다. 결제 직전에 고객이 **“쇼핑백도 하나 주세요”**라고 합니다. 500원짜리 옵션 하나를 추가하려면 머그컵의 가격 계산 코드까지 고쳐야 할까요?

**데코레이터(Decorator) 패턴**은 기존 객체를 다른 객체로 감싸 기능을 덧붙이는 구조 패턴입니다. 여기서 ‘감싼다’는 말은 **새 옵션 객체가 안쪽 상품 하나를 기억해 두고, 그 상품에 먼저 물어본 뒤 자기 몫을 더한다**는 뜻입니다.

## 그림으로 먼저 보기

왼쪽에서 가장 안쪽의 머그컵을 찾아보세요. 오른쪽에서는 한 겹씩 바깥으로 나올 때마다 얼마가 더해지는지 볼 수 있습니다.

![머그컵 10,000원을 선물 포장으로 감싸면 12,000원, 메시지 카드까지 감싸면 13,000원, 쇼핑백까지 감싸면 13,500원입니다.](img/01-wrapped-pricing.png)

두 버전 모두 같은 가격을 출력합니다. 차이는 **누가 쇼핑백 가격을 알고 있는가**입니다. [v1](v1/MugDemo.java)에서는 머그컵이 알고, [v2](v2/MugDemo.java)에서는 쇼핑백 객체가 압니다.

## v1 · 머그컵이 선택한 옵션을 확인합니다

[v1 코드](v1/MugDemo.java)에서 `mug.addShoppingBag()`을 호출하면 머그컵 안의 `shoppingBag` 값이 `false`(미선택)에서 `true`(선택)로 바뀝니다. 머그컵은 이 값을 두 곳에서 확인합니다.

```java
// getDescription() 안에서 상품 설명을 만듭니다.
if (shoppingBag) {
    description += " + 쇼핑백";
}

// getPrice() 안에서 가격을 계산합니다.
if (shoppingBag) {
    price += 500;
}
```

`price += 500`은 `price = price + 500`과 같습니다. 문자열에 `+=`를 쓰면 뒤에 글자를 이어 붙입니다.

옵션이 적으면 한 클래스에서 전체 계산을 볼 수 있어 편리합니다. 다만 가격 쪽에만 조건문을 추가하면 고객은 500원을 더 내고도 영수증에서 쇼핑백을 찾을 수 없습니다. 새 옵션을 넣을 때마다 두 메서드를 함께 확인해야 합니다.

## v2 · 선택한 옵션으로 상품을 감쌉니다

[v2 코드](v2/MugDemo.java)의 `main()`에서 상품을 만드는 줄만 모아 보면 다음과 같습니다. 각 줄의 괄호 안에 바로 앞의 상품이 들어갑니다.

```java
Product mug = new Mug();
Product wrapped = new GiftWrapDecorator(mug);
Product withCard = new MessageCardDecorator(wrapped);
Product withBag = new ShoppingBagDecorator(withCard);
```

마지막 줄은 `withCard`를 보관하는 새 쇼핑백 객체를 만듭니다. 이때 500원을 미리 더해 저장하지 않습니다. **나중에 가격을 물어볼 때** 안쪽 상품의 가격을 받아 500원을 더합니다.

그래서 `withBag.getPrice()`는 13,500원이고, `withCard.getPrice()`는 여전히 13,000원입니다. 처음의 `mug`도 그대로 남아 있어 `new EngravingDecorator(mug)`로 **각인만** 추가한 머그컵을 따로 만들 수 있습니다.

### UML · 어떻게 옵션이 다른 옵션을 감쌀 수 있을까요?

머그컵과 옵션은 모두 `Product`라는 공통 약속을 지킵니다. 상품 설명을 묻는 `getDescription()`과 가격을 묻는 `getPrice()`에 답할 수 있다는 약속입니다.

![v1과 v2 UML 클래스 다이어그램. v1은 Mug가 옵션 정보를 관리합니다. v2는 Mug와 ProductDecorator가 Product를 구현하고, 네 옵션이 ProductDecorator를 상속받습니다.](img/02-class-diagrams.png)

오른쪽 그림에서 `ProductDecorator`와 `Product`를 연결하는 선 두 개가 핵심입니다.

- **빈 삼각형이 달린 점선**은 옵션 자신도 상품처럼 설명과 가격을 알려 줄 수 있다는 뜻입니다.
- **파란 실선 화살표**는 옵션이 안쪽에 상품 하나를 보관한다는 뜻입니다. 그 자리에 머그컵도, 이미 옵션으로 감싼 상품도 들어갈 수 있습니다.

| 패턴에서 부르는 이름 | 예제 코드 | 맡은 일 |
| --- | --- | --- |
| Component · 공통 약속 | `Product` | 상품의 설명과 가격을 조회하는 방법을 정합니다. |
| ConcreteComponent · 기본 상품 | `Mug` | “머그컵”과 10,000원을 돌려줍니다. |
| Decorator · 공통 부모 | `ProductDecorator` | 안쪽 상품을 보관하고 두 요청을 전달합니다. |
| ConcreteDecorator · 개별 옵션 | `GiftWrapDecorator`, `MessageCardDecorator`, `EngravingDecorator`, `ShoppingBagDecorator` | 각자 옵션 이름과 요금을 덧붙입니다. |
| Client · 사용하는 쪽 | `MugDemo` | `main()`에서 조합을 정하고 `printPrice()`로 출력합니다. |

### 부모에게 물려받은 일과 쇼핑백이 직접 하는 일

먼저 부모인 `ProductDecorator`의 가격 조회 부분입니다. `product`는 생성할 때 넘겨받은 안쪽 상품입니다.

```java
@Override
public int getPrice() {
    return product.getPrice();
}
```

자식인 `ShoppingBagDecorator`는 부모의 전달 기능을 사용하고, 돌려받은 가격에 쇼핑백 요금을 더합니다.

```java
@Override
public int getPrice() {
    return super.getPrice() + 500;
}
```

| 코드에서 만나는 표현 | 머그컵 예시로 읽기 |
| --- | --- |
| `interface Product`와 `implements Product` | 앞은 공통 약속을 정하고, 뒤는 그 약속을 지키겠다고 선언합니다. |
| `abstract class ProductDecorator` | 옵션들이 공통 기능을 물려받는 부모입니다. 이 클래스 자체는 `new`로 만들 수 없습니다. |
| `extends ProductDecorator` | 쇼핑백이 부모의 기능을 물려받습니다. |
| `private final Product product` | 부모 클래스 안에서 사용하는 변수입니다. 한 번 정한 안쪽 상품을 다른 상품으로 바꿀 수 없습니다. |
| `super(product)` | 쇼핑백을 만들 때 부모의 생성자에 안쪽 상품을 넘깁니다. |
| `super.getPrice()` | 가격을 물을 때 부모의 메서드를 실행합니다. 부모가 안쪽 상품에 가격을 물어봅니다. |
| `@Override` | 부모나 인터페이스에 있는 메서드를 다시 작성한다는 표시입니다. 이름이나 매개변수를 잘못 쓰면 컴파일할 때 알려 줍니다. |

## 실행 순서 · 쇼핑백이 받은 13,000원은 어디서 왔을까요?

`printPrice(withBag)`은 설명을 구한 다음 가격을 묻습니다. 그림에서는 가격을 묻는 부분만 따라갑니다. 각 옵션이 부모의 메서드를 거쳐 안쪽 상품에 요청하는 과정을 화살표 하나로 표시했습니다.

![실행 순서. 쇼핑백에서 메시지 카드, 선물 포장, 머그컵 순으로 가격을 묻습니다. 반환할 때 10,000원에 2,000원, 1,000원, 500원을 차례로 더합니다.](img/03-price-sequence.png)

**먼저 호출된 쇼핑백이 마지막에 500원을 더합니다.** `super.getPrice() + 500`을 계산하려면 먼저 왼쪽의 결과가 필요하기 때문입니다. 안쪽으로 계속 들어가다 보면 머그컵이 바로 10,000원을 돌려줍니다. 그때부터 기다리던 옵션들이 하나씩 계산을 마칩니다.

설명도 같은 순서로 돌아옵니다. 머그컵이 돌려준 `"머그컵"` 뒤에 선물 포장, 메시지 카드, 쇼핑백 이름이 차례로 붙습니다.

## 쇼핑백 옵션을 새로 추가한다면?

두 파일에는 쇼핑백 기능까지 구현돼 있습니다. 코드에서 **`[쇼핑백 추가`** 를 검색하면 그림의 단계에 해당하는 줄을 찾을 수 있습니다.

![쇼핑백 추가 전후 비교. v1은 Mug의 선택 상태, 설명, 가격을 고치고 main에서 선택합니다. v2는 ShoppingBagDecorator를 추가하고 main에서 기존 상품을 감쌉니다.](img/04-shopping-bag.png)

| 변경할 곳 | v1 | v2 |
| --- | --- | --- |
| 선택 여부 | `Mug`에 `shoppingBag` 변수와 `addShoppingBag()` 추가 | 쇼핑백 객체로 감싸면 선택한 상태 |
| 이름과 요금 | `Mug`의 설명과 가격 메서드 각각 수정 | 새 `ShoppingBagDecorator`에 두 동작 작성 |
| `main()`에서 선택 | `mug.addShoppingBag();` | `Product withBag = new ShoppingBagDecorator(withCard);` |

**두 버전 모두 옵션을 선택하는 코드는 바뀝니다.** v2의 장점은 쇼핑백을 추가해도 기존 `Mug`, 선물 포장, 메시지 카드, 각인 클래스의 코드를 그대로 쓸 수 있다는 점입니다.

## 데코레이터 패턴의 장단점

### 장점

- **새 옵션의 영향을 좁힐 수 있습니다.** 쇼핑백 요금이 700원으로 바뀌면 쇼핑백 클래스에서 고칠 수 있습니다.
- **원하는 조합을 만들 수 있습니다.** 같은 머그컵에서 포장과 카드를 선택한 조합, 각인만 선택한 조합을 따로 만들 수 있습니다.
- **옵션을 재사용할 수 있습니다.** 텀블러도 `Product`를 구현하고 포장 방식과 가격이 같다면 기존 선물 포장 클래스를 사용할 수 있습니다.

### 단점

- **클래스가 늘어납니다.** 고정된 옵션이 한두 개뿐이라면 v1의 조건문이 더 읽기 쉬울 수 있습니다.
- **순서에 주의해야 합니다.** 정액 옵션끼리는 순서를 바꿔도 합계가 같지만, 10% 할인과 포장을 함께 적용하면 포장비도 할인되는지가 달라집니다.
- **중복 선택을 따로 관리해야 합니다.** v1에서 쇼핑백을 두 번 선택해도 값은 `true`입니다. v2에서는 두 번 감싸면 1,000원이 붙습니다. 한 개만 허용하려면 선택 단계에서 중복을 막아야 합니다.

[복합체 패턴](../03-composite/README.md)의 세트는 여러 상품의 가격을 모아 합산했습니다. 데코레이터의 옵션은 **바로 안쪽 상품 하나**의 가격을 받아 자기 요금을 더합니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 실행하세요.

```sh
cd 02-structural/04-decorator
javac -encoding UTF-8 -d out v1/MugDemo.java v2/MugDemo.java
java -cp out decorator.v1.MugDemo
java -cp out decorator.v2.MugDemo
```

두 버전 모두 아래와 같이 출력합니다. 마지막 줄은 각인만 선택한 별도의 조합입니다.

```text
머그컵 | 10,000원
머그컵 + 선물 포장 | 12,000원
머그컵 + 선물 포장 + 메시지 카드 | 13,000원
머그컵 + 선물 포장 + 메시지 카드 + 쇼핑백 | 13,500원
머그컵 + 이니셜 각인 | 13,000원
```

### 실습 · 쇼핑백 안에 무엇을 넣었나요?

v2의 `main()`에서 `new ShoppingBagDecorator(withCard)`를 `new ShoppingBagDecorator(mug)`로 바꾸고 다시 컴파일해 보세요. 네 번째 줄에서 어떤 옵션이 사라질까요?

<details>
<summary>결과와 이유 확인하기</summary>

네 번째 줄은 `머그컵 + 쇼핑백 | 10,500원`입니다. 쇼핑백이 기본 머그컵에 바로 가격을 물어보므로 선물 포장과 메시지 카드 비용이 빠집니다. 세 번째 줄의 `withCard`는 여전히 13,000원입니다.

</details>
