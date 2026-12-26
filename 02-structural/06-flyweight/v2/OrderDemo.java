package flyweight.v2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [플라이웨이트 패턴 - v2: 같은 색상의 티셔츠 주문이 사진 한 벌을 공유하는 방식]
 *
 * 전체 처리 순서
 * 1) 흰 티셔츠 주문 세 건과 검은 티셔츠 주문 한 건을 차례대로 불러옴
 * 2) 보관소가 색상별 사진을 찾고, 처음 요청한 사진만 생성
 * 3) 네 주문의 목록을 출력하고 민지와 준호가 같은 사진 객체를 쓰는지 확인
 * 4) 준호의 수량을 3장으로 바꾼 뒤 두 사람의 주문을 다시 출력
 *
 * ---------------------------------------------------------------------
 * [검은 티셔츠 주문을 추가하면?]
 *   흰 티셔츠 3건까지 사진 생성 1회 → 검은 티셔츠 1건 추가 후 총 2회
 *   ※ [색상 추가] 주문을 흰 티셔츠로 바꿔서 생성 횟수를 비교해 보세요.
 * ---------------------------------------------------------------------
 *
 * [v2에서 먼저 알아두면 좋은 자바 표현]
 *   - Map<String, ProductPhoto> : 사진 이름을 열쇠로 사용해 해당 사진 객체를 찾는 보관소
 *   - get / put : 열쇠에 해당하는 값을 꺼내거나 저장하는 메서드
 *   - null      : 여기서는 그 이름으로 보관한 사진이 아직 없다는 뜻
 */
public class OrderDemo {
    public static void main(String[] args) {
        System.out.println("[주문 불러오기]");
        // 네 주문이 같은 보관소에서 사진을 찾습니다.
        PhotoFactory photos = new PhotoFactory();
        Order minji = new Order("A101", "민지", 2, photos.getPhoto("흰 티셔츠"));
        Order junho = new Order("A102", "준호", 1, photos.getPhoto("흰 티셔츠"));
        Order sua = new Order("A103", "수아", 3, photos.getPhoto("흰 티셔츠"));
        // [색상 추가] 지우는 사진이 다른 검은 티셔츠를 주문했습니다.
        Order jiu = new Order("A104", "지우", 1, photos.getPhoto("검은 티셔츠"));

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

// [Context] 주문마다 달라지는 번호, 고객, 수량과 공유 사진을 가리키는 참조를 보관합니다.
class Order {
    private final String number;
    private final String customer;
    private int quantity;
    private final ProductPhoto photo;

    Order(String number, String customer, int quantity, ProductPhoto photo) {
        this.number = number;
        this.customer = customer;
        this.quantity = quantity;
        // 보관소에서 받은 객체를 그대로 가리킵니다.
        this.photo = photo;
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

// [Flyweight Factory] 사진 이름 하나에 ProductPhoto 한 벌을 연결해 둡니다.
class PhotoFactory {
    private final Map<String, ProductPhoto> photos = new HashMap<>();

    ProductPhoto getPhoto(String name) {
        ProductPhoto photo = photos.get(name);
        if (photo == null) {
            photo = new ProductPhoto(name);
            photos.put(name, photo);
        } else {
            System.out.println("사진 재사용 | " + name);
        }
        return photo;
    }
}

// [Flyweight] 같은 사진을 쓰는 주문들이 공유합니다. 주문 수량은 Order가 보관합니다.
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
