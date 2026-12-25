package prototype.v1;

import java.util.ArrayList;
import java.util.List;

/**
 * [프로토타입 패턴 - v1: 색상별로 상품 정보를 전부 입력해서 직접 생성하는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 블랙, 화이트, 그레이, 네이비 후드티를 하나씩 생성
 * 2) 색상별로 사이즈 목록을 따로 만들고 화이트에서만 XL 삭제
 * 3) 네 상품을 출력해 다른 색상에서도 XL이 사라졌는지 확인
 *
 * ---------------------------------------------------------------------
 * [새로운 색상(화이트)을 추가하는 방법]
 *   1단계. 블랙과 같은 상품명, 가격, 브랜드, 소재 등을 생성자에 다시 입력
 *   2단계. 화이트의 상품 번호, 색상, 재고를 입력하고 판매할 사이즈 목록도 새로 생성
 *
 * ※ 화이트 가격만 실수로 3900으로 적어도 컴파일됩니다.
 *   v2에서는 같은 정보를 다시 적는 대신 블랙 상품에 복사를 요청합니다.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - {@code List<String>} : "S", "M" 같은 문자열을 순서대로 담는 목록
 *   - List.of(...) : 처음에 판매할 사이즈를 나열한 목록. 여기에 직접 추가하거나 삭제할 수 없음
 *   - ArrayList    : 항목을 추가하거나 삭제할 수 있는 목록. 아래 new ArrayList(...) 참고
 */
public class HoodieDemo {
    public static void main(String[] args) {
        // 먼저 블랙 상품을 등록합니다.
        Hoodie black = new Hoodie("H-101", "블랙", 100,
                "오버핏 후드티", 39000, "ABC", "남성 의류", "면 100%",
                3000, "대한민국", "찬물 세탁", new ArrayList<>(List.of("S", "M", "L", "XL")));

        // [화이트 추가 1~2단계] 공통 정보를 다시 적고 새 상품에 사용할 목록도 따로 만듭니다.
        Hoodie white = new Hoodie("H-102", "화이트", 50,
                "오버핏 후드티", 39000, "ABC", "남성 의류", "면 100%",
                3000, "대한민국", "찬물 세탁", new ArrayList<>(List.of("S", "M", "L", "XL")));
        Hoodie gray = new Hoodie("H-103", "그레이", 70,
                "오버핏 후드티", 39000, "ABC", "남성 의류", "면 100%",
                3000, "대한민국", "찬물 세탁", new ArrayList<>(List.of("S", "M", "L", "XL")));
        Hoodie navy = new Hoodie("H-104", "네이비", 30,
                "오버핏 후드티", 39000, "ABC", "남성 의류", "면 100%",
                3000, "대한민국", "찬물 세탁", new ArrayList<>(List.of("S", "M", "L", "XL")));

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
