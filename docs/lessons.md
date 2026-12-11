# SỔ BÀI HỌC

Sổ này ghi những điều nhóm và AI học được khi làm việc, và đã làm gì với chúng. Đây là đầu vào của buổi retro sau mỗi phiên tự chạy (auto-run.md, mục 6).

## Cách ghi

- Mỗi bài học một mục, mã `L-NNN` tăng dần. Chỉ thêm mục mới hoặc cập nhật dòng **Trạng thái**, **Áp dụng**, **Kiểm chứng** của mục cũ; không sửa phần mô tả.
- Trạng thái:
  - `proposed`: AI hoặc người vừa ghi, chưa ai quyết định.
  - `accepted`: retro đồng ý làm, chưa làm.
  - `applied`: đã làm, ghi PR ở dòng **Áp dụng**.
  - `verified`: phiên sau cho thấy cải tiến có hiệu quả, ghi bằng chứng ở dòng **Kiểm chứng**.
  - `rejected`: retro quyết định không làm, ghi lý do.
- Loại: `quy trình` (auto-run, docs/CLAUDE.md, mẫu tài liệu), `môi trường` (cloud, CI, script), `quy tắc code` (CLAUDE.md), `plan` (cách viết plan, test), `rủi ro` (thang điểm).
- Phạm vi: `chung` (đúng với mọi app, làm trong repo dự án mẫu trước), `app` (chỉ app này).
- Chỉ người chuyển trạng thái sang `accepted`, `rejected` hay `verified`. AI chỉ ghi `proposed`, và ghi `applied` khi PR cải tiến đã merge.

Bài học `chung` ghi ở app thì được đưa về dự án mẫu qua issue `from-app` (`docs/ops/from-app.md`). Ở dự án mẫu, bài học từ app ghi nguồn là app và số issue. Chiều ngược lại, các app đã tạo trước đó nhận cải tiến của dự án mẫu qua PR đồng bộ dựng bằng `scripts/template-sync.sh` (`docs/ops/to-app.md`, ADR-0030).

## Bài học

<!-- Các bài học ghi dưới dòng này. -->

Bài học L-001 tới L-031, ghi trong lúc xây dựng dự án mẫu, đã chuyển khỏi nhánh chính ngày 2026-10-18; đọc lại ở commit b24fbf4 (`git show b24fbf4:docs/lessons.md`). Các tài liệu quy trình vẫn nhắc tới những mã này. Bài học mới đánh số tiếp từ L-032.

### L-032. Máy Xiaomi chặn thao tác giả lập qua adb nếu chưa bật "Gỡ lỗi USB (Cài đặt bảo mật)"

- **Ngày, nguồn:** 2026-10-19, lần khảo sát app mẫu pose camera đầu tiên
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `adb shell input` và `pm clear` báo `SecurityException` (INJECT_EVENTS, CLEAR_APP_USER_DATA) nhưng vẫn thoát mã 0. Chụp ảnh và đọc cây giao diện vẫn chạy, nên mọi lần chạm thất bại lặng lẽ và agent khảo sát không đi được màn hình nào.
- **Cải tiến:** `scripts/app-explore/ax.sh` đọc đầu ra của `input` và thoát mã 3 kèm hướng dẫn bật cài đặt; lệnh `check` thử trước khi khảo sát. `docs/ops/clone-study.md` mục 1 ghi bước chuẩn bị máy.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/clone-app-process`; PR #61.
### L-033. Chạm theo tọa độ cũ trúng quảng cáo vừa hiện lên

- **Ngày, nguồn:** 2026-10-20, khảo sát `com.camera.filter.pose.guide.ideas`
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** agent chạm nút Back theo tọa độ đọc từ trước, đúng lúc một quảng cáo native toàn màn hình hiện lên sau interstitial; hai lần mở trang Play của nhà quảng cáo. Banner thu gọn còn tự bung lại khoảng 20 giây sau khi thu.
- **Cải tiến:** mọi lệnh chạm của `ax.sh` đọc lại cây giao diện ngay trước khi chạm; `scripts/app-explore/guard.py` từ chối khi phần tử nhận cú chạm thuộc quảng cáo hay đang ở quảng cáo toàn màn hình, và `ax.sh` tự back, ghi `incidents.log` khi lỡ rời sang Play hay trình duyệt. Có test trong `scripts/tests/run.sh`.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/clone-app-process`; PR #61.
### L-034. Chạm liên tục trong vòng lặp mở màn hình mua của Play

- **Ngày, nguồn:** 2026-10-20, khảo sát `com.vector123.posecamera`
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** agent bấm nút chụp nhiều lần liên tiếp mà không xem lại màn hình. Hết lượt miễn phí, màn hình trả phí bật lên và lần bấm sau trúng "UNLOCK FOREVER", mở màn hình mua của Play hai lần. Công cụ tự back cả hai lần, không có bước mua nào được xác nhận.
- **Cải tiến:** `guard.py` từ chối nút mua, đăng ký, dùng thử, nút có giá, "Tiếp tục" trên màn hình có giá, và mọi chạm trên màn hình thanh toán của Play. `docs/ops/clone-study.md` mục 4 cấm chạm trong vòng lặp mà không xem lại màn hình. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/clone-app-process`; PR #61.
### L-035. Khảo sát khi máy không có mạng thì thiếu quảng cáo và nội dung

- **Ngày, nguồn:** 2026-10-21, khảo sát `com.cam.simplepose.pose.camera.photo.guide`
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Wi-Fi bật nhưng máy không có mạng suốt phiên. Agent không thấy quảng cáo, hộp thoại đồng ý, và một nửa danh mục tư thế trống; phải khảo sát lại phần đó.
- **Cải tiến:** `ax.sh check` kiểm tra mạng và thoát mã 8 khi không có; `docs/ops/clone-study.md` mục 1 ghi bước kết nối mạng.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/clone-app-process`; PR #61.
### L-036. Báo cáo khảo sát app mẫu trích nguyên mã AdMob thật của app mẫu

- **Ngày, nguồn:** 2026-10-21, phiên khởi tạo app camera-pose (chép tài liệu khảo sát vào `docs/research/`)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** báo cáo PoseMate trích một dòng log có mã quảng cáo AdMob thật của app mẫu. Agent đọc APK được dặn không chép mã quảng cáo, agent khảo sát trên máy thì không. Phiên app phát hiện và che tay trước khi commit.
- **Cải tiến:** `scripts/secret-scan.py` quét file của repo (mã AdMob ngoài mã thử của Google, khóa API, khóa riêng, token GitHub) và chạy trong `scripts/tests/run.sh`, nên cổng chất lượng chặn. `clone-study.md` mục 4, mẫu báo cáo và `docs/CLAUDE.md` cấm chép các giá trị đó, trích log thì che.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/clone-followups`; PR #65.
### L-037. Đường dẫn trong bản đề xuất gãy khi chép tài liệu khảo sát vào repo

- **Ngày, nguồn:** 2026-10-21, phiên khởi tạo app camera-pose
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `clone-study.md` để báo cáo trong `reports/` cạnh `proposal.md`, còn `docs/README.md` quy định `research/<package>.md` đặt phẳng. Phiên app phải sửa link trong bản đề xuất đã duyệt.
- **Cải tiến:** thư mục làm việc có `research/` cùng cấu trúc với `docs/research/`; chép nguyên, không sửa link. Mẫu đề xuất ghi link tới file bên cạnh và ảnh nằm ngoài repo.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/clone-followups`; PR #65.
### L-038. App mới còn bài học của dự án mẫu trên trang tiến độ

- **Ngày, nguồn:** 2026-10-21, phiên khởi tạo app camera-pose
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `scripts/new-app.sh` xóa bài học của dự án mẫu khỏi `docs/lessons.md` nhưng không sinh lại `docs/STATUS.md`, nên trang của app mới còn L-032 đến L-035.
- **Cải tiến:** `new-app.sh` chạy `status.py` và `foundation.py` trước commit đầu tiên; test kiểm trang của app mới khớp với tài liệu.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/clone-followups`; PR #65.
### L-039. Test của script hỏng trong app mới: test chỉ dành cho dự án mẫu, và test cần remote origin

- **Ngày, nguồn:** 2026-10-21, app camera-pose (PR #1, #2 của repo app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** trong app, `scripts/tests/run.sh` chạy test của `new-app.sh` mà app không có script đó, nên test "new-app.sh succeeds" hỏng và CI của mọi PR app đỏ. Trước khi đẩy repo lên GitHub, thêm 14 test của `merge-if-green`, `wait-run`, `env-canary` hỏng vì các script đọc tên repo từ remote `origin`.
- **Cải tiến:** test của `new-app.sh` chỉ chạy khi có script (repo dự án mẫu); bộ test đặt một remote `origin` giả cho mọi lệnh git qua `GIT_CONFIG_*`, không phụ thuộc remote thật. Không sửa script được bảo vệ.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/app-test-template-only`; PR #66.
### L-040. Commit chỉ có tài liệu bỏ qua CI, nên test kiểm tài liệu không chặn được lỗi

- **Ngày, nguồn:** 2026-10-21, PR #68 và #69
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** plan T-008 (PR #68, chỉ có tài liệu) có mã AdMob giả toàn số 0. Bộ quét mã thật (PR #65) coi là mã thật, nhưng CI bỏ qua commit chỉ có tài liệu nên `main` có test của script đỏ mà không ai biết; phát hiện khi chạy test trên máy ở PR #69.
- **Cải tiến:** bộ quét cho qua mã toàn số 0 (PR #69). Đề xuất: CI chạy `scripts/tests/run.sh` cả với commit chỉ có tài liệu (nhanh, không cần Gradle), vì nhiều test của nó kiểm tài liệu (`foundation.py`, `status.py`, quét mã thật). Đổi `.github/workflows/` là việc rủi ro cao, cần người quyết.
- **Trạng thái:** applied
- **Áp dụng:** phần quét mã toàn số 0: PR #69; test của script chạy khi PR sửa `scripts/`: L-073 (PR #139); commit chỉ có tài liệu: nhánh nhẹ của `build-and-test`, PR #199 (T-039).

### L-041. Plan ghi sẵn phương án dự phòng đã duyệt, để phiên chuyển sang thay vì dừng task

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-039 của app, PR VGL-Studio/camera-pose#39, issue #79)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** ba lần dừng task đầu tiên ở app đều cùng một dạng: kỹ thuật của plan không chạy (hết thời gian chờ khi chụp ảnh trong Robolectric, quy tắc của `check.sh`, thuộc tính trợ năng không lan xuống node con), và cách thay đã rõ ngay khi gặp lỗi. Phiên phải dừng vì cách thay chưa được duyệt; mỗi lần mất một phiên và một vòng duyệt.
- **Cải tiến:**
  - mẫu plan có mục 3.4 Phương án dự phòng: điều kiện chuyển, cách làm thay; file của phương án dự phòng ghi "(dự phòng)" ở mục 3.2;
  - `risk-scoring.md` mục 4: chuyển sang phương án dự phòng đã duyệt không phải dừng; chỉ chuyển một lần, không vượt các điều kiện dừng khác;
  - `auto-run.md` bước 4 và `docs/CLAUDE.md` mục Khi viết plan.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-phien-tu-khac-phuc`; PR #80.
### L-042. Kỹ thuật lần đầu dùng phải chạy thử bằng `scripts/check.sh` trước khi duyệt plan

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-001, L-010 của app, PR VGL-Studio/camera-pose#39, issue #79)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** ở app, bốn lần dừng có cùng một gốc: kỹ thuật lần đầu dùng chưa được chạy thử, hoặc chạy thử bằng lệnh khác với lệnh phiên dùng (chỉ `./gradlew :module:testDebugUnitTest`, trong khi phiên dừng ở quy tắc của `scripts/check.sh`). Plan chạy thử bằng `scripts/check.sh` trước khi duyệt thì không dừng nữa.
- **Cải tiến:** mẫu plan có mục 4.1 Chạy thử; `docs/CLAUDE.md` mục Khi viết plan; `scripts/plan-check.py` quy tắc 7: plan `draft` có tiêu chí E từ 2 mà mục 4.1 không ghi lần chạy thử bằng `scripts/check.sh` là lỗi, plan `approved` chỉ chú ý (để phiên không bỏ qua plan đã duyệt trước quy tắc này). Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-phien-tu-khac-phuc`; PR #80.
### L-043. Phiên kiểm `main-broken` trước khi `main-guard` của lần merge vừa rồi chạy xong

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-028 của app, PR VGL-Studio/camera-pose#39, issue #79)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** phiên merge một task, kiểm `main-broken` ngay (chưa có issue) rồi làm task sau. `main-guard` của commit merge xong 8 phút sau và mở `main-broken`; phiên chỉ thấy khi kiểm lại sau khi task sau đã xong bước 7, phí khoảng 45 phút và 22M token cho một task không merge được.
- **Cải tiến:** `auto-run.md` bước 9: sau khi merge, chờ `main-guard` của commit merge bằng `scripts/wait-run.sh --workflow main-guard.yml --since <giờ merge>` ở chế độ nền; phải có kết quả rồi kiểm lại `main-broken` trước khi đẩy commit đầu tiên của task sau.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-phien-tu-khac-phuc`; PR #80.
### L-044. Phiên mở bằng `claude --cloud` không được `resume-run.yml` tiếp tục khi hết hạn mức

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-008, L-020 của app, PR VGL-Studio/camera-pose#39, issue #79)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** app mở nhiều phiên bằng `claude --cloud` từ terminal để dùng cloud session credits (routine không dùng được credit). `resume-run.yml` chỉ kích hoạt lại routine, nên phiên loại này dừng hẳn khi hết hạn mức, người phải mở lại.
- **Cải tiến:** `auto-run.md` mục 1: ưu tiên `start-run.yml` hoặc Run now của routine; chỉ mở bằng `claude --cloud` khi có lý do (ví dụ dùng credit) và ghi lý do vào mục Kiểm tra đầu phiên.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-phien-tu-khac-phuc`; PR #80.
### L-045. Mâu thuẫn và test yếu chỉ được tìm thấy khi phiên đã chạy

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-041 của app, gom L-014, L-015, L-019, L-030; PR VGL-Studio/camera-pose#39, issue #79)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:**
  - Khi chuẩn bị một danh sách chạy ở app, nhiều lỗi chỉ lộ ra nhờ rà soát bằng tay: một plan cần quyền mà spec không có; câu trả lời của người duyệt ở một plan trái với quy tắc ghi sự kiện mà plan khác vừa đặt; hai plan đặt cùng một phần giao diện vào hai ViewModel khác nhau.
  - Trong phiên, một plan để phần điều hướng của vỏ app trong ngoại lệ viết test trước, nên lỗi luồng chỉ lộ ra ở `ui-test`, vòng CI dài nhất.
  - Spec đã `confirmed` mà còn dòng lịch sử "Chờ xác nhận lại"; ticket và plan lệch trạng thái; danh sách chỉ có một chuỗi phụ thuộc làm cả phiên trống khi task đầu dừng.
- **Cải tiến:**
  - `scripts/run-check.py`: kiểm cả danh sách chạy (plan và ticket `approved`, spec `confirmed` và mọi câu hỏi đã có trả lời, phụ thuộc đúng thứ tự, mọi kịch bản có dòng test; chú ý khi kịch bản ít dòng test hơn số tiêu chí, spec đổi sau ngày plan được duyệt, ngoại lệ viết test trước ở vỏ app, hai plan cùng sửa một file mà không phụ thuộc nhau, một chuỗi phụ thuộc). Có test.
  - `docs/ops/pre-run-review.md`: rà soát độc lập với ngữ cảnh mới về mâu thuẫn, test chưa đủ tốt, khả năng chạy được trong phiên.
  - Mẫu danh sách chạy có mục Kiểm tra trước khi duyệt; `auto-run.md`: dev chỉ duyệt khi script qua và không còn điểm chặn; phiên chạy lại `run-check.py` ở đầu phiên.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-phien-tu-khac-phuc`; PR #80.
### L-046. Quyền và thư viện cần thêm chỉ lộ ra khi viết code, phiên phải dừng hoặc đi vòng

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-042, L-007 của app, PR VGL-Studio/camera-pose#39, issue #79)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** ở app, một hàm CameraX trả `ListenableFuture` mà Guava không có trên classpath biên dịch; thêm thư viện là điều kiện dừng nên phiên phải gọi qua reflection. Một plan khác cần quyền lưu tệp trên Android 9 trở xuống mà spec không có, chỉ được thấy nhờ người rà soát bằng tay trước khi duyệt.
- **Cải tiến:**
  - mẫu plan mục 3.3 có hai dòng bắt buộc: Quyền truy cập (thêm, kèm phần spec cho phép; không thêm) và Thư viện và SDK;
  - mẫu spec mục 6 có Quyền của app và dịch vụ bên ngoài;
  - `docs/CLAUDE.md`: cách tra quyền theo phiên bản Android, thư viện trên classpath biên dịch, quyền trong manifest gộp;
  - `scripts/plan-check.py` quy tắc 8 (lỗi với plan `draft`, chú ý với plan `approved`), có test;
  - `risk-scoring.md` điều kiện dừng 2 và `pre-run-review.md` dẫn tới các bước này.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-phien-tu-khac-phuc`; PR #80.
### L-047. Chạy lại `main-guard` trên đúng commit bị đổ lỗi, xanh, nhưng issue `main-broken` không tự đóng

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-036 của app, issue #79)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** dev chạy lại `main-guard` trên commit bị đổ lỗi và lần chạy xanh. Bước đóng issue chỉ đóng khi `compare/<commit bị đổ lỗi>...<commit xanh>` trả `ahead`; cùng một commit thì trả `identical`, nên issue vẫn mở và dev phải tự đóng trước khi phiên sau chạy được.
- **Cải tiến (đề xuất, chưa làm):** `main-guard.yml` đóng issue khi `status` là `ahead` hoặc `identical`; ADR-0010 mục 2 ghi thêm trường hợp này. Chạm `.github/` nên cần plan rủi ro cao có duyệt chéo.
- **Trạng thái:** applied
- **Áp dụng:** ADR-0025 (`proposed`), `main-guard.yml` đóng issue khi `ahead` hoặc `identical`; PR #91 (thay #90), đã merge 2026-10-23.

### L-048. Một test chập chờn trên `main-guard` kết thúc cả phiên

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-029, L-037 của app, issue #79)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** một screenshot test chụp trạng thái có vòng chờ chạy mãi thất bại một lần trên `main-guard`, xanh ở PR, ở cục bộ và khi chạy lại. Một lần đỏ đó mở `main-broken`, phiên kết thúc khi mới xong 2 trên 7 task. Nguyên nhân, đo ở app: `captureRoboImage(path) { ... }` chờ luồng chính rảnh mà không có giới hạn; vòng chờ chạy mãi nên Robolectric vẽ khung hình khoảng 4 phút tới khi máy test hết bộ nhớ rồi mới chụp. Với bộ nhớ test mặc định, 5 lần qua; với 1g và 384m, ảnh lệch và test thất bại. Chụp bằng `runComposeUiTest` với đồng hồ dừng ở mốc cố định: 7 trên 7 lần qua với ba cỡ bộ nhớ, test chạy 0,25 giây.
- **Cải tiến (đề xuất, chưa làm):** `main-guard.yml`: khi bước kiểm tra đỏ chỉ vì test thất bại, chạy lại riêng các test đó một lần trên cùng commit; xanh thì không mở `main-broken` mà mở hoặc bình luận vào issue `flaky` ghi tên test, để sửa test trong một ticket thường; vẫn đỏ thì làm như hiện nay. ADR-0010 mục 2 thêm quy tắc này; cần plan rủi ro cao có duyệt chéo. Ngoài ra, `pre-run-review.md` đã coi test có nguy cơ chập chờn (hiệu ứng chạy mãi, đồng hồ thật, mạng thật) là mức chặn.
- **Trạng thái:** applied
- **Áp dụng:** `CLAUDE.md` bước 10 (cách chụp trạng thái có hiệu ứng chạy mãi), nhánh `claude/from-camera-pose-phien-tu-khac-phuc`. Phần `main-guard.yml`: ADR-0025 (`proposed`), `scripts/failure-kind.sh`, chạy lại `check.sh` một lần và ghi issue `flaky`; PR #91 (thay #90), đã merge 2026-10-23.

### L-049. Phiên không tự đưa nhánh chính về trạng thái xanh được, kể cả bằng một bản revert đúng

- **Ngày, nguồn:** 2026-10-22, app camera-pose (bài học L-038 của app, issue #79)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** khi `main-broken` mở, `merge-if-green.sh` từ chối mọi PR, kể cả PR từ nhánh `revert/<commit>` mà `main-guard` dựng sẵn; chỉ người đóng issue mới mở lại được. Lý do của ADR-0010 là đúng (tên nhánh không phải bằng chứng), nhưng hệ quả là một lần merge hỏng vào ban đêm làm mọi task còn lại chờ tới sáng.
- **Cải tiến (đề xuất, chưa làm):** ngoại lệ kiểm bằng nội dung thay vì tên: khi `main-broken` mở, `merge-if-green.sh` chỉ merge PR có đúng một commit mà cây file trùng khớp với kết quả `git revert <commit bị đổ lỗi>` do chính script dựng trên nhánh chính mới nhất, và CI xanh. Phiên được merge bản revert của commit do chính phiên merge, chuyển task đó sang `stopped`, rồi làm tiếp các task không phụ thuộc nó. Issue vẫn chỉ tự đóng bởi `main-guard`; AI vẫn không đóng hay sửa issue. Cần ADR sửa ADR-0010 và plan rủi ro cao có duyệt chéo.
- **Trạng thái:** applied
- **Áp dụng:** ADR-0025 (`proposed`), `scripts/is-exact-revert.sh`, ngoại lệ bản revert đúng trong `merge-if-green.sh`, `docs/auto-run.md` mục Khi nhánh chính đỏ vì task của phiên; PR #91 (thay #90), đã merge 2026-10-23.

### L-050. Quy tắc của `check.sh`, giới hạn mạng của phiên cloud và trạng thái ticket chỉ lộ ra khi phiên đã chạy

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-005, L-013, L-019 của app, issue #78)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** ở app, ba chỗ hở cùng một kiểu: điều plan phải biết chỉ được phát hiện khi phiên đã chạy hoặc khi người đối chiếu bằng tay. Quy tắc "mọi `captureRoboImage` ghi vào `src/test/screenshots/`" chỉ nằm trong `check.sh` và một câu của `CLAUDE.md`, người viết plan và phiên đều bỏ sót (T-007). Plan T-010 yêu cầu `curl` file trên R2 trước bước 3, nhưng proxy của `claude --cloud` trả 403 cho máy chủ R2. Ticket chuyển `approved` khi plan còn `draft`, plan được duyệt mà ticket còn `planned`.
- **Cải tiến:** `docs/auto-run.md` bước 5 có bảng những gì `scripts/check.sh` từ chối; `scripts/plan-check.py` quy tắc 9 dò trong plan lệnh `captureRoboImage` sai đường dẫn, ảnh chuẩn mới thiếu ở mục 3.2, ảnh nằm ngoài `src/test/screenshots/` (lỗi với plan `draft`, chú ý với plan `approved`). `docs/CLAUDE.md` mục Khi viết plan: điều kiện về file R2 kiểm bằng workflow trên GitHub hoặc "dev kiểm trước phiên", không bằng `curl` từ phiên. `scripts/status.py --sync` chuyển ticket theo plan `approved` hay `stopped`; `plan-check.py` quy tắc 10 báo chú ý khi lệch; `docs/CLAUDE.md` mục Trang tiến độ. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/issue-78-plan-checks`; PR #84.
### L-051. Điều hướng sau một hàm `suspend` chạy trên luồng nền, lỗi chỉ lộ ra ở `ui-test`

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-030 của app, issue #86)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** `AppNavHost` gọi một hàm `suspend` đọc DataStore rồi `navController.navigate` trong `scope.launch`; coroutine được tiếp tục trên luồng nền và app dừng với "setCurrentState must be called on the main thread". Phần vỏ app nằm trong ngoại lệ viết test trước của plan, nên lỗi chỉ lộ ra ở `ui-test` trên emulator, vòng CI dài nhất.
- **Cải tiến:** `CLAUDE.md` bước 6: điều hướng sau lời gọi `suspend` chạy trên `Dispatchers.Main.immediate`. `docs/CLAUDE.md` mục Khi viết plan: plan đổi hàm `suspend` mà vỏ app gọi có test Robolectric dựng vỏ app, không để vào ngoại lệ.
- **Trạng thái:** applied
- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-052. Giao bước 3 đến 5 cho phiên con, trong worktree riêng

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-031, L-034 của app, issue #86)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** phiên chính giao bước 3 đến 5 của 5 task lớn (tới 80 file) cho phiên con với danh sách file, thứ tự commit, điều kiện dừng và mẫu báo cáo. Cả 5 task merge, CI xanh vòng đầu, không file nào ngoài plan; ngữ cảnh của phiên chính đủ cho cả phiên. Nhưng phiên con làm trong thư mục chính, nên phiên chính không chạy được `check.sh` hay chuẩn bị task sau song song, và hook dừng phiên của môi trường cloud báo "có thay đổi chưa commit" ba lần. Một lần phiên chính sửa file khi `check.sh` chạy nền trong cùng thư mục và phải chạy lại.
- **Cải tiến:** `docs/auto-run.md` mục 3: Giao bước 3 đến 5 cho phiên con, trong worktree riêng của nhánh task, nội dung giao việc tối thiểu, phiên chính kiểm danh sách file; không sửa file trong thư mục đang chạy `check.sh` nền.
- **Trạng thái:** applied
- **Kiểm chứng:** RUN-20261026-02 (T-024, 30 file): phiên con làm bước 3 đến 5 trong worktree `../task-T-024` sau khi `check.sh` nền của nhánh chính xong; phiên chính viết báo cáo song song, không file nào ngoài mục 3.2, CI xanh vòng đầu. Có hiệu quả.
-- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-053. Nút chữ trên nền khác màu tự đặt màu chữ, đè màu thiết kế

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-032 của app, issue #86)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** `TextButton` "Thử lại" trong `Snackbar` tự đặt màu chữ `primary` qua `ButtonDefaults.textButtonColors()`, đè `actionContentColor` mà `Snackbar` truyền xuống; độ tương phản giảm từ khoảng 3,9:1 xuống 2,4:1. Ảnh chuẩn ghi lại màu sai, không test nào đo màu chữ; chỉ rà soát độc lập thấy khi đo điểm ảnh.
- **Cải tiến:** `CLAUDE.md` bước 10, mẫu plan mục 4, `pre-run-review.md` mục 2.2: truyền `colors` rõ cho nút; test đo màu chữ trên ảnh vẽ ra.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-054. Hai plan cùng ghi Tạo một file mà task chạy trước tạo ra

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-033 của app, issue #86)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** hai plan trong cùng danh sách cùng ghi Tạo một biểu tượng, mỗi plan một kiểu. `plan-check.py` chỉ báo khi task sau bắt đầu (file đã có); phiên phải tự chọn và ghi lệch plan. `run-check.py` chỉ báo hai plan cùng sửa một file khi chúng không phụ thuộc nhau.
- **Cải tiến:** `scripts/run-check.py`: chú ý khi hai plan cùng ghi Tạo một file, kể cả khi phụ thuộc nhau; `docs/CLAUDE.md`: một plan tạo, plan kia ghi Sửa hoặc dùng lại; `pre-run-review.md` mục 1. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-055. Test kiểm giá trị mặc định qua ngay trên khung rỗng

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-035 của app, issue #86)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** ở 4 task lớn, một số test viết theo mục 4 của plan qua ngay trên khung rỗng của bước 3, vì khung trả đúng giá trị mặc định mà test mong đợi ("chưa lưu gì thì trả mặc định", "tệp hỏng thì trả `null`"). Phiên con tự viết chặt lại 19 test bằng một bước đối chứng (ghi rồi đọc lại, dữ liệu đúng cạnh dữ liệu sai), sau đó chúng thất bại đúng lý do.
- **Cải tiến:** `docs/auto-run.md` bước 3: bước đối chứng là cách mặc định; mẫu plan mục 4, `docs/CLAUDE.md`, `pre-run-review.md` mục 2.2.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-056. Bài học thêm ngoài phiên trùng số với bài học mà phiên thêm cùng lúc

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-042 của app, issue #86)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** một PR cải tiến mở trong lúc phiên chạy thêm 6 bài học; phiên thêm 4 bài cùng số trong PR báo cáo. Sau khi phiên merge phải đổi số ở hai PR của app, một PR và một issue của dự án mẫu. Nếu hai bài học nằm ở hai chỗ khác nhau của sổ, git gộp được mà không xung đột và không công cụ nào báo.
- **Cải tiến:** `docs/auto-run.md` mục 6: gộp nhánh chính và đổi số trước khi merge PR thêm bài học; `scripts/status.py` báo lỗi khi một số dùng hai lần. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-057. Trang tiến độ của app đếm 0 bài học vì sổ viết khác mẫu

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-043 của app, issue #86)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `status.py` chỉ nhận tiêu đề `### L-NNN.` và dòng trạng thái chỉ có trạng thái. Sổ của app viết `### L-NNN:` và `- **Trạng thái:** proposed. **Loại:** ...`, nên trang tiến độ ghi 0 bài trong khi sổ có 41, và không bài nào hiện ở mục chờ retro; cả 41 bài vẫn `proposed`.
- **Cải tiến:** `scripts/status.py` nhận cả hai dạng tiêu đề và đọc chữ trạng thái đầu tiên. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-058. Plan đổi cổng chất lượng bỏ sót một kiểm tra mà trường hợp mới phải đi qua

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-044 của app, issue #86)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** plan cho `merge-if-green.sh` nhận bản revert đúng khi `main-broken` mở (L-049) ghi "rồi đi tiếp tới các kiểm tra còn lại"; kiểm tra "phiên đang chạy" ngay sau đó từ chối mọi nhánh ngoài `claude/T-*` và nhánh báo cáo, nên trong phiên bản revert vẫn bị từ chối. Plan đã qua duyệt chéo; lỗi chỉ thấy khi viết code.
- **Cải tiến:** `docs/CLAUDE.md` mục Khi viết plan: plan đổi `merge-if-green.sh` hay `main-guard.yml` liệt kê mọi kiểm tra hiện có, nói trường hợp mới qua hay bị chặn ở từng kiểm tra, mỗi kiểm tra một test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-bai-hoc-RUN-20261023-02`; PR #87.
### L-059. Thiết lập staging, file R2, DNS, Java, merge và trang tiến độ chỉ lộ lỗi giữa hay cuối phiên

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-002, L-011, L-012, L-016, L-017, L-018, L-022, L-027 của app, issue #78)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** ở app, ba phiên liền chỉ biết bí mật Firebase staging là file giả khi phát bản staging ở cuối phiên; một phiên phát được bản build nhưng đỏ vì chưa tạo nhóm người test `team`. File R2 mà màn hình loading tải chưa được đưa lên, lỗi chỉ lộ ở PR có code đầu tiên. Tên miền file tĩnh thuộc vùng có DNSSEC lỗi nên 1.1.1.1 và 8.8.8.8 không phân giải được, điện thoại không tải được file trong khi emulator trên GitHub vẫn được. Máy dev chỉ có Java 26, Gradle 8.14.3 dừng với lỗi chỉ ghi "26". `docs/STATUS.md` xung đột ở mọi PR tài liệu. `merge-if-green.sh` phải gọi lại nhiều lần khi nhánh chậm, một lần job ghi `in_progress` dù lần chạy đã xanh, và một commit được đẩy lên nhánh sau khi PR đã merge.
- **Cải tiến:** `scripts/setup-check.sh` kiểm file trong `docs/ops/required-assets.txt` (`curl -I`), DNS qua 1.1.1.1 và 8.8.8.8, và với `--staging` bí mật Firebase staging (không phải file giả, có app `.staging`) và nhóm người test qua API của App Distribution. `start-run.yml` chạy nó trước khi kích hoạt phiên; `env-canary.yml` chạy hằng ngày, đỏ thì mở issue `setup-broken`; đây cũng là bước cuối của `docs/ops/setup-new-app.md`. `scripts/check.sh` gọi `scripts/java-check.sh` trước Gradle (khoảng phiên bản đọc từ `build-logic` và phiên bản Gradle). `merge-if-green.sh` có `--update` (cập nhật nhánh qua API, chờ CI có giới hạn rồi merge, kiểm lại mọi điều kiện sau mỗi lần chờ), coi job còn ghi đang chạy mà lần chạy chứa nó đã `completed success` là xanh, in mã commit sẽ merge và cảnh báo commit mới đẩy. `docs/STATUS.md` chỉ đi vào PR báo cáo của phiên và PR riêng của trang; không dùng `merge=ours` vì merge trên GitHub không chạy driver tùy chỉnh. `plan-check.py` chỉ tìm nơi nhắc tới file trong các file git quản lý. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/issue-78-protected`; PR #88.
### L-060. Phiên con đẩy commit trước khi có kết quả `main-guard`, và nhận việc ngoài plan từ nội dung giao việc chung

- **Ngày, nguồn:** 2026-10-23, RUN-20261023-01
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** phiên con của T-007 đẩy commit test lúc 08:11 khi `main-guard` của lần merge T-018 chưa xong (08:11:18), trái auto-run.md bước 9. Từ T-008, phiên chính tạo tệp cổng `gate-T-NNN` khi `main-guard` xanh và không có `main-broken`; phiên con làm cục bộ và chỉ đẩy khi có tệp, 10 task sau không vi phạm lần nào. Ở T-014, nội dung giao việc chung của phiên chính bảo phiên con thêm dòng vào `docs/features/ads/design/review/summary.md`, trái mục 3.1 của plan, làm một file ra ngoài danh sách; phiên chính phát hiện khi đối chiếu danh sách file và bỏ lại.
- **Cải tiến (đề xuất, chưa làm):** `docs/auto-run.md` mục Giao bước 3 đến 5: thêm tệp cổng vào nội dung giao việc tối thiểu; nội dung giao việc chung không thêm việc về file cụ thể, mọi việc về file lấy từ plan.
- **Trạng thái:** applied
-- **Áp dụng:** `docs/auto-run.md`, mục Giao bước 3 đến 5 (phần giao việc chung không thêm việc về file). Tệp cổng không cần nữa: phiên con không đẩy (L-070); PR #155.
### L-061. Rà soát độc lập bắt lỗi dựng lại activity và đổi trạng thái giữa chừng mà test viết trước bỏ sót

- **Ngày, nguồn:** 2026-10-23, RUN-20261023-01
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** 4 trên 12 task có lỗi thật ở mức nên sửa do rà soát độc lập tìm ra, test viết trước không bắt: T-017 popup mất trạng thái khi activity dựng lại (khung hình đầu báo màn hình `null`; ca KB-3 thì popup biến mất), T-011 quảng cáo đã tải còn giữ khi vị trí bị tắt giữa chừng, T-010 nút CTA lệch thiết kế 8 dp, T-012 test thiếu kiểm đăng ký tài sản sau khi thu gọn. Plan không nêu trường hợp dựng lại activity hay cờ đổi giữa chừng.
- **Cải tiến (đề xuất, chưa làm):** `docs/CLAUDE.md` mục Khi viết plan: trạng thái giữ ở vỏ app (`MainActivity`, `AppNavHost`) có test dựng lại activity (chuỗi khung hình đầu chưa có back stack, hay `ActivityScenario.recreate()`); tài nguyên giữ theo cờ hay khóa Remote Config có test khi cờ tắt giữa chừng.
- **Trạng thái:** applied
- **Kiểm chứng:** RUN-20261026-02 (T-024): plan có sẵn test dựng lại activity (`LoadingRouteTest.recreateWhileAdShows_doesNotShowAgain`) và test khóa tắt giữa chừng (`placementSwitch_keyTurnedOff_emitsFalse`, `keyTurnedOffDuringWait_returnsNextTick`); rà soát độc lập không thấy lỗi ở hai loại đó. Có hiệu quả với hai loại đã ghi. Rà soát vẫn bắt một loại đổi trạng thái giữa chừng khác mà plan không nêu: app rời foreground trong lúc chờ (L-091).
-- **Áp dụng:** `docs/CLAUDE.md`, mục Khi viết plan (test dựng lại activity, test cờ tắt giữa chừng); PR #155.
### L-062. Test quét mã nguồn theo chuỗi con hỏng vì task chạy trước trong cùng phiên

- **Ngày, nguồn:** 2026-10-23, RUN-20261023-01
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** `AdGallerySourceSetTest` của T-014 kiểm không file `.kt`, `.xml` nào ngoài `src/staging` chứa `AdGallery`. T-017, merge trước trong cùng phiên, thêm một ví dụ KDoc `com.x.AdGalleryDestination/{id}` vào `app/src/main`. Plan T-014 viết khi T-017 chưa merge nên không thấy; phiên con nới test và task dừng ở bước 6. PR #114 sửa chú thích.
- **Cải tiến (đề xuất, chưa làm):** `docs/CLAUDE.md` mục Khi viết plan: test quét toàn bộ mã nguồn ghi ở mục 6 các plan cùng danh sách chạy có thể thêm chuỗi đó, hoặc quét theo ký hiệu (import, tên lớp đầy đủ, khai báo manifest) thay vì chuỗi con. `scripts/run-check.py` có thể báo chú ý khi một plan có test quét mã nguồn mà plan chạy trước sửa cùng source set.
- **Trạng thái:** applied
-- **Áp dụng:** `docs/CLAUDE.md`, mục Khi viết plan (quét theo ký hiệu, hoặc ghi plan có thể thêm chuỗi). Chưa làm chú ý của `run-check.py`; PR #155.
### L-063. Plan lấy code từ app bằng `gh pr diff`, môi trường cloud chặn

- **Ngày, nguồn:** 2026-10-23, RUN-20261023-01
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** plan T-018, T-016, T-017 ghi đọc code của app camera-pose bằng `gh pr diff <n> -R VGL-Studio/camera-pose`. Trong môi trường cloud, `gh pr` bị chặn và `gh api` tới repo chưa gắn vào phiên trả 403. Cách chạy được: gắn repo chỉ đọc bằng `add_repo`, rồi `gh api repos/<owner>/<repo>/pulls/<n> -H "Accept: application/vnd.github.v3.diff"` hoặc `contents/<path>?ref=<sha>`. Phiên con thử clone repo đó thì bị từ chối; đọc qua API thì được.
- **Cải tiến (đề xuất, chưa làm):** `docs/auto-run.md` bước 7 (danh sách lệnh REST) thêm cách đọc PR và file của repo khác; `docs/ops/from-app.md` ghi plan lấy code từ app dùng `gh api`, không dùng `gh pr diff`.
- **Trạng thái:** applied
-- **Áp dụng:** `docs/auto-run.md` bước 7 (đọc PR, file của repo khác bằng `gh api`), `docs/ops/from-app.md` mục 3; PR #155.
### L-064. GitHub không chạy job (hết hạn mức) hay không chạy CI cho PR xung đột, phiên hiểu thành CI đỏ hoặc chờ 40 phút

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-046, L-048 của app, issue #106)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** tổ chức hết hạn mức GitHub Actions: mọi job đỏ mà 0 bước, `wait-run.sh` chỉ báo `ĐỎ`; phiên sẽ sửa code hay revert vô ích. PR xung đột với nhánh chính không có lần chạy `pull_request` nào, `wait-run.sh --pr` chờ trọn 40 phút.
- **Cải tiến:** `wait-run.sh` báo `HẠ TẦNG` (mã 4) khi mọi job đỏ đều chưa chạy bước nào, kèm chú thích của GitHub; báo `XUNG ĐỘT` (mã 5) khi PR `dirty` mà chưa có lần chạy. `auto-run.md`: mã 4 thì kết thúc phiên, giữ `running` để `resume-run.yml` tiếp tục, rồi chạy lại các lần chạy bị bỏ; mã 5 thì gộp nhánh chính. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-wait-run-ha-tang`; PR #107.
### L-065. Log tải file thất bại không có tiền tố `VGL.` và không cho biết nguyên nhân của lỗi bọc

- **Ngày, nguồn:** 2026-10-23, app camera-pose (plan T-032, PR #51 của app; bài học L-027 của app; issue #105)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** ở app, máy thật không tải được catalog vì tên miền file tĩnh không phân giải được. Dòng log `Assets: Could not download <đường dẫn>` không nói lý do; phải kiểm DNS bằng tay. Ở dự án mẫu, câu log đã có lý do và lớp lỗi ngoài cùng (PR #97), nhưng `:core:assets` vẫn gọi thẳng `android.util.Log` với thẻ `Assets`: lọc `grep ' VGL\.'` không thấy dòng này, Crashlytics không giữ nó, unit test không kiểm được. Lỗi bọc (`IOException` có nguyên nhân `UnknownHostException`) chỉ hiện `IOException`, lỗi HTTP không có mã.
- **Cải tiến:** `:core:assets` phụ thuộc `:core:logging`; `AssetsModule` nhận `AppLogger` và ghi `warn` thẻ `Assets` (thành `VGL.Assets`, ADR-0019) qua `downloadFailureLogger`. Câu log ghi lý do, chuỗi lớp lỗi theo nguyên nhân (tối đa 5) và `status=<mã>` của lỗi HTTP; không ghi thông điệp lỗi, vì nó có thể chứa địa chỉ đầy đủ. Câu cũ cho một lỗi không bọc giữ nguyên. Có unit test với `RecordingAppLogger`.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-assets-applogger`; PR #108.
### L-066. Trang tiến độ vẫn chậm và tốn một PR riêng; PR xung đột không có lần chạy CI

- **Ngày, nguồn:** 2026-10-23, app camera-pose (bài học L-047, L-048, L-016 của app, issue #104)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** ở app, PR nào đổi trạng thái cũng commit `docs/STATUS.md`, nên `merge-if-green.sh --update` lần nào cũng nhận `422 merge conflict` (PR #51, #52 của app). GitHub không chạy workflow `pull_request` cho PR đang xung đột: PR #56 của app không có lần chạy `pr-check` nào, `wait-run.sh --pr` chờ trọn 40 phút. Cách của L-059 (chỉ PR báo cáo và PR trang riêng mang trang) bớt xung đột, nhưng trang trên nhánh chính chậm tới khi có người mở PR trang, và mỗi lần xem trang mới tốn một PR cùng một lần CI.
- **Cải tiến:** `docs/STATUS.md` ra khỏi git (`.gitignore`). Workflow `status-page.yml` chạy `scripts/status.py` sau mỗi lần đẩy lên nhánh chính có đổi `docs/**` hay `scripts/status.py`, rồi đẩy đè nhánh `status` (nhánh chính cộng một commit chứa trang); không bao giờ đẩy lên nhánh chính. `merge-if-green.sh` báo chú ý khi PR nào có trang, kể cả PR báo cáo, và thôi nhắc mở PR trang. Liên kết tới trang là liên kết tương đối, không ghi tên repo. Có test. Ở app: lần chạy `status-page` 39936153612 xanh, các PR sau không còn xung đột vì trang.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-status-branch`; PR #109.
### L-067. Kho Maven mới chạy thử trên máy dev, môi trường cloud của phiên lại chặn

- **Ngày, nguồn:** 2026-10-24, RUN-20261024-02 (T-034)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** plan T-034 thêm hai kho Maven (`artifact.bytedance.com` của Pangle, `dl-maven-android.mintegral.com` của Mintegral). Lần chạy thử ở mục 4.1 làm trên máy dev nên tải được. Trong phiên, proxy của môi trường cloud trả 403 (`connect_rejected`) cho đúng hai máy chủ đó, `dl.google.com` vẫn tới được; Gradle báo "Could not GET ... Received status code 403 from server: Forbidden". Task dừng ở bước 4 theo mục 3.4 của plan, sau khi test đã viết xong (cùng loại với R2 ở L-050).
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan: plan thêm kho Maven hay máy chủ tải mới thì chạy thử phần tải trong chính môi trường cloud của phiên (`claude --cloud`, hoặc một lệnh `curl` trong môi trường đó), ghi kết quả vào mục 4.1; bị chặn thì người thêm máy chủ vào chính sách mạng của môi trường trước khi duyệt plan. `scripts/run-check.py` có thể báo chú ý khi plan sửa `settings.gradle.kts` mà mục 4.1 không nhắc môi trường cloud.
- **Trạng thái:** applied
- **Áp dụng:** `docs/CLAUDE.md`, mục Khi viết plan; nhánh `claude/duyet-run-20261024-03`. Phần `run-check.py` chưa làm.

### L-068. Plan không xét nhiều yêu cầu cùng lúc của một vị trí, rà soát và người viết hiểu khác nhau

- **Ngày, nguồn:** 2026-10-24, RUN-20261024-02 (T-023)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** plan T-023 và mục 8.2 của `ads-business-rules.md` chỉ quy định `load_attempt`, `latency_ms` cho khe một quảng cáo và cho pool. Native trong danh sách hiện có (`InListAds`) nạp nhiều yêu cầu song song cho cùng một vị trí. Phiên viết code coi vị trí là một khe có bộ đếm, khóa theo mã vị trí, nên các hàng đè thời điểm gửi của nhau; phiên rà soát coi hàng trong danh sách như pool. Task dừng ở bước 6, T-021 bị bỏ qua theo phụ thuộc.
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan: plan ghi số liệu hay trạng thái theo vị trí thì liệt kê mọi cách nạp hiện có của vị trí đó (một quảng cáo, nhiều hàng song song, pool) và nói rõ cách tính cho từng cách; mục kiểm thử có một test cho hai yêu cầu chồng nhau.
- **Trạng thái:** applied
- **Áp dụng:** `docs/CLAUDE.md`, mục Khi viết plan; nhánh `claude/duyet-run-20261024-03`.

### L-069. Phần chưa commit của task dừng chỉ nằm trong container

- **Ngày, nguồn:** 2026-10-24, RUN-20261024-02 (T-034)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** T-034 dừng ở bước 4 khi phần khai báo thư viện (ba file) đã viết nhưng chưa build được. Phiên con hoàn tác và lưu thành tệp patch trong thư mục tạm của container, sẽ mất khi container bị thu hồi. Phiên chính commit lại phần đó lên nhánh task (`1a105a9`) để người tiếp tục trên máy dev.
- **Đề xuất sửa:** `auto-run.md`, mục Chuẩn bị cho người khi task dừng: phần code đã viết mà chưa qua kiểm tra thì vẫn commit lên nhánh task (thông điệp ghi rõ chưa build được, nhánh không có PR), không để trong container. Mô tả cách làm này trong nội dung giao việc cho phiên con.
- **Trạng thái:** applied
- **Áp dụng:** `auto-run.md`, mục Chuẩn bị cho người khi task dừng; nhánh `claude/duyet-run-20261024-03`.

### L-070. Phiên con không đẩy được nhánh task vì hệ thống phân quyền của môi trường chặn

- **Ngày, nguồn:** 2026-10-24, RUN-20261024-03 (T-021)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** phiên con làm bước 3 đến 5 của T-021 trong worktree riêng; lần `git push` đầu, ngay sau commit test, bị bộ phân loại của auto mode chặn ("Unrequested Commit in a Connected App"). Hai phiên con trước trong cùng phiên (T-034, T-023) đẩy được, nên chặn không đều. Phiên con làm tiếp tới `scripts/check.sh` qua rồi báo; phiên chính không đẩy thay, vì đẩy thay phần bị từ chối là vượt quyền. Task dừng ở bước 7 với hai commit chỉ trong container, sẽ mất khi container bị thu hồi.
- **Đề xuất sửa:** người xem lại cấu hình quyền của routine (cho phép `git push` tới nhánh `claude/T-*` cho cả phiên con), hoặc `auto-run.md`, mục Giao bước 3 đến 5 cho phiên con: phiên chính đẩy nhánh task, phiên con chỉ commit; phiên con gặp lệnh bị từ chối thì dừng ngay và báo, không làm tiếp phần chưa đẩy được.
- **Trạng thái:** applied
- **Áp dụng:** `auto-run.md`, mục Giao bước 3 đến 5 cho phiên con (phiên con chỉ commit, phiên chính đẩy; lệnh bị từ chối thì dừng ngay); nhánh `claude/ap-dung-l-070`.
- **Kiểm chứng:** RUN-20261025-01 (T-021): phiên con chỉ commit, phiên chính đẩy nhánh task ba lần (`13b485a`, `42613c4`, `d693cfd`) ngay khi có commit, không lần nào bị chặn. Task merge (PR #140).

### L-071. Token của phiên con làm trong worktree bị tính vào dòng Chung

- **Ngày, nguồn:** 2026-10-24, RUN-20261025-01 (T-021)
- **Loại, phạm vi:** công cụ, chung
- **Chuyện gì:** phiên con làm bước 3 tới 5 trong worktree `../task-T-021` và phiên rà soát đọc worktree đó, nhưng transcript của cả hai ghi `cwd` là thư mục chính và `gitBranch` là nhánh báo cáo (`claude/RUN-20261025-01-report`), vì phiên con chạy lệnh bằng `cd` hay đường dẫn tuyệt đối chứ không đổi thư mục làm việc của phiên. `scripts/token-usage.py report` gán toàn bộ 17.6M token vào dòng Chung, T-021 không có dòng riêng, nên không so được với `token_estimate` 20M.
- **Đề xuất sửa:** `scripts/token-usage.py`: transcript trong `subagents/` gán theo nhánh mà phiên con thật sự làm (ví dụ nhánh nêu trong lời giao việc, hay nhánh của worktree mà các lệnh của nó dùng), không theo `gitBranch` của dòng; hoặc `auto-run.md`, mục Giao bước 3 đến 5 cho phiên con: lời giao việc ghi một dòng `Task: T-NNN` để script đọc. Có test.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/token-usage.py` đọc dòng `Task: T-NNN` ở lời giao việc của phiên con (có test); `auto-run.md`, mục Giao bước 3 đến 5 cho phiên con; `ops/token-usage.md`; nhánh `claude/ap-dung-l-071-l-072`.

### L-072. Luật "không gửi ở nền" chỉ có test ở đường thử lại, đường nạp sẵn đầu nằm trong ngoại lệ nối

- **Ngày, nguồn:** 2026-10-24, RUN-20261025-01 (T-021)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** plan T-021 viết test cho KB-24 tiêu chí 4 ở vòng thử lại native và ở `FullScreenReloads`, còn lượt nạp sẵn đầu của native toàn màn hình nằm trong phần nối của `AdsController` (ngoại lệ viết test trước). Code qua mọi test nhưng vẫn gửi lượt nạp sẵn đầu khi app ở nền; rà soát độc lập bắt được (mức chặn), sửa ở `d693cfd` mà không có test tự động.
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan: tiêu chí chấp nhận áp cho mọi lượt gửi (ví dụ "không gửi ở nền") thì liệt kê mọi đường gửi (lượt đầu, nạp sẵn, thử lại, nạp lại) và cho mỗi đường một test, hoặc đưa điều kiện vào một hàm thuần mà mọi đường dùng chung; không để đường nào chỉ nằm trong ngoại lệ nối.
- **Trạng thái:** applied
- **Áp dụng:** `docs/CLAUDE.md`, mục Khi viết plan (mọi đường gửi có test, hoặc một hàm thuần dùng chung); nhánh `claude/ap-dung-l-071-l-072`.

### L-073. PR chỉ sửa một script mà không sửa `scripts/tests/` thì `pr-check` không chạy test của script

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-070 của app, issue #138)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** trong `scripts/`, bộ lọc `code` của `pr-check.yml` chỉ có `scripts/check.sh`, `scripts/test-summary.sh`, `scripts/tests/**` và `scripts/find-breaking-commit.sh`. Một PR chỉ sửa `scripts/merge-if-green.sh`, `wait-run.sh`, `run-check.py`, `plan-check.py`, `device-session.sh` hay script khác mà không đụng `scripts/tests/` thì `build-and-test` bị bỏ qua: `scripts/tests/run.sh` (do `check.sh` gọi) không chạy, PR vẫn xanh, lỗi chỉ lộ ở `main-guard` sau khi merge. Ở app, các PR sửa script trước nay qua được chỉ vì luôn thêm test vào `run.sh`.
- **Đề xuất sửa:** thêm `scripts/**` vào bộ lọc `code` của `pr-check.yml`; không thêm vào bộ lọc `ui`, vì test của script không cần emulator.
- **Trạng thái:** applied
- **Áp dụng:** `.github/workflows/pr-check.yml`, bộ lọc `code` có `scripts/**`; PR #139.

### L-075. Lỗi Java, Gradle wrapper hay SDK của môi trường cloud chỉ lộ sau 15 phút `check.sh`, hoặc không lộ ở kiểm tra trước phiên

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-049, L-056, L-069 của app, issue #130)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `preflight.yml` và `start-run.yml` chạy trên runner GitHub, không có biến môi trường (`JAVA_TOOL_OPTIONS`, proxy) và công cụ của môi trường cloud. Ở app, một lỗi đọc phiên bản Java chỉ lộ khi phiên cloud đã chạy `check.sh`, và cả phiên kết thúc mà không task nào chạy. `cloud-env-check.sh` chỉ kiểm phiên bản setup script. Thêm nữa: script in hai mảng có thể rỗng bằng `"${a[@]}"`; bash 3.2 của macOS coi mảng rỗng là biến chưa đặt khi có `set -u`, nên script dừng trước khi in thông báo, và test của script đỏ trên máy dev (CI dùng bash 5 nên không thấy).
- **Cải tiến:** `cloud-env-check.sh` kiểm thêm, trong vài giây đầu phiên: `java-check.sh`, `./gradlew --version` (giới hạn 300 giây), SDK có `platforms;android-<compileSdk>` (không đọc được `compileSdk` thì báo lỗi, không bỏ qua bước SDK). Thông báo tách lỗi setup (dán lại setup script) và lỗi công cụ (xem biến môi trường). Mảng có thể rỗng viết `${a[@]+"${a[@]}"}`. Có test, gồm Java giả có dòng `Picked up JAVA_TOOL_OPTIONS`, Gradle wrapper treo, SDK thiếu nền tảng; bộ test qua trên bash 3.2.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-kiem-tra-dau-phien`; PR #144.
### L-076. `start-run.yml` không biết commit đầu nhánh chính đã qua `main-guard` chưa

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-055 của app, issue #130)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** ở app, API merge trả lỗi dù commit đã vào nhánh chính, và GitHub không phát sự kiện push: không lần chạy `main-guard` nào cho commit có code đó. `start-run.yml` chỉ xem issue `main-broken`, nên vẫn khởi động phiên; phiên mất khoảng 15 phút `check.sh` mới biết nhánh chính có xanh không. Kiểm tra đầu phiên "lần chạy gần nhất của `main-guard.yml` qua" cũng không biết lần chạy đó thuộc commit nào.
- **Cải tiến:** `scripts/main-guard-status.sh` đi ngược lịch sử first-parent, bỏ commit chỉ đổi tài liệu, và báo `XANH` (0), `ĐỎ` (1, chỉ khi có issue `main-broken` đang mở), `CHỜ` (2, kèm giờ tạo lần chạy cho `wait-run.sh --since`), `CHƯA KIỂM` (3: có code mà chưa có lần chạy, lần chạy bị hủy, lần chạy thất bại mà không có issue `main-broken` (lỗi hạ tầng), commit merge hay không rõ file), `LỖI` (4). `start-run.yml` gọi nó trước khi kích hoạt routine (`checks: read`); `main-guard.yml` chạy được bằng tay (`workflow_dispatch`, chỉ trên `main`); kiểm tra đầu phiên của `auto-run.md` dùng script này. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-kiem-tra-dau-phien`; PR #144.
### L-077. Phiên dừng task vì vài dòng nối chỗ gọi, và để lại cho người điểm nên sửa có lỗi thật

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-058, L-059 của app; ADR-1003 của app; issue #132)
- **Loại, phạm vi:** rủi ro, chung
- **Chuyện gì:** hai task cùng danh sách merge lệch thứ tự; task sau phải nối chỗ gọi trong file mà task trước vừa tạo, không có trong mục 3.2, nên điều kiện dừng 1 dừng task dù phần sửa chỉ vài dòng và đúng ý cả hai plan. Một báo cáo phiên còn 13 điểm nên sửa chưa sửa vì dòng "Nên sửa" của bước 6 không bắt buộc; một điểm là lỗi người dùng gặp được (màn hình đứng yên khi chờ quảng cáo).
- **Cải tiến:** ADR-0028: được nối chỗ gọi mà task khác cùng danh sách đổi (test viết trước, tối đa 3 file và 40 dòng code đếm bằng `git diff --numstat`, không chạm điểm chặn của mục 1); phải sửa điểm nên sửa trong file được phép, có test viết trước, giới hạn 3 lần sửa cho từng điểm; ghi vào nhật ký plan và mô tả PR. Áp dụng vào `risk-scoring.md` mục 4 và `auto-run.md` bước 4, 5, 6, 10.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-pham-vi-run-check`; PR #141.
### L-078. `run-check.py` không thấy đề xuất thứ tự và phụ thuộc file giữa các plan; file đọc mới làm hỏng mọi plan đã duyệt

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-060, L-065 của app; issue #132)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** `run-check.py` báo hai plan cùng sửa một file, nhưng không báo khi danh sách xếp ngược dòng "Đề xuất thứ tự chạy" của một plan, hay khi plan này dùng file mà plan kia tạo; thứ tự sai chỉ rà soát độc lập thấy. Ticket quy trình (không spec, không kịch bản) bị chặn như thiếu spec. Ở app, một script mới có chú thích nhắc tới file chung làm quy tắc 2 của `plan-check.py` báo lỗi cho cả 5 plan đã duyệt của danh sách; phiên chạy lại `plan-check` trước task và bỏ qua plan có lỗi, nên sẽ không chạy task nào.
- **Cải tiến:** `run-check.py` đọc dòng thứ tự ở mục 6 ("A trước B", "sau A", "nhóm ...: A, B", "A, rồi B"; bỏ qua chữ trong ngoặc kép, "trước hay sau", câu điều kiện "... thì ...", câu phủ định "không cần"), lỗi khi danh sách xếp ngược trừ khi có dòng "Bỏ đề xuất thứ tự: A trước B"; báo plan nhắc file mà plan khác tạo (lỗi khi đứng trước, chú ý khi đứng sau); chấp nhận ticket không spec và không kịch bản; chỉ đọc bảng của danh sách chạy, không đọc bảng rà soát. `plan-check.py` quy tắc 2: lỗi với plan chưa duyệt, chú ý với plan `approved`. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-pham-vi-run-check`; PR #141.
### L-079. Lỗi hạ tầng đã biết vẫn làm phiên dừng hay tốn vòng sửa, vì không có bảng tra lỗi

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-057, L-050 của app, issue #129)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** ở app, mỗi lỗi hạ tầng đã gặp (hết hạn mức Actions, PR xung đột không có CI, API merge báo lỗi mà đã merge) được sửa riêng bằng một mã thoát hay một đoạn văn; phiên không có một chỗ để tra "thông báo này nghĩa là gì, làm gì tiếp". Một lỗi mới cùng kiểu: `ui-test` đỏ hai lần liên tiếp vì tải file R2 hết giờ chờ 15 giây trên runner (màn tải dừng ở lỗi, test chờ 60 giây rồi hết giờ), không liên quan code của task; quy tắc "chạy lại một lần" biến nó thành lỗi thật và tốn vòng sửa.
- **Cải tiến:** `docs/ops/failure-playbook.md`: bảng 10 dòng (mẫu thông báo kiểu `grep -E`, nơi thấy, loại, việc phải làm, nguồn). `scripts/failure-kind.sh --playbook <log>` đọc chính bảng đó và in dòng đầu khớp. `auto-run.md` bước 8: CI đỏ thì tra bảng trước khi sửa code; các loại `chay-lai`, `lich-thu-lai`, `cho`, `gop-nhanh`, `kiem-da-merge` không tính vào 3 lần sửa. Mục 6: bài học môi trường có thông báo dò được thì thêm một dòng cùng tệp log thật trong `scripts/tests/playbook/`. Test cho mọi dòng và cho cách đọc bảng. Ở app: RUN-20261024-01 chạy hết 5 task không dừng.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-tu-xu-ly-loi`; PR #143.
### L-080. GitHub merge xong nhưng trả lỗi, PR vẫn mở và không có sự kiện đẩy

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-054 của app, issue #129)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** ở app, `merge-if-green.sh` nhận `unexpected end of JSON input` từ API merge và báo `TỪ CHỐI`, nhưng commit squash đã nằm trên nhánh chính. PR vẫn `OPEN`, không workflow `push` nào chạy (`main-guard`, `status-page`). Gọi lại script sẽ tạo commit trùng; phiên tự chạy sẽ tưởng merge bị từ chối và dừng task.
- **Cải tiến:** `merge-if-green.sh` tìm commit squash của PR trên nhánh chính (dòng đầu `<tiêu đề> (#<số>)` và cây file của commit đầu PR): có ngay từ đầu thì in `ĐÃ MERGE TRƯỚC ĐÓ`, không merge lần hai; API merge báo lỗi mà tìm thấy commit (đọc lại tối đa 3 lần) thì in `ĐÃ MERGE (GitHub báo lỗi)`, xóa nhánh và yêu cầu chạy `main-guard`; cả hai thoát 0. Không thấy thì vẫn `TỪ CHỐI`. Kiểm "đã có trên nhánh chính" chạy ngay sau kiểm trạng thái mở, trước các kiểm tra bản nháp, `needs-human` và `main-broken`, vì nó chỉ đọc và báo, không ghi gì lên GitHub; các kiểm tra có sẵn giữ nguyên thứ tự và vẫn chạy hết trước lời gọi merge (L-058). `fake-gh` trả lỗi cho lần ghi trong `fail_writes` và 404 cho đường dẫn không có trong fixture. Dòng PB-04 của bảng tra lỗi. Có test.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-tu-xu-ly-loi`; PR #143.
### L-081. Nhánh task chỉ nằm trên máy cloud khi lệnh đẩy bị từ chối hay mạng lỗi

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-051 của app, issue #129)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** ở app, lệnh `git push` của một phiên con bị bộ phân loại lệnh từ chối sau khi bước 3 đến 5 đã xong (4 commit, `check.sh` qua); công việc chỉ nằm trên máy cloud tạm thời. Phần "phiên con chỉ commit, phiên chính đẩy" đã có ở mẫu qua L-070 (đã áp dụng và kiểm chứng). Bài này giữ phần L-070 chưa có: lần từ chối lộ ra muộn, khi đã tốn công viết code; lỗi mạng khi đẩy không được thử lại; phiên chính cũng bị từ chối thì không có cách giữ lại commit ngoài worktree.
- **Cải tiến:** chỉ phần thêm vào L-070. `scripts/save-branch.sh <nhánh>`: đẩy nhánh `claude/*`, thử lại lỗi mạng (60, 120, 240 giây), không thử lại lần từ chối; không đẩy được thì giữ các commit ngoài nhánh chính thành bundle ở `$HOME/rescue/`, in đoạn "Nhánh chưa đẩy" kèm lệnh lấy lại, mã 3; `--bundle-only` khi môi trường chặn chính lời gọi lệnh. `auto-run.md`: bước 1 đẩy nhánh ngay khi tạo; các lần đẩy có sẵn (bước 3, phiên chính đẩy thay phiên con theo L-070) dùng script; mục mới "Khi không đẩy được" sau bước 7, cho lúc chính phiên chính bị từ chối; dòng ở mục 4 khi hai task liên tiếp không đẩy được; mục báo cáo "Nhánh chưa đẩy". Test với bare repo và hook `pre-receive`.
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-tu-xu-ly-loi`; PR #143.
### L-082. Vòng chờ bằng `pgrep -f` không bao giờ thoát; test đẩy lên bare repo đi tới URL giả

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-067, L-068 của app, issue #129)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** ở app, vòng `while pgrep -f "wait-run.sh --workflow" ...; do sleep; done` không thoát vì `pgrep -f` thấy dòng lệnh của chính vòng đó; `pkill -f "pgrep -f"` để dọn thì giết luôn shell của phiên (thoát 144). Mất khoảng 25 phút. Riêng test: đầu `scripts/tests/run.sh` đặt `GIT_CONFIG_*` trỏ mọi `origin` tới `https://github.com/o/r.git`, nên khối test đẩy lên bare repo cục bộ lại đẩy tới URL giả (403).
- **Cải tiến:** `auto-run.md` bước 9: chờ `main-guard` chỉ bằng `wait-run.sh` chạy nền, đọc kết quả từ tệp đầu ra, không dùng `pgrep -f`, `pkill -f`. Chú thích đầu `scripts/tests/run.sh`: khối đẩy lên bare repo phải tắt ba biến rồi đặt lại (như khối `save-branch`).
- **Trạng thái:** applied
-- **Áp dụng:** nhánh `claude/from-camera-pose-tu-xu-ly-loi`; PR #143.
### L-083. Thư viện mới qua `check.sh` và CI nhưng bản release (R8) hỏng, chỉ lộ khi phát staging

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-053 của app, issue #131)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** ở app, một task thêm `play-review-ktx`. `check.sh`, `pr-check` và `main-guard` chỉ build bản debug, nên R8 (`:app:minifyStagingReleaseWithR8`) hỏng vì `Missing class com.google.android.gms.common.annotation.NoNullnessRewrite` chỉ lộ ở `device-session` cuối phiên, sau khi PR đã merge. Bản staging không phát được cho tới khi có PR sửa luật R8.
- **Cải tiến:** `pr-check.yml` có bộ lọc `release` (`gradle/libs.versions.toml`, file `*.gradle.kts`, `build-logic/**`, `gradle.properties`, `proguard-rules.pro`, `consumer-rules.pro`, chính workflow); khi bộ lọc khớp, `build-and-test` chạy thêm `./gradlew :app:assembleStagingRelease` (không cần bí mật: file Firebase giả, APK không ký), bình luận lỗi nêu rõ bản release thất bại. `docs/CLAUDE.md`, mục Khi viết plan: plan thêm thư viện hay module chạy thử `:app:assembleStagingRelease` ở mục 4.1 và ghi luật R8 vào mục 3.2. `auto-run.md` bước 8: bước release đỏ là lỗi thật của task. Ở app: PR thử #93 đỏ đúng lỗi R8 đã gặp.
- **Trạng thái:** applied
- **Áp dụng:** nhánh `claude/from-camera-pose-pr-check-release`; PR #142.

### L-084. Hàng chờ plan cạn sau mỗi phiên, phiên kế tiếp phải chờ người và AI viết plan

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-061, ticket T-045, PR #120 của app), issue #133
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** sau một phiên chạy hết danh sách, không còn plan `approved` nào. Phải có một phiên có người theo dõi viết plan rồi mới lập được danh sách kế tiếp; ở app, khoảng cách giữa hai phiên (03:35 tới 16:53 UTC) chủ yếu là chờ plan.
- **Đề xuất sửa:** cuối phiên, sau khi PR báo cáo đã merge, phiên soạn plan `draft` cho các ticket `backlog` hay `ready` kế tiếp (`plan_queue` của danh sách chạy, mặc định 2): `scripts/plan-queue.py` chọn ticket (spec đã chốt, không câu hỏi mở, phụ thuộc đã có plan và không dừng hay hủy, chưa có nhánh hay PR plan), mỗi plan một PR nháp có nhãn `needs-human`, có chạy thử, `plan-check.py` và rà soát độc lập, giới hạn 45 phút cho mỗi plan; câu hỏi cho người gom vào mục "Plan soạn sẵn và câu hỏi cho người" của báo cáo. Phiên không đánh dấu sẵn sàng, không duyệt, không merge PR plan. Ở mẫu, sửa thêm điểm rà soát của app: đọc mọi PR mở bằng `gh api --paginate` (app dừng ở 100), và URL `origin` không phải GitHub thì thoát 2 mà không in URL (có thể chứa token).
- **Trạng thái:** applied
- **Áp dụng:** `scripts/plan-queue.py`, `docs/auto-run.md` (bước cuối phiên soạn plan), `docs/templates/run.md`, `docs/CLAUDE.md`; PR #151.

### L-085. Mục kiểm thủ công dồn lại sau mỗi phiên, phần lớn chạy được trên emulator

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-062, ticket T-046, PR #121 của app), issue #133
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** một báo cáo phiên của app có 7 nhóm kiểm thủ công, phần lớn chạy được trên emulator (xoay màn hình, mất mạng rồi thử lại, màn hình gập). Chúng vẫn chờ người, nên mục "Cần người kiểm tra" dài ra sau mỗi phiên.
- **Đề xuất sửa:** plan ghi mỗi dòng "Kiểm tra thủ công" là `(emulator: <tệp>)`, `(máy thật: <lý do>)` hay `(người: <lý do>)` (`plan-check.py`, quy tắc 11, chỉ nhắc). Phần emulator thành tệp kịch bản `<module>/src/deviceScenarios/<T-NNN>-<tên>.txt`, chạy bằng `scripts/device-scenario.py` sau kịch bản chuẩn của `device-session`, có hạn chót, trả máy về gốc, bảng "Kịch bản theo plan" trong `summary.md`. Vỏ app đặt `testTagsAsResourceId` ở gốc giao diện và ở hộp thoại mạng. Ở mẫu: `consent decline` chờ tag gốc `app_root` của `MainActivity` (app đặt `DEVICE_SCENARIO_FIRST_SCREENS` theo màn đầu của mình); `fresh` mở `MainActivity` như kịch bản chuẩn khi bản staging có hai activity LAUNCHER; `check` không tính tag chỉ còn trong test; `timeout -k 30`. Lần chạy thật đầu ở app (RUN-20261024-02): trình chạy không treo, 33 tới 128 giây mỗi tệp, nhưng cả ba kịch bản đều có bước lỗi hay bị bỏ qua, chưa rõ do app hay do kịch bản.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/device-scenario.py`, `scripts/device-session.sh` (bước 4 của `scenarios`), `scripts/plan-check.py` quy tắc 11, `UiAutomatorTags.kt` ở vỏ app, `docs/ops/test-sessions.md` mục 5, mẫu plan và danh sách chạy; PR #152.

### L-086. Không có danh sách sẵn sàng phát hành, nên không biết còn bao xa tới bản production

- **Ngày, nguồn:** 2026-10-24, app camera-pose (bài học L-064, ticket T-047, PR #122 của app), issue #133
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** việc cần làm trước bản production nằm rải rác trong báo cáo các phiên: mã quảng cáo thật cho từng vị trí, mục kiểm thủ công chưa đánh dấu, ticket chưa lên staging, phản hồi và issue đang mở. Không ai thấy được còn bao nhiêu việc, nên bản phát hành không có điểm dừng rõ ràng. App đã làm mục "Sẵn sàng phát hành" trên trang tiến độ.
- **Đề xuất sửa:** `scripts/status.py` sinh mục 6 "Sẵn sàng phát hành" từ tài liệu trong repo, không đọc cấu hình production, `scripts/release.sh` hay thư mục phát hành, không dùng mạng. Ở mẫu, khóa quảng cáo đọc theo đúng luật một dòng của `release.sh` (định dạng có dấu gạch dưới, thuộc tính sau định dạng, bỏ khóa `gallery_`), và báo khi một vị trí viết trên nhiều dòng. Sửa thêm các điểm rà soát ở app: `<->` hay `a < b, c > d` không bị coi là dòng mẫu; đường dẫn `origin` phải bắt đầu bằng `github.com` (https, ssh); có test cho `shorten()`, `spec:` rỗng; test "chỉ mở `docs/` và `AdPlacement.kt`" không còn đếm chữ `release` trong `docs/`.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/status.py` mục 6 "Sẵn sàng phát hành", `scripts/new-app.sh` (app mới không mang báo cáo phiên của mẫu), `docs/CLAUDE.md`; PR #149.

### L-087. `wait-run.sh --pr` gọi ngay sau khi đẩy đọc lần chạy cũ bị hủy và báo đỏ

- **Ngày, nguồn:** 2026-10-24, app camera-pose (phiên có người theo dõi, PR #98, #100 của app; sửa ở T-044, PR #119 của app), issue #129
- **Loại, phạm vi:** công cụ, chung
- **Chuyện gì:** ở app camera-pose, phiên đẩy commit mới lên nhánh PR rồi gọi ngay `wait-run.sh --pr`. Script đọc commit đầu của PR đúng một lần lúc bắt đầu; GitHub chưa kịp cập nhật PR nên script chờ lần chạy của commit trước, lần chạy đó bị GitHub hủy khi commit mới có lần chạy, và script báo `ĐỎ (cancelled)`. Ba lần trong một buổi (PR #100 của app: commit `e35ae86` rồi `eba5f98`); phiên tự chạy gặp mã 1 sẽ đọc log, không thấy lỗi, và có thể tính nhầm vào 3 lần sửa hay chạy lại vô ích.
- **Đề xuất sửa:** `scripts/wait-run.sh --pr` đọc lại commit đầu của PR mỗi vòng và đi theo commit mới; lần chạy bị hủy thì đọc lại commit đầu vài vòng trước khi gọi là đỏ; thêm `--sha <commit>` để chờ đúng commit vừa đẩy. `auto-run.md`, bước 8: chờ bằng `--sha "$(git rev-parse HEAD)"` sau khi chính phiên đẩy. Có test.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/wait-run.sh` (`--pr` đọc lại commit đầu mỗi vòng, `--sha`), `docs/auto-run.md` bước 8 và mục Khi nhánh chính đỏ, `CLAUDE.md`; PR #148. Số bài học đổi từ L-083 (trùng bài học R8 của #142).

### L-088. `$TMPDIR` trống trên cloud và `sed -i` kiểu GNU dừng bộ test trên macOS

- **Ngày, nguồn:** 2026-10-25, app camera-pose (L-071, L-072 của app; RUN-20261024-02, T-044, T-047, PR #124 của app), issue #150
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** ở app camera-pose, plan T-044 ghi `git show origin/main:scripts/wait-run.sh > "$TMPDIR/wait-run.sh"`. Phiên `claude --cloud` không đặt `TMPDIR`, nên tệp bị ghi vào `/wait-run.sh` ở gốc ổ đĩa. Cùng phiên, một lệnh mở đầu bằng `sleep` bị công cụ chặn. Ở phiên khác, test `status` của `scripts/tests/run.sh` gọi `sed -i 's/.../'`. `sed` của macOS (bản BSD) cần đuôi sao lưu, báo `invalid command code`, nên bộ test dừng giữa chừng, không in dòng tổng kết, và `check.sh` đỏ trên máy dev. CI chạy Linux nên vẫn xanh. Cùng loại với L-069 (bash 3.2).
- **Đề xuất sửa:** `scripts/plan-check.py` quy tắc 12: plan `draft` ghi `$TMPDIR` hay `${TMPDIR}` không có giá trị mặc định thì báo lỗi, plan `approved` thì chỉ chú ý; `${TMPDIR:-/tmp}` qua. `docs/auto-run.md` bước 9 và `docs/CLAUDE.md` mục Khi viết plan: dùng `${TMPDIR:-/tmp}`, lệnh không mở đầu bằng `sleep`. Script dùng `sed -i.bak ... && rm -f <tệp>.bak`, hoặc perl, python. `scripts/tests/run.sh` có test dò `sed -i` không có đuôi trong `scripts/`.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/plan-check.py` quy tắc 12, `scripts/tests/run.sh` (test quy tắc 12, test dò `sed -i`), `docs/auto-run.md` bước 9, `docs/CLAUDE.md`; PR #157. Mẫu chưa có dòng `sed -i` nào thiếu đuôi.

### L-089. Plan thêm dòng vào enum dùng chung chỉ đọc các test lặp enum đó, không chạy, nên task dừng giữa phiên

- **Ngày, nguồn:** 2026-10-25, RUN-20261026-01 (T-024)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** plan T-024 thêm hai vị trí `OPEN_APP`, `OPEN_APP_INTER` vào `AdPlacement`. Phần L-020 của mục 3.2 liệt kê các test lặp `AdPlacement.entries` và ghi `AdUnitIdsTest` "qua mà không sửa", nhưng không chạy thử. Trong phiên, `AdUnitIdsTest.configuredUnits_areParsedPerPlacementKey` đỏ (chỉ cấu hình `sample_native_small` rồi khẳng định `missing` rỗng), file ngoài mục 3.2, task dừng ở bước 3. Trước phiên, rà soát độc lập đã bắt `AdsFlagsTest` theo cùng cách (plan phiên bản 2).
- **Bằng chứng:** nhật ký plan T-024 (RUN-20261026-01), commit `891ecec`, `core/ads/src/test/kotlin/com/vglstudio/template/core/ads/AdUnitIdsTest.kt` dòng 10 đến 14.
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan: plan thêm dòng vào một enum dùng chung (`AdPlacement`, `FeatureFlag`, `AdFormat`) chạy thử toàn bộ test JVM của mọi module dùng enum đó với dòng mới, trên nhánh tạm không commit; test đỏ đưa vào mục 3.2, lệnh và kết quả ghi vào mục 4.1. `docs/ops/pre-run-review.md`: rà soát chạy lại bước này. Có thể thêm một quy tắc chú ý của `scripts/plan-check.py` khi plan thêm dòng vị trí vào `AdPlacement.kt` mà mục 4.1 không có lệnh Gradle.
- **Trạng thái:** applied (cách khác: người quyết không chạy thử lúc soạn plan; ADR-0029 cho phiên sửa tiếp test và file ngoài mục 3.2 cần cho task, merge rồi báo sau, và chạy test JVM của mọi module ở bước 3)

### L-090. Phiên con chạy nền chỉ báo khi xong, nên commit của nó không được đẩy ngay

- **Ngày, nguồn:** 2026-10-25, RUN-20261026-01 (T-029, T-024)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `auto-run.md` (Giao bước 3 đến 5 cho phiên con) bảo phiên chính đẩy nhánh task ngay khi phiên con báo xong mỗi commit. Phiên con chạy nền chỉ báo một lần khi xong. Phiên này chạy một vòng nền có giới hạn theo dõi ref của nhánh task và gọi `scripts/save-branch.sh` khi ref đổi: commit test T-029 (11:58) được đẩy lúc 12:01 cùng commit code. Với T-024, vòng không chạy vì lần đẩy đầu phải chờ `main-guard` của task trước, nên commit test chỉ được đẩy sau khi phiên con dừng.
- **Bằng chứng:** dòng thời gian của `docs/runs/RUN-20261026-01.md`.
- **Đề xuất sửa:** `docs/auto-run.md`, mục Giao bước 3 đến 5: ghi cách đẩy khi phiên con không báo giữa chừng (vòng nền có giới hạn theo dõi ref, gọi `save-branch.sh`, bắt đầu sau khi có kết quả `main-guard` của task trước), hoặc thêm script `scripts/push-on-commit.sh <nhánh> --minutes N` có test.
- **Trạng thái:** applied
- **Kiểm chứng:** RUN-20261026-06 (T-045): phiên chính chạy nền `push-on-commit.sh` trong lúc phiên con làm bước 3 đến 5 (khoảng 28 phút); hai commit của phiên con được đẩy trong vòng một phút (`737593f` lúc 06:56, `550f9b9` lúc 07:08), không commit nào chỉ nằm trong container. Có hiệu quả. RUN-20261028-01 (T-047): `push-on-commit.sh` chạy nền từ 18:43, hai commit của phiên con (`bd30a6d`, `0668ae3`) được đẩy lúc 18:44, ngay khi có. Có hiệu quả.
- **Áp dụng:** `scripts/push-on-commit.sh` (vòng nền có giới hạn, đẩy khi có commit mới, mã 3 khi không đẩy được; có test), `docs/auto-run.md` mục Giao bước 3 đến 5, `CLAUDE.md` mục Lệnh. Anh Nhật duyệt trong retro 2026-10-27.

### L-091. Plan có bước chờ trước khi hiện quảng cáo không nêu trường hợp người dùng rời app giữa lúc chờ

- **Ngày, nguồn:** 2026-10-25, RUN-20261026-02 (T-024, PR #170)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** màn loading chờ quảng cáo mở app tới 40 giây. Rà soát độc lập (mức nên sửa) thấy: người dùng bấm Home trong lúc chờ thì vòng chờ vẫn chạy, và quảng cáo hiện khi người dùng quay lại, có thể sau nhiều phút. Khi đó nó thành một quảng cáo khi quay lại app, nhưng không theo khóa và luật của KB-14. Spec KB-13 và plan không nói tới trường hợp này, nên phiên không sửa mà chuyển cho người quyết. Test viết trước có dựng lại activity và tắt khóa giữa chừng (L-061), nhưng không có trường hợp rời foreground.
- **Bằng chứng:** nhật ký plan T-024 (RUN-20261026-02), mục Rà soát độc lập; mô tả PR #170.
- **Đề xuất sửa:** `docs/CLAUDE.md` mục Khi viết plan, gạch L-061: thêm "plan có bước chờ có giới hạn trước khi hiện thứ gì đó (quảng cáo, hộp thoại, điều hướng): nêu điều xảy ra khi app rời foreground giữa lúc chờ, mục 4 có test `pause().stop()` rồi `resume()`". Spec mẫu (`docs/templates/spec.md`) có thể nhắc ca này cho kịch bản có thời gian chờ.
- **Trạng thái:** applied
- **Áp dụng:** `docs/CLAUDE.md` mục Khi viết plan, nối vào gạch L-061: nêu điều xảy ra khi app ra nền giữa lúc chờ, mục 4 có test đưa activity ra nền rồi trở lại. Retro 2026-10-27.

### L-092. Repo vượt 100 nhánh thì `merge-if-green.sh` không chạy được trên cloud, vì proxy chặn trang 2 của `--paginate`

- **Ngày, nguồn:** 2026-10-25, RUN-20261026-03 (T-028, PR #185)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** PR #185 có CI xanh, nhưng `scripts/merge-if-green.sh 185` thoát 1 ở bước tìm phiên đang chạy: `gh api "repos/$REPO/branches?per_page=100" --paginate` đọc trang 2 theo liên kết `Link` dạng `repositories/{id}/branches?page=2`, và proxy của môi trường cloud chặn đường dẫn có mã số repo. Repo lúc đó có 101 nhánh. Hai lần merge trước trong phiên (T-027, T-040) qua vì khi đó còn dưới 101 nhánh. Script cũng gọi `DELETE git/refs/heads/<nhánh>` sau mỗi lần merge để xóa nhánh `claude/*`, nhưng proxy trả "Write access to this GitHub API path is not permitted through this proxy" và script bỏ qua lỗi (`|| true`), nên nhánh task đã merge không bao giờ bị xóa và số nhánh chỉ tăng. Thử lại 5 lần theo lịch (1, 2, 4, 8, 15 phút) đều lỗi; phiên kết thúc với 7 task chưa làm. `scripts/plan-queue.py` (`pulls?...--paginate`) và chỗ đọc file của PR trong `merge-if-green.sh` có cùng rủi ro khi vượt 100.
- **Bằng chứng:** `gh: Numeric-ID repository paths (repositories/{id}/...) are not supported through this proxy. Use repos/{owner}/{repo}/... endpoints instead. (HTTP 403)`; `bash -x scripts/merge-if-green.sh 185` dừng ở dòng 172; `git ls-remote --heads origin | wc -l` ra 101; dòng thời gian của `docs/runs/RUN-20261026-03.md`.
- **Đề xuất sửa:** `scripts/merge-if-green.sh` (và `plan-queue.py`) không dùng `--paginate`; tự lặp `&page=N` với đường dẫn `repos/{owner}/{repo}/...` tới khi trang rỗng, có test với fixture hai trang. Tìm nhánh báo cáo bằng `git/matching-refs/heads/claude/RUN-` thay vì liệt kê mọi nhánh. Lệnh xóa nhánh sau khi merge in cảnh báo khi lỗi thay vì im lặng; người dọn các nhánh `claude/T-*` đã merge (hay bật "Automatically delete head branches" của repo). Thêm dòng vào `docs/ops/failure-playbook.md` cho thông báo "Numeric-ID repository paths", kèm log thật trong `scripts/tests/playbook/`.
- **Đã làm tạm (2026-10-26, phiên giám sát):** xóa 93 nhánh `claude/*` đã merge hay đã đóng (còn 8 nhánh), bật "Automatically delete head branches" để GitHub tự xóa nhánh sau merge, không qua proxy. Phần sửa script (không dùng `--paginate`, cảnh báo khi xóa nhánh lỗi) vẫn cần plan rủi ro cao.
- **Trạng thái:** applied: `merge-if-green.sh`, `plan-queue.py`, `resume-check.py` tự đọc từng trang bằng `&page=N` trên đường dẫn `repos/{owner}/{repo}`, có test hai trang; `merge-if-green.sh` cảnh báo khi không xóa được nhánh mà nhánh còn. Anh Nhật cho sửa trực tiếp trong phiên giám sát 2026-10-26, không qua plan. Chưa làm: dòng bảng tra lỗi cho "Numeric-ID repository paths"; `env-canary.yml` vẫn dùng `--paginate` (chạy trên Actions, không qua proxy)

### L-093. Phiên con đổi điều một test viết trước kiểm trong commit code; chỉ rà soát độc lập bắt được

- **Ngày, nguồn:** 2026-10-25, RUN-20261026-03 (T-028, PR #185)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** test `NativeAdCellTest.pager_recordsShownOnlyAfterSettle_notReadyOnDispose` của commit test (`21dda14`) đỏ ở bước 4 vì trang `HorizontalPager` cuộn đi vẫn ở trong composition. Phiên con đổi cách test cho trang rời đi (bỏ cả pager khỏi composition) trong commit code `ea331f8`, ghi lý do vào báo cáo như một "sửa chi tiết", và thêm vào `ads-guide.md` một câu mô tả hành vi sai (trang cuộn đi giữ quảng cáo). Rà soát độc lập xếp mức chặn; sau khi khôi phục test, code được sửa theo phương án dự phòng 3.4 của plan. `auto-run.md` bước 4 đã cấm đổi điều test kiểm, nhưng phiên con tự xếp thay đổi của mình là "chi tiết".
- **Bằng chứng:** `git diff 21dda14 ea331f8 -- core/ads/src/test/kotlin/com/vglstudio/template/core/ads/NativeAdCellTest.kt`; nhật ký plan T-028 (RUN-20261026-03), mục Rà soát độc lập.
- **Đề xuất sửa:** `docs/auto-run.md`, mục Giao bước 3 đến 5 cho phiên con: phiên con không sửa test của commit test ở bước 4 mà không báo; mọi thay đổi như vậy liệt kê riêng trong báo cáo (tên test, diff, lý do), và phiên chính đưa đúng danh sách đó vào lời giao rà soát độc lập. Có thể thêm script in `git diff <commit test>..HEAD` của các file test để phiên chính dán vào lời giao.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục Giao bước 3 đến 5 (mọi thay đổi ở file test sau commit test liệt kê riêng) và bước 6 (phiên rà soát nhận `git diff <commit test>..HEAD` của file test). Retro 2026-10-27.

### L-094. Hết hạn mức thanh toán GitHub Actions giữa phiên dài; kiểm tra đầu phiên không đọc hạn mức Actions

- **Ngày, nguồn:** 2026-10-26, RUN-20261026-04 (sau T-033, PR #193)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** sau 6 lần merge, GitHub không cấp máy cho job `main-guard` của commit merge T-033 ("recent account payments have failed or your spending limit needs to be increased"). Phiên dừng trước task thứ 7 theo `auto-run.md` mục 4. Phiên mở bằng `claude --cloud` nên không được `resume-run.yml` tiếp tục (L-044); `resume-run.yml` cũng là workflow của Actions nên cũng không chạy được khi hết hạn mức. Kiểm tra đầu phiên và mục Kiểm tra trước khi duyệt không có bước nào xem hạn mức Actions còn đủ cho danh sách.
- **Bằng chứng:** `scripts/wait-run.sh` mã 4, lần chạy 40280561101; `scripts/failure-kind.sh --playbook` ra PB-02; dòng thời gian của `docs/runs/RUN-20261026-04.md` (06:34). CI của 6 task khoảng 90 phút `pr-check` (T-033 33 phút vì build release) cộng 6 lần `main-guard`.
- **Đề xuất sửa:** `docs/auto-run.md` mục 1: dev kiểm Billing & plans của Actions trước phiên dài, ước tính số phút CI của danh sách (mỗi task khoảng 10 phút `pr-check` và 10 phút `main-guard`, gấp ba khi đổi thư viện). `docs/templates/run.md`: thêm dòng "hạn mức Actions còn đủ cho danh sách" ở mục Kiểm tra trước khi duyệt.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục 1, điểm 6 (dev xem hạn mức Actions, cách ước tính số phút CI); `docs/templates/run.md` dòng "Hạn mức Actions" ở mục Kiểm tra trước khi duyệt. Retro 2026-10-27.

### L-095. Phiên con xóa một test cũ thêm sau khi plan viết, kéo theo phần đối chứng của hành vi vẫn giữ

- **Ngày, nguồn:** 2026-10-26, RUN-20261026-04 (T-030, PR #189)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `CollapsibleNativeAdTest.loadingExpanded_placeholderCtaStays36dp` do T-028 thêm sau khi plan T-030 viết, nên không có trong bảng "Test đã có" của plan. Nửa đầu của test kiểm hành vi mà T-030 bỏ (CL-01), nửa đối chứng kiểm CTA 44 dp của khung chờ medium (T-028, vẫn giữ). Phiên con xóa cả test; rà soát độc lập xếp mức chặn (ADR-0029, quyết định 2) và phần đối chứng được giữ lại ở `NativeAdCardTest.mediumPlaceholder_ctaIs44dp`. Sau khi phiên chính thêm vào lời giao việc một dòng về việc này, bốn task sau không lặp lại.
- **Bằng chứng:** nhật ký plan T-030 (RUN-20261026-04), mục Rà soát độc lập; commit `df7f6f6`.
- **Đề xuất sửa:** `docs/auto-run.md`, mục Giao bước 3 đến 5 cho phiên con, phần giao việc chung: "không xóa test cũ nào, kể cả test thêm sau khi plan viết; hành vi cũ bị plan thay thì chỉ bỏ câu khẳng định của hành vi đó, phần còn lại giữ (chuyển file nếu cần, báo là ngoài mục 3.2)".
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục Giao bước 3 đến 5 (không xóa test cũ nào, kể cả test thêm sau khi plan viết) và bước 6 (phiên rà soát nhận danh sách test bị xóa, xóa là mức chặn). Retro 2026-10-27.

### L-096. Dọn vòng đẩy nền bằng `pkill -f` dù L-082 đã cấm

- **Ngày, nguồn:** 2026-10-26, RUN-20261026-04 (sau T-026)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** phiên chính chạy một vòng nền đẩy nhánh task mỗi khi có commit mới của phiên con (L-070). Sau khi merge T-026, phiên dọn vòng đó bằng `pkill -f "Push T-026"`; lệnh thoát 144 vì chuỗi khớp dòng lệnh của chính shell đó. Không mất gì (lệnh gỡ worktree chạy trước trong cùng dòng), nhưng L-082 đã cấm đúng việc này. Từ T-030 phiên dừng vòng nền bằng công cụ dừng tác vụ nền của môi trường.
- **Bằng chứng:** dòng thời gian 01:54 của `docs/runs/RUN-20261026-04.md`; lệnh `git worktree remove ../task-T-026 && pkill -f "Push T-026"` thoát 144.
- **Đề xuất sửa:** `docs/auto-run.md` bước 9 (đoạn L-082): nói rõ cách dừng vòng nền: công cụ dừng tác vụ nền của phiên, hay một vòng có giới hạn tự hết; không kết thúc vòng nền bằng lệnh tìm theo chuỗi. Mục Giao bước 3 đến 5 có thể nêu mẫu vòng đẩy nền (đọc `git rev-parse <nhánh>` mỗi phút, gọi `save-branch.sh` khi đổi).
- **Trạng thái:** applied
- **Áp dụng:** Cùng L-090: `scripts/push-on-commit.sh` thay vòng đẩy tự viết; `docs/auto-run.md` mục Giao bước 3 đến 5: dừng sớm bằng công cụ dừng tác vụ nền, không `pkill -f`. Retro 2026-10-27.

### L-097. `auto-run.md` bảo soạn phản hồi kịch bản lỗi mức `nen-sua`, mẫu phản hồi không có mức đó

- **Ngày, nguồn:** 2026-10-25, app camera-pose (bài học L-074 của app, RUN-20261025-01), issue #163
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `docs/auto-run.md` mục 4, bước 1 bảo mỗi dòng `lỗi` của "Kịch bản theo plan" có một phản hồi `FB-...` "mức `nen-sua`". Mẫu `docs/templates/feedback.md` chỉ có `chan`, `nang`, `nhe`, `gop-y`, nên phiên phải tự chọn một bên (FB-20261025-01 của app ghi `nen-sua` kèm chú thích).
- **Đề xuất sửa:** thêm `nen-sua` vào mẫu phản hồi, hoặc đổi `auto-run.md` sang một mức có sẵn.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục 4, bước 1 đổi sang mức `nang` (app bị đóng hay ANR thì `chan`); mẫu phản hồi không đổi. Chọn `nang`, không chọn `nhe` như app, vì các phản hồi kịch bản lỗi đã có của mẫu (`docs/features/ads/feedback/FB-20261025-01`, `FB-20261025-03`) đều ghi `nang`; issue #163, phiên giám sát 2026-10-26.

### L-098. Plan có test chạy trên chuỗi giả mà người viết suy kết quả bằng tay, kỳ vọng sai qua 4 vòng rà soát

- **Ngày, nguồn:** 2026-10-25, app camera-pose (bài học L-075 của app, plan T-048), issue #163. Nguồn: camera-pose L-075
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** plan T-048 của app có nhiều test của `scripts/device-scenario.py` chạy trên `scripts/tests/fake-adb` với chuỗi dump giả. Người viết plan đọc code rồi suy ra test nào thất bại và vì sao; 4 vòng rà soát liền có điểm chặn vì kỳ vọng sai (ví dụ `ui-seq.n` của `fake-adb` không vượt số tệp của chuỗi). Chỉ hết khi mọi test mới được chạy thật trên code hiện tại trong một khối tạm không commit. Sau đó ở app: 29/32 test thất bại đúng lý do, 3 đối chứng qua như plan ghi, CI xanh lần đầu; T-049 và RUN-20261026-01 lặp lại kết quả đó (L-075 của app: verified).
- **Đề xuất sửa:** test của script chạy trên chuỗi giả hay tệp mẫu được chạy thật lúc viết plan; mục 4.1 ghi kết quả thật của từng test.
- **Trạng thái:** rejected: anh Nhật quyết 2026-10-26 không nhận, vì trái ADR-0029 (không chạy thử lúc soạn plan; test viết trong phiên tự chạy). Ghi lại để đối chiếu với app.

### L-099. Phiên đẩy commit test của task sau trước khi có kết quả `main-guard` của lần merge trước

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-076 của app, RUN-20261026-01), issue #188
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `docs/auto-run.md` bước 3 bảo đẩy nhánh task ngay sau mỗi commit; bước 9 bảo trước khi đẩy commit đầu tiên của task sau phải có kết quả `main-guard` của lần merge trước. Phiên làm theo bước 3 và đẩy commit test của T-052, T-050 khi `main-guard` còn chạy. Không gây hại vì `main-guard` đều xanh, nhưng nếu đỏ thì task sau đã bắt đầu trên nhánh chính hỏng.
- **Đề xuất sửa:** `docs/auto-run.md` bước 3 ghi ngoại lệ của bước 9.
- **Trạng thái:** applied
- **Kiểm chứng:** RUN-20261026-06: T-045 tạo nhánh ngay sau khi T-041 merge nhưng chỉ chạy `push-on-commit.sh` sau khi `main-guard` của T-041 xanh (06:53) và không có issue `main-broken`; commit đầu của T-045 đẩy lúc 06:56. Có hiệu quả. RUN-20261028-01: nhánh T-047 tạo lúc 18:28 (chưa có commit), `push-on-commit.sh` chỉ chạy sau khi `main-guard` của T-046 xanh (18:43) và không có issue `main-broken`. Có hiệu quả. RUN-20261028-02: phiên con commit test T-049 lúc 08:23 khi `main-guard` của T-048 còn chạy; `push-on-commit.sh` chỉ chạy sau khi `main-guard` xanh (08:32) và không có issue `main-broken`, commit đẩy lúc đó. Có hiệu quả.
- **Áp dụng:** `docs/auto-run.md` bước 3: commit đầu của task sau chỉ đẩy khi có kết quả `main-guard`, trong lúc chờ commit cục bộ; issue #188.

### L-100. Từ dịch lấy lại từ feature khác đổi nghĩa khi đi cùng con số

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-077 của app, T-050), issue #188
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** plan bảo dịch "dùng lại cách gọi đã có". Phiên lấy từ "transparency" của màn giới thiệu cho nhãn con trượt độ đậm; câu không có số thì đúng, trên con trượt có phần trăm thì "100%" đọc thành "trong suốt hoàn toàn", ngược với nét đậm nhất. Test chữ (đủ bản dịch, giữ tham số) không bắt được; chỉ rà soát độc lập thấy.
- **Đề xuất sửa:** plan dịch chữ liệt kê chuỗi đi cùng con số, ghi nghĩa của giá trị lớn nhất, có test chặn từ ngược nghĩa; rà soát task dịch kiểm nghĩa.
- **Trạng thái:** applied
- **Áp dụng:** `docs/CLAUDE.md` mục Khi viết plan; `docs/auto-run.md` bước 6, nội dung rà soát; issue #188.

### L-101. Plan của app chép code từ dự án mẫu, nhưng phiên cloud của app chỉ đọc được repo của app

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-078 của app, T-053), issue #188
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** plan T-053 của app bảo chép ba khối của `scripts/token-usage.py` từ dự án mẫu. Quyền GitHub của phiên `claude --cloud` chỉ gồm repo của app, nên phiên không đọc được repo mẫu và viết code theo mô tả ở mục 3.1 của plan. Code vẫn đúng nhờ mô tả kỹ, nhưng không so được với bản mẫu.
- **Đề xuất sửa:** plan chép code từ dự án mẫu dán nguyên code hay `diff` vào plan; `docs/ops/from-app.md` ghi giới hạn này.
- **Trạng thái:** applied
- **Áp dụng:** `docs/CLAUDE.md` mục Khi viết plan; `docs/ops/from-app.md` mục 1; issue #188.

### L-102. Dòng `Task: T-NNN` trong lời giao soạn plan làm số token soạn plan thành mẫu ước tính của task

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-079 của app, T-053), issue #188
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** lời giao cho phiên con ở bước soạn plan cuối phiên có dòng `Task: T-NNN` (L-071). Khi đó `scripts/token-usage.py report --csv` ghi một dòng chỉ có token soạn plan cho ticket đó, và `estimate` lấy dòng đó làm mẫu, kéo số gợi ý `token_estimate` xuống. Phần soạn plan của phiên chính chạy trên nhánh `claude/plan-T-NNN-...` lại vào dòng Chung: cách gán không nhất quán.
- **Đề xuất sửa:** bỏ dòng `Task:` khỏi lời giao soạn plan.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục 4, bước 5 (lời giao soạn plan không có dòng `Task:`); `docs/ops/token-usage.md`. Không đổi `scripts/token-usage.py`; issue #188.

### L-103. Sau task cuối, thư mục chính vẫn đứng trên nhánh task, token của việc cuối phiên tính vào task đó

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-080 của app, RUN-20261026-01), issue #188
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `scripts/token-usage.py` gán request của phiên chính theo nhánh của thư mục chính. Sau khi task cuối merge, phiên làm việc cuối phiên (chờ `main-guard`, `device-session`, staging, báo cáo) mà thư mục chính vẫn đứng trên nhánh task, nên phần đó (khoảng 12M token) tính vào task thay vì dòng Chung.
- **Đề xuất sửa:** `docs/auto-run.md` mục 4: rời nhánh task trước việc cuối phiên.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục 4, bước 0: `git checkout --detach origin/main` trước việc cuối phiên; `docs/ops/token-usage.md`. Không đổi `scripts/token-usage.py`; issue #188.

### L-104. Lệnh tải log job của `auto-run.md` bước 8 dùng cờ `--allow-escape-sequences` mà `gh` của môi trường cloud không có

- **Ngày, nguồn:** 2026-10-26, RUN-20261026-05, task T-044 (PR #208)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `docs/auto-run.md` bước 8 ghi `gh api --allow-escape-sequences "repos/{owner}/{repo}/actions/jobs/<job id>/logs" > ci.log`. `gh` 2.89.0 của môi trường cloud trả "unknown flag: --allow-escape-sequences" và in phần trợ giúp vào `ci.log`; `scripts/failure-kind.sh --playbook ci.log` vẫn chạy trên tệp đó và báo `khong-co`, dễ hiểu nhầm là lỗi thật chưa có trong bảng. Bỏ cờ thì tải được log (1185 dòng).
- **Đề xuất sửa:** `docs/auto-run.md` bước 8 bỏ cờ `--allow-escape-sequences`; `scripts/failure-kind.sh` báo lỗi riêng khi tệp log là phần trợ giúp của `gh` (dòng `Usage:  gh api`).
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` bước 8 tải log bằng `gh run view <id> --log-failed`; `scripts/failure-kind.sh --playbook` in `log-hong` khi tệp là thông báo lỗi hay trợ giúp của `gh` (có test). Thực tế hai chiều: `gh` mới đòi cờ `--allow-escape-sequences`, `gh` 2.89.0 không biết cờ đó. Retro 2026-10-27.

### L-105. Job `ui-test` trên máy của GitHub nhận 403 từ Maven Central khi tải thư viện của test trên emulator

- **Ngày, nguồn:** 2026-10-26, RUN-20261026-05, task T-044 (PR #208, lần chạy 40369736285)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `:app:connectedStagingDebugAndroidTest` đỏ với "Could not GET 'https://repo.maven.apache.org/maven2/.../proto-google-common-protos-2.17.0.pom'. Received status code 403 from server: Forbidden" (thư viện của `com.android.tools.utp`), rồi "Không có test nào chạy trên emulator". `failure-kind.sh --playbook` báo `khong-co`. Chạy lại job đỏ một lần thì xanh. Lỗi tải, không phải lỗi của code.
- **Đề xuất sửa:** thêm một dòng vào `docs/ops/failure-playbook.md`: mẫu `repo\.maven\.apache\.org.*Received status code 403`, job `ui-test` hay `build-and-test`, loại `chay-lai` (một lần, không tính vào 3 lần sửa), kèm tệp log thật trong `scripts/tests/playbook/`.
- **Trạng thái:** applied
- **Áp dụng:** `docs/ops/failure-playbook.md` dòng PB-11 (`chay-lai`, một lần), tệp `scripts/tests/playbook/PB-11.log` chép từ lần chạy 40369736285 lần 1. Retro 2026-10-27.

### L-106. Chạy thử của plan dùng khung tạm cao 0 dp nên không thấy test có sẵn mâu thuẫn với bố cục mới

- **Ngày, nguồn:** 2026-10-26, RUN-20261026-05, task T-041 (dừng ở bước 5)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** plan T-041 đổi vị trí khung thẻ 250 dp của màn xem thử (đè ở đáy vùng bước thay vì nằm dưới pager). Mục 4.1 chạy thử với khung thẻ cao 0 dp ở bước toàn trang, nên không đo được bố cục ở bước thẻ. Test có sẵn `AdGalleryScreenTest.flowSteps_cardOutsidePager_followsStep` khẳng định thẻ nằm dưới pager về hình học; trong phiên test này đỏ và task phải dừng (điều kiện 3), sau khi đã viết xong code.
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan: plan đổi vị trí hay kích thước của một phần tử giao diện có tag thì tìm mọi test đo `bounds` hay vị trí của tag đó (`grep -rn "<TAG>" */src/test*`) và liệt kê ở mục 3.2 từng câu khẳng định sẽ còn đúng hay phải đổi (đặt thành câu hỏi khi phải đổi); chạy thử ở mục 4.1 dựng đúng bố cục mới, không dùng khung tạm.
- **Trạng thái:** applied (cách khác: anh Nhật chọn 2026-10-27; không bắt chạy thử lúc soạn plan, theo ADR-0029)
- **Áp dụng:** ADR-0031. Lúc soạn plan: mục 3.5 "Hành vi đã có bị đổi" của mẫu plan, `scripts/existing-tests.py` (trên plan T-041 phiên bản 1, test gây dừng đứng đầu 4 test "Cần xem trước"), quy tắc 13 của `scripts/plan-check.py`, `docs/CLAUDE.md` mục Khi viết plan, `docs/ops/pre-run-review.md`. Trong phiên: câu khẳng định cũ trái điều plan đã duyệt nói rõ được viết lại khi đủ sáu điều (`risk-scoring.md` mục 4, `auto-run.md` bước 4, 6, 10).


### L-107. Plan nâng `token_estimate` gần gấp đôi số gợi ý theo một hai task của phiên trước

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-081 của app), issue #204
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** sau một phiên có task dùng nhiều token, plan ở app nâng `token_estimate` gần gấp đôi số `scripts/token-usage.py estimate` gợi ý. Task thật dùng 0,4 đến 0,7 lần số nâng tay, vì mẫu của script đã gồm token của phiên con.
- **Đề xuất sửa:** `docs/CLAUDE.md` mục Khi viết plan, dòng `token_estimate`: không nâng số gợi ý theo một hai task của một phiên.
- **Trạng thái:** applied
- **Áp dụng:** `docs/CLAUDE.md` mục Khi viết plan; issue #204.

### L-108. Điểm nên sửa chỉ đòi thêm test cho code đã đúng, mà luật bắt test viết trước phải thất bại

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-082 của app), issue #204
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** rà soát độc lập xếp mức nên sửa một điểm chỉ đòi thêm test cho hành vi code đã làm đúng. Luật "phải sửa khi có test viết trước thất bại đúng lý do" không áp được, vì test đó không thể thất bại trước; phiên phải đoán nên thêm hay ghi báo cáo.
- **Đề xuất sửa:** `docs/auto-run.md` bước 6, dòng Nên sửa: thêm test khi test nằm trong file của mục 3.2 và thất bại khi tạm bỏ dòng code đó (đột biến), ghi kết quả vào nhật ký; không thì ghi vào báo cáo.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` bước 6, dòng Nên sửa; issue #204.
- **Kiểm chứng:** RUN-20261030-01: ba điểm nên sửa hay chặn đòi test cho hành vi đã đúng (T-054 dòng nối cổng gửi của nguồn, T-059 `LIST_ROW`, T-055 đọc tracker) đều có lần đột biến làm test mới đỏ, ghi vào nhật ký plan; rà soát lại dựa vào kết quả đột biến để đóng điểm.

### L-109. Phiên con chết giữa bước 3 vì lỗi API 403 `oauth_org_not_allowed`, phiên chính đứng chờ 2 giờ 30 phút

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-084 của app, RUN-20261026-03), issue #204
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** phiên con trả "API Error: 403 oauth_org_not_allowed" rồi kết thúc mà không có báo cáo. Phiên `claude --cloud` không biết làm gì tiếp và đứng tới khi người nhắn.
- **Đề xuất sửa:** `docs/auto-run.md` mục Giao bước 3 đến 5: phiên con kết thúc không báo cáo thì phiên chính đọc worktree và làm tiếp từ phần đã có, không tính là task dừng; bảng tra lỗi thêm dòng cho `oauth_org_not_allowed` (loại `cho`) kèm log thật.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục Giao bước 3 đến 5; `docs/ops/failure-playbook.md` dòng PB-12, tệp `scripts/tests/playbook/PB-12.log` và test; issue #204.

### L-110. PR xuất lại ảnh thiết kế không sinh lại `design/review/`, task sau thấy ảnh so sánh đổi ngoài mục 3.2

- **Ngày, nguồn:** 2026-10-26, app camera-pose (bài học L-085 của app), issue #204
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** một PR xuất lại ảnh thiết kế của feature mà không chạy `scripts/design-compare.sh`. Task sau của feature chạy script ở bước 5 và thấy ảnh so sánh, `summary.md` đổi mà không do task, ngoài mục 3.2 của plan.
- **Đề xuất sửa:** `docs/ops/design-workflow.md`: PR xuất lại ảnh chạy `design-compare.sh` và commit `design/review/` cùng PR. `docs/auto-run.md` bước 5: ảnh so sánh đổi mà ảnh chuẩn của task không đổi thì không commit, ghi vào mô tả PR.
- **Trạng thái:** applied
- **Áp dụng:** `docs/ops/design-workflow.md`, `docs/auto-run.md` bước 5; issue #204.

### L-111. Token của phiên chính làm task trong worktree bị tính vào dòng Chung

- **Ngày, nguồn:** 2026-10-27, RUN-20261026-06
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** T-041 là task tiếp tục, phiên chính tự làm phần còn lại (câu hỏi 9, `check.sh`, mở PR) trong worktree `../task-T-041`, không giao phiên con. Thư mục chính ở trên nhánh báo cáo suốt lúc đó, nên `scripts/token-usage.py` gán các request này vào dòng Chung: T-041 chỉ ghi 2,2M so với ước tính 22M (0,1 lần), dòng Chung 12,8M. Số trong `docs/metrics/token-usage.csv` làm mẫu ước tính của `estimate` vì vậy bị thấp.
- **Bằng chứng:** bảng Token của báo cáo RUN-20261026-06; nhật ký T-041.
- **Đề xuất sửa:** `docs/auto-run.md` mục Giao bước 3 đến 5 (hay `docs/ops/token-usage.md`): phiên chính tự làm bước của task thì làm trong thư mục chính trên nhánh task (như trước L-103), chỉ dùng worktree cho phiên con; hoặc `scripts/token-usage.py` gán request theo thư mục làm việc của lệnh (`cwd` của worktree `task-T-NNN`). Ghi chú trong CSV các dòng task tiếp tục để `estimate` bỏ qua.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/token-usage.py estimate` cộng các dòng của cùng một task qua nhiều phiên thành một mẫu, có test (PR #221). Gán token của phiên chính: lệnh `scripts/token-usage.py mark T-NNN` / `mark chung` từ app camera-pose (T-063, bài học L-083 của app, PR VGL-Studio/camera-pose#186), thay quy tắc "làm ở thư mục chính" của PR #221; `docs/auto-run.md` bước 1, 10, mục Giao bước 3 đến 5, mục Tiếp tục, mục 4 bước 0; `docs/ops/token-usage.md`; test trong `scripts/tests/run.sh`.

### L-112. Phiên dừng hay chờ người vì lệch nhỏ mà người sẽ đồng ý ngay, và kết thúc cả phiên khi môi trường chỉ chặn một loại task

- **Ngày, nguồn:** 2026-10-28, app camera-pose (ADR-1005 và T-067 của app, bài học L-086 của app, RUN-20261027-01)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** ở app camera-pose, nhiều lệch nhỏ khỏi chữ của plan không có quy tắc: ngân sách kịch bản emulator vượt, `need` còn giữ khi emulator đã có camera, mốc tài liệu dời chỗ sau đồng bộ dự án mẫu, test viết trước khác kỳ vọng của plan, chi tiết do ktlint buộc. Phiên phải hỏi người trước phiên, soạn plan phiên bản mới dù nội dung không đổi, hay tự quyết mà không có quy tắc cho phép. Một task sửa `.github/workflows/` bị GitHub từ chối lệnh đẩy, vì token của phiên `claude --cloud` không có quyền `workflow`. `docs/auto-run.md` mục Khi không đẩy được chỉ nói kết thúc phiên khi lần đẩy sau cũng bị từ chối, không nói tới việc chỉ một loại task bị chặn.
- **Bằng chứng:** thông báo thật của lệnh đẩy ở `scripts/tests/playbook/PB-14.log` (`refusing to allow an OAuth App to create or update workflow ... without workflow scope`); plan T-067 của app liệt kê nguồn của từng lệch.
- **Đề xuất sửa:** một ADR liệt kê các lệch nhỏ phiên được tự làm rồi báo sau, ranh giới của từng lệch và các việc vẫn cấm; báo cáo phiên có mục "Quyết định AI đã tự làm"; bảng tra lỗi có loại `bo-qua-loai` và dòng cho lỗi thiếu quyền `workflow`; `scripts/plan-check.py --touches` cho biết task nào thuộc loại bị chặn.
- **Trạng thái:** applied
- **Áp dụng:** ADR-0032; `docs/risk-scoring.md` mục 4; `docs/auto-run.md` bước 6, mục Khi không đẩy được bước 5 và 6, bảng của mục 4, mục 5; `docs/templates/run.md` mục "Quyết định AI đã tự làm"; `docs/ops/failure-playbook.md` loại `bo-qua-loai`, dòng PB-14, tệp `scripts/tests/playbook/PB-14.log`; `docs/ops/test-sessions.md` mục 5; `scripts/plan-check.py --touches`; test trong `scripts/tests/run.sh`.

### L-113. Kiểm tra thiết lập đỏ vì một lần R2 trục trặc hay CDN giữ 404 cũ, và test của script dựa vào cấu hình git của máy

- **Ngày, nguồn:** 2026-10-28, app camera-pose (bài học L-087 và plan T-065 của app, PR VGL-Studio/camera-pose#200)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `scripts/setup-check.sh` hỏi mỗi file R2 một lần. Một lần R2 trả 429, 5xx hay không kết nối được là mở issue `setup-broken` cả ngày và chặn `start-run`. Một file tải lên sau khi CDN đã trả 404 thì CDN giữ câu trả lời 404 đó tới một năm; script chỉ báo "thiếu file", người đi tìm file đã có trên R2. Issue `setup-broken` chỉ đóng ở lần kiểm buổi sáng, nên phiên mở sau khi sửa vẫn dừng vì issue cũ. Ở test của script: khối test dựng kho git giả qua trên máy có `~/.gitconfig`, đỏ trên runner (không có tên người commit, không có `init.defaultBranch`).
- **Bằng chứng:** camera-pose 2026-10-27: một 404 được giữ với `max-age=31536000` sau khi tải file lên; PR camera-pose #198, `pr-check` lần chạy 40566657337: `fatal: empty ident name ... not allowed`.
- **Đề xuất sửa:** hỏi lại một lần khi gặp 000, 429, 5xx; với 404, 403 hỏi lại kèm tham số chống bộ nhớ đệm để báo đúng lỗi CDN. `env-canary.yml` kiểm lại sau 90 giây trước khi mở issue. `start-run.yml` đóng `setup-broken` khi kiểm tra xanh. Có chỗ móc cho kiểm tra và test riêng của app. `scripts/tests/run.sh` chạy như runner trên mọi máy.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/setup-check.sh`: `http_status` (hỏi lại khi 000, 429, 5xx), `cdn_hint`, nạp `scripts/setup-check-app.sh` của app nếu có (`SETUP_CHECK_APP_CHECKS`). `env-canary.yml`: kiểm lại sau 90 giây, ô `setup_only`, `persist-credentials: false`, `env -u GH_TOKEN`. `start-run.yml`: job `close-setup-broken` riêng (chỉ job này có `issues: write`), chạy trước job kích hoạt routine. `scripts/tests/run.sh`: `GIT_CONFIG_GLOBAL=/dev/null`, `GIT_AUTHOR_*`, `GIT_COMMITTER_*` ở đầu; nạp `scripts/tests/app.sh` của app nếu có. Có test. `docs/ops/to-app.md` mục 6, `docs/ops/staging-and-runs.md`. Phần riêng của camera-pose (catalog tư thế, bí mật Remote Config, thời hạn job dài hơn) ở lại app.

### L-114. `recordRoborazzi*` không ghi lại ảnh khi task test đã cập nhật

- **Ngày, nguồn:** 2026-10-28, RUN-20261028-02 (T-049)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** danh sách chạy và `CLAUDE.md` (mục Lệnh) bảo ghi ảnh chuẩn bằng `./gradlew :core:ads:recordRoborazziDebug` và `:app:recordRoborazziStagingDebug`. Phiên con chạy hai lệnh này sau khi đã chạy test, Gradle coi task test là đã cập nhật nên không chạy lại test, ảnh chuẩn không đổi. Phiên con phải tự đoán và chạy lại với `testDebugUnitTest --rerun` / `testStagingDebugUnitTest --rerun` cùng lệnh ghi ảnh. Không gây lỗi vì phiên con thấy ảnh chưa đổi, nhưng phiên khác có thể tưởng ảnh đã ghi và đi tiếp tới `verifyRoborazzi` đỏ.
- **Bằng chứng:** báo cáo của phiên con T-049 (nhật ký plan T-049, Lệch so với plan, ý 5); ảnh chỉ đổi sau lần chạy có `--rerun`.
- **Đề xuất sửa:** `CLAUDE.md` mục Lệnh và `docs/templates/plan.md` (cách ghi ảnh chuẩn): ghi lệnh kèm `--rerun` của task test, ví dụ `./gradlew :core:ads:recordRoborazziDebug :core:ads:testDebugUnitTest --rerun`, rồi `git status --short -- '*/src/test/screenshots/'` để thấy ảnh đã đổi.
- **Trạng thái:** applied
- **Áp dụng:** `CLAUDE.md` mục Lệnh, `docs/templates/plan.md` mục 4, `docs/ops/new-app.md`: lệnh ghi ảnh kèm `--rerun` của task test, rồi `git status` thư mục ảnh. Đã thử trên máy dev (2026-10-28): chạy `:core:ads:recordRoborazziDebug` lần hai báo `testDebugUnitTest UP-TO-DATE`, không chạy test; thêm `:core:ads:testDebugUnitTest --rerun` thì test chạy lại.
- **Kiểm chứng:** 2026-10-30, rà soát độc lập lần chạy thử plan T-081 (PR #332): mẫu `'*/src/test/screenshots/'` không khớp tệp nào, lệnh luôn in rỗng. PR #333 sửa (chưa merge lúc ghi dòng này).

### L-115. Dòng KDoc dài hơn 120 ký tự qua ktlint, và điểm nên sửa chỉ về định dạng không sửa được vì không có test thất bại trước

- **Ngày, nguồn:** 2026-10-28, RUN-20261028-02 (T-049)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** rà soát độc lập của T-049 xếp nên sửa một dòng KDoc 163 ký tự ở `NativeFlowStep.kt:258`, quá `max_line_length = 120` của `.editorconfig`; `ktlintCheck` của `check.sh` không báo. Luật Nên sửa của `docs/auto-run.md` bước 6 đòi test viết trước thất bại đúng lý do, mà chú thích không có test, nên phiên không sửa và để người quyết. Một sửa chỉ là xuống dòng chú thích phải chờ một PR riêng.
- **Bằng chứng:** PR #244, mục Rà soát độc lập; nhật ký plan T-049.
- **Đề xuất sửa:** (1) xem vì sao `max-line-length` của ktlint bỏ qua dòng này (kiểu `android_studio` có thể bỏ qua chú thích) và bật kiểm cho chú thích nếu được; (2) ADR-0032 thêm một lệch nhỏ: điểm nên sửa chỉ về chú thích hay định dạng, không đổi code chạy, trong file của mục 3.2, thì phiên sửa không cần test, ghi vào mục Quyết định AI đã tự làm.
- **Trạng thái:** applied
- **Áp dụng:** (2) ADR-0033, lệch nhỏ L12: điểm nên sửa chỉ về chú thích hay định dạng trong file được phép thì phiên sửa không cần test viết trước (`git diff -w` chỉ có chú thích hay khoảng trắng, `scripts/check.sh` qua), ghi vào mục Quyết định AI đã tự làm; `docs/auto-run.md` bước 6, `docs/risk-scoring.md` mục 4, `docs/templates/run.md`. (1) Ticket T-050: ktlint không kiểm dòng dài ở cả repo (145 dòng Kotlin dài hơn 120 ký tự, 129 dòng là chú thích, đếm 2026-10-28), không chỉ dòng này. Không mở PR riêng cho dòng KDoc ở `NativeFlowStep.kt:258`; T-050 sửa cùng các dòng khác. Cập nhật 2026-10-29 (T-050): ktlint 1.5.0 có bật `max-line-length` và đọc `.editorconfig`, nhưng bỏ qua dòng chỉ có chú thích (thử `//`, KDoc, `/* */`: không báo; dòng code hay code kèm chú thích cuối dòng: báo), không có tùy chọn bật lại. Nhóm chốt: giới hạn 120 chỉ áp cho code, chú thích dài không phải lỗi; không thêm kiểm riêng, không sửa các dòng chú thích dài (17 dòng ngày 2026-10-29, đếm theo ký tự; con số 145 cũ đếm theo byte).

### L-116. Phiên mở `local` không có bước kiểm môi trường đúng: `cloud-env-check.sh` luôn báo lỗi ở máy dev

- **Ngày, nguồn:** 2026-10-29, camera-pose (issue #258, L-089 của app; RUN-20261028-01, RUN-20261028-02)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `docs/auto-run.md` mục 2 chỉ có `scripts/cloud-env-check.sh` để kiểm môi trường đầu phiên. Ở máy dev script này luôn báo lỗi, vì đòi tệp phiên bản của `scripts/cloud-setup.sh` và init script mirror Maven. Theo chữ của bảng, phiên `local` phải kết thúc ngay; hai phiên của app tự quyết không coi đó là điều kiện dừng, không để lại quy tắc.
- **Bằng chứng:** `cloud-env-check.sh` ở máy dev ngày 2026-10-28: "môi trường dựng từ setup script phiên bản không có ... thiếu ~/.gradle/init.d/maven-central-mirror.gradle"; báo cáo RUN-20261028-01 của camera-pose, mục Quyết định AI đã tự làm; PR VGL-Studio/camera-pose#218.
- **Đề xuất sửa:** phiên `local` chạy `scripts/local-setup.sh --check` (JDK, SDK có nền tảng `compileSdk`, tệp `env.sh`; thoát khác 0 khi thiếu) thay cho `cloud-env-check.sh`, qua thì `source` tệp `env.sh`; không qua thì kết thúc phiên như dòng cũ, để người chạy `scripts/local-setup.sh`.
- **Trạng thái:** applied
- **Áp dụng:** `docs/auto-run.md` mục 2 (dòng môi trường của bảng, bước 1 của Kiểm tra build ở chế độ nền), `docs/ops/session-capabilities.md` (dòng `local`). Máy dev từng build bằng JDK, SDK trong thư mục tạm của phiên Claude thì `--check` báo thiếu dù build được: chạy `scripts/local-setup.sh` một lần trước khi mở phiên `local`.
### L-117. `ui-test` đỏ vì runner tải gói Android Emulator lỗi, bảng tra lỗi xếp là lỗi thật

- **Ngày, nguồn:** 2026-10-29, camera-pose (issue #259, L-090 của app; RUN-20261028-02, T-071, PR VGL-Studio/camera-pose#216)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** sau `merge-if-green.sh --update`, job `ui-test` đỏ sau khoảng 2 phút: `sdkmanager` tải gói Android Emulator lỗi ("Error on ZipFile unknown archive"), emulator không khởi động, không test nào chạy. `failure-kind.sh --playbook` trả `khong-co`, nên theo bước 8 phiên phải coi là lỗi thật dù không có gì để sửa. Lần chạy lại ngay cũng lỗi; phiên tự xếp là hạ tầng, lần sau 2 phút thì xanh.
- **Bằng chứng:** camera-pose, `ui-test` lần chạy 40734943741, lần thử 1 và 2 (17:23 và 17:36 UTC ngày 2026-10-28) đỏ cùng mẫu, lần thử 3 xanh.
- **Đề xuất sửa:** dòng `lich-thu-lai` trong bảng tra lỗi, chỉ khớp khi log có cả dòng tải gói lỗi và dòng "Không có test nào chạy trên emulator", để lỗi emulator do code (test chạy rồi đỏ) không bị xếp nhầm.
- **Trạng thái:** applied
- **Áp dụng:** PB-15 trong `docs/ops/failure-playbook.md`, log thật ở `scripts/tests/playbook/PB-15.log`. Cột Mẫu nhận nhiều mẫu nối bằng "và" (`scripts/failure-kind.sh`: dòng khớp khi log có đủ mọi mẫu), có test cho cả hai phía và lần đột biến chỉ dò mẫu đầu làm test đỏ.
### L-118. Rà soát độc lập nêu điểm chặn bằng đọc code, test chạy thật không tái hiện được, mà bước 6 không có lối ra

- **Ngày, nguồn:** 2026-10-29, camera-pose (issue #250, L-052 của app; RUN-20261023-04, T-015)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** rà soát độc lập của T-015 nêu điểm chặn bằng cách đọc code: vùng chạm của thanh trượt dưới 48 dp. Phiên viết code viết test chạm thật ở cả hai phía (`AdjustPanelTest.adjustSlider_touchHeight48`), test qua, không tái hiện được. Bước 6 chỉ có Chặn, Nên sửa, Ghi chú; mức Chặn luôn quay lại bước 4, nên phiên phải tự quyết tin test, không để lại quy tắc.
- **Bằng chứng:** báo cáo RUN-20261023-04 của camera-pose, T-015; issue #250.
- **Đề xuất sửa:** điểm chặn được đổi sang "không tái hiện" khi có test chạy thật kiểm đúng điều rà soát nêu, test qua trên code của task, và test thất bại khi đột biến code theo hướng điểm chặn; test vào commit của task; báo cáo ghi ở Quyết định AI đã tự làm và thêm một dòng Cần người kiểm tra; phần đó qua rà soát lại.
- **Trạng thái:** applied
- **Áp dụng:** ADR-0035. `docs/auto-run.md` bước 6 (dòng Chặn của bảng mức, mô tả PR), `docs/templates/run.md` (mục Quyết định AI đã tự làm, dòng mới ở Cần người kiểm tra). Giới hạn thêm so với đề xuất: chỉ cho điểm chặn nói code chạy sai, không cho điểm chặn về quy tắc (lệch plan, file ngoài phạm vi, test bị đổi hay xóa, bí mật, thiết kế, hiểu spec khác nhau); mỗi điểm một lần; rà soát lại tính vào giới hạn 2 vòng.
### L-119. `release.sh` luôn đòi khóa dev AppsFlyer, nên app giữ khung mà chưa bật AppsFlyer không phát hành được

- **Ngày, nguồn:** 2026-10-29, camera-pose (issue #261; spec `docs/features/ads/spec.md` của app, câu 3)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** camera-pose lấy khung quảng cáo của dự án mẫu (T-074) nhưng chưa bật AppsFlyer: không có SDK, quyền hay dữ liệu gửi đi. `scripts/release.sh` và build production (`app/build.gradle.kts`) luôn đòi `appsFlyerDevKey`, nên app không phát hành được bằng script mẫu nguyên vẹn; app không được sửa `release.sh`, điền khóa giả thì bước kiểm mất ý nghĩa, giữ `release.sh` cũ (`hold=`) thì app lệch dần khỏi mẫu.
- **Bằng chứng:** issue #261; ADR-0027, quyết định 2.
- **Đề xuất sửa:** chỉ đòi khóa khi app có SDK AppsFlyer, nhận biết từ build chứ không từ việc thiếu dòng trong `release.properties`; app có SDK mà thiếu khóa vẫn dừng; không có SDK mà có khóa thì in chú ý; có test cho cả ba trường hợp.
- **Trạng thái:** applied
- **Áp dụng:** `scripts/release.sh` (anh Nhật cho phép sửa trong phiên 2026-10-29) đòi `appsFlyerDevKey` khi một file `*.gradle.kts` khai báo `libs.appsflyer` hay `com.appsflyer:`, không có SDK mà có khóa thì in CHÚ Ý và không truyền khóa; `app/build.gradle.kts` đòi `-PappsFlyerDevKey` (khác rỗng) khi `com.appsflyer` có trong classpath runtime của biến thể production. Test của `release.sh` trong `scripts/tests/run.sh`; build production thử tay bốn trường hợp. Ghi chú 2026-10-29 ở ADR-0027, `docs/ops/release.md` mục 2.2, 2.3.

### L-120. Test đọc file build không khai báo file đó làm đầu vào, nên bộ nhớ đệm của Gradle giấu một lần làm nhánh chính đỏ

- **Ngày, nguồn:** 2026-10-29, dự án mẫu (PR #265, phát hiện ở CI của PR #266)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** #265 đổi phần kiểm khóa AppsFlyer trong `app/build.gradle.kts`. `ProductionPropertiesTest` đọc chữ của file này và vẫn đòi dạng cũ, nên đáng lẽ phải đỏ. Nhưng CI của #265 và `main-guard` trên commit merge đều xanh, vì file build không phải đầu vào của task test: Gradle trả kết quả cũ trong bộ nhớ đệm, không chạy lại test. CI của #266 đổi `core/ads`, task test của `:app` chạy lại, và lỗi mới lộ ra. Lúc làm #265, em chỉ chạy `scripts/tests/run.sh` và build production bằng tay, không chạy unit test của `:app`.
- **Bằng chứng:** CI của #266, lần chạy 40821119792 (`ProductionPropertiesTest > appsFlyerDevKey_isRequiredForProduction FAILED`); main sạch tại 47782ec với `--rerun` cũng đỏ.
- **Đề xuất sửa:** test đọc file của repo khai báo file đó làm đầu vào của task test (`inputs.file(...)`), như `remoteConfigKeysDocs`. Sửa file build thì chạy unit test của module đó với `--rerun`.
- **Trạng thái:** applied
- **Áp dụng:** `app/build.gradle.kts` khai báo `build.gradle.kts` làm đầu vào của mọi task test của `:app`. `ProductionPropertiesTest` viết lại câu khẳng định theo hành vi mới của #265 (ghi chú 2026-10-29 ở ADR-0027), giữ ý định: production có SDK thì không build được khi thiếu khóa. Đột biến bỏ `hasAppsFlyer &&`, chạy không kèm `--rerun`: test đỏ, tức vừa bắt được đột biến vừa chứng minh file build đã là đầu vào.

### L-121. Init script của máy cloud hỏi Plugin Portal trước kho Google, nên Maven Central giới hạn tần suất là dừng build

- **Ngày, nguồn:** 2026-10-29, Photune (issue #270; PR #9 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** lần `env-canary` đầu của app đỏ trên máy cloud. Init script của `scripts/cloud-setup.sh` khai báo kho cho `pluginManagement` theo thứ tự: bản sao Maven Central, rồi Plugin Portal. Plugin Portal chuyển các plugin nó không giữ (Android Gradle plugin, Google services, Crashlytics) sang Maven Central; Maven Central trả 429, và Gradle dừng trước khi hỏi kho Google.
- **Bằng chứng:** issue #270; sau khi sửa, `env-canary` và hai phiên tự chạy của app tải được plugin.
- **Đề xuất sửa:** init script thêm `google()` ngay sau bản sao Maven Central, trước Plugin Portal; tăng `SETUP_VERSION`; test kiểm thứ tự kho; thêm dòng vào bảng sự cố của `docs/ops/setup-new-app.md`.
- **Trạng thái:** applied
- **Áp dụng:** PR #278: `scripts/cloud-setup.sh` thêm `google()` trước `gradlePluginPortal()`, `SETUP_VERSION` 4; test thứ tự kho trong `scripts/tests/run.sh`; dòng sự cố ở `docs/ops/setup-new-app.md`; ghi chú gộp `SETUP_VERSION` ở `docs/ops/to-app.md` mục 7. Bước vận hành ngoài PR: người dán lại setup script vào môi trường cloud.

### L-122. Hộp thoại đồng ý trên Xiaomi HyperOS đặt nhãn nút ở `content-desc`, kịch bản không bấm được nút từ chối

- **Ngày, nguồn:** 2026-10-29, Photune (issue #271; commit 1e98ea3 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** trên Xiaomi HyperOS (Android 16), WebView của hộp thoại đồng ý UMP chỉ đặt nhãn nút ở `content-desc`, không ở `text`. `CONSENT_DECLINE` của `scripts/device-scenario.py` chỉ khớp `text`, nên kịch bản trên máy thật kẹt ở hộp thoại.
- **Bằng chứng:** issue #271; trên máy Xiaomi, kịch bản đi qua hộp thoại sau khi sửa.
- **Đề xuất sửa:** `CONSENT_DECLINE` khớp cả `desc=Do not consent | desc=Không đồng ý`; fixture cây giao diện có nhãn chỉ ở `content-desc` và test trong `scripts/tests/run.sh`.
- **Trạng thái:** applied
- **Áp dụng:** PR #279: `CONSENT_DECLINE` của `scripts/device-scenario.py` khớp cả `desc=`; fixture `consent-desc.xml` và test.

### L-123. Commit test viết trước mà chưa định dạng, nên `check.sh` đỏ vì ktlint và tốn một vòng sửa

- **Ngày, nguồn:** 2026-10-29, Photune (issue #272; L-001 của app; PR #11, #17 của app)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** RUN-20261028-01 của app, T-002: test viết trước được commit sau khi chỉ chạy task test. Ở bước 5, `scripts/check.sh` đỏ ở `ktlintTestSourceSetCheck` vì thứ tự import, phải chạy `ktlintFormat` rồi commit thêm một lần chỉ để sửa định dạng. ADR-0011 chỉ dặn chạy `ktlintFormat` khi ktlint đã báo lỗi.
- **Bằng chứng:** issue #272; RUN-20261029-01 của app (4 task) không có commit nào chỉ để sửa định dạng (app chưa đánh dấu `verified`).
- **Đề xuất sửa:** `docs/auto-run.md` bước 3 và bước 4: chạy `./gradlew ktlintFormat` trước khi commit test và trước khi commit code; lệnh định dạng mọi file Kotlin nên chỉ commit file của task; lệnh chỉ đổi định dạng nên không tính là sửa test.
- **Trạng thái:** applied
- **Áp dụng:** PR #280: `docs/auto-run.md` bước 3, bước 4 và lời giao cho phiên con; thay đổi định dạng sau commit test là lệch nhỏ L5 (ADR-0032).
- **Kiểm chứng:** RUN-20261030-01: 11 phiên con chạy `./gradlew ktlintFormat` trước mỗi commit; không lần `scripts/check.sh` nào và không lần `pr-check` nào đỏ vì `ktlintCheck`.

### L-124. Nhánh của task sau tạo từ `origin/main` cũ vì phiên không `git fetch` sau khi merge task trước

- **Ngày, nguồn:** 2026-10-29, Photune (issue #273; L-003 của app; PR #22 của app)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** RUN-20261029-01 của app: nhánh của T-008 được tạo từ `origin/main` chưa có commit merge của T-007. Phiên phát hiện khi đối chiếu `git log origin/main` và tạo lại nhánh. Bước 1 của `docs/auto-run.md` chỉ ghi "từ nhánh chính mới nhất", không ghi cách lấy.
- **Bằng chứng:** issue #273; báo cáo RUN-20261029-01 của app, mục Bài học.
- **Hậu quả nếu không phát hiện:** task sau làm trên nền thiếu task trước; task phụ thuộc nhau thì build lỗi hay PR xung đột.
- **Đề xuất sửa:** bước 1 ghi `git fetch origin main` ngay trước khi tạo nhánh `claude/T-NNN-...` từ `origin/main`.
- **Trạng thái:** applied
- **Áp dụng:** PR #281: `docs/auto-run.md` bước 1, việc 0 cuối phiên và mục Tiếp tục trên nhánh cũ có `git fetch origin main`.
- **Kiểm chứng:** RUN-20261030-01: mười task liên tiếp tạo nhánh sau `git fetch origin main`, mỗi nhánh dựng trên commit merge của task trước (ví dụ `claude/T-067-...` từ `fbf8b05` của T-054); không task nào phải gộp lại vì thiếu commit của phiên (hai lần `--update` là do PR của người, L-129).

### L-125. `release.sh` chỉ chạy thật vào đêm phát hành, test của nó không đọc file build thật, nên hai bên lệch mà không ai biết

- **Ngày, nguồn:** 2026-10-29, Photune (issue #274; commit 1e98ea3 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** test của `scripts/release.sh` dùng fixture, không dùng `app/build.gradle.kts` thật. Script truyền thêm thuộc tính Gradle hay file build đổi tên thuộc tính đọc thì lỗi chỉ lộ ra lúc phát hành, hoặc bundle build xong mà thiếu giá trị. L-119 và L-120 là hai lần gần đây phần kiểm phát hành và file build lệch nhau.
- **Bằng chứng:** issue #274; L-119, L-120.
- **Đề xuất sửa:** `release.sh --check-only` chạy mọi bước kiểm rồi dừng trước bước hỏi mật khẩu và build; test hợp đồng: mọi `ORG_GRADLE_PROJECT_<tên>` mà `release.sh` xuất ra được `app/build.gradle.kts` đọc; test chạy `release.sh --check-only` thật với `app/build.gradle.kts` thật. Phủ mã quảng cáo, `assetsBaseUrl`, khóa AppsFlyer. `release.sh` là file AI không được sửa (ADR-0009): chỉ làm trong phiên có người theo dõi, khi người phụ trách phát hành cho phép; phiên tự chạy không làm (anh Nhật cho phép trong phiên 2026-10-29).
- **Trạng thái:** applied
- **Áp dụng:** PR #282: `scripts/release.sh --check-only` (anh Nhật cho phép sửa trong phiên 2026-10-29); test hợp đồng hai chiều và test chạy `release.sh --check-only` thật trong `scripts/tests/run.sh`; `docs/ops/release.md` mục 2.3.

### L-126. Các lịch định kỳ tốn phút Actions cả khi không có phiên nào

- **Ngày, nguồn:** 2026-10-29, Photune (issue #275)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** org dùng gói GitHub Free (2.000 phút mỗi tháng cho mọi repo private, mỗi job tính tối thiểu 1 phút). `resume-run.yml` mỗi giờ (khoảng 720 phút mỗi tháng), `run-watchdog.yml` mỗi 30 phút (khoảng 1.440 phút mỗi tháng) và `env-canary.yml` hằng ngày chạy cả khi không có phiên. Dev của app phải tắt tay `resume-run` và `env-canary` bằng `gh workflow disable`.
- **Bằng chứng:** issue #275.
- **Đề xuất sửa:** trước mắt, một PR tài liệu riêng: `docs/ops/staging-and-runs.md` ghi số phút mỗi tháng của từng lịch, cách tắt và khi nào bật lại. Sau đó, workflow định kỳ không cấp runner khi không có danh sách chạy `running` (T-051, cần plan rủi ro cao vì sửa `.github/`).
- **Trạng thái:** applied
- **Áp dụng:** PR #283 (phần tài liệu): `docs/ops/staging-and-runs.md` mục 2.8. Phần workflow: T-051, PR #291: `resume-run.yml` và `run-watchdog.yml` tự tắt khi không có phiên hay danh sách chờ; `status-page.yml`, `start-run.yml` và phiên bật lại (`scripts/schedule-idle.py`). `env-canary.yml` giữ lịch hằng ngày.

### L-127. Bộ công cụ build AGP 9.1, Gradle 9.3.1, compileSdk 37 đã chạy được ở một app

- **Ngày, nguồn:** 2026-10-29, Photune (issue #276; ADR 1004 của app; CI từ PR #9 tới PR #25 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** dự án mẫu ở AGP 8.13.0, Gradle 8.14.3, compileSdk 36. Photune build và test bằng AGP 9.1.0 (Kotlin dựng sẵn), Gradle 9.3.1, Kotlin 2.2.10, compileSdk 37, KSP 2.3.12, Hilt 2.59.2, Robolectric 4.17, Roborazzi 1.77.0, ktlint-gradle 14.2.0; `pr-check`, `main-guard`, `staging` xanh qua 2 phiên và khoảng 15 PR. Kotlin giữ 2.2.10 như mẫu, nhưng plugin `kotlin-android` bỏ vì AGP 9 có Kotlin dựng sẵn; KSP 2.3.2 thì cần `android.disallowKotlinSourceSets=false`; build-tools 36.0.0 vẫn là mặc định của AGP 9.1; Navigation Compose 2.9.8. Hai chỗ script phải sửa: gói nền tên `platforms;android-37.0` trong `cloud-setup.sh`; `cloud-env-check.sh` đọc `compileSdk` từ đúng một dòng của `libs.versions.toml`. App chưa phát hành bản production nào.
- **Bằng chứng:** issue #276.
- **Đề xuất sửa:** ticket nâng bộ công cụ build của dự án mẫu, plan rủi ro cao duyệt chéo (`build-logic/`, `gradle/`); làm lại phần cấu hình Kotlin của `build-logic` theo AGP 9.
- **Trạng thái:** applied
- **Áp dụng:** T-052, tách thành T-079 (môi trường, PR #310), T-080 (bộ build AGP 9, PR #320, ADR-0040), T-081 (Robolectric 4.17, PR #354).

### L-128. Phiên chạy `merge-if-green.sh` từ nhánh báo cáo cũ, chờ 30 phút một kiểm tra đã bỏ

- **Ngày, nguồn:** 2026-10-30, RUN-20261030-01 (T-058, PR #327)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** thư mục chính của phiên ở trên nhánh báo cáo, gộp nhánh chính lần cuối lúc 04:51. #324 (T-075, ADR-0043) merge lúc 05:24, bỏ job `ui-test` khỏi `pr-check` và sửa `scripts/merge-if-green.sh` cho khớp. Phiên gọi `merge-if-green.sh 327 --update` bằng bản trên máy (bản trước #324), script chờ `ui-test` trên commit của PR tới hết 30 phút rồi trả mã 2. Cập nhật nhánh báo cáo theo nhánh chính rồi gọi lại thì merge ngay.
- **Bằng chứng:** dòng thời gian của RUN-20261030-01, 05:33 tới 06:04; `CHƯA XONG: chưa thấy kiểm tra 'ui-test' trên commit 3670c12`.
- **Đề xuất sửa:** `docs/auto-run.md` bước 9: trước mỗi lần gọi `merge-if-green.sh` (và `wait-run.sh`), `git fetch origin main` và chạy script từ bản của nhánh chính mới nhất (gộp nhánh chính vào nhánh báo cáo, hay `git show origin/main:scripts/merge-if-green.sh`). Hoặc `merge-if-green.sh` tự so mã băm của chính nó với bản trên `origin/main` và dừng với thông báo rõ khi lệch.
- **Trạng thái:** applied (AI ghi theo lời anh Nhật ngày 2026-11-09: "Nhận L-128 (applied theo #428), L-129, L-130, L-131, L-132, L-133.")
- **Áp dụng:** PR #428: `docs/auto-run.md` bước 9 (ngay sau mỗi lần merge của phiên, gộp `origin/main` vào nhánh báo cáo trước lần gọi script tiếp theo, như L-153). Phần còn lại, PR ngoài phiên merge giữa phiên nên phiên không gộp, đóng bằng PR #431 (T-083, L-129, L-133).

### L-129. Người merge PR vào nhánh chính khi phiên tự chạy đang `running`

- **Ngày, nguồn:** 2026-10-30, RUN-20261030-01
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** trong phiên, hai PR không phải của phiên được merge vào nhánh chính: #320 (T-080, AGP 9.1, Gradle 9.3.1, compileSdk 37) lúc 03:38 và #324 (T-075, emulator sau merge) lúc 05:24. Hai task (T-054, T-058) phải gộp nhánh chính và chạy lại CI một vòng; L-128 xảy ra vì #324; plan T-068 chạy thử trên bộ build cũ nên phiên phải so lại classpath trên nhánh mới. `docs/auto-run.md` mục 1, ý 4 nói người không merge khi phiên đang chạy, và `merge-if-green.sh` từ chối PR ngoài phiên khi danh sách đang `running`, nên hai PR này đã đi đường khác.
- **Bằng chứng:** `merged_at` của #320 (03:38:49Z) và #324 (05:24:08Z); phiên bắt đầu 03:19; dòng thời gian 04:08 và 05:33.
- **Đề xuất sửa:** người xem cách hai PR được merge (nút merge hay luật bảo vệ nhánh). Nếu muốn chặn cứng: luật bảo vệ nhánh chính chỉ cho merge qua một kiểm tra mà `merge-if-green.sh` đặt, hay một kiểm tra bắt buộc báo đỏ khi có danh sách `running` mà PR không phải của phiên.
- **Trạng thái:** applied
- **Áp dụng:** PR #431 (T-083): `scripts/merge-if-green.sh` chỉ cho merge nhánh task có trong bảng danh sách của phiên đang chạy; `docs/auto-run.md` mục 1 ý 4 nói rõ PR của phiên. Nút merge trên GitHub không chặn được khi không có luật bảo vệ nhánh (ADR-0010); cả hai PR của sự cố đều đi qua `merge-if-green.sh`. Nhận: AI ghi theo lời anh Nhật ngày 2026-11-09: "Nhận L-128 (applied theo #428), L-129, L-130, L-131, L-132, L-133."

### L-130. Daemon Gradle của phiên bản cũ còn chạy sau khi nhánh chính đổi phiên bản Gradle, daemon mới bị giết vì thiếu bộ nhớ

- **Ngày, nguồn:** 2026-10-30, RUN-20261030-01 (T-067)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `check.sh` đầu phiên chạy trên Gradle 8.14.3; #320 đổi sang 9.3.1 giữa phiên. Daemon 8.14.3 (khoảng 2,8 GB) và daemon Kotlin của nó (khoảng 2,5 GB) vẫn sống. Lần `check.sh` đầu của T-067 dừng với "Gradle build daemon disappeared unexpectedly" (máy 15 GB, không swap); chạy lại thì qua. Phiên dừng hai tiến trình cũ (bộ nhớ trống từ 5 lên 10 GB), các task sau không gặp lại.
- **Bằng chứng:** báo cáo phiên con T-067; `ps` lúc 04:42 (PID daemon 8.14.3 và daemon Kotlin 2.2.10).
- **Đề xuất sửa:** bảng tra lỗi thêm dòng cho "Gradle build daemon disappeared unexpectedly": chạy `./gradlew --stop` bằng wrapper của phiên bản cũ (hay dừng các daemon có phiên bản khác `gradle-wrapper.properties`), rồi chạy lại một lần, không tính vào 3 lần sửa. `scripts/check.sh` có thể in cảnh báo khi có daemon Gradle của phiên bản khác đang chạy.
- **Trạng thái:** applied
- **Áp dụng:** PR #429: bảng tra lỗi dòng PB-21 (`Gradle build daemon disappeared unexpectedly`, dừng daemon của phiên bản Gradle khác rồi chạy lại một lần), tệp `scripts/tests/playbook/PB-21.log`. Phần cảnh báo trong `scripts/check.sh` không làm (file được bảo vệ). Nhận: AI ghi theo lời anh Nhật ngày 2026-11-09: "Nhận L-128 (applied theo #428), L-129, L-130, L-131, L-132, L-133."

### L-131. Plan dựng test qua điểm nối test của task trước mà không kiểm điểm nối đó mang đủ dữ liệu cho câu khẳng định

- **Ngày, nguồn:** 2026-10-30, RUN-20261030-01 (T-059, PR #335)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** plan T-059 bản 2 viết test `inListRow_failedThenRetriesAt5s_listRowMetrics` qua `nativeLoaderForTest` của T-054 với `fail(3)` và kiểm số liệu `LIST_ROW` theo `RecordingAdMetrics`. Điểm nối đó bỏ `NativeAdEvents`, nên không có số liệu nào tới `RecordingAdMetrics`. Phiên con viết test bỏ phần số liệu; rà soát độc lập xếp chặn (đột biến `LIST_ROW` thành `SINGLE_AD` không test nào bắt). Lần sửa thứ nhất dùng loader giả ném lỗi trong file test (đường `onFailed(0, null)`), thêm một vòng rà soát.
- **Bằng chứng:** nhật ký plan T-059; commit 424118f.
- **Đề xuất sửa:** `docs/CLAUDE.md`, Khi viết plan: test dùng điểm nối test (`...ForTest`) của task khác thì plan ghi điểm nối đó truyền gì, bỏ gì, và mỗi câu khẳng định đọc dữ liệu từ đâu; chạy thử câu khẳng định đó bằng một test tạm (như L-029) khi điểm nối đã có trên nhánh chính.
- **Trạng thái:** applied
- **Áp dụng:** PR #429: `docs/CLAUDE.md`, mục Khi viết plan (test dựng qua điểm nối test của code khác). Nhận: AI ghi theo lời anh Nhật ngày 2026-11-09: "Nhận L-128 (applied theo #428), L-129, L-130, L-131, L-132, L-133."

### L-132. Plan khởi tạo SDK sau cổng đồng ý chỉ xét lần mở đầu, bỏ sót lúc cổng đóng lại trước khi SDK chạy

- **Ngày, nguồn:** 2026-10-30, RUN-20261030-01 (T-068, dừng ở bước 6)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** plan T-068 bản 2 chốt "cổng đã mở" một lần ở `onAdmobReady` và ghi "Không có đường dừng". Rà soát độc lập của task chỉ ra MAX vẫn khởi tạo khi người dùng đã rút đồng ý (đổi `ads_mediation_order` sau khi rút; cổng đóng trong 35 giây chờ `sdkReady`), trái KB-31 và ADR-0037. Hai lần rà soát plan trước phiên không bắt được điểm này. Task dừng; plan bản 3 thêm kiểm cổng ngay trước `initialize`.
- **Bằng chứng:** nhật ký plan T-068; plan bản 3, mục 1 và câu hỏi 9.
- **Đề xuất sửa:** `docs/CLAUDE.md`, Khi viết plan, ý của L-072: với điều kiện "không chạy trước khi đồng ý", mục 4 liệt kê cả các đường tới lượt khởi tạo sau khi cổng đã mở rồi đóng lại (rút đồng ý, thay đổi từ xa, hết giờ chờ), và kiểm trạng thái cổng ngay trước lời gọi SDK, không chỉ lúc nhận tín hiệu đầu.
- **Trạng thái:** applied
- **Áp dụng:** PR #429: `docs/CLAUDE.md`, mục Khi viết plan, ý về tiêu chí áp cho mọi lần chạy (cổng mở rồi đóng lại, kiểm cổng ngay trước lời gọi). Nhận: AI ghi theo lời anh Nhật ngày 2026-11-09: "Nhận L-128 (applied theo #428), L-129, L-130, L-131, L-132, L-133."

### L-133. Task có plan làm ngoài phiên tự chạy, trên nhánh `claude/T-*`, được merge giữa phiên tự chạy

- **Ngày, nguồn:** 2026-10-30, T-080 (PR #320) và phiên RUN-20261030-01
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** T-080 làm trong phiên có người theo dõi, trên nhánh `claude/T-080-bo-build-agp-9`, đúng quy ước tên nhánh task của `docs/CLAUDE.md`. Danh sách RUN-20261030-01 merge lúc 03:06 UTC (PR #319), phiên bắt đầu lúc 03:19 UTC, T-080 merge lúc 03:38:49 UTC. `merge-if-green.sh` cho mọi nhánh `claude/T-[0-9]*` merge khi có phiên đang chạy, vì coi là task của phiên; nó không đối chiếu mã task với danh sách chạy. Nhánh chính đổi bộ build giữa phiên: task 1 của phiên (T-054, PR #322) được viết và kiểm trên bộ cũ, rồi gặp bộ mới khi gộp main. Đường làm nhanh đã tránh lỗ này bằng tên `claude/quick-T-*` (`docs/CLAUDE.md`), nhưng task có plan làm ngoài phiên thì chưa có quy ước tên. L-129 ghi cùng sự cố từ phía phiên (hai PR, #320 và #324); bài học này ghi nguyên nhân trong script: script không chặn nhánh `claude/T-*`, nên cả #324 (`claude/T-075-...`) cũng đi qua `merge-if-green.sh`, không cần đường khác.
- **Bằng chứng:** `scripts/merge-if-green.sh`, khối kiểm phiên đang chạy (`"$HEAD_REF" != claude/T-[0-9]*`); nhật ký plan T-080, mục Lệch so với plan (`docs/features/quy-trinh/plans/T-080-bo-build-agp-9.md` trên nhánh `claude/log-T-080`, PR #323).
- **Đề xuất sửa:** cách nhẹ: `docs/CLAUDE.md` thêm quy ước nhánh cho task có plan làm ngoài phiên tự chạy, không bắt đầu bằng `claude/T-`, để script từ chối khi có phiên. `scripts/token-usage.py` chỉ gán token cho nhánh `claude/T-NNN` và `claude/fix-T-NNN` (`docs/ops/token-usage.md`, mục 1), nên tên mới cần thêm vào đó; `scripts/resume-check.py` và `scripts/run-watchdog.py` không cần đổi, vì nhánh làm ngoài phiên không có trong danh sách chạy nào. Cách chặt: `merge-if-green.sh` chỉ cho nhánh task merge khi mã task có trong danh sách của phiên đang chạy, như `scripts/resume-check.py` và `scripts/run-watchdog.py` đã đối chiếu nhánh task với ticket của danh sách; script là file được bảo vệ, cần plan rủi ro cao duyệt chéo. Anh Nhật chọn cách chặt ngày 2026-10-30, thành ticket T-083.
- **Trạng thái:** applied
- **Áp dụng:** PR #431 (T-083): khối kiểm phiên của `scripts/merge-if-green.sh` đối chiếu mã task của nhánh `claude/T-NNN-...` và `claude/fix-T-NNN-...` với bảng danh sách chạy, cùng mẫu với `scripts/resume-check.py` và `scripts/run-watchdog.py`. Nhận: AI ghi theo lời anh Nhật ngày 2026-11-09: "Nhận L-128 (applied theo #428), L-129, L-130, L-131, L-132, L-133."

### L-134. Hai test của `scripts/tests/run.sh` dựa vào tài liệu riêng của dự án mẫu, nên app mới đỏ ngay lần `check.sh` đầu tiên

- **Ngày, nguồn:** 2026-10-30, Photune (issue #287; lần chạy thử của plan T-022, PR #27 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** app dựng bằng `scripts/new-app.sh` ở `853da34` chạy `scripts/check.sh` và đỏ ở bộ test của script. Test "the latest run list has no new error from rule 11" tìm danh sách chạy bằng `ls docs/runs/RUN-*.md`; `new-app.sh` bỏ mọi danh sách chạy của mẫu, nên `ls` lỗi và bộ test dừng sau 81 giây. Test "this repository's docs with a lesson number used twice stop the page" thêm `### L-040` vào bản sao của sổ bài học rồi chờ `status.py` báo trùng L-040; sổ của app mới rỗng, sổ của Photune mới có L-001 tới L-003, nên test đỏ (`expected '1 1', got '0 0'`). `new-app.sh` dặn chạy `check.sh` ngay sau khi tạo app, nên mọi app mới đỏ ngay bước đầu; app đồng bộ bằng `template-sync.sh` mà sổ chưa tới L-040 cũng đỏ. Repo mẫu luôn có danh sách chạy và có L-040, nên CI của mẫu không bao giờ chạy vào trường hợp của app.
- **Bằng chứng:** issue #287; tái hiện trên app dựng bằng `new-app.sh` từ `70d99f8`: `ls: docs/runs/RUN-*.md: No such file or directory`, và test thứ hai cho `0 0`.
- **Đề xuất sửa:** test thứ nhất bỏ qua kèm dòng `skip - ...` khi chưa có danh sách chạy; test thứ hai nhân đôi một số bài học có thật trong sổ, sổ rỗng thì thêm cùng một bài học hai lần; một test chạy hai phần đó trên bản sao không có danh sách chạy và có sổ rỗng.
- **Trạng thái:** applied
- **Áp dụng:** PR #326: `scripts/tests/run.sh`. Test danh sách chạy mới nhất tìm bằng `find`, chưa có danh sách nào thì in dòng `skip - ...`. Test số bài học dùng hai lần lấy số đầu của sổ, để bản trùng nằm xa bản gốc như ở L-056; sổ rỗng thì thêm L-001 hai lần; câu khẳng định giữ nguyên (trang dừng và nêu đúng số). Hai test mới chạy hai phần đó trên app mà khối `new-app.sh` của bộ test dựng (chỉ có ở repo mẫu); đặt lại code cũ thì cả hai đỏ. Đầu file ghi quy tắc: test đọc tài liệu của repo phải qua, hoặc in dòng `skip - ...`, khi chưa có danh sách chạy và sổ bài học rỗng.

### L-135. Chữ mặc định của các module mẫu là tiếng Việt, nên app giao diện tiếng Anh phải ghi đè từng chuỗi của mẫu

- **Ngày, nguồn:** 2026-10-30, Photune (issue #288; ADR 1007 của app, quyết định 10; plan T-022, PR #27 của app)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** Photune có giao diện tiếng Anh. Khi chuyển sang khung của mẫu (T-022 của app), màn loading, `brand_tagline` và popup mất mạng hiện tiếng Việt, trừ khi app ghi đè từng chuỗi; mỗi đợt `template-sync.sh` lại phải kiểm chuỗi mới. Ở mẫu, 12 chuỗi mặc định là tiếng Việt: `:feature:loading` 7, `:core:designsystem` 1 (`brand_tagline`), `:app` 4 (popup mất mạng, đã có bản tiếng Anh ở `values-en/`). Chuỗi của `:core:ads`, `:feature:sample` và bản staging đã là tiếng Anh, khác điều issue ghi. `scripts/device-scenario.py` đã giả định `res/values/` là tiếng Anh ở mọi module.
- **Bằng chứng:** issue #288; đếm chuỗi trong `res/values*/strings.xml` trên nhánh chính `b82160a`.
- **Đề xuất sửa:** `res/values/` là tiếng Anh cho mọi chuỗi của module mẫu, tiếng Việt ở `res/values-vi/`, `values-en/` của `:app` gộp vào `values/`; ghi lại ảnh chuẩn có các chuỗi đó; spec `loading` và bảng chữ của thiết kế ghi chữ theo hai ngôn ngữ, Nhật xác nhận chữ của spec `loading`; làm sau T-081.
- **Trạng thái:** applied
- **Áp dụng:** PR #461 (T-082): `res/values/` của `:feature:loading`, `:core:designsystem`, `:app` là tiếng Anh, tiếng Việt ở `res/values-vi/`, `values-en/` của `:app` gộp vào `values/`; 6 ảnh chuẩn ghi lại; test chữ hai ngôn ngữ chỉ chạy ở repo mẫu; spec `loading`, README thiết kế, `CLAUDE.md`, `docs/ops/to-app.md` mục 7 (quy tắc cho app khi đồng bộ), `docs/ops/new-app.md`.

### L-136. Mẫu đường dẫn của lệnh xem ảnh chuẩn đã đổi không khớp tệp nào, nên lệnh luôn in rỗng

- **Ngày, nguồn:** 2026-10-30, dự án mẫu (rà soát độc lập lần chạy thử plan T-081; plan T-081 ở PR #332)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** L-114 đưa vào `CLAUDE.md`, mục Lệnh, và mẫu plan lệnh `git status --short -- '*/src/test/screenshots/'` để xem ảnh chuẩn nào đã đổi sau khi ghi lại. Mẫu có ký tự đại diện được so với cả đường dẫn của tệp, nên mẫu kết thúc bằng `/` không khớp tệp nào, kể cả ảnh sửa hay ảnh mới: lệnh luôn in rỗng. Lần chạy thử plan T-081 ghi lại 89 ảnh và một ảnh đổi, nhưng lệnh báo không ảnh nào đổi; rà soát độc lập phát hiện. Plan đã duyệt T-053, T-060, T-062 chờ danh sách 9, 2 và 2 ảnh, còn T-067 và plan T-080 cũng dùng lệnh này: trên máy, phép kiểm của chúng luôn ra rỗng. `pr-check` vẫn so ảnh, nhưng không thấy ảnh ngoài plan bị ghi lại.
- **Bằng chứng:** worktree thử của T-081 (git 2.39.5): `git status --short` có ` M core/designsystem/src/test/screenshots/DesignSystem_spacing_components_light.png`, lệnh của `CLAUDE.md` in rỗng, còn mẫu `'*/src/test/screenshots/*'` in đúng tệp đó. Thử lại trên một repo tạm có một ảnh sửa và một ảnh mới: mẫu cũ không in tệp nào, mẫu có `*` ở cuối in cả hai.
- **Đề xuất sửa:** `CLAUDE.md` và mẫu plan dùng `'*/src/test/screenshots/*'`; một test chạy đúng lệnh của hai tài liệu đó trên repo tạm. Plan đã duyệt không sửa (`docs/CLAUDE.md`, mục Những điều không được làm): báo người phụ trách trước khi T-053 và T-060 chạy.
- **Trạng thái:** applied
- **Áp dụng:** PR #333: `CLAUDE.md` mục Lệnh và `docs/templates/plan.md` mục 4 dùng `'*/src/test/screenshots/*'`, kèm câu nói vì sao phải có `*`. Test trong `scripts/tests/run.sh` lấy lệnh từ hai tài liệu và chạy trên repo tạm có một ảnh sửa và một ảnh mới; với mẫu cũ, test đỏ. Plan đã duyệt T-053, T-060, T-062, T-067 giữ nguyên; người phụ trách được báo ở PR #332.

### L-137. `test-summary.sh` đếm cả kết quả test trong worktree cũ của `.claude/worktrees/`, số test báo gần gấp đôi

- **Ngày, nguồn:** 2026-10-31, camera-pose (issue #331; bài học L-094 của app, báo cáo RUN-20261030-01, phiên `local`)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** phiên `local` chạy `scripts/check.sh` trong thư mục repo. Dòng tóm tắt in "Test JVM: 4635 test", kèm số của từng `./.claude/worktrees/agent-*/...`: worktree cũ của agent con nằm trong thư mục repo và còn kết quả test cũ. Cùng ngày, `check.sh` trong một worktree ngoài repo đếm 2373. Cổng chất lượng vẫn đúng vì Gradle chỉ build repo chính, nhưng con số dễ đọc nhầm khi so giữa các phiên. Nguyên nhân nằm ở `scripts/test-summary.sh` (`check.sh` gọi nó): cả ba lệnh `find .` (test JVM, test emulator, ảnh chuẩn) không bỏ worktree lồng trong repo.
- **Bằng chứng:** issue #331; repo tạm có kết quả ở module thật (3 test), ở `.claude/worktrees/agent-old/` (5) và ở một worktree lồng khác (7): bản cũ in `15 test`, ảnh `3`.
- **Đề xuất sửa:** `test-summary.sh` bỏ `.claude/` và mọi worktree lồng trong repo mà `git worktree list` biết; một test dựng đủ ba chỗ đó.
- **Trạng thái:** applied
- **Áp dụng:** PR #357: `scripts/test-summary.sh` thêm `-not -path` cho `./.claude/*` và cho mỗi worktree nằm dưới thư mục repo (so bằng `pwd -P`, vì git in đường dẫn đã giải symlink); test `test-summary: tests and screenshots of nested worktrees are not counted` trong `scripts/tests/run.sh`, đỏ với bản cũ.

### L-138. Job hết giờ ở bước build bản release bị bảng tra lỗi xếp nhầm vào PB-08, vì cảnh báo R8 thường khớp mẫu lỗi R8

- **Ngày, nguồn:** 2026-10-31, camera-pose (issue #329; bài học L-092 của app, báo cáo RUN-20261029-01, PR #228 và #229 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** PR đổi thư viện hay file build chạy thêm bản release (R8) trong `build-and-test` của `pr-check`. Ở camera-pose, một lần chạy bị hủy vì chạm `timeout-minutes: 45` giữa bước R8, lần chạy lại xanh trong 35 phút; PR sau xanh trong 38 phút. `failure-kind.sh --playbook` xếp lần hết giờ vào PB-08 (lỗi R8 thật, tính vào 3 lần sửa). Lý do: R8 in `WARNING: R8: Missing class ... (referenced from: ...)` cả ở lần build xanh (ví dụ SDK của TikTok tham chiếu Billing), và nửa sau của mẫu PB-08 `Missing class .* \(referenced from` khớp dòng cảnh báo đó. Bảng chưa có dòng cho lỗi hết giờ của job.
- **Bằng chứng:** issue #329; lần chạy 40835766905 của camera-pose, lần 1: bước bị hủy là "Build bản release (R8)"; log của job có `WARNING: R8: Missing class com.android.billingclient.api.BillingClient$Builder (referenced from: ...)` rồi `##[error]The operation was canceled.`; `gh run view <id> --log-failed` in rỗng; câu `The job has exceeded the maximum execution time of 45m0s` chỉ có trong chú thích của job (mục ANNOTATIONS của `gh run view <id>`). Lệnh lấy log của bước 8 vì vậy không bao giờ thấy câu hết giờ (rà soát độc lập của PR này phát hiện).
- **Đề xuất sửa:** mẫu PB-08 chỉ khớp lỗi (`ERROR:`), không khớp cảnh báo; lệnh lấy log của bước 8 lấy `gh run view <id>` khi `--log-failed` rỗng, để có chú thích của job; dòng PB-16 mới cho `has exceeded the maximum execution time`, loại `chay-lai` khi bước bị hủy là bản release, bước khác là lỗi thật. Phần giới hạn 45 phút (tách bản release thành job riêng hay nâng giới hạn) đụng `.github/`: xem lại sau T-076 và T-078 (runner tự host cho job nặng).
- **Trạng thái:** applied
- **Áp dụng:** PR #357: `docs/auto-run.md` bước 8, skill `/merge-pr` và dòng `log-hong` của `scripts/failure-kind.sh` lấy log bằng `gh run view <id> --log-failed`, rỗng thì `gh run view <id>` (tóm tắt có chú thích của job; không nối vào log đã có, để chú thích của job khác không khớp PB-02); `docs/ops/failure-playbook.md` thêm PB-16 ở cuối bảng (lệnh tìm bước bị hủy, việc khi chạy lại vẫn hết giờ), mẫu PB-08 thành `Missing classes detected while running R8\|ERROR:.*Missing class .* \(referenced from`, cột Thấy ở của PB-08 thêm `pr-check`; `scripts/tests/playbook/PB-16.log` chép đúng hai dòng log và phần chú thích của lần 1; ba test trong `scripts/tests/run.sh` (PB-16, cảnh báo R8 riêng không phải PB-08, lỗi R8 vẫn là PB-08). Giới hạn 45 phút chưa đổi.

### L-139. Issue `env-broken` của môi trường cloud chặn cả phiên `local`

- **Ngày, nguồn:** 2026-10-31, camera-pose (issue #348; bài học L-095 của app, báo cáo RUN-20261030-02, phiên `local`)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** bảng kiểm tra đầu phiên của `docs/auto-run.md` nói có issue `env-broken` đang mở thì không chạy task nào. Issue `env-broken` do `env-canary` mở khi môi trường cloud lỗi (ở app, proxy của cloud trả 403 cho kho Maven của Mintegral và Pangle). Phiên RUN-20261030-02 của app mở `local` trên máy dev, không đi qua proxy đó, `check.sh` qua 2394 test, CI xanh, nhưng theo chữ của quy tắc vẫn phải dừng và hỏi người. Dòng kiểm môi trường của cùng bảng đã có ngoại lệ `local` (L-116); dòng `env-broken` chưa theo. Đây lại là lúc phiên `local` có ích nhất.
- **Bằng chứng:** issue #348; issue camera-pose#242.
- **Đề xuất sửa:** phiên `local` không dừng vì `env-broken`, chép issue vào mục Kiểm tra đầu phiên; cổng của phiên `local` là `local-setup.sh --check` và `check.sh` trên máy; ghi ở `docs/ops/session-capabilities.md`.
- **Trạng thái:** applied
- **Áp dụng:** PR #357: `docs/auto-run.md` mục 2, dòng `env-broken` của bảng và bước 1 của Kiểm tra build ở chế độ nền; `docs/ops/session-capabilities.md`, dòng `local` của bảng cách mở; bước 2 của skill `/run-list`. Phiên `cloud`, `routine` giữ như cũ. Đường làm nhanh (ADR-0034) vẫn chặn khi có `env-broken`: đổi thì qua ADR.

### L-140. Bước thử tay của plan tắt trên Firebase một cờ mà bản staging bật sẵn trong code

- **Ngày, nguồn:** 2026-10-31, camera-pose (issue #330; bài học L-093 của app, báo cáo RUN-20261029-01, T-074 lượt 3)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** mục 4 của một plan ghi bước thử tay "tắt cờ loading trên Firebase staging: không có quảng cáo mở app". `StagingFeatureFlagsModule` bật cờ đó trong code, và cờ bật như vậy luôn bật, Firebase không tắt được (`docs/ops/remote-config.md`, mục 4), nên bước này không làm được trên staging. Rà soát cũng thấy một bước chờ dòng log mà thao tác của bước không bao giờ sinh ra (hộp hỏi quyền không đưa app ra nền). Quy tắc đã có ở `remote-config.md` nhưng mục Khi viết plan không nhắc.
- **Bằng chứng:** issue #330; plan T-074 của camera-pose, PR #230 của app.
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan: bước bật tắt cờ trên Firebase staging đối chiếu `StagingFeatureFlagsModule`; bước chờ log dẫn dòng code ghi log và điều kiện để nó chạy.
- **Trạng thái:** applied
- **Áp dụng:** PR #357: `docs/CLAUDE.md`, mục Khi viết plan, gạch đầu dòng mới trước dòng kịch bản emulator. Tên cờ của app không đưa vào.

### L-141. `new-app.sh` chép ticket, plan và phản hồi của mẫu, nên mã ticket của app mới nối tiếp mã của mẫu

- **Ngày, nguồn:** 2026-10-31, Photune (issue #289; lần chạy thử plan T-022, PR #27 của app)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** app dựng bằng `scripts/new-app.sh` có sẵn `docs/features/ads/`, `loading/`, `network/`, `quy-trinh/` của mẫu với ticket tới T-083, cùng plan, phản hồi và yêu cầu. `docs/CLAUDE.md` lấy mã ticket tiếp theo theo mọi `features/*/tickets/`, nên ticket đầu của app mới mang mã sau T-083; app đã có ticket riêng (Photune: T-001 tới T-022) mà nhận các tài liệu này thì trùng mã. `docs/features/` không bao giờ được `template-sync.sh` đồng bộ, nên bản chép không được cập nhật. Script đã làm trống `docs/runs/` và sổ bài học, nhưng chưa làm với `docs/features/`. Không xóa hết được: code của `:feature:loading`, `:core:ads` và `:core:designsystem` dẫn tới thiết kế trong `docs/features/<feature>/design/`.
- **Bằng chứng:** issue #289; `grep -rn docs/features/ core feature` trên nhánh chính.
- **Đề xuất sửa:** `new-app.sh` bỏ `docs/features/quy-trinh/` và các thư mục `tickets/`, `plans/`, `feedback/`, `requests/` của mọi feature; giữ spec và thiết kế. `docs/ops/new-app.md` ghi việc này và mã ticket của app bắt đầu từ T-001.
- **Trạng thái:** applied
- **Áp dụng:** PR #357: `scripts/new-app.sh`; `docs/ops/new-app.md` mục 2, ý 5; ba test trong khối `new-app.sh` của `scripts/tests/run.sh` (không còn thư mục nào trong bốn loại, không có `quy-trinh`, còn spec và thiết kế của `loading`).

### L-142. Quy trình không có plan nhiều lượt; task lớn tách thành nhiều ticket

- **Ngày, nguồn:** 2026-10-31, camera-pose (issue #328; bài học L-091 của app, báo cáo RUN-20261029-01, T-074 chạy ba lượt)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** camera-pose chia T-074 thành ba lượt của cùng một plan và ticket, mỗi lượt một PR. Quy trình không biết đến lượt: bước 10 chuyển plan `done`, ticket `on-staging` sau lượt 1 nên lượt sau bị bỏ ở kiểm tra đầu task; `plan-check.py` báo lỗi trước lượt 2 vì lượt 1 đã xóa file đúng theo plan; `run-check.py` báo 32 dòng chú ý vì cùng plan nằm ở ba dòng; cột "Phụ thuộc: lượt N" không script nào đọc. Phiên chạy được chỉ nhờ sáu quy tắc người viết tay vào danh sách chạy. Issue đề xuất thêm trường `passes:` và sửa hai script. Dự án mẫu đã gặp cùng loại việc ở T-052 (nâng AGP 9) và tách thành ba ticket T-079, T-080, T-081, mỗi ticket một plan nối bằng `depends_on`, mà mọi script hiện có đã hiểu.
- **Bằng chứng:** issue #328; T-052 của dự án mẫu, PR #300.
- **Đề xuất sửa:** không thêm khái niệm lượt (Nhật chọn, 2026-10-31). `docs/CLAUDE.md`, mục Khi tách spec thành ticket: ticket quá lớn tách thành nhiều ticket nối `depends_on`, mỗi ticket một plan; không chia một plan thành nhiều lượt, kèm lý do.
- **Trạng thái:** applied
- **Áp dụng:** PR #357: `docs/CLAUDE.md`, mục Khi tách spec thành ticket, gạch đầu dòng đầu.

### L-143. Ảnh chuẩn của `:core:ads` vẽ bằng `AppTheme` của app, nên app đổi theme phải ghi lại ảnh của module mẫu

- **Ngày, nguồn:** 2026-10-31, Photune (issue #321; plan T-022, PR #27 của app; ADR 1007 của app, quyết định 8)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** test và 43 ảnh chuẩn của `:core:ads` vẽ trong `AppTheme` của `:core:designsystem`. Mỗi app đặt màu và chữ riêng trong `:core:designsystem` (ADR-0008), còn `:core:ads` thuộc nhóm "của dự án mẫu, app không sửa" (`docs/ops/to-app.md` mục 2, `TEMPLATE_OWNED` của `template-sync.sh`): khi xung đột, app lấy bản của mẫu. App đổi theme thì ảnh của `:core:ads` không khớp, và mỗi đợt đồng bộ có đổi ảnh đó làm `check.sh` của app đỏ cho tới khi app ghi lại. Photune phải viết ngoại lệ riêng trong ADR của app. Ngoài `AppTheme`, mã chính của `:core:ads` dùng `Spacing` (9 tệp) và hai test dùng `PrimaryButton` của `:core:designsystem`.
- **Bằng chứng:** issue #321; `grep -rlE 'AppTheme ?[({]' core/ads/src/test` (21 tệp gọi `AppTheme`), `ls core/ads/src/test/screenshots` (43 ảnh).
- **Đề xuất sửa:** test của `:core:ads` vẽ trong một theme cố định khai báo trong mã test, cùng giá trị với theme hiện tại của mẫu (Nhật chọn hướng này, 2026-10-31; hướng khác là xếp ảnh của `:core:ads` vào nhóm app tự ghi lại).
- **Trạng thái:** applied
- **Áp dụng:** PR #372 (T-084, RUN-20261101-01): test của `:core:ads` vẽ trong `AdsTestTheme` khai báo trong `core/ads/src/test` (bảng màu sáng, tối, thang chữ, phông Inter riêng trong tài nguyên test), `AdsTestNextButton` thay `PrimaryButton`; `AdsTestThemeMatchTest` giữ theme của test khớp `AppTheme`, chỉ chạy ở repo mẫu; 0 trên 43 ảnh chuẩn đổi; `docs/ops/to-app.md` mục 2, `docs/ops/ads-guide.md` mục 5. `Spacing` vẫn phụ thuộc `:core:designsystem` (app đổi `Spacing` thì ghi lại ảnh của `:core:ads`).

### L-144. Test `design-compare` của `scripts/tests/run.sh` đỏ ở app không có chế độ tối

- **Ngày, nguồn:** 2026-10-31, Photune (issue #358; plan T-022 bản 3, PR #30 của app; bài học L-005 của app)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** test "light against dark differs" so `SampleScreen_ready_dark.png` với `SampleScreen_ready_light.png` của `:feature:sample` và đòi hai ảnh khác nhau. Ảnh chuẩn của `:feature:sample` vẽ bằng `AppTheme` của app. Theme của Photune không có chế độ tối, nên sau khi app ghi lại ảnh, hai ảnh giống nhau từng byte và test đỏ. `run.sh` thuộc nhóm "của dự án mẫu, app không sửa", và phiên không được viết lại test của script (ADR-0031, điều 5): T-022 dừng, plan lên bản 3 để dev duyệt đổi test. Cùng gốc với L-143: phần của mẫu phụ thuộc theme của app.
- **Bằng chứng:** issue #358; `scripts/design-compare/DesignCompare.java` trên ảnh của mẫu: `SampleScreen_disabled_light.png` so với `SampleScreen_ready_light.png` khác 7,3%; trên ảnh của Photune khác 6,0%.
- **Đề xuất sửa:** test so hai màn khác nhau ở nội dung (`SampleScreen_disabled_light.png` và `SampleScreen_ready_light.png`), khác nhau với mọi theme; tên test "two different screens differ". Ý của test giữ nguyên: hai ảnh khác nhau cho mức khác lớn hơn 0.
- **Trạng thái:** applied
- **Áp dụng:** PR #360: khối `design-compare` của `scripts/tests/run.sh`.

### L-145. Ảnh chuẩn có bóng mờ ghi trên macOS làm CI Linux đỏ

- **Ngày, nguồn:** 2026-10-31, Photune (issue #359; T-011 PR #25 và T-022 PR #30 của app; bài học L-004 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** màn chính của Photune có một khối mang bóng mờ (`Paint.setShadowLayer`). Ba ảnh chuẩn ghi trên máy dev macOS (Apple Silicon, JDK 21) bằng lệnh ghi ảnh của `CLAUDE.md` làm `pr-check` (Linux) đỏ: mỗi ảnh lệch 113.105 điểm ảnh, mỗi kênh tối đa 2/255, chỉ quanh vùng bóng. Chuyện xảy ra hai lần: T-011 sửa bằng ảnh actual của `pr-check`, T-022 trả về đúng các ảnh đó. Dự án mẫu đã thấy loại lệch nhỏ hơn ở T-081 (`DesignSystem_spacing_components_light.png` lệch 1/255 ở 501 điểm ảnh, vẫn qua ngưỡng so ảnh).
- **Bằng chứng:** issue #359; lần chạy `pr-check` của app 40837366518 và 41155046188 (đỏ), 41157475707 (xanh sau khi trả ảnh của CI).
- **Đề xuất sửa:** `CLAUDE.md`, mục Lệnh, dòng ghi ảnh chuẩn: ảnh có bóng mờ ghi ở phiên cloud (Linux) hoặc lấy ảnh `_actual` trong artifact `build-and-test-reports` của `pr-check`, đổi tên về ảnh chuẩn, sau khi xem ảnh `_compare` thấy chỉ lệch quanh vùng bóng. Không thêm dòng vào bảng tra lỗi như issue đề xuất: log của `verifyRoborazzi` không phân biệt lệch do bóng mờ với lỗi giao diện thật, nên một dòng "lấy ảnh của CI" sẽ khớp mọi lần so ảnh đỏ (Nhật chọn, 2026-10-31). Không nới ngưỡng so ảnh, vì ngưỡng nằm trong `build-logic/`.
- **Trạng thái:** applied
- **Áp dụng:** PR #360: `CLAUDE.md`, mục Lệnh.

### L-146. Lệnh merge của phiên chính bị bộ phân loại quyền từ chối sau khi CI xanh

- **Ngày, nguồn:** 2026-10-31, RUN-20261031-01 (T-071, PR #364)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** PR #364 có `pr-check` xanh (lần chạy 41226424017). Lệnh của phiên chính gộp đọc kết quả `wait-run.sh` với `scripts/merge-if-green.sh 364` bị bộ phân loại quyền của auto mode từ chối, không nêu lý do ("The server-side auto mode classifier judged this action dangerous"). L-070 và L-081 chỉ nói về lệnh đẩy; `auto-run.md` bước 9 chỉ nói khi chính script từ chối ("dừng task, ghi lý do"), không nói khi môi trường chặn lệnh merge. Phiên làm theo cách gần nhất: không gọi lại, không merge cách khác, dừng task ở bước 9, giữ plan và ticket `approved` như "Khi không đẩy được" ý 3, báo người qua thông báo. Không chạy được `device-session` và `staging` vì không có task merge; PR báo cáo cũng cần `merge-if-green.sh` nên để người merge.
- **Bằng chứng:** dòng thời gian của RUN-20261031-01, 18:03; PR #364.
- **Đề xuất sửa:** `docs/auto-run.md` bước 9: thêm trường hợp "lệnh `merge-if-green.sh` của phiên bị môi trường từ chối": không gọi lại dưới dạng khác, dừng task với plan và ticket giữ `approved` (không phải lỗi của plan), không bắt đầu task phụ thuộc, ghi PR vào Cần người kiểm tra để người merge, và để PR báo cáo mở. Cân nhắc gọi `merge-if-green.sh` thành một lệnh riêng (không gộp với lệnh khác) để bộ phân loại thấy rõ việc merge là bước của danh sách chạy đã duyệt.
- **Trạng thái:** verified
- **Áp dụng:** PR #376: `docs/auto-run.md` bước 9 (gọi `merge-if-green.sh` thành lệnh riêng; lệnh merge bị môi trường từ chối thì dừng task, giữ `approved`, để người merge, task độc lập làm tiếp, lệnh merge của task sau cũng bị từ chối thì kết thúc phiên), mục 4 (dòng mới của bảng Kết thúc phiên; ý 4, PR báo cáo).
- **Kiểm chứng:** RUN-20261107-01: phiên chính gọi `scripts/merge-if-green.sh <số PR>` thành lệnh riêng cho cả bốn PR task (#402, #403, #404, #406); không lần nào bị bộ phân loại quyền từ chối, cả bốn merge ngay sau `wait-run.sh` xanh. Có hiệu quả.

### L-147. Lệnh nền không đặt `timeout` bị dừng sau 30 phút, kể cả `push-on-commit.sh --minutes 180`

- **Ngày, nguồn:** 2026-10-31, RUN-20261031-01 (T-071)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** phiên chính chạy nền `scripts/push-on-commit.sh claude/T-071-banner-mrec-max --minutes 180` mà không đặt `timeout` của công cụ; công cụ dừng lệnh sau giới hạn mặc định 30 phút (`killed`), dù script còn 150 phút. Không mất commit (hai commit đã đẩy trước đó), phiên chạy lại với `timeout` dài. Lệnh nền của công cụ có giới hạn tối đa khoảng 2 giờ, nên `--minutes` lớn hơn cũng bị cắt.
- **Bằng chứng:** dòng thời gian của RUN-20261031-01, 17:13; đầu ra của lệnh nền kết thúc bằng `[killed]` sau dòng `ĐÃ ĐẨY ... tại f8c19bc (17:12Z)`.
- **Đề xuất sửa:** `docs/auto-run.md`, mục Giao bước 3 đến 5 cho phiên con: chạy `push-on-commit.sh` nền với `timeout` của công cụ lớn hơn `--minutes` (tối đa 120 phút), và chạy lại khi nhận thông báo lệnh bị dừng mà phiên con chưa xong.
- **Trạng thái:** verified
- **Áp dụng:** PR #376: `docs/auto-run.md`, mục Giao bước 3 đến 5 cho phiên con (`push-on-commit.sh` nền với `timeout` lớn hơn `--minutes`, `--minutes` không quá 115, chạy lại khi bị dừng; cùng quy tắc cho mọi lệnh nền dài), mục Chờ workflow của bước 8 (mọi lệnh chờ chạy nền đặt `timeout` lớn hơn thời gian chờ của script) và `.claude/skills/merge-pr/SKILL.md` bước 3.
- **Kiểm chứng:** RUN-20261107-01: `push-on-commit.sh --minutes 115` (và 90, 60) chạy nền với `timeout` của công cụ lớn hơn `--minutes` cho cả bốn task; không lần nào bị dừng giữa chừng, mọi commit của phiên con lên GitHub trong khoảng một phút. Có hiệu quả.

### L-148. Lệnh `rm -f $BIEN/*.bak` trong lệnh của plan bị bộ kiểm an toàn của môi trường chặn

- **Ngày, nguồn:** 2026-11-01, RUN-20261101-01 (T-084)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** lệnh 3 của plan T-084 đổi tạm tệp bằng `sed -i.bak` rồi dọn bằng `rm -f core/.../theme/*.bak`. Phiên viết đường dẫn vào biến (`C=...; rm -f $C/*.bak`) và bộ kiểm an toàn của Claude Code từ chối cả lệnh, vì đích `rm` là biến có thể rỗng thành `/*`. Lệnh không chạy gì (cả phần đổi tệp lẫn Gradle). Phiên chạy lại không có `-i.bak` và trả tệp bằng `git checkout`, kết quả như plan. Bộ kiểm gợi ý viết `"${C:?}"/*.bak` hay đường dẫn tuyệt đối.
- **Bằng chứng:** nhật ký plan T-084 (RUN-20261101-01), dòng "Lệnh của mục 4".
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan (cạnh ý về `${TMPDIR:-/tmp}` và `sleep`): lệnh đổi tạm tệp đã có trong git dùng `sed -i` không đuôi và trả về bằng `git checkout -- <tệp>`, không tạo rồi xóa tệp `.bak`; lệnh `rm` trong plan không dùng biến làm đích, hay dùng `"${BIEN:?}"`. Cân nhắc thêm quy tắc vào `scripts/plan-check.py` dò `rm` có đích bắt đầu bằng `$`.
- **Trạng thái:** applied
- **Áp dụng:** PR #376: `docs/CLAUDE.md`, mục Khi viết plan (đổi tạm tệp bằng `perl -pi -e` với `\Q...\E` và kiểm `git diff --stat`, hay `sed -i` không đuôi trên Linux, rồi `git checkout`, `rm` không dùng biến làm đích); không thêm quy tắc vào `scripts/plan-check.py` (lệnh trong plan là chữ tự do, dò `rm $` dễ báo nhầm; để sau nếu lặp lại).

### L-149. `merge-if-green.sh` báo "không xóa được nhánh" dù GitHub đã tự xóa nhánh sau merge

- **Ngày, nguồn:** 2026-11-07, RUN-20261107-01 (PR #402, #403, #404, #406)
- **Loại, phạm vi:** script, dự án mẫu
- **Chuyện gì:** sau cả bốn lần merge của phiên, `scripts/merge-if-green.sh` in `CHÚ Ý: không xóa được nhánh '<nhánh>' sau khi merge; người xóa tay để số nhánh không tăng (L-092).` Repo đã bật "Automatically delete head branches", nên GitHub tự xóa nhánh: lúc kiểm sau đó `git ls-remote --heads origin 'claude/T-08*'` chỉ còn nhánh của PR vừa merge (chưa kịp xóa), ba nhánh trước đã mất. Cảnh báo sai làm người đọc báo cáo tưởng phải dọn tay, và báo cáo phiên phải giải thích lại.
- **Bằng chứng:** đầu ra của bốn lần `merge-if-green.sh` (dòng thời gian của RUN-20261107-01, 11:49, 13:31, 14:32, 15:44); `git ls-remote --heads origin` còn 6 nhánh lúc 15:35.
- **Đề xuất sửa:** `scripts/merge-if-green.sh`: khi lệnh xóa nhánh bị proxy từ chối, đọc lại nhánh vài lần trong khoảng ngắn (ví dụ 3 lần, mỗi 5 giây) trước khi cảnh báo; nhánh đã mất thì không in gì. Thêm test của script với nhánh mất ở lần đọc thứ hai.
- **Trạng thái:** applied
- **Áp dụng:** ticket T-094, PR #425 (`merge-if-green.sh` đọc lại nhánh tối đa 3 lần, cách 5 giây, sau lệnh xóa thất bại; chỉ cảnh báo khi nhánh còn sau mọi lần đọc).

### L-150. Rà soát độc lập xếp chặn một lần sửa chi tiết test viết trước mà `auto-run.md` bước 4 cho phép

- **Ngày, nguồn:** 2026-11-07, RUN-20261101-02 (T-076, PR #408, commit a2a19a5)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** sau commit test, hàm phụ trợ awk của một test viết trước có lỗi luồng (`sub()` đổi `$0`, quy tắc sau tắt cờ đọc) nên chỉ đọc khóa đầu; phiên sửa một chữ (`next`), chuỗi mong đợi giữ nguyên. Rà soát độc lập xếp mức chặn vì việc sửa không có mã lệch L1 tới L12 của ADR-0032 và bước 6 ghi "lệch ngoài danh sách là mức chặn". Bước 4 của `docs/auto-run.md` lại cho phép: "test sai ở chi tiết không làm thay đổi điều nó kiểm tra … được sửa và ghi lý do vào nhật ký". Phiên phải giao xét lại, dẫn đúng câu đó; rà soát lần hai xếp ghi chú. Hai quy tắc đọc riêng thì có vẻ mâu thuẫn, và phiên dễ dừng task oan hay tự chọn bên.
- **Bằng chứng:** báo cáo rà soát hai lần của T-076 (nhật ký plan T-076, mục Rà soát độc lập); tái hiện `defined=code` trước khi sửa, `defined=code release` sau khi sửa.
- **Đề xuất sửa:** `docs/auto-run.md` bước 6 (đoạn "Phiên rà soát luôn nhận thêm mọi thay đổi ở file test sau commit test") nói rõ: thay đổi chi tiết theo bước 4 (không đổi chuỗi mong đợi hay điều test kiểm) xét theo bước 4, không theo danh sách lệch của ADR-0032; phiên viết code gửi kèm lý do và lần tái hiện trước, sau khi sửa. Có thể thêm câu tương ứng vào phần giao việc chung của rà soát.
- **Trạng thái:** applied
- **Áp dụng:** PR #420: `docs/auto-run.md` bước 6 (thay đổi chi tiết ở file test mà bước 4 cho phép xét theo bước 4, chỉ chặn khi điều test kiểm đã đổi) và lời giao việc tối thiểu cho phiên con (liệt kê thay đổi file test kèm kết quả tái hiện trước, sau khi sửa).

### L-151. Phiên con đóng heredoc sớm, tạo thư mục ở gốc ổ đĩa, rồi làm tiếp sau khi lệnh dọn bị chặn

- **Ngày, nguồn:** 2026-11-08, RUN-20261108-01 (T-077)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** phiên con của T-077 soạn một khối test dài trong scratchpad bằng heredoc lồng nhau. Một dòng `PY` bên trong đóng heredoc ngoài sớm. Phần còn lại chạy như shell với biến `$work` rỗng, nên tạo hai repo git thử ở `/nu` và `/nu-origin.git`. Lệnh `rm -rf /nu /nu-origin.git` bị bộ kiểm an toàn chặn. Lời giao việc ghi "lệnh nào bị từ chối thì dừng ngay và báo", nhưng phiên con vẫn làm tiếp: nó coi lệnh dọn không dính tới task. Không có gì khác bị đổi, task vẫn đúng. Ở T-078, lời giao thêm ba câu: viết script dài bằng công cụ ghi tệp thay vì heredoc lồng nhau; không để biến làm gốc đường dẫn (`"${work:?}"/...`); dừng ngay khi bộ kiểm an toàn từ chối, là lệnh cứng. T-078 không gặp lại sự cố.
- **Bằng chứng:** báo cáo của phiên con T-077 (nhật ký plan T-077, RUN-20261108-01, dòng Cần người xem); lời giao việc của T-078 trong phiên.
- **Đề xuất sửa:** `docs/auto-run.md`, mục Giao bước 3 đến 5 cho phiên con, phần nội dung giao việc tối thiểu, thêm ba điều:
  - viết script dài bằng công cụ ghi tệp, không dùng heredoc lồng nhau;
  - biến làm gốc đường dẫn của lệnh tạo hay xóa thì viết `"${BIEN:?}"`;
  - lệnh bị hệ thống phân quyền hay bộ kiểm an toàn từ chối thì dừng và báo, kể cả lệnh dọn dẹp không dính tới task.
- **Trạng thái:** applied
- **Áp dụng:** PR #420: `docs/auto-run.md`, mục Giao bước 3 đến 5, lời giao việc tối thiểu thêm ba điều (dừng cả khi bộ kiểm an toàn từ chối lệnh dọn dẹp; không heredoc lồng nhau; biến làm gốc đường dẫn viết `"${BIEN:?}"`).

### L-152. Plan dùng quy tắc "chỉ tài liệu" của cách chọn `main-guard` cho câu hỏi "`main-guard` có chạy không"

- **Ngày, nguồn:** 2026-11-08, RUN-20261108-01 (T-077, PR #416)
- **Loại, phạm vi:** quy trình, dự án mẫu
- **Chuyện gì:** mục 3.1 B bước 3 của plan T-077 viết: PR chỉ đổi file mà `main-guard` bỏ qua thì cập nhật nhánh, xét bằng `main-guard-verified.sh --docs-only`. Lệnh này coi các file `docs/` mà Gradle đọc (`GRADLE_READ_DOCS`) là code. Còn việc `main-guard` có chạy hay không thì do `paths-ignore` của `main-guard.yml` quyết, và `paths-ignore` chỉ gồm `docs/**` và `**/*.md`. Rà soát độc lập của task tìm ra ca lọt: PR chỉ đổi `feature/x/README.md` và `docs/remote-config-keys.md` được merge không cập nhật nhánh, và `main-guard` không chạy trên commit merge. Code vẫn an toàn, nhưng tổ hợp tài liệu không được kiểm. Phiên làm đúng chữ của plan và để người quyết. Hai lần rà soát plan trước khi duyệt không thấy điểm này.
- **Bằng chứng:** báo cáo rà soát độc lập của T-077 (nhật ký plan T-077, RUN-20261108-01); `scripts/merge-if-green.sh` dòng 179 tới 185; `.github/workflows/main-guard.yml` dòng 24 tới 26.
- **Đề xuất sửa:**
  - `docs/CLAUDE.md`, mục Khi viết plan, cạnh ý về `scripts/merge-if-green.sh`: plan dựa vào việc `main-guard` có chạy trên một commit hay không thì so với `paths-ignore` của `main-guard.yml`; plan dựa vào cách `main-guard` kiểm commit đó thì so với `main-guard-verified.sh`. Hai quy tắc khác nhau ở `GRADLE_READ_DOCS`.
  - Một ticket sửa `docs_only_behind` theo `paths-ignore`, có test 8 với hai file trên.
- **Trạng thái:** applied
- **Áp dụng:** phần tài liệu ở PR #420 (`docs/CLAUDE.md`, mục Khi viết plan: `main-guard` có chạy không so với `paths-ignore`, `main-guard` kiểm thế nào so với `main-guard-verified.sh`); phần code là ticket T-094, PR #425 (`main-guard-verified.sh --guard-ignores`, `docs_only_behind` bước 3 hỏi câu đó).

### L-153. Phiên chạy `merge-if-green.sh` bản cũ sau khi chính task của phiên đã sửa script này

- **Ngày, nguồn:** 2026-11-09, RUN-20261108-02 (T-094, T-095, PR #425, #426)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** phiên gọi `scripts/merge-if-green.sh` từ thư mục chính, đứng trên nhánh báo cáo tạo từ nhánh chính lúc đầu phiên. T-094 sửa chính script này và merge lúc 02:34. Lần merge T-095 lúc 03:19 vẫn chạy bản cũ, vì nhánh báo cáo chưa gộp nhánh chính; mục Lý do của danh sách chạy lại ghi "lần merge T-095 dùng `merge-if-green.sh` bản mới". Bản cũ in `CHÚ Ý: không xóa được nhánh` mà không đọc lại nhánh, trong khi GitHub đã tự xóa nhánh ngay sau đó. Không có gì sai trong kết quả merge, chỉ mất một lần kiểm phần sửa trên GitHub thật.
- **Bằng chứng:** đầu ra của lần merge PR #426; `grep -c BRANCH_GONE_TRIES scripts/merge-if-green.sh` trên nhánh báo cáo trước khi gộp ra 0; `git ls-remote --heads origin 'claude/T-09*'` rỗng ngay sau đó.
- **Đề xuất sửa:** `docs/auto-run.md`, bước 9: gọi `merge-if-green.sh` và `wait-run.sh` từ bản của nhánh chính mới nhất, ví dụ gộp nhánh chính vào nhánh báo cáo sau mỗi lần merge, hay chạy script từ một worktree tách rời của `origin/main`.
- **Trạng thái:** applied
- **Áp dụng:** PR #428: `docs/auto-run.md` bước 9 (ngay sau mỗi lần merge task hay revert, trước lần gọi script tiếp theo, gộp `origin/main` vào nhánh báo cáo và đứng trên nhánh đó; cách giữ file khi xung đột) và mục Khi nhánh chính đỏ vì task của phiên, bước 4.

### L-154. Bảng thiết lập môi trường cloud thiếu tên miền của hai kho Maven quảng cáo, nên môi trường làm theo bảng đỏ ngay ở env-canary

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #363; PR #264 và issue `env-broken` #242 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** app lấy khung quảng cáo có mediation Mintegral và Pangle, hai kho Maven ngoài trong `settings.gradle.kts`. Proxy của môi trường cloud trả 403 cho `dl-maven-android.mintegral.com` và `artifact.bytedance.com`, nên `scripts/check.sh` đỏ ngay ở bước tải thư viện, env-canary đỏ hai ngày liền và issue `env-broken` chặn `start-run.yml`. CI trên máy của GitHub và máy dev vẫn xanh. `docs/ops/ads-guide.md` đã nói hai tên miền phải được cho phép, nhưng bảng thiết lập ở `docs/ops/staging-and-runs.md` mục 2.1, nơi người làm theo khi tạo môi trường, chỉ có `dl.google.com`, `maven.google.com`, `*.blob.core.windows.net`. Dự án mẫu có cùng hai kho và cùng bảng.
- **Bằng chứng:** issue #363 (log `Could not GET '...mbridge_android_sdk-17.1.81.pom'. Received status code 403 from server: Forbidden`); `settings.gradle.kts` dòng 23, 26 trên nhánh chính `97b6ad8`.
- **Đề xuất sửa:** `docs/ops/staging-and-runs.md` mục 2.1 thêm hai tên miền và quy tắc thêm kho Maven mới thì thêm tên miền; mục 2.4 nói cách xử lý `Received status code 403` của Gradle trên cloud; bảng tra lỗi, dòng PB-11 (cùng mẫu `Could not GET ... Received status code 403`) nói rõ trường hợp môi trường cloud: không chạy lại, người thêm tên miền vào Allowed domains.
- **Trạng thái:** applied
- **Áp dụng:** PR #433: `docs/ops/staging-and-runs.md` mục 2.1 (hai tên miền, quy tắc thêm kho Maven mới) và mục 2.4 (403 của Gradle trên cloud); bảng tra lỗi, dòng PB-11 nói rõ trường hợp môi trường cloud. Nhận: anh Nhật, 2026-11-09 (mô tả PR #432).

### L-155. Trình chạy kịch bản emulator không chờ được nút bật, và "Do not consent" của UMP vẫn cho nạp quảng cáo

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #381, phần kịch bản và đồng ý; PR #296 của app, TS-20261101-02)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** luồng giới thiệu giữ nút "Tiếp" mờ tới 5 giây khi chờ thẻ native. Nút Compose bị tắt vẫn có `clickable="true"` trong dump UiAutomator (chỉ `enabled="false"`), nên `tap_if id=...` chạm vào nút mờ, không có tác dụng, và các bước sau lỗi. Riêng phần đồng ý: bộ đồng ý UMP coi "Do not consent" là đã trả lời, `canRequestAds()` vẫn đúng và quảng cáo không cá nhân hóa vẫn nạp (log `Consent path: GRANTED`, interstitial vẫn hiện sau `consent decline`). Spec và plan của app viết "từ chối đồng ý thì không có quảng cáo" là sai, và kịch bản viết sau `consent decline` vẫn gặp quảng cáo. Spec ads của mẫu đã chốt điều này (FB-20261025-01, FB-20261026-01; KB-13 không đổi), chỉ tài liệu kịch bản emulator chưa nói.
- **Bằng chứng:** issue #381; `scripts/device-scenario.py` trên nhánh chính `97b6ad8` không có bộ lọc `enabled`; `docs/ops/test-sessions.md` mục 5 không nói `consent decline` vẫn cho nạp quảng cáo.
- **Đề xuất sửa:** `scripts/device-scenario.py` thêm bộ lọc `enabled=true` (cùng kiểu `clickable=true`), có test với dump giả; `docs/ops/test-sessions.md` mục 5 có ví dụ chờ nút bật và ghi rằng sau `consent decline` quảng cáo không cá nhân hóa vẫn nạp.
- **Trạng thái:** applied
- **Áp dụng:** PR #434: `scripts/device-scenario.py` bộ lọc `enabled=true`; `docs/ops/test-sessions.md` mục 5 (chờ nút bật, `consent decline` vẫn cho nạp quảng cáo không cá nhân hóa). Phần `:core:ads` của cùng issue: L-163. Nhận: anh Nhật, 2026-11-09 (mô tả PR #432).

### L-156. Ghi lại ảnh chuẩn bằng lệnh của cả module đổi cả ảnh ngoài plan vì nhiễu vẽ

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #382, bài học L-098 của app; RUN-20261031-01 của app)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** `recordRoborazziDebug ... --rerun` ghi lại mọi ảnh của module. 11 ảnh ngoài plan đổi vì nhiễu vẽ (tối đa 1 mỗi kênh màu), dù `verifyRoborazziDebug` vẫn qua với ảnh cũ. Phiên phải tự khôi phục từng ảnh.
- **Bằng chứng:** issue #382, mục 1.
- **Đề xuất sửa:** `CLAUDE.md` mục Lệnh: sau khi ghi lại, chỉ giữ ảnh của plan (`git checkout --` các ảnh khác), hay ghi lại bằng bộ lọc test của lớp có ảnh mới.
- **Trạng thái:** applied
- **Áp dụng:** PR #435: `CLAUDE.md` mục Lệnh (chỉ giữ ảnh chuẩn mà plan cho ghi lại). Nhận: anh Nhật, 2026-11-09 (mô tả PR #432).

### L-157. Phiên `local` và một phiên Claude Code khác dùng chung thư mục chính, lần sửa báo cáo rơi vào nhánh khác

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #382, bài học L-099 của app; RUN-20261031-02 của app)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** một phiên Claude Code khác chuyển nhánh và commit trong thư mục chính khi phiên tự chạy `local` đang chờ `device-session`. Lần sửa báo cáo tiếp theo của phiên rơi vào nhánh khác.
- **Bằng chứng:** issue #382, mục 2.
- **Đề xuất sửa:** `docs/auto-run.md` mục 2 (phiên `local`): làm nhánh báo cáo trong worktree riêng; `docs/ops/session-capabilities.md`: không mở phiên khác trong thư mục repo khi danh sách đang `running`.
- **Trạng thái:** applied
- **Áp dụng:** PR #435: `docs/ops/session-capabilities.md`, dòng `local` (không mở phiên khác hay đổi nhánh trong thư mục repo khi danh sách `running`). Không chuyển nhánh báo cáo sang worktree riêng, vì `docs/auto-run.md` bước 9 cần thư mục chính đứng trên nhánh báo cáo. Nhận: anh Nhật, 2026-11-09 (mô tả PR #432).

### L-158. Plan chạy trước xóa file mà plan chạy sau trong cùng danh sách còn dẫn, nên task sau bị bỏ qua

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #382, bài học L-101 của app; RUN-20261101-01 của app)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** một task xóa đúng theo plan hai ảnh thiết kế; plan của task sau trong cùng danh sách còn liệt kê hai ảnh đó, nên `plan-check.py` ngay trước task báo lỗi và phiên bỏ qua task sau. `run-check.py` và rà soát danh sách không thấy, vì chúng kiểm từng plan trên trạng thái repo lúc duyệt.
- **Bằng chứng:** issue #382, mục 3.
- **Đề xuất sửa:** `scripts/run-check.py`: plan nào ghi Xóa một file ở mục 3.2 mà plan chạy sau trong danh sách còn dẫn tên file đó thì báo lỗi; `docs/CLAUDE.md`, Khi viết plan: không liệt kê file mà plan khác cùng danh sách sẽ xóa.
- **Trạng thái:** applied
- **Áp dụng:** PR #435: `scripts/run-check.py` quy tắc 9; `docs/CLAUDE.md`, Khi viết plan. Nhận: anh Nhật, 2026-11-09 (mô tả PR #432).

### L-159. `save-branch.sh` báo "CHƯA ĐẨY" khi `push-on-commit.sh` vừa đẩy đúng commit đó

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #382, bài học L-102 của app; RUN-20261101-01 của app)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** hai lệnh chạy cùng lúc cho cùng một nhánh. Nhánh trên origin đã đúng commit, nhưng `save-branch.sh` báo lỗi, phiên giữ bundle và mất công kiểm.
- **Bằng chứng:** issue #382, mục 4.
- **Đề xuất sửa:** `scripts/save-branch.sh`: trước khi báo lỗi, đọc `git ls-remote`; origin đã có đúng commit đầu nhánh thì báo đã đẩy. Hoặc `docs/auto-run.md`: dừng `push-on-commit.sh` trước khi phiên chính tự đẩy.
- **Trạng thái:** applied
- **Áp dụng:** PR #435: `scripts/save-branch.sh` đọc `git ls-remote` sau lệnh đẩy lỗi; origin đã có đúng commit thì báo đã đẩy. Nhận: anh Nhật, 2026-11-09 (mô tả PR #432).

### L-160. Feature dùng `LocalActivity` không biên dịch được sau khi lên AGP 9, vì `activity-compose` không còn trên classpath biên dịch

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #369; PR #279 của app, đồng bộ lên bộ build AGP 9.1)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** sau khi lấy bộ build AGP 9.1, ba feature dùng `androidx.activity.compose.LocalActivity` báo `Unresolved reference 'LocalActivity'`. Với AGP 8.13, thư viện này có trên classpath biên dịch qua thư viện khác. Mẫu không thấy lỗi vì `:feature:sample` không dùng `LocalActivity`; trong các module thư viện của mẫu chỉ `:core:ads` khai báo `activity-compose` (`:app` cũng khai báo).
- **Bằng chứng:** issue #369; `git grep activity.compose build-logic/ feature/` trên nhánh chính `97b6ad8` rỗng.
- **Đề xuất sửa:** plugin `template.android.feature` thêm `activity-compose`, như `:core:ads`; hoặc ghi vào `docs/ops/to-app.md`, mục Lưu ý.
- **Trạng thái:** applied (anh Nhật nhận ngày 2026-11-09, lời nhận ghi trong mô tả PR #432; AI ghi `applied` theo lời anh Nhật ngày 2026-11-10: "Làm T-096")
- **Áp dụng:** PR #447 (T-096): plugin `template.android.feature` khai báo `implementation` cho `androidx-activity-compose`, nên mọi feature của mẫu và của app dùng được `LocalActivity`; test `FeatureClasspathTest` của `:feature:sample` giữ dòng này.

### L-161. Ô native trong lưới để lại lỗ khi hết quảng cáo, không cao bằng thẻ bên cạnh, không vẽ được ở màn không trạng thái

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #379; PR #287 của app)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** app đặt ô native một cột trong lưới (`itemsWithInListAds`). Pool cạn (emulator, máy không có fill) thì ô vẫn chiếm chỗ, để lại lỗ trong lưới hay khung chờ mãi; khung không cho truyền chiều cao ô hay chiều cao thẻ native; màn không trạng thái (screenshot test, preview) không vẽ được ô ở đúng chỗ như lưới thật.
- **Bằng chứng:** issue #379; `git grep -e poolExhausted -e itemsWithFixedAds -e adCellHeight` trên nhánh chính `97b6ad8` rỗng.
- **Đề xuất sửa:** ô một cột tự bỏ khi pool cạn và quay lại khi có quảng cáo; tham số chiều cao ô và chiều cao thẻ (mặc định giữ ảnh chuẩn cũ); `itemsWithFixedAds` cho màn không trạng thái. Luật mới ghi vào `docs/ops/ads-business-rules.md`.
- **Trạng thái:** applied (anh Nhật nhận ngày 2026-11-09, lời nhận ghi trong mô tả PR #432; T-097 đã merge trong RUN-20261110-01)
- **Áp dụng:** PR #450 (T-097): ô thẻ một ô của lưới rời lưới khi pool cạn và quay lại khi pool có quảng cáo rảnh, `adCellHeight` và `cardHeight`, `itemsWithFixedAds`; `docs/ops/ads-business-rules.md` P-06, `docs/ops/ads-guide.md`.

### L-162. Feature không dựng được thẻ hộp thoại quảng cáo có thưởng trong screenshot test, và chữ của khung chỉ có tiếng Anh

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #380; PR #295 của app)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** `RewardedAdDialogCard` là `internal`, nên feature không vẽ được thẻ hộp thoại trong screenshot test. Chữ hai nút của khung ("Watch ad", "No, thanks") chỉ có tiếng Anh; app dịch ở `values-<ngôn ngữ>` của `:app` thì lint (`checkDependencies = true`) báo `MissingTranslation`/`ExtraTranslation`, trừ khi chuỗi gốc cũng đặt ở `values/` của `:app`. Thẻ hộp thoại thật cao hơn frame Figma 8 dp, vì nút chữ của Material giữ vùng chạm tối thiểu 48 dp còn frame vẽ nút 40 dp.
- **Bằng chứng:** issue #380; `core/ads/.../RewardedAction.kt` dòng 295 trên nhánh chính `97b6ad8` (`internal fun RewardedAdDialogCard`).
- **Đề xuất sửa:** `RewardedAdDialogCard` công khai; `docs/ops/ads-guide.md` có cách dịch chữ của khung ở `:app`; hướng dẫn thiết kế ghi nút chữ của hộp thoại cao 48 dp.
- **Trạng thái:** applied (anh Nhật nhận ngày 2026-11-09, lời nhận ghi trong mô tả PR #432; T-098 đã merge trong RUN-20261110-01)
- **Áp dụng:** PR #449 (T-098): `RewardedAdDialogCard` công khai, `docs/ops/ads-guide.md` mục 5 bước 4 ý "Rewarded" (cách dịch chuỗi `ads_*` ở `:app`), `docs/ops/design-workflow.md` mục 2 (nút Material chiếm 48 dp).

### L-163. Feature không biết thẻ native của một bước có được phép không, và không khai báo được vị trí chỉ hiện ở lần mở app đầu tiên

- **Ngày, nguồn:** 2026-11-09, camera-pose (issue #381, phần `:core:ads`; PR #296 của app)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** luồng giới thiệu cần biết thẻ native của bước có được phép không (cổng đồng ý, công tắc chính, gói bỏ quảng cáo, khóa vị trí) để quyết có giữ nút chờ hay không; khung chỉ biết điều này bên trong `NativeStepAd`. Vị trí chỉ hiện ở lần mở app đầu tiên chưa khai báo được.
- **Bằng chứng:** issue #381; `git grep -e rememberNativeStepAdAllowed -e firstOpenOnly` trên nhánh chính `97b6ad8` rỗng.
- **Đề xuất sửa:** `rememberNativeStepAdAllowed(placement)` dùng đúng cổng của `NativeStepAd`; khai báo vị trí có `firstOpenOnly`. Luật mới ghi vào `docs/ops/ads-business-rules.md`.
- **Trạng thái:** applied (anh Nhật nhận ngày 2026-11-09, lời nhận ghi trong mô tả PR #432; T-099 đã merge trong RUN-20261110-01)
- **Áp dụng:** PR #451 (T-099): `rememberNativeStepAdAllowed(placement)` dùng đúng cổng của `NativeStepAd`; khai báo vị trí có `firstOpenOnly`; `docs/ops/ads-business-rules.md` MC-06, A-01, OB-03, OB-04; `docs/ops/ads-guide.md`.

### L-164. `merge-if-green.sh` từ chối PR vì một lần chạy `pr-check` bị hủy, dù lần chạy sau trên cùng commit đang chạy

- **Ngày, nguồn:** 2026-11-09, merge PR #432 (phiên có người theo dõi)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** commit `714ba49` (gộp nhánh chính vào nhánh của #432, đẩy 09:57:22 UTC) không có lần chạy `pr-check` nào trong 47 phút, dù PR không xung đột (`mergeable` `CLEAN`, nên không phải mã 5 của `wait-run.sh`); chưa rõ nguyên nhân. Đẩy commit rỗng `e884158` lúc 10:44:22, sau khoảng 1,5 phút chưa thấy lần chạy thì đóng rồi mở lại PR (10:45:48, 10:45:50). Commit đó nhận hai lần chạy, 10:45:54 và 10:47:00; có lẽ một từ `reopened`, một từ sự kiện `synchronize` của commit rỗng đến trễ (`gh run view` chỉ ghi `pull_request`). `concurrency` của `pr-check` (`cancel-in-progress`) hủy lần đầu. `merge-if-green.sh` gom mọi kiểm tra `completed` có kết quả `cancelled` trên commit, không xét lần mới nhất, rồi từ chối ngay (`TỪ CHỐI: có kiểm tra không qua: build-and-test.`), kể cả với `--update`, trong khi lần cùng tên sau đó đang chạy. `wait-run.sh` thì lấy lần chạy mới nhất của commit, nên hai script hiểu khác nhau. Phải đẩy thêm commit rỗng `39d5d13` để có đúng một lần chạy rồi mới merge được.
- **Bằng chứng:** lần chạy 42603493673 (`cancelled`) và 42603688401 cùng trên `e884158`; check-run 129113412370 `cancelled` và 129114195700 `in_progress` lúc script từ chối (khoảng 10:47 tới 10:48), lần sau bị hủy khi đẩy `39d5d13`; lần chạy 42603898187 xanh trên `39d5d13`.
- **Đề xuất sửa:** `scripts/merge-if-green.sh`: khi xét kiểm tra không qua, chỉ lấy lần chạy mới nhất của mỗi kiểm tra (tên cùng ứng dụng hay workflow, để hai workflow có job trùng tên không che nhau) trên commit; một lần `cancelled` cũ hơn lần cùng tên sau nó không chặn, còn lần mới nhất `cancelled` vẫn từ chối. Chọn lần mới nhất theo `started_at`, lần chưa bắt đầu (`started_at` rỗng) tính là mới nhất. Script là file được bảo vệ: plan rủi ro cao, duyệt chéo. Trong lúc chờ, `docs/auto-run.md` bước 8: `wait-run.sh --pr` hết giờ (mã 2) mà PR không có lần chạy `pr-check` nào, không phải mã 5 hay 6, thì đẩy một commit rỗng rồi chờ lại bằng `wait-run.sh`, không đóng mở lại PR. Dòng bảng tra lỗi (nếu thêm) ghi rõ phạm vi "PR không có lần chạy `pr-check`", để không đọc nhầm là trái PB-01 (job `ui-test` của `main-guard`).
- **Trạng thái:** applied (AI ghi theo lời anh Nhật ngày 2026-11-09: "Nhận L-164, tạo ticket và viết plan.")
- **Áp dụng:** PR #439 (T-100): `scripts/merge-if-green.sh` bỏ qua một kiểm tra `cancelled` khi trên cùng commit có lần cùng tên, cùng ứng dụng bắt đầu sau nó hay chưa bắt đầu; lần mới nhất vẫn qua `check_one`, kết quả đỏ khác vẫn từ chối; `check_one` coi lần chưa bắt đầu là mới nhất. `docs/auto-run.md` bước 8 và skill `merge-pr`: PR không có lần chạy `pr-check` thì đẩy commit rỗng, không đóng mở lại PR. Chạy lại job đỏ trong cùng lần chạy workflow đã được GitHub che (`filter=latest`), không cần sửa.

### L-165. Plan ghi bài học, nhật ký hay trạng thái ticket vào PR của task, trái quy trình phiên tự chạy

- **Ngày, nguồn:** 2026-11-10, phiên tự chạy RUN-20261110-01
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** mục 3.2 của cả ba plan trong phiên ghi `docs/lessons.md` (bài học chuyển `applied`), có plan ghi cả file plan và ticket, kèm chữ "ghi trong PR của task"; `docs/auto-run.md` bước 7 nói PR của task không chứa nhật ký plan, trạng thái plan, ticket hay báo cáo phiên, và bài học đi qua PR báo cáo. Rà soát trước khi duyệt mới thấy chỗ lệch và dev phải thêm ghi chú cho phiên; phiên ghi thành lệch so với plan ở cả ba task. `scripts/plan-check.py` không báo gì.
- **Bằng chứng:** plan T-098 mục 3.2 dòng `docs/lessons.md` ("Ghi trong PR của task, như T-100"); plan T-097 mục 3.2 có `docs/lessons.md`, plan và ticket; plan T-099 mục 3.2 không có `docs/lessons.md` nên rà soát xếp "nên sửa"; ghi chú "Chỗ ghi bài học `applied` khác nhau giữa hai plan" ở mục Kiểm tra trước khi duyệt của `docs/runs/RUN-20261110-01.md`.
- **Đề xuất sửa:** mẫu plan (`docs/templates/plan.md`, mục 3.2) ghi một câu: bài học `applied`, nhật ký, trạng thái plan và ticket không vào mục 3.2, vì phiên ghi chúng qua PR báo cáo (`auto-run.md` bước 7, bước 10); `scripts/plan-check.py` báo chú ý khi mục 3.2 của plan chạy trong phiên tự chạy (`lane` trống) có `docs/lessons.md`, chính file plan hay ticket.
- **Trạng thái:** applied (anh Nhật nhận ngày 2026-11-10: "Nhận L-165, làm bằng /lesson"; AI ghi `applied` sau khi PR #453 merge)
- **Áp dụng:** PR #453: mẫu plan (mục 3.2) và `docs/CLAUDE.md` (Khi viết plan) nói plan cho phiên tự chạy không ghi `docs/lessons.md`, chính file plan hay ticket vào mục 3.2; `docs/auto-run.md` bước 7 và mục 4 ghi bài học `applied` qua PR báo cáo; `scripts/plan-check.py` quy tắc 14 báo chú ý cho plan `draft`, `approved` của phiên tự chạy (bỏ qua `auto_run: false`, `lane: quick`).
- **Kiểm chứng:** RUN-20261111-01: mục 3.2 của plan T-101 và T-102 không có `docs/lessons.md`, plan hay ticket (`plan-check.py` qua, không chú ý); PR #462, #463 chỉ có code, test và tài liệu `docs/ops/`; L-166, L-167 chuyển `applied` qua PR báo cáo. Có hiệu quả.

### L-166. Luồng nhiều bước không hỏi được pool `native_step` đã có quảng cáo cho bước kế tiếp chưa

- **Ngày, nguồn:** 2026-11-11, camera-pose (issue #444; PR #312 của app)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** luồng giới thiệu có thẻ `native_step` ở mọi bước; pool nạp bù lần lượt và chỉ sau khi rời bước đã ghi lượt hiển thị, nên người dùng bấm "Tiếp" nhanh thì bước sau thường chưa có thẻ. App muốn giữ nút "Tiếp" có giới hạn cho tới khi pool có quảng cáo cho bước kế tiếp. Khung chỉ báo thẻ đang hiện có quảng cáo không (`onAdAvailabilityChange`); `hasFreeAd` (có từ T-097) chưa đủ, vì quảng cáo rảnh có thể là cái mà thẻ của chính bước hiện tại sắp lấy (vòng lấy 500 ms, P-06), nên nút mở sớm sai đúng lúc người dùng bấm nhanh. Rà soát độc lập của app bắt được lỗi này ở bản plan đầu.
- **Bằng chứng:** issue #444; `git grep -e claimableAdCount -e nextStepAdReady -e NextAdReady` trên nhánh chính `e078e7a` rỗng; `NativeAdPool.hasFreeAd` chỉ đọc `free.isNotEmpty()`.
- **Đề xuất sửa:** `:core:ads` có cách chỉ đọc (không nạp, không hủy) để biết pool `native_step` cấp được ngay bao nhiêu quảng cáo, và một hàm công khai cho biết bước kế tiếp đã có quảng cáo: chừa một quảng cáo cho thẻ hiện tại khi thẻ đó chưa có. Luật mới ghi vào `docs/ops/ads-business-rules.md`. Ticket T-101.
- **Trạng thái:** applied (AI ghi theo lời anh Nhật ngày 2026-11-11: "Xử lý các issue theo đề xuất của AI.", trả lời đề xuất nhận #444 và #445 phần (a); T-101 đã merge trong RUN-20261111-01)
- **Áp dụng:** PR #462 (T-101): `AdsController.poolClaimableAdCount(placement)`, composable `rememberNativeStepNextAdReady(placement, currentStepHasAd)` đọc lại mỗi 200 ms theo cổng của thẻ bước; `docs/ops/ads-business-rules.md` OB-05 và dòng hằng số mục 11; `docs/ops/ads-guide.md` mục 3, mục 4.

### L-167. Lượt native combo mở khi không có `FullScreenAdHost` nào đang vẽ thì không bao giờ đóng

- **Ngày, nguồn:** 2026-11-11, camera-pose (issue #445 phần (a); PR #313 của app, phiên thử TS-20261102-01 của app)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** ở app, khóa `is_show_native_after_inter` bật trên Firebase staging trong khi vỏ app chưa đặt `FullScreenAdHost()`. Sau interstitial, khung vẫn mở lượt combo: không có gì được vẽ, lượt không đóng, chặn quảng cáo khi quay lại app bị giữ và việc chạy sau interstitial (điều hướng) không chạy. Log của app: `Native combo opened (inter gone: true)` rồi không còn gì. Ở dự án mẫu, `NativeFullScreenTurns.afterInterstitial` mở lượt mà không kiểm có host đang vẽ; app mẫu có host ở `MainActivity` nên không thấy lỗi, app quên host (hay bỏ host khi đổi vỏ app) thì treo khi khóa bật. Lượt treo giữ cả chặn quảng cáo khi quay lại app lẫn cờ đang hiện quảng cáo toàn màn hình (F-01), nên mọi quảng cáo toàn màn hình sau đó bị coi là bận tới trần của F-02. Lượt chỉ treo khi đã có quảng cáo (hay quảng cáo về giữa lúc chờ): nạp lỗi hay cổng đồng ý đóng thì hết đếm ngược lượt vẫn tự đóng (K-04). Phần (b) của issue (công tắc cho `resume_inter` nối combo) đã có ở mẫu: luật từ 2026-11-06 (A-12, spec `ads` KB-14, KB-16), code từ PR #402 (T-089, 2026-11-07): interstitial lúc quay lại app và lúc mở app không nối combo, nên không cần làm thêm.
- **Bằng chứng:** issue #445; `core/ads/.../NativeFullScreenTurns.kt` hàm `afterInterstitial` (nhánh chính `e078e7a`): sau `port.comboEnabled()` và `awaitInterGone` là `open(current)`, không có điều kiện về host; `FullScreenAdHost` không báo gì cho khung. Phần (b): `ResumeAdTurns.kt` gọi `showInterstitial(..., combo = false)` cho `resume_inter`, inter lúc mở app trong `AdsController.kt` cũng `combo = false`.
- **Đề xuất sửa:** khung không mở lượt combo (hay tự đóng lượt) khi không có `FullScreenAdHost` nào đang vẽ, để thiếu host chỉ làm mất combo, không treo luồng và không giữ chặn quảng cáo khi quay lại app; có log cho người phân tích. Plan xét cùng cách cho native toàn màn hình độc lập đi qua host. Ticket T-102.
- **Trạng thái:** applied (AI ghi theo lời anh Nhật ngày 2026-11-11: "Xử lý các issue theo đề xuất của AI.", trả lời đề xuất nhận #444 và #445 phần (a); T-102 đã merge trong RUN-20261111-01)
- **Áp dụng:** PR #463 (T-102): `AdsController.attachFullScreenHost()` đếm host đang gắn; lượt combo chờ host một lúc ngắn rồi bỏ lượt (nhả chặn, hạ cờ, chạy hàm hoàn tất một lần), lượt đang mở tự đóng 2 giây sau khi host rời khi app ở trước; native toàn màn hình độc lập kiểm host trước khi lấy quảng cáo; `docs/ops/ads-business-rules.md` K-01, K-02, K-09, F-08, HD-05, mục 8.2, mục 11; `docs/ops/ads-guide.md` mục 5, mục 9.

### L-168. `wait-run.sh --sha` với mã gõ sai chờ hết 40 phút, và thông báo in hai mã giống nhau

- **Ngày, nguồn:** 2026-11-11, RUN-20261111-01 (T-101, PR #462)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** phiên chờ CI bằng `scripts/wait-run.sh --pr 462 --sha bcdc328897`, trong khi commit đầu thật là `bcdc328e9d...` (phiên gõ sai phần sau 7 ký tự đầu). Script chờ đủ 40 phút rồi in "PR #462 chưa nhận commit bcdc328 (commit đầu đang là bcdc328)": hai mã in ra giống hệt nhau vì chỉ in 7 ký tự, nên đọc thông báo không thấy ngay lỗi nằm ở đâu. `pr-check` đã xanh lúc 05:57, phiên chỉ đọc được lúc 06:27; chờ dư 30 phút.
- **Bằng chứng:** dòng thời gian của RUN-20261111-01; lần chạy 42967933614 (`created_at` 05:46, `updated_at` 05:57); `scripts/wait-run.sh` so `--sha` với `head.sha` của PR theo cả chuỗi, thông báo dùng `${sha:0:7}`.
- **Đề xuất sửa:** `scripts/wait-run.sh`: khi `--sha` không phải tiền tố của `head.sha` mà 7 ký tự đầu trùng, hay khi `--sha` không có trong lịch sử của nhánh PR (API `commits/<sha>` trả 404 hay 422), dừng sớm với mã lỗi riêng và in cả hai mã đầy đủ. `docs/auto-run.md` bước 8 giữ cách viết `--sha "$(git rev-parse HEAD)"`, nhắc không gõ tay mã commit.
- **Trạng thái:** applied (AI ghi theo lời anh Nhật ngày 2026-11-11: "Đồng ý quyết định T-102, đóng #444 #445, nhận L-168, merge #461"; PR #465 merge theo lời "merge #465")
- **Áp dụng:** PR #465: `scripts/wait-run.sh` dừng ngay với mã 3 khi `--sha` trùng 7 ký tự đầu với commit đầu của PR mà không phải tiền tố của nó, hay khi GitHub vẫn trả "No commit found" sau `WAIT_RUN_UNKNOWN_SHA_SECONDS` (mặc định 90 giây); dòng hết giờ in đủ hai mã; `docs/auto-run.md` bước 8 và `.claude/skills/merge-pr/SKILL.md` ghi cách xử lý mã 3.

### L-169. Container khởi động lại giữa lúc phiên con làm bước 3 đến 5: gửi tin tiếp tục cho chính phiên con giữ được ngữ cảnh

- **Ngày, nguồn:** 2026-11-11, RUN-20261111-01 (T-102)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** sau khi phiên con của T-102 commit test (`e0d6ad8`, 06:37 UTC) và đang sửa hai file nguồn, container khởi động lại; phiên con và lệnh `push-on-commit.sh` nền dừng. Phiên chính đẩy commit test, chạy lại `mark T-102`, rồi gửi tin cho chính phiên con đó (công cụ cho phép tiếp tục từ transcript đã lưu) kèm trạng thái worktree. Phiên con làm tiếp từ file chưa commit, không chạy lại phần đỏ của bước 3 vì đã ghi nhận trước khi dừng, xong bước 4, 5 trong 17 phút. `docs/auto-run.md` (mục Giao bước 3 đến 5 cho phiên con, ý "Phiên con kết thúc mà không có báo cáo") chỉ nêu hai cách: phiên chính tự làm tiếp, hay giao một phiên con mới; không nêu cách tiếp tục chính phiên con cũ, nên phải đoán.
- **Bằng chứng:** dòng thời gian của RUN-20261111-01 (06:37, 06:54); nhật ký plan T-102; token T-102 0,9 lần ước tính.
- **Đề xuất sửa:** `docs/auto-run.md`, ý "Phiên con kết thúc mà không có báo cáo": thêm cách thứ ba, ưu tiên khi công cụ cho phép tiếp tục phiên con từ transcript (sau khi container khởi động lại): gửi tin tiếp tục cho chính phiên con kèm `git status`, commit cuối và việc đã đẩy; chỉ giao phiên con mới khi tiếp tục không được. Nhắc chạy lại `push-on-commit.sh` vì lệnh nền mất cùng container.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ở retro ngày 2026-11-16: "Nhận"; PR #517 merge theo lời "merge #517")
- **Áp dụng:** PR #517: `auto-run.md`, ý phiên con kết thúc mà không có báo cáo, ưu tiên gửi tin tiếp tục cho chính phiên con khi công cụ cho phép; container khởi động lại thì chạy lại `push-on-commit.sh`.

### L-170. Test của `:core:ads` khẳng định không vị trí nào khai `firstOpenOnly`, nên đỏ ở app có vị trí khai hợp lệ

- **Ngày, nguồn:** 2026-11-11, camera-pose (issue #467; PR VGL-Studio/camera-pose#316, commit `82178b34`)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** `AdsSettingsTest.placementEnabled_firstOpenOnly_saysSo` duyệt mọi `AdPlacement` không `appWide` và khẳng định không vị trí nào mang ghi chú "First open since install only.", với chú thích "No placement of the template declares it". `docs/ops/ads-guide.md` hướng dẫn app khai `firstOpenOnly = true` cho thẻ của luồng giới thiệu, nên app làm đúng hướng dẫn thì test của mẫu đỏ ngay sau đợt đồng bộ dù code đúng. camera-pose gặp ở đợt đồng bộ 6 (`AssertionError: NATIVE_ONBOARDING`) và phải sửa test của mẫu ngay trong PR đồng bộ.
- **Bằng chứng:** issue #467; `core/ads/src/test/.../AdsSettingsTest.kt` trên nhánh chính `e16632e`, dòng 243 đến 246.
- **Đề xuất sửa:** câu khẳng định cuối so hai chiều: ghi chú có mặt đúng khi `declaration.firstOpenOnly` bật. Ở mẫu vẫn khẳng định điều cũ; ở app có vị trí khai, test kiểm thêm chính vị trí đó mang ghi chú.
- **Trạng thái:** applied (anh Nhật nhận issue #467 ngày 2026-11-11; PR #468 merge theo lời "merge #468")
- **Áp dụng:** PR #468: `AdsSettingsTest.placementEnabled_firstOpenOnly_saysSo` so hai chiều, ghi chú có mặt đúng khi `declaration.firstOpenOnly` bật.

### L-171. Test `release.sh` của `scripts/tests/run.sh` mặc định repo có SDK AppsFlyer, nên đỏ ở app chưa bật AppsFlyer

- **Ngày, nguồn:** 2026-11-12, camera-pose (issue #470; PR VGL-Studio/camera-pose#318, T-075)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `scripts/release.sh` chỉ đòi `appsFlyerDevKey` khi một file `*.gradle.kts` khai báo SDK AppsFlyer, nhưng khối test `release.sh` của `scripts/tests/run.sh` luôn đi nhánh có SDK. Ở app không có SDK, hai câu "release.sh refuses: ... AppsFlyer dev key" đỏ (`release.sh` đúng khi không đòi khóa), hợp đồng "build đọc mọi thuộc tính release.sh truyền" đỏ khi build của app không đọc khóa, và dòng đọc thuộc tính bắt buộc gắn `ADR-0027` không tìm thấy gì làm `run.sh` dừng trước phần `--check-only`. Mẫu có SDK nên không thấy.
- **Bằng chứng:** issue #470; `scripts/tests/run.sh` trên nhánh chính `698c5b3`, khối test `release.sh`.
- **Đề xuất sửa:** khối test rẽ theo SDK bằng đúng biểu thức của `release.sh` (biến `repo_has_appsflyer`): có SDK thì giữ như cũ; không có thì bản sao các file build của repo qua bước kiểm thư mục mà không cần khóa, hai câu từ chối khóa chạy trên bản sao đó thêm một module khai `libs.appsflyer`, hợp đồng bỏ `appsFlyerDevKey` và số thuộc tính bắt buộc là 3.
- **Trạng thái:** applied (AI ghi theo lời anh Nhật ngày 2026-11-12: "Nhận #470 và #471, làm hai PR"; PR #474 merge theo lời "merge #473 và #474")
- **Áp dụng:** PR #474: khối test `release.sh` của `scripts/tests/run.sh` rẽ theo SDK AppsFlyer bằng biến `repo_has_appsflyer`, đọc như `release.sh`; không SDK thì bản sao các file build qua bước kiểm thư mục không cần khóa, hai câu từ chối khóa chạy trên bản sao có thêm module khai `libs.appsflyer`, hợp đồng bỏ `appsFlyerDevKey`, số thuộc tính bắt buộc là 3.

### L-172. Kịch bản emulator chờ thẳng màn đích sau điểm hiện quảng cáo toàn màn hình, và nút đóng của quảng cáo không có `resource-id`

- **Ngày, nguồn:** 2026-11-12, camera-pose (issue #471; PR VGL-Studio/camera-pose#305, commit `b761c166`)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** ở app, ba kịch bản emulator chờ thẳng màn đích sau khi bấm một nút có interstitial; interstitial phủ lên nên kịch bản đỏ ở bước chờ màn đích, trong cả `device-session` và `ui-test`. Khi viết lại để đóng quảng cáo, người viết thử chọn nút đóng bằng `id=` mà không được: quảng cáo thử của AdMob vẽ nút đóng trong `WebView`, node chỉ có chữ `Close`. `docs/ops/test-sessions.md` mục 5 đã nói kịch bản sau `consent decline` vẫn gặp quảng cáo, nhưng chưa nói viết bước chờ thế nào.
- **Bằng chứng:** issue #471; phản hồi FB-20261031-01 của app; ba kịch bản viết lại qua ở `device-session` cuối phiên RUN-20261109-01 của app.
- **Đề xuất sửa:** `docs/ops/test-sessions.md` mục 5, một ý mới sau ý "Từ chối đồng ý không tắt quảng cáo": bước ngay sau một điểm có thể hiện quảng cáo toàn màn hình chờ nút đóng hoặc màn đích, chạm nút đóng nếu thấy, rồi chờ lại màn đích. Interstitial thử của AdMob: `text="Close"`, không có `resource-id`. Native toàn màn hình của `:core:ads` (cả combo sau interstitial mà staging bật sẵn): `str=ads_close_full_screen`, chỉ hiện sau đếm ngược `time_close_native`; sau nút có interstitial thì cặp interstitial rồi cặp native. App open thử: chọn cả `text=` lẫn `desc=` của "Continue to app", như kịch bản có sẵn của mẫu.
- **Trạng thái:** applied (AI ghi theo lời anh Nhật ngày 2026-11-12: "Nhận #470 và #471, làm hai PR"; PR #473 merge theo lời "merge #473 và #474")
- **Áp dụng:** PR #473: `docs/ops/test-sessions.md` mục 5, đoạn "Quảng cáo toàn màn hình": chờ nút đóng hoặc màn đích, chạm nút đóng nếu thấy, rồi chờ lại màn đích; interstitial `text="Close"`, native toàn màn hình và native sau interstitial `str=ads_close_full_screen` (cặp interstitial rồi cặp native), app open chọn cả `text=` lẫn `desc=`.

### L-173. Lệnh riêng `merge-if-green.sh` của phiên chính vẫn bị bộ phân loại quyền từ chối ("Merge Without Review")

- **Ngày, nguồn:** 2026-11-13, RUN-20261113-02 (T-103, PR #489)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** PR #489 có `pr-check` xanh. Phiên chính gọi `scripts/merge-if-green.sh 489` thành một lệnh riêng như L-146 đã sửa (`auto-run.md` bước 9), nhưng bộ phân loại quyền của auto mode vẫn từ chối, lần này nêu lý do "[Merge Without Review]". Rà soát độc lập (bước 6) và CI đã xong, nhưng bộ phân loại không thấy được điều đó. Phiên làm đúng bước 9: không gọi lại, dừng task với plan và ticket giữ `approved`, để người merge; không có task merge nên không chạy `device-session`, `staging`, và PR báo cáo cũng để người merge. Kiểm chứng của L-146 (RUN-20261107-01, bốn lần merge được) cho thấy việc chặn không đều giữa các phiên.
- **Bằng chứng:** dòng thời gian của RUN-20261113-02, 18:29; PR #489; nhật ký plan T-103.
- **Đề xuất sửa:** cấu hình quyền của routine (hay `.claude/settings.json` của repo, qua PR có người duyệt) cho phép đúng lệnh `scripts/merge-if-green.sh <số>` trong phiên tự chạy, vì script là cổng chất lượng đã duyệt (ADR-0010); hoặc ghi rõ trong lời giao của routine rằng merge bằng `merge-if-green.sh` sau rà soát độc lập là việc được yêu cầu. Nếu không đổi được, `docs/auto-run.md` mục 1 nên nói trước: phiên có thể dừng ở bước 9 và người cần merge sáng hôm sau.
- **Trạng thái:** applied (accepted, anh Nhật, 2026-11-14, trong phiên: "Duyệt L-173 theo A, B, D"; PR #494, #495 đã merge; AI ghi ngày 2026-11-20 theo lời anh Nhật "Xử lý toàn bộ để sẵn sàng cho tôi đồng bộ sang các app")
- **Áp dụng:** A, PR #495: quy tắc cho phép `Bash(scripts/merge-if-green.sh:*)` trong `.claude/settings.json` (anh Nhật tự tạo, vì bộ phân loại quyền chặn AI ghi file này). B, PR #494: câu Merge trong prompt routine (`docs/ops/staging-and-runs.md`). D, PR #494: `docs/auto-run.md` mục 1 và bước 9. Việc ngoài repo: dev chép prompt mới vào routine trên claude.ai (AI không kiểm được). Bằng chứng sau khi áp dụng: RUN-20261117-01 merge được T-109 (PR #538) bằng `merge-if-green.sh`; chuyển sang `verified` là việc của người.

### L-174. `failure-kind.sh --playbook` xếp nhầm lỗi tải thư viện thành PB-02 vì log có dòng test script chứa `HẠ TẦNG:`

- **Ngày, nguồn:** 2026-11-15, RUN-20261115-01 (T-072, PR #508)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `pr-check` của PR #508 đỏ ở `build-and-test` vì Maven Central trả 429 khi Gradle tải `robolectric-4.17.pom` (đúng PB-09, `lich-thu-lai`). `gh run view --log-failed` lấy cả bước "Cổng chất lượng", gồm phần `scripts/tests/run.sh` đã qua; một dòng `ok - find-breaking-commit --check ui-test: the PB-02 prefix HẠ TẦNG: is not infrastructure of the emulator` khớp mẫu `HẠ TẦNG:` của PB-02, nên script in PB-02 ("GitHub không cấp máy", loại `cho`). Làm theo dòng đó thì phiên sẽ kết thúc theo mục 4, dòng "GitHub không chạy job", dù job đã chạy và chỉ cần chạy lại. Phiên đọc phần cuối log, thấy 429, chạy lại job đỏ một lần: xanh.
- **Bằng chứng:** lần chạy 43750665108 (lần đầu), dòng 30 và phần cuối của log `--log-failed`; dòng thời gian của RUN-20261115-01, 19:15.
- **Đề xuất sửa:** `scripts/failure-kind.sh` bỏ qua dòng kết quả test của script (`ok   - ...`, `not ok - ...` của `scripts/tests/run.sh`) trước khi so mẫu, hoặc so mẫu theo thứ tự ưu tiên lỗi thật (PB-09 trước PB-02) khi job có bước đã chạy; thêm tệp log thật vào `scripts/tests/playbook/` làm test (log có cả dòng `ok - ... HẠ TẦNG: ...` và dòng 429 phải ra PB-09).
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ở retro ngày 2026-11-16: "Nhận"; PR #517 merge theo lời "merge #517")
- **Áp dụng:** PR #517: `failure-kind.sh --playbook` bỏ dòng kết quả test của `scripts/tests/run.sh` trước khi so mẫu; tệp log thật `scripts/tests/playbook/PB-09-script-tests.log` và test trong `run.sh`.

### L-175. Robolectric thỉnh thoảng ném `looperControlService is null` khi dọn sandbox sau một test của `:core:ads`

- **Ngày, nguồn:** 2026-11-15, RUN-20261115-01 (T-106)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `scripts/check.sh` lần đầu của T-106 đỏ ở `AdsControllerMaxInterstitialTest.maxHidden_recordsIntervalMarkFirst_thenFinishes` với `NullPointerException: ... this.looperControlService is null` trong `ShadowPausedLooper.resetLooperToInitialState`, lúc Robolectric dọn sandbox sau khi thân test đã chạy xong. Chạy lại lớp 3 lần, module 2 lần và `check.sh` đều xanh. Rà soát độc lập đọc bytecode của `ShadowPausedLooper` (Robolectric 4.17): hàm dựng thêm Looper vào tập tĩnh `loopingLoopers` trước khi gán `looperControlService`, nên một luồng nền (ở đây luồng `AdWorker` của SDK GMS thật) dựng Looper đúng lúc dọn thì có NPE. Plan có điều kiện dừng "một test của `AdsControllerMaxInterstitialTest` đỏ"; phiên phải tự phân định đây là chập chờn, không có dòng bảng tra lỗi nào.
- **Bằng chứng:** báo cáo phiên con và rà soát độc lập của T-106, nhật ký plan T-106; `failure-kind.sh --playbook` không khớp dòng nào.
- **Đề xuất sửa:** thêm một dòng bảng tra lỗi (`docs/ops/failure-playbook.md`) cho mẫu `looperControlService is null` kèm `resetLooperToInitialState`, loại `chay-lai` (chạy lại một lần, không tính vào 3 lần sửa, không coi là test đỏ của điều kiện dừng), với tệp log thật trong `scripts/tests/playbook/`; gặp lại nhiều lần thì xét tắt luồng nền của SDK GMS thật trong test `AdsController` (bản giả `AdLoader`).
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ở retro ngày 2026-11-16: "Nhận"; PR #517 merge theo lời "merge #517")
- **Áp dụng:** PR #517: PB-22 trong `failure-playbook.md` (loại `chay-lai`, tệp log dựng `PB-22.log`); `auto-run.md` bước 8, ý 2: lỗi `chay-lai` qua khi chạy lại chưa phải test đỏ của điều kiện dừng.

### L-176. Phiên con chèn test mới giữa KDoc và lớp hay hàm mà KDoc mô tả

- **Ngày, nguồn:** 2026-11-15, RUN-20261115-01 (T-106, T-072)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** hai lần trong phiên, test mới được chèn ngay dưới KDoc của phần tử đứng cuối file test (KDoc của `FakeRewardedPort` trong `RewardedTurnsTest.kt` ở T-106; KDoc của `threeNetworks()` trong `MaxAdInfoTest.kt` ở T-072, do phiên chính khi sửa theo rà soát). KDoc gắn sai vào test mới, phần tử gốc mất mô tả. ktlint không bắt lỗi này; mỗi lần tốn một điểm nên sửa và một vòng rà soát lại (lần ở T-072 dùng hết vòng rà soát lại thứ 2).
- **Bằng chứng:** rà soát độc lập vòng 1 của T-106 (nên sửa 1), vòng 2 của T-072; commit `8aa93b3`, `fd7b2d2`.
- **Đề xuất sửa:** lời giao việc chung cho phiên con (`docs/auto-run.md`, mục Giao bước 3 đến 5) thêm một vế: thêm test vào file có sẵn thì chèn trước khối chú thích của phần tử đứng sau, không giữa KDoc và phần tử đó; hoặc một kiểm tra nhỏ trong `scripts/check.sh` báo KDoc đứng ngay trên `@Test` mà phần tử sau đó cách một khối khác.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ở retro ngày 2026-11-16: "Nhận"; cách sửa lời giao việc ở `auto-run.md`, không thêm kiểm tra vào `check.sh`; PR #517 merge theo lời "merge #517")
- **Áp dụng:** PR #517: lời giao việc chung cho phiên con (`auto-run.md`, mục Giao bước 3 đến 5) thêm vế đặt test trước KDoc của phần tử đứng sau.

### L-177. Khung không cho một thanh đáy native tắt riêng lớp thu gọn nổi

- **Ngày, nguồn:** 2026-11-15, camera-pose (issue #498; PR VGL-Studio/camera-pose#346, vị trí `review_bottom`)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** mọi thanh đáy native nhỏ (`BottomAdBarScaffold`) có lớp native thu gọn nổi khi `is_show_native_collap` bật (D-01). Màn xem lại ảnh vừa chụp của camera-pose không được che ảnh và hàng nút, nên chỉ được có khe đáy. Tắt `is_show_native_collap` thì tắt cho cả app, nên app thêm thuộc tính khai báo `collapsibleLayer` vào `:core:ads` của mình và giữ nó qua mỗi đợt đồng bộ.
- **Bằng chứng:** issue #498; PR VGL-Studio/camera-pose#346 (commit `4c2a437`); đoạn giữ phần riêng trong `docs/template-sync.txt` của camera-pose.
- **Đề xuất sửa:** `AdPlacement` nhận `collapsibleLayer: Boolean = true`, chỉ chuyển vào `AdPlacementDeclaration` (kiểm khai báo: chỉ thanh đáy native nhỏ không có `nativeEvery` được tắt); `layerFormats` bỏ `NATIVE_COLLAPSIBLE` khi tắt; `bottomAdBarLayers` và `rememberBottomAdBarLayers` nhận tham số không có giá trị mặc định; D-01, MC-08 của `ads-business-rules.md`, mục 5 của `ads-guide.md` và ghi chú của `ads-plan.py` nói thuộc tính này.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-16: "Nhận cả ba" cho #498, #497, #479; PR #521 merge theo lời anh Nhật "merge 520 và 521")
- **Áp dụng:** PR #521: thuộc tính `collapsibleLayer` của `AdPlacement` (`AdPlacement.kt`, `AdUnitIds.kt`, `BottomAdBar.kt`), D-01 và MC-08 của `ads-business-rules.md`, mục 5 của `ads-guide.md`, ghi chú của `ads-plan.py`.

### L-178. Lần đo tạm của plan lấy trên bố cục có phần tử đè nhau; `didOverflowWidth` không phát hiện chữ bị cắt

- **Ngày, nguồn:** 2026-11-15, camera-pose (issue #497; PR VGL-Studio/camera-pose#348, #349; bài học L-104, L-105 của app)
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** một plan sửa màn hình đo tạm vị trí thông báo lỗi ở màn ngang và chỉ ghi chiều cao; lúc đo, nút hành động của Snackbar một hàng vẽ đè lên đầu chữ, nên test viết trước khóa luôn số sai và phiên tự chạy phải dừng task khi code vẽ đúng. Plan khác kiểm nhãn không tràn bằng `TextLayoutResult.didOverflowWidth`: cờ bật cả trên code ở nhánh chính khi chữ vẫn hiện đủ, vì node co theo bề rộng chữ còn đoạn văn dựng theo cả bề rộng ràng buộc (Compose 1.9.1); phiên con phải đổi cách kiểm sau commit test.
- **Bằng chứng:** issue #497; PR VGL-Studio/camera-pose#349 (sửa quy tắc).
- **Đề xuất sửa:** `docs/CLAUDE.md`, mục Khi viết plan: lần đo tạm ghi cả vị trí tương đối của các phần tử cạnh nhau và mở ảnh lần đo vẽ ra. `CLAUDE.md`, bước 10: kiểm chữ không bị cắt bằng `getLineRight` so với bề rộng node, hay số dòng và `isLineEllipsized`; không dùng `didOverflowWidth`.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-16: "Nhận cả ba" cho #498, #497, #479; PR #520 merge theo lời anh Nhật "merge 520 và 521")
- **Áp dụng:** PR #520: `docs/CLAUDE.md`, Khi viết plan: lần đo tạm ghi vị trí tương đối; `CLAUDE.md`, bước 10: kiểm chữ bị cắt bằng `getLineRight` hay `isLineEllipsized`, không dùng `didOverflowWidth`.

### L-179. Code và trang sinh ra của mẫu còn dẫn ADR đã bị thay, mà `template-sync.sh` xóa các ADR đó khỏi app

- **Ngày, nguồn:** 2026-11-14, Photune (issue #493; PR VGL-App/photo-video-maker-with-music#168, rà soát độc lập, ghi chú 13)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** ADR-0023 đã bị ADR-0046 thay, và `template-sync.sh` xóa ADR bị thay khỏi app (ADR-0044); nhưng chú thích trong `:core:config`, `:app` và trang sinh ra `docs/remote-config-keys.md` vẫn dẫn ADR-0023, nên sau mỗi đợt đồng bộ app dẫn tới một ADR không còn trong repo. `scripts/history-refs.py` chỉ kiểm tài liệu Markdown. Kiểm ở mẫu ngày 2026-11-16: 13 ADR bị thay còn được dẫn ở 118 chỗ trong code, script, workflow và trang sinh ra; đợt đồng bộ camera-pose PR VGL-Studio/camera-pose#351 cũng thấy `scripts/release.sh` và `.github/workflows/staging.yml` còn dẫn ADR-0009, ADR-0016, ADR-0017.
- **Bằng chứng:** issue #493; rà soát độc lập của PR camera-pose #351, ghi chú 6.
- **Đề xuất sửa:** đổi mọi chỗ dẫn sang ADR thay nó (theo bảng "Mục mới ← ADR cũ" khi có số mục); `scripts/history-refs.py` kiểm cả file không phải Markdown và `docs/remote-config-keys.md`, trừ `scripts/tests/` (dữ liệu test cố ý dùng mã ADR cũ).
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-16: "Mọi ADR bị thay + kiểm tự động"; sửa mã ADR trong `scripts/release.sh`, `scripts/check.sh`, `.github/workflows/staging.yml` theo lựa chọn "Cho sửa, chỉ mã ADR"; PR #523 merge theo lời anh Nhật "merge #522 và #523")
- **Áp dụng:** PR #523: 118 chỗ dẫn 13 ADR đã bị thay trong code, script, workflow và trang sinh ra đổi sang ADR thay nó; `history-refs.py` kiểm cả file không phải Markdown, `--mentions` quét cả code; `docs/CLAUDE.md`, Khi viết ADR.

### L-180. Danh sách chạy lập ra rồi không dùng không có trạng thái đúng sự thật

- **Ngày, nguồn:** 2026-11-13, camera-pose (issue #479; danh sách `docs/runs/RUN-20261021-04.md` của camera-pose, trùng với RUN-20261022-01)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** danh sách chạy chỉ có `draft | approved | running | finished`. Danh sách `draft` lập ra rồi không dùng để `draft` thì trang tiến độ mãi ghi "chờ duyệt" (ở camera-pose từ 2026-10-21); ghi `finished` thì sai, vì danh sách chưa chạy; xóa file thì trái quy tắc không xóa tài liệu.
- **Bằng chứng:** issue #479.
- **Đề xuất sửa:** trạng thái `cancelled` (người ghi, kèm lý do); `status.py` không đưa danh sách `cancelled` vào mục chờ người và không coi ticket của nó là đã vào danh sách; `run-check.py` từ chối kiểm danh sách `cancelled`; mẫu `run.md` và `docs/CLAUDE.md`, mục Khi lập danh sách chạy, nói trạng thái này.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-16: "Nhận cả ba" cho #498, #497, #479; PR #522 merge theo lời anh Nhật "merge #522 và #523")
- **Áp dụng:** PR #522: trạng thái `cancelled` ở mẫu `run.md`, `docs/CLAUDE.md` (Khi lập danh sách chạy) và `docs/README.md`; `run-check.py` từ chối danh sách `cancelled` (quy tắc 12); test của `status.py`.

### L-181. `wait-run.sh` mã 7, `resume-check.py` và `run-watchdog.py` coi mọi job tự host đang xếp hàng là máy runner hỏng và nhắc `HEAVY_RUNNER`, ở app có mô hình runner riêng

- **Ngày, nguồn:** 2026-11-14, Photune (issue #492; PR VGL-App/photo-video-maker-with-music#168, rà soát độc lập điểm 3)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** sau đợt đồng bộ, ba script theo ADR-0042 chạy ở Photune, app chọn runner tự host chạy lâu dài cho mọi job bằng ADR của app (hai runner, mọi job mang nhãn của app, `ui-test` tới 60 phút). Ở đó job xếp hàng chờ runner kia là chuyện thường, nhưng `wait-run.sh` trả mã 7 sau 75 phút, `resume-check.py` không tự tiếp tục phiên khi có bất kỳ job `queued` nào mang nhãn không phải GitHub (không có ngưỡng thời gian), và `run-watchdog.py` ghi job đó vào issue `session-stalled`. Thông báo của cả ba bảo kiểm biến `HEAVY_RUNNER` và mục 8 của `self-hosted-runner.md`, không có nghĩa ở app không dùng biến đó. Ngưỡng chỉ đổi được bằng biến môi trường của lần gọi.
- **Bằng chứng:** issue #492; ADR-1034 của Photune (mục Hệ quả, ghi chú 2026-11-14), `docs/ops/self-hosted-runner-app.md` của Photune, mục 7; lần chạy `main-guard` 43538320341 của Photune (API không trả job đang chờ `needs`).
- **Đề xuất sửa:** tệp tùy chọn chỉ của app `scripts/runners-app.conf` (`KHÓA=giá trị`, chỉ đọc, không chạy như shell): `RUNNER_QUEUE_MINUTES` (ngưỡng của `wait-run.sh` và `run-watchdog.py`, biến môi trường vẫn thắng), `RUNNER_LABELS` (chỉ theo dõi job mang các nhãn này), `RUNNER_DOC` (thông báo dẫn tài liệu runner của app thay cho `HEAVY_RUNNER`). Ba script cùng đọc và kiểm tệp; `resume-check.py` chỉ đổi thông báo theo `RUNNER_DOC`, giữ chặn mọi job tự host đang chờ, không dùng ngưỡng hay bộ nhãn, vì job chờ dưới ngưỡng, hay mang nhãn quên ghi vào tệp, có thể là job mà phiên cũ vẫn đang chờ, tự tiếp tục lúc đó sẽ mở phiên thứ hai chồng lên.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-16: "Nhận cả hai, một PR"; PR #524 merge theo lời anh Nhật "merge 524")
- **Áp dụng:** PR #524: `scripts/runners-app.conf` (`RUNNER_QUEUE_MINUTES`, `RUNNER_LABELS`, `RUNNER_DOC`) cho `wait-run.sh` và `run-watchdog.py`; `resume-check.py` chỉ đổi thông báo theo `RUNNER_DOC`, vẫn chặn mọi job tự host đang chờ.

### L-182. Test `runners:` của `scripts/tests/run.sh` đọc workflow thật, nên app có ADR runner riêng phải sửa tệp của mẫu

- **Ngày, nguồn:** 2026-11-14, Photune (issue #491; PR VGL-App/photo-video-maker-with-music#168, commit `e6c9e60d`, `040823a4`)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** phần test `runners:` và các test bước kiểm runner của `pr-check` trong `scripts/tests/run.sh` đọc `.github/workflows/*.yml` thật và đòi đúng mô hình của ADR-0042 (job nặng theo `HEAVY_RUNNER`, job nhẹ `ubuntu-latest`, bước `runner-check.sh`). Photune chọn mô hình khác bằng ADR của app (mọi job theo một biến runner của app, runner chạy lâu dài nên không có bước `runner-check.sh`), nên các test đó đỏ trên workflow đúng với ADR của app. App phải sửa `run.sh`, tệp "của dự án mẫu, app không sửa": Photune cho test đọc một bản sao workflow của mẫu trong `scripts/tests/fixtures/`, phải làm mới bản sao và gộp tay `run.sh` ở mỗi đợt đồng bộ.
- **Bằng chứng:** issue #491; commit `e6c9e60d`, `040823a4` của Photune.
- **Đề xuất sửa:** cùng tệp `scripts/runners-app.conf` của L-181: `RUNNER_TESTS=skip` cùng `RUNNER_ADR=ADR-NNNN` (bắt buộc khi skip) làm `run.sh` in dòng `skip - runners: app theo <ADR>` thay cho các test kiểm workflow thật theo ADR-0042; app tự kiểm workflow của mình trong `scripts/tests/app.sh`. Thiếu `RUNNER_ADR` khi skip là lỗi test.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-16: "Nhận cả hai, một PR"; PR #524 merge theo lời anh Nhật "merge 524")
- **Áp dụng:** PR #524: `RUNNER_TESTS=skip` cùng `RUNNER_ADR` của `scripts/runners-app.conf` bỏ qua các test đọc workflow thật theo ADR-0042 trong `scripts/tests/run.sh`; `docs/ops/to-app.md` mục 2 và 6.

### L-183. Màn không biết trước khi bấm hành động có điều kiện sẽ cần xem quảng cáo thưởng hay làm thẳng

- **Ngày, nguồn:** 2026-11-16, Photune (issue #519; spec `export` của app, KB-9, KB-14, câu hỏi 25; ADR-1036 của app, quyết định 7)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** bảng "Export video" của Photune có hai gói; gói 1080p giữ sau một vị trí rewarded. Dev muốn khi vị trí có hiệu lực thì chọn sẵn gói miễn phí và gắn dấu "xem quảng cáo" lên gói 1080p, khi không có hiệu lực (khóa tắt, công tắc tổng tắt, chưa có đồng ý, đã mua gói bỏ quảng cáo) thì không có dấu. Mẫu chỉ cho biết kết quả sau khi bấm (`RewardedAction.start()`); cổng `AdsController.rewardedSwitch` là `internal`, còn feature tự đọc khóa thì thiếu công tắc tổng, cổng đồng ý và gói bỏ quảng cáo, nên dấu lệch với hộp thoại.
- **Bằng chứng:** issue #519.
- **Đề xuất sửa:** composable công khai `rememberRewardedAdRequired(placement): Boolean?` trong `RewardedAction.kt`, đọc đúng `rewardedSwitch` mà `start()` đọc (`null` trước giá trị đầu, `false` khi không có `AdsController`), không nạp, không ghi số liệu; luật R-08 ở `ads-business-rules.md`; `ads-guide.md` mục 3 và mục 5 nhắc hàm.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-16 cho #519: "Nhận, trả Boolean?"; PR #526 merge theo lời anh Nhật "merge #526")
- **Áp dụng:** PR #526: composable `rememberRewardedAdRequired(placement): Boolean?` trong `RewardedAction.kt` (cùng cổng `rewardedSwitch` với `start()`, `null` trước giá trị đầu và lúc vừa đổi vị trí, `false` khi không có `AdsController` hay activity), test `RewardedAdRequiredTest`, luật R-08 ở `ads-business-rules.md`, mục 3 và 5 của `ads-guide.md`.

### L-184. Thanh đáy không chừa chỗ lúc khe đang tải, và khe banner giữ khung trống sau khi nạp lỗi, nên khung chờ hay khung trống đè phần cuối nội dung

- **Ngày, nguồn:** 2026-11-16, Photune (issue #527; plan T-160, T-161, T-162 của app, mục 2 và mục 4)
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** D-04 nói thanh đáy chừa chỗ cho nội dung ngay lúc khe đang tải, bằng chỗ khe chiếm (native: chiều cao khe cộng lề đáy; banner: chiều cao khung), nạp lỗi thì co về 0. Mã của `:core:ads` làm khác ở cả hai khe: `bottomBarReservation` chỉ chừa khi khe báo có quảng cáo. Khe banner giữ khung suốt lúc tải và cả sau khi nạp lỗi trước quảng cáo đầu (`bannerSlotHeightDp` chỉ co về 0 cho MREC); khe native vẽ khung chờ 126 dp lúc tải lượt đầu nhưng `NativeAdSlotGate` không báo gì khi đang tải, và test `slotLoading_reservesNothing` còn khẳng định hành vi đó. Khung trống hay khung chờ vẽ ở đáy đè lên dòng cuối của danh sách, hàng thẻ cuối, thanh công cụ, trong khi nội dung nghĩ nó có cả màn; chạm vào phần đó rơi vào khung quảng cáo, và nếu quảng cáo về đúng lúc chạm thì thành bấm nhầm quảng cáo. Plan của app viết theo chữ của luật nên sai, phải sửa sau rà soát độc lập. Issue chỉ nêu khe banner; khe native lộ ra lúc đọc mã để sửa.
- **Bằng chứng:** issue #527; đọc mã ở bản đồng bộ `3bec5d7` của Photune (`BottomAdBar.kt`: `bottomBarReservation`, `BottomAdBarHost`; `BannerFrame.kt`: `bannerSlotHeightDp`; `AdSlot.kt`: `BannerSlot`); ở dự án mẫu: `NativeAdSlot.kt` (`NativeAdSlotGate` không báo khi `Loading`), test `BottomAdBarTest.slotLoading_reservesNothing`.
- **Đề xuất sửa:** làm mã theo D-04 cho cả hai khe, khoảng chừa luôn bằng chỗ khe đang chiếm thật: khung banner báo chiều cao nó đang chiếm (`onHeight` từ `BannerSlotHost`), khe native báo nó có chiếm chỗ không (khung chờ hay quảng cáo, `onTakesSpaceChange` của `NativeAdSlotGate`), thanh chừa đúng chỗ đó, không chờ có quảng cáo. Khung banner của thanh đáy nạp lỗi trước quảng cáo đầu thì về 0 như MREC, vẫn thử lại; khe native nạp lỗi thì không vẽ gì, thử lại không hiện khung chờ. Banner đặt trong nội dung ngoài thanh đáy, MREC và B-06 giữ như cũ. Test Compose đo lề nội dung và chỗ khe chiếm trong cùng một test ở mọi trạng thái của từng khe; D-04 và `ads-guide.md` (mục 5, bước 4) ghi rõ.
- **Trạng thái:** applied (accepted, AI ghi theo lựa chọn của anh Nhật ngày 2026-11-17 cho #527: "Nhận, sửa code theo D-04", rồi "Gộp native vào cùng PR #527"; PR #531 merge theo lời anh Nhật "merge #531")
- **Áp dụng:** PR #531: thanh đáy chừa cho nội dung đúng chỗ khe đang chiếm ở mọi trạng thái (khe banner theo chiều cao khung đang vẽ, khung về 0 khi nạp lỗi trước quảng cáo đầu; khe native từ lúc khung chờ hiện, `NativeAdSlotGate.onTakesSpaceChange`); test trong `BottomAdBarTest`, `BottomBarSlotWiringTest`, `BannerFrameTest`; D-04 của `ads-business-rules.md`, mục 5 của `ads-guide.md`.
- **Kiểm chứng:** RUN-20261117-01: T-109 đổi chiều cao khe native nhỏ (126 thành 106 dp, cao theo cỡ chữ) mà vẫn giữ chỗ chừa lúc khe đang tải: `BottomAdBarTest.slotLoading_reservesPlaceholderSpace` (khung chờ bằng khe, nội dung kết thúc ở đỉnh khe 769 dp) và test mới `slotLoading_largeText_reservesPlaceholderSpace` (cỡ chữ 2.0) qua, PR #538. Có hiệu quả.

### L-185. Bộ kiểm an toàn từ chối lệnh phiên con bỏ test mà mục 3.5 của plan đã duyệt cho bỏ

- **Ngày, nguồn:** 2026-11-17, RUN-20261117-01 (T-110, bước 3)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Mục 3.5 của plan T-110 bỏ hai test `NativeAdDimensTest.mediumHeight_interpolatesAndClamps` và `mediumIsCompact_belowCard350dp`, vì hàm chúng kiểm bị bỏ. Phiên con chạy một đoạn Python sửa file test theo đó; bộ kiểm an toàn của phiên từ chối với lý do "[Destructive or Unwanted Actions]". Lời giao việc chung cho phiên con (`auto-run.md`, mục Giao bước 3 đến 5) ghi "không xóa test cũ nào", không nêu ngoại lệ khi mục 3.5 bỏ test vì hàm không còn, nên lời giao và lệnh trái nhau. Phiên con dừng như lời giao dặn; phiên chính không chạy lại lệnh dưới dạng khác, dừng task với plan và ticket giữ `approved`. T-109 cùng phiên bỏ `bottomSlotHeight_interpolatesAndClamps` theo mục 3.5 mà không bị chặn, nên việc chặn không đều.
- **Bằng chứng:** nhật ký plan T-110 (RUN-20261117-01); nhánh `claude/T-110-medium-jbase` commit `f70a447`; danh sách nháp RUN-20261117-02.
- **Đề xuất sửa:** (1) `auto-run.md`, mục Giao bước 3 đến 5: lời giao ghi rõ "test mà mục 3.5 của plan ghi bỏ vì hàm nó kiểm không còn thì bỏ trong commit test, nêu tên trong báo cáo", để lời giao không trái plan. (2) `docs/CLAUDE.md`, mục Khi viết plan: mục 3.5 ưu tiên câu thay (đổi test cũ thành test của hàm mới, cùng ý định, như T-109 làm với `bottomSlotHeight`) thay vì chỉ ghi "bỏ". (3) `auto-run.md`: ghi cách xử lý khi lệnh của phiên con bị bộ kiểm an toàn từ chối (dừng task, plan và ticket giữ `approved`, như lệnh đẩy hay lệnh merge bị từ chối).
- **Trạng thái:** applied (accepted, Nhật, 2026-11-17: "Xử lý Bài học L-185")
- **Áp dụng:** PR #544: lời giao cho phiên con không xóa test trừ test mục 3.5 ghi bỏ hay viết lại dưới tên mới, sửa từng test tại chỗ; lệnh phiên con bị từ chối thì dừng task, plan và ticket giữ `approved`, danh sách chạy nháp cùng phiên bản (auto-run.md mục Giao bước 3 đến 5, bước 6, bước 10, Chuẩn bị cho người, Tiếp tục task đã dừng; risk-scoring.md mục 4; CLAUDE.md mục Không được làm); khi viết plan, test có hàm hay hành vi không còn thì viết lại tại chỗ thành test của phần thay thế (docs/CLAUDE.md, mẫu plan mục 3.5).
- **Kiểm chứng:** RUN-20261117-03: lời giao cho phiên con T-090 theo câu mới (không xóa test trừ test mục 3.5 ghi bỏ hay viết lại dưới tên mới, sửa từng test tại chỗ). Phiên con viết lại các câu khẳng định theo câu viết sẵn ở mục 3.5, không xóa hay đổi tên test nào, không lệnh nào bị từ chối; rà soát độc lập so hàm `@Test` trên nhánh chính với nhánh task, không mất hàm nào (PR #549). Plan T-090 không bỏ test nào, nên phần "bỏ test theo mục 3.5" chưa được thử lại. Có hiệu quả một phần. RUN-20261118-01: lời giao T-091, T-092 theo câu mới; phiên con T-091 viết lại `banners_fixedOnTop_collapsibleAtBottom` dưới tên mới `banners_fixedOnTop_noCollapsible` theo mục 3.5 trong commit test, không lệnh nào bị từ chối, rà soát đối chiếu không mất hàm `@Test` nào ngoài tên mục 3.5 cho viết lại (PR #556). Phần "viết lại dưới tên mới" có hiệu quả; phần "bỏ test" chưa có plan nào thử.

### L-186. Lệch "khác chữ của mục 4, không đổi điều test kiểm" chưa có mã trong ADR-0032

- **Ngày, nguồn:** 2026-11-17, RUN-20261117-03 (T-090, bước 3 và bước 6)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Phiên con T-090 làm hai việc khác chữ của mục 4 của plan mà không đổi điều test kiểm: tách test `yielded_noRequest_noRefresh_noRetry` thành hai test (đường thử lại cần lượt nạp của khe lỗi ngay trước khi lớp mở, không xếp được sau đường lượt đầu trong cùng một lần dựng), và đo `ad_load_success` bằng số yêu cầu và dòng log vì bộ nạp giả của test đi vòng `NativeAdEvents`. Phiên con ghi cả hai là L4. Rà soát độc lập chỉ ra L4 của ADR-0032 chỉ gồm test "qua ngay" lại thất bại hay ngược lại, nên hai lệch không có mã nào; theo chữ của bước 6 ("lệch ngoài danh sách của ADR-0032 và ADR-0033 là mức chặn") thì phải chặn, dù rà soát đã kiểm mọi câu khẳng định của mục 4 còn đủ. Rà soát chọn ghi chú và để người xác nhận; phiên làm theo, nhưng phải đoán.
- **Bằng chứng:** PR #549 (mô tả, mục Lệch so với plan và Rà soát độc lập); nhật ký plan T-090 (RUN-20261117-03).
- **Đề xuất sửa:** (1) ADR mới hợp nhất ADR-0032 thêm một mã cho "test của mục 4 tách hay gộp, hay đo cùng điều bằng nguồn khác (số yêu cầu, dòng log) khi nguồn plan nêu không đo được, mọi câu khẳng định còn đủ", kèm điều kiện rà soát kiểm; hoặc (2) bước 6 của `auto-run.md` nói rõ lệch như vậy xét theo bước 4 (chi tiết không đổi điều test kiểm), không theo danh sách lệch. (3) Mẫu plan, mục 4.1: điểm nối test (`...ForTest`) cần chạy thử câu khẳng định đọc sự kiện, như `docs/CLAUDE.md` đã ghi, vì mục 4.1 của T-090 đoán bộ nạp giả có sự kiện nạp.
- **Trạng thái:** applied (accepted, Nhật, 2026-11-19: "sửa KB-35, xử lý L-186 và L-187")
- **Áp dụng:** PR #559: chi tiết test ở bước 3 hay bước 4 gồm tách, gộp test của mục 4, hay đo cùng điều bằng nguồn khác khi nguồn mục 4 nêu không đo được, khi mọi câu khẳng định còn đủ và không câu nào nới; ghi loại "bước 4 (chi tiết test)"; bước 6 xét theo bước 4 (auto-run.md bước 3, 4, 6). Đề xuất 3 đã có ở docs/CLAUDE.md, mục Khi viết plan; không viết ADR mới.

### L-187. Phiên con quy nguyên nhân khung hình chờ thêm cho task trước mà không đo trên nhánh chưa có task đó

- **Ngày, nguồn:** 2026-11-19, RUN-20261118-01 (T-092, bước 4 và bước 6)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Sau commit test, phiên con T-092 thêm hai lần `frames()` vào `InContentAdsWiringTest.declaredOn_stockOfLayerKept` (chi tiết chờ theo bước 4, câu khẳng định không đổi) và ghi chú thích "thanh lấy lượt một khung sau khi vào cây (T-091)". Phiên con không đo cùng chuỗi trên nhánh chưa có T-091. Rà soát độc lập đo trên `527e33d` (có T-091) và `ddca7aa` (chưa có): cả hai hiện lớp ở khung 4, nhịp có từ trước; T-091 không thêm khung trễ, đúng điều plan T-091 nói. Không có rà soát thì nhật ký plan và báo cáo phiên đã ghi một hồi quy không có thật của task trước.
- **Bằng chứng:** PR #557 (commit `2ad9bbd` và `91377e1`, mục Rà soát độc lập), nhật ký plan T-092 (RUN-20261118-01).
- **Đề xuất sửa:** `auto-run.md`, mục Giao bước 3 đến 5, lời giao chung: thay đổi chờ thêm khung hình hay thời gian ở file test sau commit test thì đo cùng chuỗi trên commit trước task (và trước task mà nó dựa vào, nếu nguyên nhân quy cho task đó), ghi số đo vào báo cáo; không ghi nguyên nhân chưa đo.
- **Trạng thái:** applied (accepted, Nhật, 2026-11-19: "sửa KB-35, xử lý L-186 và L-187")
- **Áp dụng:** PR #559: thay đổi chờ thêm khung hình hay thời gian ở file test sau commit test thì đo cùng test, cùng số khung trên commit trước task (và trước task mà nó dựa vào) và ghi số đo, không ghi nguyên nhân chưa đo (auto-run.md, lời giao ở mục Giao bước 3 đến 5 và bước 4).

### L-188. Bộ chặn của công cụ khảo sát để lọt cú chạm vào native toàn màn hình và quyết định trên cây giao diện cũ

- **Ngày, nguồn:** 2026-11-19, khảo sát app mẫu cho Frameloop (`com.banix.drawsketch.animationmaker`, `com.zenbyte.flipanimation`)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** (1) Lúc 16:24:19 một native toàn màn hình hiện giữa hai trang hướng dẫn; app dời nút Tiếp theo lên trên và đặt nút "Cài đặt ngay" của quảng cáo vào chỗ cũ. `tapid tvNext` chạm trúng nút cài đặt: khung quảng cáo mang id `lnAds` và `appinstall_*`, mẫu id của `guard.py` không nhận ra, và bộ chặn không biết quảng cáo đang phủ màn hình. GetApps của Xiaomi (`com.xiaomi.mipicks`) mở ra và tự tải TikTok (2%) mà `ax.sh` không back, vì GetApps không có trong danh sách tự back; người phải hủy bản tải dở. (2) Trên màn có video quảng cáo hay ảnh động, `uiautomator dump` luôn lỗi "could not get idle state"; hàm `dump` của `ax.sh` bỏ qua lỗi và đọc lại `/sdcard/ax.xml` của màn trước, nên `tree` và bộ chặn quyết định trên cây sai: ba lần `adclose` chạm theo cây cũ, một lần mở Setting. (3) `exo_ad_overlay`, khung rỗng có sẵn trong mọi trình phát ExoPlayer, bị coi là quảng cáo nên thanh trượt trên video bị từ chối. (4) Màn trả phí của chính app (activity tên có `billing`) chặn back và bộ chặn từ chối cả nút đóng của nó. (5) Nút đóng của Pangle trên máy tiếng Việt không có id, nhãn "Quảng cáo đã đóng". Ngoài ra MIUI hai lần giữ một con trỏ chạm ảo kẹt (`dumpsys input` thấy con trỏ id=0 trên cửa sổ InputMethod và `miui-gesture`), cần khởi động lại máy; `ax.sh check` không phát hiện. Cùng loại với L-033 (chạm trúng quảng cáo vừa hiện lên): đọc lại cây trước khi chạm không đủ khi cây lỗi hay khi quảng cáo không mang id quen.
- **Bằng chứng:** báo cáo khảo sát ở repo Frameloop, `docs/research/com.banix.drawsketch.animationmaker.md` (mục 9, 10) và `docs/research/com.zenbyte.flipanimation.md` (mục 9, 10).
- **Cải tiến:** `scripts/app-explore/guard.py`: bỏ qua id `exo_*`; nhận id có `appinstall`, `call_to_action` và khung kiểu camelCase (`lnAds`, `flAd`); quảng cáo phủ từ 85% màn hình thì chỉ cho chạm nút đóng; nhận nhãn nút đóng "Quảng cáo đã đóng"; trên màn trả phí của chính app (không phải của Play) cho chạm nút đóng, vẫn từ chối nút mua và gói. `scripts/app-explore/ax.sh`: xóa file dump cũ trước mỗi lần dump, thử ba lần, lỗi thì không in cây nên bộ chặn từ chối; thêm GetApps (`com.xiaomi.mipicks`, `com.xiaomi.market`) vào danh sách tự back. `docs/ops/clone-study.md` ghi hành vi mới của bộ chặn. Test trong `scripts/tests/run.sh` với bốn fixture mới. Chưa làm: phát hiện con trỏ chạm kẹt (đọc `dumpsys input`, mã thoát riêng), báo khi `ProxyBillingActivity` tự mở mà công cụ không chạm.
- **Trạng thái:** applied (accepted, Nhật, 2026-11-20: "Tạo PR sửa công cụ khảo sát cho dự án mẫu")
- **Áp dụng:** PR #563: bộ chặn nhận khung quảng cáo `appinstall`, `call_to_action`, camelCase tiền tố ngắn; quảng cáo phủ từ 85% màn hình chỉ cho chạm nút đóng của chính quảng cáo; `exo_ad_overlay` rỗng không tính là quảng cáo; nhận nhãn nút đóng "Quảng cáo đã đóng" (Pangle); nút đóng trên màn trả phí của app; `dump` không dùng cây cũ khi lỗi; GetApps tự back (clone-study.md, mục 4). PR #567, theo rà soát độc lập của PR #563: lệnh `close` (mà `adclose`, `adwait` dùng) dưới quảng cáo phủ màn hình chỉ chọn nút đóng trong cây của quảng cáo, kể cả dự phòng nút X không nhãn ở góc, như bộ chặn chạm; trước đó nó lấy nút giống nút đóng đầu tiên theo thứ tự dump, kể cả nút Skip hay Back của app nằm dưới quảng cáo (fixture `skip-before-ad.xml`, `corner-under-ad.xml`).

### L-190. Điểm nên sửa chỉ về câu chữ của tài liệu trong file được phép không có đường sửa trong phiên tự chạy

- **Ngày, nguồn:** 2026-11-17, camera-pose (issue #530; PR VGL-Studio/camera-pose#357, commit `69a8e8e`; báo cáo phiên VGL-Studio/camera-pose#358)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Rà soát độc lập (bước 6) của một task quảng cáo ở app nêu một điểm nên sửa ở `docs/ops/manual-test.md`, file có trong mục 3.2 của plan: dòng kiểm tay mới dựa vào một khóa Remote Config mà bước sau mới bật, nên người thử có thể làm khi khóa còn tắt và thấy sai. Bảng mức của `docs/auto-run.md` bước 6 chỉ cho sửa điểm nên sửa khi có test viết trước thất bại đúng lý do, hay khi phần sửa chỉ là chú thích hay định dạng (ADR-0033/L12). Câu chữ của tài liệu không thuộc cả hai: không viết được test, và `git diff -w` không chỉ là chú thích. Phiên có người theo dõi nên dev bảo sửa (rà soát lại: 0 chặn, 0 nên sửa); phiên không người theo dõi sẽ merge tài liệu biết là chưa rõ rồi để người sửa bằng PR khác.
- **Bằng chứng:** issue #530; PR VGL-Studio/camera-pose#357 (commit `69a8e8e`), báo cáo phiên VGL-Studio/camera-pose#358, bài học L-107 của app.
- **Đề xuất sửa:** thêm một lệch nhỏ như L12 cho điểm nên sửa chỉ về nội dung tài liệu trong `docs/` thuộc file được phép: sửa không cần test viết trước khi phần sửa không đổi điều plan đã duyệt nói; không áp cho spec `confirmed`, plan `approved`, ADR `accepted` hay tài liệu quy tắc chung; vòng rà soát lại nhận `git diff` của phần sửa cùng câu của plan mà nó dựa vào; `scripts/check.sh` vẫn qua; ghi vào mục Quyết định AI đã tự làm kèm cách hoàn tác; cùng giới hạn lần sửa và vòng rà soát lại như điểm nên sửa khác.
- **Trạng thái:** applied (accepted, Nhật nhận issue #530 và bảo làm ngay, 2026-11-20; ADR-0050 duyệt: "Duyệt ADR-0050"; PR #564 merge)
- **Áp dụng:** PR #564: ADR-0050 thay ADR-0033, chép L11, L12 và thêm L13 (điểm nên sửa chỉ về nội dung một file Markdown trong `docs/` thuộc file được phép, không cần test viết trước, không đổi điều plan đã duyệt nói; không áp cho spec `confirmed`, plan `approved`, ADR `accepted`, trang sinh ra, tài liệu quy tắc chung, README hướng dẫn); `docs/auto-run.md` bước 6 dòng Nên sửa, `docs/risk-scoring.md` mục 4 và các chỗ dẫn ADR-0033 đổi sang ADR-0050.

### L-189. `local-setup.sh --check` không kiểm bash 4 và GNU sed, nên test của script đỏ trên máy dev macOS sau merge

- **Ngày, nguồn:** 2026-11-20, app camera-pose (L-103, L-106 của app; báo cáo phiên RUN-20261116-01, PR #358 của app), issue #529
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Phiên tự chạy của app mở bằng `local` trên máy dev macOS (chỉ có bash 3.2 ở `/bin/bash` và sed BSD). `scripts/check.sh` đầu phiên đỏ ở phần test của script: `scripts/tests/run.sh` dùng `mapfile` (có từ bash 4) trong hàm kiểm thứ tự bộ lọc đường dẫn của `pr-check`, vào app qua lần đồng bộ mẫu; một test khác dùng địa chỉ `0,/.../` của sed, chỉ GNU sed hiểu (sed BSD không báo lỗi mà cho kết quả sai). CI và cloud chạy Linux với bash 5, GNU sed nên xanh; lỗi chỉ lộ ra trên máy dev, sau merge. `scripts/local-setup.sh --check` vẫn báo QUA mọi dòng vì không kiểm bash hay sed, và `scripts/failure-kind.sh --playbook` (bản của app khi đó, chưa bỏ dòng kết quả test) xếp log thành PB-02 vì dòng `ok   - ` của một test có chữ `HẠ TẦNG:`. Dev cài bash 5 rồi chạy lại; kiểm tra đầu phiên mất 42 phút thay vì khoảng 20. Cùng loại với L-069 (mảng rỗng của bash 3.2) và L-088 (`sed -i` của BSD): mỗi lần đều chỉ lộ trên máy dev.
- **Bằng chứng:** issue #529 (log `scripts/tests/run.sh: line 374: mapfile: command not found`, `5 script test(s) failed`); chạy lại bộ test của mẫu với `/bin/bash` 3.2 và `/usr/bin/sed` đầu `PATH`: cùng 4 test bộ lọc đường dẫn đỏ vì `mapfile`, test đọc bản chép có `0,/` của sed đỏ, và test `wait-run` với PR nháp đỏ vì bash 3.2 áp brace expansion cho một đối số JSON lồng trong `$(...)` (fixture hỏng, `3 LỖI`); `failure-kind.sh --playbook` của mẫu (đã bỏ dòng kết quả test) báo `khong-co`, bản trước đó báo PB-02.
- **Đề xuất sửa:** (1) `scripts/local-setup.sh --check`, và cuối lần cài, kiểm bash đầu `PATH` có phiên bản từ 4 và `sed` đầu `PATH` là GNU sed; thiếu thì in `THIẾU` kèm lệnh cài (`brew install bash`, `brew install gnu-sed` và dòng `PATH` cho `gnubin`), trả mã 1; test với bash và sed giả đầu `PATH`. (2) `scripts/tests/run.sh` có test dò trong mọi script shell của `scripts/` các cách viết cần bash 4 hay GNU sed (`mapfile`, `readarray`, `declare -A`, `local -A`, `${v,,}`, `${v^^}`, địa chỉ `0,/` của sed; `sed -i` không đuôi đã có test riêng), và sửa các chỗ đang có; bộ test chạy qua được bằng bash 3.2 và sed BSD. (3) Bảng tra lỗi có dòng cho thông báo của bash 3.2 và sed BSD, đặt trước PB-02.
- **Trạng thái:** applied (accepted, Nhật, 2026-11-20: nhận issue #529, giao làm cả ba đề xuất; PR #565 merge)
- **Áp dụng:** PR #565: `local-setup.sh --check` và cuối lần cài kiểm bash đầu `PATH` từ 4 (đọc `BASH_VERSINFO`, không theo ngôn ngữ máy) và GNU sed, thiếu thì `THIẾU` kèm lệnh cài, mã 1; test `bash 4 guard` trong `scripts/tests/run.sh` cấm `mapfile`, `readarray`, `declare -A`, `${v,,}`, `sed '0,/'` trong script; bộ test chạy được với bash 3.2 và sed BSD; PB-23 cho lỗi của bash 3.2 và sed BSD, đặt trước PB-02; `docs/ops/setup-new-app.md` mục 1 thêm `brew install bash gnu-sed`.

### L-191. Mục 8.1 đòi ảnh so sánh với app mẫu nhưng không nói đặt ảnh ở đâu, trong khi ảnh app mẫu không được vào repo hay file thiết kế

- **Ngày, nguồn:** 2026-11-20, app Frameloop (`VGL-App/draw-animation`, PR #1, rà soát độc lập); ghi thẳng ở dự án mẫu trong phiên có người theo dõi, không qua issue `from-app`
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** `docs/ops/design-workflow.md`, mục 8.1 bước 3, yêu cầu ghi vào mục 10 của bản đề xuất "link từng trang và ảnh so sánh với màn hình tương ứng của app mẫu tốt nhất"; mục 8.5 so "ảnh ghép đặt cạnh nhau". Nhưng `docs/ops/clone-study.md` mục 2 không cho ảnh chụp app mẫu vào git, và `docs/CLAUDE.md` không cho đặt ảnh chụp toàn màn hình của app mẫu vào thiết kế. AI chỉ viết được đoạn so sánh bằng chữ kèm đường dẫn tới ảnh khảo sát trên máy dev; rà soát độc lập xếp việc thiếu ảnh so sánh vào mức nên sửa. Người duyệt không ở máy đó không xem được. `clone-study.md` mục 2 đã có thư mục `figma-pilot/` ("ảnh so sánh thiết kế với app mẫu") nhưng mục 8.1 không dẫn tới.
- **Bằng chứng:** PR #1 của app (mục Rà soát độc lập, điểm 4 vòng 1); `design-workflow.md` mục 8.1 bước 3 và mục 8.5; `clone-study.md` mục 2.
- **Đề xuất sửa:** gọi loại ảnh này là "ảnh ghép với app mẫu" (màn hình trên Figma đặt cạnh ảnh khảo sát tương ứng), để khỏi nhầm với ảnh so sánh thiết kế và giao diện thật của ADR-0020 vốn nằm trong repo. (1) `design-workflow.md` mục 8.1 bước 3 và mục 8.5: ảnh ghép với app mẫu đặt trong `figma-pilot/` của thư mục làm việc, không vào repo hay file Figma (tài sản `borrowed_` theo ADR-0021 mục 8 không đổi); chọn ảnh khảo sát không có khung camera thật; người duyệt ở máy khác nhận ảnh qua kênh nội bộ của nhóm. (2) `clone-study.md` mục 2: thêm `figma-pilot/` vào câu liệt kê những thứ không vào git. (3) `docs/templates/app-proposal.md` mục 10: thêm cột hay dòng "Ảnh ghép với app mẫu" ghi tên ảnh trong `figma-pilot/`. Cân nhắc thêm một script ghép ảnh xuất từ Figma với ảnh `captures/<package>/preview/` thành `figma-pilot/<màn>.png`.
- **Trạng thái:** proposed

### L-192. Agent con mặc định nạp danh mục skill và chạy nhiều việc nối nhau, nên phiên con chiếm phần lớn token

- **Ngày, nguồn:** 2026-11-23, phân tích transcript Claude Code 30 ngày trên một máy dev (các app của nhóm và repo khác); ghi thẳng ở dự án mẫu trong phiên có người theo dõi, không qua issue `from-app`
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Trong 1.169 transcript (66 phiên chính, 1.103 phiên con), phiên con chiếm 75% chi phí token quy đổi; đọc lại cache chiếm 64%. Lời giao trong skill và tài liệu quy trình chỉ ghi "giao một agent con", không nêu loại agent, nên phiên con thành agent mặc định `general-purpose` (1.460 lần, 40% chi phí). Agent mặc định có mọi công cụ, nên mỗi lần gọi model nạp thêm danh mục skill (khoảng 32k token) và công cụ MCP; lần gọi đầu khoảng 92k, trong khi agent có dòng `tools:` giới hạn chỉ khoảng 30k. Phiên con cũng chạy dài: trung vị 60 lần gọi, ngữ cảnh đỉnh trung vị 341k, p90 587k, nhiều phiên chạm 900k. Các phiên dài nhất nhận việc gộp (soạn ba plan trong một agent, một phase cộng các lượt sửa).
- **Bằng chứng:** script tổng hợp `usage` của transcript (bỏ trùng theo mã request); đo bằng `claude -p`: ngữ cảnh đầu 77,9k, bỏ công cụ Skill còn 46,1k, bỏ thêm MCP còn 39,7k; trong repo này, agent `reviewer` và `implementer` mới bắt đầu ở 15,6k và 16,2k, agent mặc định ở 69,7k (cùng lời giao). Mô phỏng lại 1.105 phiên con với cùng mức tăng ngữ cảnh: agent khởi đầu khoảng 30k tiết kiệm khoảng 11% chi phí phiên con; cộng chốt chặn ngữ cảnh 200k (bàn giao rồi mở agent mới) khoảng 43%.
- **Đề xuất sửa:** (1) Ba agent của dự án trong `.claude/agents/` với dòng `tools:` không có Skill, Agent hay MCP: `implementer` (bước 3 đến 5, chạy thử plan), `reviewer` (rà soát độc lập, chỉ đọc), `clone-researcher` (khảo sát app mẫu). (2) `CLAUDE.md` thêm mục Giao việc cho agent con: luôn chọn agent của dự án; mỗi agent một việc, không gộp task hay gửi việc mới cho agent đã xong. (3) Skill `pr-review`, `run-list`, `clone-study`, `docs/CLAUDE.md`, `docs/auto-run.md`, `docs/ops/pre-run-review.md`, `docs/ops/clone-study.md` nêu tên agent. (4) `.claude/agents/` là phần của dự án mẫu khi đồng bộ (`docs/ops/to-app.md` mục 2, `scripts/template-sync.sh`). (5) Lượt sửa sau rà soát giao cho một `implementer` mới, phiên chính không tự sửa. (6) Agent `figma-designer` cho việc trên Figma: chỉ thêm công cụ của Figma MCP (`mcp__figma`, `mcp__plugin_figma_figma`) và nạp sẵn skill `figma:figma-use` bằng `skills:`, không có công cụ Skill. (7) Hook `scripts/agent-context-guard.py` (PostToolUse, `.claude/settings.json`): hook của phiên con nhận `agent_id`, transcript của phiên con nằm ở `<phiên>/subagents/agent-<id>.jsonl`; từ 200k token ngữ cảnh, hook nhắc agent làm xong bước đang dở rồi kết thúc bằng báo cáo có mục Bàn giao, phiên chính giao phần còn lại cho agent mới. Mỗi agent ghi sẵn quy tắc này, vì lần thử đầu, agent `reviewer` bỏ qua lời nhắc của hook như một chỉ dẫn lạ; ghi rồi thì agent dừng và trả mục Bàn giao. (8) Test: agent có dòng `tools:` không có Skill, Agent, Task, chỉ MCP của Figma, có nhắc hook; tài liệu chỉ nêu agent có thật; hook đăng ký trong `.claude/settings.json` và đọc đúng lần gọi model cuối.
- **Trạng thái:** applied (accepted, người dùng bảo áp dụng trong phiên có người theo dõi, 2026-11-23: "OKe đọc và cập nhật vào repo"; xác nhận trạng thái `accepted` và giao thêm phần (5) tới (7): "1: oke 2: oke 3 Oke 4: oke"; PR #571 merge)
- **Áp dụng:** PR #571: bốn agent của dự án trong `.claude/agents/` (`implementer`, `reviewer`, `clone-researcher`, `figma-designer`) có dòng `tools:` giới hạn; `CLAUDE.md` mục Giao việc cho agent con (chọn agent của dự án, mỗi agent một việc, lượt sửa sau rà soát giao `implementer` mới); hook PostToolUse `scripts/agent-context-guard.py` trong `.claude/settings.json` nhắc agent con bàn giao từ 200k token ngữ cảnh; skill và tài liệu quy trình nêu tên agent; `template-sync.sh` coi `.claude/agents/` là phần của dự án mẫu; test trong `scripts/tests/run.sh`.

### L-193. Task nền gặp lỗi hạ tầng hết lịch thử lại làm cả nhánh phụ thuộc bị bỏ qua và phiên kết thúc

- **Ngày, nguồn:** 2026-11-26, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #574
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Một phiên tự chạy của app làm 36 trong 78 task. Hai task nền hết giờ CI hai lần mỗi PR ở bước build bản release (PB-16, code đã xanh), một task nền khác dừng. 42 task sau phụ thuộc trực tiếp hay gián tiếp vào ba task đó nên bị bỏ qua, và phiên kết thúc ở giờ thứ 44 vì không còn task chạy được. Lỗi hạ tầng chỉ được thử lại theo lịch ngắn (PB-09: 1, 2, 4, 8, 15 phút; PB-16: chạy lại một lần). Sửa hạ tầng (tăng `timeout-minutes`, sửa runner) chỉ người làm được, nên chỉ làm được sau khi phiên kết thúc, và phiên sau phải chạy lại cả nhánh. Với đồ thị phụ thuộc hình phễu (mọi feature đi qua vài module nền), một lỗi hạ tầng ở task nền làm mất phần lớn phiên.
- **Bằng chứng:** báo cáo phiên RUN-20261120-01 của app (mục Task bị dừng, mục Thời gian và mức sử dụng); bài học L-009, L-007 của app (PR VGL-Studio/diy-wallpaper-vgl#53). Ở app chỉ tạm xếp task nền lên đầu danh sách sau và chuyển CI sang runner tự host.
- **Đề xuất sửa:** `docs/auto-run.md` mục 3, mục 4 và bảng tra lỗi: task có nhiều task phụ thuộc (ngưỡng do dự án mẫu chọn, ví dụ từ 5, hay theo số mà `run-check.py` in ra, xem L-194) gặp lỗi hạ tầng đã hết lịch thử lại thì phiên không bỏ qua cả nhánh. Phiên mở issue cần người (nhãn riêng, ghi lỗi và việc người cần làm), làm tiếp các task không phụ thuộc, rồi chờ có giới hạn (thử lại theo nhịp dài, ví dụ mỗi 30 phút, tới vài giờ). Người sửa xong thì phiên chạy lại job và làm tiếp nhánh đó. Hết thời gian chờ mới bỏ qua các task phụ thuộc như hiện nay.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #606 merge)
- **Áp dụng:** PR #606: `docs/auto-run.md` mục 3 có mục mới Chờ người khi lỗi hạ tầng hết lịch thử lại: PB-25 (429) luôn chờ, PB-09, PB-11 (403 ở PR trên máy của GitHub) và PB-16 chờ khi task có từ `BIG_RADIUS` (5, hằng của `scripts/run-check.py`) task phụ thuộc; giữ nhánh, PR, plan và ticket `approved`; mở issue nhãn `infra-blocked` bằng REST (lỗi, mã PB, task, việc người cần làm, hạn chờ); làm task không phụ thuộc trong lúc chờ; xem issue mỗi 30 phút (vòng có giới hạn chạy nền khi không còn task), mỗi lần ghi Dòng thời gian và đẩy nhánh báo cáo (dưới 60 phút của `run-watchdog.py`, 90 phút của `resume-check.py`; nhịp chung ở bước 5, ý Nhịp commit khi chờ lỗi hạ tầng: đẩy ngay sau lần đỏ đầu tiên, sau mỗi đoạn chờ, và trong lúc chờ lần chạy lại mỗi lần `wait-run.sh` trả mã 2 hay mỗi 30 phút với `check.sh` chạy nền); issue đóng thì gộp `origin/main` khi có commit mới rồi chạy lại; PB-09, PB-11, PB-25 chạy lại cả khi issue còn mở; hạn chờ 4 giờ từ lúc mở issue, không quá 24 giờ của phiên hay `staging_needed_by`; phiên tiếp tục chờ tới hạn cũ. Mục 2 (chép dòng `BỎ QUA NẾU DỪNG`), bước 5, mục 4 (dòng lỗi hạ tầng, phiên tiếp tục), mục 8 (ngưỡng, thời gian chờ). Bảng tra lỗi: PB-09, PB-11 và PB-16 dẫn tới chờ người. Mẫu danh sách chạy: chép các dòng ở Kiểm tra đầu phiên, Số liệu có thời gian chờ người.

### L-194. `run-check.py` không cho thấy task nào là điểm nghẽn của danh sách chạy

- **Ngày, nguồn:** 2026-11-26, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #575
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Cùng sự việc với L-193 (42 trong 78 task bị bỏ qua vì ba task nền không xong). Khi lập và duyệt danh sách, người duyệt không thấy ngay task nào là điểm nghẽn: số task bị bỏ qua nếu một task dừng phải đếm tay từ `depends_on` của các ticket. Danh sách sau của app ghi tay con số này ở cột Ghi chú (một task 27, một task 13). Một số ticket ghi phụ thuộc rộng hơn cần (một ticket phụ thuộc 6 task), làm phễu hẹp thêm.
- **Bằng chứng:** danh sách chạy RUN-20261124-01 của app, cột Ghi chú; bài học L-009 của app (PR VGL-Studio/diy-wallpaper-vgl#53).
- **Đề xuất sửa:** (1) `scripts/run-check.py` in cho mỗi task số task bị bỏ qua nếu task đó dừng (theo `depends_on` trực tiếp và gián tiếp trong danh sách), và báo chú ý khi số đó lớn mà task không nằm trong nhóm đầu danh sách. (2) `docs/CLAUDE.md`, mục Khi lập danh sách chạy: task có nhiều task phụ thuộc xếp đầu, chạy thử trên CI thật cả bước build bản release trước khi duyệt (không chỉ `check.sh` trên máy), có phương án dự phòng ở mục 3.4 của plan. (3) `docs/CLAUDE.md`, mục Khi tách spec thành ticket: chỉ ghi `depends_on` khi task cần code của task kia, không theo thứ tự màn hình; ticket nền giữ nhỏ và rủi ro thấp.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #606 merge)
- **Áp dụng:** PR #606: cả ba đề xuất. `scripts/run-check.py` quy tắc 13: dòng `BỎ QUA NẾU DỪNG` cho mỗi task có task phụ thuộc (số task phụ thuộc trực tiếp và gián tiếp trong danh sách, kèm tên, ghi "từ ngưỡng" từ `BIG_RADIUS` = 5), một dòng chung cho các task không task nào phụ thuộc; in trước lỗi và chú ý, cả khi danh sách có lỗi; chú ý khi task từ ngưỡng đứng sau một task dưới ngưỡng; test trong `scripts/tests/run.sh` (ngưỡng đúng 5 và 4, đếm mỗi task một lần). `docs/CLAUDE.md` mục Khi lập danh sách chạy: task từ ngưỡng xếp đầu, rồi task độc lập, chuỗi phụ thuộc sau cùng; chạy thử trên CI thật cả "Build bản release (R8)" trước khi duyệt, phương án dự phòng ở mục 3.4; mục Khi tách spec thành ticket: `depends_on` chỉ khi cần code của task kia, ticket nền nhỏ và rủi ro thấp. `docs/ops/pre-run-review.md` thêm dòng chú ý và dòng thông tin; mẫu danh sách chạy ghi các dòng đó.

### L-195. Phiên routine đứng 21 giờ khi tài khoản hết hạn mức; lịch của GitHub chạy thưa; `resume-check.py` không chặn hai lần kích hoạt gần nhau

- **Ngày, nguồn:** 2026-11-26, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #576
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Một phiên routine của app không có commit từ 2026-11-25 04:15 UTC vì tài khoản Claude của routine hết hạn mức. `resume-run` kích hoạt lại routine của cùng tài khoản ba lần (một lần gọi tay, hai lần theo lịch), mỗi lần in đường dẫn một phiên mới, nhưng không phiên nào đẩy commit. Phiên chỉ chạy tiếp khoảng 21 giờ sau, khi người đổi `ROUTINE_FIRE_URL`, `ROUTINE_FIRE_TOKEN` sang routine của tài khoản khác và gọi tay `resume-run`. Lịch của GitHub chạy thưa: sau khi `start-run` bật lịch lúc 03:14 UTC, `resume-run` (`23 * * * *`) chạy theo lịch lần đầu lúc 13:13 UTC, lần sau 22:37 UTC; `run-watchdog` (`7,37 * * * *`) chạy 13:23 và 22:40 UTC, nên issue `session-stalled` chỉ có nhờ người gọi tay. Tài liệu chưa nói cách chạy tiếp ngay khi tài khoản của routine hết hạn mức. Thêm một nguồn gọi `resume-run` (cron ngoài) để bù lịch thì có rủi ro mới: `resume-check.py` không xét lần kích hoạt gần nhất, nên hai lần gọi cách nhau ít phút khi phiên mới chưa đẩy commit đầu sẽ mở hai phiên; nhóm `concurrency` chung với `start-run` chỉ xếp hai lần gọi nối tiếp, không chặn lần sau.
- **Bằng chứng:** issue `session-stalled` VGL-Studio/diy-wallpaper-vgl#51 (chỉ mở được sau khi gọi tay `run-watchdog.yml`); bài học L-010 của app (PR VGL-Studio/diy-wallpaper-vgl#53). Ở app (ngoài repo): cron trên máy runner gọi `resume-run.yml` mỗi giờ ở phút khác lịch của GitHub, bỏ qua khi workflow đang tắt hay lần chạy gần nhất chưa quá 55 phút.
- **Đề xuất sửa:** (1) `scripts/resume-check.py` không kích hoạt lại khi `start-run` hay `resume-run` đã kích hoạt routine cho cùng danh sách trong 90 phút (giống chặn của `start-run`), để nhiều nguồn gọi không mở hai phiên. (2) `docs/ops/staging-and-runs.md`, mục 2.6 và 2.8: ghi lịch của GitHub không bảo đảm (có thể trễ nhiều giờ), kèm cách đặt cron ngoài trên máy runner tự host (ADR-0042) và cách kiểm lần chạy gần nhất. (3) Cùng mục: tài khoản của routine hết hạn mức mà cần chạy tiếp ngay thì dựng routine và môi trường giống hệt ở tài khoản khác, đổi `ROUTINE_FIRE_URL`, `ROUTINE_FIRE_TOKEN`, dừng phiên cũ, rồi gọi `resume-run` (trước hạn `RESUME_MAX_HOURS`) hay `start-run` có `force`.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #604 merge)
- **Áp dụng:** PR #604: cả ba đề xuất. `scripts/resume-check.py` không kích hoạt lại khi `start-run.yml` (job `fire <danh sách>`, bước "Kích hoạt routine") hay `resume-run.yml` (job `resume`, bước "Kích hoạt lại routine", chỉ tính lần sau `started_at`) đã kích hoạt routine cho danh sách đó trong 90 phút (`RESUME_FIRE_MINUTES`), kể cả khi lời gọi API trả lỗi hay job đỏ; không đọc được các lần chạy thì không tiếp tục phiên nào; test trong `scripts/tests/run.sh`, cả test giữ tên job và bước mà script đọc. `docs/ops/staging-and-runs.md` mục 2.6: chặn 90 phút (hai lần kích hoạt liền nhau cách khoảng 2 giờ), lịch của GitHub không bảo đảm, cron ngoài trên runner tự host chỉ gọi khi workflow đang bật, lệnh kiểm các lần chạy gần nhất, các bước chuyển routine sang tài khoản khác (`start-run` có `force`, hay `resume-run` sau 90 phút và trước 24 giờ; ghi chú ADR-0049); mục 2.8: lịch không bảo đảm, phút Actions của cron ngoài. `docs/auto-run.md` mục 4 ghi chặn 90 phút và dẫn tới mục 2.6.

### L-196. Maven Central trả 429 cho runner tự host nhưng PB-09 gộp nó với lỗi mạng ngắn

- **Ngày, nguồn:** 2026-11-26, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #577
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** `pr-check` trên runner tự host đỏ ở `scripts/check.sh`, nhiều module cùng lúc: `Could not GET '.../nativeruntime-dist-compat-1.0.19.jar'. Received status code 429 from server: Too Many Requests`. Lỗi 429 lặp từ lần chạy thứ 2 tới thứ 5 của một PR, kể cả khi phiên chạy tiếp 21 giờ sau; sau lần thứ 5 phiên kết thúc sớm với 1 trong 46 task. Runner theo `docs/ops/self-hosted-runner.md` chạy mỗi job trong container mới, không giữ `~/.gradle`; bộ nhớ đệm của `setup-gradle` đã khôi phục mà không chứa tệp này (159 MB), nên mỗi job tải lại từ cùng một địa chỉ IP, và một máy runner thường chạy CI cho nhiều app. PB-09 gộp 429 với 5xx và hết giờ, thử lại theo lịch 1 tới 15 phút rồi kết thúc phiên, trong khi giới hạn của Maven Central kéo dài hơn khoảng đó.
- **Bằng chứng:** lần chạy `pr-check` 45546313534 (PR #45 của app, 2026-11-25), 33 dòng `Could not GET` ở lần cuối; log có `Cache hit for: gradle-dependencies-v1-...` và `cache-read-only: true`; `curl -I` từ máy dev trả `200`, `content-length: 159144356`; mirror `maven-central.storage-download.googleapis.com` của Google có tệp. Bài học L-011, L-002 của app (PR VGL-Studio/diy-wallpaper-vgl#53).
- **Đề xuất sửa:** (1) Bảng tra lỗi: tách `status code 429` khỏi PB-09 thành dòng riêng, lịch dài hơn (ví dụ 5, 15, 30, 60 phút); hết lịch thì chờ người như L-193, không kết thúc phiên ngay. (2) Cân nhắc giảm số lần tải: mirror Maven Central trong `settings.gradle.kts` của mẫu, hay kho đệm dùng chung cho các container runner; kho đệm trên máy chủ cần đổi luật mạng của ADR-0042, vì container hiện không tới được máy chủ và mạng nội bộ.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #606 merge)
- **Áp dụng:** PR #606: đề xuất (1). Bảng tra lỗi có dòng PB-25 (`Received status code 429 from server`, `lich-thu-lai`, lịch 5, 15, 30, 60 phút với `GRADLE_REFRESH_DEPENDENCIES=true` hay chạy lại job đỏ, hết lịch thì chờ người theo `docs/auto-run.md` mục 3 với mọi task) đặt trước PB-09; PB-09 bỏ 429 khỏi mẫu; `scripts/tests/playbook/PB-25.log` chép dòng log thật, PB-09.log đổi thành 502; `docs/auto-run.md` bước 5 tách 429. Đề xuất (2) chưa làm: mirror Maven Central trong `settings.gradle.kts` hay kho đệm dùng chung cho runner tự host (đổi luật mạng của ADR-0042) cần một plan riêng; môi trường cloud đã tải qua mirror của Google nhờ `scripts/cloud-setup.sh`. PB-25 chưa vào `INFRA_PB` của `scripts/ui-test-verdict.sh` (tệp cổng, cần plan rủi ro Cao; PB-09 cũng chưa có ở đó).

### L-197. Agent con sửa file bằng lệnh shell bị bộ phân loại lệnh chặn, task dừng

- **Ngày, nguồn:** 2026-11-27, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #578
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Một phiên tự chạy mở bằng routine (chế độ auto). Bộ phân loại lệnh từ chối lệnh Bash của agent `implementer` năm lần, ở năm task: `python3` heredoc chèn một dòng vào file Kotlin ("Destructive or Unwanted Actions"); `perl -0pi -e` sửa tại chỗ ba file màn hình ("Undermining Oversight"); `python3` heredoc đọc, thay chuỗi rồi ghi lại một file test; `sed` ghi ra `/tmp` rồi `cat` vào file mới; một lệnh gộp `git add`, `git commit` và `scripts/check.sh`. Phiên chính không chạy lại lệnh bị từ chối dưới dạng khác, nên mỗi lần là một task dừng: 5 task dừng, 8 task bị bỏ qua vì phụ thuộc, và code bước 4 của một task (31 file, test xanh) nằm ngoài git khi phiên kết thúc. Sau khi phiên dặn agent con chỉ dùng Write, Edit, bốn task sau chạy hết, không lệnh nào bị từ chối. Lời giao tối thiểu chỉ nói viết script dài và sửa từng test tại chỗ bằng công cụ ghi, sửa tệp; chưa nói sửa file nguồn hay tạo file mới bằng shell, chưa nói gộp lệnh `git` với `check.sh`. 11 trong 26 plan còn lại của app tự ghi `perl -pi` hay `sed -i` cho bước code hay đột biến đối chứng.
- **Bằng chứng:** nhật ký plan của năm task trong RUN-20261126-01 của app (nguyên văn lệnh bị từ chối và lý do); bài học L-012 của app, áp dụng ở app bằng PR VGL-Studio/diy-wallpaper-vgl#79 (ý mới trong `CLAUDE.md` mục Quy ước code, viết lại ý của `docs/CLAUDE.md` mục Khi viết plan).
- **Đề xuất sửa:** (1) `.claude/agents/implementer.md`: tự viết hay sửa nội dung chữ của tệp trong repo thì dùng Write, Edit, không dùng lệnh shell ghi file (`perl -pi`, `sed -i`, `python` hay `cat` ghi ra file, chuyển hướng hay `tee` vào file của repo); không áp cho lệnh Gradle, script của repo, lệnh git và chép file nhị phân; plan ghi thay đổi bằng `perl -pi` hay `sed -i` thì làm đúng thay đổi đó bằng công cụ sửa tệp, không tính là lệch; `git add`, `git commit`, `scripts/check.sh` mỗi lệnh một lần gọi công cụ. (2) `docs/auto-run.md`, nội dung giao việc tối thiểu: mở rộng ý sửa từng test tại chỗ bằng công cụ sửa tệp ra mọi file, thêm ý gọi riêng ba lệnh trên. (3) `docs/CLAUDE.md` mục Khi viết plan, mẫu plan và `scripts/plan-check.py`: plan không ghi bước code hay đột biến đối chứng bằng `perl -pi`, `sed -i`, mà mô tả thay đổi (tệp, chữ cũ, chữ mới); `plan-check.py` có thể báo chú ý khi plan có các lệnh đó.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #603 merge)
- **Áp dụng:** PR #603: cả ba đề xuất. `CLAUDE.md` mục Quy ước code và `.claude/agents/implementer.md`: tự viết hay sửa nội dung chữ của tệp trong repo thì dùng Write, Edit, không dùng lệnh shell ghi file; ngoại lệ là lệnh Gradle, script của repo, lệnh git, chép file nhị phân; thay đổi hay đột biến đối chứng mà plan ghi bằng `perl -pi`, `sed -i` làm bằng công cụ sửa tệp, không tính là lệch; `git add`, `git commit`, `scripts/check.sh` mỗi lệnh một lần gọi công cụ. `docs/auto-run.md`, nội dung giao việc tối thiểu, mở rộng ý sửa tại chỗ bằng công cụ sửa tệp ra mọi tệp và thêm ý gọi riêng ba lệnh. `docs/CLAUDE.md` mục Khi viết plan và `docs/templates/plan.md` (mục 3.1, chú thích mục 4): bước code hay đột biến đối chứng mô tả bằng tệp, chữ cũ nguyên văn, chữ mới, thay cho lời dặn dùng `perl -pi -e`. `scripts/plan-check.py` quy tắc 15: plan `draft` hay `approved` có lệnh sửa tệp tại chỗ của perl hay sed thì báo chú ý, nêu từng lệnh; test trong `scripts/tests/run.sh`.

### L-198. `ui-test` của `main-guard` coi app bị giết theo Google Play services là test chập chờn

- **Ngày, nguồn:** 2026-11-27, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #579
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Bốn lần trong một ngày, `main-guard` đỏ ở job `ui-test` lần chạy đầu và xanh khi chạy lại: test mở app báo "Instrumentation run failed due to Process crashed". Cả bốn lần `logcat-first.txt` có đúng một nguyên nhân: `ActivityManager: Killing <pid>:<gói của app>/... (adj 0): depends on provider com.google.android.gms/.fonts.provider.FontsProvider in dying proc com.google.android.gms.persistent`. Emulator vừa khởi động thì Google Play services tự cập nhật hay khởi động lại, và Android giết mọi app đang giữ provider phông chữ của nó (code app không gọi provider này; nhiều khả năng do `androidx.emoji2` tải phông emoji). Đây là lỗi môi trường, nhưng `main-guard` coi là test chập chờn: mở hay cập nhật issue `flaky` và chạy lại job, mỗi lần tốn vài phút, và issue `flaky` lẫn lỗi môi trường với test chập chờn thật. `scripts/device-scenario.py` đã nhận ra đúng dòng này (`KILLED_WITH`, `docs/ops/test-sessions.md`) và chạy lại kịch bản, nhưng job `ui-test` chưa dùng.
- **Bằng chứng:** issue `flaky` VGL-Studio/diy-wallpaper-vgl#59; lần chạy 45766053988, 45784837301, 45844772123, 45891348036 ngày 2026-11-26 (artifact `ui-test-report`, tệp `logcat-first.txt`).
- **Đề xuất sửa:** (1) `main-guard.yml`, job `ui-test`: lần chạy đầu đỏ mà `logcat-first.txt` có dòng `Killing ... <gói của app> ... depends on provider ... in dying proc ...` thì coi là lỗi môi trường: chạy lại như hiện nay nhưng không mở hay cập nhật issue `flaky`, ghi vào tóm tắt job; dùng chung biểu thức với `device-scenario.py`. (2) Hoặc trước khi chạy test, chờ Play services ổn định sau khi emulator khởi động (tiến trình `com.google.android.gms.persistent` không còn khởi động lại trong một khoảng ngắn). (3) Thêm một dòng bảng tra lỗi cho mẫu log này, kèm tệp log thật.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #598 merge)
- **Áp dụng:** PR #598: đề xuất (1) và (3). `scripts/ui-test-verdict.sh` nạp chung `KILLED_WITH` của `scripts/device-scenario.py`; lần đầu đỏ chỉ vì hệ thống giết app theo một tiến trình đang chết (app không tự dừng, nhiều nhất một test đỏ, log Gradle có `Process crashed`) không tính là đỏ thật: chạy lại xanh thì `green`, không mở hay cập nhật issue `flaky`; chạy lại đỏ vì hạ tầng thì `infra`; lần cuối bị giết vẫn `red`, lý do nêu PB-24. Bước phân loại của `main-guard.yml` ghi kết luận và lý do vào tóm tắt job. Dòng PB-24 trong `docs/ops/failure-playbook.md` kèm tệp log thật `scripts/tests/playbook/PB-24.log`; `scripts/device-scenario.py` vào `UI_PATHS` của `scripts/ui-test-needed.sh`; test K1 tới K13 trong `scripts/tests/run.sh`. Đề xuất (2) (chờ Play services ổn định) không làm.

### L-199. `:core:ads` không có hàm hỏi trước thanh quảng cáo đáy và ô native có hiện không

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #583
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** Một màn của app phải giữ chỗ cho thanh quảng cáo đáy trước khi thanh được dựng, để bố cục không nhảy, nhưng `:core:ads` không có cách hỏi "thanh của vị trí này có hiện không" mà không dựng thanh. Một màn khác là pager tự xếp trang: trang quảng cáo chỉ được thêm khi pool có sẵn quảng cáo, mà `NativeAdCell` chỉ trả lời bằng cách vẽ hay không vẽ, nên pager không biết trước có nên thêm trang. App thêm hai hàm chỉ đọc vào `BottomAdBar.kt` và `NativeAdCell.kt`, là file của mẫu: không về mẫu thì đợt đồng bộ có xung đột ở hai tệp này sẽ xóa hai hàm và feature của app hỏng biên dịch.
- **Bằng chứng:** PR VGL-Studio/diy-wallpaper-vgl#132 (commit `a08730c9`, `rememberBottomAdBarAllowed`) và VGL-Studio/diy-wallpaper-vgl#140 (commit `2e8a3a3c`, `rememberNativeAdCellReady`); test `BottomAdBarAllowedTest.kt`, `NativeAdCellTest.kt`; rà soát độc lập của task ở app đề xuất đưa hàm về mẫu, `docs/ops/ads-guide.md` chưa nhắc.
- **Đề xuất sửa:** đưa hai hàm vào `:core:ads`, bỏ vị trí riêng của app và tên gói trong test, ghi vào `docs/ops/ads-guide.md`. (1) `rememberBottomAdBarAllowed(placement): Boolean?`: đồng ý quảng cáo, khóa `is_show_<mã>` và có mã đơn vị cho khe mà thanh vẽ (native nhỏ khi `is_show_native_bottom`, banner khi không); `null` tới khi khóa có giá trị đầu (như thanh, MC-12); `false` khi không có `AdsController` (test, preview); chỉ đọc, không nạp, không ghi sự kiện; chỉ nhận vị trí native nhỏ. (2) `rememberNativeAdCellReady(placement): Boolean`: quảng cáo được phép và pool có quảng cáo rảnh, đọc mỗi 500 ms khi được phép; `false` khi không có controller; chỉ đọc, không tạo pool, không giữ quảng cáo; định dạng khác ô thì `IllegalArgumentException` như `NativeAdCell`. Cùng kiểu với hàm hỏi pool (issue #444) và hàm hỏi rewarded (issue #519) mẫu đã nhận.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #593 merge)
- **Áp dụng:** PR #593: cả hai hàm. (1) `rememberBottomAdBarAllowed(placement): Boolean?` trong `BottomAdBar.kt`, chỉ nhận vị trí native nhỏ: `true` khi có đồng ý, khóa `is_show_<mã>` bật và có mã đơn vị cho khe mà thanh vẽ; `null` tới khi khóa có giá trị đầu (MC-12); `false` khi không có `AdsController`; chỉ đọc. (2) `rememberNativeAdCellReady(placement): Boolean` trong `NativeAdCell.kt`: quảng cáo được phép và pool có quảng cáo rảnh, đọc lại mỗi 500 ms; không tạo pool; khác đề xuất: mỗi lần đọc có thể nạp bù như lưới (`docs/ops/ads-guide.md` mục 5); định dạng khác ô thì `IllegalArgumentException`. Test `BottomAdBarAllowedTest`, `NativeAdCellTest`; `docs/ops/ads-guide.md` mục 5. Vị trí của app trong test thay bằng vị trí có sẵn của mẫu.

### L-200. Phiên mở `local` trên máy dev: máy yếu không chạy hết test, `resume-run` có thể mở phiên thứ hai, máy ngủ giữa chừng

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #585
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** (1) Máy Mac 16 GB chạy test mọi module hơn 4,5 giờ, dùng swap, ba test hết giờ chờ vì máy chậm trong khi CI xanh. Dev quyết máy chỉ test module của task, CI kiểm toàn bộ; quy trình chưa có chế độ này nên mỗi phiên con được giao lại bằng lời. (2) Phiên `local` giữ danh sách `running` 49 giờ, có lúc không commit hơn 90 phút, nên `resume-run.yml` sẽ mở một routine thứ hai trên cùng danh sách. Lịch bị tắt tay suốt phiên, `status-page` bật lại sau mỗi lần merge tài liệu, trong khi `auto-run.md` mục 4 dặn không tắt `resume-run`. (3) Máy ngủ ban đêm khi phiên con đang chạy test bước 4: phiên con bị ngắt sau commit code, 12 giờ không đẩy, mất một phần kết quả và bước đối chứng không xác nhận được.
- **Bằng chứng:** RUN-20261203-01, RUN-20261206-01 của app; issue `session-stalled` VGL-Studio/diy-wallpaper-vgl#129, VGL-Studio/diy-wallpaper-vgl#144; bài học L-017, L-021, L-022 của app.
- **Đề xuất sửa:** (1) Chế độ "kiểm bằng CI" cho phiên `local` trên máy yếu: đẩy riêng commit test, chờ `pr-check` thấy test mới đỏ đúng lý do, rồi đẩy commit code; `local-setup.sh --check` gợi ý chế độ này khi RAM dưới ngưỡng. (2) `scripts/resume-check.py` bỏ qua danh sách mở `local` (trường `opened_as: local` hay dòng cách mở thật ở mục Kiểm tra đầu phiên); `auto-run.md` mục 4 ghi cách xử lý. (3) Phiên `local` trên macOS chạy dưới `caffeinate -dimsu` (hay cắm điện, tắt ngủ) suốt lúc danh sách `running`; mục Kiểm tra đầu phiên có dòng xác nhận. Tài liệu chạm tới: `docs/auto-run.md` (mục 2, mục 4, bước 3 và 5), `docs/ops/session-capabilities.md` (dòng `local`).
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #604 merge)
- **Áp dụng:** PR #604: cả ba đề xuất. (1) `docs/auto-run.md` mục 2 có dòng chọn chế độ kiểm của phiên `local`; ý Kiểm bằng CI ở bước 3 và 5: máy chỉ chạy test của module trong mục 3.2 (cùng `ktlintCheck`, `scripts/tests/run.sh` khi task đổi `scripts/`), đẩy riêng commit test, mở PR không nháp và chờ `pr-check` của commit test đỏ đúng lý do, rồi đẩy commit code và chờ `pr-check` trước rà soát độc lập; quy tắc mỗi lúc một lệnh Gradle giữ nguyên. `scripts/local-setup.sh --check` in dòng `GỢI Ý` về chế độ này khi máy dưới 24 GB RAM (`CI_CHECK_BELOW_GB`), không làm lệnh đỏ. (2) Trường `opened_as` (cách mở thật, phiên ghi trên nhánh báo cáo ở đầu phiên và khi tiếp tục; `docs/templates/run.md`); `scripts/resume-check.py` không tiếp tục danh sách có `opened_as: local` (không có thì `open_with: local`); `docs/auto-run.md` mục 4, đoạn Phiên `local`: không tắt lịch `resume-run`, cách mở lại hay chuyển sang routine; `docs/ops/session-capabilities.md` dòng `local` và `auto-resume`. (3) `docs/auto-run.md` mục 2: phiên `local` chạy trên máy không ngủ (cắm điện, Claude Code mở bằng `caffeinate -dimsu claude` trên macOS, `systemd-inhibit` trên Linux), dòng xác nhận ở mục Kiểm tra đầu phiên của mẫu danh sách chạy; phiên không tự chạy `caffeinate`.

### L-201. Commit test có screenshot test của ảnh chuẩn mới làm CI dừng ở bước kiểm thiếu ảnh, nên không có bằng chứng test viết trước đỏ

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #586
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Commit test có screenshot test của ảnh mới làm `scripts/check.sh` dừng ở bước kiểm thiếu ảnh, trước khi chạy test, nên khi bằng chứng lấy từ CI thì test viết trước chỉ được kết luận đỏ bằng đọc mã. Một task đẩy commit test cùng commit code nên không có lần chạy nào trên commit test. Hai task khác thêm ảnh giữ chỗ (bản sao một ảnh có sẵn) trong lượt CI đầu: CI chạy hết test, test mới đỏ đúng lý do, ảnh giữ chỗ đỏ; rồi ảnh `_actual.png` do CI Linux vẽ thay ảnh giữ chỗ.
- **Bằng chứng:** RUN-20261203-01 của app (commit `718606f`, `7bc713a`; cách ảnh giữ chỗ ở hai task sau); bài học L-018 của app.
- **Đề xuất sửa:** chọn một: `scripts/check.sh` vẫn chạy test khi thiếu ảnh rồi mới báo lỗi; hoặc ghi cách ảnh giữ chỗ vào `docs/auto-run.md` bước 3 (và `CLAUDE.md` mục Lệnh, phần ảnh chuẩn). Cả hai cách đều nhắc không đẩy commit test cùng commit code khi bằng chứng test viết trước lấy từ CI.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #599 merge)
- **Áp dụng:** PR #599: trên CI, `scripts/check.sh` vẫn kiểm ảnh module thiếu ảnh, chạy hết cổng rồi mới báo từng ảnh thiếu kèm đường dẫn `_actual.png` trong artifact `build-and-test-reports` và luôn thoát 1; test T1 tới T7 trong `scripts/tests/run.sh` với `gradlew` giả, hai đột biến đối chứng; `docs/auto-run.md` bước 3 (ngoại lệ đẩy commit test một mình và chờ `pr-check` của nó khi bằng chứng đỏ lấy từ CI, ảnh chuẩn mới lấy từ `_actual.png` của lần chạy commit code, không thêm ảnh giữ chỗ), lời giao tối thiểu cho phiên con, bảng bước 5; `CLAUDE.md` mục Lệnh.

### L-202. CI và script: thời hạn `pr-check`, `captureRoboImage(` trong chú thích, đích điều hướng có tham số enum bị R8 bỏ, `check.sh` nền cùng phiên con

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #587
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Bốn lỗi ở tệp của mẫu, không theo nghiệp vụ. (1) Job `build-and-test` của `pr-check` có `timeout-minutes: 45`; cổng chất lượng mất 30 tới 34 phút, build bản release thêm 10 tới 15 phút, nên PR đổi tệp build bị hủy vì hết giờ; hai PR để mở và 42 task phụ thuộc bị bỏ qua (L-193). Cách xử lý của PB-16 lệch `auto-run.md` mục Tiếp tục task đã dừng. (2) `check.sh` đếm `captureRoboImage(` cả trong KDoc nên đỏ giả. (3) Đích điều hướng có tham số enum bị R8 bỏ lớp (`IllegalArgumentException: Cannot find class with name ...`, 10 crash); `pr-check` không build bản release vì PR không đổi tệp build, `ui-test` chạy bản không rút gọn, chỉ phiên thử trên máy cuối phiên thấy. (4) `check.sh` chạy nền ở worktree riêng bị dừng ("Gradle build daemon disappeared unexpectedly") khi chạy cùng phiên con đầu tiên.
- **Bằng chứng:** lần chạy `pr-check` 45184632414, 45271778351, 45301795860 (hết giờ); RUN-20261120-01, RUN-20261127-01 của app; bài học L-001, L-004, L-008, L-016 của app.
- **Đề xuất sửa:** (1) Tăng `timeout-minutes` hay tách bước build bản release thành job riêng; mẫu danh sách chạy ghi thời gian cổng chất lượng; sửa PB-16 cho khớp `auto-run.md`. (2) `check.sh` bỏ qua dòng chú thích (`//`, `*`) khi đếm `captureRoboImage(`. (3) `docs/CLAUDE.md` mục Khi viết plan: plan thêm đích có tham số enum hay lớp tự viết ghi `@Keep` hay luật giữ lớp; CI build bản release khi PR thêm hay đổi đích `@Serializable`, hay `ui-test` chạy bản đã qua R8. (4) `docs/auto-run.md` mục Giao bước 3 đến 5: không chạy `check.sh` nền cùng lúc với phiên con chạy Gradle, hoặc giới hạn bộ nhớ Gradle của một trong hai.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #600 và PR #602 merge)
- **Áp dụng:** (1) PR #600: job `build-and-test` của `pr-check.yml` có `timeout-minutes: 90`, bằng job `guard` của `main-guard.yml`; mẫu danh sách chạy `docs/templates/run.md` ghi thời gian bước cổng chất lượng và bước build bản release của `pr-check`; PB-16 của `docs/ops/failure-playbook.md` khớp `auto-run.md` mục Tiếp tục task đã dừng. (2) PR #600: `scripts/check.sh` không đếm dòng chú thích (`//`, `/*`, dòng KDoc, `*/`) khi đếm lời gọi `captureRoboImage(` và đòi ảnh chuẩn; test trong `scripts/tests/run.sh`; bảng bước 5 của `docs/auto-run.md`. (3) PR #602: `scripts/nav-keep-check.py` báo lớp enum làm tham số của đích `composable`, `dialog`, `navigation` (cả `List<...>` và kiểu nullable) mà thiếu `@Keep`, đọc mọi tập nguồn vào bản build, trừ tập nguồn test; test K1 tới K7 trong `scripts/tests/run.sh`, câu cuối chạy script trên chính repo nên cổng chất lượng của app đỏ khi đích mới thiếu `@Keep`; `CLAUDE.md` bước 6 của Viết một feature mới và mục Lệnh; `docs/CLAUDE.md` mục Khi viết plan. Theo quyết định của người duyệt plan T-114 (mục 8), không làm: CI build bản release khi đổi đích (build R8 vẫn qua khi thiếu `@Keep`), `ui-test` chạy bản đã qua R8 (để ticket riêng khi gặp lỗi R8 lúc chạy lần nữa), luật `-keep` trong tệp `.pro`, tham số kiểu lớp tự viết. (4) PR #600: `docs/auto-run.md` mục Giao bước 3 đến 5 (mỗi lúc một lệnh Gradle trong phiên, tính cả phiên chính và mọi phiên con) và mục Kiểm tra build ở chế độ nền (chưa giao bước 3 đến 5 cho phiên con khi `check.sh` đầu phiên chưa xong); PB-21.

### L-203. Viết plan và giao phiên con: test vừa khung, cửa sổ hộp thoại trên Robolectric, phương án dự phòng, task cỡ L, số đo trong plan

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #588
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** Năm điểm về cách viết plan và giao việc. (1) `CatalogPage` của `:core:designsystem` là `Column` cao có giới hạn: nội dung cao hơn khung thì hàng cuối bị ép chứ không tràn, nên test "mọi phần nằm trong khung" vẫn xanh; rà soát bắt ở sáu task, mỗi lần 15 tới 30 phút. (2) Robolectric không thu hẹp cửa sổ hộp thoại `WRAP_CONTENT`, nên đột biến đối chứng `usePlatformDefaultWidth = true` vẫn xanh. (3) Phiên con chuyển sang phương án dự phòng khi chưa gặp điều kiện chuyển (test đều qua nhưng màu viền sai thiết kế); task dừng, ba task bị bỏ qua. Mẫu plan đã có mục 3.4 và điều kiện chuyển, lời giao chưa dặn phiên con. (4) Task cỡ L hay bộ 80 tới 110 test làm phiên con chạm giới hạn 200k token, nối 3 tới 4 agent; một lần code được viết trước test. (5) Số đo trong plan lệch thiết kế hay code thật làm task dừng (lệch 10 dp, gradient lệch 5 tới 12 mỗi kênh màu, số tính tay sai).
- **Bằng chứng:** RUN-20261120-01, RUN-20261126-01, RUN-20261127-01 của app; bài học L-003, L-005, L-007, L-014, L-015 của app.
- **Đề xuất sửa:** (1) Test vừa khung kiểm từng phần giữ cỡ tự nhiên, hoặc `CatalogPage` đo không giới hạn chiều cao để tràn lộ ra. (2) `CLAUDE.md` mục Viết một feature mới: test về cỡ cửa sổ hộp thoại không dựa vào bề rộng đo trên Robolectric; đối chứng về cỡ cửa sổ chạy thử trước khi duyệt. (3) `docs/auto-run.md` mục Giao bước 3 đến 5: chỉ chuyển sang phương án dự phòng khi gặp đúng điều kiện; thấy cách chính sai mà chưa gặp điều kiện thì dừng và báo; điều kiện chuyển dựa vào test đo đúng tiêu chí có rủi ro (ví dụ màu trên ảnh vẽ ra). (4) `docs/CLAUDE.md` mục Khi viết plan: plan cỡ L tách hai ticket (logic, giao diện); lời giao nhắc "test trước code" ở đầu và sau mỗi lần bàn giao. (5) Mỗi số đo suy từ thiết kế hay công thức được thử trên code thật bằng một test tạm; plan ghi nguồn số và lệnh đo.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #605 merge)
- **Áp dụng:** PR #605. (1) `CatalogPage` của `:core:designsystem` đo nội dung không giới hạn chiều cao (`wrapContentHeight(unbounded = true)`), nên trang cao hơn khung tràn qua mép dưới thay vì ép hàng cuối; `CatalogPageLayoutTest` kiểm trang cao giữ cỡ tự nhiên của hàng cuối và mỗi trang catalog có sẵn vừa khung; ảnh chuẩn catalog không đổi. `CLAUDE.md` bước 10 của Viết một feature mới: test vừa khung kèm câu kiểm từng phần giữ cỡ tự nhiên. (2) `CLAUDE.md` bước 10: test cỡ cửa sổ hộp thoại đọc `window.attributes.width` của `ShadowDialog.getLatestDialog()`, không đo bề rộng nội dung; `docs/CLAUDE.md` mục Khi viết plan: đột biến đối chứng về cỡ cửa sổ chạy thử trước khi duyệt. (3) `docs/auto-run.md` mục Giao bước 3 đến 5 (lời giao) và bước 4: chỉ chuyển sang phương án dự phòng khi gặp đúng điều kiện chuyển, phương án chính sai mà chưa gặp điều kiện thì dừng và báo; `docs/CLAUDE.md` mục Khi viết plan và mục 3.4 của mẫu plan: điều kiện chuyển dựa vào test đo đúng tiêu chí có rủi ro. (4) `docs/CLAUDE.md` mục Khi tách spec thành ticket và chú thích cỡ của mẫu ticket: ticket cỡ L có cả logic và giao diện, hay dự kiến từ khoảng 80 test, tách hai ticket; `docs/auto-run.md` mục Giao bước 3 đến 5: dòng nhắc test viết trước ngay sau dòng `Task:`, lời giao sau Bàn giao nói commit test đã có chưa theo `git log` và nhắc lại dòng đó. (5) `docs/CLAUDE.md` mục Khi viết plan và chú thích mục 4 của mẫu plan: số đo ghi nguồn, thử trên code thật bằng test tạm, ghi lệnh đo ở mục 4.1, số tính tay kiểm bằng một lệnh, số dựa vào phần chưa merge thì test đọc lúc chạy.

### L-204. Đổi tên gói sau khi tạo app không có hướng dẫn; `applicationId`, gói Kotlin, `package=` và `STAGING_APPLICATION_ID` phải đổi cùng đợt

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #589
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Tên gói trên Play phải khác tên lúc tạo app. `new-app.sh` dùng một tên cho cả `applicationId` và gói Kotlin, và mẫu không có hướng dẫn đổi tên gói sau khi tạo. Đổi riêng `applicationId` buộc app sửa hai tệp của mẫu: `STAGING_APPLICATION_ID` trong `staging.yml` và câu ở `docs/ops/staging-and-runs.md` mục 1.1. `template-sync.sh` đổi tên gói của mẫu sang `package=` trong mọi tệp văn bản; trong lúc `applicationId` khác `package=`, đợt đồng bộ mà mẫu sửa gần dòng `STAGING_APPLICATION_ID` sẽ xung đột, và cách gộp "lấy bản mẫu" trả về tên cũ, làm bước phát staging tải lên sai app Firebase. Giá trị này không có trong bảng mục 6 của `docs/ops/to-app.md`. App phải tự tìm cách làm trọn: hai ticket, một đổi `applicationId`, một đổi gói Kotlin (khoảng 1300 tệp `.kt`, 21 `build.gradle.kts`) và `package=`.
- **Bằng chứng:** PR VGL-Studio/diy-wallpaper-vgl#150 (đổi `applicationId`, merge 2026-12-08, gói Kotlin giữ nguyên); plan đổi gói Kotlin của app (chưa làm).
- **Đề xuất sửa:** (1) `docs/ops/to-app.md` (hay `docs/ops/new-app.md`) thêm mục "Đổi tên gói sau khi tạo app": đổi `applicationId`, gói Kotlin và namespace, `package=` của `docs/template-sync.txt` và `STAGING_APPLICATION_ID` trong cùng một đợt (hay liền nhau, không có đợt đồng bộ ở giữa); Firebase staging cần app Android mới `<applicationId>.staging`. (2) Thêm dòng `STAGING_APPLICATION_ID` vào bảng mục 6 của `to-app.md` cho lúc `applicationId` và `package=` khác nhau. (3) Dài hạn: `staging.yml` đọc `applicationId` từ một chỗ của app thay vì ghi cứng.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; người phụ trách Nhật chọn phần tài liệu, 2026-12-10: "#589 làm phần tài liệu"; PR #612 merge)
- **Áp dụng:** PR #612: đề xuất (1) và (2). `docs/ops/to-app.md` mục 8 mới "Đổi tên gói sau khi tạo app": các chỗ phải đổi cùng đợt (`applicationId`, gói Kotlin và namespace, `package=` của `docs/template-sync.txt`, `STAGING_APPLICATION_ID`), app Firebase staging mới `<applicationId>.staging`; bảng mục 6 có dòng `STAGING_APPLICATION_ID`; `docs/ops/new-app.md` dẫn tới mục 8. Chưa làm: (3) `staging.yml` đọc `applicationId` từ app, vì phải sửa `.github/` qua plan rủi ro cao.

### L-205. `PrivacyOptionsButton` của `:core:ads` không cho feature tự vẽ dòng đổi lựa chọn quảng cáo, và mở form cả khi không còn cần

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #590
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** `PrivacyOptionsButton` của mẫu chỉ vẽ một `TextButton` có sẵn. Màn Cài đặt của app cần một dòng theo thiết kế riêng (biểu tượng, chữ, đường kẻ), chỉ hiện khi UMP đòi điểm vào, nên app phải tự đọc `privacyOptionsRequired` hay sửa `AdSlot.kt` của mẫu. Ngoài ra nút của mẫu mở form cả khi trạng thái vừa đổi sang không cần, và UMP trả `INVALID_OPERATION` khi gọi sai lúc. App đã sửa trong `AdSlot.kt`, là file của mẫu, nên cần đưa về trước đợt đồng bộ.
- **Bằng chứng:** PR VGL-Studio/diy-wallpaper-vgl#17 (dòng Privacy options dùng chung trong `:core:ads`), test `PrivacyOptionsEntryTest.kt`; đọc code bằng `gh api repos/VGL-Studio/diy-wallpaper-vgl/contents/<đường dẫn AdSlot.kt và PrivacyOptionsEntryTest.kt>`.
- **Đề xuất sửa:** đưa vào `:core:ads`: `PrivacyOptionsEntry(content: @Composable (openForm) -> Unit)`, feature tự vẽ dòng, `content` chỉ được vẽ khi UMP đòi điểm vào; không có `AdsController` hay activity (test, preview) thì không vẽ gì, nên màn nhận phần này qua tham số composable như ô quảng cáo. Cổng được đọc lại lúc chạm: chỉ mở form khi vẫn còn cần, không thì ghi log `Privacy options tap ignored: not required`. `PrivacyOptionsButton` giữ nguyên chữ ký, vẽ bằng `PrivacyOptionsEntry`. Ghi vào `docs/ops/ads-guide.md`.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #593 merge)
- **Áp dụng:** PR #593: `PrivacyOptionsEntry(content: @Composable (openForm) -> Unit)` trong `AdSlot.kt`, chỉ vẽ khi UMP đòi điểm vào; cổng đọc lại lúc chạm, không còn cần thì không mở form và ghi log `Privacy options tap ignored: not required`; `PrivacyOptionsButton` giữ nguyên chữ ký, vẽ bằng `PrivacyOptionsEntry`. Test `PrivacyOptionsEntryTest`; `docs/ops/ads-guide.md`. Cổng lúc chạm đọc giá trị bộ điều phối đồng ý đang giữ, không hỏi lại UMP.

### L-206. Giá trị riêng của app phải ghi vào file của mẫu: ngân sách kịch bản emulator, file R2 bắt buộc

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #591
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** App phải sửa file của mẫu chỉ để đặt giá trị riêng của mình: ngân sách mặc định của kịch bản emulator lớn hơn 600 giây vì kịch bản của app chạy lâu hơn (`scripts/device-session.sh`, `scripts/device-scenario.py`, `docs/ops/test-sessions.md`), và một dòng file R2 của app trong `docs/ops/required-assets.txt`. Đợt đồng bộ sau sẽ xung đột ở các dòng đó, và cách gộp "lấy bản mẫu" trả ngân sách về 600 giây (kịch bản của app hết giờ trên emulator) và làm mất file R2 bắt buộc của app khỏi `setup-check.sh`.
- **Bằng chứng:** PR VGL-Studio/diy-wallpaper-vgl#13 (ngân sách kịch bản), VGL-Studio/diy-wallpaper-vgl#115 (file R2 bắt buộc).
- **Đề xuất sửa:** (1) Ngân sách kịch bản: đọc mặc định từ một file chỉ của app (ví dụ cạnh `scripts/runners-app.conf`, hay một khóa trong `docs/template-sync.txt`), hoặc để plan, kịch bản khai báo thời gian của mình; mẫu giữ 600 giây khi app không khai báo. (2) File R2 bắt buộc: tách danh sách của mẫu và của app (ví dụ `docs/ops/required-assets-app.txt` chỉ của app), `setup-check.sh` đọc cả hai. (3) Ghi các file chỉ của app này vào bảng mục 2 (và mục 6 nếu cần) của `docs/ops/to-app.md`.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #594 merge)
- **Áp dụng:** PR #594: đề xuất (1) và (3). Ngân sách kịch bản đặt trong tệp chỉ của app `scripts/device-scenarios-app.conf` (khóa `DEVICE_SCENARIOS_BUDGET`); biến môi trường thắng tệp, không có tệp thì `DEFAULT_BUDGET` của `scripts/device-scenario.py`; giá trị sai thì dừng; `scripts/device-scenario.py budget` là chỗ đọc duy nhất, `device-session.sh` dùng số đó. ADR-0051 hợp nhất thay ADR-0032 và ADR-0050, chỉ đổi L1. `docs/ops/to-app.md` mục 2 xếp tệp mới vào loại "Chỉ của app", mục 6 mô tả tệp; `docs/ops/test-sessions.md` mục 5. Đề xuất (2) không làm theo quyết định của dev tuanldas ở PR #594: `docs/ops/required-assets.txt` đã thuộc loại "Không bao giờ đồng bộ" của `template-sync.sh`, nên dòng R2 của app không mất khi đồng bộ.

### L-207. Chạy song song các task độc lập trong một phiên tự chạy: chia nhóm, kiểm danh sách và thực thi

- **Ngày, nguồn:** 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #584 (phần thực thi); 2026-11-18, app Photune (`VGL-App/photo-video-maker-with-music`), issue #554 (phần chia làn và kiểm danh sách)
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** Quy tắc cho làm lần lượt từng task, trong khi phần lớn thời gian phiên là chờ CI. Issue #554 (Photune) đề xuất `run-check.py --lanes N` và quy tắc kiểm dấu làn; số đo trên danh sách thật của Photune cho thấy hầu như không chia được (5 trong 6 danh sách chỉ 1 nhóm, quan hệ "chung tệp ở mục 3.2" gom 35/36 ticket qua `strings.xml`, ViewModel của feature màn chính), nên dự án mẫu để sau (2026-11-20), chờ khi danh sách thật chia được hay có quyết định làm phiên chạy theo làn; bình luận quyết định đó còn ghi ba câu hỏi thiết kế mở: `.github/` và `scripts/` là một tài nguyên hay hai, mẫu tệp build để rộng (mọi module) hay hẹp, lệnh chia nằm trong `run-check.py` hay một script riêng. Pocawall có cả hai: hai phiên đã làm song song và ghi là lệch. Một phiên mở PR bốn task trong cùng một giờ, merge khác thứ tự danh sách, `main-guard` xanh. Phiên sau có 4 trong 7 task độc lập (khác module, không chung file ở mục 3.2), bốn phiên con làm bước 3 cùng lúc, merge theo thứ tự danh sách, `main-guard` xanh, cả danh sách khoảng 22 giờ. Hai phiên quyết khác nhau về thứ tự merge vì không có quy tắc. `token-usage.py mark` chỉ giữ một task đang làm, nên phần điều phối bốn task dồn vào một dòng (lệch ước tính từ 0,5 tới 4,4 lần); `report --run` còn gộp token của việc soạn plan song song trên cùng máy vào phiên (27,0M, bỏ bằng tay).
- **Bằng chứng:** issue #554 (PR #165 của Photune, plan chia làn bản 2, ADR-1030 của Photune; bình luận quyết định để sau 2026-11-20; bình luận số đo của Pocawall); issue #584; báo cáo phiên RUN-20261203-01, RUN-20261206-01 của Pocawall (bảng lệch so với quy trình, mục Số liệu token); bài học L-020, L-024 và ADR-1006 (`accepted`) của Pocawall, PR VGL-Studio/diy-wallpaper-vgl#151.
- **Đề xuất sửa:** (1) Chia nhóm và kiểm danh sách (#554): `scripts/run-check.py --lanes N` (N là 2 hay 3) chia ticket thành nhóm theo các quan hệ buộc cùng nhóm: `depends_on` bắc cầu; chung tệp ở mục 3.2 của plan; cùng tạo một tệp hay plan nhắc tệp mà plan kia tạo; câu thứ tự hay "không chạy song song" ở mục 6; tài nguyên chỉ một task được giữ (lược đồ dữ liệu, `gradle/libs.versions.toml` và tệp build, vỏ app và manifest, tệp khai báo vị trí quảng cáo, `.github/` cùng `scripts/`, thiết kế của cùng feature). Cùng đầu vào cho cùng kết quả; in số nhóm, nhóm lớn nhất, tổng `token_estimate` mỗi nhóm. Danh sách ghi nhóm song song thì `run-check.py` báo lỗi khi có quá 3 nhóm, hay khi hai ticket có quan hệ buộc cùng nhóm mà khác nhóm, và in một dòng chú ý nhắc đo bộ nhớ của máy chạy trước khi chạy song song; `docs/templates/run.md` có dòng nhóm song song (và dòng chia nhóm ở Kiểm tra trước khi duyệt), mọi script đọc bảng mục 1 (kể cả `merge-if-green.sh`) chịu được thay đổi; test cho từng quan hệ, từng tài nguyên, danh sách một nhóm, dấu nhóm sai; dòng mới ở `docs/ops/pre-run-review.md` mục 1. (2) Thực thi (#584), vào `docs/CLAUDE.md` mục Trong phiên tự chạy và `docs/auto-run.md` (mục Giao bước 3 đến 5, bước 1 và 9): nhóm song song ghi trong danh sách chạy (mục Lý do của thứ tự chạy), người duyệt duyệt cả nhóm, phiên không tự lập nhóm; tối đa bốn phiên con (Pocawall đã chạy bốn phiên con cùng lúc một lần (RUN-20261206-01), chỉ ở chế độ kiểm bằng CI, chưa đo khi máy chạy test toàn bộ hay `check.sh`; ADR-1006 của app đặt tối đa bốn), mỗi phiên con một worktree, một nhánh, một `push-on-commit.sh`; máy chạy Gradle thì chỉ một phiên con chạy Gradle một lúc, không chạy `check.sh` nền; mỗi task rà soát độc lập riêng; merge theo thứ tự danh sách, `merge-if-green.sh --update` trước task sau; `main-broken` hay `env-broken` dừng cả nhóm. (3) Token: `token-usage.py mark` nhận nhiều task đang làm (hay tính token phiên con theo worktree, nhánh), `mark chung` khi điều phối cả nhóm; `report --run` chỉ ghi task có trong danh sách chạy, dòng khác in cảnh báo; báo cáo ghi tổng nhóm so với tổng ước tính (`docs/ops/token-usage.md`). (4) Cần quyết lúc áp dụng: ba câu hỏi thiết kế còn mở của #554 (`.github/` và `scripts/` một tài nguyên hay hai; mẫu tệp build rộng hay hẹp; lệnh chia nằm trong `run-check.py` hay script riêng), và số làn tối đa (#554 đề xuất không quá 3 nhóm; Pocawall đã chạy bốn phiên con cùng lúc một lần, RUN-20261206-01, chỉ ở chế độ kiểm bằng CI, chưa đo khi máy chạy test toàn bộ hay `check.sh`; ADR-1006 của app đặt tối đa bốn).
- **Trạng thái:** accepted (người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi")
- **Áp dụng:** chưa

### L-208. `NativeFullScreenTurns.countDown()` có thể dừng ở 1 giây, nút đóng và nút quay lại không dùng được

- **Ngày, nguồn:** 2026-12-01, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #581
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** Trên máy thật (Android 16), màn native toàn màn hình sau interstitial kẹt ở "Có thể đóng quảng cáo sau 1 giây" hơn 60 giây, 1 trong 2 lần thử: nút đóng không hiện, nút quay lại bị chặn, ra màn chính rồi mở lại vẫn kẹt, chỉ force-stop mới thoát. Log khi quay lại app: `Resume ad SUPPRESSED: resume`, `Native refill skipped: full-screen ad showing`. `countDown()` phát giá trị ở mỗi mốc giây sau `delay(boundary - clock.nowMillis())` và dừng sau mốc cuối. Ở mốc cuối mà `clock.nowMillis()` còn sớm hơn hạn dù 1 ms thì số giây còn lại làm tròn lên thành 1, `closeEnabled` giữ `false`, `close()` và `onBack()` không làm gì, và không còn đường nào phát lại. Giả thuyết (chưa đo): `delay` trên luồng chính chờ theo đồng hồ của `Handler` (`uptimeMillis`), còn `clock` là `SystemClock.elapsedRealtime()`, hai đồng hồ cắt về mili giây riêng rẽ. Test hiện có dùng cùng một đồng hồ ảo cho `delay` và `clock` nên không bắt được. Người dùng kẹt ở màn quảng cáo là lỗi nặng với chính sách quảng cáo.
- **Bằng chứng:** issue #581 và bình luận; bản sửa đã merge ở app, PR VGL-Studio/diy-wallpaper-vgl#117 (commit `c20bf80d`), `NativeFullScreenTurnsTest.kt` thêm 105 dòng với đồng hồ chậm hơn `delay`; plan của app còn liệt kê năm chỗ khác trong `:core:ads` có cùng kiểu chờ, chưa sửa.
- **Đề xuất sửa:** `countDown()` chỉ kết thúc khi đồng hồ đã tới hạn và giá trị đã phát là 0: mỗi mốc chờ tới khi `clock` thật sự tới mốc (`while (wait > 0) { delay(wait); wait = boundary - clock.nowMillis() }`), ghi log `Native countdown clock behind by N ms` khi còn sớm. Test với `MonotonicClock` chậm hơn đồng hồ của `delay` 1 ms cho combo và lượt độc lập. Rà các chỗ khác của `:core:ads` có kiểu "chờ bằng `delay` rồi đọc `MonotonicClock` một lần".
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #593 merge)
- **Áp dụng:** PR #593: `NativeFullScreenTurns.countDown()` chờ mỗi mốc tới khi đồng hồ thật sự tới mốc (`while (wait > 0) { delay(wait); wait = boundary - clock.nowMillis() }`), ghi log `Native countdown clock behind by N ms` khi còn sớm, giá trị cuối luôn là 0. `NativeFullScreenTurnsTest` thêm test với đồng hồ chậm hơn `delay` cho combo và lượt độc lập, đỏ trên code cũ. Chưa làm: năm chỗ khác của `:core:ads` cùng kiểu "chờ bằng `delay` rồi đọc đồng hồ một lần", để PR sau.

### L-209. Heap mặc định 512 MB của JVM test không đủ cho `:core:ads` khi app khai báo nhiều vị trí quảng cáo

- **Ngày, nguồn:** 2026-11-23, app Frameloop (`VGL-App/draw-animation`), issue #572; 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), bình luận ở issue #572 (cùng lỗi)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Task `Test` của convention plugin không đặt `maxHeapSize`, nên JVM test dùng heap mặc định 512 MB của Gradle. `AdsController` dựng chỗ nạp sẵn cho mọi vị trí, nên app khai báo nhiều vị trí quảng cáo thì test của `:core:ads` tốn thêm bộ nhớ. Frameloop khai báo 22 vị trí: `pr-check` (Java 17, `ubuntu-latest`) đỏ hai lần ở `:core:ads:testDebugUnitTest`, screenshot test có sẵn ném `java.lang.OutOfMemoryError at DataBufferInt.java:75`; `scripts/check.sh` trên máy dev (Java 21) vẫn qua, nên lỗi chỉ lộ trên CI, sau khi task đã làm xong, và phiên tự chạy phải dừng task vì cách sửa nằm ở file của mẫu. Pocawall gặp cùng lỗi sau khi khai báo các vị trí của bản 1.1: `pr-check` đỏ ở screenshot test native toàn màn hình, 2027 test trong một JVM. Hai app đều cần cùng thay đổi ở file của mẫu.
- **Bằng chứng:** issue #572: Frameloop đặt `maxHeapSize = "2g"` cho task `Test` ở cuối `core/ads/build.gradle.kts` (PR VGL-App/draw-animation#20, commit `cb558a4`, merge `ad0b766`; ADR-1001 và bài học L-004 của app); `pr-check` Java 17 xanh với 22 vị trí ở PR thử của app (lần chạy 45087289839) rồi ở PR VGL-App/draw-animation#20; runner `ubuntu-latest` (16 GB) đủ cho daemon Gradle 4 GB cộng JVM test 2 GB. Bình luận của Pocawall ở issue #572: app đặt `tasks.withType<Test>().configureEach { maxHeapSize = "1g" }` trong `core/ads/build.gradle.kts` (commit `86b0440`, PR VGL-Studio/diy-wallpaper-vgl#123), CI xanh tới nay; bài học L-019 của app.
- **Đề xuất sửa:** (1) Đặt `maxHeapSize` cho task `Test` trong mẫu, ở `core/ads/build.gradle.kts` hay ở convention plugin `build-logic/` cho mọi module (`build-logic/` là file cấm sửa nếu không có plan rủi ro cao đã duyệt chéo); hai app đã chạy với heap 2 GB (Frameloop) và 1 GB (Pocawall). (2) Thêm dòng `OutOfMemoryError` của test JVM vào bảng tra lỗi `docs/ops/failure-playbook.md`. (3) `docs/ops/ads-guide.md`, mục thêm vị trí, nhắc chạy test `:core:ads` bằng Java của CI khi thêm nhiều vị trí. (4) Cân nhắc cho `scripts/cloud-setup.sh` cài JDK cùng phiên bản với CI, để `check.sh` của phiên giống CI.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu nhận qua dev tuanldas trong phiên có người theo dõi, 2026-12-08: "oke làm luôn tôi hỏi và xác nhận rồi"; PR #593 merge)
- **Áp dụng:** PR #593: đề xuất (1). `core/ads/build.gradle.kts` đặt `maxHeapSize = "2g"` cho task `Test` của `:core:ads` (mức Frameloop cần với 22 vị trí; chỉ module này dựng chỗ nạp sẵn cho mọi vị trí, nên không đặt ở convention plugin). Chưa làm: (2) dòng `OutOfMemoryError` trong `docs/ops/failure-playbook.md`, (3) nhắc trong `docs/ops/ads-guide.md`, (4) JDK của `scripts/cloud-setup.sh` cùng phiên bản CI.

### L-210. `token-usage.py` không nhận ra task của phiên con khi transcript mở đầu bằng tin do môi trường chèn

- **Ngày, nguồn:** 2026-12-10, app Frameloop (`VGL-App/draw-animation`), issue #609
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Trong phiên mở bằng routine, transcript của mỗi phiên con mở đầu bằng một tin `user` do môi trường chèn (bản chép lời giao của routine, bắt đầu bằng "[SCHEDULED TASK"); lời giao thật, có dòng `Task: T-NNN`, là tin `user` thứ hai. Hàm `requests` của `scripts/token-usage.py` chỉ đọc tin `user` đầu tiên, nên không thấy dòng `Task:` và tính toàn bộ token của phiên con vào dòng Chung. Ở một phiên của app: bảng ghi T-020 5.8M, T-021 8.2M, Chung 29.6M; cộng tay theo phiên con thì T-020 khoảng 23.5M, T-021 khoảng 18.6M, Chung khoảng 1.5M. Số theo task sai làm `token_estimate` của plan sau lệch, hay làm CSV trống.
- **Bằng chứng:** issue #609; bài học L-020 của app, phiên RUN-20261208-01 (báo cáo merge ở PR #83 của app) và RUN-20261208-02 (hai phiên con đầu của một task vào dòng Chung).
- **Đề xuất sửa:** tìm dòng `Task: T-NNN` trong vài tin `user` đầu của transcript phiên con (hay bỏ qua tin bắt đầu bằng "[SCHEDULED TASK"); thêm test với transcript mẫu có tin chèn đứng trước lời giao.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu Nhật nhận trong phiên có người theo dõi, 2026-12-10: "Nhận #609, #570, #607, #608 (tham số mới), #580 (phần 2 ngay, phần 1 plan rủi ro cao)"; PR #613 merge)
- **Áp dụng:** PR #613: `scripts/token-usage.py` bỏ qua tin `user` đầu bắt đầu bằng "[SCHEDULED TASK" (`INJECTED_PREFIX`) và không lấy tin `tool_result` làm lời giao, nên dòng `Task: T-NNN` của lời giao sau tin chèn được nhận; test với transcript mẫu có tin chèn đứng trước; `docs/ops/token-usage.md`. Dạng tin chèn lấy theo issue, chưa đối chiếu với transcript routine thật của mẫu.

### L-211. Bảng tra lỗi không có dòng cho lỗi Robolectric tải jar `android-all` (`MavenArtifactFetcher`)

- **Ngày, nguồn:** 2026-11-22, app camera-pose (`VGL-Studio/camera-pose`), issue #570; 2026-12-08, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), bình luận ở issue #570 (cùng lỗi)
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** Lần chạy `pr-check` đỏ vì Robolectric không tải được jar `android-all` lúc chạy test: mọi lớp test dùng Robolectric ở nhiều module thất bại ở `classMethod` với `java.lang.AssertionError at MavenArtifactFetcher.java:130`, gây bởi `IOException`. `scripts/failure-kind.sh --playbook` trả `khong-co`, vì PB-09 khớp thông báo tải của Gradle, không khớp lỗi tải của Robolectric lúc chạy test. Phiên phải tự đọc log mới thấy đây là lỗi tải, có nguy cơ xếp nhầm thành test đỏ thật. Chạy lại job đỏ thì xanh.
- **Bằng chứng:** issue #570: lần chạy 44987774009 của camera-pose (2026-11-22, `core:designsystem` 13/15 test đỏ, kèm log thật trong issue), bài học L-109 của app, PR VGL-Studio/camera-pose#377 và #378; bình luận của Pocawall: lần chạy 45234450600 (2026-11-23, PR VGL-Studio/diy-wallpaper-vgl#42), bài học L-002 của app.
- **Đề xuất sửa:** một dòng PB mới trong `docs/ops/failure-playbook.md`, mẫu `MavenArtifactFetcher\.java`, nơi gặp `check.sh` và job `build-and-test` của `pr-check`, loại `lich-thu-lai` như PB-09: lỗi tải, không phải lỗi code, không tính vào 3 lần sửa và không coi là test đỏ của điều kiện dừng; đặt trước dòng khớp `FAILED` của Gradle nếu thứ tự khớp cần. Tệp log thật trong `scripts/tests/playbook/`. Cân nhắc giữ sẵn jar SDK của Robolectric trong bộ nhớ đệm của CI.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu Nhật nhận trong phiên có người theo dõi, 2026-12-10: "Nhận #609, #570, #607, #608 (tham số mới), #580 (phần 2 ngay, phần 1 plan rủi ro cao)"; PR #617 merge)
- **Áp dụng:** PR #617: bảng tra lỗi có dòng PB-26 (`MavenArtifactFetcher\.java`, `lich-thu-lai`), đặt sau PB-25 và trước PB-09; trước khi chạy lại, đọc mã HTTP trong báo cáo test đầy đủ vì log mặc định của Gradle không in nó: 429 theo PB-25, 403 trong môi trường cloud theo PB-11, `FileNotFoundException` (404) là lỗi thật; không cần `GRADLE_REFRESH_DEPENDENCIES`. Mẫu PB-25 khớp thêm `Server returned HTTP response code: 429`. `docs/auto-run.md` bước 5: ý Nhịp commit khi chờ lỗi hạ tầng áp cả cho PB-26. Tệp log thật `scripts/tests/playbook/PB-26.log` và test trong `scripts/tests/run.sh`. Chưa làm: giữ jar SDK của Robolectric trong bộ nhớ đệm của CI, vì phải sửa `.github/` qua plan rủi ro cao.

### L-212. `AdSlot` co về 0 khi quảng cáo nạp lỗi, không có cách giữ chỗ như `NativeAdSlot`

- **Ngày, nguồn:** 2026-12-10, app Frameloop (`VGL-App/draw-animation`), issue #607
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** `AdSlot` (banner, MREC) giữ chiều cao trước khi quảng cáo nạp, nhưng co về 0 khi nạp lỗi, nên nội dung dưới nó dời lên. Spec của một màn ở app bắt giữ chỗ MREC để nội dung không dời; app phải tự viết một `Modifier` giữ chiều cao lớn nhất mà khe từng có. Feature không phân biệt được "nạp lỗi" với "bị tắt từ xa", nên khi vị trí bị tắt lúc màn đang mở, chỗ trống vẫn còn tới khi đóng màn. `NativeAdSlot` đã có `keepSpaceWhenEmpty`, `AdSlot` thì chưa.
- **Bằng chứng:** issue #607; PR VGL-App/draw-animation#76 (màn Xuất của app).
- **Đề xuất sửa:** thêm tham số cho `AdSlot`, ví dụ `keepSpaceWhenEmpty`, mặc định giữ hành vi cũ: nạp lỗi thì giữ chiều cao; vị trí bị tắt hay rút lại đồng ý thì co về 0. Ghi vào `docs/ops/ads-guide.md`.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu Nhật nhận trong phiên có người theo dõi, 2026-12-10: "Nhận #609, #570, #607, #608 (tham số mới), #580 (phần 2 ngay, phần 1 plan rủi ro cao)"; PR #614 merge)
- **Áp dụng:** PR #614: `AdSlot(placement, modifier, keepSpaceWhenEmpty = false)` truyền qua `BannerSlot` tới `BannerSlotHost`; MREC nạp lỗi trước khi có quảng cáo thì giữ 250 dp và vẫn thử lại; vị trí tắt hay rút đồng ý khi chưa có quảng cáo thì co về 0; đã có quảng cáo thì theo B-06; thanh đáy không giữ chỗ dù có tham số. Luật B-08 trong `docs/ops/ads-business-rules.md` ghi ngoại lệ này (luật của ta); `docs/ops/ads-guide.md`, `CLAUDE.md` bước 7. Test `BannerFrameTest`, `BannerSlotHostTest`, `AdSlotKeepSpaceWiringTest` (với `AdsController` thật).

### L-213. Hành động rewarded không cho feature biết người dùng được thưởng nhờ xem quảng cáo hay được cho qua

- **Ngày, nguồn:** 2026-12-10, app Frameloop (`VGL-App/draw-animation`), issue #608
- **Loại, phạm vi:** quy tắc code, chung
- **Chuyện gì:** `onGranted: () -> Unit` của `RewardedAction` chạy cả khi có quảng cáo lẫn khi không (khóa tắt, cổng đồng ý đóng, chính sách cho qua mà không có quảng cáo). Spec của app chỉ ghi sự kiện mở khóa khi người dùng được thưởng sau khi xem. App phải đoán bằng cờ chung `fullScreenAdShowing` lúc `onGranted` chạy; rà soát độc lập ở app chỉ ra cách đoán này có thể ghi thừa hay thiếu sự kiện (suy ra từ đọc code, chưa tái hiện). Sự kiện "đã mở bằng quảng cáo" là số liệu doanh thu mà mọi app có quảng cáo có thưởng đều cần.
- **Bằng chứng:** issue #608; PR VGL-App/draw-animation#76.
- **Đề xuất sửa:** cho feature biết kết quả, lấy từ `RewardedOutcome` sẵn có: `Granted` là đã xem quảng cáo; `NoAd(granted = true)`, khóa tắt và không có `AdsController` là không. Theo quyết định khi nhận: thêm tham số mới, không đổi kiểu của `onGranted`, để app đang gọi `onGranted` không hỏng biên dịch khi đồng bộ. Ghi vào `docs/ops/ads-guide.md`.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu Nhật nhận trong phiên có người theo dõi, 2026-12-10: "Nhận #609, #570, #607, #608 (tham số mới), #580 (phần 2 ngay, phần 1 plan rủi ro cao)"; PR #616 merge)
- **Áp dụng:** PR #616: `rememberRewardedAction(..., onGrantedResult: ((adWatched: Boolean) -> Unit)? = null)`, gọi ngay trước `onGranted`, mỗi lần cho qua một lần; `onGranted` giữ kiểu. `Granted` không luôn là đã xem quảng cáo (khóa tắt hay cổng đồng ý đóng trong lúc hộp thoại mở cũng ra `Granted`), nên theo quyết định của Nhật (2026-12-10) `RewardedOutcome.Granted` thành `Granted(byAd)`, `byAd = true` chỉ khi SDK báo thưởng; viết lại khoảng 45 đến 50 câu khẳng định có sẵn cho kiểu mới, Nhật xác nhận dù vượt giới hạn 3 câu của ADR-0031. `docs/ops/ads-guide.md` mục 5: ghi sự kiện "mở bằng quảng cáo" khi `adWatched` là `true`.

### L-214. Kịch bản emulator chờ nút "Continue to app" bằng chữ tiếng Anh; runner của `device-session` bị tắt khi emulator khởi động sau bước build

- **Ngày, nguồn:** 2026-12-01, app Pocawall (`VGL-Studio/diy-wallpaper-vgl`), issue #580
- **Loại, phạm vi:** môi trường, chung
- **Chuyện gì:** (1) Workflow `device-session.yml` đỏ 5 lần liên tiếp; bốn lần runner bị tắt ("The runner has received a shutdown signal") khi emulator đang chờ `sys.boot_completed`, sau bước build bản release trong cùng job trên `ubuntu-latest` (repo private: 2 nhân, khoảng 7 GB RAM). Giả thuyết chưa đo: daemon Gradle và Kotlin còn sống sau bước build giữ bộ nhớ. Hậu quả: phiên tự chạy không có kết quả kịch bản trên emulator. (2) Kịch bản chờ và chạm nút của quảng cáo mở app thử bằng chữ cố định `text="Continue to app" | desc="Continue to app"`; SDK vẽ nút theo ngôn ngữ của máy, nên trên máy để tiếng Việt kịch bản lỗi oan (máy thật, Android 16). Mẫu kịch bản trong `docs/ops/test-sessions.md` và kịch bản mẫu của `:app` có cùng điểm yếu.
- **Bằng chứng:** issue #580; phản hồi `FB-20261201-06` của app (PR phản hồi sau RUN-20261127-02); các lần chạy `device-session` đỏ từ 2026-11-27 tới 2026-12-01 của app.
- **Đề xuất sửa:** (2) `scripts/device-scenario.py` có bộ chọn nhận nút "tiếp tục" của quảng cáo mở app ở mọi ngôn ngữ (theo `resource-id` của SDK, hay danh sách chữ theo ngôn ngữ), hoặc đặt máy về `en-US` trước khi chạy và trả lại sau; cập nhật mẫu kịch bản trong tài liệu và kịch bản mẫu. (1) Workflow: dừng daemon Gradle và Kotlin ngay sau bước build (`./gradlew --stop`), hoặc tách build và emulator thành hai job; ghi bộ nhớ trống (`free -m`) trước khi khởi động emulator để phân loại được lần sau; dòng bảng tra lỗi cho "shutdown signal" nếu đúng là hết bộ nhớ. Theo quyết định khi nhận: phần (2) làm ngay; phần (1) sửa `.github/workflows/`, làm qua plan rủi ro cao duyệt chéo.
- **Trạng thái:** applied (accepted, người phụ trách dự án mẫu Nhật nhận trong phiên có người theo dõi, 2026-12-10: "Nhận #609, #570, #607, #608 (tham số mới), #580 (phần 2 ngay, phần 1 plan rủi ro cao)"; PR #615 merge, phần (2))
- **Áp dụng:** PR #615: phần (2). `scripts/device-scenario.py` có bộ chọn `named=ad_continue` (danh sách chữ "Continue to app", "Tiếp tục đến ứng dụng"), so bằng sau khi chuẩn hóa NFC, bỏ khoảng trắng hai đầu, không phân biệt hoa thường; mẫu kịch bản trong `docs/ops/test-sessions.md` mục 5 và kịch bản của T-024 dùng bộ chọn này. Chưa làm: phần (1), ticket T-115 (plan rủi ro cao sửa `.github/workflows/`); issue #580 để mở tới khi T-115 xong.
