# 싱글턴 패턴 · 쇼핑몰 무료 배송 이벤트

크리스마스 이벤트로 관리자가 무료 배송 기준을 **5만 원에서 3만 원으로** 내렸습니다. 4만 원어치를 장바구니에 담은 고객이 결제 화면을 열면 배송비가 얼마여야 할까요?

| 시점 | 무료 배송 기준 | 주문 금액 | 고객이 내야 할 배송비 |
| --- | ---: | ---: | ---: |
| 이벤트 전 | 50,000원 | 40,000원 | 3,000원 |
| 이벤트 후 | 30,000원 | 40,000원 | 0원 |

**싱글턴(Singleton) 패턴**은 클래스가 자신의 객체를 하나만 만들어 보관하고, 필요한 곳에서 그 객체에 접근할 방법을 제공하는 생성 패턴입니다. 이 예제에서 공유할 대상은 모든 페이지가 함께 쓰는 **배송비 정책**입니다. 고객마다 다른 주문 금액은 계산할 때마다 따로 넘깁니다.

## v1 · 처음에는 같은 금액이었는데 왜 결과가 달라질까요?

[v1의 main()](v1/DeliveryPolicyDemo.java)에서 네 변수는 각 페이지가 사용하는 정책을 나타냅니다. `new DeliveryPolicy()`를 실행할 때마다 기준이 5만 원인 정책 객체가 하나씩 생깁니다.

```java
DeliveryPolicy detailPolicy = new DeliveryPolicy();
DeliveryPolicy cartPolicy = new DeliveryPolicy();
DeliveryPolicy checkoutPolicy = new DeliveryPolicy();
DeliveryPolicy adminPolicy = new DeliveryPolicy();
```

관리자가 아래 코드를 실행하면 `adminPolicy`가 가리키는 객체의 기준만 3만 원으로 바뀝니다. `30_000`에서 밑줄은 숫자를 읽기 쉽게 자릿수를 구분합니다.

```java
adminPolicy.changeThreshold(30_000);
```

결제 화면의 `checkoutPolicy`에는 여전히 5만 원이 저장돼 있습니다. 그래서 같은 4만 원 주문을 계산해도 관리자 화면에서는 무료, 결제 화면에서는 3,000원이 나옵니다.

## v2 · 네 페이지에서 하나의 정책을 사용합니다

[v2의 main()](v2/DeliveryPolicyDemo.java)에서 달라진 부분은 각 페이지가 정책을 가져오는 방법입니다.

```java
DeliveryPolicy detailPolicy = DeliveryPolicy.getInstance();
DeliveryPolicy cartPolicy = DeliveryPolicy.getInstance();
DeliveryPolicy checkoutPolicy = DeliveryPolicy.getInstance();
DeliveryPolicy adminPolicy = DeliveryPolicy.getInstance();
```

`getInstance()`는 “이 클래스가 보관 중인 객체를 주세요”라는 요청입니다. 네 번 호출해도 같은 객체를 돌려줍니다. 화살표가 도착하는 **정책 상자의 개수**를 세어 보세요.

![객체 공유 비교. v1에서는 관리자 정책만 바뀌고 나머지 세 정책은 기준이 5만 원입니다. v2에서는 네 페이지가 함께 쓰는 정책의 기준이 3만 원으로 바뀝니다.](img/01-policy-sharing.png)

### 같은 금액과 같은 객체는 어떻게 구별할까요?

두 버전 모두 이벤트를 시작하기 전에 `adminPolicy == cartPolicy`를 출력합니다. 여기서 `==`는 두 변수가 **같은 객체를 가리키는지** 확인합니다.

| 확인할 내용 | v1 | v2 |
| --- | --- | --- |
| 이벤트 전 관리자와 장바구니의 기준 금액 | 둘 다 5만 원 | 둘 다 5만 원 |
| `adminPolicy == cartPolicy` | `false` · 서로 다른 객체 | `true` · 같은 객체 |
| 관리자 변경 후 장바구니의 기준 금액 | 5만 원 | 3만 원 |

[프로토타입 예제](../04-prototype/README.md)에서는 화이트 후드티만 품절됐으므로 색상별로 사이즈 목록을 따로 관리했습니다. 이번 이벤트는 모든 페이지에 같은 기준을 적용해야 합니다. **한 곳에서 바꾼 내용을 다른 곳에서도 함께 봐야 하는가?** 이 질문으로 무엇을 공유할지 판단할 수 있습니다.

## UML · 객체를 하나만 만드는 세 가지 장치

그림에서 `DeliveryPolicy()` 앞의 기호를 비교해 보세요. v1의 `+`는 `main()`에서 생성자를 호출할 수 있다는 뜻입니다. v2의 `-`는 생성자를 클래스 안에서만 호출하도록 제한한다는 뜻입니다.

![클래스 다이어그램. v1에서는 main이 공개 생성자로 정책을 만들고 v2에서는 DeliveryPolicy가 비공개 생성자로 만든 INSTANCE를 getInstance로 제공합니다.](img/02-class-diagrams.png)

아래는 v2의 `DeliveryPolicy`에서 객체 생성과 공유를 담당하는 부분입니다.

```java
private static final DeliveryPolicy INSTANCE = new DeliveryPolicy();

private int threshold = 50_000;

private DeliveryPolicy() {
}

public static DeliveryPolicy getInstance() {
    return INSTANCE;
}
```

1. **`private static final DeliveryPolicy INSTANCE`**에 공유할 정책 객체를 보관합니다. `static`은 클래스에 속한다는 뜻입니다. 클래스가 처음 초기화될 때 오른쪽의 `new DeliveryPolicy()`가 한 번 실행됩니다.
2. **`private DeliveryPolicy()`**는 생성자입니다. `main()`에서 새 정책을 직접 만들려고 하면 컴파일 오류가 납니다.
3. **`public static DeliveryPolicy getInstance()`**는 외부에서 `DeliveryPolicy.getInstance()`로 호출할 수 있는 메서드입니다. `return INSTANCE;`가 1단계에서 보관한 객체를 돌려줍니다.

### final인데 어떻게 5만 원을 3만 원으로 바꿀까요?

`final`이 붙은 변수는 `INSTANCE`입니다. 이 변수가 가리키는 정책 객체를 다른 객체로 교체할 수 없습니다. 무료 배송 기준을 저장하는 `threshold`는 그 객체 안에 있는 별도 변수입니다. `changeThreshold(30_000)`은 이 값만 바꿉니다.

## 실행 순서 · 같은 주문을 다시 계산하면?

그림의 **④와 ⑥**에서 결제 화면은 처음에 받아 둔 `checkoutPolicy`로 똑같이 4만 원의 배송비를 계산합니다. 그 사이 **⑤**에서 관리자가 같은 객체의 기준을 바꿉니다. 결제 화면은 정책을 다시 받아 올 필요 없이 다음 계산에서 새 기준을 사용합니다.

![v2 실행 순서. 첫 호출에서 정책 객체를 만들고 이후 호출에서는 같은 객체를 반환합니다. 관리자가 무료 배송 기준을 바꾸자 결제 화면의 재계산 결과가 3천 원에서 0원으로 바뀝니다.](img/03-event-sequence.png)

## 싱글턴 패턴의 장단점

### 장점

- **정책을 한 번만 변경합니다.** 모든 페이지가 같은 객체를 사용하므로 기준 금액을 페이지별로 찾아 바꾸는 작업이 줄어듭니다.
- **객체 생성 횟수를 클래스 안에서 관리합니다.** 새 페이지가 추가돼도 `getInstance()`로 기존 정책을 받아 씁니다. 정책을 준비하는 데 비용이 드는 경우 초기화 작업도 한 번으로 줄일 수 있습니다.

### 단점

- **변경의 영향이 넓습니다.** 한 페이지가 실수로 기준을 0원으로 설정하면 다른 페이지도 전부 무료 배송으로 계산합니다.
- **테스트끼리 영향을 줄 수 있습니다.** 같은 프로그램에서 첫 테스트가 기준을 3만 원으로 바꾸면 다음 테스트도 그 값으로 시작할 수 있습니다. 페이지가 직접 `getInstance()`를 부르면 테스트용 정책으로 교체하기도 어렵습니다.
- **공유 범위를 고려해야 합니다.** 이 예제는 한 프로그램에서 변경과 조회를 순서대로 실행합니다. 여러 요청이 동시에 값을 바꾸는 서비스에서는 변경과 조회를 어떻게 조율할지도 정해야 합니다. 서버를 여러 대로 나누면 서버마다 별도 객체가 생기므로 전체 서버의 정책을 맞추려면 공통 저장소 등이 필요합니다.

### 객체를 공유하려면 꼭 싱글턴을 써야 할까요?

v1에서도 `main()`이 정책을 한 번만 만들고 네 페이지에 같은 객체를 전달할 수 있습니다. 그 방식에서는 `main()`이 객체를 몇 개 만들지 정합니다. v2에서는 **`DeliveryPolicy` 클래스 자체가 생성 방법을 제한**합니다. 쇼핑몰별로 다른 정책을 써야 한다면 쇼핑몰마다 정책을 만들어 필요한 페이지에 전달하는 편이 자연스럽습니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 실행하세요. 각 프로그램은 네 페이지의 동작을 콘솔로 보여 줍니다.

```sh
cd 01-creational/05-singleton
javac -encoding UTF-8 -d out v1/DeliveryPolicyDemo.java v2/DeliveryPolicyDemo.java
java -cp out singleton.v1.DeliveryPolicyDemo
java -cp out singleton.v2.DeliveryPolicyDemo
```

**v1 실행 결과**

```text
관리자와 장바구니가 같은 정책 객체인가? false
주문 금액 | 40000원
[이벤트 전]
주문·결제 | 무료 배송 기준 50000원 | 배송비 3000원
[이벤트 후]
관리자 | 무료 배송 기준 30000원 | 배송비 0원
상품 상세 | 무료 배송 기준 50000원 | 배송비 3000원
장바구니 | 무료 배송 기준 50000원 | 배송비 3000원
주문·결제 | 무료 배송 기준 50000원 | 배송비 3000원
```

**v2 실행 결과**

```text
관리자와 장바구니가 같은 정책 객체인가? true
주문 금액 | 40000원
[이벤트 전]
주문·결제 | 무료 배송 기준 50000원 | 배송비 3000원
[이벤트 후]
관리자 | 무료 배송 기준 30000원 | 배송비 0원
상품 상세 | 무료 배송 기준 30000원 | 배송비 0원
장바구니 | 무료 배송 기준 30000원 | 배송비 0원
주문·결제 | 무료 배송 기준 30000원 | 배송비 0원
```

### 실습 · 주문 금액이 이벤트 기준과 정확히 같으면?

두 파일의 `int orderAmount = 40_000;`을 `int orderAmount = 30_000;`으로 바꾸고 다시 컴파일해 보세요. 이벤트 후 두 버전의 결제 화면에서 얼마가 나올지 예상해 보세요.

<details>
<summary>결과와 이유 확인하기</summary>

v1의 결제 화면은 5만 원을 기준으로 계산해 배송비가 3,000원입니다. v2의 결제 화면은 기준이 3만 원이므로 무료입니다. `calculateFee()`의 `orderAmount >= threshold`는 주문 금액이 기준과 **같거나 큰 경우**를 뜻합니다.

</details>
