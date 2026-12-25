# 브리지 패턴 · 쇼핑몰 알림에 앱 푸시 추가하기

쇼핑몰에서 주문 완료, 배송 시작, 환불 완료 알림을 SMS, 이메일, 카카오톡으로 보내고 있습니다. 고객이 세 알림을 **앱 푸시로도** 받을 수 있게 해 달라고 합니다. 전송 방식 하나가 늘면 클래스도 하나만 추가하면 될까요?

**브리지(Bridge) 패턴**은 따로 바뀔 수 있는 두 기능을 각각 설계하고, 한쪽 객체가 다른 쪽 객체를 가지고 사용하도록 연결하는 구조 패턴입니다. 이 쇼핑몰에서는 **무엇을 알릴지**와 **어떻게 보낼지**를 따로 정합니다.

| 결정할 내용 | 선택지 | 이번에 따라갈 예시 |
| --- | --- | --- |
| 어떤 문구를 만들까요? | 주문 완료, 배송 시작, 환불 완료 | 주문 완료 |
| 어디로 보낼까요? | SMS, 이메일, 카카오톡, 앱 푸시 | 카카오톡 |

두 버전 모두 앱 푸시까지 구현했습니다. 각 파일의 `main()`에서 기존 9가지 조합을 먼저 실행하고 앱 푸시 3가지를 이어서 실행합니다. 실제 전송 과정은 콘솔 출력으로 표현합니다.

## v1 · 조합마다 클래스를 만듭니다

[v1 코드](v1/NotificationDemo.java)에서 주문 완료 알림을 카카오톡으로 보내는 부분입니다.

```java
Notification orderKakao = new OrderKakaoNotification();
orderKakao.send();
```

`OrderKakaoNotification`이라는 이름에 주문과 카카오톡이 모두 들어 있습니다. 이 클래스는 주문 완료 문구를 정하고 카카오톡으로 보내는 일까지 담당합니다. 같은 문구를 다른 곳으로 보내려면 어떻게 될까요?

| 알림 종류 | SMS | 이메일 | 카카오톡 |
| --- | --- | --- | --- |
| 주문 완료 | `OrderSmsNotification` | `OrderEmailNotification` | `OrderKakaoNotification` |
| 배송 시작 | `DeliverySmsNotification` | `DeliveryEmailNotification` | `DeliveryKakaoNotification` |
| 환불 완료 | `RefundSmsNotification` | `RefundEmailNotification` | `RefundKakaoNotification` |

표의 한 칸마다 클래스가 있습니다. 앱 푸시 열을 추가하면 아래로 세 칸이 더 필요합니다. 이렇게 두 종류의 선택지가 늘면서 조합별 클래스 수가 급격히 늘어나는 현상을 **클래스 폭발**이라고 합니다.

## v2 · 알림 객체에 전송 객체를 연결합니다

[v2 코드](v2/NotificationDemo.java)에서 주문 완료 알림을 카카오톡으로 보내는 세 줄을 따라가 보세요.

```java
MessageSender kakao = new KakaoSender();
Notification orderKakao = new OrderNotification(kakao);
orderKakao.send();
```

1. `new KakaoSender()`로 카카오톡 전송을 맡을 객체를 만듭니다.
2. `new OrderNotification(kakao)`로 주문 알림을 만들면서 방금 만든 전송 객체를 건넵니다.
3. `orderKakao.send()`를 호출하면 주문 알림이 문구를 준비해 카카오톡 전송 객체에 넘깁니다.

같은 주문 문구를 이메일로 보내려면 `new OrderNotification(email)`을 사용합니다. 전송 방식은 카카오톡으로 두고 환불 문구를 보내려면 `new RefundNotification(kakao)`를 사용합니다.

### UML · 두 기능을 잇는 브리지는 어디에 있을까요?

그림 오른쪽의 **가로 화살표**를 보세요. `Notification`이 `MessageSender` 타입의 변수 `sender`에 전송 객체를 보관합니다. 이 연결 덕분에 주문 알림은 카카오톡, 이메일, 앱 푸시 중 어느 전송 객체와도 함께 일할 수 있습니다.

![v1에서는 OrderKakaoNotification이 문구 작성과 전송을 맡습니다. v2에서는 OrderNotification이 Notification을 상속받고, 부모가 보관한 MessageSender를 통해 KakaoSender에 전송을 맡깁니다.](img/02-class-diagrams.png)

| 그림 속 역할 | 클래스 또는 인터페이스 | 맡은 일 |
| --- | --- | --- |
| 추상화(Abstraction) | `Notification` | 전송 객체를 보관하고 문구를 받아 전송을 요청합니다. |
| 확장된 추상화(Refined Abstraction) | `OrderNotification`, `DeliveryNotification`, `RefundNotification` | 알림마다 다른 문구를 만듭니다. |
| 구현 인터페이스(Implementor) | `MessageSender` | 전송 객체가 제공할 `send(String message)`를 정합니다. |
| 구체적인 구현(Concrete Implementor) | `SmsSender`, `EmailSender`, `KakaoSender`, `PushSender` | 전달받은 문구를 각 채널의 방식으로 보냅니다. |

### 자바 코드에서 상속과 합성 읽기

```java
abstract class Notification {
    private final MessageSender sender;

    Notification(MessageSender sender) {
        this.sender = sender;
    }

    final void send() {
        String message = createMessage();
        sender.send(message);
    }

    abstract String createMessage();
}
```

- **상속** · `OrderNotification extends Notification`에서 `extends`는 부모의 기능을 물려받는다는 뜻입니다. 주문 알림은 부모가 작성한 `send()`를 그대로 쓰고, `createMessage()`에 주문 문구를 작성합니다.
- **합성** · 알림이 전송 객체를 안에 보관하고 필요할 때 사용합니다. 자식의 생성자에서 `super(sender)`를 호출하면 부모의 생성자가 실행되고, `this.sender = sender;`가 전달받은 객체를 저장합니다.
- **`final`** · 이 예제에서 `final`이 붙은 필드 `sender`는 한 번 정한 전송 객체를 계속 가리킵니다. `final`이 붙은 메서드 `send()`는 자식이 처리 순서를 다시 정의할 수 없습니다.

### 실행 순서 · send()가 두 번 보이는 이유

아래 그림의 **①** `orderKakao.send()`는 문구를 만들고 전송을 요청하는 전체 절차입니다. **④** `sender.send(message)`는 전송 객체가 이미 완성된 문구를 받는 단계입니다. 괄호 안에 문구가 들어 있는지, 점 앞에 어떤 객체가 있는지 비교해 보세요.

![주문 알림은 부모에게 물려받은 send에서 자신의 createMessage를 호출합니다. 주문 완료 문구를 돌려받으면 KakaoSender의 send에 그 문구를 전달합니다.](img/03-order-sequence.png)

## 앱 푸시를 추가할 때 달라지는 코드

그림의 왼쪽은 새로 만든 조합 클래스 세 개입니다. 오른쪽에서는 기존 알림 세 종류가 **같은 `PushSender` 객체**를 사용합니다.

![앱 푸시 추가 전후. v1은 조합 클래스가 9개에서 12개로 늘고 v2는 알림 3개와 전송 4개를 합해 6개에서 7개로 늘어납니다.](img/01-add-push.png)

| 구체 클래스 수 | v1 · 조합별 클래스 | v2 · 알림과 전송 분리 |
| --- | --- | --- |
| 앱 푸시 추가 전 | 3 × 3 = 9개 | 3 + 3 = 6개 |
| 추가한 클래스 | `OrderPushNotification`, `DeliveryPushNotification`, `RefundPushNotification` | `PushSender` |
| 앱 푸시 추가 후 | 3 × 4 = **12개** | 3 + 4 = **7개** |

여기서는 알림과 전송을 담당하는 구체 클래스만 셌습니다. 실행용 `NotificationDemo`, 추상 클래스 `Notification`, 인터페이스 `MessageSender`는 계산에서 제외했습니다. 두 버전이 지원하는 조합 수는 12가지로 같습니다.

**v1**은 앱 푸시 전용 클래스를 알림 종류마다 만들고 `main()`에서 각각 실행합니다.

```java
new OrderPushNotification().send();
new DeliveryPushNotification().send();
new RefundPushNotification().send();
```

**v2**에서는 새 전송 방식을 담당할 클래스를 하나 작성합니다. 어떤 문구를 보낼지는 기존 알림 클래스가 이미 알고 있습니다.

```java
class PushSender implements MessageSender {
    @Override
    public void send(String message) {
        System.out.println("앱 푸시 | " + message);
    }
}
```

`main()`에서는 이 전송 객체를 세 알림에 연결합니다.

```java
MessageSender push = new PushSender();
new OrderNotification(push).send();
new DeliveryNotification(push).send();
new RefundNotification(push).send();
```

반대로 회원가입 알림을 추가할 때는 v1에서 네 전송 방식에 맞춰 클래스 4개를 추가합니다. v2에서는 `SignupNotification` 하나에 회원가입 문구를 작성한 후 기존 전송 객체들과 조합할 수 있습니다.

## 브리지 패턴의 장단점

### 장점

- **새 기능을 추가할 범위가 작아집니다.** 앱 푸시를 지원하려면 전송 클래스 하나를 추가하고 사용할 곳에서 연결하면 됩니다.
- **중복을 줄입니다.** 주문 완료 문구는 `OrderNotification.createMessage()` 한 곳에서 고칩니다. 카카오톡 전송 방법은 `KakaoSender.send()` 한 곳에서 고칩니다.

### 단점

- **처음 이해할 구조가 늘어납니다.** 알림 하나를 따라가려면 부모의 `send()`, 자식의 `createMessage()`, 전송 객체의 `send(message)`를 함께 읽어야 합니다.
- **조합을 정하는 코드가 필요합니다.** 이 예제의 `main()`처럼 어떤 알림에 어떤 전송 객체를 넘길지 선택할 곳이 있어야 합니다.

알림 종류와 전송 방식이 각각 늘어나고 같은 문구를 여러 채널에서 쓸 수 있을 때 잘 맞습니다. 주문 완료 문자를 한 가지 방식으로만 보낸다면 단순한 클래스 하나로도 충분합니다.

### 앞에서 배운 어댑터와 어떻게 다를까요?

[어댑터 예제](../01-adapter/README.md)에서는 쇼핑몰의 `pay(int)`와 외부 업체의 `requestPayment(String)`가 달라 변환이 필요했습니다. 이번 브리지 예제에서는 **알림 종류와 전송 방식을 따로 늘릴 수 있도록** 처음부터 두 역할을 나누고 연결했습니다.

## 직접 실행하기

JDK 21 기준으로 저장소 루트에서 실행하세요.

```sh
cd 02-structural/02-bridge
javac -encoding UTF-8 -d out v1/NotificationDemo.java v2/NotificationDemo.java
java -cp out bridge.v1.NotificationDemo
java -cp out bridge.v2.NotificationDemo
```

두 버전 모두 다음과 같이 출력합니다.

```text
[기존 알림]
SMS | 고객님의 주문이 완료되었습니다.
이메일 | 고객님의 주문이 완료되었습니다.
카카오톡 | 고객님의 주문이 완료되었습니다.
SMS | 고객님의 상품 배송이 시작되었습니다.
이메일 | 고객님의 상품 배송이 시작되었습니다.
카카오톡 | 고객님의 상품 배송이 시작되었습니다.
SMS | 고객님의 환불이 완료되었습니다.
이메일 | 고객님의 환불이 완료되었습니다.
카카오톡 | 고객님의 환불이 완료되었습니다.
[앱 푸시 추가 후]
앱 푸시 | 고객님의 주문이 완료되었습니다.
앱 푸시 | 고객님의 상품 배송이 시작되었습니다.
앱 푸시 | 고객님의 환불이 완료되었습니다.
```

### 실습 · 주문 완료 문구를 한 번만 고치면?

v2의 `OrderNotification.createMessage()`에서 반환하는 문자열을 `"주문해 주셔서 감사합니다."`로 바꾸고 다시 컴파일해 보세요. 알림 12건 중 어떤 문구가 달라질까요?

<details>
<summary>결과 확인하기</summary>

SMS, 이메일, 카카오톡, 앱 푸시의 주문 완료 문구 네 줄이 바뀝니다. 네 전송 객체가 동일한 `OrderNotification` 클래스에서 만든 문구를 받기 때문입니다. v1에서는 같은 결과를 내려면 네 개의 주문 알림 클래스에서 문구를 바꿔야 합니다.

</details>
