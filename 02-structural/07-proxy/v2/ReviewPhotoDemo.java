package proxy.v2;

import java.util.List;

/**
 * [프록시 패턴 - v2: 사진 대리인이 클릭 요청을 받고 필요한 원본만 준비하는 방식]
 *
 * 전체 처리 순서
 * 1) 민지, 준호, 수아의 사진 프록시 세 개를 준비. 아직 원본은 0장
 * 2) 화면에는 먼저 세 사진의 미리보기 제목을 출력
 * 3) 준호의 사진을 두 번, 수아의 사진을 한 번 클릭
 * 4) 세 번 모두 프록시가 요청을 받고, 준호의 두 번째 클릭에서만 캐시 사용
 *
 * ---------------------------------------------------------------------
 * [사진을 누르지 않고 페이지를 닫으면?]
 *   main()의 [원본 클릭] 세 줄을 잠시 주석 처리해 보세요.
 *   미리보기 제목만 읽으므로 RealPhoto 생성자는 한 번도 실행되지 않습니다.
 * ---------------------------------------------------------------------
 *
 * [v2에서 먼저 알아두면 좋은 자바 표현]
 *   - implements : 실제 사진과 프록시가 ReviewPhoto의 같은 약속을 구현
 *   - null       : 이 프록시가 아직 보관한 원본이 없다는 뜻
 *   - @Override  : 인터페이스에서 약속한 메서드를 구현했는지 확인
 */
public class ReviewPhotoDemo {
    public static void main(String[] args) {
        System.out.println("[리뷰 목록 열기]");
        ReviewPage page = new ReviewPage(List.of(
                new PhotoProxy("민지의 착용 사진"),
                new PhotoProxy("준호의 옷감 사진"),
                new PhotoProxy("수아의 소매 사진")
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
    private final List<ReviewPhoto> photos;

    ReviewPage(List<ReviewPhoto> photos) {
        this.photos = photos;
    }

    void showPreviews() {
        for (ReviewPhoto photo : photos) {
            System.out.println("미리보기 | " + photo.getTitle());
        }
    }

    void openOriginal(int index) {
        ReviewPhoto photo = photos.get(index);
        System.out.println("[클릭] " + photo.getTitle());
        photo.showOriginal();
    }
}

// [Subject] 화면은 실제 사진과 대리인에게 같은 방법으로 제목을 묻고 원본 표시를 요청합니다.
interface ReviewPhoto {
    String getTitle();
    void showOriginal();
}

// [Proxy] 사진 하나의 대리인입니다. 미리보기 제목은 원본을 준비하지 않고도 알려 줄 수 있습니다.
class PhotoProxy implements ReviewPhoto {
    private final String title;
    private RealPhoto cachedOriginal;

    PhotoProxy(String title) {
        this.title = title;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void showOriginal() {
        System.out.println("프록시 요청 접수 | " + title);
        // [지연 로딩] 필드의 초기값은 null입니다. 첫 클릭에서 원본을 만들어 필드에 남깁니다.
        if (cachedOriginal == null) {
            cachedOriginal = new RealPhoto(title);
        } else {
            // [캐시] 두 번째 클릭에서는 이 프록시가 앞서 보관한 원본을 다시 씁니다.
            System.out.println("캐시 재사용 | " + title);
        }
        // [위임] 첫 클릭과 두 번째 클릭 모두 실제 표시 작업은 RealPhoto에 맡깁니다.
        cachedOriginal.showOriginal();
    }
}

// [RealSubject] 프록시가 원본 표시를 맡기는 실제 사진입니다.
class RealPhoto implements ReviewPhoto {
    private final String title;
    // 실제 파일을 내려받는 과정은 5MB 배열을 할당하는 것으로 대신합니다.
    private final byte[] originalData = new byte[5_000_000];

    RealPhoto(String title) {
        this.title = title;
        System.out.printf("원본 로딩 | %s | %dMB%n", title, originalData.length / 1_000_000);
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void showOriginal() {
        System.out.println("원본 표시 | " + title);
    }
}
