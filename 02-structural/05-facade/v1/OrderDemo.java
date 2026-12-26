package facade.v1;

import java.util.Locale;

/**
 * [퍼사드 패턴 - v1: 세 화면이 각각 주문에 필요한 서비스를 직접 호출하는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 운동화 재고 10켤레를 준비하고 세 화면에 같은 재고 관리 객체를 전달
 * 2) 상품 상세, 장바구니, 재주문 화면에서 차례로 한 켤레씩 주문
 * 3) 각 화면에서 재고를 확인하고, 재고가 있으면 결제 후 재고 차감
 * 4) 배송 접수 → 포인트 적립 → 쿠폰 발급 → 주문 완료 알림 순서로 처리
 *
 * ---------------------------------------------------------------------
 * [주문할 때 할인 쿠폰을 발급하는 방법]
 *   1단계. 쿠폰을 발급하는 CouponService 클래스 추가
 *   2단계. 상품 상세 화면(ProductDetailPage)의 order()에 쿠폰 발급 추가
 *   3단계. 장바구니 화면(CartPage)의 order()에도 쿠폰 발급 추가
 *   4단계. 재주문 화면(ReorderPage)의 order()에도 쿠폰 발급 추가
 *
 * ※ 재주문 화면에만 쿠폰 발급을 빠뜨리면 어떤 일이 생길까요?
 *   세 화면의 order()를 비교한 뒤 v2에서는 누가 처리 순서를 관리하는지 확인해 보세요.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - boolean : 재고가 있으면 true, 없으면 false를 반환
 *   - !       : 참과 거짓을 뒤집음. !inventory.hasStock()은 재고가 없다는 뜻
 *   - return  : 여기서는 주문 메서드를 끝내고 호출한 곳으로 돌아감
 *   - stock-- : 재고 수량을 1만큼 줄임
 */
public class OrderDemo {
    public static void main(String[] args) {
        // 운동화 한 켤레의 가격은 100,000원입니다. 숫자 사이의 밑줄은 읽기 편하게 넣었습니다.
        int price = 100_000;
        InventoryService inventory = new InventoryService(10);

        // 한 주문이 세 화면을 거치는 것이 아니라, 각 화면에서 한 번씩 총 세 번 주문합니다.
        new ProductDetailPage(inventory).order(price);
        new CartPage(inventory).order(price);
        new ReorderPage(inventory).order(price);
    }
}

// 상품 상세 화면에서 주문 절차를 직접 작성합니다.
class ProductDetailPage {
    private final InventoryService inventory;

    ProductDetailPage(InventoryService inventory) {
        // 왼쪽은 화면이 보관할 변수이고 오른쪽은 main()에서 전달받은 객체입니다.
        this.inventory = inventory;
    }

    void order(int price) {
        System.out.println("[상품 상세 화면]");
        // 재고가 없으면 아래 결제부터 알림까지 모두 건너뜁니다.
        if (!inventory.hasStock()) {
            System.out.println("주문 중단 | 재고가 부족합니다.");
            return;
        }

        new PaymentService().pay(price);
        inventory.decrease();
        new DeliveryService().requestDelivery();
        new PointService().earn(price);
        // [쿠폰 추가 2단계] 상품 상세 화면에서 포인트 적립 후 쿠폰을 발급합니다.
        new CouponService().issue();
        new NotificationService().send();
    }
}

// 장바구니 화면에도 같은 재고 확인과 결제 코드가 필요합니다.
class CartPage {
    private final InventoryService inventory;

    CartPage(InventoryService inventory) {
        this.inventory = inventory;
    }

    void order(int price) {
        System.out.println("[장바구니 화면]");
        // 재고가 없으면 아래 결제부터 알림까지 모두 건너뜁니다.
        if (!inventory.hasStock()) {
            System.out.println("주문 중단 | 재고가 부족합니다.");
            return;
        }

        new PaymentService().pay(price);
        inventory.decrease();
        new DeliveryService().requestDelivery();
        new PointService().earn(price);
        // [쿠폰 추가 3단계] 장바구니 화면에서 포인트 적립 후 쿠폰을 발급합니다.
        new CouponService().issue();
        new NotificationService().send();
    }
}

// 재주문 화면에서도 쿠폰 발급 순서까지 직접 관리합니다.
class ReorderPage {
    private final InventoryService inventory;

    ReorderPage(InventoryService inventory) {
        this.inventory = inventory;
    }

    void order(int price) {
        System.out.println("[재주문 화면]");
        // 재고가 없으면 아래 결제부터 알림까지 모두 건너뜁니다.
        if (!inventory.hasStock()) {
            System.out.println("주문 중단 | 재고가 부족합니다.");
            return;
        }

        new PaymentService().pay(price);
        inventory.decrease();
        new DeliveryService().requestDelivery();
        new PointService().earn(price);
        // [쿠폰 추가 4단계] 재주문 화면에서 포인트 적립 후 쿠폰을 발급합니다.
        new CouponService().issue();
        new NotificationService().send();
    }
}

// [재고 관리] 세 화면에서 같은 재고를 조회하고 차감합니다. 한 주문에 한 켤레씩 구매합니다.
class InventoryService {
    private int stock;

    InventoryService(int stock) {
        this.stock = stock;
    }

    boolean hasStock() {
        System.out.println("재고 확인 | " + stock + "켤레");
        return stock > 0;
    }

    void decrease() {
        stock--;
        System.out.println("재고 차감 | 남은 수량 " + stock + "켤레");
    }
}

// [결제] 실제 결제 대신 콘솔에 금액을 출력합니다. %,d는 천 단위마다 쉼표를 붙입니다.
class PaymentService {
    void pay(int price) {
        System.out.printf(Locale.KOREA, "결제 완료 | %,d원%n", price);
    }
}

// [배송] 이 예제에서는 운동화 한 켤레만 판매합니다.
class DeliveryService {
    void requestDelivery() {
        System.out.println("배송 접수 | 운동화 1켤레");
    }
}

// [포인트] 결제 금액의 1%를 적립합니다. 100,000원이면 1,000포인트입니다.
class PointService {
    void earn(int price) {
        System.out.printf(Locale.KOREA, "포인트 적립 | %,d포인트%n", price / 100);
    }
}

// [쿠폰 추가 1단계] 다음 주문에서 사용할 할인 쿠폰을 발급합니다.
class CouponService {
    void issue() {
        System.out.println("쿠폰 발급 | 다음 주문 할인 쿠폰 1장");
    }
}

// [알림] 주문 처리가 끝났다는 사실을 고객에게 알립니다.
class NotificationService {
    void send() {
        System.out.println("알림 발송 | 주문이 완료되었습니다.");
    }
}
