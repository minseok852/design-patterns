package prototype.v3;

import java.util.ArrayList;
import java.util.List;

/**
 * [프로토타입 패턴 - v3: 상품과 수정 가능한 사이즈 목록을 각각 새로 만드는 깊은 복사]
 *
 * 전체 처리 순서
 * 1) 복사의 기준이 되는 블랙 후드티 생성
 * 2) black.copy(...)를 호출할 때마다 새 상품에 독립적인 사이즈 목록 전달
 * 3) 화이트에서 XL을 삭제한 뒤 블랙, 그레이, 네이비에는 XL이 남아 있는지 확인
 *
 * ---------------------------------------------------------------------
 * [새로운 색상(화이트)을 추가하는 방법]
 *   1단계. Hoodie의 copy()에서 {@code new ArrayList<>(sizes)}로 새 목록을 만들어 전달
 *   2단계. v2와 동일하게 main()에서 black.copy("H-102", "화이트", 50) 호출
 *
 * ※ v2와 v3는 호출 방법이 같습니다. 복사 범위를 결정하는 곳은 Hoodie.copy()입니다.
 * ---------------------------------------------------------------------
 *
 * [깊은 복사에서 확인할 점]
 *   - 이 상품에서 따로 수정할 수 있는 데이터는 사이즈 목록입니다.
 *   - 목록 안의 String은 내용을 바꿀 수 없어 같은 문자열을 함께 사용해도 됩니다.
 *   - 항목 자체가 수정 가능한 객체라면 각 항목까지 따로 복사할지 결정해야 합니다.
 */
public class HoodieDemo {
    public static void main(String[] args) {
        // 첫 상품인 블랙을 원본으로 사용합니다.
        Hoodie black = new Hoodie("H-101", "블랙", 100,
                "오버핏 후드티", 39000, "ABC", "남성 의류", "면 100%",
                3000, "대한민국", "찬물 세탁", new ArrayList<>(List.of("S", "M", "L", "XL")));

        // [화이트 추가 2단계] 달라지는 상품 번호, 색상, 재고만 넘깁니다.
        Hoodie white = black.copy("H-102", "화이트", 50);
        Hoodie gray = black.copy("H-103", "그레이", 70);
        Hoodie navy = black.copy("H-104", "네이비", 30);

        // 상품 자체와 그 안의 사이즈 목록을 따로 비교해 보세요.
        System.out.println("같은 상품 객체인가? " + (black == white));
        System.out.println("같은 사이즈 목록인가? " + black.sharesSizesWith(white));

        // 화이트 XL만 품절됐습니다. 나머지 상품은 어떻게 될까요?
        white.removeSize("XL");
        System.out.println("화이트 XL 삭제 후");
        black.printSummary();
        white.printSummary();
        gray.printSummary();
        navy.printSummary();
    }
}

// 색상별로 등록한 후드티 한 개의 상품 정보
class Hoodie {
    // 색상별로 달라지는 값
    private final String productId;
    private final String color;
    private final int stock;

    // 모든 색상에 공통으로 사용하는 값
    private final String name;
    private final int price;
    private final String brand;
    private final String category;
    private final String material;
    private final int shippingFee;
    private final String country;
    private final String washGuide;

    // final은 sizes에 다른 목록을 다시 대입하는 것을 막습니다. 목록 안의 항목은 삭제할 수 있습니다.
    private final List<String> sizes;

    Hoodie(String productId, String color, int stock, String name, int price,
           String brand, String category, String material, int shippingFee,
           String country, String washGuide, List<String> sizes) {
        this.productId = productId;
        this.color = color;
        this.stock = stock;
        this.name = name;
        this.price = price;
        this.brand = brand;
        this.category = category;
        this.material = material;
        this.shippingFee = shippingFee;
        this.country = country;
        this.washGuide = washGuide;
        this.sizes = sizes;
    }

    // [화이트 추가 1단계] black.copy(...)를 호출하면 이 메서드 안의 this는 블랙 상품입니다.
    // 마지막에 새 목록을 넘깁니다. 원본에 있는 사이즈를 가져와 복사본 전용 목록에 담습니다.
    Hoodie copy(String newId, String newColor, int newStock) {
        return new Hoodie(newId, newColor, newStock, name, price, brand, category, material,
                shippingFee, country, washGuide, new ArrayList<>(sizes));
    }

    // 목록의 내용이 같아도 서로 다른 목록이면 == 결과는 false입니다.
    boolean sharesSizesWith(Hoodie other) {
        return this.sizes == other.sizes;
    }

    // 화이트에서 호출하면 화이트가 가리키는 목록에서 "XL"을 삭제합니다.
    void removeSize(String size) {
        sizes.remove(size);
    }

    // 복사 결과를 비교하기 위해 상품 번호, 색상, 재고, 가격, 사이즈를 출력합니다.
    void printSummary() {
        System.out.println(productId + " | " + color + " | " + stock + "개 | " + price + "원 | " + sizes);
    }
}
