# 퍼사드 패턴 · 쇼핑몰 주문하기

100,000원짜리 운동화 한 켤레를 주문하면 다음 주문에 쓸 할인 쿠폰을 한 장 주기로 했습니다. 상품 상세 화면과 장바구니에서는 쿠폰이 잘 나오는데, **재주문한 고객만 쿠폰을 못 받았다면** 어디를 확인해야 할까요?

[**v1**](v1/OrderDemo.java)에서는 세 화면이 주문 절차를 각자 관리합니다. 재주문 화면에 쿠폰 발급 한 줄을 빠뜨리면 이런 일이 생깁니다. [**v2**](v2/OrderDemo.java)에서는 세 화면 모두 `OrderFacade`에 주문을 요청합니다. 공통 주문 절차에 쿠폰 발급을 한 번만 작성하면 됩니다.

**퍼사드(Facade) 패턴**은 여러 기능을 사용하기 쉽게 하나의 창구를 제공하는 구조 패턴입니다. 이 예제에서 화면이 알아야 할 주문 방법은 `facade.order(price)` 한 줄입니다. 재고 확인부터 주문 완료 알림까지 어떤 서비스를 어떤 순서로 부를지는 `OrderFacade`가 정합니다.

## 쿠폰 발급을 추가하면 어디를 고칠까요?

두 버전 모두 쿠폰 발급까지 구현해 두었습니다. 아래 그림에서 주황색과 초록색 상자는 쿠폰 발급을 추가하기 위해 수정한 기존 클래스입니다.

![쿠폰 발급 추가 비교. 두 버전 모두 CouponService를 추가합니다. v1은 세 화면의 order에 각각 발급 코드를 넣고, v2는 OrderFacade의 order 한 곳에 넣습니다.](img/01-coupon-change.png)

| 변경 사항 | v1 · 화면이 직접 처리 | v2 · 퍼사드에 요청 |
| --- | --- | --- |
| 새로 만드는 클래스 | `CouponService` | `CouponService` |
| 기존 클래스 중 수정할 곳 | `ProductDetailPage`, `CartPage`, `ReorderPage` | `OrderFacade` |
| 발급 코드를 작성하는 곳 | 세 화면에 각각 한 줄 | 퍼사드에 한 줄 |
| 세 화면에서 한 번씩 주문 성공 | 총 3장 발급 | 총 3장 발급 |

**한 곳에 작성해도 세 번 실행됩니다.** 세 화면이 주문할 때마다 같은 `OrderFacade.order()`가 실행되기 때문입니다. 각 버전의 `OrderDemo.java`에서 `[쿠폰 추가`를 검색하면 수정 단계를 따라갈 수 있습니다.

## v1 · 화면이 주문 순서를 직접 관리합니다

[v1 코드](v1/OrderDemo.java)에서 장바구니를 담당하는 `CartPage`의 `order()`를 살펴보세요. 재고가 있으면 아래 순서대로 처리합니다.

```java
new PaymentService().pay(price);
inventory.decrease();
new DeliveryService().requestDelivery();
new PointService().earn(price);
new CouponService().issue();
new NotificationService().send();
```

`new CouponService().issue();`는 쿠폰 담당 객체를 만들고 바로 발급을 요청한다는 뜻입니다. 이 한 줄을 풀어 쓰면 다음과 같습니다.

```java
CouponService couponService = new CouponService();
couponService.issue();
```

상품 상세 화면과 재주문 화면에도 같은 호출이 있습니다. 세 화면 모두 **포인트를 적립한 뒤, 알림을 보내기 전에** 쿠폰을 발급해야 한다는 순서까지 알고 있습니다.

## v2 · 화면은 주문을 요청하고 퍼사드가 순서를 관리합니다

[v2 코드](v2/OrderDemo.java)의 `CartPage.order()`에는 화면 이름을 출력하고 주문을 요청하는 두 줄만 남습니다.

```java
void order(int price) {
    System.out.println("[장바구니 화면]");
    facade.order(price);
}
```

두 메서드의 이름이 모두 `order`라서 헷갈릴 수 있습니다. **점 앞에 있는 객체**를 확인해 보세요.

- `CartPage`의 `order()`는 고객이 장바구니에서 주문하기를 눌렀을 때 실행됩니다.
- `facade.order(price)`의 `facade`는 화면이 보관하고 있는 `OrderFacade` 객체입니다. 이번에는 그 객체의 `order()`가 실행됩니다.

`OrderFacade`는 v1의 화면에 있던 재고 확인과 서비스 호출을 맡습니다. 결제는 여전히 `PaymentService`가, 쿠폰 발급은 `CouponService`가 담당합니다.

### UML · 쿠폰 서비스를 누가 직접 사용할까요?

그림은 세 화면 중 장바구니를 대표로 보여 줍니다. 보라색 `CouponService`로 향하는 점선을 거꾸로 따라가 보세요. 왼쪽에서는 `CartPage`에서, 오른쪽에서는 `OrderFacade`에서 출발합니다.

![v1과 v2 UML 클래스 다이어그램. v1의 CartPage는 여섯 서비스를 직접 사용합니다. v2에서는 CartPage가 OrderFacade를 사용하고 OrderFacade가 여섯 서비스를 호출합니다.](img/02-class-diagrams.png)

| 패턴에서 부르는 이름 | 예제 코드 | 맡은 일 |
| --- | --- | --- |
| Client · 사용하는 쪽 | `ProductDetailPage`, `CartPage`, `ReorderPage` | 주문할 금액을 퍼사드에 전달합니다. |
| Facade · 공통 창구 | `OrderFacade` | 주문을 계속할 수 있는지 확인하고 필요한 서비스를 차례대로 부릅니다. |
| Subsystem · 개별 기능 | `InventoryService`, `PaymentService`, `DeliveryService` 등 | 재고 관리, 결제, 배송처럼 각자 맡은 작업을 처리합니다. |

### 같은 재고를 어떻게 사용할까요?

`main()`은 재고를 관리하는 객체 하나를 만들고 퍼사드에 넘깁니다. 세 화면에는 같은 퍼사드를 넘깁니다.

```java
InventoryService inventory = new InventoryService(10);
OrderFacade facade = new OrderFacade(inventory);

new ProductDetailPage(facade).order(price);
new CartPage(facade).order(price);
new ReorderPage(facade).order(price);
```

- `new CartPage(facade)`는 장바구니 화면을 만들면서 사용할 퍼사드를 건네는 코드입니다.
- `this.facade = facade;`에서 왼쪽은 화면이 보관할 변수이고 오른쪽은 전달받은 퍼사드입니다.
- `private final`에서 `private`은 그 클래스 안에서만 변수에 직접 접근할 수 있다는 뜻입니다. `final`은 변수가 다른 객체를 가리키도록 다시 대입할 수 없다는 뜻입니다. 같은 재고 객체 안의 수량은 10에서 9로 바뀔 수 있습니다.

여기서는 같은 상품의 재고를 이어서 사용하려고 객체를 공유했습니다. 퍼사드 패턴을 쓰기 위해 객체를 꼭 한 개만 만들어야 하는 것은 아닙니다.

## 실행 순서 · 장바구니에서 주문하기

프로그램은 화면마다 한 번씩 총 세 번 주문합니다. 첫 번째 상품 상세 주문이 끝나면 재고는 9켤레입니다. 그림의 두 번째 주문에서는 장바구니가 100,000원을 전달합니다.

![장바구니 주문 순서도. 재고 9켤레를 확인하고 10만 원을 결제한 뒤 재고를 8켤레로 줄입니다. 배송 접수, 1,000포인트 적립, 쿠폰 발급, 알림 발송이 이어집니다. 재고가 없으면 결제 전에 중단합니다.](img/03-order-sequence.png)

그림의 1번에서 재고가 없으면 어떻게 될까요? v2의 `OrderFacade.order()`는 다음 조건을 먼저 확인합니다.

```java
if (!inventory.hasStock()) {
    System.out.println("주문 중단 | 재고가 부족합니다.");
    return;
}
```

`hasStock()`은 한 켤레라도 남아 있으면 `true`를 돌려줍니다. 앞에 `!`가 붙으면 뜻이 반대가 되므로 **재고가 없을 때** 중괄호 안으로 들어갑니다. `return`은 이번 주문 처리를 끝냅니다. 다음 화면은 다시 주문을 시도할 수 있습니다.

## 퍼사드 패턴의 장단점

### 장점

- **화면이 알아야 할 기능이 줄어듭니다.** 새 주문 화면을 만들 때 서비스 여섯 개의 호출 순서를 외울 필요가 없습니다.
- **공통 절차를 한 곳에서 바꿀 수 있습니다.** 쿠폰 발급을 추가할 때 특정 화면만 빠뜨릴 가능성이 줄어듭니다.
- **담당하는 일이 분명해집니다.** 쿠폰을 언제 발급할지는 퍼사드에서, 어떤 쿠폰을 발급할지는 쿠폰 서비스에서 확인합니다.

### 단점과 주의점

- **호출을 한 단계 더 따라가야 합니다.** 주문 과정이 단순하면 클래스를 추가한 만큼의 이점이 작을 수 있습니다.
- **퍼사드가 커질 수 있습니다.** 환불, 교환, 회원 관리까지 한 클래스에 모으면 원하는 코드를 찾기 어려워집니다.
- **공통 코드의 실수가 모든 화면에 영향을 줍니다.** 퍼사드에서 쿠폰 발급을 빠뜨리면 세 화면 모두 쿠폰을 받지 못합니다.

이 예제는 콘솔에서 한 번에 한 주문만 처리합니다. 결제와 배송, 포인트, 쿠폰, 알림은 출력으로 대신합니다. 실제 서비스에서 결제 후 배송 접수에 실패했을 때 필요한 취소나 재고 복구는 별도로 설계해야 합니다.

[데코레이터 패턴](../04-decorator/README.md)은 머그컵을 옵션 객체로 감싸 상품 설명과 가격에 기능을 덧붙였습니다. 퍼사드 패턴은 여러 서비스가 필요한 주문 과정을 `order(price)` 한 번으로 요청할 수 있게 해 줍니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 실행하세요.

```sh
cd 02-structural/05-facade
javac -encoding UTF-8 -d out v1/OrderDemo.java v2/OrderDemo.java
java -cp out facade.v1.OrderDemo
java -cp out facade.v2.OrderDemo
```

두 버전 모두 다음 결과를 출력합니다.

```text
[상품 상세 화면]
재고 확인 | 10켤레
결제 완료 | 100,000원
재고 차감 | 남은 수량 9켤레
배송 접수 | 운동화 1켤레
포인트 적립 | 1,000포인트
쿠폰 발급 | 다음 주문 할인 쿠폰 1장
알림 발송 | 주문이 완료되었습니다.
[장바구니 화면]
재고 확인 | 9켤레
결제 완료 | 100,000원
재고 차감 | 남은 수량 8켤레
배송 접수 | 운동화 1켤레
포인트 적립 | 1,000포인트
쿠폰 발급 | 다음 주문 할인 쿠폰 1장
알림 발송 | 주문이 완료되었습니다.
[재주문 화면]
재고 확인 | 8켤레
결제 완료 | 100,000원
재고 차감 | 남은 수량 7켤레
배송 접수 | 운동화 1켤레
포인트 적립 | 1,000포인트
쿠폰 발급 | 다음 주문 할인 쿠폰 1장
알림 발송 | 주문이 완료되었습니다.
```

### 실습 1 · 쿠폰 발급 한 줄을 빠뜨리면?

v1은 `ReorderPage`에서만, v2는 `OrderFacade`에서 `new CouponService().issue();` 앞에 `//`를 붙이세요. 해당 줄을 건너뛰도록 만든 뒤 다시 컴파일하고 실행해 보세요.

<details>
<summary>어느 화면에서 쿠폰 발급 문구가 사라질까요?</summary>

v1은 재주문 화면에서만 사라져 총 2장이 발급됩니다. v2는 세 화면이 모두 같은 주문 절차를 사용하므로 총 0장입니다. 공통 코드 한 곳을 수정하면 어디까지 영향을 주는지 비교해 보세요.

</details>

### 실습 2 · 운동화가 한 켤레만 남았다면?

앞 실습에서 붙인 `//`를 지워 쿠폰 발급을 복구하세요. 두 버전의 `main()`에서 `new InventoryService(10)`을 `new InventoryService(1)`로 바꾸고 다시 컴파일해 보세요.

<details>
<summary>결제와 쿠폰 발급은 몇 번 실행될까요?</summary>

첫 번째 주문에서 결제와 쿠폰 발급이 한 번씩 실행됩니다. 장바구니와 재주문 화면은 남은 수량이 0이므로 재고 확인 직후 `주문 중단 | 재고가 부족합니다.`를 출력합니다.

</details>
