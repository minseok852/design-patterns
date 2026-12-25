# 어댑터 패턴 · 쇼핑몰에 EasyPay 간편결제 연결하기

신용카드, 계좌이체, 휴대폰 결제를 지원하는 쇼핑몰에 간편결제 **EasyPay**를 추가합니다. 고객이 결제할 금액은 3만 원입니다. 쇼핑몰과 외부 업체가 정한 호출 방법을 비교해 보세요.

| 구분 | 쇼핑몰이 쓰는 방식 | EasyPay가 제공하는 방식 |
| --- | --- | --- |
| 메서드 | `pay(int amount)` | `requestPayment(String amount)` |
| 호출 예시 | `pay(30000)` | `requestPayment("30000")` |
| 금액을 나타내는 방법 | 정수 `30000` | 문자열 `"30000"` |

**어댑터(Adapter) 패턴**은 기존 코드가 기대하는 방식으로 요청을 받아, 연결하려는 객체가 이해하는 방식으로 바꿔 전달하는 구조 패턴입니다. 이 예제에서는 `EasyPayAdapter`가 쇼핑몰의 `pay(30000)` 요청을 받아 EasyPay의 `requestPayment("30000")`을 호출합니다.

EasyPay는 학습용으로 만든 가상의 외부 서비스입니다. 결제 요청은 콘솔에 출력합니다.

## v1 · 주문 서비스가 EasyPay 호출 방법까지 알아야 합니다

[v1 코드](v1/PaymentDemo.java)의 `OrderService.checkout()`은 `Payment`를 받습니다. `Payment`는 “정수 금액을 받는 `pay()`를 제공한다”는 쇼핑몰의 약속입니다.

```java
void checkout(int amount, Payment payment) {
    payment.pay(amount);
}
```

신용카드 결제와 똑같은 자리에 EasyPay를 넣어 보면 어떻게 될까요?

```java
orders.checkout(amount, new CreditCardPayment()); // 컴파일 성공
orders.checkout(amount, new EasyPay());           // 컴파일 오류가 나는 예시
```

두 번째 줄에서 자바는 `EasyPay cannot be converted to Payment`라는 오류를 냅니다. `EasyPay`는 `Payment`를 구현하지 않고, 제공하는 기능의 이름과 매개변수 타입도 다릅니다.

그래서 실행 가능한 v1에는 주문 서비스에 **EasyPay 전용 메서드**를 추가했습니다.

```java
void checkoutWithEasyPay(int amount, EasyPay easyPay) {
    String amountText = String.valueOf(amount);
    easyPay.requestPayment(amountText);
}
```

`String.valueOf(30000)`은 숫자 30000을 글자 다섯 개로 된 문자열 `"30000"`으로 바꿉니다. 금액은 3만 원 그대로입니다. 외부 업체가 호출 방법을 바꿀 때마다 주문 서비스의 이 부분도 다시 살펴봐야 합니다.

## v2 · 금액 변환과 외부 호출을 어댑터에 맡깁니다

[v2 코드](v2/PaymentDemo.java)의 `main()`에서 마지막 세 줄을 보세요.

```java
EasyPay easyPay = new EasyPay();
Payment payment = new EasyPayAdapter(easyPay);
orders.checkout(amount, payment);
```

1. `new EasyPay()`로 외부 결제 객체를 하나 만듭니다.
2. `new EasyPayAdapter(easyPay)`로 그 객체를 보관하는 어댑터를 만듭니다. 어댑터가 `Payment`의 약속을 지키므로 `Payment payment`라는 변수에 담을 수 있습니다.
3. 신용카드와 같은 `checkout()`에 어댑터를 넘깁니다. 주문 서비스가 `payment.pay(amount)`를 호출하면 실제 객체인 `EasyPayAdapter`의 `pay()`가 실행됩니다.

### 적용 전후 · 어떤 코드가 옮겨갔을까요?

두 그림에서 **정수 30000 → 문자열 "30000"**이 적힌 상자를 찾아보세요. v1의 `checkoutWithEasyPay()` 안에 있던 두 줄이 v2의 `EasyPayAdapter.pay()`로 옮겨갔습니다.

![v1에서는 주문 서비스가 금액을 문자열로 바꾸고 EasyPay를 직접 호출합니다. v2에서는 주문 서비스가 pay를 호출하고 어댑터가 변환과 외부 호출을 담당합니다.](img/01-before-after.png)

### 어댑터 코드 한 줄씩 읽기

```java
class EasyPayAdapter implements Payment {
    private final EasyPay easyPay;

    EasyPayAdapter(EasyPay easyPay) {
        this.easyPay = easyPay;
    }

    @Override
    public void pay(int amount) {
        String amountText = String.valueOf(amount);
        easyPay.requestPayment(amountText);
    }
}
```

| 표현 | 여기서 하는 일 |
| --- | --- |
| `implements Payment` | 쇼핑몰이 요구하는 `pay(int amount)`를 어댑터가 제공하겠다는 선언입니다. |
| `private final EasyPay easyPay` | 어댑터 안에 외부 결제 객체를 가리키는 변수를 둡니다. 한 번 넣은 뒤 다른 객체로 교체할 수 없습니다. |
| `this.easyPay = easyPay;` | 왼쪽은 어댑터에 있는 변수, 오른쪽은 `main()`에서 건네받은 객체입니다. 나중에 결제 요청을 보낼 때 쓰려고 저장합니다. |
| `@Override` | 아래 `pay()`가 인터페이스의 약속에 맞는지 자바가 컴파일할 때 확인합니다. |

이처럼 다른 객체를 보관하고 그 객체의 기능을 이용하는 방식을 **객체 합성**이라고 합니다. 여기서는 어댑터가 EasyPay 객체를 보관하고 있다가 결제 요청을 전달합니다.

## UML · 네 가지 역할을 코드와 연결하기

v1에서는 `OrderService`에서 두 개의 화살표가 나갑니다. v2에서는 `Payment`로 향하는 화살표 하나가 남습니다. v2에서 **외부 서비스인 `EasyPay`와 직접 연결된 클래스**를 찾아보세요.

![클래스 다이어그램. v1의 OrderService는 Payment와 EasyPay를 모두 사용합니다. v2의 EasyPayAdapter는 Payment를 구현하고 EasyPay 객체를 보관합니다.](img/02-class-diagrams.png)

| 패턴에서 부르는 이름 | 예제의 클래스 또는 인터페이스 | 역할 |
| --- | --- | --- |
| Client · 사용하는 쪽 | `OrderService` | 결제를 요청합니다. |
| Target · 기대하는 인터페이스 | `Payment` | 쇼핑몰이 사용할 `pay(int)`를 정합니다. |
| Adapter · 변환하는 쪽 | `EasyPayAdapter` | 금액을 문자열로 바꾸고 외부 메서드를 호출합니다. |
| Adaptee · 연결할 대상 | `EasyPay` | `requestPayment(String)`으로 결제를 요청받습니다. |

## 실행 순서 · 3만 원 결제 한 건 따라가기

그림의 **②**에서 어댑터로 들어가는 값은 정수 `30000`입니다. **③**에서 문자열로 바꾼 뒤 **④**에서 EasyPay로 `"30000"`을 보냅니다. 두 호출을 이어 주는 일은 어댑터가 맡습니다.

![주문 서비스가 pay에 정수를 넘기면 EasyPayAdapter가 String.valueOf로 변환하고 EasyPay의 requestPayment에 문자열을 넘긴 뒤 콘솔에 출력합니다.](img/03-payment-sequence.png)

## 어댑터 패턴의 장단점

### 장점

- **기존 주문 흐름을 재사용합니다.** 신용카드와 EasyPay 모두 `checkout()`을 거칩니다. 새 외부 결제 수단도 `Payment`를 구현한 어댑터를 연결하면 이 흐름을 쓸 수 있습니다.
- **외부 업체의 변경에 대응할 곳이 분명합니다.** EasyPay의 금액 형식이나 메서드 이름이 바뀌면 `EasyPayAdapter`에서 연결 방식을 고칩니다.

### 단점

- **관리할 클래스가 늘어납니다.** 이 예제는 변환 코드 두 줄을 위해 어댑터 클래스와 생성자를 추가했습니다.
- **처리 경로가 길어집니다.** 결제 요청을 추적할 때 `OrderService`에서 실제로 어떤 `Payment`를 받았는지 확인하고 어댑터의 코드도 읽어야 합니다.

여러 곳에서 외부 서비스를 쓰거나 기존 결제 인터페이스를 계속 활용하려면 어댑터가 유용합니다. 한 곳에서 한 번만 호출하고 변환도 간단하다면 v1이 더 읽기 쉬울 수 있습니다.

[팩토리 메서드](../../01-creational/01-factory-method/README.md)에서는 어떤 배송 객체를 **만들지**를 자식 클래스에 맡겼습니다. 여기서는 이미 만들어진 EasyPay 객체를 쇼핑몰의 결제 방식에 **어떻게 연결할지**가 설계의 중심입니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 실행하세요.

```sh
cd 02-structural/01-adapter
javac -encoding UTF-8 -d out v1/PaymentDemo.java v2/PaymentDemo.java
java -cp out adapter.v1.PaymentDemo
java -cp out adapter.v2.PaymentDemo
```

두 버전 모두 결제 수단 네 가지를 각각 한 번씩 시연합니다. 출력 결과는 같습니다.

```text
신용카드 | 결제 요청 30000원
계좌이체 | 결제 요청 30000원
휴대폰 | 결제 요청 30000원
EasyPay | 결제 요청 30000원
```

### 실습 · 외부 업체가 메서드 이름을 바꾸면?

업체가 새 버전에서 `requestPayment`의 이름을 `submitPayment`로 바꿨다고 가정합니다. 각 파일 맨 아래 `EasyPay` 클래스에서 메서드 **선언부만** 아래처럼 바꾼 뒤 다시 컴파일해 보세요. 어느 클래스에서 오류가 날까요?

```java
public void submitPayment(String amount) {
    System.out.println("EasyPay | 결제 요청 " + amount + "원");
}
```

<details>
<summary>수정할 위치와 이유 확인하기</summary>

| 버전 | 컴파일 오류가 발생하는 곳 |
| --- | --- |
| v1 | 주문 서비스의 `OrderService.checkoutWithEasyPay()` |
| v2 | 어댑터의 `EasyPayAdapter.pay()` |

각 위치에서 외부 메서드를 호출하는 한 줄을 `easyPay.submitPayment(amountText);`로 바꾸면 다시 실행됩니다. v2에서는 주문 서비스가 계속 `payment.pay(amount)`를 사용합니다.

</details>
