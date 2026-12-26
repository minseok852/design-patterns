package flyweight.v1;

import java.util.List;

/**
 * [플라이웨이트 패턴 - v1: 주문을 불러올 때마다 상품 사진을 새로 만드는 방식]
 *
 * 전체 처리 순서
 * 1) 흰 티셔츠 주문 세 건과 검은 티셔츠 주문 한 건을 차례대로 불러옴
 * 2) 각 주문이 자신의 ProductPhoto를 만들고 사진 데이터 200KB를 보관
 * 3) 네 주문의 목록을 출력하고 민지와 준호가 같은 사진 객체를 쓰는지 확인
 * 4) 준호의 수량을 3장으로 바꾼 뒤 두 사람의 주문을 다시 출력
 *
 * ---------------------------------------------------------------------
 * [검은 티셔츠 주문을 추가하면?]
 *   흰 티셔츠 3건까지 사진 생성 3회 → 검은 티셔츠 1건 추가 후 총 4회
 *   ※ [색상 추가] 주문을 흰 티셔츠로 바꿔서 생성 횟수를 비교해 보세요.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - new byte[200_000] : 사진 한 벌의 크기를 흉내 내는 200,000바이트 배열
 *   - final             : 처음 받은 사진을 계속 가리키도록 참조를 고정
 *   - ==                : 두 변수가 메모리의 같은 객체를 가리키는지 비교
 */
public class OrderDemo {
    public static void main(String[] args) {
        System.out.println("[주문 불러오기]");
        Order minji = new Order("A101", "민지", 2, "흰 티셔츠");
        Order junho = new Order("A102", "준호", 1, "흰 티셔츠");
        Order sua = new Order("A103", "수아", 3, "흰 티셔츠");
        // [색상 추가] 지우는 사진이 다른 검은 티셔츠를 주문했습니다.
        Order jiu = new Order("A104", "지우", 1, "검은 티셔츠");

        System.out.println("[주문 목록]");
        for (Order order : List.of(minji, junho, sua, jiu)) {
            order.print();
        }
        System.out.println("민지와 준호의 사진 객체가 같은가? " + minji.hasSamePhotoAs(junho));

        System.out.println("[준호의 수량을 3장으로 변경]");
        junho.changeQuantity(3);
        minji.print();
        junho.print();
    }
}

// [주문] 주문 정보와 이 주문에서 쓸 상품 사진을 함께 보관합니다.
class Order {
    private final String number;
    private final String customer;
    private int quantity;
    private final ProductPhoto photo;

    Order(String number, String customer, int quantity, String photoName) {
        this.number = number;
        this.customer = customer;
        this.quantity = quantity;
        // 이름이 같아도 new를 실행할 때마다 별도의 사진이 생깁니다.
        this.photo = new ProductPhoto(photoName);
    }

    boolean hasSamePhotoAs(Order other) {
        // 사진 이름이 같은지를 묻는 게 아니라 실제로 같은 객체를 쓰는지 확인합니다.
        return photo == other.photo;
    }

    void changeQuantity(int quantity) {
        this.quantity = quantity;
    }

    void print() {
        System.out.printf("%s | %s | %s | %d장%n", number, customer, photo.getName(), quantity);
    }
}

// [상품 사진] 이름이 같아도 객체마다 자기 몫의 사진 데이터를 가집니다.
class ProductPhoto {
    private final String name;
    // 실제 이미지 파일 대신 같은 크기의 배열을 사용합니다. 배열은 외부에 노출하지 않습니다.
    private final byte[] data = new byte[200_000];

    ProductPhoto(String name) {
        this.name = name;
        System.out.printf("사진 생성 | %s | %dKB%n", name, data.length / 1_000);
    }

    String getName() {
        return name;
    }
}
