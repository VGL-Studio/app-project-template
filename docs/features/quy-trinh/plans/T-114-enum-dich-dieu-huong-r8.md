---
ticket: T-114
title: Enum làm tham số của đích điều hướng phải có @Keep, kiểm bằng script trong cổng chất lượng
status: done                 # draft | approved | stopped | done
version: 1                   # tăng khi plan được sửa lại sau phản hồi hoặc sau khi dừng
risk_score:                  # chạm điểm chặn 7, không tính điểm
risk_level: high             # low | medium | high
token_estimate: 22.2M        # cỡ M, số gợi ý 22.2M của scripts/token-usage.py estimate (2026-12-09, trung vị 40 task M); không chỉnh
blocking_points: [ci]
run_order: 2                 # sau T-113, dev tuanldas nhận theo đề xuất 2026-12-09
reviewer: tuanldas           # chủ ticket Nhật chưa duyệt, xác nhận sau (mục 9)
cross_reviewer: tuanldas     # dev tuanldas giữ cả hai vai do dev quyết, lệch khỏi quy tắc duyệt chéo (mục 9)
approved_at: 2026-12-09
lane:                        # để trống: phiên tự chạy
---

# PLAN T-114: ENUM LÀM THAM SỐ CỦA ĐÍCH ĐIỀU HƯỚNG PHẢI CÓ @KEEP, KIỂM BẰNG SCRIPT TRONG CỔNG CHẤT LƯỢNG

## 1. Tóm tắt

Việc 3 của issue `from-app` #587 (app Pocawall); việc 1, 2 và 4 là T-113.

- Script mới `scripts/nav-keep-check.py` đọc mã vào bản build của mọi module (mọi tập nguồn `src/<tập nguồn>/`: `src/main`, `src/staging`, `src/release`..., trừ tập nguồn test `test*` và `androidTest*`), tìm đích dùng trong `composable<X>`, `dialog<X>`, `navigation<X>`, lấy kiểu của các tham số hàm dựng của lớp đích (kể cả đối số kiểu như `List<Mode>` và kiểu nullable), và báo lỗi cho mỗi lớp enum của repo làm tham số đích mà thiếu `@Keep`.
- `scripts/tests/run.sh` chạy script trên repo giả (năm câu) và trên chính repo (một câu). `scripts/check.sh` chạy `run.sh` ở mọi PR, nên trong app, đích mới có tham số enum thiếu `@Keep` làm cổng chất lượng đỏ trước khi merge.
- `CLAUDE.md` (bước 6 của Viết một feature mới, mục Lệnh) và `docs/CLAUDE.md` (mục Khi viết plan) ghi quy tắc `@Keep`.

Bản thử của script (mục 4.1) báo đúng lỗi trên commit của app trước khi app sửa, và qua trên commit sau khi sửa, trên nhánh chính của app và trên dự án mẫu.

## 2. Hiểu yêu cầu

Ticket quy trình, không có spec nghiệp vụ. Nguồn: issue #587 (`[from-app] CI và script: ...`, việc 3), bài học L-008 của app.

Đọc lại nguồn ở app bằng `gh api` (phiên của mẫu không cần checkout app):

```
gh api repos/VGL-Studio/diy-wallpaper-vgl/contents/docs/lessons.md -H 'Accept: application/vnd.github.raw' | sed -n '/^### L-008\./,/^### L-009\./p'
gh api 'repos/VGL-Studio/diy-wallpaper-vgl/contents/feature/settings/src/main/kotlin/com/vglstudio/pocawall/feature/settings/policy/PolicyDocument.kt' -H 'Accept: application/vnd.github.raw'
gh api 'repos/VGL-Studio/diy-wallpaper-vgl/actions/runs/45313867582/jobs?filter=all' --jq '.jobs[] | [.name, .conclusion, ([.steps[] | "\(.name)=\(.conclusion)"] | join("; "))]'
```

| Đề xuất của #587 (việc 3) | Đối chiếu với code của mẫu (`origin/main` `97ab934`, 2026-12-09) và của app | Cách hiểu của AI |
| --- | --- | --- |
| Plan thêm đích có tham số enum ghi `@Keep` hay luật giữ lớp | Mẫu chưa có quy tắc: `CLAUDE.md` bước 6 chỉ nói đích `@Serializable`; `docs/CLAUDE.md` mục Khi viết plan chỉ bắt chạy `:app:assembleStagingRelease` khi thêm thư viện hay module. Hai đích của mẫu (`SampleDestination`, `LoadingDestination`) là `data object`, không có tham số. App sửa bằng `@Keep` trên `PolicyDocument` (commit `51bb8171`), có chú thích lý do | Quy tắc ở `CLAUDE.md` và `docs/CLAUDE.md`, và một script trong cổng chất lượng để quy tắc không phụ thuộc vào người viết plan nhớ. Chỉ nhận `@Keep` (mục 3.1 A) |
| CI build bản release khi PR thêm hay đổi đích `@Serializable` | Không làm. Lần chạy `device-session` 45313867582 của app (job `emulator`): bước build `:app:assembleStagingRelease` (`.github/workflows/device-session.yml`, bước "Build staging") qua, rồi bước "Kịch bản chuẩn trên emulator" đỏ vì app dừng khi mở. Build R8 không báo gì khi thiếu `@Keep` | Build bản release ở `pr-check` không bắt được lỗi này |
| `ui-test` chạy bản đã qua R8 | Không làm trong plan này: `ui-test` của `main-guard` chạy test trên emulator với bản debug; chạy bản đã rút gọn cần ký, luật giữ lớp cho test và thêm thời gian cho `main-guard` | Mục 8, câu 1 |

Thiết kế tham chiếu: Không có thiết kế riêng (ticket quy trình).

ADR liên quan: ADR-0043 (`ui-test` chỉ chạy sau merge, ở `main-guard`), ADR-0047 (bộ build và kiểm tra code), ADR-0044 (tài liệu quy tắc không ghi mã bài học, ticket hay phiên: câu mới của `CLAUDE.md` và `docs/CLAUDE.md` không ghi L-008 hay T-114).

## 3. Giải pháp

### 3.1. Cách làm

**A. `scripts/nav-keep-check.py` (tạo).** Python 3 chỉ dùng thư viện chuẩn, theo cách viết của `scripts/secret-scan.py` (docstring đầu tệp ghi cách dùng, thông báo tiếng Việt, chú thích tiếng Anh).

- Cách dùng: `scripts/nav-keep-check.py`, không tham số. Biến `NAV_KEEP_ROOT` thay gốc repo (test). Thoát 0 khi không có lỗi, in một dòng `nav-keep-check: <số> đích, không enum nào thiếu @Keep.` lên stdout; thoát 1 khi có lỗi, mỗi lỗi một dòng lên stdout, không in dòng tóm tắt. Chỉ dòng lỗi có cụm `nhưng thiếu @Keep`; dòng tóm tắt có `thiếu @Keep` mà không có cụm đó, nên test đếm dòng lỗi theo `nhưng thiếu @Keep` (mục 4).
- Tệp đọc: mọi tệp `.kt` dưới gốc mà đường dẫn tương đối có dạng `<...>/src/<tập nguồn>/<...>` (thư mục `src` đầu tiên của đường dẫn, tập nguồn là thư mục ngay sau nó), trừ tập nguồn có tên bắt đầu bằng `test` hay `androidTest`. Như vậy đọc cả `src/main`, tập nguồn của biến thể và kiểu build (`app/src/staging`, `app/src/production`, `src/release`, `src/debug`), vì chúng vào bản build của biến thể đó; không đọc `src/test`, `src/testStaging`, `src/androidTest` (không vào bản release). Bỏ qua thư mục `build` và mọi thư mục tên bắt đầu bằng `.` (`.git`, `.gradle`, `.claude/worktrees/` chứa bản sao cả repo).
- Bỏ chú thích trước khi tìm: `//` tới cuối dòng và khối `/* ... */`, giữ số dòng; chuỗi trong dấu nháy kép giữ nguyên, để `"https://..."` trong một hằng enum không bị coi là chú thích.
- Đích: tên trong `composable<X>`, `dialog<X>`, `navigation<X>` (biểu thức `\b(composable|dialog|navigation)\s*<\s*([A-Za-z_][\w.]*)\s*>`), lấy đoạn cuối sau dấu chấm.
- Tham số của đích: với mỗi khai báo `class <Tên>` (không phải `enum class`) có hàm dựng chính (`(` ngay sau tên, sau tham số kiểu hay sau `constructor`), tách danh sách tham số theo dấu phẩy ở mức ngoài cùng (không tính dấu phẩy trong `<>`, `()`, `[]`), bỏ chú thích kiểu `@...`, lấy phần kiểu từ sau dấu `:` tới dấu `=` ở mức ngoài cùng (giá trị mặc định). Mọi tên trong phần kiểu đều tính, lấy đoạn cuối sau dấu chấm: `List<Mode>` cho `List` và `Mode`, `com.x.Kind?` cho `Kind`.
- Enum: mỗi `enum class <Tên>`, với khối chú thích kiểu và từ khóa (`public`, `internal`, `private`, `protected`) ngay trước nó. Có `@Keep` hay `@androidx.annotation.Keep` trong khối đó là đã giữ.
- Lỗi: mỗi khai báo enum chưa giữ mà tên của nó là kiểu tham số của một đích. Dòng lỗi: `<đường dẫn>:<dòng của enum class>: enum <Tên> là tham số của đích <Đích> nhưng thiếu @Keep (androidx.annotation.Keep). Navigation tìm lớp enum theo tên đầy đủ, R8 đổi tên lớp ở bản release và app dừng khi dựng đồ thị điều hướng (CLAUDE.md, Viết một feature mới, bước 6).` Một enum làm tham số của nhiều đích: một dòng, nêu đích đầu tiên theo thứ tự tên.
- Giới hạn có chủ ý, ghi trong docstring:
  - Chỉ nhận `@Keep`, không đọc luật `-keep` trong tệp `.pro`: một cách duy nhất, kiểm được tại chỗ khai báo, đúng cách app đã sửa (mục 8, câu 2).
  - Script so theo tên ngắn, không theo gói. Hai enum cùng tên ở hai gói: cả hai đều phải có `@Keep` nếu tên đó làm tham số đích. Một lớp không phải đích mà trùng tên với một đích (ở gói khác, hay ở tập nguồn khác như `src/staging` và `src/production`): tham số của nó bị gộp vào đích, nên enum của nó có thể bị báo nhầm. Cả hai trường hợp đều là báo dư, không báo thiếu; sửa bằng `@Keep` hay đổi tên.
  - Chỉ nhận đích viết trực tiếp `composable<X>`, `dialog<X>`, `navigation<X>`. Hàm bọc của app (ví dụ một hàm `inline` có `reified T` gọi `composable<T>` bên trong, được dùng dạng `animatedComposable<X>`) và đích của thư viện khác (`bottomSheet<X>` của Material Navigation) không được nhận: enum làm tham số của các đích đó bị bỏ sót. Mẫu và app chưa có cách viết nào như vậy: ở `97ab934` của mẫu và `e14fb0b0` của app không có `bottomSheet<` hay hàm bọc gọi `composable<T>`, và số đích script tìm thấy (mục 4.1) bằng số tên khác nhau viết trực tiếp trong `composable<...>` (2 và 13).
  - Enum của thư viện (không khai báo trong repo) không kiểm. `typealias` tới enum không được lần theo. Chuỗi ba dấu nháy có `//` bên trong có thể làm phần sau trên cùng dòng bị bỏ; không gặp trong khai báo đích hay enum.
  - Cách tách tham số đếm ngoặc mà không hiểu chuỗi: ký tự `'"'` (dấu nháy kép trong nháy đơn) làm phần còn lại của dòng bị coi là chuỗi, và một chuỗi trong giá trị mặc định có `,`, `(` hay `<` (ví dụ `val title: String = "a, b"`) có thể làm lệch cách tách, nên kiểu của tham số sau đó bị đọc sai (báo dư hay bỏ sót). Giá trị mặc định trong đích của mẫu và app chỉ có `null`.
  - Lớp tự viết làm tham số đích cần `NavType` riêng qua `typeMap`; script không kiểm (mục 8, câu 3).

**B. `scripts/tests/run.sh` (sửa).** Một khối mới ngay sau khối của `secret-scan.py` (các câu `expect "secret-scan: ..."`), có chú thích đầu khối (tiếng Anh): script giữ enum làm tham số đích qua R8; câu cuối chạy trên chính repo, nên trong một app nó là chỗ cổng chất lượng bắt đích thiếu `@Keep`. Chi tiết ở mục 4.

**C. Tài liệu.** Không ghi mã bài học, ticket hay phiên (ADR-0044, `scripts/history-refs.py`).

- `CLAUDE.md`, mục Viết một feature mới, cuối bước 6 (`navigation/`), thêm: "Tham số của đích có kiểu enum (cả trong `List<...>` hay kiểu nullable) thì lớp enum ghi `@Keep` (`androidx.annotation.Keep`): Navigation tìm lớp enum theo tên đầy đủ khi dựng đồ thị điều hướng, R8 đổi tên lớp ở bản release nên app dừng ngay khi mở, mà build release, `check.sh` và `ui-test` (bản không rút gọn) đều qua; `scripts/nav-keep-check.py` (test của script chạy nó) báo enum thiếu."
- `CLAUDE.md`, mục Lệnh, ngay sau dòng `scripts/secret-scan.py`: "- Tìm lớp enum làm tham số của đích điều hướng mà thiếu `@Keep` (test của script cũng chạy nó): `scripts/nav-keep-check.py`."
- `docs/CLAUDE.md`, mục Khi viết plan, gạch mới ngay sau gạch "Quyết quyền và thư viện ngay trong plan" (sau các gạch con của nó): "Plan thêm hay đổi đích điều hướng có tham số kiểu enum: ghi `@Keep` trên lớp enum vào mục 3.1 và tệp của lớp vào mục 3.2 (`CLAUDE.md`, Viết một feature mới, bước 6). `pr-check` chỉ build bản release khi PR đổi thư viện, tệp build hay luật R8, build R8 vẫn qua khi thiếu `@Keep`, và `ui-test` chạy bản không rút gọn: lỗi chỉ lộ khi mở bản release. `scripts/nav-keep-check.py` chặn ở cổng chất lượng; plan không cần chạy thử `:app:assembleStagingRelease` chỉ vì lý do này."
- `androidx.annotation.Keep` đã có trên classpath biên dịch của module feature (qua Compose): `:feature:settings` của app dùng nó với cùng plugin `template.android.feature`. Plan không thêm thư viện.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `scripts/nav-keep-check.py` | Script của mục 3.1 A |
| Sửa | `scripts/tests/run.sh` | Khối test của mục 4 (3.1 B) |
| Sửa | `CLAUDE.md` | Bước 6 của Viết một feature mới, một dòng ở mục Lệnh (3.1 C) |
| Sửa | `docs/CLAUDE.md` | Mục Khi viết plan: gạch về đích có tham số enum (3.1 C) |

Nơi đọc file bị đổi (`scripts/plan-check.py`, quy tắc 2). Không file nào dưới đây phải sửa:

- `scripts/tests/run.sh` được chạy hay nhắc bởi `.github/workflows/pr-check.yml`, `.github/workflows/main-guard.yml`, `scripts/check.sh`, `scripts/local-setup.sh`, `scripts/main-guard-verified.sh`, `scripts/merge-if-green.sh`, `app/src/test/kotlin/com/vglstudio/template/ProductionPropertiesTest.kt`, và log chép lại `scripts/tests/playbook/PB-23.log`. `scripts/failure-kind.sh` bỏ các dòng kết quả `ok   - ...` và `FAIL - ...` của `run.sh` trước khi khớp mẫu: câu mới có cùng dạng. Plan chỉ thêm một khối test, không đổi cách gọi, tên file hay phần dựng chung.
- `CLAUDE.md` được `scripts/tests/run.sh` đọc ở hai câu: danh sách agent (`agent \`<tên>\``) và lệnh xem ảnh chuẩn đã đổi (`git status --short -- '...'`); câu mới không có hai mẫu đó. `scripts/new-app.sh` thay đúng câu giới thiệu đầu tệp (`replace_in CLAUDE.md`), không chạm bước 6 hay mục Lệnh. `scripts/history-refs.py` quét tài liệu quy tắc: câu mới không có mã bài học, ticket, phiên hay ADR đã bị thay. Chỉ nhắc đường dẫn hay mục trong chú thích, thông báo hay lời giao: `.github/ISSUE_TEMPLATE/from-app.yml`, `app/src/androidTest/kotlin/com/vglstudio/template/AppLaunchTest.kt` và `core/ads/src/test/kotlin/com/vglstudio/template/core/ads/NativeFullScreenOverlayScreenshotTest.kt` (bước 10, không đổi số), `scripts/agent-context-guard.py` (mục Giao việc cho agent con), `scripts/run-watchdog.py`, và các script, workflow khác.
- `docs/CLAUDE.md` được `scripts/tests/run.sh` đọc ở câu danh sách agent (câu mới không nhắc agent), được `scripts/history-refs.py` quét như trên; `scripts/new-app.sh`, `scripts/device-session.sh`, `scripts/run-watchdog.py` và các script khác (ví dụ `scripts/plan-check.py`, `scripts/run-check.py`, `scripts/status.py`) chỉ trỏ tới tệp hay mục theo tên trong chú thích và thông báo. Plan không đổi tên mục nào.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm (script chỉ dùng thư viện chuẩn của Python 3)

### 3.4. Phương án dự phòng

Không có. Cách tìm của mục 3.1 A đã chạy thử trên repo giả và trên mã thật của app (mục 4.1).

### 3.5. Hành vi đã có bị đổi

Plan không sửa code Kotlin (`scripts/existing-tests.py` in "Không có tên nào để tìm (plan không sửa file Kotlin ngoài test)."). Hành vi mới duy nhất: `scripts/tests/run.sh` có thêm câu chạy script trên chính repo, nên một app có enum làm tham số đích mà thiếu `@Keep` sẽ thấy cổng đỏ sau khi nhận thay đổi này. Không câu `expect` có sẵn nào đọc phần bị đổi; không câu nào phải viết lại.

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Không kiểm enum làm tham số đích | Cổng đỏ khi enum làm tham số đích thiếu `@Keep` | Không có | Câu mới K1 tới K6 (mục 4) |

## 4. Kiểm thử

Mọi test nằm trong `scripts/tests/run.sh`. Tên test là chuỗi đầu của `expect`.

**Phần dựng** (vào commit test): hàm `nav_keep <case>` chạy `NAV_KEEP_ROOT="$work/nav-keep/<case>" python3 -I scripts/nav-keep-check.py > "$work/nav-keep/<case>.out" 2>&1`, in `<mã thoát> <số dòng lỗi>`, với số dòng lỗi là `grep -c 'nhưng thiếu @Keep' "$work/nav-keep/<case>.out"` (không đếm theo `thiếu @Keep`: dòng tóm tắt khi qua cũng có chữ đó, mục 3.1 A). Mỗi ca ghi tệp Kotlin bằng `printf` vào `"$work/nav-keep/<case>/feature/a/src/main/kotlin/a/"` (và `src/test/kotlin/a/` ở K4; K6 dùng `app/src/main`, `app/src/staging`, `app/src/testStaging`). Nội dung tệp chỉ cần đúng cú pháp như mã thật, không cần biên dịch. Dòng tóm tắt khi qua, `nav-keep-check: <số> đích, không enum nào thiếu @Keep.`, cũng nằm trong tệp out, và không được tính là dòng lỗi: K2 và K4 đếm riêng số dòng bắt đầu bằng `nav-keep-check: <số> đích` (số thứ ba) để biết script thật sự tìm thấy đích. K1, K2, K4, K6 đều so ba số `<mã thoát> <số dòng lỗi> <số dòng của tệp out bắt đầu bằng chuỗi riêng của ca>`; K3 so hai số đầu.

Chỗ đặt trong `scripts/tests/run.sh`: một khối mới ngay sau câu cuối của khối `secret-scan` (`expect "secret-scan: this repository has no real ad IDs or keys" ...`), trước khối `env-canary`. Khối của T-113 (`cs_run`) nằm ngay trước khối `java-check.sh`, sau khối `env-canary`: hai plan không sửa cùng dòng.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| Enum làm tham số của đích `composable` mà thiếu `@Keep` thì đỏ, dòng lỗi chỉ đúng chỗ khai báo | Script test | K1 `nav-keep-check: an enum argument of a composable destination without @Keep fails`. `Nav.kt`: `@Serializable` rồi `data class ScreenDestination(val kind: ScreenKind)`, và `fun NavGraphBuilder.screen() { composable<ScreenDestination> { } }`. `ScreenKind.kt`: dòng 1 `@Serializable`, dòng 2 `enum class ScreenKind(val url: String) {`, dòng 3 `    TERMS("https://example.com/terms"),` (chuỗi có `//`), dòng 4 `}`. Mong `1 1 1`: hai số của `nav_keep`, rồi số dòng của tệp out bắt đầu bằng `feature/a/src/main/kotlin/a/ScreenKind.kt:2: enum ScreenKind là tham số của đích ScreenDestination`. Trước bước 4 (chưa có script): `2 0 0`, đỏ |
| Có `@Keep` (cả tên đầy đủ, cả khi có chú thích kiểu và từ khóa khác xen giữa) thì qua | Script test | K2 `nav-keep-check: an enum argument with @Keep passes`. Như K1 nhưng `ScreenKind.kt` có ba dòng `@Keep`, `@Serializable`, `internal enum class ScreenKind(...)`; thêm đích `ModeDestination(val mode: Mode)` dùng trong `composable<ModeDestination>`, với `@androidx.annotation.Keep` rồi `enum class Mode { A }`. Mong `0 0 1`: hai số của `nav_keep`, rồi số dòng của tệp out bắt đầu bằng `nav-keep-check: 2 đích`. Một script không làm gì (thoát 0, không in) cho `0 0 0`, nên câu này đỏ với nó. Chỉ khác K1 ở `@Keep`, nên K1 và K2 cùng nhau là đối chứng. Trước bước 4: `2 0 0`, đỏ |
| `List<Enum>` và kiểu nullable, ở đích `dialog` và `navigation` | Script test | K3 `nav-keep-check: a list or nullable enum argument of a dialog or nested graph destination without @Keep fails`. `data class ModesDestination(val modes: List<Mode>, val count: Int = 0)` dùng trong `dialog<ModesDestination> { }`; `data class KindGraph(val kind: com.example.Kind? = null)` dùng trong `navigation<KindGraph>(startDestination = ModesDestination(emptyList())) { }`; `enum class Mode { A }` và `@Serializable` rồi `enum class Kind { B }`, cả hai không `@Keep`. Mong `1 2`. Trước bước 4: `2 0`, đỏ |
| Không báo dư: enum không làm tham số đích, đích chỉ có trong chú thích hay trong mã test | Script test | K4 `nav-keep-check: enums that no destination of the main code takes are not reported`. `src/main`: `data class FreeHolder(val free: Free)` không dùng ở đích nào; dòng `// composable<FreeHolder> { }` và `/* dialog<FreeHolder> { } */`; đích `data object HomeDestination` dùng trong `composable<HomeDestination> { }`; `enum class Free { C }` không `@Keep`. `src/test/kotlin/a/TestNav.kt`: `data class TestDestination(val free: Free)` và `composable<TestDestination> { }`. Mong `0 0 1`: hai số của `nav_keep`, rồi số dòng của tệp out bắt đầu bằng `nav-keep-check: 1 đích` (chỉ `HomeDestination`; đích trong chú thích và trong `src/test` không tính). Một script không làm gì (thoát 0, không in) cho `0 0 0`, nên câu này đỏ với nó. Trước bước 4: `2 0 0`, đỏ |
| Tập nguồn của biến thể được đọc, tập nguồn test của biến thể thì không | Script test | K6 `nav-keep-check: an enum of a variant source set is checked, a variant test source set is not read`. `app/src/main/kotlin/a/Nav.kt`: `data class ToolDestination(val tool: Tool)` và `composable<ToolDestination> { }`. `app/src/staging/kotlin/a/Tool.kt`: dòng 1 `enum class Tool { D }`, không `@Keep`. `app/src/testStaging/kotlin/a/TestNav.kt`: `data class OtherDestination(val other: Other)`, `composable<OtherDestination> { }` và `enum class Other { E }`, không `@Keep`. Mong `1 1 1`: hai số của `nav_keep`, rồi số dòng của tệp out bắt đầu bằng `app/src/staging/kotlin/a/Tool.kt:1: enum Tool là tham số của đích ToolDestination`. Script chỉ đọc `/src/main/` cho `0 0 0`, script đọc cả `testStaging` cho `1 2 1` (thêm dòng của `Other`) (cả hai đã chạy thử, mục 4.1). Trước bước 4: `2 0 0`, đỏ |
| Repo này qua | Script test | K5 `nav-keep-check: the navigation destinations of this repository keep their enum arguments`. `python3 -I scripts/nav-keep-check.py > /dev/null; echo $?`. Mong `0`. Không ghi số đích: số đó khác nhau ở mỗi app nhận thay đổi. Đây là test chặn, không phải test của hành vi: vai trò của nó là làm cổng chất lượng của một app đỏ khi app có enum làm tham số đích thiếu `@Keep`; trên mẫu (hai đích không tham số) nó qua ngay khi có script, kể cả với một script không làm gì. Hành vi của script do K1 tới K4 và K6 kiểm. Trước bước 4: `2` (chưa có tệp) |
| Quy tắc trong `CLAUDE.md` và `docs/CLAUDE.md` | Kiểm tra thủ công (người: đọc tài liệu) | Đọc ba câu mới (3.1 C) cạnh bước 6 và gạch "Quyết quyền và thư viện". `grep -c 'nav-keep-check.py' CLAUDE.md` in `2`, `grep -c 'nav-keep-check.py' docs/CLAUDE.md` in `1`; `python3 scripts/history-refs.py` qua |
| Toàn bộ | CI | `scripts/check.sh` qua trên PR. Sau merge, `main-guard` của commit merge chạy và xanh (`scripts/tests/run.sh` đổi) |

Thứ tự trong commit test (bước 3): phần dựng `nav_keep`, rồi K1 tới K4, K6, rồi K5 (câu chạy trên chính repo đứng cuối khối).

Đỏ ở bước 3: cả sáu câu, vì chưa có `scripts/nav-keep-check.py` (`python3` thoát 2). Lý do đỏ của từng câu sau khi có script: K1, K3 đỏ nếu script không tìm thấy enum (khai báo trong tệp khác với đích, kiểu trong `List<>`, kiểu có tên đầy đủ và `?`); K6 đỏ nếu script chỉ đọc `src/main` hay đọc cả tập nguồn test của biến thể; K2, K4 đỏ nếu script báo dư hay không tìm thấy đích (số trong dòng `nav-keep-check: <số> đích`). K5 là test chặn, qua ngay trên mẫu khi có script; nó không chứng minh gì về hành vi của script.

**Đối chứng ở bước 5** (không commit): sau khi K1 tới K6 qua, đổi tạm phần nhận `@Keep` của script để chỉ khớp `@Keep` ngắn (bỏ nhánh tên đầy đủ) bằng công cụ sửa tệp, chạy `scripts/tests/run.sh`: K2 phải đỏ, ra `1 1 0` (thoát 1, một dòng lỗi cho `Mode` của `ModeDestination`, không có dòng tóm tắt); các câu khác vẫn qua (đã chạy thử, mục 4.1). Trả lại bằng `git checkout -- scripts/nav-keep-check.py` nếu script đã commit, hay bằng công cụ sửa tệp nếu chưa.

**Ngoại lệ viết test trước:** câu trong `CLAUDE.md` và `docs/CLAUDE.md`, docstring và thông báo của script. Chúng chỉ là tài liệu; người duyệt đọc theo dòng Kiểm tra thủ công ở trên.

### 4.1. Chạy thử

Không cần theo quy tắc (E dưới 2). Đã chạy thử để chắc cách tìm của 3.1 A dùng được trên mã thật:

- **Đã chạy thử:** 2026-12-09, bản thử của script viết theo 3.1 A trong thư mục tạm ngoài repo (không commit), bằng Python 3.14 trên máy dev. Bản thử đọc gốc từ `NAV_KEEP_ROOT`, in đúng dòng lỗi và dòng tóm tắt của 3.1 A lên stdout. Ngoài bản đúng 3.1 A (đọc mọi `src/<tập nguồn>/` trừ `test*` và `androidTest*`), bản thử có ba biến thể để đối chứng: chỉ đọc đường dẫn có `/src/main/`; đọc cả tập nguồn test; chỉ nhận `@Keep` ngắn (đột biến của bước đối chứng ở bước 5).
- **Lệnh:** `git -C <repo> archive <commit> | tar -x -C <thư mục tạm>` cho từng commit của app (bản app trên máy) và cho `97ab934` của dự án mẫu, rồi `NAV_KEEP_ROOT=<thư mục> python3 -I <bản thử>`. Repo giả K1 tới K4 và K6 dựng đúng như bảng của mục 4, chạy qua hàm `nav_keep` đúng như phần dựng (đếm dòng lỗi theo `nhưng thiếu @Keep`), số thứ ba đếm theo chuỗi riêng của từng ca.
- **Kết quả trên mã thật** (bản đúng 3.1 A và bản chỉ đọc `/src/main/` cho cùng kết quả; tập nguồn khác `main` có tệp `.kt` ở mọi mã nguồn dưới đây: `staging` 8 tệp, `production` 1 hay 2 tệp, không đích nào nằm ở đó):

| Mã nguồn | Số đích tìm thấy | Kết quả |
| --- | --- | --- |
| App, `035a7271` (đích `PolicyDestination` mới thêm, chưa `@Keep`) | 8 | Thoát 1: `feature/settings/src/main/kotlin/com/vglstudio/pocawall/feature/settings/policy/PolicyDocument.kt:15: enum PolicyDocument là tham số của đích PolicyDestination nhưng thiếu @Keep` |
| App, `51bb8171` (app thêm `@Keep`) | 8 | Thoát 0: `nav-keep-check: 8 đích, không enum nào thiếu @Keep.` |
| App, `e14fb0b0` (nhánh chính của app, 2026-12-08) | 13 | Thoát 0: `nav-keep-check: 13 đích, ...` (các đích khác có tham số `String`, `String?`, `Int`, `List<String>`) |
| Dự án mẫu, `97ab934` | 2 | Thoát 0: `nav-keep-check: 2 đích, ...` |

- **Kết quả trên repo giả**, các số đúng như câu `expect` của mục 4 (`<mã thoát> <số dòng lỗi> <số dòng bắt đầu bằng chuỗi riêng của ca>`, K3 chỉ hai số đầu). Đếm theo `thiếu @Keep` thay cho `nhưng thiếu @Keep` thì bản đúng 3.1 A cho K2 `0 1 1` và K4 `0 1 1`, vì dòng tóm tắt bị tính: lý do phần dựng đếm theo `nhưng thiếu @Keep`.

| Ca | Mong (mục 4) | Bản đúng 3.1 A | Chỉ đọc `/src/main/` | Đọc cả tập nguồn test | Chỉ nhận `@Keep` ngắn | Script không làm gì | Chưa có script |
| --- | --- | --- | --- | --- | --- | --- | --- |
| K1 | `1 1 1` | `1 1 1` | `1 1 1` | `1 1 1` | `1 1 1` | `0 0 0` | `2 0 0` |
| K2 | `0 0 1` | `0 0 1` | `0 0 1` | `0 0 1` | `1 1 0` | `0 0 0` | `2 0 0` |
| K3 | `1 2` | `1 2` (`Enums.kt:1` `Mode` của `ModesDestination`, `Enums.kt:3` `Kind` của `KindGraph`) | `1 2` | `1 2` | `1 2` | `0 0` | `2 0` |
| K4 | `0 0 1` | `0 0 1` | `0 0 1` | `1 1 0` (`Free` của `TestDestination`) | `0 0 1` | `0 0 0` | `2 0 0` |
| K6 | `1 1 1` | `1 1 1` | `0 0 0` (bỏ sót `src/staging`) | `1 2 1` (thêm `Other` của `OtherDestination`) | `1 1 1` | `0 0 0` | `2 0 0` |

Bản đúng 3.1 A qua cả năm ca; mỗi biến thể sai làm đỏ ít nhất một ca (chỉ đọc `/src/main/`: K6; đọc cả tập nguồn test: K4, K6; chỉ nhận `@Keep` ngắn: K2; không làm gì: K1, K2, K3, K4, K6).

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** 7 (CI và cổng chất lượng: `scripts/tests/run.sh` chạy trong `scripts/check.sh`; quy trình phiên tự chạy: `CLAUDE.md`, `docs/CLAUDE.md`). Rủi ro Cao, cần duyệt chéo.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 1 | Một script mới, một khối test, ba câu tài liệu |
| B. Độ rõ của yêu cầu | 1 | Issue rõ; plan tự chọn chỉ nhận `@Keep` và không build release ở CI (mục 8, câu 1 và 2) |
| C. Khả năng kiểm chứng tự động | 1 | Script có test trên repo giả và repo thật; câu trong tài liệu do người đọc |
| D. Ảnh hưởng chéo | 3 | Cổng chất lượng của mọi app đổi: app có enum làm tham số đích mà thiếu `@Keep` thấy cổng đỏ sau khi nhận thay đổi; T-113 cũng sửa `scripts/tests/run.sh` |
| E. Độ mới của kỹ thuật | 1 | Biến thể của mẫu có sẵn: script Python đọc mã Kotlin bằng biểu thức chính quy như `scripts/existing-tests.py`, test trên repo giả như `secret-scan.py` |
| **Tổng** | 7 | **Mức: Cao** (điểm chặn 7) |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `scripts/tests/run.sh` (chạy trong cổng của mọi PR, của `main-guard` và của bước 5 trong phiên), `CLAUDE.md` và `docs/CLAUDE.md` (mọi phiên).
- App nhận thay đổi qua `scripts/template-sync.sh`: script nằm trong `scripts/`, phần dự án mẫu sở hữu. App có enum làm tham số đích mà thiếu `@Keep` thì PR đồng bộ đỏ ở câu K5; sửa bằng `@Keep` trong cùng PR (`docs/ops/to-app.md`). Pocawall đã có `@Keep`, qua (mục 4.1).
- Task khác có thể xung đột: T-113 cũng sửa `scripts/tests/run.sh` (khối khác, không cùng dòng), không sửa file nào khác của plan này; `run-check.py` sẽ báo chú ý "hai plan cùng sửa một file". Plan mới đổi `CLAUDE.md` bước 6 hay gạch "Quyết quyền và thư viện" của `docs/CLAUDE.md` có thể chạm cùng đoạn: thống nhất khi lập danh sách chạy.
- Đề xuất thứ tự chạy: sau T-113 (`depends_on` để trống vì hai plan không phụ thuộc nhau về nội dung), để khối test của plan này thêm vào `run.sh` đã có khối của T-113. Plan này cũng làm được có người theo dõi.

## 7. Điều kiện dừng riêng

- Câu K5 đỏ trên repo này (script báo một enum của mẫu): dừng, vì mẫu không có đích có tham số và lỗi là của script; ghi dòng lỗi vào Cần người kiểm tra.
- Câu `expect` có sẵn nào của `run.sh` đỏ sau khi thêm khối: dừng, vì plan không định đổi hành vi mà các câu đó kiểm.

## 8. Câu hỏi cho người duyệt

1. `ui-test` chạy bản đã qua R8 (đề xuất thứ ba của #587) bắt được mọi lỗi R8 lúc chạy, không chỉ enum, nhưng cần build bản release có ký cho emulator, luật giữ lớp cho test và thêm thời gian cho `main-guard`. AI đề xuất để một ticket riêng khi gặp lỗi R8 lúc chạy lần nữa. Đồng ý không?
2. Script chỉ nhận `@Keep`, không nhận luật `-keep` trong `proguard-rules.pro` hay `consumer-rules.pro` (L-008 của app nêu cả hai cách). Lý do: một cách, thấy ngay tại khai báo, kiểm đơn giản. Có cần nhận cả luật giữ lớp không?
3. Tham số kiểu lớp tự viết (`@Serializable data class` với `NavType` riêng qua `typeMap`) có thể gặp lỗi R8 tương tự, tùy cách `NavType` riêng của app đọc lớp (ví dụ tìm lớp theo tên). Script không kiểm, vì mẫu và app chưa có đích nào như vậy. Có cần thêm vào quy tắc không?

## 9. Quyết định duyệt

- **Quyết định:** Duyệt
- **Người duyệt:** tuanldas, **duyệt chéo:** tuanldas
- **Ghi chú:** AI ghi theo lời dev tuanldas, nguyên văn: "nhận hết" (2026-12-09, trả lời các câu ở mục 8); "oke" (review trên GitHub, 2026-12-09T04:38Z); "Bạn cứ merge đi ko sao" (2026-12-09). Chủ ticket Nhật chưa duyệt; dev tuanldas quyết định merge không chờ, Nhật xác nhận sau. Đây là lệch khỏi quy tắc duyệt chéo của `docs/risk-scoring.md` (nhóm có hai dev), do dev quyết. Trả lời mục 8 theo đề xuất: câu 1, `ui-test` chạy bản đã qua R8 để một ticket riêng khi gặp lỗi R8 lúc chạy lần nữa; câu 2, script chỉ nhận `@Keep`, không nhận luật `-keep`; câu 3, không kiểm tham số kiểu lớp tự viết. Thứ tự chạy theo đề xuất: `run_order` 2, sau T-113. Ticket ghi `auto_run: false` (làm có người theo dõi, như mục 6 cho phép).

## 10. Nhật ký thực hiện

### Làm có người 2026-12-09, phiên bản plan 1

- **Kết quả:** chờ CI của PR và lời cho merge của dev tuanldas.
- **Nhánh, PR:** `claude/T-114-enum-dich-dieu-huong-r8`, tạo từ `origin/main` `f7dd89d` (đã có T-111, T-112, T-113). Commit test `046cf80`, code và tài liệu quy tắc `244d725`, rồi commit nhật ký (bài học, plan, ticket).
- **Đã làm:** mục 3.1 phần A (`scripts/nav-keep-check.py`, docstring ghi cách dùng, cách tìm và mọi giới hạn có chủ ý), phần B (khối `nav-keep-check` ngay sau câu cuối của khối `secret-scan` trong `scripts/tests/run.sh`, trước khối `env-canary`), phần C (`CLAUDE.md` cuối bước 6 và một dòng ở mục Lệnh sau dòng `scripts/secret-scan.py`; `docs/CLAUDE.md` mục Khi viết plan, gạch mới sau các gạch con của "Quyết quyền và thư viện"), đúng nguyên văn của plan. Ngoài mục 3.2: `docs/lessons.md` (L-202 `applied`), plan và ticket, vì task làm có người (`auto_run: false`) nên chúng đi cùng PR của task, như T-112 và T-113.
- **Test viết trước:** K1 tới K4, K6, K5 trong `scripts/tests/run.sh`, commit trước code. Ở commit test (chưa có script, chạy riêng khối với cùng `expect` và `set -euo pipefail`): K1 `2 0 0`, K2 `2 0 0`, K3 `2 0`, K4 `2 0 0`, K6 `2 0 0`, K5 `2`, cả sáu đỏ đúng lý do (`python3` không mở được tệp). Sau code: K1 `1 1 1`, K2 `0 0 1`, K3 `1 2`, K4 `0 0 1`, K6 `1 1 1`, K5 `0`. File test không đổi sau commit test. Theo mục 4, K2 và K4 là câu viết chặt (số thứ ba đếm dòng `nav-keep-check: <số> đích`, nên script không làm gì cũng đỏ); K5 là test chặn, qua ngay khi có script.
- **Đối chứng ở bước 5** (làm bằng công cụ sửa tệp sau commit code, trả bằng `git checkout -- scripts/nav-keep-check.py`): `KEEP` chỉ khớp `@Keep` ngắn (bỏ nhánh `androidx.annotation.`), chạy cả `scripts/tests/run.sh`: chỉ K2 đỏ, ra `1 1 0`; bộ test in `1 script test(s) failed`, mọi câu khác qua.
- **Chạy trên mã thật:** dự án mẫu (worktree này) `nav-keep-check: 2 đích, không enum nào thiếu @Keep.`, thoát 0. Bản app của mục 4.1, cùng số với bản thử: `035a7271` thoát 1 với đúng dòng `PolicyDocument.kt:15` của `PolicyDestination`; `51bb8171` 8 đích, thoát 0; `e14fb0b0` 13 đích, thoát 0; nhánh chính của app trên máy dev 13 đích, thoát 0.
- **Kiểm tra thủ công:** `grep -c 'nav-keep-check.py' CLAUDE.md` in `2`, `docs/CLAUDE.md` in `1`; `scripts/history-refs.py` sạch.
- **Kết quả CI:** chờ CI của PR. Trên máy dev: `scripts/tests/run.sh` in `All script tests passed`; `scripts/history-refs.py` sạch; `scripts/plan-check.py` qua (một chú ý: `scripts/nav-keep-check.py` ghi Tạo mà đã có, vì task đã tạo nó). Không chạy Gradle (lời giao của phiên chính).
- **Lệch so với plan:** (1) Script coi `>` của `->` (kiểu hàm, ví dụ `val onClick: () -> Unit`) không phải dấu đóng ngoặc khi tìm hết danh sách tham số, tách tham số và cắt giá trị mặc định, và bỏ chú thích kiểu có đích dùng (`@param:Foo`) trước khi đọc kiểu. Mục 3.1 A không nêu hai điểm này. Thiếu điểm thứ nhất thì tham số kiểu hàm làm danh sách tham số bị cắt sớm và kiểu sau đó bị bỏ sót; thiếu điểm thứ hai thì chỉ thêm vài tên thừa vào các tên kiểu của tham số (phần sau `@param:`), kết quả không đổi. Không câu K nào đổi số. (2) Bước 4 (chi tiết test): phần dựng có thêm hai hàm `nav_keep_file` (ghi tệp Kotlin bằng `printf`) và `nav_keep_starts` (đếm dòng bắt đầu đúng bằng chuỗi riêng của ca, bằng `awk` `index($0, p) == 1`, không theo biểu thức chính quy), ở commit test; đích `ModeDestination` của K2 có thêm `@Serializable` như đích của K1. Mọi câu khẳng định của mục 4 còn đủ, không câu nào nới. (3) Mục 3.2 không ghi `docs/lessons.md`, plan và ticket dù `docs/CLAUDE.md` mục Khi viết plan dặn ghi khi task làm có người; mô tả PR liệt kê chúng ở mục Ngoài mục 3.2. (4) L-202 được ghi `applied` ngay trong PR của task (PR #602), không qua PR báo cáo như câu 4 mục 8 của plan T-113 nói, vì task làm có người, theo tiền lệ L-201 (PR #599).
- **Bài học L-202:** chuyển `applied`, dòng Áp dụng ghi đủ bốn phần: (1), (2), (4) qua PR #600 (T-113), (3) qua PR này, theo việc nhật ký của T-113 giao lại.
- **Sửa theo rà soát độc lập PR #602:** (1) ca K7 trong `scripts/tests/run.sh`: chuỗi có `//` làm giá trị mặc định đứng trước tham số enum thiếu `@Keep` trên cùng dòng, mong `1 1 1`; qua trên code; đột biến bỏ nhánh giữ chuỗi trong `strip_comments` (công cụ sửa tệp, trả bằng `git checkout -- scripts/nav-keep-check.py`) thì K7 đỏ, ra `0 0 0`, sáu câu `nav-keep-check` khác vẫn qua. (2) L-202 ghi "PR #602" thay cho "PR của T-114", câu về mục 8 viết lại "Theo quyết định của người duyệt plan T-114 (mục 8), không làm: …"; lệch (4) ở trên. (3) Lệch (1) sửa lại câu về `@param:`. (4) Docstring của `scripts/nav-keep-check.py` thêm các ca biên đã biết (so sánh `>` ngoài chuỗi trong giá trị mặc định, chú thích có ngoặc lồng trên enum, thư mục gói tên `build`, `expect`/`actual`, `@OptIn(...) constructor(`, chú thích khối lồng nhau), mỗi ca đã chạy thử trên script; không đổi hành vi.
- **Việc còn lại:** CI của PR và `main-guard` của commit merge (`scripts/tests/run.sh` đổi). Chủ ticket Nhật xác nhận lần duyệt (mục 9). App nhận qua đợt đồng bộ của `scripts/template-sync.sh`.
