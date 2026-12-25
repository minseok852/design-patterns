# 복합체 패턴 · 단일 상품과 세트 상품의 가격 계산

게이밍 키보드를 따로 살 수도 있고, 마우스와 헤드셋을 묶은 주변기기 세트로 살 수도 있습니다. 이번에는 이 세트에 모니터와 의자까지 넣어 **게이밍 풀세트**를 판매합니다. 장바구니가 가격을 표시하려면 세트가 몇 단계로 묶여 있는지까지 알아야 할까요?

**복합체(Composite) 패턴**은 단일 상품과 여러 상품을 묶은 세트에 같은 방식으로 요청할 수 있게 하는 구조 패턴입니다. 이 예제에서 장바구니는 어느 쪽에든 `getPrice()`로 가격을 묻습니다. 단일 상품은 자기 가격을, 세트는 안에 든 상품들의 가격을 더한 값을 돌려줍니다.

## 그림으로 먼저 계산해 보기

구성 상품은 각각 한 개씩 들어 있고 세트 할인은 없습니다. 그림 아래에서 위로 올라가며 두 세트의 가격을 계산해 보세요.

![재귀 합산 과정. 키보드 10만 원, 마우스 5만 원, 헤드셋 8만 원을 더한 주변기기 세트 23만 원이 모니터 30만 원, 의자 20만 원과 합쳐져 풀세트 73만 원이 됩니다.](img/01-recursive-pricing.png)

| 가격을 묻는 대상 | 직접 들어 있는 상품 | 돌려주는 가격 |
| --- | --- | ---: |
| 게이밍 키보드 | 단일 상품 | 100,000원 |
| 게이밍 주변기기 세트 | 키보드 + 마우스 + 헤드셋 | 230,000원 |
| 게이밍 풀세트 | 모니터 + 의자 + 주변기기 세트 | 730,000원 |

풀세트 입장에서 주변기기 세트는 **23만 원짜리 구성 상품 하나**입니다. 키보드, 마우스, 헤드셋 값은 그 안에 이미 포함돼 있습니다.

## v1 · 장바구니가 상품 종류를 구분합니다

[v1 코드](v1/ProductDemo.java)의 `ShoppingCart`에서 `instanceof`를 찾아보세요. 이 키워드는 지금 꺼낸 객체가 어떤 타입인지 확인합니다. 아래는 세트의 구성 상품을 하나씩 꺼내 가격을 더하는 부분입니다.

```java
if (item instanceof Product product) {
    total += product.getPrice();
} else if (item instanceof ProductSet nestedSet) {
    total += calculateSetPrice(nestedSet);
}
```

- 모니터처럼 단일 상품이면 `product`라는 이름으로 그 상품을 사용하고 가격을 바로 더합니다.
- 주변기기 세트이면 `nestedSet`이라는 이름으로 그 세트를 사용합니다. 장바구니가 `calculateSetPrice()`를 다시 호출해 안쪽 합계를 구합니다.

이렇게 메서드가 자기 자신을 다시 호출하는 것을 **재귀 호출**이라고 합니다. v1도 재귀 덕분에 여러 단계의 세트를 계산합니다. 다만 장바구니가 가격을 처음 조회할 때도, 세트 안을 살펴볼 때도 상품 종류를 확인합니다. 새로운 종류의 상품이 생기면 두 곳의 조건문을 함께 살펴봐야 합니다.

## v2 · 상품에 가격을 물어봅니다

[v2 코드](v2/ProductDemo.java)에서는 단일 상품과 세트 상품이 다음 두 가지를 공통으로 약속합니다.

```java
interface ProductComponent {
    String getName();
    int getPrice();
}
```

`Product`와 `ProductSet`은 둘 다 `implements ProductComponent`라고 선언하고 이 두 메서드를 작성합니다. 이제 장바구니는 `ProductComponent` 타입으로 상품을 받아 `item.getName()`과 `item.getPrice()`를 호출하면 됩니다.

### UML · 세트 안에 다른 세트가 들어가는 이유

오른쪽 그림에서 `ProductSet`과 `ProductComponent` 사이의 선 두 개를 따라가 보세요. **빈 삼각형 점선**은 세트 자체도 상품이라는 뜻입니다. **오른쪽 실선**은 세트가 여러 상품을 안에 보관한다는 뜻입니다.

![클래스 관계 비교. v1의 장바구니는 Product와 ProductSet을 구분해 계산합니다. v2의 장바구니는 ProductComponent를 사용하고, 두 상품 클래스가 getPrice를 각각 구현합니다.](img/02-class-diagrams.png)

| 패턴에서 부르는 이름 | 예제 코드 | 맡은 일 |
| --- | --- | --- |
| Component · 공통 구성 요소 | `ProductComponent` | 모든 상품이 이름과 가격을 제공하도록 약속합니다. |
| Leaf · 잎 | `Product` | 더 들어갈 하위 상품이 없어 저장된 가격을 바로 반환합니다. |
| Composite · 복합체 | `ProductSet` | 구성 상품들을 보관하고 각 상품이 돌려준 가격을 더합니다. |
| Client · 사용하는 쪽 | `ShoppingCart` | 전달받은 상품에 이름과 가격을 묻고 출력합니다. |

`List<ProductComponent>`는 이 약속을 지키는 객체를 담는 목록입니다. 아래 두 번째 목록의 `monitor`와 `chair`는 단일 상품이고, `accessories`는 세트입니다. 세 객체 모두 같은 약속을 지키므로 한 목록에 넣을 수 있습니다.

```java
ProductSet accessories = new ProductSet("게이밍 주변기기 세트",
        List.of(keyboard, mouse, headset));

ProductSet fullSet = new ProductSet("게이밍 풀세트",
        List.of(monitor, chair, accessories));
```

### 단일 상품과 세트에서 같은 메서드가 다르게 동작하는 원리

단일 상품의 `getPrice()`는 저장해 둔 가격을 반환합니다. 예를 들어 키보드에서는 `100_000`을 돌려주면 그 호출이 끝납니다.

```java
public int getPrice() {
    return price;
}
```

세트 상품의 `getPrice()`는 구성 상품을 하나씩 꺼내 가격을 더합니다.

```java
public int getPrice() {
    int total = 0;
    for (ProductComponent item : items) {
        total += item.getPrice();
    }
    return total;
}
```

- `for (ProductComponent item : items)`는 목록의 상품을 앞에서부터 하나씩 꺼내 이번에 꺼낸 상품을 `item`이라고 부르는 구문입니다.
- `total += item.getPrice();`는 `total = total + item.getPrice();`와 같은 뜻입니다.
- 같은 `item.getPrice()`라도 실제 객체가 모니터면 `Product`의 코드가, 주변기기 세트면 `ProductSet`의 코드가 실행됩니다. 이것이 **다형성**입니다.

## 실행 순서 · 안쪽 세트도 0원부터 더하면 앞의 50만 원은요?

**풀세트의 50만 원은 그대로 남아 있습니다.** `total`은 메서드 안에서 만든 지역 변수입니다. 메서드를 호출할 때마다 그 호출에서 쓸 `total`이 따로 생깁니다.

![v2 실행 순서. 풀세트가 50만 원까지 합산하고 주변기기 세트에 가격을 묻습니다. 주변기기 세트가 0원부터 합산해 23만 원을 반환하면 풀세트가 계산을 이어 73만 원을 반환합니다.](img/03-price-sequence.png)

| 실행 시점 | 풀세트의 `total` | 주변기기 세트의 `total` |
| --- | ---: | ---: |
| 모니터와 의자를 더한 직후 | 500,000원 | 호출 전 |
| 주변기기 세트 계산 시작 | 500,000원에서 대기 | 0원 |
| 키보드, 마우스, 헤드셋 합산 | 500,000원에서 대기 | 100,000원 → 150,000원 → 230,000원 |
| 주변기기 세트가 가격을 반환한 뒤 | 500,000원 + 230,000원 = **730,000원** | 호출 종료 |

안쪽에서 단일 상품을 만나면 가격을 곧바로 돌려줍니다. 세트는 자기 목록을 끝까지 돌면 합계를 반환합니다. 이 예제에서 빈 세트는 반복문을 한 번도 실행하지 않아 0원을 반환합니다.

## 복합체 패턴의 장단점

### 장점

- **사용하는 쪽이 단순해집니다.** 장바구니와 상품 상세 페이지가 모두 `getPrice()`로 가격을 조회할 수 있습니다.
- **중첩된 세트에 같은 계산을 재사용합니다.** 풀세트를 더 큰 세트에 넣어도 기존 세트의 가격 계산 방식을 그대로 사용합니다.
- **새 상품의 계산 규칙을 해당 상품에 둘 수 있습니다.** 예를 들어 정액 할인이 있는 세트가 `ProductComponent`를 구현하면 장바구니는 같은 방식으로 할인가를 조회합니다.

### 단점

- **호출 경로를 따라가야 합니다.** 가격이 예상과 다르면 어떤 세트에서 어느 구성 상품의 가격을 더했는지 확인해야 합니다.
- **공통 기능을 고르는 데 주의가 필요합니다.** 키보드에 하위 상품을 추가하는 동작은 어색합니다. 그래서 공통 약속에는 이름과 가격 조회만 넣고 구성 목록은 `ProductSet`이 관리합니다.
- **중첩이 지나치게 깊으면 재귀 호출이 쌓입니다.** 실행 중에 구성을 바꿀 수 있게 확장한다면 세트가 자기 자신을 직간접적으로 포함하는 순환도 막아야 합니다. 이 예제는 생성할 때 `List.copyOf(items)`로 구성 목록을 확정합니다.

[브리지 패턴](../02-bridge/README.md)에서는 알림 종류와 전송 방식을 따로 확장하기 위해 두 객체를 연결했습니다. 복합체는 키보드 한 개와 여러 단계의 세트에 **똑같이 가격을 물을 수 있도록** 공통 인터페이스를 둡니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 실행하세요.

```sh
cd 02-structural/03-composite
javac -encoding UTF-8 -d out v1/ProductDemo.java v2/ProductDemo.java
java -cp out composite.v1.ProductDemo
java -cp out composite.v2.ProductDemo
```

두 버전 모두 아래 세 가지 가격을 각각 조회합니다.

```text
게이밍 키보드 | 100,000원
게이밍 주변기기 세트 | 230,000원
게이밍 풀세트 | 730,000원
```

### 실습 · 세트를 한 단계 더 묶어 보기

두 버전의 `main()`에서 `cart.printPrice(fullSet);` 바로 아래에 다음 코드를 넣고 다시 컴파일해 보세요. 장바구니와 세트의 계산 코드를 고치지 않아도 가격을 구할 수 있을까요?

```java
Product webcam = new Product("웹캠", 70_000);
ProductSet streamingSet = new ProductSet("방송용 세트", List.of(fullSet, webcam));
cart.printPrice(streamingSet);
```

<details>
<summary>실행 결과와 이유 확인하기</summary>

두 버전 모두 마지막 줄에 `방송용 세트 | 800,000원`이 출력됩니다. 풀세트 73만 원에 웹캠 7만 원을 더한 결과입니다. v1에서는 장바구니의 `calculateSetPrice()`가, v2에서는 세트 자체의 `getPrice()`가 재귀 호출을 담당합니다.

</details>
