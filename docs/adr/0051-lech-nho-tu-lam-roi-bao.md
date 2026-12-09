---
id: ADR-0051
title: Phiên tự chạy tự làm các lệch nhỏ L1 tới L13 và tự bỏ qua loại task mà môi trường không làm được, rồi báo người sau; ở app, ngân sách kịch bản emulator đặt trong tệp chỉ của app
status: proposed             # proposed | accepted | superseded
origin: template             # template: quy tắc từ dự án mẫu, app không sửa | app: quyết định riêng của app
date: 2026-12-09
deciders: [tuanldas]
supersedes: ADR-0032, ADR-0050  # ADR hợp nhất (ADR-0044, mục 4): chép mọi quy tắc của hai ADR, chỉ đổi L1 (chỗ đặt ngân sách kịch bản)
superseded_by:
---

# ADR-0051: PHIÊN TỰ CHẠY TỰ LÀM CÁC LỆCH NHỎ L1 TỚI L13 VÀ TỰ BỎ QUA LOẠI TASK MÀ MÔI TRƯỜNG KHÔNG LÀM ĐƯỢC, RỒI BÁO NGƯỜI SAU; Ở APP, NGÂN SÁCH KỊCH BẢN EMULATOR ĐẶT TRONG TỆP CHỈ CỦA APP

Nguồn: ADR-0032 (app camera-pose, ADR-1005 và ticket T-067 của app, bài học L-112) và ADR-0050 (L11, L12 từ ADR-0033; L13 từ app camera-pose, issue #530, bài học L-190). Phần đổi của L1 từ app Pocawall, issue #591 của dự án mẫu, PR #594.

## Bối cảnh

ADR-0032 liệt kê mười lệch nhỏ L1 tới L10 mà phiên tự làm rồi báo, cùng việc tự bỏ qua loại task mà môi trường không làm được (L8). ADR-0050 thêm L11, L12, L13 vào danh sách đó. Bối cảnh của từng mục ở hai ADR đó; ADR này chép nguyên quy tắc của chúng, chỉ đổi L1.

**L1 đặt ngân sách ở file của dự án mẫu.** L1 dặn nâng giá trị mặc định của `DEVICE_SCENARIOS_BUDGET` ở `scripts/device-scenario.py`, `scripts/device-session.sh` và `docs/ops/test-sessions.md`. Ở app, ba file này là file của dự án mẫu (`docs/ops/to-app.md`, mục 2). App Pocawall đã nâng 600 thành 1600 giây ở cả ba. Đợt đồng bộ dự án mẫu xung đột ở đúng các dòng đó, và cách gộp "lấy bản mẫu" trả ngân sách về 600: kịch bản của app hết giờ. camera-pose (1500 giây) gặp cùng việc.

**Chỗ đặt mới.** Dự án mẫu thêm tệp chỉ app có, `scripts/device-scenarios-app.conf`, đọc bằng `scripts/device-scenario.py budget`; `scripts/device-session.sh scenarios` dùng đúng số đó cho trình chạy và cho `timeout` bên ngoài. Tệp không có trong dự án mẫu, nên đồng bộ không bao giờ ghi đè nó. L1 phải dẫn tới chỗ đó, không tới ba file của mẫu.

ADR-0044, mục 4, yêu cầu ADR mới sửa một phần một ADR chưa `superseded` thì hợp nhất. ADR-0050 bổ sung danh sách của ADR-0032 và dòng quy tắc của nó nhắc mã ADR-0032, nên khi ADR-0032 bị thay thì danh sách lệch nhỏ cũng hợp nhất vào một ADR: ADR này thay cả ADR-0032 và ADR-0050, giữ nguyên mã L1 tới L13.

## Quyết định

**1. Lệch nhỏ phiên được tự làm, không cần plan phiên bản mới.** Mỗi lệch ghi vào mục "Quyết định AI đã tự làm" của báo cáo phiên (quyết định 4). Chỉ các mục sau:

- **L1. Ngân sách kịch bản.** Sau khi thêm hay bật tệp kịch bản của task, tổng theo công thức của `docs/ops/test-sessions.md` mục 5 (tổng `timeout:` của các tệp, cộng 80 giây mỗi tệp) vượt `DEVICE_SCENARIOS_BUDGET`. Khi đó nâng ngân sách lên tổng đó, làm tròn lên hàng trăm, trong PR của task đó, ở chỗ của quyết định 2:
  - ở dự án mẫu: `DEFAULT_BUDGET` của `scripts/device-scenario.py`, cùng số mặc định ghi ở chú thích đầu `scripts/device-session.sh` và ở `docs/ops/test-sessions.md` mục 5, Hạn chót;
  - ở app: dòng `DEVICE_SCENARIOS_BUDGET=<số giây>` của `scripts/device-scenarios-app.conf`, tạo tệp nếu chưa có. Không sửa mặc định trong file của dự án mẫu.

  Trần: (`timeout-minutes` của job trong `device-session.yml` trừ 20) × 60 trừ 120 giây, làm tròn xuống hàng trăm; 20 phút để dựng emulator và build, 120 giây là phần `device-session.sh` cộng thêm cho trình chạy. Tổng vượt trần thì nâng tới trần và ghi vào Cần người kiểm tra. Kiểm: `python3 scripts/device-scenario.py budget` in số mới.
- **L2. `need` thành `wait` khi môi trường đã có thiết bị.** Một dòng `need` trong tệp kịch bản chỉ để bỏ qua khi máy thiếu một thiết bị (camera, máy gập), mà emulator của CI đã có thiết bị đó nhờ một task đã merge. Khi đó đổi thành `wait` cùng bộ chọn và thời gian, trong PR của task thêm thiết bị hay của task sau trong cùng phiên; chạy `scripts/device-scenario.py check` cho tệp đó. Cần bằng chứng emulator có thiết bị: một lần `device-session` xanh có thiết bị đó sau khi task thêm thiết bị merge, hay lần chạy thử thật ghi ở mục 4.1 của plan task đó. Ghi số lần chạy vào mục Quyết định AI đã tự làm. Không có bằng chứng thì giữ `need`.
- **L3. Mốc tài liệu và mã dời chỗ.** Dòng, mục hay đoạn code mà plan dẫn đã dời, vì task trước trong phiên hay vì đồng bộ dự án mẫu. Chỉ là L3 khi mọi dòng `-` của từng khối (hunk) của plan có nguyên văn ở chỗ mới; chỉ dòng ngữ cảnh và số dòng được khác. Khối chỉ có dòng `+`: dòng ngữ cảnh ngay trên và ngay dưới (hay tiêu đề của mục chứa khối) phải có nguyên văn ở chỗ mới. Khi đó đặt đúng các dòng `+` của plan vào chỗ mới (`git apply -3`, hay bằng tay nếu `-3` không áp được), không đổi chữ nào của chúng. Một dòng `-` hay dòng ngữ cảnh đó không còn nguyên văn (task trước đã sửa nó) thì không phải L3: không tự hòa hai thay đổi, dừng theo điều kiện 3 của `risk-scoring.md` mục 4. Nhật ký plan ghi từng khối dời chỗ và kết quả `git apply -3`.
- **L4. Test viết trước khác kỳ vọng của plan ở bước 3.**
  - (a) Plan ghi test "qua ngay" mà test thất bại. Là L4 khi thông báo thất bại chỉ vào đúng phần plan thêm (khóa, hàm, hành vi mới), và test qua sau bước 4 mà không sửa test. Giữ test, ghi nguyên văn thông báo vào nhật ký. Một test đối chứng thất bại vì hành vi cũ hỏng thì không phải L4: đó là lỗi của code hay của khung rỗng, sửa code.
  - (b) Plan ghi test sẽ thất bại mà test qua ngay. Thêm bước đối chứng (ghi rồi đọc lại, dữ liệu đúng cạnh dữ liệu sai) hay kiểm bằng đột biến, không đổi điều test kiểm. Chỉ là L4 khi test đã chặt lại thất bại đúng lý do trên khung rỗng, hay một đột biến (tạm bỏ dòng code mới) làm nó thất bại; ghi kết quả vào nhật ký. Không được thì không phải L4: dừng theo điều kiện 8 của `risk-scoring.md` mục 4, hay điều kiện 3 khi hành vi đã có từ trước.
- **L5. Chi tiết công cụ bắt buộc.** ktlint, Android Lint hay trình biên dịch buộc đổi cách viết mà không đổi hành vi hay điều test kiểm: tách biến hay hàm, đổi `public` thành `internal`, hằng thay cho file rỗng, đổi dạng khối của lambda, ngắt dòng. Không phải L5: thêm `@Suppress`, thêm hay sửa lint baseline, sửa `.editorconfig` hay luật ktlint.
- **L6. Tệp sinh ra.** Chỉ hai script: `scripts/foundation.py` (commit `docs/foundation.md` khi test đòi tệp khớp) và `scripts/status.py` (trang không vào git). Không phải L6: ảnh chuẩn screenshot (chỉ ghi lại khi plan cho phép, `CLAUDE.md`), `design/review/` (theo `docs/auto-run.md` bước 5).
- **L7. Sổ bài học đã ghi.** Plan bảo sửa dòng Áp dụng của một bài học mà dòng đó đã ghi đúng: không sửa, ghi nhật ký.
- **L8. Bỏ qua loại task mà môi trường không làm được.** Một lỗi khớp dòng loại `bo-qua-loai` của `docs/ops/failure-playbook.md` (ví dụ PB-14: lệnh đẩy bị từ chối vì thiếu quyền `workflow`). Khi đó giữ task đang làm theo `docs/auto-run.md` mục Khi không đẩy được. Bỏ qua mọi task còn lại mà lệnh `scripts/plan-check.py --touches <tiền tố> <plan>` của dòng đó trả mã 0 (chỉ hàng của bảng mục 3.2 được tính, không tính chữ). Làm tiếp các task khác, không kết thúc phiên. Soạn danh sách chạy nháp cho các task bị bỏ qua. Task phụ thuộc task bị bỏ qua cũng bị bỏ qua như thường.
- **L9. Điểm nên sửa của rà soát:** theo ADR-0029 quyết định 3 và `docs/auto-run.md` bước 6 (gồm kiểm bằng đột biến). Mục này chỉ nhắc để mọi lệch có một chỗ ghi chung.
- **L10. Mã kế tiếp đã có người dùng.** Mã mà plan định tạo (dòng `PB-NN`, bài học `L-NNN`, ADR, phản hồi `FB-...`, ticket) đã bị một task trước trong phiên hay một PR khác dùng. Khi đó lấy mã kế tiếp còn trống và sửa mọi chỗ dẫn mã đó trong cùng PR, kể cả tên tệp (ví dụ `scripts/tests/playbook/PB-NN.log`) và test.
- **L11. Test chỉ đỏ vì máy chạy thiếu cấu hình chung.** Một test (của task hay test có sẵn) qua trên máy này mà đỏ trên máy khác (runner của CI, môi trường cloud, máy dev), chỉ vì máy đó thiếu hay đặt khác một cấu hình chung, ví dụ cấu hình git toàn cục, nhánh mặc định, `JAVA_HOME`, `ANDROID_HOME`, `TMPDIR`, múi giờ (`TZ`), ngôn ngữ (locale mặc định của JVM hay của máy). Khi đó sửa phần dựng của chính test đang đỏ cho nó tự đặt cấu hình cần (`git init -b main`, `git -c user.name=... -c user.email=...`, `${TMPDIR:-/tmp}`, đặt biến môi trường, múi giờ hay locale trong test và trả lại sau test). Không sửa phần dùng chung của `scripts/tests/run.sh` (đầu tệp, hàm và bản giả dùng chung), `scripts/tests/app.sh` hay bộ chạy test. Chỉ là L11 khi đủ ba điều:
  - tái hiện được lỗi trên máy của phiên bằng cách bỏ hay đổi cấu hình đó (`GIT_CONFIG_GLOBAL=/dev/null <lệnh>`, `env -u JAVA_HOME <lệnh>`, `TZ=Asia/Tokyo <lệnh>`), và test qua sau khi sửa với cùng lệnh đó; với test có sẵn, lỗi phải tái hiện được trên nhánh chính sạch (chưa có thay đổi của task), để chắc lỗi do máy chứ không do task;
  - câu khẳng định và giá trị mong đợi không đổi, không bỏ bước nào của test;
  - với test của task: đột biến bỏ code mới vẫn làm test thất bại. Test có sẵn không có điều kiện này; điều kiện tái hiện trên nhánh chính sạch ở trên thay cho nó.

  Không phải L11: sửa câu khẳng định hay giá trị mong đợi, bỏ bước của test, sửa code đang được kiểm cho test qua, thêm cấu hình vào workflow CI (`.github/` vẫn là file "Không được làm" của `CLAUDE.md`) hay vào script dựng môi trường (`scripts/cloud-setup.sh`, `scripts/local-setup.sh`) thay cho sửa test.
- **L12. Điểm nên sửa chỉ về chú thích hay định dạng.** Rà soát độc lập xếp nên sửa một điểm mà phần sửa chỉ đổi chú thích (KDoc, chú thích `//` trong code, chú thích trong script) hay định dạng (xuống dòng, thụt lề), trong file của mục 3.2 hay phần ngoài mục 3.2 được phép theo ADR-0029. Khi đó sửa mà không cần test viết trước. Chỉ là L12 khi:
  - `git diff -w` của phần sửa chỉ có dòng chú thích, hay chỉ khác khoảng trắng và chỗ xuống dòng;
  - `scripts/check.sh` vẫn qua sau khi sửa.

  Không phải L12: đổi chữ hiển thị cho người dùng, nội dung log, tên lớp, hàm hay biến, chú thích `@Suppress` hay luật lint, bất kỳ dòng code chạy nào; sửa chú thích ở file ngoài phạm vi được phép. Các điểm đó theo luật Nên sửa như cũ.
- **L13. Điểm nên sửa chỉ về nội dung tài liệu.** Rà soát độc lập xếp nên sửa một điểm chỉ về nội dung của một file Markdown trong `docs/`, file đó có trong mục 3.2 của plan hay là phần ngoài mục 3.2 được phép theo ADR-0029. Khi đó sửa mà không cần test viết trước. Chỉ là L13 khi đủ bốn điều:
  - phần sửa chỉ chạm file Markdown đó trong `docs/` (`git diff --stat` của phần sửa không có code, test, script, cấu hình hay chữ trong `res/`);
  - phần sửa không đổi điều plan đã duyệt nói: chỉ làm rõ hơn, sửa thứ tự, hay sửa chỗ sai so với code của task hay so với plan; phiên chỉ ra được câu của plan (hay chỗ của code) mà phần sửa dựa vào;
  - file không thuộc phần loại trừ dưới đây;
  - `scripts/check.sh` vẫn qua sau khi sửa.

  Không phải L13, theo luật Nên sửa như cũ:
  - spec `confirmed`, plan `approved`, ADR `accepted`, vì nội dung đã duyệt chỉ đổi bằng mục mới hay bản thay thế (`docs/CLAUDE.md`, mục Những điều không được làm);
  - tài liệu quy tắc chung của quy trình: file Markdown thuộc loại "Của dự án mẫu, app không sửa" hay "Cả hai cùng sửa" của `docs/ops/to-app.md`, mục 2 (`CLAUDE.md`, `docs/CLAUDE.md`, `docs/auto-run.md`, `docs/risk-scoring.md`, `docs/templates/`, file của `docs/ops/` có ở dự án mẫu, `.claude/skills/`, ADR `origin: template`) và file `README.md` hướng dẫn mà ADR-0044, mục 1 tính là tài liệu quy tắc (`docs/README.md`, `README.md` của `docs/runs/` và `docs/test-sessions/`), vì mọi phiên sau đọc chúng như quy tắc và dự án mẫu đồng bộ chúng về mọi app;
  - trang do script sinh ra (`docs/foundation.md`, `docs/STATUS.md`, `docs/remote-config-keys.md`), vì chúng được sửa qua nguồn;
  - phần sửa đổi điều plan nói, thêm bước hay quy tắc mới, hay mâu thuẫn với plan, spec hay một test của plan (ghi vào báo cáo kèm phương án để người quyết).

**2. Chỗ đặt ngân sách kịch bản emulator.** `DEVICE_SCENARIOS_BUDGET` (giây, cho cả lượt kịch bản của `scripts/device-session.sh scenarios`) lấy theo thứ tự:

- biến môi trường `DEVICE_SCENARIOS_BUDGET`, khi có, thắng giá trị trong tệp;
- không có biến thì dòng `DEVICE_SCENARIOS_BUDGET=<số giây>` của `scripts/device-scenarios-app.conf`. Tệp chỉ app có, dự án mẫu không có, nên không bao giờ bị đồng bộ hay ghi đè (`docs/ops/to-app.md`, mục 2 và 6). Dạng như `scripts/runners-app.conf`: dòng `KHÓA=giá trị`, dòng `#` và dòng trống, chỉ một khóa, ghi một lần, đọc chứ không chạy;
- không có tệp thì mặc định của dự án mẫu (`DEFAULT_BUDGET` của `scripts/device-scenario.py`).

`scripts/device-scenario.py budget` là chỗ đọc duy nhất, in số giây sẽ dùng; `scripts/device-session.sh scenarios` gọi nó một lần và dùng đúng số đó cho trình chạy và cho `timeout` bên ngoài. Giá trị sai (trong tệp: không phải số nguyên dương, khóa lạ, khóa ghi hai lần, dòng sai dạng; biến môi trường: không phải số nguyên không âm) thì in lỗi nêu tệp, dòng và khóa, dừng trước bước đầu, không chạy với giá trị khác. App không sửa mặc định trong file của dự án mẫu để đặt ngân sách riêng.

**3. Phiên không được tự làm, dù lệch nhỏ.** Các việc sau vẫn theo điều kiện dừng của `risk-scoring.md` mục 4 và `CLAUDE.md`:

- thêm quyền, thư viện hay SDK; thêm hay đổi vị trí quảng cáo, sự kiện phân tích, dữ liệu gửi đi;
- chạm cấu hình production, `scripts/release.sh`, `app/src/staging/google-services.json`;
- sửa file trong mục "Không được làm" của `CLAUDE.md` mà plan chưa nêu (`.github/`, `scripts/check.sh`, `scripts/merge-if-green.sh`, `build-logic/`, `gradle/libs.versions.toml`);
- đổi spec, thiết kế đã duyệt hay câu trả lời của người ở mục 8, 9 của plan;
- làm yếu test: xóa test hay câu khẳng định, nới phép so sánh, thêm `@Ignore`, đổi điều test kiểm, ghi lại ảnh chuẩn screenshot ngoài plan;
- đóng, sửa hay bình luận issue `main-broken`; merge bằng cách khác `scripts/merge-if-green.sh`;
- đẩy lại một lệnh bị từ chối dưới dạng khác (đổi tên nhánh, gọi API tạo ref, giao cho phiên khác).

**4. Báo sau.** Báo cáo phiên có mục "Quyết định AI đã tự làm" (mẫu `docs/templates/run.md`), mỗi dòng một quyết định: task, loại (`ADR-0051/L1` tới `ADR-0051/L13`, ADR-0029, ADR-0031, phương án dự phòng, bỏ qua task), quyết định, lý do, cách hoàn tác. Cách hoàn tác của L13 là hoàn tác commit sửa tài liệu (`git revert <commit>`) hay viết lại câu cũ. Mục Cần người kiểm tra luôn có dòng `- [ ] Quyết định AI đã tự làm: <N>, xem mục trên`, hoặc "Không có". Trang tiến độ (`scripts/status.py`) hiện dòng đó cho người khi có quyết định, bỏ qua khi "Không có". Nhật ký plan ghi lệch ở dòng "Lệch so với plan" như cũ, kèm mã.

**5. Rà soát độc lập kiểm lệch.** Ở bước 6, phiên rà soát nhận danh sách lệch L1 tới L7, L10 và L11 của task (với L3 cả `diff` của plan và `diff` thật; với L11 lệnh tái hiện và kết quả trước, sau khi sửa). Nó xét mỗi lệch có đúng mục của quyết định 1 không. L12 và L13 là phần sửa của một điểm nên sửa, nên đi qua vòng rà soát lại của `docs/auto-run.md` bước 6 như mọi phần sửa điểm nên sửa, cùng giới hạn lần sửa của từng điểm và số vòng rà soát lại của task. Vòng đó nhận thêm `git diff -w` của phần sửa với L12; `git diff` của phần sửa cùng câu của plan (hay chỗ của code) mà phần sửa dựa vào với L13. Lệch ngoài danh sách, lệch không đủ điều kiện của mục mình, hay vi phạm quyết định 3 là mức chặn. L8 (bỏ qua task) là quyết định của phiên, không thuộc một task; L9 do chính rà soát nêu.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| ADR hợp nhất thay ADR-0032 và ADR-0050; L1 nâng ngân sách ở `scripts/device-scenarios-app.conf` khi ở app (đã chọn) | Ngân sách của app không mất khi đồng bộ; một ADR cho cả danh sách lệch nhỏ (ADR-0044, mục 4); mã L1 tới L13 giữ nguyên | Phải đổi mọi dẫn chiếu tới ADR-0032 và ADR-0050 trong tài liệu quy tắc và script |
| ADR hợp nhất chỉ thay ADR-0032, giữ ADR-0050 | Ít chữ chép lại | Dòng quy tắc của ADR-0050 (`accepted`, không sửa được) nhắc mã ADR bị thay; danh sách lệch nhỏ vẫn nằm ở hai ADR |
| Giữ L1, app sửa ba file của mẫu | Không đổi quy tắc | Xung đột mỗi đợt đồng bộ; "lấy bản mẫu" trả ngân sách về 600, kịch bản của app hết giờ |
| Khóa ngân sách trong `scripts/runners-app.conf` | Không thêm tệp | Tệp đó chỉ dành cho app chọn mô hình runner khác ADR-0042, ba script đọc nó từ chối khóa lạ; app theo ADR-0042 phải tạo tệp runner chỉ để đặt ngân sách |

## Hệ quả

- **Tích cực:**
  - Ít plan phiên bản mới chỉ vì mốc dời chỗ; ít câu hỏi trước phiên về ngân sách kịch bản.
  - Ngân sách riêng của app nằm trong tệp chỉ của app, giữ qua mọi đợt đồng bộ.
  - Một lỗi môi trường chỉ chặn đúng loại task bị ảnh hưởng, phần còn lại của danh sách vẫn chạy.
  - Phiên không dừng hay sửa rộng khi test chỉ đỏ vì máy khác cấu hình; điểm nên sửa về chú thích, hay về câu chữ của tài liệu riêng của task, được sửa ngay trong PR của task.
  - Người thấy mọi quyết định tự làm ở một chỗ, kèm cách hoàn tác.
- **Phải chấp nhận:**
  - Lệch nhỏ lên nhánh chính trước khi người xem; phần dựng của test, chú thích và câu chữ của tài liệu ngoài phần loại trừ cũng vậy.
  - Thêm một mục trong báo cáo và một việc cho phiên rà soát (kiểm lệnh tái hiện của L11, `git diff -w` của L12, `git diff` và câu của plan của L13).
  - Ở dự án mẫu, gần như mọi tài liệu trong `docs/` thuộc phần loại trừ của L13, nên L13 chủ yếu dùng ở app.
  - Mỗi app có ngân sách riêng tạo `scripts/device-scenarios-app.conf` một lần, trong PR đồng bộ có thay đổi này.
- **Việc AI phải tuân thủ:** chỉ tự làm các lệch nhỏ L1 tới L13 của quyết định 1 mà không cần plan phiên bản mới; ngân sách kịch bản nâng tới tổng theo công thức làm tròn lên hàng trăm, không quá trần tính từ `timeout-minutes` của `device-session.yml`, trong PR của task làm tổng vượt; ở dự án mẫu nâng `DEFAULT_BUDGET` của `scripts/device-scenario.py` cùng số mặc định ghi ở `scripts/device-session.sh` và `docs/ops/test-sessions.md`, ở app nâng dòng `DEVICE_SCENARIOS_BUDGET` của `scripts/device-scenarios-app.conf` (tạo tệp nếu chưa có), không sửa mặc định trong file của dự án mẫu; ngân sách lấy từ biến môi trường `DEVICE_SCENARIOS_BUDGET` khi có, không có thì từ `scripts/device-scenarios-app.conf`, không có tệp thì mặc định của dự án mẫu (`DEFAULT_BUDGET` của `scripts/device-scenario.py`); giá trị sai thì dừng trước bước đầu và nêu tệp, dòng, khóa, không chạy với giá trị khác; `need` chỉ đổi thành `wait` khi có bằng chứng emulator đã có thiết bị nhờ task đã merge; mốc dời chỗ chỉ khi mọi dòng `-` của plan (khối chỉ có dòng `+`: dòng ngữ cảnh trên, dưới hay tiêu đề mục) có nguyên văn ở chỗ mới, đặt các dòng `+` không đổi chữ, không thì dừng theo điều kiện 3; test viết trước qua ngay chỉ được làm tiếp khi test chặt lại hay một đột biến làm nó thất bại, không thì dừng theo điều kiện 8; không dùng `@Suppress`, lint baseline hay sửa `.editorconfig` thay cho L5; tệp sinh ra chỉ của `scripts/foundation.py`, `scripts/status.py`; mã kế tiếp đã có người dùng thì lấy mã sau và sửa mọi chỗ dẫn trong cùng PR; lỗi khớp dòng `bo-qua-loai` của bảng tra lỗi thì bỏ qua mọi task còn lại mà lệnh `scripts/plan-check.py --touches` của dòng đó trả mã 0, làm tiếp các task khác, không kết thúc phiên, soạn danh sách chạy nháp cho task bị bỏ qua; L11 chỉ sửa phần dựng của chính test đang đỏ cho nó tự đặt cấu hình chung mà máy chạy thiếu hay đặt khác (ví dụ git toàn cục, nhánh mặc định, `JAVA_HOME`, `ANDROID_HOME`, `TMPDIR`, múi giờ, ngôn ngữ; danh sách không đóng), khi tái hiện được lỗi bằng cách bỏ hay đổi cấu hình đó, câu khẳng định và giá trị mong đợi không đổi, không bỏ bước của test, với test của task đột biến bỏ code mới vẫn làm test thất bại, với test có sẵn lỗi tái hiện được trên nhánh chính sạch; L11 không sửa phần dùng chung của `scripts/tests/run.sh`, `scripts/tests/app.sh` hay bộ chạy test; L11 không sửa câu khẳng định, không sửa code đang được kiểm, không thêm cấu hình vào workflow CI hay script dựng môi trường thay cho sửa test; L12 sửa điểm nên sửa không cần test viết trước chỉ khi `git diff -w` của phần sửa chỉ có chú thích hay khoảng trắng và chỗ xuống dòng, trong file của mục 3.2 hay phần ngoài mục 3.2 được phép theo ADR-0029, và `scripts/check.sh` vẫn qua; L12 không đổi chữ hiển thị, nội dung log, tên trong code hay dòng code chạy; L13 sửa điểm nên sửa không cần test viết trước chỉ khi điểm chỉ về nội dung một file Markdown trong `docs/` của mục 3.2 hay phần ngoài mục 3.2 được phép theo ADR-0029, phần sửa chỉ chạm file đó, không đổi điều plan đã duyệt nói (chỉ làm rõ, sửa thứ tự, sửa chỗ sai so với code hay plan) và `scripts/check.sh` vẫn qua; L13 không áp cho spec `confirmed`, plan `approved`, ADR `accepted`, trang sinh ra, hay file Markdown thuộc loại "Của dự án mẫu, app không sửa" hay "Cả hai cùng sửa" của `docs/ops/to-app.md` mục 2, hay file `README.md` hướng dẫn mà ADR-0044, mục 1 tính là tài liệu quy tắc (`docs/README.md`, `README.md` của `docs/runs/` và `docs/test-sessions/`); L12 và L13 theo cùng giới hạn lần sửa và vòng rà soát lại như mọi điểm nên sửa; không tự thêm quyền, thư viện, SDK, quảng cáo, sự kiện phân tích, không chạm production, không đổi spec, thiết kế hay câu trả lời của người, không làm yếu test, không đẩy lại lệnh bị từ chối dưới dạng khác; mỗi quyết định tự làm ghi vào mục "Quyết định AI đã tự làm" của báo cáo (task, loại, quyết định, lý do, cách hoàn tác), và mục Cần người kiểm tra luôn có dòng `- [ ] Quyết định AI đã tự làm: <N>`; rà soát độc lập xét mỗi lệch L1 tới L7, L10, L11 kèm lệnh tái hiện của L11, xét L12 ở vòng rà soát lại của điểm nên sửa kèm `git diff -w`, xét L13 ở vòng đó kèm `git diff` của phần sửa và câu của plan mà phần sửa dựa vào; lệch ngoài danh sách hay không đủ điều kiện của mục mình là mức chặn.
