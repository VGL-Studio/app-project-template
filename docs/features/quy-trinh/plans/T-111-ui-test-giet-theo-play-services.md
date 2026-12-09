---
ticket: T-111
title: ui-test của main-guard không coi app bị giết theo Google Play services là test chập chờn
status: done                 # draft | approved | stopped | done
version: 1                   # tăng khi plan được sửa lại sau phản hồi hoặc sau khi dừng
risk_score:                  # chạm điểm chặn 7, không tính điểm
risk_level: high             # low | medium | high
token_estimate: 22.2M        # cỡ M, số gợi ý 22.2M của scripts/token-usage.py estimate (2026-12-09, trung vị 40 task M); không chỉnh
blocking_points: [ci]
run_order:                   # AI điền khi lập danh sách chạy
reviewer: tuanldas           # chủ ticket Nhật chưa duyệt, xác nhận sau (mục 9)
cross_reviewer: tuanldas     # dev tuanldas giữ cả hai vai do dev quyết, lệch khỏi quy tắc duyệt chéo (mục 9)
approved_at: 2026-12-09
lane:                        # để trống: phiên tự chạy; quick: đường làm nhanh có người theo dõi (ADR-0048)
---

# PLAN T-111: UI-TEST CỦA MAIN-GUARD KHÔNG COI APP BỊ GIẾT THEO GOOGLE PLAY SERVICES LÀ TEST CHẬP CHỜN

## 1. Tóm tắt

`scripts/ui-test-verdict.sh` nhận ra lần chạy bị hệ thống cắt ngang: log thiết bị có dòng Android giết app theo một tiến trình đang chết (biểu thức `KILLED_WITH` của `scripts/device-scenario.py`, nạp từ chính file đó), app không tự dừng, nhiều nhất một test đỏ và log Gradle có dòng instrumentation dừng vì tiến trình chết (`GRADLE_CRASH_RE`). Lần đầu đỏ như vậy mà lần chạy lại xanh thì kết luận `green` thay vì `flaky`, nên `main-guard` không ghi issue `flaky`; lần chạy cuối như vậy vẫn `red` như ADR-0043 quy định, lý do ghi thêm mã dòng bảng tra lỗi mới PB-24. Lần đầu bị cắt như vậy mà lần chạy lại đỏ vì hạ tầng thì kết luận `infra`, trước plan là `red` (mục 8, câu 5). Bước Phân loại kết quả emulator của `main-guard.yml` ghi kết luận và lý do vào tóm tắt job. Kiểm chứng bằng test của script với log dựng từ log thật của app, test chạy bước workflow với script kết luận giả, và test bảng tra lỗi trong `scripts/tests/run.sh`.

## 2. Hiểu yêu cầu

Ticket quy trình, không có spec nghiệp vụ. Nguồn: issue `from-app` #579 (app Pocawall), bài học L-198 (PR #592, `accepted`); ticket `T-111`.

| Điều cần đạt | Cách hiểu của AI |
| --- | --- |
| Lần đầu đỏ vì app bị giết theo Google Play services là lỗi môi trường, không phải test chập chờn | Lần chạy đầu (`ui-test-first.log`, `logcat-first.txt`) "bị hệ thống cắt" khi đủ bốn điều: (1) `logcat-first.txt` có dòng khớp `KILLED_WITH` mà gói (phần trước `:`) là `applicationId` hay bắt đầu bằng `applicationId.` (bản staging thêm `.staging`); (2) `logcat-first.txt` không có dòng `AndroidRuntime: Process: <applicationId>[.,]` (app tự dừng thì vẫn là lỗi thật); (3) log Gradle của lần đó có nhiều nhất một dòng test đỏ khác nhau (test bị cắt ngang; log thật có đúng một); (4) log Gradle của lần đó khớp `GRADLE_CRASH_RE` (`Instrumentation run failed|Process crashed`: instrumentation dừng vì tiến trình chết; một test đỏ vì câu khẳng định thật, không có dòng này, vẫn là lỗi thật dù Play services tình cờ khởi động lại cùng lúc). Lần như vậy không phải "lần đầu đỏ thật": lần chạy lại xanh thì `green`, đúng câu "lần đầu xanh hay đỏ vì hạ tầng" của ADR-0043 |
| Chạy lại như hiện nay nhưng không mở hay cập nhật issue `flaky` | `ui-test-on-emulator.sh` không đổi: vẫn chạy lại một lần trên cùng emulator. Bước Ghi test chập chờn chỉ chạy khi kết luận `flaky`, nên kết luận `green` không chạm issue nào |
| Ghi vào tóm tắt job | Bước Phân loại kết quả emulator ghi `### Test trên emulator: <kết luận>` và dòng `KẾT LUẬN ...` (lý do) vào `$GITHUB_STEP_SUMMARY`, với mọi kết luận. Lý do của trường hợp mới nêu tiến trình đang chết (`Google Play services (<tiến trình>)`) và PB-24 |
| Dùng chung biểu thức với `device-scenario.py` | Script kết luận nạp `KILLED_WITH` từ `scripts/device-scenario.py` bằng `importlib` (như `run-check.py` nạp `plan-check.py`), không chép biểu thức. Nạp lỗi thì in `CẢNH BÁO` và không miễn lần nào: kết luận như trước plan, không thành `green` sai. Vì job `ui-test` nay đọc `device-scenario.py`, file này vào `UI_PATHS` của `ui-test-needed.sh` (quy tắc của ADR-0043) |
| Một dòng bảng tra lỗi, kèm tệp log thật | Dòng PB-24 cuối bảng, tệp `scripts/tests/playbook/PB-24.log` dựng từ log Gradle thật của lần chạy 45766053988 của app và dòng `ActivityManager: Killing` thật trong issue #579 (artifact `logcat-first.txt` đã hết hạn 7 ngày; nội dung tệp ở mục 3.1 C) |
| Không đổi kết luận khi cả hai lần bị giết | ADR-0043 ghi `red` gồm "tiến trình của app dừng (`Instrumentation run failed due to 'Process crashed`...)", và `infra` chỉ cho danh sách trắng PB-01, PB-11, PB-13, PB-15. Lần chạy cuối bị giết vẫn `red`; chỉ thêm vào lý do. Đổi sang `infra` cần ADR mới (mục 8, câu 1) |

Thiết kế tham chiếu: Không có thiết kế riêng (ticket quy trình).

ADR liên quan: ADR-0043 (kết luận của `ui-test`, danh sách đường dẫn của `ui-test-needed.sh`), ADR-0025 (issue `flaky`), ADR-0044 (tài liệu quy tắc không ghi mã bài học, ticket).

Bằng chứng đã đọc (lệnh đọc log của app dùng `gh api`, `docs/ops/from-app.md` mục 3):

- `gh api repos/VGL-Studio/diy-wallpaper-vgl/actions/runs/45766053988/jobs`: job `ui-test` `success` ở lần chạy 1 (lần đầu đỏ, chạy lại xanh trong job). Artifact của lần chạy đã hết hạn.
- `gh api repos/VGL-Studio/diy-wallpaper-vgl/actions/jobs/139727483551/logs`: lần đầu có đúng một dòng `AppLaunchTest > appStarts_andLeavesLoading[test(AVD) - 14] FAILED`, `Tests on test(AVD) - 14 failed: There was 1 failure(s).`, `Test run failed to complete. Instrumentation run failed due to Process crashed.`; bước kết luận in `KẾT LUẬN flaky: lần đầu đỏ thật, lần chạy lại xanh: test chập chờn.`
- Chạy thử script hiện tại (2026-12-09, `origin/main` `97ab934`, thư mục tạm, không commit) với log dựng như trên và `logcat-first.txt` chỉ có dòng `Killing ...com.vglstudio.template.staging... in dying proc com.google.android.gms.persistent`: `success` in `flaky` ("lần đầu đỏ thật"); `failure` (lần chạy lại cũng bị giết) in `red` ("lần đầu đỏ thật (khong-co), lần chạy lại cũng đỏ"). Đây là lý do test K1, K5, K6 thất bại trước khi viết code.

## 3. Giải pháp

### 3.1. Cách làm

**A. `scripts/ui-test-verdict.sh`**

1. Chú thích đầu file: thêm đoạn sau ngay dưới dòng "Any other outcome (cancelled, skipped, empty) is infra.":

   ```
   # A run cut by the system: its device log has a line where the system kills the app with a dying process
   # (KILLED_WITH, loaded from scripts/device-scenario.py, not copied; usually Google Play services restarting just
   # after the emulator starts), the app did not stop by itself (no "AndroidRuntime: Process: <applicationId>" line),
   # at most one distinct test failed (the one the kill interrupted) and its Gradle log has GRADLE_CRASH_RE (the
   # instrumentation stopped because the process died, not a failed assertion). Such a first run is not a real failure:
   # a green rerun is green, not flaky, and a rerun red for infrastructure is infra. Such a last run stays red (the app
   # stopped, ADR-0043); its reason names PB-24.
   # When KILLED_WITH cannot be loaded, no run counts as cut by the system (a warning on stderr).
   ```

   Sửa chú thích của `INFRA_PB`: thêm câu "PB-24 (the app killed with a dying process) is not here: only a first run cut by the system is excused, never the last run."

2. Ngay sau khối đặt `CRASH_RE` (dòng `if [[ -n "$app_id" ]]; then ... fi`), tách biểu thức app tự dừng thành biến riêng, dùng lại trong `CRASH_RE`:

   ```bash
   if [[ -n "$app_id" ]]; then
     APP_CRASH_RE="AndroidRuntime: Process: ${app_id//./\\.}[.,]"
     CRASH_RE="$GRADLE_CRASH_RE|$APP_CRASH_RE"
   else
     ...   # giữ nguyên nhánh cảnh báo hiện có
     APP_CRASH_RE=""
     CRASH_RE="$GRADLE_CRASH_RE"
   fi
   SYSTEM_KILL_PB=PB-24
   ```

3. Hàm mới, đặt sau `real_failure`:

   ```bash
   app_kills() { # <device log>: "<dying process>\t<line>" for each line where the system kills the app (KILLED_WITH)
     [[ -n "$app_id" && -f "$1" ]] || return 0
     python3 -I - "$SCRIPTS/device-scenario.py" "$app_id" "$1" << 'PY'
   import importlib.util, sys
   try:
       spec = importlib.util.spec_from_file_location("device_scenario", sys.argv[1])
       module = importlib.util.module_from_spec(spec)
       spec.loader.exec_module(module)
       killed_with = module.KILLED_WITH
   except Exception as error:
       print(f"CẢNH BÁO: không đọc được KILLED_WITH của scripts/device-scenario.py ({error}); "
             "lần app bị hệ thống giết được tính như lỗi thật.", file=sys.stderr)
       sys.exit(2)
   app = sys.argv[2]
   for line in open(sys.argv[3], encoding="utf-8", errors="replace"):
       found = killed_with.search(line)
       if found:
           package = found.group("package").split(":")[0]
           if package == app or package.startswith(app + "."):
               print(found.group("proc"), line.rstrip("\n"), sep="\t")
   PY
   }

   # True when the run was cut by the system (see the header); sets kill_by to who the app was killed with.
   killed_by_system() { # <Gradle log> <device log>, relative to $DIR
     local kills proc plain
     kill_by=""
     kills="$(app_kills "$DIR/$2")" || return 1
     [[ -n "$kills" ]] || return 1
     [[ -z "$APP_CRASH_RE" ]] || ! grep -qE -- "$APP_CRASH_RE" "$DIR/$2" || return 1
     plain="$(sed $'s/\033\\[[0-9;]*m//g' "$DIR/$1" 2> /dev/null)"
     grep -qE -- "$GRADLE_CRASH_RE" <<<"$plain" || return 1
     [[ "$(grep -vF '> Task ' <<<"$plain" | grep -E -- "$TEST_FAILED_RE" | sort -u | grep -c .)" -le 1 ]] || return 1
     proc="$(head -n 1 <<<"$kills" | cut -f1)"
     if [[ "$proc" == com.google.android.gms* ]]; then kill_by="Google Play services ($proc)"; else kill_by="$proc"; fi
   }
   ```

4. `run_log`: sau dòng nối các dòng `DEVICE_LOG_RE` của log thiết bị, nối thêm dòng giết app, để dòng PB-24 của bảng tra lỗi tìm thấy chúng:

   ```bash
   [[ ! -f "$DIR/$3" ]] || app_kills "$DIR/$3" 2> /dev/null | cut -f2- >> "$out"
   ```

5. `first_real_failure`: sau dòng `[[ -z "$(infra_row "$first_row")" ]] || return 1`, trước `real_failure "$log"`:

   ```bash
   if killed_by_system ui-test-first.log logcat-first.txt; then
     first_row="$SYSTEM_KILL_PB: hệ thống giết app theo $kill_by"
     return 1
   fi
   ```

6. Nhánh `success`, thay dòng cuối `say green "lần đầu đỏ vì hạ tầng hay không rõ lý do ..."` bằng:

   ```bash
   if [[ "$first_row" == "$SYSTEM_KILL_PB:"* ]]; then
     say green "lần đầu đỏ vì ${first_row#*: } ($SYSTEM_KILL_PB, lỗi môi trường), lần chạy lại xanh; không ghi issue flaky."
   fi
   say green "lần đầu đỏ vì hạ tầng hay không rõ lý do (${first_row%%:*}), lần chạy lại xanh."
   ```

7. Nhánh `failure`, trong khối `if grep -qE -- "$CRASH_RE" "$log"; then`, trước dòng `say red "tiến trình của app dừng: ..."`:

   ```bash
   if killed_by_system ui-test.log logcat.txt; then
     say red "tiến trình của app dừng vì hệ thống giết app theo $kill_by ($SYSTEM_KILL_PB) ở lần chạy cuối; ADR-0043 vẫn kết luận red."
   fi
   ```

   Mọi quy tắc khác giữ nguyên thứ tự. Lần đầu bị hệ thống cắt không còn khớp quy tắc 2 (lần đầu đỏ thật), nên lần chạy lại đỏ đi tiếp quy tắc 3 tới 5: đỏ thật (test đỏ, app dừng) thì `red` như trước plan (K7); đỏ vì hạ tầng (PB-01, PB-11, PB-13, PB-15, hay 0 test kèm dấu hiệu thiết bị hỏng `DEVICE_RE`) thì `infra`, trong khi trước plan quy tắc 2 kết luận `red` (K13; mục 3.5; mục 8, câu 5). Plan chọn `infra`, vì theo ADR-0043 lần đầu bị hệ thống cắt không phải lần đầu đỏ thật (cách hiểu, mục 8 câu 1), nên không còn gì là lỗi thật của code. ADR-0043 (dòng 47) liệt kê `Process crashed` vào `red`; lần đầu bị cắt có dòng đó trong log Gradle, nên phần miễn dựa vào cách hiểu này.

**B. `.github/workflows/main-guard.yml`**, job `ui-test`, bước `Phân loại kết quả emulator (scripts/ui-test-verdict.sh)` (`id: verdict`, `if: always()` giữ nguyên). Thay dòng `run: echo "verdict=$(scripts/ui-test-verdict.sh "${{ steps.emulator.outcome }}")" >> "$GITHUB_OUTPUT"` bằng:

```yaml
        # The reason goes to the step log and to the job summary, so people see why a red first run ended green.
        run: |
          verdict="$(scripts/ui-test-verdict.sh "${{ steps.emulator.outcome }}" 2> ui-verdict-reason.txt)"
          cat ui-verdict-reason.txt >&2
          echo "verdict=${verdict}" >> "$GITHUB_OUTPUT"
          {
            echo "### Test trên emulator: ${verdict:-không có kết luận}"
            cat ui-verdict-reason.txt
          } >> "$GITHUB_STEP_SUMMARY"
```

Không thêm quyền, không đổi bước nào khác. Chuỗi `scripts/ui-test-verdict.sh "${{ steps.emulator.outcome }}"` giữ nguyên, test cấu trúc có sẵn đọc nó. Chú thích đầu file (dòng 14 tới 17) không đổi: vẫn đúng.

Các kiểm tra hiện có mà trường hợp mới đi qua (`docs/CLAUDE.md`, mục Khi viết plan, ý về `main-guard.yml`):

| Kiểm tra | Lần đầu bị giết, chạy lại xanh (`green`) | Cả hai lần bị giết (`red`) | Test |
| --- | --- | --- | --- |
| Bước Kết quả test trên emulator (`check`) | Thoát 0 | Thoát 1, annotation "Test trên emulator không qua (kết luận: red)" | Có sẵn: điểm (e) của `main-guard: ui-test runs after guard only for app code` (`green` 0, `red` 1); kết luận vào bước do K1, K6 |
| Ghi test chập chờn (chỉ `flaky`) | Không chạy: không bình luận, không mở issue `flaky` | Không chạy | Có sẵn: điểm (f) cùng test; K1 khẳng định kết luận là `green`, không phải `flaky` |
| Đánh dấu nhánh chính đang đỏ (chỉ `red`) | Không chạy | Chạy, mở `main-broken` như hôm nay | Có sẵn: điểm (g); K6 |
| Đóng issue `main-broken` của emulator (`success()`) | Chạy: đóng issue `ui-test` cũ khi đúng commit, như mọi lần xanh | Không chạy | Có sẵn: điểm (h) |
| `find-breaking-commit.sh --check ui-test` | Không gọi | Đổ lỗi như mọi `red` (không có `EMULATOR HẠ TẦNG (`) | Không đổi, không thêm test |
| `ui-test-needed.sh` của job `guard` | Commit đổi `scripts/device-scenario.py` nay chạy emulator | Như trái | K11 |

Trường hợp thứ ba, lần đầu bị giết và lần chạy lại đỏ vì hạ tầng (PB-01, PB-11, PB-13, PB-15, hay 0 test kèm thiết bị hỏng), kết luận `infra` thay vì `red` như trước plan: bước `check` thoát 1 với annotation `EMULATOR HẠ TẦNG (<PB-NN hay thiết bị>)`; Ghi test chập chờn, Đánh dấu nhánh chính đang đỏ và Đóng issue `main-broken` không chạy; `find-breaking-commit.sh` không đổ lỗi; người hay phiên chạy lại riêng job (ADR-0043, mục 4). Trước plan, trường hợp này mở `main-broken`. Test: K13; các bước theo kết luận `infra` có sẵn ở điểm (e) tới (h) của `main-guard: ui-test runs after guard only for app code`.

**C. `docs/ops/failure-playbook.md` và `scripts/tests/playbook/PB-24.log`**

Thêm dòng sau ngay trước `<!-- playbook:end -->` (sau PB-23 về thứ tự dò không quan trọng: không dòng nào trước khớp log này):

```
| PB-24 | `ActivityManager: Killing [0-9]+:[^/ ]+/[^ ]+ .*depends on provider [^ ]+ in dying proc [^ ]+` | job `ui-test` của `main-guard` (sau merge, ADR-0043): lý do kết luận ở tóm tắt job, `logcat-first.txt` hay `logcat.txt` trong artifact `ui-test-report`; kịch bản emulator của `device-session` | `that` | Emulator vừa khởi động thì Google Play services khởi động lại hay tự cập nhật, và Android giết mọi app đang giữ provider của nó (thường là provider phông chữ); không phải lỗi của code app. Chỉ lần đầu có dòng này (của chính app, app không tự dừng, nhiều nhất một test đỏ, log Gradle có `Instrumentation run failed` hay `Process crashed`): `main-guard` đã chạy lại; lần chạy lại xanh thì kết luận `green`, không ghi issue `flaky`, không làm gì; lần chạy lại đỏ vì hạ tầng thì kết luận `infra`, làm theo dòng hạ tầng của lần chạy lại. Lần chạy lại cũng có dòng này: kết luận vẫn `red` vì app dừng (ADR-0043) và `main-broken` mở; làm theo bước 9 như mọi `main-broken`, và ghi dòng này vào Cần người kiểm tra. Kịch bản emulator: `scripts/device-scenario.py` tự chạy lại tệp, không cần làm gì (`docs/ops/test-sessions.md`) | app Pocawall, `ui-test` lần chạy 45766053988, 45784837301, 45844772123, 45891348036 (issue #579) |
```

Nội dung `scripts/tests/playbook/PB-24.log` (log Gradle của lần đầu, chép từ log job 139727483551 của app, bỏ cột giờ; dòng cuối là dòng thật trong issue #579, thay `<pid>` bằng số):

```
Starting 1 tests on test(AVD) - 14

com.vglstudio.pocawall.AppLaunchTest > appStarts_andLeavesLoading[test(AVD) - 14] FAILED

test(AVD) - 14 Tests 1/1 completed. (0 skipped) (1 failed)
Failed to retrieve logcat for some test cases. We retrieved logcat for 0 test cases out of 1 tests.
Tests on test(AVD) - 14 failed: There was 1 failure(s).
Finished 1 tests on test(AVD) - 14
Execute com.vglstudio.pocawall.AppLaunchTest.appStarts_andLeavesLoading: FAILED

> Task :app:connectedStagingDebugAndroidTest
Test run failed to complete. Instrumentation run failed due to Process crashed.

> Task :app:connectedStagingDebugAndroidTest FAILED
11-26 06:12:17.912   598   631 I ActivityManager: Killing 9002:com.vglstudio.pocawall.staging/u0a192 (adj 0): depends on provider com.google.android.gms/.fonts.provider.FontsProvider in dying proc com.google.android.gms.persistent
```

**D. `scripts/ui-test-needed.sh`**: thêm `scripts/device-scenario.py` vào `UI_PATHS`, sau `scripts/runner-check.sh`. Chú thích đầu file không đổi (đã nói "the scripts the ui-test job runs").

**Không chọn:** chờ Play services ổn định trước khi chạy test (đề xuất 2 của issue). Cách đó sửa `ui-test-on-emulator.sh`, cần chọn khoảng chờ trên emulator thật và mỗi lần chạy tốn thêm thời gian; test script chỉ kiểm được vòng chờ với `adb` giả. Có thể làm sau nếu dòng PB-24 còn gặp ở lần chạy lại.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `scripts/ui-test-verdict.sh` | Mục 3.1 A: `app_kills`, `killed_by_system`, `APP_CRASH_RE`, nối dòng giết app vào log của lần chạy, miễn lần đầu bị hệ thống cắt, lý do mới cho lần cuối bị giết, chú thích |
| Sửa | `.github/workflows/main-guard.yml` | Mục 3.1 B: bước Phân loại kết quả emulator ghi kết luận và lý do vào tóm tắt job |
| Sửa | `scripts/ui-test-needed.sh` | Mục 3.1 D: thêm `scripts/device-scenario.py` vào `UI_PATHS` |
| Sửa | `docs/ops/failure-playbook.md` | Mục 3.1 C: dòng PB-24 |
| Tạo | `scripts/tests/playbook/PB-24.log` | Mục 3.1 C: log thật |
| Sửa | `scripts/tests/run.sh` | Test K1 tới K13 của mục 4, thêm `scripts/device-scenario.py` vào mảng `uin_code` |

Nơi khác đọc các file này (`grep -rn` trong `scripts/`, `.github/`): `docs/ops/failure-playbook.md` được đọc bởi `failure-kind.sh` (tra dòng), `ui-test-verdict.sh` (`row_patterns`), `plan-check.py` và `push-probe.sh` (chỉ dòng `bo-qua-loai`; PB-24 là `that`, không ảnh hưởng) và test "every row has a log file", "every kind in the table is listed" (loại `that` đã có). `scripts/device-scenario.py` không đổi; test của nó không bị ảnh hưởng. `ui-test-verdict.sh` và `ui-test-needed.sh` chỉ được `main-guard.yml` và test gọi. Bit chạy của hai script giữ `100755` (test có sẵn kiểm).

File chỉ nhắc tới file của plan, không bị ảnh hưởng (`scripts/plan-check.py`, quy tắc tìm nơi đọc): plan không đổi tên job, tên bước, output `verdict`, bốn kết luận, tiền tố annotation `EMULATOR HẠ TẦNG (`, tên tệp log hay cách gọi `scripts/tests/run.sh`.

- `.github/workflows/device-session.yml`, `scripts/release.sh`, `scripts/main-guard-status.sh`, `scripts/run-check.py`: chỉ nhắc tên `main-guard.yml` hay đọc lần chạy, `paths-ignore` của nó; plan không đổi trigger, `paths-ignore` hay kết luận của workflow.
- `.github/workflows/pr-check.yml`, `scripts/local-setup.sh`, `scripts/merge-if-green.sh`: gọi hay nhắc `scripts/tests/run.sh` và `main-guard.yml`; plan chỉ thêm test vào `run.sh`, `merge-if-green.sh` vẫn không chờ `ui-test` (ADR-0043).
- `scripts/main-guard-verified.sh`: `main-guard.yml`, `scripts/ui-test-needed.sh`, `scripts/tests/run.sh` nằm trong `GATE_FILES`, nên commit của task này được `guard` kiểm đầy đủ bằng `check.sh`; script không đọc `UI_PATHS`.
- `scripts/find-breaking-commit.sh`: đọc check run `ui-test` và annotation `EMULATOR HẠ TẦNG (`; kết luận `red` của lần cuối bị giết vẫn không có tiền tố đó, như hôm nay.
- `scripts/ui-test-on-emulator.sh`: sinh `ui-test-first.log`, `logcat-first.txt`, `ui-test.log`, `logcat.txt` mà script kết luận đọc; không đổi.
- `scripts/tests/playbook/PB-23.log`: log mẫu có chữ `scripts/tests/run.sh`, chỉ là dữ liệu của test bảng tra lỗi.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm. Quyền của workflow (`permissions` chung của `main-guard.yml`) không đổi; bước sửa chỉ ghi `$GITHUB_OUTPUT`, `$GITHUB_STEP_SUMMARY` và một tệp trong thư mục làm việc
- **Thư viện và SDK:** Không thêm. Phần Python chỉ dùng thư viện chuẩn (`importlib.util`, `sys`), như `run-check.py` nạp `plan-check.py`; `python3` đã có trên runner (`row_patterns` của cùng script dùng nó)

### 3.4. Phương án dự phòng

Không có. Nạp `device-scenario.py` đã chạy thử khi viết plan (lệnh `python3 -I` với `importlib`, ra đúng dòng của gói staging, bỏ dòng của gói khác); nạp lỗi thì script quay về kết luận như trước plan (test K8).

### 3.5. Hành vi đã có bị đổi

Không sửa code Kotlin: `python3 scripts/existing-tests.py docs/features/quy-trinh/plans/T-111-ui-test-giet-theo-play-services.md` in "Không có tên nào để tìm (plan không sửa file Kotlin ngoài test)." (2026-12-09). Các câu khẳng định có sẵn của `scripts/tests/run.sh` chạm phần plan đổi:

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Lần đầu đỏ có "Process crashed" và một test đỏ, lần chạy lại xanh, là `flaky` | Vẫn `flaky` khi `logcat-first.txt` không có dòng giết app; `green` khi có (3.1 A5, A6) | `ui-test-verdict: red then green is flaky; ...` (log thiết bị `I VGL.Home: shown`), `ui-test-verdict: a failed test in Gradle's coloured format is a real first failure (flaky, red, summary line)` | Giữ nguyên: dữ liệu của hai test không có dòng `Killing` |
| Lần đầu đỏ có "Process crashed" và một test đỏ, lần chạy lại đỏ vì hạ tầng (PB-01, PB-11, PB-13, PB-15, hay 0 test kèm thiết bị hỏng), là `red` (quy tắc 2: lần đầu đỏ thật) | Vẫn `red` khi `logcat-first.txt` không có dòng giết app; `infra` khi lần đầu bị hệ thống cắt (3.1 A5, A7, đoạn cuối) | `ui-test-verdict: a real first failure stays red when the rerun fails on infrastructure` (lần đầu một test đỏ, `logcat-first.txt` là `I VGL.Home: shown`, không có dòng `Killing`) | Giữ nguyên; câu mới K13 cho trường hợp có dòng giết app (mục 8, câu 5) |
| App dừng ở lần cuối là `red` | Vẫn `red`; lý do thêm PB-24 khi lần cuối bị hệ thống cắt (3.1 A7) | `ui-test-verdict: an app that crashes at start is red` (log thiết bị không có dòng `Killing`) | Giữ nguyên |
| Danh sách trắng `INFRA_PB` là PB-01 PB-11 PB-13 PB-15 | Không đổi (PB-24 không vào danh sách) | `ui-test-verdict: INFRA_PB is PB-01 PB-11 PB-13 PB-15, each a row of the playbook` | Giữ nguyên |
| Bước `verdict` có `if: always()` và gọi `scripts/ui-test-verdict.sh "${{ steps.emulator.outcome }}"` | Như cũ, trong khối `run: |` (3.1 B) | Điểm (d) của `main-guard: ui-test runs after guard only for app code` và bản đột biến `ui-d` | Giữ nguyên: `step_text` tìm chuỗi trong mọi dòng của bước |
| `UI_PATHS` có 15 đường dẫn | Thêm `scripts/device-scenario.py` (3.1 D) | `ui-test-needed: a commit changing app code is yes` (đếm `${#uin_code[@]}`) | Câu giữ nguyên; dữ liệu `uin_code` thêm `scripts/device-scenario.py` ở commit test của bước 3 (dữ liệu chưa có phần plan thêm, ADR-0029), nên test đỏ đúng lý do trước bước 4 |
| `scripts/device-scenario.py` không thuộc `UI_PATHS` | Thuộc | `ui-test-needed: a commit without app code is no` (`uin_other` không có file này) | Giữ nguyên |

## 4. Kiểm thử

Mọi test thêm vào `scripts/tests/run.sh`, trong khối `ui-test-verdict.sh` (sau test `infra without a playbook row ...`), khối `playbook` và khối `ui-test-needed`. Dữ liệu chung, đặt ở đầu khối mới:

```bash
uv_kill() { # <package or package:process> [<dying process>]: the line of the system killing it (real line of the app)
  echo "11-26 06:12:17.912   598   631 I ActivityManager: Killing 9002:$1/u0a192 (adj 0): depends on provider com.google.android.gms/.fonts.provider.FontsProvider in dying proc ${2:-com.google.android.gms.persistent}"
}
uv_cut=('com.vglstudio.template.AppLaunchTest > appStarts_andLeavesLoading[test(AVD) - 14] FAILED'
  'Tests on test(AVD) - 14 failed: There was 1 failure(s).'
  'Test run failed to complete. Instrumentation run failed due to Process crashed.'
  '> Task :app:connectedStagingDebugAndroidTest FAILED')
uv_first_cut() { # <logcat-first.txt line>...: a first run cut like the app's, rerun green with 1 test
  uv_reset
  uv_put ui-test-first.log "${uv_cut[@]}"
  uv_put logcat-first.txt "$@"
  uv_put ui-test.log 'BUILD SUCCESSFUL in 1m'
  uv_summary 1 0
}
```

`uv_reset` dựng `applicationId = "com.vglstudio.template"`; gói của app bị giết là `com.vglstudio.template.staging`.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| Lần đầu bị giết theo Play services, chạy lại xanh: `green`, lý do nêu PB-24 và Google Play services | Test script | K1 `ui-test-verdict: a first run cut by the system killing the app with Google Play services is green, not flaky`: `uv_first_cut "$(uv_kill com.vglstudio.template.staging)"`, mong `"0 green yes yes"` từ `"$(uv success) $(uv_said PB-24) $(uv_said 'Google Play services (com.google.android.gms.persistent)')"`. Trên code hiện tại: `0 flaky no no` (đã chạy thử, mục 2) |
| Gói khác bị giết: không miễn | Test script | K2 `ui-test-verdict: another package killed with Google Play services is still flaky`: `uv_first_cut "$(uv_kill com.example.other)"`, mong `0 flaky`. Đối chứng của K1 (qua cả trước code). Đột biến đối chứng sau bước 4: trong `app_kills`, đổi điều kiện `if package == app or package.startswith(app + "."):` thành `if True:` bằng Edit, K2 phải đỏ; trả bằng `git checkout -- scripts/ui-test-verdict.sh` |
| App tự dừng cạnh dòng giết: không miễn | Test script | K3 `ui-test-verdict: the app stopping by itself next to the kill is still flaky`: `uv_first_cut "$(uv_kill com.vglstudio.template.staging)" 'E AndroidRuntime: Process: com.vglstudio.template.staging, PID: 9002'`, mong `0 flaky`. Đột biến đối chứng: xóa dòng `[[ -z "$APP_CRASH_RE" ]] || ! grep ...` của `killed_by_system` bằng Edit, K3 phải đỏ; trả bằng `git checkout --` |
| Hai test đỏ khác nhau cạnh dòng giết: không miễn | Test script | K4 `ui-test-verdict: two failed tests next to the kill are still flaky`: như K1, rồi thêm vào `ui-test-first.log` dòng `com.vglstudio.template.HomeTest > opens[test(AVD) - 14] FAILED`, mong `0 flaky`. Đột biến đối chứng: đổi `-le 1` thành `-le 9` bằng Edit, K4 phải đỏ; trả bằng `git checkout --` |
| Tiến trình con của app (`<gói>:<tên>`) bị giết cũng được miễn | Test script | K5 `ui-test-verdict: a process of the app (package:name) killed with Google Play services is green`: `uv_first_cut "$(uv_kill com.vglstudio.template.staging:remote)"`, mong `0 green`. Trên code hiện tại: `0 flaky` |
| Cả hai lần bị giết: vẫn `red` (ADR-0043), lý do nêu PB-24 | Test script | K6 `ui-test-verdict: a last run cut by the system stays red and names PB-24`: `uv_first_cut "$(uv_kill com.vglstudio.template.staging)"`, rồi chép `ui-test-first.log` thành `ui-test.log`, `logcat-first.txt` thành `logcat.txt`, `uv_summary 1 1`; mong `"0 red yes"` từ `"$(uv failure) $(uv_said PB-24)"`. Trên code hiện tại: `0 red no` (đã chạy thử) |
| Lần đầu bị giết, lần chạy lại đỏ thật: `red` | Test script | K7 `ui-test-verdict: a first run cut by the system then a real failure is red`: `uv_first_cut "$(uv_kill com.vglstudio.template.staging)"`, `ui-test.log` là `com.vglstudio.template.AppLaunchTest > launches[test(AVD) - 14] FAILED`, `logcat.txt` là `I VGL.Home: shown`, `uv_summary 3 1`; mong `0 red`. Đối chứng, qua cả trước code |
| Không nạp được `KILLED_WITH` thì không miễn, có cảnh báo | Test script | K8 `ui-test-verdict: without KILLED_WITH of device-scenario.py nothing is excused, with a warning`: chép `scripts/ui-test-verdict.sh`, `scripts/failure-kind.sh` vào `$work/uvcopy/scripts/` và `docs/ops/failure-playbook.md` vào `$work/uvcopy/docs/ops/`, ghi `$work/uvcopy/scripts/device-scenario.py` chỉ có dòng `KILLED_WITH = (`; đặt `uv_script="$work/uvcopy/scripts/ui-test-verdict.sh"` cho lần chạy này rồi trả lại; dữ liệu như K1; mong `"0 flaky yes"` từ `"$(uv success) $(uv_said 'CẢNH BÁO: không đọc được KILLED_WITH')"`. Trên code hiện tại: `0 flaky no`. Test này cũng chứng minh script đọc biểu thức từ `device-scenario.py`, không chép |
| Bảng tra lỗi có PB-24 cho log thật | Test script | K9 `playbook: PB-24 the app killed with a dying Google Play services process -> that`: `pb_head $pb_dir/PB-24.log`, mong `PB-24 that`. Test có sẵn `playbook: every row has a log file and every log file a row` đỏ ở commit test (có tệp, chưa có dòng) và xanh sau bước 4 |
| Tóm tắt job ghi kết luận và lý do | Test script | K10 `main-guard: the verdict step writes the verdict and its reason to the job summary`: lấy khối `run: |` của bước `id: verdict` bằng `step_run "$(ui_steps "$guard_wf" \| step_by_id verdict)"`, thay `${{ steps.emulator.outcome }}` bằng `success` (`${body//'${{ steps.emulator.outcome }}'/success}`), chạy bằng `bash -c` trong `$work/uvstep` có `scripts/ui-test-verdict.sh` giả (in `KẾT LUẬN green: lý do mẫu` ra stderr và `green` ra stdout, `chmod +x`), với `GITHUB_OUTPUT` và `GITHUB_STEP_SUMMARY` là tệp rỗng trong thư mục đó; mong `"verdict=green yes yes"` từ `"$(cat out) $(grep -qF 'KẾT LUẬN green: lý do mẫu' summary && echo yes \|\| echo no) $(grep -qF '### Test trên emulator: green' summary && echo yes \|\| echo no)"`. Trên code hiện tại: bước chưa có khối `run: |` nên thân rỗng, ra ` no no` |
| Commit đổi `device-scenario.py` chạy emulator | Test script | K11: test có sẵn `ui-test-needed: a commit changing app code is yes`, mảng `uin_code` thêm `scripts/device-scenario.py` (mục 3.5). Trên code hiện tại: đếm 15 trên 16 |
| Test đỏ vì câu khẳng định (instrumentation không dừng) cạnh dòng giết app: không miễn | Test script | K12 `ui-test-verdict: a failed assertion next to the kill, without a process crash, is still flaky`: `uv_first_cut "$(uv_kill com.vglstudio.template.staging)"`, rồi `uv_put ui-test-first.log 'com.vglstudio.template.AppLaunchTest > appStarts_andLeavesLoading[test(AVD) - 14] FAILED' 'java.lang.AssertionError: expected:<Home> but was:<Loading>' 'Tests on test(AVD) - 14 failed: There was 1 failure(s).' '> Task :app:connectedStagingDebugAndroidTest FAILED'` (không có dòng `Process crashed` hay `Instrumentation run failed`); mong `0 flaky`. Đối chứng, qua cả trước code (đã chạy thử 2026-12-09 trên `dda0054`: `0 flaky`). Đột biến đối chứng sau bước 4: xóa dòng `grep -qE -- "$GRADLE_CRASH_RE" <<<"$plain" \|\| return 1` của `killed_by_system` bằng Edit, K12 phải đỏ (ra `0 green`); trả bằng `git checkout -- scripts/ui-test-verdict.sh`. Dữ liệu của K1, K4, K5, K6, K8, K13 (`uv_cut`) và tệp `PB-24.log` đều có dòng `Instrumentation run failed due to Process crashed.`, nên điều kiện mới không đổi kết quả mong của chúng |
| Lần đầu bị giết, lần chạy lại đỏ vì hạ tầng: `infra` (trước plan `red`) | Test script | K13 `ui-test-verdict: a first run cut by the system then a rerun red for infrastructure (PB-01) is infra`: `uv_first_cut "$(uv_kill com.vglstudio.template.staging)"`, rồi `cp "$pb_dir/PB-01.log" "$uv_dir/ui-test.log"`, `uv_put logcat.txt "$uv_pb01"`, `uv_summary 3 1`; mong `0 infra` từ `"$(uv failure)"`. Trên code hiện tại: `0 red` ("lần đầu đỏ thật (khong-co), lần chạy lại cũng đỏ", đã chạy thử 2026-12-09 trên `dda0054`) |
| Lần chạy thật sau merge | Kiểm tra thủ công (người: lần chạy `main-guard` trên GitHub, không dựng lại được dòng giết app trên emulator) | Sau merge, người mở tóm tắt job `ui-test` của lần chạy trên commit này: có dòng `### Test trên emulator: green` và dòng `KẾT LUẬN`. Lần đầu gặp lại dòng giết app ở một app: tóm tắt ghi PB-24, không có bình luận `flaky` mới |
| Toàn bộ | Test script | `scripts/tests/run.sh` (qua `scripts/check.sh`) in `All script tests passed`; `scripts/history-refs.py` qua (không mã bài học, ticket trong script, bảng tra lỗi, tên test) |

Thứ tự commit: commit test của bước 3 gồm `scripts/tests/run.sh` (K1 tới K10, K12, K13, `uin_code`) và `scripts/tests/playbook/PB-24.log`; trước bước 4, K1, K5, K6, K8, K9, K10, K11, K13 và test "every row has a log file" đỏ, K2, K3, K4, K7, K12 xanh (đối chứng). Commit code của bước 4 gồm bốn file còn lại của mục 3.2.

**Ngoại lệ viết test trước:** chú thích trong script và workflow, cột chữ của dòng PB-24: chỉ là chữ. Lần chạy thật của `main-guard` trên GitHub (dòng kiểm tra thủ công) chỉ kiểm được sau merge.

### 4.1. Chạy thử

Không cần (E dưới 2): nạp một script Python khác bằng `importlib` đã có ở `run-check.py`; `$GITHUB_STEP_SUMMARY` đã dùng ở bảy workflow khác của repo. Đã chạy khi viết plan (2026-12-09, `origin/main` `97ab934`, thư mục tạm, không commit):

- **Đã chạy thử:** script kết luận hiện tại với log dựng từ log thật (mục 2, Bằng chứng); đoạn `python3 -I` của mục 3.1 A3 trên hai dòng `Killing` (gói `com.vglstudio.template.staging` và `com.other.app`); dữ liệu của K12 và K13 với script hiện tại (lượt sửa sau rà soát, nhánh plan `dda0054`, script tạm trong thư mục tạm, không commit): `0 flaky` và `0 red`.
- **Lệnh:** `scripts/ui-test-verdict.sh success`, `scripts/ui-test-verdict.sh failure` trong thư mục tạm; `python3 -I - scripts/device-scenario.py com.vglstudio.template <tệp>`; `python3 scripts/existing-tests.py docs/features/quy-trinh/plans/T-111-ui-test-giet-theo-play-services.md`.
- **Kết quả:** `flaky` và `red` như mục 2; đoạn Python in đúng một dòng (`com.google.android.gms.persistent` và dòng của gói staging), mã 0. Mẫu PB-24 khớp dòng cuối của tệp log ở mục 3.1 C, và `failure-kind.sh --playbook` trên tệp đó hôm nay in `khong-co`: không dòng nào của bảng hiện có khớp trước. `existing-tests.py`: như mục 3.5.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** 7. Plan sửa `.github/workflows/main-guard.yml` và script kết luận của cổng chất lượng emulator (`ui-test-verdict.sh`, `ui-test-needed.sh`). Rủi ro Cao, cần duyệt chéo.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Một bước workflow, hai script của cổng chất lượng, một dòng bảng tra lỗi, một tệp log, test |
| B. Độ rõ của yêu cầu | 1 | Issue rõ, có log thật. Còn quyết định của người về trường hợp cả hai lần bị giết (mục 8, câu 1) và trường hợp lần đầu bị cắt, lần chạy lại đỏ vì hạ tầng (mục 8, câu 5) |
| C. Khả năng kiểm chứng tự động | 1 | Mọi đường của script có test với log dựng từ log thật, có đối chứng và đột biến; bước workflow chạy được trong test với script giả. Dòng giết app thật chỉ gặp trên emulator của CI |
| D. Ảnh hưởng chéo | 2 | Miễn sai thì một lần app dừng thật ở lần đầu bị kết luận `green` và không vào issue `flaky`; mọi app nhận qua đồng bộ. Điều kiện miễn hẹp (gói của app, app không tự dừng, nhiều nhất một test đỏ, instrumentation dừng vì tiến trình chết, chỉ lần đầu); lần đầu bị cắt mà lần chạy lại đỏ vì hạ tầng thành `infra` thay vì `red` |
| E. Độ mới của kỹ thuật | 0 | `importlib` nạp script khác và `$GITHUB_STEP_SUMMARY` đều đã dùng trong repo |
| **Tổng** | 6 | **Mức: Cao (điểm chặn 7)** |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: cổng chất lượng emulator của mọi app (`ui-test-verdict.sh`, `ui-test-needed.sh`, `main-guard.yml`), bảng tra lỗi. `ui-test-verdict.sh` nay phụ thuộc `scripts/device-scenario.py`: đổi tên hay bỏ `KILLED_WITH` làm K1 đỏ trong `scripts/tests/run.sh`, nên không lọt qua PR; nạp lỗi trên CI chỉ làm mất phần miễn (K8).
- Commit này đổi `main-guard.yml` và `ui-test-verdict.sh`, nên `ui-test` chạy trên chính nó; emulator không khởi động thì kết luận `red` (rủi ro đã chấp nhận của ADR-0043, chú thích `own_job_changed`).
- Từ sau merge, mỗi commit đổi `scripts/device-scenario.py` chạy thêm khoảng 5 phút `ui-test` (mục 8, câu 3).
- Rủi ro còn lại của phần miễn: app bị hệ thống giết lúc giữa hai test, sau khi test trước đã đỏ thật vì câu khẳng định. Log Gradle khi đó có đúng một test đỏ (test trước) và vẫn có `Process crashed` (instrumentation dừng vì app bị giết), nên lần đầu được miễn và một test chập chờn thật bị mất dấu (`green` thay vì `flaky`). Script không phân biệt được thứ tự hai việc từ log hiện có; plan chấp nhận vì cần hai việc hiếm trùng nhau, và test đỏ mọi lần vẫn đỏ ở lần chạy lại nên vẫn `red` (K7); chỉ test chập chờn trong đúng lần đó bị mất dấu. Cùng trường hợp đó mà lần chạy lại đỏ vì hạ tầng (mục 8, câu 5) thì kết luận là `infra` thay vì `red`: lỗi thật của lần đầu không mở `main-broken`. Hậu quả có giới hạn: job vẫn đỏ, và chạy lại job (ADR-0043, mục 4) thì test đỏ thật lộ ra.
- Task khác có thể xung đột: PR #594 (đang mở) sửa `scripts/device-scenario.py` và `scripts/tests/run.sh`; plan này không sửa `device-scenario.py`, và sửa các khối khác của `run.sh` (khối `ui-test-verdict`, `playbook`, `ui-test-needed`). PR #595 (plan T-112, đang mở) cũng sửa `scripts/tests/run.sh`, ở khối khác; task chạy sau gộp lại khi cập nhật nhánh. Bài học L-196 (`accepted`) đề xuất tách 429 khỏi PB-09 thành dòng mới: plan làm sau lấy mã kế tiếp PB-24. L-193 cũng sửa bảng tra lỗi ở các dòng khác.
- Ở app đã tùy biến `main-guard.yml`: lần đồng bộ gộp tay bước `verdict` (`docs/ops/to-app.md`).
- Đề xuất thứ tự chạy: không phụ thuộc task nào.

## 7. Điều kiện dừng riêng

- Không thêm PB-24 vào `INFRA_PB` và không cho lần chạy cuối bị giết thành `green` hay `infra` dưới bất kỳ lý do nào: trái ADR-0043 khi chưa có ADR mới (mục 8, câu 1).
- Không chép biểu thức `KILLED_WITH` vào script kết luận. Nạp từ `device-scenario.py` không chạy được trên CI thì dừng, không chuyển sang chép. Dấu hiệu dừng: K1 hay K5 đỏ ở `pr-check` mà qua trên máy của phiên (`pr-check` và `ui-test` chạy cùng runner, nên nạp lỗi ở `pr-check` là nạp lỗi ở `ui-test`). Không dựa vào K8: K8 cố ý làm việc nạp thất bại, nên vẫn qua khi nạp hỏng. Sau merge, dòng `CẢNH BÁO: không đọc được KILLED_WITH` trong tóm tắt job `ui-test` không phải điều kiện dừng: chỉ ghi vào Cần người kiểm tra.

**Rollback.** Trước merge (các commit còn trên nhánh task): `git revert` mọi commit code trước (bước 4 và các lượt sửa sau: `scripts/ui-test-verdict.sh`, `.github/workflows/main-guard.yml`, `scripts/ui-test-needed.sh`, dòng PB-24 của `docs/ops/failure-playbook.md`), rồi tới commit test của bước 3 (`scripts/tests/run.sh`, `scripts/tests/playbook/PB-24.log`); chỉ revert commit code thì K1, K5, K6, K8 tới K11, K13 và test "every row has a log file" đỏ. Sau merge: PR là một commit squash trên nhánh chính (`merge-if-green.sh`), `git revert` một commit đó gỡ cả code lẫn test. Commit revert đổi `main-guard.yml`, nên cần token có quyền `workflow` như lúc làm (mục 8, câu 4). Không có dữ liệu, cấu hình hay issue nào phải chuyển đổi: kết luận của các lần chạy cũ giữ nguyên, lần chạy sau revert kết luận như trước plan.

## 8. Câu hỏi cho người duyệt

1. **Cả hai lần chạy đều bị giết.** ADR-0043 ghi app dừng luôn là `red` và liệt kê đủ danh sách trắng `infra`, nên plan giữ `red` (mở `main-broken`), chỉ thêm PB-24 vào lý do. Dòng PB-24 bảo phiên làm theo bước 9 như mọi `main-broken`. Play services thường chỉ khởi động lại một lần sau khi emulator khởi động, nên lần chạy lại hiếm khi gặp lại. Đề xuất: giữ như plan; gặp thật ở app thì viết ADR mới thay ADR-0043 cho phép `infra` ở trường hợp này. Xin anh xác nhận thêm cách hiểu nền của cả plan. Hiện nay script xác định "lần đầu đỏ vì hạ tầng" bằng chính danh sách trắng `INFRA_PB` (PB-01, PB-11, PB-13, PB-15): `first_real_failure` (quy tắc 2) bỏ qua lần đầu có log khớp một dòng trong danh sách đó, như với lần chạy cuối. Plan thêm một đường thứ hai nằm ngoài danh sách đó: lần đầu "bị hệ thống cắt" (đủ bốn điều của mục 2) cũng được tính là "đỏ vì hạ tầng" theo câu "lần đầu xanh hay đỏ vì hạ tầng" của ADR-0043, dù PB-24 không vào `INFRA_PB` (mục 3.1 A, bước 5). Không đồng ý cách hiểu này thì phần miễn lần đầu cần ADR mới trước.
2. **Loại của dòng PB-24.** Plan ghi `that`, vì trường hợp phiên phải làm gì là `red` theo ADR-0043; trường hợp lần đầu không cần việc gì (job xanh). Đề xuất: giữ `that`.
3. **Đường dẫn `scripts/device-scenario.py` trong `UI_PATHS`.** ADR-0043 bắt thêm mọi script mà job `ui-test` gọi, nên commit đổi `device-scenario.py` (file đổi khá thường) chạy thêm emulator. Cách khác là chép biểu thức vào script kết luận cùng một test so hai biểu thức trên cùng bộ dòng, không phải thêm đường dẫn; issue đề xuất dùng chung biểu thức. Đề xuất: nạp chung như plan.
4. **Ai làm.** Task sửa `.github/workflows/main-guard.yml`: phiên tự chạy cần token có quyền `workflow` (`scripts/push-probe.sh` ở đầu phiên); không đẩy được thì PB-14. Đề xuất: chạy trong phiên tự chạy có `push-probe.sh` qua, hay làm có người trên máy dev; anh chọn thì ghi `auto_run: false` vào ticket nếu làm có người.
5. **Lần đầu bị hệ thống cắt, lần chạy lại đỏ vì hạ tầng.** Trước plan là `red` (quy tắc 2: lần đầu đỏ thật, mở `main-broken`); sau plan là `infra` (không mở `main-broken`, chạy lại riêng job), vì lần đầu không còn là lỗi thật (cách hiểu, mục 8 câu 1; ADR-0043 dòng 47 liệt kê `Process crashed` vào `red`) nên chỉ còn lỗi hạ tầng của lần chạy lại (mục 3.1 A, đoạn cuối; K13). Cách khác: giữ `red` bằng một nhánh riêng cho lần đầu bị cắt, nhưng khi đó một lần hạ tầng hỏng hai lượt liên tiếp mở `main-broken` mà không có lỗi nào của code. Đề xuất: giữ `infra` như plan.

## 9. Quyết định duyệt

<!-- Người duyệt điền, hoặc AI ghi theo lời đồng ý trong phiên của người duyệt, nguyên văn (ADR-0048, phần C). Plan `lane: quick`: ghi "Duyệt trong phiên làm nhanh" kèm lời đồng ý. -->

- **Quyết định:** Duyệt
- **Người duyệt:** tuanldas, **duyệt chéo:** tuanldas
- **Ghi chú:** AI ghi theo lời dev tuanldas, nguyên văn: "nhận hết" (2026-12-09, trả lời các câu ở mục 8); "oke" (review trên GitHub, 2026-12-09T04:38Z); "Bạn cứ merge đi ko sao" (2026-12-09). Chủ ticket Nhật chưa duyệt; dev tuanldas quyết định merge không chờ, Nhật xác nhận sau. Đây là lệch khỏi quy tắc duyệt chéo của `docs/risk-scoring.md` (nhóm có hai dev), do dev quyết. Trả lời mục 8 theo đề xuất: câu 1, giữ `red` khi cả hai lần chạy bị giết và giữ cách hiểu nền theo ADR-0043 (lần đầu bị hệ thống cắt tính là đỏ vì hạ tầng, PB-24 không vào `INFRA_PB`); câu 2, dòng PB-24 loại `that`; câu 3, nạp chung biểu thức `KILLED_WITH`, thêm `scripts/device-scenario.py` vào `UI_PATHS`; câu 4, làm có người, ticket ghi `auto_run: false`; câu 5, lần đầu bị hệ thống cắt và lần chạy lại đỏ vì hạ tầng thì kết luận `infra`.

## 10. Nhật ký thực hiện

<!-- AI ghi khi task đã có kết quả cuối (đã merge hoặc đã dừng), trên nhánh báo cáo của phiên (auto-run.md, bước 10). Mục mới thêm vào cuối, không sửa mục cũ. -->

### Làm có người 2026-12-09, phiên bản plan 1

- **Kết quả:** merge bằng PR #598 (commit merge `54c133e`, 2026-12-09T06:55Z), khi dev tuanldas cho merge.
- **Nhánh, PR:** https://github.com/VGL-Studio/app-project-template/pull/598. Commit test `07eb5c9`, code `846f218`, sửa theo rà soát `e69c700` (test) và `fb9ba9d` (code).
- **Đã làm:** mục 3.1: `scripts/ui-test-verdict.sh` nạp `KILLED_WITH` từ `scripts/device-scenario.py`, lần đầu bị hệ thống cắt (app bị giết theo tiến trình đang chết, app không tự dừng, nhiều nhất một test đỏ, log Gradle có `Instrumentation run failed` hay `Process crashed`) không còn là lần đỏ thật: chạy lại xanh thì `green`, không ghi issue `flaky`; chạy lại đỏ vì hạ tầng thì `infra`; lần cuối bị cắt vẫn `red`, lý do nêu PB-24; nạp lỗi thì in `CẢNH BÁO`, không miễn. `.github/workflows/main-guard.yml`: bước Phân loại kết quả emulator ghi kết luận và lý do vào tóm tắt job. `scripts/ui-test-needed.sh`: `scripts/device-scenario.py` vào `UI_PATHS`. `docs/ops/failure-playbook.md`: dòng PB-24 (`that`), tệp log `scripts/tests/playbook/PB-24.log`. Không có file ngoài mục 3.2.
- **Test viết trước:** K1 tới K13 trong `scripts/tests/run.sh`, commit trước code. Trên `07eb5c9` đúng 9 test đỏ như mục 4 (K1, K5, K6, K8, K9, K10, K11, K13 và "every row has a log file and every log file a row"); K2, K3, K4, K7, K12 xanh (đối chứng). Sau `846f218`, `scripts/tests/run.sh` in `All script tests passed`. Bốn đột biến đối chứng trên `scripts/ui-test-verdict.sh` (điều kiện gói, kiểm app tự dừng, ngưỡng số test đỏ, kiểm `Process crashed`), mỗi đột biến chỉ làm đỏ đúng một test đối chứng (K2, K3, K4, K12); làm bằng công cụ sửa tệp, trả bằng `git checkout -- scripts/ui-test-verdict.sh`.
- **Rà soát độc lập:** 0 điểm chặn, 1 điểm nên sửa (đã sửa), 5 ghi chú; kết quả trong mô tả PR #598. Điểm nên sửa: bước `verdict` chạy bằng `bash -eo pipefail`, nên khi `ui-test-verdict.sh` thoát khác 0 phép gán dừng bước trước khi lý do vào log và tóm tắt job; thêm `|| true`, kết luận rỗng thì bước kết quả vẫn đỏ như trước. Test viết trước là biến thể của K10 chạy bằng `bash -eo pipefail -c`, đỏ (`' no no no'`) trước sửa, xanh sau sửa; thêm một test theo ghi chú: gói `com.vglstudio.templatex` không được miễn. Ghi chú chưa sửa: dòng A4 chỉ đổi nhãn, không có test; `sort -u` có thể đếm một test hai lần (lệch về phía `flaky`, an toàn); tệp chạy đột biến không có trong repo; `failure-kind.sh` và `failure-playbook.md` chưa vào `UI_PATHS` (có từ trước).
- **Kết quả CI:** `pr-check` của PR #598 xanh. `main-guard` trên commit merge xanh (lần chạy 48247605123, job `guard` và `ui-test`); log bước Phân loại kết quả emulator có `KẾT LUẬN green: lần chạy đầu xanh, 1 test.`
- **Lệch so với plan:** (1) K10: plan viết `${body//'${{ steps.emulator.outcome }}'/success}`; test dùng đúng dạng đó trong một phép gán, không trong ngoặc kép, để dấu nháy đơn được bỏ đúng cách; điều test kiểm không đổi. (2) Các đột biến chạy trên một tệp trích chỉ gồm khối K (cùng hàm dựng `uv_*`, `ui_steps`, `step_run`, cùng câu khẳng định) thay vì cả `scripts/tests/run.sh`, vì mỗi lần cả bộ hơn 3 phút. Ngoài ra lượt sửa theo rà soát (`e69c700`, `fb9ba9d`) thêm `|| true` ở `main-guard.yml` và hai test ngoài plan, ghi ở dòng Rà soát độc lập.
- **Việc còn lại:** kiểm tay ở mục 4 (người): mở tóm tắt job `ui-test` của lần chạy 48247605123, thấy dòng `### Test trên emulator: green` và dòng `KẾT LUẬN`; lần đầu gặp lại dòng giết app ở một app thì tóm tắt ghi PB-24, không có bình luận `flaky` mới. Chủ ticket Nhật xác nhận lần duyệt (mục 9). App nhận qua đợt đồng bộ của `scripts/template-sync.sh`; app đã tùy biến `main-guard.yml` thì gộp tay bước `verdict`.
