package proxy.v1;

import java.util.List;

/**
 * [프록시 패턴 - v1: 리뷰 목록을 열 때 모든 원본을 미리 준비하는 방식]
 *
 * 전체 처리 순서
 * 1) 민지, 준호, 수아의 원본 사진 세 장을 준비. 한 장마다 5MB 할당
 * 2) 화면에는 먼저 세 사진의 미리보기 제목을 출력
 * 3) 준호의 사진을 두 번, 수아의 사진을 한 번 클릭
 * 4) 세 번 모두 이미 준비해 둔 원본을 바로 표시
 *
 * ---------------------------------------------------------------------
 * [사진을 누르지 않고 페이지를 닫으면?]
 *   main()의 [원본 클릭] 세 줄을 잠시 주석 처리해 보세요.
 *   클릭이 없어도 목록을 만들 때 원본 세 장을 이미 불러왔습니다.
 * ---------------------------------------------------------------------
 *
 * [v1에서 먼저 알아두면 좋은 자바 표현]
 *   - List.of(...)       : 사진을 적은 순서대로 담은 목록을 만듦
 *   - photos.get(1)      : 목록의 두 번째 사진을 꺼냄. 첫 번째 위치는 0
 *   - new byte[5_000_000]: 원본 사진 한 장의 크기를 흉내 내는 배열
 */
public class ReviewPhotoDemo {
    public static void main(String[] args) {
        System.out.println("[리뷰 목록 열기]");
        ReviewPage page = new ReviewPage(List.of(
                new RealPhoto("민지의 착용 사진"),
                new RealPhoto("준호의 옷감 사진"),
                new RealPhoto("수아의 소매 사진")
        ));
        page.showPreviews();

        // [원본 클릭] 같은 사진을 연속해서 누른 뒤 다른 사진으로 이동합니다.
        page.openOriginal(1);
        page.openOriginal(1);
        page.openOriginal(2);
    }
}

// [Client] 화면은 미리보기 제목을 보여 주고, 클릭한 위치의 사진에 원본 표시를 요청합니다.
class ReviewPage {
    private final List<RealPhoto> photos;

    ReviewPage(List<RealPhoto> photos) {
        this.photos = photos;
    }

    void showPreviews() {
        for (RealPhoto photo : photos) {
            System.out.println("미리보기 | " + photo.getTitle());
        }
    }

    void openOriginal(int index) {
        RealPhoto photo = photos.get(index);
        System.out.println("[클릭] " + photo.getTitle());
        photo.showOriginal();
    }
}

// [실제 사진] 목록을 준비하면서 이 객체를 만들면 원본 데이터도 함께 준비됩니다.
class RealPhoto {
    private final String title;
    // 실제 파일을 내려받는 과정은 5MB 배열을 할당하는 것으로 대신합니다.
    private final byte[] originalData = new byte[5_000_000];

    RealPhoto(String title) {
        this.title = title;
        System.out.printf("원본 로딩 | %s | %dMB%n", title, originalData.length / 1_000_000);
    }

    public String getTitle() {
        return title;
    }

    public void showOriginal() {
        System.out.println("원본 표시 | " + title);
    }
}
