---
ticket: T-112
title: Commit test có ảnh chuẩn mới vẫn chạy hết test trên CI, có bằng chứng test viết trước đỏ
status: done                 # draft | approved | stopped | done
version: 1                   # tăng khi plan được sửa lại sau phản hồi hoặc sau khi dừng
risk_score: 7
risk_level: high
token_estimate: 7.4M
blocking_points: [ci]
run_order:
reviewer: tuanldas           # chủ ticket Nhật chưa duyệt, xác nhận sau (mục 9)
cross_reviewer: tuanldas     # dev tuanldas giữ cả hai vai do dev quyết, lệch khỏi quy tắc duyệt chéo (mục 9)
approved_at: 2026-12-09
lane:
---

# PLAN T-112: COMMIT TEST CÓ ẢNH CHUẨN MỚI VẪN CHẠY HẾT TEST TRÊN CI, CÓ BẰNG CHỨNG TEST VIẾT TRƯỚC ĐỎ

## 1. Tóm tắt

Trên CI, `scripts/check.sh` thấy ảnh chuẩn thiếu thì dừng trước Gradle, nên commit test viết trước của một màn mới không chạy test nào. Plan cho `check.sh` chạy hết cổng chất lượng trước, kiểm ảnh cả module thiếu ảnh, rồi mới báo từng ảnh thiếu và luôn thoát 1. Như vậy, test viết trước đỏ đúng lý do trong log của `pr-check`, test chụp ảnh thiếu đỏ với `Roborazzi: The original file(...) was not found`, và ảnh do CI vẽ (`<module>/build/outputs/roborazzi/<Tên>_actual.png`) nằm sẵn trong artifact `build-and-test-reports`. `docs/auto-run.md` và `CLAUDE.md` nói cách lấy bằng chứng từ CI khi máy không lấy được bằng chứng đỏ mà PR của task đã mở và không phải bản nháp: đẩy commit test một mình, chờ `pr-check` của nó xong rồi mới commit code. Kiểm chứng bằng test của script với `gradlew` giả, kèm hai đối chứng đột biến, và một lần chạy thử Roborazzi với ảnh chuẩn thiếu (mục 4.1).

## 2. Hiểu yêu cầu

Ticket quy trình, không có spec nghiệp vụ. Yêu cầu là issue `from-app` #586 và bài học L-201 (PR #592, `accepted`: người phụ trách dự án mẫu nhận qua dev tuanldas ngày 2026-12-08).

| Yêu cầu | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| Bằng chứng đỏ trên CI | Khi commit test có screenshot test của một ảnh chuẩn chưa có trong repo thì CI vẫn chạy hết test, test viết trước đỏ đúng lý do | `check.sh` trên CI không dừng trước Gradle vì ảnh thiếu; cổng chạy hết (`--continue`), gồm `verifyRoborazzi` của module thiếu ảnh |
| Không nới cổng | Khi có ảnh chuẩn thiếu thì CI vẫn đỏ, kể cả khi mọi test khác xanh | Sau cổng, script báo từng ảnh thiếu bằng `::error::` và thoát 1, bất kể kết quả cổng |
| Ảnh mới lấy được từ CI | Khi CI báo thiếu ảnh thì người hay phiên biết lấy ảnh CI vẽ ở đâu | Thông báo ghi đường dẫn `_actual.png` trong artifact `build-and-test-reports`; `CLAUDE.md` mục Lệnh nói cách chép về |
| Không đẩy commit test cùng commit code | Khi bằng chứng test viết trước lấy từ CI thì commit test có lần chạy `pr-check` của riêng nó | `docs/auto-run.md` bước 3, một ngoại lệ của ý đẩy nhánh ngay sau mỗi commit: máy không lấy được bằng chứng đỏ mà PR của task đã mở và không phải bản nháp thì đẩy commit test một mình, chưa commit code cho tới khi lần chạy `pr-check` của commit test xong; lời giao tối thiểu cho phiên con thêm lệnh `wait-run.sh` trước khi commit code |
| Hành vi khác giữ nguyên | Khi không thiếu ảnh, hay chạy trên máy, thì `check.sh` như cũ | Test chặn cho ba trường hợp đó |

Bằng chứng ở app (đọc bằng `gh api`, repo app gắn chỉ đọc):

```sh
gh api repos/VGL-Studio/diy-wallpaper-vgl/commits/718606f --jq '.commit.message'
gh api repos/VGL-Studio/diy-wallpaper-vgl/commits/7bc713a --jq '.commit.message'
gh api "repos/VGL-Studio/diy-wallpaper-vgl/contents/docs/lessons.md" -H "Accept: application/vnd.github.raw" \
  | awk '/^### L-018/{p=1;print;next} /^### L-/{p=0} p'
```

Thiết kế tham chiếu: Không có thiết kế riêng.

ADR liên quan: ADR-0047 (bộ build, `check.sh` và quy tắc `captureRoboImage`), ADR-0010 và ADR-0011 (cổng chất lượng, ảnh chuẩn chỉ cập nhật theo plan), ADR-0039 (`main-guard` bỏ qua cổng khi PR đã chạy `check.sh`), ADR-0044 (tài liệu quy tắc không ghi mã bài học, ticket).

## 3. Giải pháp

### 3.1. Cách làm

**Phương án đã chọn và các phương án khác.**

| Phương án | Cách làm | Được | Mất | Chọn |
| --- | --- | --- | --- | --- |
| A. Cổng chạy trước, báo thiếu ảnh sau, kiểm ảnh cả module thiếu ảnh | Mục 3.1, phần A | Mọi test chạy; test chụp ảnh thiếu đỏ với lý do rõ; Roborazzi tự ghi `_actual.png` do CI vẽ, `pr-check` đã tải lên (`if: always()`, đường dẫn `**/build/outputs/roborazzi/`); không bước tay, không file giả; cổng vẫn đỏ khi thiếu ảnh | PR thiếu ảnh tốn trọn một lần chạy cổng (vài phút Actions) thay vì dừng sau vài giây; sửa file của cổng (rủi ro cao) | Có |
| B. Ảnh giữ chỗ (cách app đã làm) | Commit test thêm bản sao một ảnh có sẵn dưới tên ảnh mới; CI chạy hết, ảnh giữ chỗ đỏ; rồi thay bằng `_actual.png` | Không sửa cổng, chỉ sửa tài liệu | Bước tay mỗi màn mới; commit test chứa ảnh chuẩn sai, trái quy tắc ảnh chuẩn là ảnh thật của màn; quên thay thì tốn thêm vòng CI; `check.sh` và `plan-check.py` không nhận ra ảnh giữ chỗ | Không |
| C. Cổng chạy trước, bỏ `verifyRoborazzi` của module thiếu ảnh | Như A nhưng module thiếu ảnh chỉ chạy `testDebugUnitTest` | Test khác chạy | Không ở chế độ kiểm ảnh thì `captureRoboImage` không làm gì: test chụp ảnh qua rỗng và không có `_actual.png` | Không |
| D. CI tự ghi ảnh thiếu như trên máy | `check.sh` trên CI chạy `recordRoborazzi` cho ảnh thiếu rồi kiểm | Xanh ngay | Mất cổng "ảnh chuẩn phải commit cùng PR": ảnh không ai xem vẫn merge | Không |
| E. Chỉ sửa tài liệu: không đẩy commit test cùng commit code | `docs/auto-run.md` bước 3 | Rẻ | Không giải quyết việc `check.sh` dừng trước Gradle | Không, nhưng giữ lời nhắc này trong A |

**A. `scripts/check.sh`** (file được bảo vệ; plan nêu rõ để phiên được sửa).

1. Chú thích đầu file, ý "some images are missing", dòng `in CI` thay bằng:

   ```sh
   #       in CI   -> still run the whole gate, with the screenshot check of that module, then fail (reference
   #                  images must be committed with the PR). The tests of a test-first commit run; the test of
   #                  each missing image fails, and Roborazzi writes the image CI draws to
   #                  <module>/build/outputs/roborazzi/<Name>_actual.png, which pr-check uploads.
   ```

2. Nhánh `elif in_ci; then` của vòng module thay bằng:

   ```sh
     elif in_ci; then
       # Verify the module anyway: the test of each missing image fails with "The original file (...) was not
       # found" and Roborazzi writes the image CI draws to build/outputs/roborazzi/<Name>_actual.png.
       missing+=("${module_missing[@]}")
       screenshot_tasks+=("${module}:verifyRoborazzi${variant}") # also for missing images, see above
   ```

3. Bỏ khối `if [ "${#missing[@]}" -gt 0 ]; then ... exit 1; fi` đứng trước dòng `echo "== Quality gate: ..."`. Lệnh Gradle của cổng giữ nguyên danh sách task, thêm `gate_status`, và khối báo thiếu ảnh chuyển xuống sau cổng:

   ```sh
   echo "== Quality gate: module rules, ktlint, unit tests, screenshots, lint, staging build"
   gate_status=0
   "${GRADLE[@]}" --continue \
     checkModuleDependencies \
     ktlintCheck \
     testDebugUnitTest \
     testStagingDebugUnitTest \
     ${screenshot_tasks[@]+"${screenshot_tasks[@]}"} \
     :app:lintStagingDebug \
     :app:assembleStagingDebug || gate_status=$?

   # Missing reference images fail CI after the gate ran, so a test-first commit shows which tests fail and why.
   if [ "${#missing[@]}" -gt 0 ]; then
     for image in "${missing[@]}"; do
       actual="${image%%/src/test/screenshots/*}/build/outputs/roborazzi/$(basename "${image}" .png)_actual.png"
       echo "::error::Thiếu ảnh chuẩn ${image}. Ảnh CI vẽ: ${actual} trong artifact build-and-test-reports, lấy ở lần chạy của commit có code của màn; xem ảnh, chép về ${image} và commit cùng PR, hoặc chạy scripts/check.sh trên máy để ghi ảnh mới."
     done
     exit 1 # missing reference images fail CI even when the gate passed
   fi
   [ "${gate_status}" -eq 0 ] || exit "${gate_status}"

   scripts/test-summary.sh jvm
   ```

   Phần sau (`added`, `== Cổng chất lượng: QUA`) giữ nguyên. Khi không thiếu ảnh, cổng đỏ thì script thoát đúng mã của Gradle và không chạy `test-summary.sh`, như với `set -e` hiện nay. Nhánh chạy trên máy (ghi ảnh thiếu rồi trả ảnh cũ) không đổi.

**B. Tài liệu** (không ghi mã bài học, ticket hay phiên vào đây, ADR-0044).

1. `docs/auto-run.md`, bước 3: thêm hai gạch đầu dòng, nguyên văn.

   a. Ngay sau gạch đầu dòng "Ngoại lệ: commit đầu tiên của task sau chỉ đẩy khi đã có kết quả `main-guard`...", là ngoại lệ thứ hai của ý "Đẩy nhánh của task lên ngay sau mỗi commit":

   > - Ngoại lệ: bằng chứng test viết trước lấy từ CI. Máy chạy được test thì bằng chứng đỏ lấy trên máy như ý "Chạy test và xác nhận test thất bại đúng lý do", bằng lệnh test của module chứ không qua `scripts/check.sh`: trên máy, `check.sh` ghi ảnh thiếu (chạy test của module ở chế độ ghi) rồi mới chạy cổng, nên không cho thấy screenshot test của ảnh thiếu đỏ. Chỉ khi máy không lấy được bằng chứng đỏ đúng lý do mà PR của task đã mở và không phải bản nháp (`pr-check` không chạy cho PR nháp, ADR-0041), ví dụ task tiếp tục trên nhánh và PR cũ, thì lấy từ CI: đẩy commit test một mình, chờ `pr-check` của chính commit đó (`scripts/wait-run.sh --pr <số> --sha <commit test>`; mã 1, đỏ, là kết quả mong đợi), đọc test đỏ trong log. Chưa commit code cho tới khi lần chạy đó xong; trong lúc chờ, viết code mà không commit. Commit test phải chờ kết quả `main-guard` mới được đẩy (ngoại lệ trên) thì lúc chờ `main-guard` cũng không commit code. Commit code khi lần chạy của commit test chưa xong thì commit đó cũng được đẩy ngay (ý trên; phiên con làm thì `scripts/push-on-commit.sh` của phiên chính đẩy mỗi commit mới, nên phiên con tự chạy `wait-run.sh` trước khi commit code, mục Giao bước 3 đến 5 cho phiên con), `concurrency` của `pr-check` hủy lần chạy của commit test, nên commit test không có bằng chứng. Máy không lấy được bằng chứng đỏ mà chưa có PR, hay PR là bản nháp, thì làm như mục 2, dòng "Môi trường build được": lỗi hạ tầng thử lại theo lịch ở bước 5, lỗi khác không chạy task nào và kết thúc phiên.

   b. Ngay sau gạch đầu dòng "Screenshot test cho màn hình mới":

   > - Commit test có ảnh chuẩn mới chưa có trong repo vẫn chạy hết cổng chất lượng trên CI: test chụp ảnh đó đỏ với `Roborazzi: The original file(...) was not found`, `check.sh` báo thiếu ảnh sau cổng và luôn đỏ, ảnh CI vẽ nằm ở `<module>/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports`. `_actual.png` của lần chạy commit test là ảnh của khung rỗng, không phải ảnh thật của màn: chỉ lấy `_actual.png` từ lần chạy của commit code (ảnh còn thiếu thì lần chạy đó cũng đỏ và có `_actual.png`). Xem chính `_actual.png`, vì chưa có ảnh chuẩn để so, rồi mới chép về `src/test/screenshots/<Tên>.png` (bỏ hậu tố `_actual`) và commit cùng PR. Proxy của phiên cloud có thể chặn tải artifact (bước 8, ý tra bảng tra lỗi), nên phiên cloud (Linux) chạy `scripts/check.sh` trên máy để tự ghi ảnh mới. Không thêm ảnh giữ chỗ (bản sao một ảnh khác) vào commit test: ảnh chuẩn chỉ là ảnh thật của màn.

   c. Mục "Giao bước 3 đến 5 cho phiên con", gạch đầu dòng "Nội dung giao việc tối thiểu": ngay sau "phiên con chỉ commit, không đẩy nhánh;" thêm, nguyên văn:

   > khi PR của task đã mở mà bằng chứng test viết trước lấy từ CI (bước 3, ngoại lệ của ý đẩy nhánh ngay sau mỗi commit), phiên con chạy `scripts/wait-run.sh --pr <số> --sha <commit test>` trước khi commit code (mã 1, đỏ, là kết quả mong đợi; mã 3 vì GitHub chưa biết commit thì gọi lại, vì phiên chính đẩy commit theo nhịp của `push-on-commit.sh`), đọc test đỏ trong log và ghi vào báo cáo;

2. `docs/auto-run.md`, bước 5, dòng bảng `* Trên CI, thiếu ảnh chuẩn mà test chụp`: cột trái thêm "(cổng vẫn chạy hết rồi mới báo, để thấy test nào đỏ)"; cột phải thành "Chạy `scripts/check.sh` trên máy để ghi ảnh mới, hoặc lấy ảnh CI vẽ ở lần chạy của commit code, không phải của commit test (`<module>/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports`); xem ảnh, commit cùng PR. Plan ghi ảnh mới ở mục 3.2". Giữ dấu `*` đầu dòng.

3. `CLAUDE.md`, mục Lệnh, gạch đầu dòng "Ghi lại ảnh chuẩn screenshot khi plan cho phép": thêm ở cuối gạch đầu dòng, nguyên văn: "Ảnh chuẩn mới chưa có trong repo cũng lấy được từ artifact đó: trên CI, `scripts/check.sh` vẫn chạy hết test rồi mới báo thiếu ảnh, kèm đường dẫn `_actual.png` của từng ảnh thiếu. Lấy ảnh ở lần chạy của commit có code của màn (ảnh của commit test là khung rỗng) và xem chính `_actual.png`, vì chưa có ảnh chuẩn để so."

4. `docs/lessons.md`: L-201 `applied`, dòng Áp dụng ghi số PR của task. L-201 chỉ có trên nhánh chính khi PR #592 đã merge; chưa có thì bỏ bước này và ghi vào mô tả PR để người ghi sau.

5. Plan này (mục 10, nhật ký "Làm có người") và ticket (trạng thái theo kết quả) ghi ở lần đẩy cuối của PR task, vì ticket `auto_run: false`.

**Thứ tự commit:** commit test (bước 3: khối test của mục 4 trong `scripts/tests/run.sh`), rồi commit code (`scripts/check.sh`), rồi commit tài liệu (phần B).

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `scripts/check.sh` | File được bảo vệ. Mục 3.1, phần A |
| Sửa | `scripts/tests/run.sh` | Khối test `check.sh` của mục 4 (T1 tới T7, hàm `ck_reset`, `ck`), đặt ngay trước khối nạp `scripts/tests/app.sh` ở cuối file |
| Sửa | `docs/auto-run.md` | Mục 3.1, phần B, ý 1 (hai gạch đầu dòng mới ở bước 3: ngoại lệ của ý đẩy nhánh ngay sau mỗi commit, và ảnh chuẩn mới trên CI; một câu thêm vào lời giao tối thiểu ở mục Giao bước 3 đến 5 cho phiên con) và ý 2 (một dòng bảng ở bước 5) |
| Sửa | `CLAUDE.md` | Mục 3.1, phần B, ý 3 |
| Sửa | `docs/lessons.md` | L-201: `applied`, dòng Áp dụng ghi số PR (mục 3.1, phần B, ý 4). Ghi trong PR của task, như T-100 |
| Sửa | `docs/features/quy-trinh/plans/T-112-anh-chuan-test-truoc.md` | Mục 10, nhật ký "Làm có người", ghi ở lần đẩy cuối của PR task |
| Sửa | `docs/features/quy-trinh/tickets/T-112-anh-chuan-test-truoc.md` | Trạng thái ticket theo kết quả |

Nơi đọc file bị đổi (`grep -rln 'check.sh' scripts/ .github/`, `grep -rn 'Thiếu ảnh chuẩn\|build-and-test-reports' scripts/ .github/ docs/`, 2026-12-09):
- `.github/workflows/pr-check.yml` chạy `scripts/check.sh 2>&1 | tee build.log`; bước "Bình luận lỗi vào PR" lọc dòng ` FAILED$`, `error:` của `build.log`, nên PR thiếu ảnh nay có cả test đỏ lẫn dòng `::error::Thiếu ảnh chuẩn`. Bước tải artifact `build-and-test-reports` có `if: always()` và đường dẫn `**/build/outputs/roborazzi/`, nên `_actual.png` được tải lên khi job đỏ. Không sửa.
- `.github/workflows/main-guard.yml` chạy `check.sh` rồi `scripts/failure-kind.sh build.log`. Với ảnh thiếu, lần chạy thử (mục 4.1) cho `failure-kind.sh` in `tests` (chỉ task test đỏ), nên `main-guard` chạy lại cổng một lần rồi mới đỏ, thay vì đỏ ngay. Nhánh chính không thể thiếu ảnh khi PR đi qua `pr-check`, nên không sửa (mục 6).
- `scripts/main-guard-verified.sh` có `scripts/check.sh` trong `GATE_FILES`: PR của task này làm `main-guard` chạy cổng đầy đủ. Không sửa.
- `scripts/plan-check.py` (quy tắc 9) chỉ ghi trong thông báo "Trên CI, scripts/check.sh báo lỗi khi thiếu ảnh chuẩn": vẫn đúng. Không sửa.
- `scripts/failure-kind.sh` và `docs/ops/failure-playbook.md` không có dòng nào khớp thông báo thiếu ảnh (lần chạy thử: `--playbook` in `khong-co`). Không sửa.
- `scripts/design-compare/DesignCompare.java` có chữ "thiếu ảnh chuẩn screenshot" của riêng nó, không đọc `check.sh`. Không sửa.
- `scripts/tests/run.sh` có nhiều test đọc `pr-check.yml`, `main-guard.yml` và tên bước "Cổng chất lượng (scripts/check.sh)", không chạy `check.sh`. Khối mới chạy một bản sao của `check.sh` trong thư mục tạm. Không test có sẵn nào đổi.

Các file khác mà `plan-check.py` (L-020) thấy có nhắc tới file của plan; không file nào bị ảnh hưởng, không sửa:
- Nhắc `scripts/check.sh` chỉ để gọi nó, nói về nó trong chú thích hay lời nhắc, không đọc thông báo thiếu ảnh hay thứ tự bước: `build.gradle.kts`, `scripts/cloud-env-check.sh`, `scripts/design-compare.sh` (lời nhắc chạy `check.sh` trước), `scripts/env-canary.sh` (gọi `check.sh`, chỉ đọc mã thoát), `scripts/local-setup.sh`, `scripts/merge-if-green.sh`, `scripts/new-app.sh`, `scripts/template-sync.sh`, `scripts/ui-test-on-emulator.sh`. Mã thoát của `check.sh` không đổi trong mọi trường hợp (thiếu ảnh vẫn 1).
- Nhắc `scripts/tests/run.sh` (gọi hay dẫn chung): `scripts/local-setup.sh`, `scripts/merge-if-green.sh`, tệp log `scripts/tests/playbook/PB-23.log`. Plan chỉ thêm một khối test.
- Nhắc `docs/auto-run.md` (dẫn mục hay bước khác, hay dẫn chung cả file). Plan chỉ thêm hai gạch đầu dòng ở bước 3, một câu trong lời giao tối thiểu của mục Giao bước 3 đến 5 cho phiên con, và sửa một dòng bảng ở bước 5, không đổi tên mục hay số bước nào: workflow `.github/workflows/device-session.yml`, `.github/workflows/resume-run.yml`, `.github/workflows/start-run.yml`; script `scripts/auto-start-check.py`, `scripts/cloud-env-check.sh`, `scripts/cloud-setup.sh`, `scripts/main-guard-status.sh`, `scripts/merge-if-green.sh`, `scripts/push-on-commit.sh`, `scripts/push-probe.sh`, `scripts/resume-check.py`, `scripts/run-check.py`, `scripts/run-watchdog.py`, `scripts/save-branch.sh`, `scripts/schedule-idle.py`, `scripts/status.py`, `scripts/token-usage.py`, `scripts/ui-test-verdict.sh`; tệp log `scripts/tests/playbook/PB-17.log`.
- Nhắc `CLAUDE.md` (dẫn mục khác hay dẫn chung). Plan chỉ thêm hai câu ở cuối gạch đầu dòng ảnh chuẩn của mục Lệnh: `.github/ISSUE_TEMPLATE/from-app.yml`, `app/src/androidTest/kotlin/com/vglstudio/template/AppLaunchTest.kt`, `core/ads/src/test/kotlin/com/vglstudio/template/core/ads/NativeFullScreenOverlayScreenshotTest.kt`, `scripts/agent-context-guard.py`, `scripts/local-setup.sh`, `scripts/new-app.sh`, `scripts/run-watchdog.py`.
- Nhắc `docs/lessons.md`: `.github/ISSUE_TEMPLATE/from-app.yml`, `scripts/new-app.sh`, `scripts/template-sync.sh` dẫn cả file; `scripts/status.py` đọc trạng thái bài học, `applied` là trạng thái nó đã biết.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. Dùng Roborazzi đã có (`roborazzi = "1.77.0"` trong `gradle/libs.versions.toml`), không đổi phiên bản

### 3.4. Phương án dự phòng

Không có. Điểm chưa chắc duy nhất (Roborazzi làm gì khi kiểm một ảnh chưa có) đã chạy thử (mục 4.1). Roborazzi ở CI Linux là cùng bản, cùng đoạn code; khác máy chỉ đổi điểm ảnh của `_actual.png`, không đổi việc test đỏ hay việc ghi tệp.

### 3.5. Hành vi đã có bị đổi

Không có: plan không sửa code Kotlin nào (`scripts/existing-tests.py` của plan này không liệt kê test Kotlin nào). Hành vi đổi nằm ở `scripts/check.sh`; chưa có test nào chạy `check.sh`, nên không câu khẳng định có sẵn nào phải viết lại. Mọi test có sẵn của `scripts/tests/run.sh` giữ nguyên.

## 4. Kiểm thử

Khối test mới trong `scripts/tests/run.sh` chạy một bản sao của `scripts/check.sh` trong `$work/ck` với các tệp giả: `gradlew` giả (có `chmod +x`) ghi mỗi lần gọi một dòng vào `$CK_LOG`, nhận lần gọi ghi ảnh theo chuỗi `recordRoborazzi` trong tham số và ghi chữ `recorded` vào `X_old.png` và `X_new.png`, thoát `${CK_GATE:-0}` ở lần gọi cổng (lần có `checkModuleDependencies`); `scripts/java-check.sh` và `scripts/tests/run.sh` giả thoát 0 (không gọi lại bộ test thật); `scripts/test-summary.sh` giả in `test-summary <tham số>`. Repo tạm có hai module, mỗi module có `build.gradle.kts` (để `check.sh` nhận là module): `:core:y` (`src/test/kotlin/YTest.kt` chụp `Y.png`, ảnh có sẵn) và `:feature:x` (`src/test/kotlin/XTest.kt` chụp `X_old.png`, ảnh có sẵn chữ `old`, và `X_new.png`, chưa có). Mỗi lệnh chụp trong `XTest.kt`, `YTest.kt` ghi nguyên văn dạng `captureRoboImage("src/test/screenshots/<Tên>.png")`, như `check.sh` đòi; khối dưới sinh các dòng đó bằng `printf '%s("src/test/screenshots/%s.png")\n' captureRoboImage <tên>`, để tên ảnh của repo giả không thành ảnh chuẩn mà `plan-check.py` (quy tắc 9) đòi có trong repo. `ck [VAR=value...]` chạy `env -u GITHUB_ACTIONS CK_LOG=... "$@" scripts/check.sh` trong repo tạm, in mã thoát, giữ đầu ra ở `$work/ck.out` và các lần gọi Gradle ở `$work/ck.gradle`; ca CI truyền `GITHUB_ACTIONS=true`. `cnt <chuỗi> <tệp>` đếm dòng chứa chuỗi, `gate` in dòng gọi cổng. Mỗi ca bắt đầu bằng `ck_reset`.

Phần dựng repo giả, nguyên văn từ script tạm đã chạy thử (mục 4.1, kết quả 4); `work` và `expect` là của `scripts/tests/run.sh`, `CK_SRC` là đường dẫn tuyệt đối tới `scripts/check.sh` của repo (`CK_SRC="$PWD/scripts/check.sh"`, đặt trước khối):

```sh
ck_repo="$work/ck"
ck_reset() {
  rm -rf "$ck_repo"
  mkdir -p "$ck_repo/scripts/tests" "$ck_repo/feature/x/src/test/kotlin" "$ck_repo/feature/x/src/test/screenshots" \
    "$ck_repo/core/y/src/test/kotlin" "$ck_repo/core/y/src/test/screenshots"
  cp "$CK_SRC" "$ck_repo/scripts/check.sh"
  printf '#!/usr/bin/env bash\nexit 0\n' > "$ck_repo/scripts/java-check.sh"
  printf '#!/usr/bin/env bash\nexit 0\n' > "$ck_repo/scripts/tests/run.sh"
  printf '#!/usr/bin/env bash\necho "test-summary $*"\n' > "$ck_repo/scripts/test-summary.sh"
  printf '%s\n' '#!/usr/bin/env bash' 'echo "$*" >> "$CK_LOG"' 'case "$*" in' \
    '  *recordRoborazzi*) for f in feature/x/src/test/screenshots/X_old.png feature/x/src/test/screenshots/X_new.png; do echo recorded > "$f"; done ;;' \
    '  *checkModuleDependencies*) exit "${CK_GATE:-0}" ;;' 'esac' > "$ck_repo/gradlew"
  chmod +x "$ck_repo/gradlew" "$ck_repo"/scripts/*.sh "$ck_repo/scripts/tests/run.sh"
  touch "$ck_repo/feature/x/build.gradle.kts" "$ck_repo/core/y/build.gradle.kts"
  printf '%s("src/test/screenshots/%s.png")\n' captureRoboImage X_old captureRoboImage X_new \
    > "$ck_repo/feature/x/src/test/kotlin/XTest.kt"
  printf '%s("src/test/screenshots/%s.png")\n' captureRoboImage Y > "$ck_repo/core/y/src/test/kotlin/YTest.kt"
  echo old > "$ck_repo/feature/x/src/test/screenshots/X_old.png"
  echo y > "$ck_repo/core/y/src/test/screenshots/Y.png"
}
ck() {
  local code=0
  : > "$work/ck.gradle"
  (cd "$ck_repo" && env -u GITHUB_ACTIONS CK_LOG="$work/ck.gradle" "$@" scripts/check.sh) > "$work/ck.out" 2>&1 || code=$?
  echo "$code"
}
cnt() { grep -cF -- "$1" "$2" || true; }
gate() { grep -F checkModuleDependencies "$work/ck.gradle" || true; }
```

Mỗi ca T1 tới T7 là `ck_reset`, bước chuẩn bị của ca (nếu có), `c="$(ck ...)"`, rồi một lệnh `expect` so chuỗi ghi trong bảng dưới.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| Cổng chạy khi thiếu ảnh, có kiểm ảnh module thiếu ảnh, vẫn đỏ | Test script | T1 `check.sh: in CI a missing image still runs the whole gate, with its module verified, and fails`: `ck GITHUB_ACTIONS=true`; in `1 1 1 1 0 0`: mã thoát 1; đúng một lần gọi cổng; dòng cổng có `:feature:x:verifyRoborazziDebug` và `:core:y:verifyRoborazziDebug`; không lần gọi nào có `recordRoborazzi`; không có `== Cổng chất lượng: QUA`. Trên `check.sh` hiện tại in `1 0 0 0 0 0` (cổng không chạy): đỏ đúng lý do |
| Cổng đỏ và thiếu ảnh: báo cả hai | Test script | T2 `check.sh: in CI a red gate and a missing image are both reported, the image last`: `ck GITHUB_ACTIONS=true CK_GATE=1`; in `1 1 yes`: mã 1, một lần gọi cổng, dòng cuối của đầu ra bắt đầu bằng `::error::Thiếu ảnh chuẩn feature/x/src/test/screenshots/X_new.png.`. Hiện tại in `1 0 yes`: đỏ |
| Thông báo chỉ chỗ ảnh CI vẽ | Test script | T3 `check.sh: the missing image error names the image CI draws in the artifact`: sau `ck GITHUB_ACTIONS=true`, đúng một dòng chứa nguyên văn `::error::Thiếu ảnh chuẩn feature/x/src/test/screenshots/X_new.png. Ảnh CI vẽ: feature/x/build/outputs/roborazzi/X_new_actual.png trong artifact build-and-test-reports`. Hiện tại 0 dòng: đỏ |
| Thiếu ảnh ở hai module | Test script | T4 `check.sh: in CI missing images of two modules are all reported after one gate run`: xóa `Y.png` rồi `ck GITHUB_ACTIONS=true`; in `1 2 1 1 1`: mã 1, hai dòng `::error::Thiếu ảnh chuẩn`, một lần gọi cổng, có cả hai task `verifyRoborazzi`. Hiện tại in `1 2 0 0 0`: đỏ |
| Không thiếu ảnh trên CI: như cũ | Test script (chặn, qua ngay) | T5 `check.sh: in CI with every image present the gate passes as before`: ghi `X_new.png` rồi `ck GITHUB_ACTIONS=true`; in `0 1 1 1 1 1 0`: mã 0, một lần gọi cổng có cả hai task `verifyRoborazzi`, có dòng `test-summary jvm`, có `== Cổng chất lượng: QUA`, không dòng `Thiếu ảnh chuẩn` |
| Cổng đỏ, không thiếu ảnh: mã của Gradle | Test script (chặn, qua ngay) | T6 `check.sh: a red gate without missing images exits with the Gradle code and no summary`: ghi `X_new.png` rồi `ck GITHUB_ACTIONS=true CK_GATE=2`; in `2 0 0 0`: mã 2, không `QUA`, không `test-summary`, không `Thiếu ảnh chuẩn` |
| Trên máy: như cũ | Test script (chặn, qua ngay) | T7 `check.sh: locally a missing image is recorded and the existing ones are kept`: `ck`; in `0 1 old recorded 1 1`: mã 0; lần gọi Gradle đầu có `:feature:x:recordRoborazziDebug`; `X_old.png` còn chữ `old`; `X_new.png` có chữ `recorded`; dòng cổng có `:feature:x:verifyRoborazziDebug`; có dòng `CHÚ Ý: đã ghi ảnh chuẩn mới: feature/x/src/test/screenshots/X_new.png` |
| Đối chứng: bỏ `exit 1` của khối thiếu ảnh thì test bắt được | Đột biến, không commit | Lệnh 1 của khối dưới bảng: T1 và T4 `FAIL` (mã 0 thay vì 1); trả lại bằng `git checkout -- scripts/check.sh` |
| Đối chứng: bỏ `verifyRoborazzi` của module thiếu ảnh (phương án C) thì test bắt được | Đột biến, không commit | Lệnh 2: T1 và T4 `FAIL` (dòng cổng thiếu task `verifyRoborazzi` của module thiếu ảnh); trả lại như trên |
| Cổng của dự án mẫu qua | Cổng chất lượng | `scripts/check.sh`: `== Cổng chất lượng: QUA`; `scripts/tests/run.sh` in `All script tests passed`; `scripts/history-refs.py` qua với `docs/auto-run.md`, `CLAUDE.md` đã sửa |
| CI qua | Kiểm tra thủ công (người: GitHub Actions) | `pr-check` của PR xanh; sau merge, `main-guard` xanh (chạy cổng đầy đủ vì PR đổi `scripts/check.sh`) |
| Trên CI thật, commit test có ảnh mới chạy hết test và có `_actual.png` | Kiểm tra thủ công (người: GitHub Actions, PR đầu tiên có ảnh chuẩn mới sau khi đồng bộ về một app) | Log `pr-check` của commit test có dòng test đỏ của test viết trước, dòng `The original file(...) was not found` và dòng `::error::Thiếu ảnh chuẩn ... Ảnh CI vẽ: ...`; artifact `build-and-test-reports` có tệp `_actual.png` đó |
| Tài liệu đúng quy tắc | Kiểm tra thủ công (người: đọc tài liệu) | Người duyệt đọc phần sửa của `docs/auto-run.md` bước 3, 5, mục Giao bước 3 đến 5 cho phiên con và `CLAUDE.md` mục Lệnh |

Lệnh đối chứng (chạy ở gốc repo, sau commit code; mỗi lần đổi thì `git diff --stat` phải cho thấy `scripts/check.sh` đã đổi trước khi chạy test):

```sh
# 1. Missing images no longer fail when the gate passes: T1 and T4 must FAIL.
perl -pi -e 's/^  exit 1 # missing reference images fail CI even when the gate passed$/  :/' scripts/check.sh
git diff --stat -- scripts/check.sh
scripts/tests/run.sh 2>&1 | grep '^FAIL - check.sh'
git checkout -- scripts/check.sh
# 2. The module with a missing image is not verified: T1 and T4 must FAIL.
perl -ni -e 'print unless /\Q# also for missing images, see above\E/' scripts/check.sh
git diff --stat -- scripts/check.sh
scripts/tests/run.sh 2>&1 | grep '^FAIL - check.sh'
git checkout -- scripts/check.sh
```

Phiên làm đúng hai thay đổi đó bằng công cụ sửa tệp cũng được (`CLAUDE.md`, mục Quy ước code). `scripts/tests/run.sh` thoát 1 khi có test đỏ; lệnh chỉ đọc các dòng `FAIL - check.sh`.

Mỗi dòng "Kiểm tra thủ công" ghi nơi chạy (L-085).

**Ngoại lệ viết test trước:** phần B của mục 3.1 (`docs/auto-run.md`, `CLAUDE.md`, `docs/lessons.md`, plan, ticket) chỉ là chữ, không có hành vi để viết test đỏ trước; người duyệt đọc (dòng cuối của bảng). Chú thích đầu `scripts/check.sh` cũng vậy.

### 4.1. Chạy thử

- **Đã chạy thử:** E là 1 (biến thể của `check.sh` có sẵn), nên mục này không bắt buộc; chạy để chắc điều phương án A dựa vào: Roborazzi làm gì khi kiểm một ảnh chưa có. Ngày 2026-12-09, máy dev (macOS, OpenJDK 21.0.13), dự án mẫu ở main `97ab934`, tạm chuyển `feature/sample/src/test/screenshots/SampleScreen_disabled_light.png` ra ngoài repo.
- **Lệnh:** `./gradlew --console=plain :feature:sample:testDebugUnitTest --rerun :feature:sample:verifyRoborazziDebug` (đúng cặp task mà cổng của `check.sh` gọi cho module có ảnh, sau khi sửa); rồi `scripts/failure-kind.sh <log>` và `scripts/failure-kind.sh --playbook <log>`; rồi `git checkout -- feature/sample/src/test/screenshots/SampleScreen_disabled_light.png`, `git status` sạch. Không chạy cả cổng `scripts/check.sh` bản đã sửa: phần đổi của script là luồng shell, do test T1 tới T7 kiểm (kết quả 4).
- **Kết quả:**
  1. Mã thoát 1, "34 tests completed, 1 failed": 33 test khác của `:feature:sample` chạy và qua. Test đỏ là `SampleScreenScreenshotTest > disabled_light`, lỗi `Roborazzi: The original file(.../feature/sample/src/test/screenshots/SampleScreen_disabled_light.png) was not found.`
  2. Task đỏ là `:feature:sample:testDebugUnitTest` ("There were failing tests"), không phải `verifyRoborazziDebug`. `failure-kind.sh` in `tests`; `--playbook` in `khong-co`.
  3. Roborazzi ghi `feature/sample/build/outputs/roborazzi/SampleScreen_disabled_light_actual.png` (35.282 byte) và `SampleScreen_disabled_light_compare.png`. Tệp `_actual.png` giống từng byte ảnh chuẩn đã chuyển đi (`cmp`), tức đúng ảnh máy vẽ. Tên tệp khớp cách `check.sh` sửa dựng đường dẫn trong thông báo (`<module>/build/outputs/roborazzi/<Tên>_actual.png`).
  4. Khối test T1 tới T7 của mục 4 (phần dựng repo giả đúng như khối ở mục 4), chép vào một script tạm ngoài repo (không commit), chạy với bản sao của `scripts/check.sh` ở `97ab934`: T1 in `1 0 0 0 0 0`, T2 `1 0 yes`, T3 `0`, T4 `1 2 0 0 0` (đỏ đúng lý do: cổng không chạy); T5, T6, T7 qua. Với bản sao đã sửa đúng như mục 3.1, phần A: cả bảy qua (thông báo thiếu ảnh sau lần chạy thử thêm cụm "lấy ở lần chạy của commit có code của màn" sau "build-and-test-reports"; T2, T3 chỉ so phần đầu dòng tới đó, nên kết quả không đổi). Đột biến 1 (lệnh 1 của mục 4): T1 in `0 1 1 1 0 1`, T4 `0 2 1 1 1`, chỉ hai test đó đỏ. Đột biến 2 (lệnh 2): T1 in `1 1 0 1 0 0`, T4 `1 2 1 0 0`, chỉ hai test đó đỏ.
- **Chưa thử:** CI Linux (kiểm tay ở mục 4, sau khi đồng bộ về một app). Tải artifact từ phiên cloud cũng chưa thử: proxy của phiên cloud có thể chặn (`docs/auto-run.md`, bước 8, ý tra bảng tra lỗi), nên phiên cloud (Linux) chạy `scripts/check.sh` trên máy để tự ghi ảnh mới (mục 3.1, phần B, ý 1b).

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** 7 (CI: `scripts/check.sh`, cổng chất lượng của mọi PR và của `main-guard`). Rủi ro Cao, cần duyệt chéo.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Một script và test của nó, cộng hai tài liệu quy tắc; script là cổng của mọi module |
| B. Độ rõ của yêu cầu | 1 | Issue và bài học rõ, nhưng nêu hai hướng; plan chọn một, người duyệt xác nhận (mục 8, câu 1) |
| C. Khả năng kiểm chứng tự động | 1 | Test script với `gradlew` giả và hai đối chứng; hành vi Roborazzi đã chạy thử; lần chạy trên CI thật kiểm tay |
| D. Ảnh hưởng chéo | 2 | Đổi lúc CI đỏ khi thiếu ảnh (sau cổng thay vì trước), mọi app dùng; `main-guard` xếp lỗi khác (mục 6); PR #594 đang mở cũng sửa `CLAUDE.md` và `scripts/tests/run.sh` |
| E. Độ mới của kỹ thuật | 1 | Biến thể của luồng `check.sh` có sẵn; Roborazzi đã dùng |
| **Tổng** | 7 | **Mức: Cao (điểm chặn 7)** |

## 6. Ảnh hưởng chéo

- File dùng chung bị chạm: `scripts/check.sh` (cổng của `pr-check`, `main-guard`, bước 5 của phiên), `docs/auto-run.md`, `CLAUDE.md`. Mọi app nhận thay đổi qua đợt đồng bộ (`docs/ops/to-app.md`).
- Thời gian CI: PR thiếu ảnh nay chạy trọn cổng trước khi đỏ. Đổi lại, không cần thêm một lần đẩy ảnh giữ chỗ.
- `main-guard`: nhánh chính thiếu ảnh (chỉ xảy ra khi đi vòng `pr-check`) nay làm `failure-kind.sh` in `tests` nếu chỉ task test đỏ, nên `main-guard` chạy lại cổng một lần rồi đỏ, thay vì đỏ ngay. Kết quả cuối không đổi; không sửa `failure-kind.sh` (mục 8, câu 3).
- PR #592 (bài học L-201, chỉ `docs/lessons.md`): nên merge trước, để task ghi L-201 `applied` (mục 3.1, phần B, ý 4).
- PR #594 (from-app #591) sửa `CLAUDE.md` và `scripts/tests/run.sh` ở chỗ khác: git gộp được; merge sau thì cập nhật nhánh trước khi merge.
- Đề xuất thứ tự: sau khi PR #592 merge, trong phiên có người, khi không có danh sách chạy `running`.

## 7. Điều kiện dừng riêng

- Test T5, T6 hay T7 (hành vi cũ) đỏ sau khi sửa `scripts/check.sh`: dừng, vì plan không định đổi các hành vi đó.
- Cần sửa `.github/workflows/` hay `scripts/failure-kind.sh` để phương án A chạy: dừng, vì plan không nêu.
- Lúc bắt đầu task hay lúc gọi `merge-if-green.sh` có danh sách chạy `running`: dừng, chờ phiên kết thúc.

## 8. Câu hỏi cho người duyệt

1. Phương án. Đề xuất A: `check.sh` trên CI chạy hết cổng, kiểm ảnh cả module thiếu ảnh, rồi mới báo thiếu ảnh và luôn đỏ (bảng ở mục 3.1). Ảnh giữ chỗ (B) không được ghi vào tài liệu như một cách làm; tài liệu nói không thêm ảnh giữ chỗ.
2. Ticket `auto_run: false` (làm có người, như T-100), nên plan, ticket và `docs/lessons.md` đi chung PR của task. Đề xuất giữ; anh muốn để phiên tự chạy làm thì bỏ dòng `auto_run`, và bỏ ba file đó khỏi mục 3.2.
3. `main-guard` với nhánh chính thiếu ảnh chạy lại cổng một lần trước khi đỏ (mục 6). Đề xuất để nguyên: chỉ xảy ra khi đi vòng `pr-check`, kết quả cuối vẫn đỏ. Muốn đỏ ngay thì cần sửa thêm `scripts/failure-kind.sh` (nhận dòng `Thiếu ảnh chuẩn` là `other`), một file của cổng nữa.
4. Dòng `::error::` thiếu ảnh in sau log của Gradle. Bước "Bình luận lỗi vào PR" chỉ lấy 150 dòng đầu khớp mẫu, nên PR có rất nhiều test đỏ có thể không thấy dòng thiếu ảnh trong bình luận; dòng vẫn có trong chú thích của job và cuối log. Đề xuất chấp nhận, không sửa `.github/`.
5. Lần chạy `pr-check` của commit code cố ý đỏ khi ảnh chuẩn mới còn thiếu (để có `_actual.png` của màn thật), và `failure-kind.sh --playbook` in `khong-co`, nên theo bước 8 lần đỏ đó tính vào 3 lần sửa. Plan không thêm quy tắc mới. Anh có muốn loại lần đỏ chỉ vì thiếu ảnh chuẩn (log chỉ có dòng `Thiếu ảnh chuẩn` và test `The original file(...) was not found` của chính các ảnh đó) khỏi 3 lần sửa không? Nếu có thì cần thêm một câu ở bước 8 của `docs/auto-run.md`, ngoài phạm vi hiện tại của plan.

## 9. Quyết định duyệt

- **Quyết định:** Duyệt
- **Người duyệt:** tuanldas, **duyệt chéo:** tuanldas
- **Ghi chú:** AI ghi theo lời dev tuanldas, nguyên văn: "nhận hết" (2026-12-09, trả lời các câu ở mục 8); "oke" (review trên GitHub, 2026-12-09T04:38Z); "Bạn cứ merge đi ko sao" (2026-12-09). Chủ ticket Nhật chưa duyệt; dev tuanldas quyết định merge không chờ, Nhật xác nhận sau. Đây là lệch khỏi quy tắc duyệt chéo của `docs/risk-scoring.md` (nhóm có hai dev), do dev quyết. Trả lời mục 8 theo đề xuất: câu 1, phương án A, tài liệu nói không thêm ảnh giữ chỗ; câu 2, giữ `auto_run: false`, plan, ticket và `docs/lessons.md` đi chung PR của task; câu 3, để nguyên, `main-guard` chạy lại cổng một lần trước khi đỏ, không sửa `scripts/failure-kind.sh`; câu 4, chấp nhận, không sửa `.github/`; câu 5, giữ như hiện nay: lần đỏ chỉ vì thiếu ảnh chuẩn vẫn tính vào 3 lần sửa, không thêm câu vào bước 8 của `docs/auto-run.md`.

## 10. Nhật ký thực hiện

### Làm có người 2026-12-09, phiên bản plan 1

- **Kết quả:** merge bằng PR #599 (CI của PR này), khi dev tuanldas cho merge.
- **Nhánh, PR:** `claude/T-112-anh-chuan-test-truoc`, https://github.com/VGL-Studio/app-project-template/pull/599. Commit test `01481ba`, code `f80f5cc`, tài liệu `aad85bd`.
- **Đã làm:** mục 3.1 phần A (`scripts/check.sh`: chú thích đầu file, nhánh CI thêm `verifyRoborazzi` cho module thiếu ảnh, cổng có `gate_status`, khối báo thiếu ảnh chuyển xuống sau cổng) và phần B (`docs/auto-run.md` bước 3, mục Giao bước 3 đến 5 cho phiên con, bảng bước 5; `CLAUDE.md` mục Lệnh; L-201 `applied`). Không có file ngoài mục 3.2.
- **Test viết trước:** T1 tới T7 trong `scripts/tests/run.sh`, commit trước code. Trên `check.sh` cũ: T1 `1 0 0 0 0 0`, T2 `1 0 yes`, T3 `0`, T4 `1 2 0 0 0` (đỏ đúng lý do: cổng không chạy); T5, T6, T7 qua (test chặn); `4 script test(s) failed`, không test nào khác đỏ. Sau code cả bảy qua. File test không đổi sau commit test. Đột biến 1 (bỏ `exit 1` của khối thiếu ảnh): chỉ T1 `0 1 1 1 0 1`, T4 `0 2 1 1 1` đỏ. Đột biến 2 (bỏ `verifyRoborazzi` của module thiếu ảnh): chỉ T1 `1 1 0 1 0 0`, T4 `1 2 1 0 0` đỏ. Cả hai làm bằng công cụ sửa tệp, trả bằng `git checkout -- scripts/check.sh`.
- **Rà soát độc lập:** phiên chính giao sau khi mở PR; kết quả ghi trong mô tả PR.
- **Kết quả CI:** CI của PR này. Trên máy dev: `scripts/tests/run.sh` in `All script tests passed`; `scripts/history-refs.py` sạch. Không chạy Gradle thật (lời giao của phiên chính); hành vi Roborazzi với ảnh thiếu đã chạy thử ở mục 4.1.
- **Lệch so với plan:** (1) Hai đột biến làm bằng công cụ sửa tệp thay cho lệnh `perl` (mục 4 cho phép). (2) Bộ test đầy đủ sau sửa chạy ở commit tài liệu, không chạy riêng ở commit code; `check.sh` và `run.sh` hai commit giống nhau, ở commit code đã chạy khối T1 tới T7 với `check.sh` mới, cả bảy qua. (3) T3 có lần `ck_reset` và `ck` riêng như mục 4 ghi cho mọi ca. (4) Khối test có thêm một đoạn chú thích ngắn mô tả repo giả.
- **Việc còn lại:** `main-guard` của commit merge (chạy cổng đầy đủ vì PR đổi `scripts/check.sh`). Kiểm tay ở mục 4 trên CI thật (người: PR đầu tiên có ảnh chuẩn mới sau khi đồng bộ về một app). Chủ ticket Nhật xác nhận lần duyệt (mục 9). App nhận qua đợt đồng bộ của `scripts/template-sync.sh`.
