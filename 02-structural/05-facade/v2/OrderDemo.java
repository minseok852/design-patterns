package facade.v2;

import java.util.Locale;

/**
 * [퍼사드 패턴 - v2: 화면은 주문을 요청하고 OrderFacade가 서비스 호출 순서를 관리하는 방식]
 *
 * 전체 처리 순서 (장바구니 주문 기준)
 * 1) CartPage에서 OrderFacade의 order(price)를 호출
 * 2) OrderFacade가 재고를 확인하고 재고가 없으면 여기서 주문 종료
 * 3) 재고가 있으면 결제 → 재고 차감 → 배송 접수 순서로 서비스 호출
 * 4) 포인트 적립 → 쿠폰 발급 → 주문 완료 알림 순서로 나머지 서비스 호출
 *
 * ---------------------------------------------------------------------
 * [주문할 때 할인 쿠폰을 발급하는 방법]
 *   1단계. 쿠폰을 발급하는 CouponService 클래스 추가
 *   2단계. OrderFacade의 order()에서 포인트 적립 다음에 쿠폰 발급 추가
 *
 * ※ 세 화면은 모두 같은 OrderFacade에 주문을 요청합니다.
 *   화면 코드를 고치지 않아도 세 주문 모두 쿠폰을 받는 이유를 찾아보세요.
 * ---------------------------------------------------------------------
 *
 * [퍼사드 패턴에서 사용한 자바 표현]
 *   - private     : 해당 클래스 안에서만 직접 사용할 수 있도록 제한
 *   - final       : 생성자에서 정한 변수가 이후에 다른 객체를 가리키지 못하게 함
 *   - this.facade : 현재 화면이 보관하는 퍼사드 객체를 가리키는 변수
 *   - 위임        : 화면이 주문 처리 과정을 다른 객체인 OrderFacade에 맡기는 것
 */
public class OrderDemo {
    public static void main(String[] args) {
        // 운동화 한 켤레의 가격은 100,000원입니다. 숫자 사이의 밑줄은 읽기 편하게 넣었습니다.
        int price = 100_000;
        InventoryService inventory = new InventoryService(10);
        // 주문 절차와 재고를 세 화면이 함께 사용합니다.
        OrderFacade facade = new OrderFacade(inventory);

        // 한 주문이 세 화면을 거치는 것이 아니라, 각 화면에서 한 번씩 총 세 번 주문합니다.
        new ProductDetailPage(facade).order(price);
        new CartPage(facade).order(price);
        new ReorderPage(facade).order(price);
    }
}

// [Client] 상품 상세 화면은 주문 금액을 퍼사드에 전달합니다.
class ProductDetailPage {
    private final OrderFacade facade;

    ProductDetailPage(OrderFacade facade) {
        // 왼쪽은 화면이 보관할 변수이고 오른쪽은 main()에서 전달받은 객체입니다.
        this.facade = facade;
    }

    void order(int price) {
        System.out.println("[상품 상세 화면]");
        facade.order(price);
    }
}

// [Client] 장바구니 화면은 앞에서 만든 같은 퍼사드에 주문을 요청합니다.
class CartPage {
    private final OrderFacade facade;

    CartPage(OrderFacade facade) {
        this.facade = facade;
    }

    void order(int price) {
        System.out.println("[장바구니 화면]");
        facade.order(price);
    }
}

// [Client] 재주문 화면은 쿠폰 발급 순서를 몰라도 같은 방식으로 주문할 수 있습니다.
class ReorderPage {
    private final OrderFacade facade;

    ReorderPage(OrderFacade facade) {
        this.facade = facade;
    }

    void order(int price) {
        System.out.println("[재주문 화면]");
        facade.order(price);
    }
}

// [Facade] 세 화면에 주문 창구 하나를 제공합니다. 결제, 배송 등의 실제 작업은 각 서비스에 맡깁니다.
class OrderFacade {
    // 같은 재고 관리 객체를 계속 사용해도 그 안의 남은 수량은 주문할 때마다 바뀔 수 있습니다.
    private final InventoryService inventory;

    OrderFacade(InventoryService inventory) {
        this.inventory = inventory;
    }

    void order(int price) {
        // 재고가 없으면 아래 결제부터 알림까지 모두 건너뜁니다.
        if (!inventory.hasStock()) {
            System.out.println("주문 중단 | 재고가 부족합니다.");
            return;
        }

        new PaymentService().pay(price);
        inventory.decrease();
        new DeliveryService().requestDelivery();
        new PointService().earn(price);
        // [쿠폰 추가 2단계] 세 화면의 주문이 모두 이 줄을 거칩니다.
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
