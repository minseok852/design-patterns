package decorator.v1;

import java.util.Locale;

/**
 * [데코레이터 패턴 - v1: 머그컵이 선택한 옵션을 확인하고 설명과 가격을 직접 계산하는 방식]
 *
 * 전체 처리 순서
 * 1) main()에서 기본 가격이 10,000원인 머그컵 생성
 * 2) 선물 포장, 메시지 카드, 쇼핑백을 하나씩 선택할 때마다 같은 머그컵의 선택 상태를 변경
 * 3) getDescription()에서 선택한 옵션의 이름을 상품명 뒤에 추가
 * 4) getPrice()에서 기본 가격에 선택한 옵션의 금액을 더해 반환
 *
 * ---------------------------------------------------------------------
 * [쇼핑백 옵션을 추가하는 방법]
 *   1단계. Mug에 쇼핑백 선택 여부를 저장할 변수와 addShoppingBag() 추가
 *   2단계. getDescription()에 쇼핑백 이름을 붙이는 조건문 추가
 *   3단계. getPrice()에 500원을 더하는 조건문 추가
 *   4단계. main()에서 쇼핑백 선택
 *
 * ※ 가격을 계산하는 조건문만 추가하면 영수증에 쇼핑백 이름이 빠집니다.
 *   v2에서는 쇼핑백 이름과 가격을 어디에 작성하는지 비교해 보세요.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - boolean : true(선택) 또는 false(미선택)를 저장하는 타입
 *   - if      : 괄호 안의 조건이 true일 때만 중괄호 안의 코드를 실행
 *   - +=      : 기존 값에 숫자를 더하거나 문자열을 이어 붙인 뒤 다시 저장
 */
public class MugDemo {
    public static void main(String[] args) {
        // 같은 머그컵에 옵션을 하나씩 추가하면서 중간 가격도 확인합니다.
        Mug mug = new Mug();
        printPrice(mug);

        mug.addGiftWrap();
        printPrice(mug);

        mug.addMessageCard();
        printPrice(mug);

        // [쇼핑백 추가 4단계] 선물 포장과 메시지 카드가 선택된 머그컵에 쇼핑백을 추가합니다.
        mug.addShoppingBag();
        printPrice(mug);

        // 이니셜 각인만 선택하려면 옵션이 없는 새 머그컵에서 시작합니다.
        Mug engraved = new Mug();
        engraved.addEngraving();
        printPrice(engraved);
    }

    private static void printPrice(Mug mug) {
        // %,d는 13500을 13,500처럼 천 단위로 구분해서 출력합니다.
        System.out.printf(Locale.KOREA, "%s | %,d원%n", mug.getDescription(), mug.getPrice());
    }
}

// 머그컵이 모든 옵션의 선택 여부, 이름, 가격을 관리합니다.
class Mug {
    // boolean 타입의 인스턴스 변수는 처음에 모두 false입니다.
    private boolean giftWrap;
    private boolean messageCard;
    private boolean engraving;

    // [쇼핑백 추가 1단계] 쇼핑백 선택 여부를 기억합니다.
    private boolean shoppingBag;

    void addShoppingBag() {
        shoppingBag = true;
    }

    void addGiftWrap() {
        giftWrap = true;
    }

    void addMessageCard() {
        messageCard = true;
    }

    void addEngraving() {
        engraving = true;
    }

    String getDescription() {
        String description = "머그컵";
        if (giftWrap) {
            description += " + 선물 포장";
        }
        if (messageCard) {
            description += " + 메시지 카드";
        }
        if (engraving) {
            description += " + 이니셜 각인";
        }
        // [쇼핑백 추가 2단계] 선택한 경우에만 상품 설명에 표시합니다.
        if (shoppingBag) {
            description += " + 쇼핑백";
        }
        return description;
    }

    int getPrice() {
        // 조회할 때마다 기본 가격부터 다시 계산합니다. 10_000은 10000과 같은 숫자입니다.
        int price = 10_000;
        if (giftWrap) {
            price += 2_000;
        }
        if (messageCard) {
            price += 1_000;
        }
        if (engraving) {
            price += 3_000;
        }
        // [쇼핑백 추가 3단계] 선택한 경우에만 500원을 더합니다.
        if (shoppingBag) {
            price += 500;
        }
        return price;
    }
}
