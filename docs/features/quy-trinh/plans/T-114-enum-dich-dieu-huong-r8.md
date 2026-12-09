---
ticket: T-114
title: Enum làm tham số của đích điều hướng phải có @Keep, kiểm bằng script trong cổng chất lượng
status: draft                # draft | approved | stopped | done
version: 1                   # tăng khi plan được sửa lại sau phản hồi hoặc sau khi dừng
risk_score:                  # chạm điểm chặn 7, không tính điểm
risk_level: high             # low | medium | high
token_estimate: 22.2M        # cỡ M, số gợi ý 22.2M của scripts/token-usage.py estimate (2026-12-09, trung vị 40 task M); không chỉnh
blocking_points: [ci]
run_order:                   # AI điền khi lập danh sách chạy
reviewer:                    # người duyệt
cross_reviewer:              # dự kiến: tuanldas
approved_at:
lane:                        # để trống: phiên tự chạy
---

# PLAN T-114: ENUM LÀM THAM SỐ CỦA ĐÍCH ĐIỀU HƯỚNG PHẢI CÓ @KEEP, KIỂM BẰNG SCRIPT TRONG CỔNG CHẤT LƯỢNG

## 1. Tóm tắt

Việc 3 của issue `from-app` #587 (app Pocawall); việc 1, 2 và 4 là T-113.

- Script mới `scripts/nav-keep-check.py` đọc mã chính (`src/main`) của mọi module, tìm đích dùng trong `composable<X>`, `dialog<X>`, `navigation<X>`, lấy kiểu của các tham số hàm dựng của lớp đích (kể cả đối số kiểu như `List<Mode>` và kiểu nullable), và báo lỗi cho mỗi lớp enum của repo làm tham số đích mà thiếu `@Keep`.
- `scripts/tests/run.sh` chạy script trên repo giả (bốn câu) và trên chính repo (một câu). `scripts/check.sh` chạy `run.sh` ở mọi PR, nên trong app, đích mới có tham số enum thiếu `@Keep` làm cổng chất lượng đỏ trước khi merge.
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

- Cách dùng: `scripts/nav-keep-check.py`, không tham số. Biến `NAV_KEEP_ROOT` thay gốc repo (test). Thoát 0 khi không có lỗi, in một dòng `nav-keep-check: <số> đích, không enum nào thiếu @Keep.`; thoát 1 khi có lỗi, mỗi lỗi một dòng.
- Tệp đọc: mọi tệp `.kt` dưới gốc mà đường dẫn tương đối có `/src/main/` (tính cả `app/src/main/`); bỏ qua thư mục `build` và mọi thư mục tên bắt đầu bằng `.` (`.git`, `.gradle`, `.claude/worktrees/` chứa bản sao cả repo). Mã test (`src/test`, `src/androidTest`) không vào bản release, không đọc.
- Bỏ chú thích trước khi tìm: `//` tới cuối dòng và khối `/* ... */`, giữ số dòng; chuỗi trong dấu nháy kép giữ nguyên, để `"https://..."` trong một hằng enum không bị coi là chú thích.
- Đích: tên trong `composable<X>`, `dialog<X>`, `navigation<X>` (biểu thức `\b(composable|dialog|navigation)\s*<\s*([A-Za-z_][\w.]*)\s*>`), lấy đoạn cuối sau dấu chấm.
- Tham số của đích: với mỗi khai báo `class <Tên>` (không phải `enum class`) có hàm dựng chính (`(` ngay sau tên, sau tham số kiểu hay sau `constructor`), tách danh sách tham số theo dấu phẩy ở mức ngoài cùng (không tính dấu phẩy trong `<>`, `()`, `[]`), bỏ chú thích kiểu `@...`, lấy phần kiểu từ sau dấu `:` tới dấu `=` ở mức ngoài cùng (giá trị mặc định). Mọi tên trong phần kiểu đều tính, lấy đoạn cuối sau dấu chấm: `List<Mode>` cho `List` và `Mode`, `com.x.Kind?` cho `Kind`.
- Enum: mỗi `enum class <Tên>`, với khối chú thích kiểu và từ khóa (`public`, `internal`, `private`, `protected`) ngay trước nó. Có `@Keep` hay `@androidx.annotation.Keep` trong khối đó là đã giữ.
- Lỗi: mỗi khai báo enum chưa giữ mà tên của nó là kiểu tham số của một đích. Dòng lỗi: `<đường dẫn>:<dòng của enum class>: enum <Tên> là tham số của đích <Đích> nhưng thiếu @Keep (androidx.annotation.Keep). Navigation tìm lớp enum theo tên đầy đủ, R8 đổi tên lớp ở bản release và app dừng khi dựng đồ thị điều hướng (CLAUDE.md, Viết một feature mới, bước 6).` Một enum làm tham số của nhiều đích: một dòng, nêu đích đầu tiên theo thứ tự tên.
- Giới hạn có chủ ý, ghi trong docstring:
  - Chỉ nhận `@Keep`, không đọc luật `-keep` trong tệp `.pro`: một cách duy nhất, kiểm được tại chỗ khai báo, đúng cách app đã sửa (mục 8, câu 2).
  - Hai enum cùng tên ở hai gói: cả hai đều phải có `@Keep` nếu tên đó làm tham số đích (báo dư, không báo thiếu).
  - Enum của thư viện (không khai báo trong repo) không kiểm. `typealias` tới enum không được lần theo. Chuỗi ba dấu nháy có `//` bên trong có thể làm phần sau trên cùng dòng bị bỏ; không gặp trong khai báo đích hay enum.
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
| Không kiểm enum làm tham số đích | Cổng đỏ khi enum làm tham số đích thiếu `@Keep` | Không có | Câu mới K1 tới K5 (mục 4) |

## 4. Kiểm thử

Mọi test nằm trong `scripts/tests/run.sh`. Tên test là chuỗi đầu của `expect`.

**Phần dựng** (vào commit test): hàm `nav_keep <case>` chạy `NAV_KEEP_ROOT="$work/nav-keep/<case>" python3 -I scripts/nav-keep-check.py > "$work/nav-keep/<case>.out" 2>&1`, in `<mã thoát> <số dòng của tệp out có chữ "thiếu @Keep">`. Mỗi ca ghi tệp Kotlin bằng `printf` vào `"$work/nav-keep/<case>/feature/a/src/main/kotlin/a/"` (và `src/test/kotlin/a/` ở K4). Nội dung tệp chỉ cần đúng cú pháp như mã thật, không cần biên dịch.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| Enum làm tham số của đích `composable` mà thiếu `@Keep` thì đỏ, dòng lỗi chỉ đúng chỗ khai báo | Script test | K1 `nav-keep-check: an enum argument of a composable destination without @Keep fails`. `Nav.kt`: `@Serializable` rồi `data class PolicyDestination(val document: PolicyDocument)`, và `fun NavGraphBuilder.policyScreen() { composable<PolicyDestination> { } }`. `PolicyDocument.kt`: dòng 1 `@Serializable`, dòng 2 `enum class PolicyDocument(val url: String) {`, dòng 3 `    TERMS("https://example.com/terms"),` (chuỗi có `//`), dòng 4 `}`. Mong `1 1 1`: hai số của `nav_keep`, rồi số dòng của tệp out bắt đầu bằng `feature/a/src/main/kotlin/a/PolicyDocument.kt:2: enum PolicyDocument là tham số của đích PolicyDestination`. Trước bước 4 (chưa có script): `2 0 0`, đỏ |
| Có `@Keep` (cả tên đầy đủ, cả khi có chú thích kiểu và từ khóa khác xen giữa) thì qua | Script test | K2 `nav-keep-check: an enum argument with @Keep passes`. Như K1 nhưng `PolicyDocument.kt` có ba dòng `@Keep`, `@Serializable`, `internal enum class PolicyDocument(...)`; thêm đích `ModeDestination(val mode: Mode)` dùng trong `composable<ModeDestination>`, với `@androidx.annotation.Keep` rồi `enum class Mode { A }`. Mong `0 0` và tệp out có `nav-keep-check: 2 đích`. Chỉ khác K1 ở `@Keep`, nên K1 và K2 cùng nhau là đối chứng. Trước bước 4: `2 0`, đỏ |
| `List<Enum>` và kiểu nullable, ở đích `dialog` và `navigation` | Script test | K3 `nav-keep-check: a list or nullable enum argument of a dialog or nested graph destination without @Keep fails`. `data class ModesDestination(val modes: List<Mode>, val count: Int = 0)` dùng trong `dialog<ModesDestination> { }`; `data class KindGraph(val kind: com.example.Kind? = null)` dùng trong `navigation<KindGraph>(startDestination = ModesDestination(emptyList())) { }`; `enum class Mode { A }` và `@Serializable` rồi `enum class Kind { B }`, cả hai không `@Keep`. Mong `1 2`. Trước bước 4: `2 0`, đỏ |
| Không báo dư: enum không làm tham số đích, đích chỉ có trong chú thích hay trong mã test | Script test | K4 `nav-keep-check: enums that no destination of the main code takes are not reported`. `src/main`: `data class FreeHolder(val free: Free)` không dùng ở đích nào; dòng `// composable<FreeHolder> { }` và `/* dialog<FreeHolder> { } */`; đích `data object HomeDestination` dùng trong `composable<HomeDestination> { }`; `enum class Free { C }` không `@Keep`. `src/test/kotlin/a/TestNav.kt`: `data class TestDestination(val free: Free)` và `composable<TestDestination> { }`. Mong `0 0`. Trước bước 4: `2 0`, đỏ |
| Repo này qua | Script test | K5 `nav-keep-check: the navigation destinations of this repository keep their enum arguments`. `python3 -I scripts/nav-keep-check.py > /dev/null; echo $?`. Mong `0` (mẫu có hai đích không tham số). Trước bước 4: `2`, đỏ |
| Quy tắc trong `CLAUDE.md` và `docs/CLAUDE.md` | Kiểm tra thủ công (người: đọc tài liệu) | Đọc ba câu mới (3.1 C) cạnh bước 6 và gạch "Quyết quyền và thư viện". `grep -c 'nav-keep-check.py' CLAUDE.md` in `2`, `grep -c 'nav-keep-check.py' docs/CLAUDE.md` in `1`; `python3 scripts/history-refs.py` qua |
| Toàn bộ | CI | `scripts/check.sh` qua trên PR. Sau merge, `main-guard` của commit merge chạy và xanh (`scripts/tests/run.sh` đổi) |

Thứ tự trong commit test (bước 3): phần dựng `nav_keep`, rồi K1 tới K5.

Đỏ ở bước 3: cả năm câu, vì chưa có `scripts/nav-keep-check.py` (`python3` thoát 2). Lý do đỏ của từng câu sau khi có script: K1, K3 đỏ nếu script không tìm thấy enum (khai báo trong tệp khác với đích, kiểu trong `List<>`, kiểu có tên đầy đủ và `?`); K2, K4, K5 đỏ nếu script báo dư.

**Đối chứng ở bước 5** (không commit): sau khi K1 tới K5 qua, đổi tạm phần nhận `@Keep` của script để chỉ khớp `@Keep` ngắn (bỏ nhánh tên đầy đủ) bằng công cụ sửa tệp, chạy `scripts/tests/run.sh`: K2 phải đỏ (`1 1`). Trả lại bằng `git checkout -- scripts/nav-keep-check.py` nếu script đã commit, hay bằng công cụ sửa tệp nếu chưa.

**Ngoại lệ viết test trước:** câu trong `CLAUDE.md` và `docs/CLAUDE.md`, docstring và thông báo của script. Chúng chỉ là tài liệu; người duyệt đọc theo dòng Kiểm tra thủ công ở trên.

### 4.1. Chạy thử

Không cần theo quy tắc (E dưới 2). Đã chạy thử để chắc cách tìm của 3.1 A dùng được trên mã thật:

- **Đã chạy thử:** 2026-12-09, bản thử của script viết theo 3.1 A trong thư mục tạm (không commit), bằng Python 3.14 trên máy dev.
- **Lệnh:** `git archive <commit> | tar -x -C <thư mục tạm>` cho từng commit của app, rồi `python3 -I <bản thử> <thư mục>`; với dự án mẫu, chạy trên worktree ở `97ab934`.
- **Kết quả:**

| Mã nguồn | Số đích tìm thấy | Kết quả |
| --- | --- | --- |
| App, `035a7271` (đích `PolicyDestination` mới thêm, chưa `@Keep`) | 8 | Thoát 1: `feature/settings/src/main/kotlin/com/vglstudio/pocawall/feature/settings/policy/PolicyDocument.kt:15: enum PolicyDocument là tham số của đích PolicyDestination nhưng thiếu @Keep` |
| App, `51bb8171` (app thêm `@Keep`) | 8 | Thoát 0 |
| App, `e14fb0b0` (nhánh chính của app, 2026-12-08) | 13 | Thoát 0 (các đích khác có tham số `String`, `Int`, `List<String>`) |
| Dự án mẫu, `97ab934` | 2 | Thoát 0 |
| Repo giả: `dialog<>` với `List<Mode>`, `navigation<>` với `com.x.Kind? = null`, `composable<>` với enum có `@androidx.annotation.Keep`, một đích chỉ trong chú thích, một đích trong `src/test` | 3 | Thoát 1, đúng hai dòng: `Mode` và `Kind` |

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

- **Quyết định:** Duyệt / Dừng / Duyệt có điều kiện
- **Người duyệt:** <tên>, **duyệt chéo:** <tuanldas>
- **Ghi chú:** <điều kiện, yêu cầu sửa, trả lời câu hỏi ở mục 8>

## 10. Nhật ký thực hiện
