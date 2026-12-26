package decorator.v2;

import java.util.Locale;

/**
 * [데코레이터 패턴 - v2: 기존 상품을 옵션 객체로 감싸서 설명과 가격을 덧붙이는 방식]
 *
 * 전체 처리 순서 (쇼핑백까지 선택한 경우)
 * 1) main()에서 머그컵을 선물 포장, 메시지 카드, 쇼핑백 순서로 감쌈
 * 2) printPrice()에서 가장 바깥쪽 쇼핑백에 설명과 가격을 요청
 * 3) 쇼핑백 → 메시지 카드 → 선물 포장 → 머그컵 순서로 가격을 물어봄
 * 4) 머그컵의 10,000원에 선물 포장 2,000원, 메시지 카드 1,000원, 쇼핑백 500원을 더해 반환
 *
 * ---------------------------------------------------------------------
 * [쇼핑백 옵션을 추가하는 방법]
 *   1단계. ProductDecorator를 상속받아 쇼핑백 이름과 가격을 더하는 ShoppingBagDecorator 추가
 *   2단계. main()에서 쇼핑백을 선택한 상품을 ShoppingBagDecorator로 감싸기
 *
 * ※ Mug와 기존 옵션 클래스는 그대로 둡니다.
 *   아래에서 withCard의 가격과 withBag의 가격이 왜 다른지 확인해 보세요.
 * ---------------------------------------------------------------------
 *
 * [데코레이터 패턴에서 사용한 자바 표현]
 *   - interface       : 머그컵과 옵션 모두 설명과 가격을 알려 주기로 한 약속
 *   - abstract        : 여기서는 공통 동작을 물려주기 위한 부모 클래스. 직접 new로 만들 수 없음
 *   - extends         : 옵션 클래스가 부모인 ProductDecorator의 기능을 물려받음
 *   - super(product)  : 부모의 생성자에 감쌀 상품을 전달
 *   - super.getPrice(): 부모의 getPrice()를 호출해 안쪽 상품의 가격을 받음
 *   - @Override       : 인터페이스나 부모에 있는 메서드를 올바르게 구현했는지 컴파일러가 확인
 */
public class MugDemo {
    public static void main(String[] args) {
        // 옵션을 추가할 때마다 새 객체를 만듭니다. 원래 머그컵은 그대로 남습니다.
        Product mug = new Mug();
        printPrice(mug);

        Product wrapped = new GiftWrapDecorator(mug);
        printPrice(wrapped);

        // 머그컵 대신 선물 포장까지 마친 상품을 전달해야 포장 비용도 포함됩니다.
        Product withCard = new MessageCardDecorator(wrapped);
        printPrice(withCard);

        // [쇼핑백 추가 2단계] 메시지 카드까지 포함한 13,000원짜리 상품을 감쌉니다.
        Product withBag = new ShoppingBagDecorator(withCard);
        printPrice(withBag);

        // 처음 만든 mug를 다시 사용하면 포장, 카드, 쇼핑백 없이 각인만 추가할 수 있습니다.
        Product engraved = new EngravingDecorator(mug);
        printPrice(engraved);
    }

    // [Client] 어떤 옵션을 선택했는지 몰라도 Product에 설명과 가격을 물어볼 수 있습니다.
    private static void printPrice(Product product) {
        System.out.printf(Locale.KOREA, "%s | %,d원%n", product.getDescription(), product.getPrice());
    }
}

// [Component] 기본 상품도, 옵션으로 감싼 상품도 이 두 메서드를 제공합니다.
interface Product {
    String getDescription();
    int getPrice();
}

// [ConcreteComponent] 더 이상 안쪽에 물어볼 상품이 없으므로 기본 설명과 가격을 바로 반환합니다.
class Mug implements Product {
    @Override
    public String getDescription() {
        return "머그컵";
    }

    @Override
    public int getPrice() {
        return 10_000;
    }
}

// [Decorator] 모든 옵션이 공통으로 하는 일은 안쪽 상품 하나를 보관하고 요청을 전달하는 것입니다.
abstract class ProductDecorator implements Product {
    // final이므로 생성자에서 정한 안쪽 상품을 다른 상품으로 바꿀 수 없습니다.
    private final Product product;

    ProductDecorator(Product product) {
        // 왼쪽은 이 객체의 변수, 오른쪽은 생성자로 전달받은 상품입니다.
        this.product = product;
    }

    @Override
    public String getDescription() {
        return product.getDescription();
    }

    @Override
    public int getPrice() {
        // product가 다른 옵션이면 그 옵션의 getPrice()가 실행됩니다.
        return product.getPrice();
    }
}

// [ConcreteDecorator] 선물 포장은 부모가 받아 온 설명과 가격에 자신의 몫만 추가합니다.
class GiftWrapDecorator extends ProductDecorator {
    GiftWrapDecorator(Product product) {
        super(product);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + 선물 포장";
    }

    @Override
    public int getPrice() {
        // 안쪽이 머그컵이면 10,000원 + 2,000원 = 12,000원
        return super.getPrice() + 2_000;
    }
}

// [ConcreteDecorator] 메시지 카드는 안쪽에 어떤 상품이 있는지 확인할 필요가 없습니다.
class MessageCardDecorator extends ProductDecorator {
    MessageCardDecorator(Product product) {
        super(product);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + 메시지 카드";
    }

    @Override
    public int getPrice() {
        // 안쪽이 선물 포장된 머그컵이면 12,000원 + 1,000원 = 13,000원
        return super.getPrice() + 1_000;
    }
}

// [ConcreteDecorator] 이니셜 각인만 선택한 경우에는 머그컵 가격에 바로 3,000원을 더합니다.
class EngravingDecorator extends ProductDecorator {
    EngravingDecorator(Product product) {
        super(product);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + 이니셜 각인";
    }

    @Override
    public int getPrice() {
        return super.getPrice() + 3_000;
    }
}

// [쇼핑백 추가 1단계] 쇼핑백을 선택했을 때 달라지는 설명과 가격을 이 클래스에 모읍니다.
class ShoppingBagDecorator extends ProductDecorator {
    ShoppingBagDecorator(Product product) {
        super(product);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + 쇼핑백";
    }

    @Override
    public int getPrice() {
        // 부모가 안쪽 상품에서 받아 온 13,000원에 쇼핑백 가격 500원을 더합니다.
        return super.getPrice() + 500;
    }
}
