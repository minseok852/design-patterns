package composite.v1;

import java.util.List;
import java.util.Locale;

/**
 * [복합체 패턴 - v1: 장바구니가 상품 종류를 확인하고 세트 가격까지 직접 계산하는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 단일 상품 5개를 만들고 주변기기 세트와 풀세트를 구성
 * 2) ShoppingCart.printPrice()에서 단일 상품인지 세트 상품인지 확인
 * 3) 단일 상품이면 저장된 가격을 조회하고 세트이면 calculateSetPrice()로 합산
 * 4) 세트 안에서 다른 세트를 만나면 같은 계산 메서드를 다시 호출
 *
 * ---------------------------------------------------------------------
 * [세트 안에 다른 세트를 넣는 방법]
 *   1단계. 키보드, 마우스, 헤드셋으로 주변기기 세트(accessories) 생성
 *   2단계. 모니터, 의자와 함께 accessories를 풀세트(fullSet)에 추가
 *
 * ※ 세트 안의 세트까지 계산하려면 장바구니가 어디까지 알아야 할까요?
 *   아래 printPrice()와 calculateSetPrice()에서 상품 종류를 구분하는 부분을 찾아보세요.
 *   v2에서는 각 상품에 가격 계산을 맡깁니다.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - Object     : 모든 자바 객체를 담을 수 있는 타입. 여기서는 두 종류의 상품을 한 목록에 보관
 *   - instanceof : 실제 객체가 어떤 타입인지 확인 (예: item instanceof Product product)
 *   - 재귀 호출  : 메서드가 자기 자신을 다시 호출하는 것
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

// 가격을 물어볼 때마다 장바구니가 상품 종류에 맞는 계산 방법을 선택합니다.
class ShoppingCart {
    void printPrice(Object item) {
        // instanceof가 참이면 해당 객체를 product 또는 set이라는 이름으로 사용할 수 있습니다.
        if (item instanceof Product product) {
            System.out.printf(Locale.KOREA, "%s | %,d원%n", product.getName(), product.getPrice());
        } else if (item instanceof ProductSet set) {
            System.out.printf(Locale.KOREA, "%s | %,d원%n", set.getName(), calculateSetPrice(set));
        } else {
            throw new IllegalArgumentException("지원하지 않는 상품입니다.");
        }
    }

    private int calculateSetPrice(ProductSet set) {
        int total = 0;
        // 풀세트 안의 모니터, 의자, 주변기기 세트를 순서대로 꺼냅니다.
        for (Object item : set.getItems()) {
            if (item instanceof Product product) {
                total += product.getPrice();
            } else if (item instanceof ProductSet nestedSet) {
                // [재귀 호출] 주변기기 세트의 합계 23만 원을 받아 풀세트의 50만 원에 더합니다.
                total += calculateSetPrice(nestedSet);
            } else {
                throw new IllegalArgumentException("지원하지 않는 구성 상품입니다.");
            }
        }
        return total;
    }
}

// 단일 상품은 자신의 가격을 가지고 있습니다.
class Product {
    private final String name;
    private final int price;

    Product(String name, int price) {
        this.name = name;
        this.price = price;
    }

    String getName() {
        return name;
    }

    int getPrice() {
        return price;
    }
}

// 세트 상품은 이름과 구성 목록을 보관합니다. 합산은 장바구니가 담당합니다.
class ProductSet {
    private final String name;
    private final List<Object> items;

    ProductSet(String name, List<Object> items) {
        this.name = name;
        this.items = List.copyOf(items);
    }

    String getName() {
        return name;
    }

    List<Object> getItems() {
        return items;
    }
}
