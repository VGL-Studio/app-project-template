---
ticket: T-113
title: Thời hạn của pr-check, captureRoboImage trong dòng chú thích, không chạy hai bản build Gradle cùng lúc
status: done                 # draft | approved | stopped | done
version: 1                   # tăng khi plan được sửa lại sau phản hồi hoặc sau khi dừng
risk_score:                  # chạm điểm chặn 7, không tính điểm
risk_level: high             # low | medium | high
token_estimate: 22.2M        # cỡ M, số gợi ý 22.2M của scripts/token-usage.py estimate (2026-12-09, trung vị 40 task M); không chỉnh
blocking_points: [ci]
run_order: 1                 # trước T-114, dev tuanldas nhận theo đề xuất 2026-12-09
reviewer: tuanldas           # chủ ticket Nhật chưa duyệt, xác nhận sau (mục 9)
cross_reviewer: tuanldas     # dev tuanldas giữ cả hai vai do dev quyết, lệch khỏi quy tắc duyệt chéo (mục 9)
approved_at: 2026-12-09
lane:                        # để trống: phiên tự chạy
---

# PLAN T-113: THỜI HẠN CỦA PR-CHECK, CAPTUREROBOIMAGE TRONG DÒNG CHÚ THÍCH, KHÔNG CHẠY HAI BẢN BUILD GRADLE CÙNG LÚC

## 1. Tóm tắt

Ba việc của issue `from-app` #587 (app Pocawall), việc 1, 2 và 4; việc 3 là T-114.

- Job `build-and-test` của `pr-check.yml` nâng `timeout-minutes` từ 45 lên 90, bằng job `guard` của `main-guard.yml`. Dòng PB-16 của bảng tra lỗi sửa cho khớp `auto-run.md` mục Tiếp tục task đã dừng: lần chạy lại vẫn hết giờ là lỗi hạ tầng, task chưa xong nhưng không bị coi là dừng. Mẫu danh sách chạy ghi thời gian hai bước nặng của CI.
- `scripts/check.sh` bỏ các dòng chú thích (sau khoảng trắng đầu dòng: `//`, `/*`, hay `*` đi liền khoảng trắng, `/` hoặc hết dòng) trước khi đếm lời gọi chụp ảnh và lấy đường dẫn ảnh chuẩn. Dòng code bắt đầu bằng `*arrayOf(` (toán tử trải mảng) vẫn được đếm.
- `docs/auto-run.md`: mỗi lúc chỉ một lệnh Gradle trong phiên, kể cả phiên con; phiên chính chờ `check.sh` đầu phiên xong rồi mới giao bước 3 đến 5, và không chạy `check.sh` nền trong lúc phiên con có thể chạy Gradle.

Kiểm bằng test mới của `scripts/tests/run.sh`: một câu đọc thời hạn của `build-and-test`, bốn câu chạy `check.sh` thật trên một repo giả có `gradlew` giả.

## 2. Hiểu yêu cầu

Ticket quy trình, không có spec nghiệp vụ. Nguồn: issue #587 (`[from-app] CI và script: ...`), bài học L-202 (đang ở PR #592, `accepted`, chưa merge); bài học L-001, L-004, L-016 của app.

Đọc lại nguồn ở app bằng `gh api` (phiên của mẫu không cần checkout app):

```
gh api repos/VGL-Studio/diy-wallpaper-vgl/contents/docs/lessons.md -H 'Accept: application/vnd.github.raw' | sed -n '/^### L-001\./,/^### L-002\./p'
gh api 'repos/VGL-Studio/diy-wallpaper-vgl/actions/runs/45271778351/jobs?filter=all' --jq '.jobs[] | select(.name == "build-and-test") | [.run_attempt, .conclusion, ([.steps[] | select(.name | test("Cổng|release")) | "\(.name)=\(.conclusion) \(.started_at[11:16])-\(.completed_at[11:16])"] | join("; "))]'
gh api repos/VGL-Studio/diy-wallpaper-vgl/contents/.github/workflows/pr-check.yml -H 'Accept: application/vnd.github.raw' | grep -n 'timeout-minutes'
```

| Việc của #587 | Đối chiếu với code của mẫu (`origin/main` `97ab934`, 2026-12-09) | Cách hiểu của AI |
| --- | --- | --- |
| 1. Thời hạn `pr-check` | Chưa sửa: `.github/workflows/pr-check.yml` dòng 39 vẫn `timeout-minutes: 45`; app cũng vẫn 45. Dòng PB-16 của `docs/ops/failure-playbook.md` vẫn ghi "Lần chạy lại vẫn hết giờ: không sửa workflow, dừng task", trái câu "Task chưa xong vì hết hạn mức hay lỗi hạ tầng thì không bị coi là dừng" của `auto-run.md` mục Tiếp tục task đã dừng. Mục Số liệu của `docs/templates/run.md` chưa có dòng thời gian bước của CI | Nâng thời hạn, không tách job (mục 3.1, A). PB-16 theo `auto-run.md`. Thêm một dòng Số liệu |
| 2. `captureRoboImage` trong chú thích | Chưa sửa: `scripts/check.sh` dòng 54 đếm bằng `grep -rho` trên mọi dòng của thư mục test; dòng 58 và 60 lấy đường dẫn cũng trên mọi dòng. Đã chạy thử trên repo giả (mục 4.1): một dòng KDoc nhắc lời gọi làm `check.sh` thoát 1 với `mọi captureRoboImage phải ghi rõ đường dẫn` | Bỏ dòng chú thích ở cả ba chỗ: lời gọi trong chú thích không phải lời gọi, và ví dụ có đường dẫn trong KDoc không đòi ảnh chuẩn |
| 3. Enum điều hướng bị R8 bỏ | Chưa sửa | T-114 |
| 4. `check.sh` nền cùng phiên con | Chưa sửa, và `auto-run.md` còn gợi ý: mục Giao bước 3 đến 5, ý đầu, ghi "để phiên chính làm việc khác song song: chạy `check.sh` nền". Mục Kiểm tra build ở chế độ nền, ý 4, chỉ dặn phiên chính chờ trước lần chạy Gradle "của task", không nói tới phiên con. Dòng PB-21 đã có cách chữa sau khi lỗi xảy ra, chỉ nêu nguyên nhân daemon của phiên bản Gradle cũ | Thêm quy tắc phòng: mỗi lúc một lệnh Gradle. Không giảm `-Xmx` (mục 3.1, C) |

Thiết kế tham chiếu: Không có thiết kế riêng (ticket quy trình).

ADR liên quan: ADR-0047 (bộ build và kiểm tra code, quy tắc 6.2 về lời gọi chụp ảnh: giữ nguyên ý, chỉ không đếm chú thích), ADR-0039 (`main-guard-verified.sh` đọc job `build-and-test` và bước "Cổng chất lượng (scripts/check.sh)": không đổi tên), ADR-0042 (runner tự host cho job nặng), ADR-0029, ADR-0032.

## 3. Giải pháp

### 3.1. Cách làm

**A. `.github/workflows/pr-check.yml` (sửa).**

- Job `build-and-test`: `timeout-minutes: 45` thành `timeout-minutes: 90`. Không đổi bước, tên job, tên bước, bộ lọc hay `permissions`.
- Thêm chú thích ngay trên dòng đó (tiếng Anh): thời hạn bằng job `guard` của `main-guard.yml`; job chạy cả `check.sh` lẫn bản release, mà ở một app trên `ubuntu-latest` `check.sh` đã mất 30 tới 34 phút và bản release thêm 10 tới 15 phút; đổi thì đổi cùng `guard`. Chú thích không ghi mã bài học hay mã ticket.
- Không tách bước "Build bản release (R8)" thành job riêng, vì:
  - `scripts/merge-if-green.sh` (`REQUIRED_CHECKS=("build-and-test")`, file được bảo vệ) và `scripts/main-guard-verified.sh` (`GATE_JOB`) chỉ biết job `build-and-test`: job mới phải vào cả hai, và một PR có job release đỏ vẫn merge được nếu quên một chỗ.
  - Job riêng lặp lại checkout, `setup-java`, Gradle khởi động lạnh; trên runner tự host dùng một lần (ADR-0042) không có bộ nhớ đệm chung giữa hai job, nên tổng thời gian dài hơn.
  - Đầu mỗi job tính tiền ít nhất một phút; `pr-check` cố ý chỉ có một job (chú thích đầu file).
- Số đo của app (mục 4.1): bước release bị hủy sau 10 tới 15 phút ở mọi lần hết giờ, lần qua mất 10 phút sau cổng 20 phút; tổng cần khoảng 45 tới 50 phút trên `ubuntu-latest`. 90 phút để chừa cho bộ test lớn dần (ở app từ 2434 lên 3356 test trong một phiên). Cái giá: một test treo giữ runner tới 90 phút thay vì 45 (mục 8, câu 1).

**B. `scripts/check.sh` (sửa), vòng lặp từng module (dòng 45 tới 86 hôm nay: từ `for dir in app/ core/*/ feature/*/; do` tới `done`).**

- Trước dòng `calls=`, gom một lần các dòng có lời gọi mà không phải dòng chú thích:
  `code_lines="$({ grep -rh 'captureRoboImage[(]' "${test_dirs[@]}" || true; } | { grep -vE '^[[:space:]]*(//|/\*|\*([[:space:]]|/|$))' || true; })"`
  (viết theo đúng cách này hay tương đương; `[(]` khớp đúng dấu mở ngoặc như mẫu hôm nay; cả hai lệnh `grep` có `|| true` vì `set -o pipefail`). Mẫu bỏ dòng mà sau khoảng trắng đầu dòng là `//`, `/*`, hay `*` đi liền khoảng trắng (dòng KDoc ` * ...`), `/` (dòng ` */`) hoặc hết dòng (dòng ` *` rỗng). Dòng code bắt đầu bằng `*` đi liền chữ, như `*arrayOf(captureRoboImage(...)),` (toán tử trải mảng), vẫn được đếm: mẫu rộng `\*` bỏ cả dòng đó, và câu C3 đỏ với mẫu rộng (mục 4.1).
- `calls`, `expected`, `named` đọc từ `"${code_lines}"` (here-string `<<<`) thay vì `grep -r` trên thư mục: `calls` đếm `grep -o 'captureRoboImage[(]'`; `expected` và `named` giữ đúng biểu thức `captureRoboImage\("src/test/screenshots/[^"]+\.png"` hôm nay. Biến rỗng thì cả ba ra 0 hay rỗng, module bị bỏ qua như module không có lời gọi.
- Chú thích (tiếng Anh) ngay trên dòng `code_lines`: dòng chú thích (`//`, `/*`, dòng KDoc bắt đầu bằng `* `, ` */` hay ` *` rỗng) không phải lời gọi, nên một KDoc nhắc lời gọi không làm cổng đỏ, và đường dẫn trong ví dụ của KDoc không đòi ảnh chuẩn. Chú thích không có chuỗi `captureRoboImage` đi liền dấu mở ngoặc, để không tự khớp nếu ai đó đổi cách đếm.
- Giới hạn có chủ ý, ghi trong chú thích: chú thích ở cuối một dòng code (`foo() // ...`) vẫn được tính như hôm nay; dòng KDoc viết dính `*captureRoboImage(...)` (không khoảng trắng sau `*`) vẫn được tính, ktlint không đổi nhưng KDoc theo mẫu có khoảng trắng; dòng code bắt đầu bằng `* ` (phép nhân xuống dòng, có khoảng trắng) bị bỏ qua, ktlint đặt toán tử ở cuối dòng nên không gặp trong code đã qua ktlint. Dòng bắt đầu bằng `*` đi liền chữ (trải mảng `*arrayOf(...)`) là code và được đếm.
- Không đổi phần còn lại: ghi ảnh khi thiếu ở máy, báo thiếu ảnh trên CI, lệnh Gradle.

**C. Tài liệu.**

- `docs/ops/failure-playbook.md`:
  - Dòng PB-16, cột Việc phải làm, thay câu "Lần chạy lại vẫn hết giờ: không sửa workflow, dừng task (giữ nhánh và PR), ghi vào Cần người kiểm tra thời gian của từng bước." bằng: lần chạy lại vẫn hết giờ là lỗi hạ tầng, task chưa xong nhưng không bị coi là dừng (`auto-run.md`, mục Tiếp tục task đã dừng): không sửa workflow, giữ nhánh và PR, plan và ticket giữ `approved`, task phụ thuộc bị bỏ qua; ghi vào Cần người kiểm tra thời gian của từng bước (lệnh `gh run view <id> --json jobs` đã có trong dòng) và soạn danh sách chạy nháp với cùng phiên bản plan và tên nhánh. Cột Mẫu, Loại và các câu khác giữ nguyên.
  - Dòng PB-21, cột Việc phải làm, câu nguyên nhân thêm: "hay hai bản build Gradle chạy cùng lúc trong một phiên (`check.sh` nền và phiên con, `auto-run.md` mục Giao bước 3 đến 5)". Cách chữa giữ nguyên.
- `docs/templates/run.md`, mục Số liệu: thêm dòng `| Thời gian bước "Cổng chất lượng (scripts/check.sh)" và "Build bản release (R8)" của \`pr-check\`, lần chạy dài nhất | T-NNN: cổng; release; thời hạn của job |`, ngay sau dòng "Số vòng CI của từng task". Lệnh đo không đặt trong ô của bảng (nó có nhiều dấu `|`, bảng sẽ vỡ) mà trong một chú thích mới ngay trên bảng, sau chú thích "Đầu vào để hiệu chỉnh ..." có sẵn, để phiên không phải tìm: `<!-- Thời gian bước của pr-check: gh run view <id> --json jobs --jq '.jobs[] | select(.name == "build-and-test") | .steps[] | select(.name | test("Cổng|release")) | [.name, .conclusion, .startedAt, .completedAt] | @tsv'. Bước có conclusion "skipped" ghi "bỏ qua", không ghi 0 phút; bước "cancelled" ghi "hết giờ". -->`. Cột `.conclusion` để bước bị bỏ qua (ví dụ bước release khi PR không đổi thư viện hay tệp build) không bị ghi là 0 phút. Mục đích: thấy sớm khi gần thời hạn.
- `docs/auto-run.md`:
  - Bước 5, bảng quy tắc của `check.sh`, dòng lời gọi chụp ảnh không ghi đường dẫn: thêm "Dòng chú thích (bắt đầu bằng `//`, `/*`, `* `, `*/` hay chỉ `*`) không tính."
  - Mục Kiểm tra build ở chế độ nền, ý 3: "Chưa chạy Gradle" thành "Chưa chạy Gradle, và chưa giao bước 3 đến 5 cho phiên con". Ý 4: "Trước lần chạy Gradle đầu tiên của task" thêm "(của phiên chính hay phiên con)".
  - Mục Giao bước 3 đến 5, ý đầu: bỏ "chạy `check.sh` nền," khỏi danh sách việc song song; thêm câu: "Mỗi lúc chỉ một lệnh Gradle trong phiên, tính cả phiên chính và mọi phiên con: hai bản build cùng lúc, mỗi bản có `-Xmx4g` (`gradle.properties`) cộng daemon Kotlin và tiến trình test, vượt bộ nhớ của máy và hệ điều hành giết một daemon (`Gradle build daemon disappeared unexpectedly`, PB-21). Trong lúc phiên con có thể chạy Gradle, phiên chính chỉ làm việc không chạy Gradle (chờ CI, chuẩn bị bước 1 và 2 của task sau, viết báo cáo); không giao hai phiên con chạy Gradle cùng lúc."
  - Ý cuối của mục đó ("Không sửa file trong thư mục đang chạy `check.sh` nền") giữ nguyên.
- Không giảm `org.gradle.jvmargs` để hai bản build vừa bộ nhớ: cổng chất lượng của mọi app dùng cùng tệp, giảm bộ nhớ có thể làm chính `check.sh` thiếu bộ nhớ, và không có số đo nào cho mức an toàn.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `.github/workflows/pr-check.yml` | `build-and-test`: `timeout-minutes: 90` và chú thích (3.1 A) |
| Sửa | `scripts/check.sh` | Bỏ dòng chú thích khi đếm lời gọi và lấy đường dẫn (3.1 B) |
| Sửa | `scripts/tests/run.sh` | Phần dựng và các test của mục 4 |
| Sửa | `docs/ops/failure-playbook.md` | Dòng PB-16 (Việc phải làm), dòng PB-21 (nguyên nhân) |
| Sửa | `docs/templates/run.md` | Mục Số liệu: dòng thời gian bước của `pr-check`, chú thích có lệnh đo ngay trên bảng |
| Sửa | `docs/auto-run.md` | Bước 5 (bảng quy tắc), mục Kiểm tra build ở chế độ nền, mục Giao bước 3 đến 5 |

Nơi đọc file bị đổi (`scripts/plan-check.py`, quy tắc 2). Không file nào dưới đây phải sửa:

- `.github/workflows/pr-check.yml` được đọc bởi `scripts/tests/run.sh` (các hàm `pr_steps`, `pr_sim`, `pr_job_if_draft`...: không hàm nào đọc `timeout-minutes` của job; `pr_docs_step_tools` đọc `timeout-minutes: 10` của bước chỉ tài liệu, không đổi), `scripts/main-guard-verified.sh` và `scripts/ui-test-needed.sh` (danh sách tệp của cổng, theo tên tệp), `scripts/merge-if-green.sh` (tên job `build-and-test`, không đổi), `scripts/failure-kind.sh`, `scripts/push-probe.sh`, `scripts/runner-check.sh`, `scripts/ui-test-verdict.sh`, `scripts/wait-run.sh` (nhắc tên workflow hay tên job, không đọc thời hạn; `wait-run.sh --timeout` mặc định 40 phút và in "Gọi lại script để chờ tiếp" khi lần chạy chưa xong, nên lần chạy dài hơn chỉ cần gọi lại như hôm nay), `scripts/plan-check.py` (nhắc trong thông báo), `.github/workflows/main-guard.yml` (nhắc trong chú thích), `scripts/check.sh` (nhắc trong chú thích đầu file), `scripts/tests/playbook/PB-02.log` và `scripts/tests/playbook/PB-17.log` (log chép lại, có tên workflow; các câu `playbook:` đọc chúng theo mẫu, không theo thời hạn). Hai chỗ chờ có ngưỡng thời gian riêng, không đọc thời hạn của job và không sửa: `scripts/run-watchdog.py` bỏ qua phiên im lặng khi có workflow đang chạy chỉ tới `WATCHDOG_HARD_MINUTES` (mặc định 90 phút, tính từ commit cuối của phiên), nên một lần `build-and-test` gần chạm 90 phút cộng thời gian xếp hàng có thể làm nó mở issue `session-stalled` nhầm (người xem thấy workflow còn chạy thì bỏ qua, issue tự đóng khi phiên có commit mới); `scripts/merge-if-green.sh --update` chờ CI tối đa `MERGE_UPDATE_TIMEOUT_SECONDS` (mặc định 1800 giây, 30 phút), hết giờ in "Đã chờ hết 1800 giây; gọi lại script." và trả mã 2, nên lần chạy dài hơn chỉ cần gọi lại như hôm nay.
- `scripts/check.sh` được chạy hay nhắc bởi `.github/workflows/pr-check.yml`, `.github/workflows/main-guard.yml` (bước "Cổng chất lượng": cách gọi không đổi), `scripts/main-guard-verified.sh`, `scripts/ui-test-needed.sh` (danh sách tệp của cổng: tệp nằm sẵn trong đó, nên `main-guard` của commit merge chạy `full`), `scripts/merge-if-green.sh`, `scripts/local-setup.sh`, `scripts/runner-check.sh`, `scripts/plan-check.py`, `scripts/failure-kind.sh`, `scripts/tests/run.sh` (nhắc tên, không đọc dòng đếm), `app/src/test/kotlin/com/vglstudio/template/ProductionPropertiesTest.kt` (nhắc tên), `scripts/env-canary.sh` (chạy `check.sh` trên nhánh chính, chỉ đọc mã thoát), `scripts/cloud-env-check.sh`, `scripts/design-compare.sh`, `scripts/new-app.sh`, `scripts/template-sync.sh`, `scripts/ui-test-on-emulator.sh` (nhắc tên trong chú thích hay thông báo). `scripts/plan-check.py`, quy tắc 9, kiểm lời gọi trong plan theo cách riêng của nó, không gọi `check.sh`.
- `scripts/tests/run.sh` được chạy hay nhắc bởi `.github/workflows/pr-check.yml`, `.github/workflows/main-guard.yml`, `scripts/check.sh`, `scripts/local-setup.sh`, `scripts/main-guard-verified.sh`, `scripts/merge-if-green.sh`, `app/src/test/kotlin/com/vglstudio/template/ProductionPropertiesTest.kt`, và log chép lại `scripts/tests/playbook/PB-23.log`. Plan chỉ thêm test, không đổi cách gọi hay tên file.
- `docs/ops/failure-playbook.md` được `scripts/failure-kind.sh` đọc (cột Mẫu và Loại, thứ tự dòng): plan không đổi cột Mẫu, Loại hay thứ tự, nên các câu `playbook:` có sẵn (PB-16, PB-21, "every row has a log file") giữ nguyên. Các script khác chỉ nhắc đường dẫn trong thông báo.
- `docs/templates/run.md` được `scripts/tests/run.sh` đọc ở một câu (mục Cần người kiểm tra có dòng `- [ ]`): plan chỉ thêm một dòng bảng và một dòng chú thích `<!-- ... -->` vào mục Số liệu.
- `docs/auto-run.md` được nhắc bằng đường dẫn trong chú thích và thông báo của nhiều script và workflow (ví dụ `scripts/wait-run.sh`, `scripts/save-branch.sh`, `scripts/push-on-commit.sh`, `scripts/failure-kind.sh`, `.github/workflows/resume-run.yml`, `.github/workflows/device-session.yml`, `.github/workflows/start-run.yml`, `scripts/auto-start-check.py`, `scripts/cloud-env-check.sh`, `scripts/cloud-setup.sh`, `scripts/main-guard-status.sh`, `scripts/resume-check.py`, `scripts/run-check.py`, `scripts/run-watchdog.py`, `scripts/schedule-idle.py`, `scripts/status.py`, log chép lại `scripts/tests/playbook/PB-17.log`); không script nào mở hay đọc nội dung tệp, chỉ trỏ tới bước hay mục. Plan không đổi tên mục nào, chỉ sửa câu trong bước 5 và hai mục nêu trên.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm (quyền của Android). Quyền của workflow cũng không đổi: `pr-check.yml` giữ khối `permissions`.
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

Không có. Mọi phần dùng mẫu có sẵn; cách lọc của 3.1 B đã chạy thử trên repo giả (mục 4.1).

### 3.5. Hành vi đã có bị đổi

Plan không sửa code Kotlin (`scripts/existing-tests.py` in "Không có tên nào để tìm (plan không sửa file Kotlin ngoài test)."). Bảng ghi các câu `expect` có sẵn mà phần đổi chạm tới; không câu nào phải viết lại.

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| `build-and-test` hết giờ sau 45 phút | Sau 90 phút | Không có câu nào đọc thời hạn của job | Câu mới T1 (mục 4) |
| Bước chỉ tài liệu có `timeout-minutes: 10` | Như cũ | `pr_docs_step_tools`: câu `pr-check: the docs-only step checks its tools ...` | Giữ |
| Dòng PB-16, PB-21 khớp mẫu và trả loại `chay-lai` | Như cũ, chỉ đổi cột Việc phải làm | `playbook: PB-16 a job cancelled at its time limit ...`, `playbook: PB-21 a Gradle daemon disappeared -> chay-lai`, các câu "every row has a log file", "every pattern of the real table is valid" | Giữ |
| `check.sh` đếm mọi dòng có lời gọi chụp ảnh | Bỏ dòng chú thích | Không có câu nào chạy phần đếm của `check.sh` | Câu mới C1 tới C4 (mục 4) |

## 4. Kiểm thử

Mọi test nằm trong `scripts/tests/run.sh`. Tên test là chuỗi đầu của `expect`.

Chỗ đặt trong `scripts/tests/run.sh`:

- T1: hàm `pr_job_timeout` ngay sau hàm `pr_job_if_draft` (nhóm hàm `pr_...` đọc `pr-check.yml`); câu `expect` của T1 ngay sau câu `expect "pr-check: the docs-only step checks python3, jq and java first and has its own timeout" ...`, trước chú thích `# A draft PR runs no step of build-and-test ...`.
- `cs_run` và C1 tới C4: một khối mới, có chú thích đầu khối (tiếng Anh), ngay trước khối của `java-check.sh` (chú thích `# java-check.sh stops scripts/check.sh before Gradle ...`), tức sau câu cuối của khối `env-canary`. Chỗ này khác chỗ của T-114 (ngay sau khối `secret-scan`): giữa hai chỗ là cả khối `env-canary`, nên hai plan không sửa cùng dòng.

**Phần dựng của C1 tới C4** (vào commit test): hàm `cs_run <case>` dựng repo giả `"$work/cs/<case>"`:

- `scripts/check.sh` chép từ repo thật; `scripts/java-check.sh`, `scripts/tests/run.sh`, `scripts/test-summary.sh` là tệp giả `exit 0` có quyền chạy; `gradlew` giả ghi `"$*"` thêm vào `gradlew.args` rồi `exit 0`.
- Module `feature/x`: `build.gradle.kts` rỗng, `src/test/kotlin/XTest.kt` do từng ca ghi, thư mục `src/test/screenshots/`.
- Chạy `(cd "$work/cs/<case>" && GITHUB_ACTIONS=true bash scripts/check.sh)`, giữ mã thoát, stdout và stderr gộp vào `out.log`. `GITHUB_ACTIONS=true` để `check.sh` không ghi ảnh (đường CI), nên ảnh thiếu là lỗi.
- In `<mã thoát> <yes|no: out.log có dòng "== Cổng chất lượng: QUA"> <yes|no: gradlew.args có ":feature:x:verifyRoborazziDebug">`.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| Việc 1: thời hạn của `build-and-test` | Script test | T1 `pr-check: build-and-test may run 90 minutes, as guard of main-guard`. Hàm `pr_job_timeout <workflow>`: awk từ dòng `  build-and-test:` tới dòng `    steps:`, in số sau `    timeout-minutes: `; hàm cùng cách cho job `guard` của `main-guard.yml`. Mong `90 90`. Trên workflow hiện tại `45 90`: đỏ |
| Việc 2: dòng KDoc và chú thích không bị đếm | Script test | C1 `check.sh: a capture call named in a comment line is not counted`. `XTest.kt`: khối KDoc `/**`, ` * Calls captureRoboImage(...) once per state.`, ` */`; hai dòng chú thích `// captureRoboImage(...) needs a literal path` và `/* captureRoboImage(...) */`; rồi lớp có một lời gọi thật trong hàm, ghi đường dẫn `"src/test/screenshots/Real.png"`, tệp ảnh có trong `src/test/screenshots/`. Mong `0 yes yes`. Trên code hiện tại `1 no no` và `out.log` có `mọi captureRoboImage phải ghi rõ đường dẫn` (đã chạy thử, mục 4.1): đỏ |
| Việc 2: đường dẫn trong ví dụ của KDoc không đòi ảnh | Script test | C2 `check.sh: a reference image named only in a comment line is not required`. Không dựng như C1: `XTest.kt` chỉ có khối KDoc `/**`, ` * Example: captureRoboImage("src/test/screenshots/<Ảnh chỉ trong KDoc>.png")` (trong test, tên ảnh là `OnlyKdoc.png`), ` */` và lớp có lời gọi thật ghi `"src/test/screenshots/Real.png"`; `Real.png` có, `OnlyKdoc.png` không có. Không có dòng chú thích nào nhắc lời gọi không đường dẫn, nên trên code hiện tại số lời gọi và số đường dẫn bằng nhau (2 và 2) và cổng dừng đúng ở ảnh thiếu. Mong `0 yes yes`. Trên code hiện tại `1 no no` và `out.log` có `Thiếu ảnh chuẩn feature/x/src/test/screenshots/OnlyKdoc.png` (đã chạy thử, mục 4.1): đỏ |
| Việc 2, đối chứng: lời gọi thật không có đường dẫn vẫn đỏ | Script test | C3 `check.sh: a real capture call without the literal path still fails`. Như C1, thêm vào lớp hàm `fun u(path: String) = listOf(`, một dòng bắt đầu bằng `*arrayOf(` (toán tử trải mảng) mà trong ngoặc là lời gọi `captureRoboImage` truyền biến `path` (không phải chuỗi đường dẫn), dòng đó kết thúc bằng `)),`; rồi dòng `)`. Mong `1 no no` và `out.log` có `mọi captureRoboImage phải ghi rõ đường dẫn`. Qua trước và sau khi sửa (trước khi sửa thì đỏ vì cả dòng chú thích, sau khi sửa vì dòng `*arrayOf(`); đỏ nếu bộ lọc bỏ cả dòng code, kể cả với mẫu rộng `^[[:space:]]*(//|/\*|\*)` (đã chạy thử: `0 yes yes`) |
| Việc 2, đối chứng: ảnh thiếu của lời gọi thật vẫn đỏ trên CI | Script test | C4 `check.sh: a missing reference image of a real call still fails in CI`. Không dựng như C1: `XTest.kt` chỉ có lớp với một lời gọi thật ghi `"src/test/screenshots/Real.png"`, không dòng chú thích nào; không có tệp `Real.png`. Mong `1 no no` và `out.log` có `Thiếu ảnh chuẩn feature/x/src/test/screenshots/Real.png`. Qua trước và sau khi sửa (đã chạy thử, cùng kết quả); đỏ nếu `expected` không còn đọc dòng code |
| Việc 1: PB-16 khớp `auto-run.md` | Kiểm tra thủ công (người: đọc tài liệu) | Đọc dòng PB-16 mới cạnh `auto-run.md` mục Tiếp tục task đã dừng: không còn chữ "dừng task", có "plan và ticket giữ `approved`" và danh sách chạy nháp. `grep -c 'dừng task' <(grep '^| PB-16 ' docs/ops/failure-playbook.md)` in `0` |
| Việc 4: quy tắc một lệnh Gradle | Kiểm tra thủ công (người: đọc tài liệu) | Đọc ba chỗ sửa của `auto-run.md` (3.1 C): không còn câu nào gợi ý chạy `check.sh` nền trong lúc phiên con chạy Gradle. `grep -n 'check.sh. nền' docs/auto-run.md` in đúng một dòng: ý cuối của mục Giao bước 3 đến 5 ("Không sửa file trong thư mục đang chạy `check.sh` nền: ..."). Hôm nay lệnh in hai dòng (106 và 114 ở `97ab934`): ý đầu của mục Giao bước 3 đến 5 ("chạy `check.sh` nền, chờ `main-guard`, ...") và ý cuối; mục Kiểm tra build ở chế độ nền không có dòng nào khớp (nó viết "`check.sh` trong một worktree riêng ..., ở chế độ nền") |
| Toàn bộ | CI | `scripts/check.sh` qua trên PR; PR đổi `pr-check.yml` nên bước "Build bản release (R8)" chạy, và job phải xong trong thời hạn mới. Sau merge, `main-guard` của commit merge chạy `full` (đổi `pr-check.yml`, `check.sh`, `scripts/tests/run.sh`, đều trong danh sách tệp của cổng) và xanh |

Thứ tự trong commit test (bước 3): hàm `pr_job_timeout` và câu T1 ở nhóm `pr-check:`; rồi khối mới trước khối `java-check.sh`: phần dựng `cs_run`, C1 tới C4 (chỗ đặt ở đầu mục 4).

Đỏ đúng lý do mong ở: T1 (`45 90`), C1 (`mọi captureRoboImage phải ghi rõ đường dẫn`), C2 (`Thiếu ảnh chuẩn feature/x/src/test/screenshots/OnlyKdoc.png`). Qua ngay (đối chứng): C3, C4.

**Ngoại lệ viết test trước:** câu trong `docs/ops/failure-playbook.md` (PB-16, PB-21), `docs/templates/run.md`, `docs/auto-run.md` và các chú thích của `pr-check.yml`, `check.sh`. Chúng chỉ là tài liệu, không có hành vi để test; người duyệt đọc theo hai dòng Kiểm tra thủ công ở trên.

### 4.1. Chạy thử

Không cần theo quy tắc (E dưới 2). Đã chạy thử để có số đo thật cho mục 4:

- **Đã chạy thử:** 2026-12-09, `scripts/check.sh` của `origin/main` `97ab934`, bốn repo giả C1 tới C4 trong thư mục tạm ngoài repo (không commit), dựng đúng như phần dựng và bảng của mục 4, chạy bằng bash 5.3. Ba bản `check.sh`: bản hiện tại; bản sửa theo 3.1 B với mẫu `'^[[:space:]]*(//|/\*|\*([[:space:]]|/|$))'`; bản sửa giống vậy nhưng mẫu rộng `'^[[:space:]]*(//|/\*|\*)'` (để thấy C3 bắt được mẫu rộng). Kết quả theo dạng `<mã thoát> <QUA> <verify>` của `cs_run`:

| Ca | `check.sh` hiện tại | Bản sửa, mẫu 3.1 B | Bản sửa, mẫu rộng |
| --- | --- | --- | --- |
| C1 | `1 no no`, `::error:::feature:x: mọi captureRoboImage phải ghi rõ đường dẫn "src/test/screenshots/<Tên>.png" (ADR-0047).` | `0 yes yes` | `0 yes yes` |
| C2 | `1 no no`, `::error::Thiếu ảnh chuẩn feature/x/src/test/screenshots/OnlyKdoc.png. Chạy scripts/check.sh trên máy để ghi ảnh mới, ...` | `0 yes yes` | `0 yes yes` |
| C3 | `1 no no`, dòng `mọi captureRoboImage phải ghi rõ đường dẫn` như C1 | `1 no no`, cùng dòng | `0 yes yes` (bộ lọc bỏ dòng `*arrayOf(`: sai) |
| C4 | `1 no no`, `::error::Thiếu ảnh chuẩn feature/x/src/test/screenshots/Real.png. ...` | `1 no no`, cùng dòng | `1 no no`, cùng dòng |

- **Lệnh:** `GITHUB_ACTIONS=true bash scripts/check.sh` trong từng repo giả; số đo của app bằng lệnh `gh api .../actions/runs/<id>/jobs` ở mục 2.
- **Kết quả, thời gian bước của `build-and-test` ở app** (giờ UTC, bắt đầu và xong của bước):

| Lần chạy | Lần thử | Kết luận | Cổng chất lượng | Build bản release (R8) |
| --- | --- | --- | --- | --- |
| 45184632414 | 1 | hủy | 13:32 tới 14:04 (32 phút) | 14:04 tới 14:15, hủy |
| 45184632414 | 3 | qua | 14:37 tới 14:57 (20 phút) | 14:57 tới 15:07 (10 phút) |
| 45271778351 | 1 | hủy | 21:39 tới 22:10 (31 phút) | 22:10 tới 22:24, hủy |
| 45271778351 | 2 | hủy | 22:27 tới 22:57 (30 phút) | 22:57 tới 23:12, hủy |
| 45271778351 | 3 (runner tự host) | qua | 02:26 tới 02:41 (15 phút) | 02:41 tới 02:44 (3 phút) |
| 45301795860 | 1 | hủy | 01:02 tới 01:36 (34 phút) | 01:36 tới 01:46, hủy |
| 45301795860 | 2 | hủy | 01:50 tới 02:22 (32 phút) | 02:22 tới 02:35, hủy |

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** 7 (CI và cổng chất lượng: `.github/workflows/pr-check.yml`, `scripts/check.sh`; quy trình phiên tự chạy: `docs/auto-run.md`). Rủi ro Cao, cần duyệt chéo.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 1 | Một dòng của workflow, vài dòng của `check.sh`, test, ba tài liệu |
| B. Độ rõ của yêu cầu | 1 | Issue rõ; plan tự chọn 90 phút và không tách job (mục 8, câu 1 và 2) |
| C. Khả năng kiểm chứng tự động | 1 | Thời hạn và bộ lọc có test; câu trong tài liệu do người đọc |
| D. Ảnh hưởng chéo | 3 | Mọi PR đi qua `pr-check.yml` và `check.sh`; mọi phiên đọc `auto-run.md` |
| E. Độ mới của kỹ thuật | 0 | Mẫu có sẵn: test đọc workflow bằng awk, repo giả có lệnh giả như các test khác của `run.sh` |
| **Tổng** | 6 | **Mức: Cao** (điểm chặn 7) |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `pr-check.yml` và `check.sh` (cổng của mọi PR, của `main-guard` và của bước 5 trong phiên), `auto-run.md` (mọi phiên), bảng tra lỗi (`failure-kind.sh`).
- Task khác có thể xung đột: T-114 cũng sửa `scripts/tests/run.sh` (khối test riêng, không cùng dòng) và không sửa file nào khác của plan này; `run-check.py` sẽ báo chú ý "hai plan cùng sửa một file". Plan mới đổi `auto-run.md` mục Giao bước 3 đến 5 hay bảng của bước 5 (ví dụ từ issue #588, L-203) có thể chạm cùng đoạn: thống nhất khi lập danh sách chạy.
- Đề xuất thứ tự chạy: trước T-114, để T-114 thêm khối test vào `run.sh` đã có khối của plan này. Plan này có thể làm có người theo dõi thay cho phiên tự chạy, vì thay đổi nhỏ và phiên cần `workflow-push` (`scripts/push-probe.sh`).

## 7. Điều kiện dừng riêng

- PR của task hết giờ ở `build-and-test` với thời hạn mới: làm theo dòng PB-16 mới. Trước hết tìm bước bị hủy bằng lệnh có trong dòng (`gh run view <id> --json jobs --jq '.jobs[].steps[] | select(.conclusion == "cancelled") | .name'`). Bước bị hủy khác "Build bản release (R8)", ví dụ "Cổng chất lượng" (test treo): lỗi thật, xử lý như loại `that` (tính vào 3 lần sửa), không chạy lại, không coi là lỗi hạ tầng. Bước bị hủy là "Build bản release (R8)": chạy lại riêng job đỏ một lần (`rerun-failed-jobs`, không tính vào 3 lần sửa); lần chạy lại vẫn hết giờ ở bước đó thì coi là lỗi hạ tầng, task chưa xong nhưng không bị coi là dừng: không nâng thời hạn thêm, giữ nhánh và PR, plan và ticket giữ `approved`, task phụ thuộc bị bỏ qua, ghi thời gian từng bước vào Cần người kiểm tra và soạn danh sách chạy nháp với cùng phiên bản plan và tên nhánh.
- Câu `expect` có sẵn nào của `pr-check:`, `main-guard-verified:` hay `playbook:` đỏ: dừng, vì plan không định đổi hành vi mà các câu đó kiểm.

## 8. Câu hỏi cho người duyệt

1. Thời hạn mới: AI đề xuất 90 phút (bằng `guard`, đủ cho số đo cao nhất khoảng 50 phút và bộ test lớn dần). Cách khác: 75 phút (một test treo giữ runner ít hơn), hay thêm `timeout-minutes` riêng cho bước "Cổng chất lượng" (ví dụ 60) để test treo không dùng hết 90 phút. Chọn cách nào?
2. Không tách bước release thành job riêng (mục 3.1 A): đồng ý không? Tách thì phải sửa `merge-if-green.sh` và `main-guard-verified.sh`, thành một plan khác.
3. Dòng PB-11 cũng ghi "Ở PR: lần chạy lại vẫn 403 thì ghi vào báo cáo và dừng task", và dòng PB-21 ghi "Thấy ở log của CI: chạy lại job đỏ một lần; vẫn đỏ thì dừng task, giữ nhánh và PR, ghi vào Cần người kiểm tra.", cùng kiểu lệch với `auto-run.md` như PB-16 (lỗi hạ tầng sau một lần chạy lại). Issue #587 không nêu; plan chỉ thêm câu nguyên nhân vào PB-21, không sửa câu "dừng task" của PB-11 hay PB-21. Có muốn thêm vào plan không?
4. Bài học L-202 đang ở PR #592 chưa merge. Phiên ghi dòng Áp dụng của L-202 qua PR báo cáo sau khi cả T-113 và T-114 merge; nếu #592 chưa merge lúc đó thì ghi vào mô tả PR và báo cáo phiên. Đồng ý không?

## 9. Quyết định duyệt

- **Quyết định:** Duyệt
- **Người duyệt:** tuanldas, **duyệt chéo:** tuanldas
- **Ghi chú:** AI ghi theo lời dev tuanldas, nguyên văn: "nhận hết" (2026-12-09, trả lời các câu ở mục 8); "oke" (review trên GitHub, 2026-12-09T04:38Z); "Bạn cứ merge đi ko sao" (2026-12-09). Chủ ticket Nhật chưa duyệt; dev tuanldas quyết định merge không chờ, Nhật xác nhận sau. Đây là lệch khỏi quy tắc duyệt chéo của `docs/risk-scoring.md` (nhóm có hai dev), do dev quyết. Trả lời mục 8 theo đề xuất: câu 1, thời hạn 90 phút, không thêm `timeout-minutes` riêng cho bước "Cổng chất lượng"; câu 2, không tách bước release thành job riêng; câu 3, theo đề xuất: chỉ thêm câu nguyên nhân vào PB-21, không sửa câu "dừng task" của PB-11 hay PB-21; câu 4, dòng Áp dụng của L-202 ghi theo đề xuất, sau khi cả T-113 và T-114 merge, #592 chưa merge thì ghi vào mô tả PR và báo cáo. Thứ tự chạy theo đề xuất: `run_order` 1, trước T-114. Ticket ghi `auto_run: false` (làm có người theo dõi, như mục 6 cho phép).

## 10. Nhật ký thực hiện

### Làm có người 2026-12-09, phiên bản plan 1

- **Kết quả:** chờ CI của PR và lời cho merge của dev tuanldas.
- **Nhánh, PR:** `claude/T-113-thoi-han-pr-check-va-check-sh`, tạo từ `origin/main` `7a5243a` (đã có T-111, T-112). Commit test `fb0c91d`, code `f4ac70a`, tài liệu `4c2a2b2`.
- **Đã làm:** mục 3.1 phần A (`pr-check.yml`: `build-and-test` `timeout-minutes: 90`, chú thích), phần B (`scripts/check.sh`: biến `code_lines` gom dòng có lời gọi chụp ảnh mà không phải dòng chú thích, `calls`, `expected`, `named` đọc từ đó; chú thích ghi các giới hạn có chủ ý), phần C (`docs/ops/failure-playbook.md` PB-16, PB-21; `docs/templates/run.md` mục Số liệu; `docs/auto-run.md` bảng bước 5, mục Kiểm tra build ở chế độ nền ý 3 và 4, mục Giao bước 3 đến 5 ý đầu). Ngoài mục 3.2 chỉ có plan và ticket: task làm có người (`auto_run: false`) nên chúng đi cùng PR của task, như T-112. `docs/lessons.md` không đổi: L-202 giữ `accepted`, `Áp dụng: chưa` (câu 4 mục 8).
- **Test viết trước:** T1, C1 tới C4 trong `scripts/tests/run.sh`, commit trước code. Trên code cũ (bộ test đầy đủ): T1 `45 90`, C1 `1 no no 1` (dòng `mọi captureRoboImage phải ghi rõ đường dẫn`), C2 `1 no yes 1` (dòng `Thiếu ảnh chuẩn feature/x/src/test/screenshots/OnlyKdoc.png`): đỏ đúng lý do; C3 `1 no no 1`, C4 `1 no yes 1` qua (đối chứng); `3 script test(s) failed`, không test nào khác đỏ. Sau code cả năm qua, bộ test đầy đủ in `All script tests passed`. File test không đổi sau commit test. Số lời gọi mỗi module của repo (app 32, core/ads 46, core/designsystem 6, feature/loading 6, feature/sample 9) như nhau trước và sau bộ lọc.
- **Đột biến đối chứng** (làm bằng công cụ sửa tệp, trả bằng `git checkout -- scripts/check.sh`, chạy khối T1, C1 tới C4 và khối `check.sh` của T-112): (1) mẫu rộng `'^[[:space:]]*(//|/\*|\*)'`: chỉ C3 đỏ, `0 yes yes 0`. (2) `expected` đọc chuỗi rỗng thay cho `code_lines`: C4 đỏ `0 yes yes 0`, cùng năm câu `check.sh:` của T-112 nói về ảnh thiếu; T1, C1 tới C3 qua.
- **Kiểm tra thủ công:** `grep '^| PB-16 ' docs/ops/failure-playbook.md | grep -c 'dừng task'` in `0`; `grep -n 'check.sh. nền' docs/auto-run.md` in đúng một dòng (ý cuối của mục Giao bước 3 đến 5).
- **Kết quả CI:** chờ CI của PR. Trên máy dev: `scripts/tests/run.sh` in `All script tests passed`; `scripts/history-refs.py` sạch; `scripts/plan-check.py` qua. Không chạy Gradle thật (lời giao của phiên chính).
- **Lệch so với plan:** (1) C4 mong `1 no yes` thay cho `1 no no`, và C2 trên code cũ ra `1 no yes` thay cho `1 no no`: T-112 (PR #599) merge sau khi plan viết, trên CI `check.sh` giờ vẫn thêm `verifyRoborazzi` cho module thiếu ảnh, chạy cổng rồi mới báo thiếu ảnh. Ý định giữ nguyên: lời gọi thật có ảnh thiếu vẫn làm cổng đỏ với dòng thiếu ảnh; chỉ số mong ở cột verify theo hành vi của T-112. C1, C2 vẫn đỏ đúng lý do của mục 4, C3 vẫn qua trước và sau khi sửa. (2) Bước 4 (chi tiết test): mỗi câu C thêm trường thứ tư là số dòng thông báo trong `out.log` (C1, C3: `mọi captureRoboImage phải ghi rõ đường dẫn`; C2: thiếu `OnlyKdoc.png`; C4: thiếu `Real.png`), để câu "`out.log` có ..." của mục 4 nằm trong cùng câu `expect`; với C1, C2 trường đó phải là `0` sau khi sửa, chặt hơn mục 4. `pr_job_timeout` nhận tên job làm tham số thứ hai, đọc cả `build-and-test` lẫn `guard`. (3) Đột biến làm bằng công cụ sửa tệp và chạy trên khối test liên quan, không chạy cả bộ test. (4) Bộ test đầy đủ sau sửa chạy ở commit tài liệu; `check.sh` và `run.sh` hai commit giống nhau, ở commit code đã chạy khối T1, C1 tới C4 với code mới, cả năm qua. (5) Mục 3.2 không ghi plan và ticket dù `docs/CLAUDE.md` mục Khi viết plan dặn ghi khi task làm có người; mô tả PR liệt kê chúng ở mục Ngoài mục 3.2.
- **Bài học L-202:** giữ `accepted`, `Áp dụng: chưa`, theo câu 4 mục 8: dòng Áp dụng chỉ ghi sau khi cả T-113 và T-114 merge, mà phần (3) thuộc T-114. PR này làm phần (1), (2) và (4), ghi trong mô tả PR. L-202 chuyển `applied` sau khi T-114 merge.
- **Việc còn lại:** CI của PR (bước "Build bản release (R8)" chạy vì PR đổi `pr-check.yml`) và `main-guard` của commit merge (chạy `full`). Chủ ticket Nhật xác nhận lần duyệt (mục 9). T-114 làm phần (3) của L-202; sau khi T-114 merge, L-202 chuyển `applied` kèm dòng Áp dụng cho cả hai PR. App nhận qua đợt đồng bộ của `scripts/template-sync.sh`.
