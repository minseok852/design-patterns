package composite.v2;

import java.util.List;
import java.util.Locale;

/**
 * [복합체 패턴 - v2: 단일 상품과 세트 상품에 똑같이 getPrice()를 호출하는 방식]
 *
 * 전체 처리 순서 (게이밍 풀세트 기준)
 * 1) 장바구니가 풀세트에 getPrice() 호출
 * 2) 풀세트가 모니터 30만 원과 의자 20만 원을 더해 50만 원까지 계산
 * 3) 주변기기 세트의 getPrice()를 호출하면 키보드, 마우스, 헤드셋의 합계 23만 원을 반환
 * 4) 풀세트가 50만 원에 23만 원을 더해 장바구니에 73만 원을 반환
 *
 * ---------------------------------------------------------------------
 * [세트 안에 다른 세트를 넣는 방법]
 *   1단계. 키보드, 마우스, 헤드셋으로 주변기기 세트(accessories) 생성
 *   2단계. 모니터, 의자와 함께 accessories를 풀세트(fullSet)에 추가
 *
 * ※ ProductSet도 하나의 ProductComponent입니다. 그래서 다른 세트의 구성 상품이 될 수 있습니다.
 *   v1에서 장바구니가 하던 종류 확인과 가격 계산이 어떻게 바뀌었는지 비교해 보세요.
 * ---------------------------------------------------------------------
 *
 * [복합체 패턴에서 사용한 자바 표현]
 *   - interface  : 단일 상품과 세트 상품이 함께 지켜야 하는 약속
 *   - implements : 클래스가 인터페이스에 선언된 메서드를 구현하겠다는 선언
 *   - 다형성     : 같은 getPrice()를 호출해도 실제 상품에 따라 실행되는 코드가 달라짐
 *   - 재귀 호출  : 세트의 getPrice() 안에서 하위 세트의 getPrice()를 다시 호출
 */
public class ProductDemo {
    public static void main(String[] args) {
        // 가격은 원 단위입니다. 예) 100_000은 100000과 같은 숫자입니다.
        Product monitor = new Product("게이밍 모니터", 300_000);
        Product chair = new Product("게이밍 의자", 200_000);
        Product keyboard = new Product("게이밍 키보드", 100_000);
        Product mouse = new Product("게이밍 마우스", 50_000);
        Product headset = new Product("게이밍 헤드셋", 80_000);

        // [세트 구성 1단계] 키보드 + 마우스 + 헤드셋 = 23만 원
        ProductSet accessories = new ProductSet("게이밍 주변기기 세트",
                List.of(keyboard, mouse, headset));

        // [세트 구성 2단계] 모니터 + 의자 + 주변기기 세트 = 73만 원
        ProductSet fullSet = new ProductSet("게이밍 풀세트",
                List.of(monitor, chair, accessories));

        // 세 가지 가격을 각각 조회합니다. 풀세트 안에 이미 키보드와 주변기기 세트가 있습니다.
        ShoppingCart cart = new ShoppingCart();
        cart.printPrice(keyboard);
        cart.printPrice(accessories);
        cart.printPrice(fullSet);
    }
}

// [Client] 장바구니는 공통 약속인 getName()과 getPrice()만 사용합니다.
class ShoppingCart {
    void printPrice(ProductComponent item) {
        // %,d는 730000을 730,000처럼 천 단위로 구분해서 출력합니다.
        System.out.printf(Locale.KOREA, "%s | %,d원%n", item.getName(), item.getPrice());
    }
}

// [Component] 단일 상품과 세트 상품 모두 이름과 가격을 알려 줄 수 있어야 합니다.
interface ProductComponent {
    String getName();
    int getPrice();
}

// [Leaf] 내부에 다른 상품이 없는 단일 상품입니다.
class Product implements ProductComponent {
    private final String name;
    private final int price;

    Product(String name, int price) {
        this.name = name;
        this.price = price;
    }

    @Override
    public String getName() {
        return name;
    }

    // 단일 상품에 도착하면 저장한 가격을 바로 돌려줍니다.
    @Override
    public int getPrice() {
        return price;
    }
}

// [Composite] 세트도 하나의 상품이고, 내부에 여러 상품을 가질 수 있습니다.
class ProductSet implements ProductComponent {
    private final String name;
    // Product와 ProductSet 모두 ProductComponent를 구현하므로 같은 목록에 담을 수 있습니다.
    private final List<ProductComponent> items;

    ProductSet(String name, List<ProductComponent> items) {
        this.name = name;
        // 세트를 만들 때 구성 목록을 확정합니다. 이후 원래 목록을 수정해도 구성은 유지됩니다.
        this.items = List.copyOf(items);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getPrice() {
        // 메서드를 호출할 때마다 total이 새로 생깁니다. 풀세트와 주변기기 세트의 합계는 따로 계산합니다.
        int total = 0;
        for (ProductComponent item : items) {
            // 단일 상품이면 가격을 바로 받고, 세트면 이 메서드가 그 세트에서 다시 실행됩니다.
            total += item.getPrice();
        }
        // 주변기기 세트는 풀세트에 23만 원, 풀세트는 장바구니에 73만 원을 돌려줍니다.
        return total;
    }
}
