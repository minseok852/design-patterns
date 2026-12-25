package prototype.v2;

import java.util.ArrayList;
import java.util.List;

/**
 * [프로토타입 패턴 - v2: 상품 객체를 새로 만들고 사이즈 목록은 공유하는 얕은 복사]
 *
 * 전체 처리 순서
 * 1) 복사의 기준이 되는 블랙 후드티(프로토타입)를 한 번 생성
 * 2) black.copy(...)를 호출해 화이트, 그레이, 네이비 상품을 생성
 * 3) 화이트에서 XL을 삭제한 뒤 원본인 블랙과 다른 색상의 사이즈도 확인
 *
 * ---------------------------------------------------------------------
 * [새로운 색상(화이트)을 추가하는 방법]
 *   1단계. Hoodie의 copy()에서 기존 상품 정보를 새 상품에 전달
 *   2단계. main()에서 black.copy("H-102", "화이트", 50) 호출
 *
 * ※ 화이트만 수정했는데 왜 블랙에서도 XL이 사라질까요?
 *   상품은 네 개지만 사이즈 목록은 하나입니다. v3의 copy()와 마지막 인자를 비교해 보세요.
 * ---------------------------------------------------------------------
 *
 * [v2에서 새로 알아두면 좋은 표현]
 *   - 참조       : 객체를 가리키는 값. 여기서는 네 상품의 sizes가 같은 목록을 가리킴
 *   - 얕은 복사  : 새 상품에 원본의 필드 값을 복사할 때 목록을 가리키는 참조도 그대로 복사
 *   - ==         : 두 객체 변수가 같은 객체를 가리키는지 확인할 때 사용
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
    // 마지막에 sizes를 그대로 넘기므로 원본과 복사본이 같은 목록을 사용합니다.
    Hoodie copy(String newId, String newColor, int newStock) {
        return new Hoodie(newId, newColor, newStock, name, price, brand, category, material,
                shippingFee, country, washGuide, sizes);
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
