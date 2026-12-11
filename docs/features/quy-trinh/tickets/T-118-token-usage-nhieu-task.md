---
id: T-118
title: token-usage.py tính token khi nhiều task làm cùng lúc và chỉ ghi task của danh sách chạy
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là issue from-app #584 (app Pocawall) và bài học L-207, đề xuất (3); không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: backlog              # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # token-usage.py mark là một phần quy trình phiên (auto-run.md bước 1): điểm chặn 7, duyệt chéo
size: S
depends_on: []
sprint:
plan:
auto_run: false              # tạm thời, tới khi PR của issue #609 merge; người bỏ dòng này
created: 2026-12-10
---

# T-118: TOKEN-USAGE.PY TÍNH TOKEN KHI NHIỀU TASK LÀM CÙNG LÚC VÀ CHỈ GHI TASK CỦA DANH SÁCH CHẠY

## Mô tả

Phần token của bài học L-207 (issue `from-app` #584, app Pocawall).

- `scripts/token-usage.py mark` chỉ giữ một task đang làm. Khi bốn task làm song song, phần điều phối của phiên chính dồn vào một dòng: ở app, ước tính lệch từ 0,5 tới 4,4 lần.
- `report --run` gộp cả token của việc soạn plan song song trên cùng máy vào phiên: 27,0M, phải bỏ bằng tay.

Ticket này độc lập với T-116 và T-117, nhưng có ích nhất khi phiên chạy song song.

## Phạm vi

- `mark` nhận nhiều task đang làm cùng lúc, hoặc token của phiên con tính theo worktree hay nhánh của nó. Plan chọn một cách, kèm lý do.
- Cách dùng `mark` khi chạy song song: `mark chung` đã có (đánh dấu task xong, `scripts/token-usage.py` docstring và hằng `SHARED`). Điều đổi là phiên chính chạy `mark chung` trong lúc điều phối cả nhóm, và `mark T-NNN` khi làm việc riêng của một task (rà soát, merge, ghi nhật ký của task đó).
- Dòng `scripts/token-usage.py mark` ở bước 1 của `docs/auto-run.md` (và dòng `mark chung` khi task có kết quả cuối) viết lại theo cách trên. T-117 không sửa các dòng này.
- `report --run` chỉ ghi task có trong danh sách chạy `docs/runs/<id>.md`; dòng của task khác in cảnh báo, không vào CSV. Không có tệp đó, như mã của đường làm nhanh `QUICK-YYYYMMDD-T-NNN` (`docs/ops/token-usage.md` mục 3), thì chỉ giữ task nằm trong mã; mã không có tệp và không chứa mã task thì giữ hành vi cũ, in cảnh báo. Có test cho cả ba trường hợp.
- Báo cáo ghi tổng của nhóm so với tổng ước tính.
- `docs/ops/token-usage.md` cập nhật. Test trong `scripts/tests/run.sh`.

**Không bao gồm:**

- Nhận dòng `Task:` khi tin đầu của transcript phiên con do môi trường chèn (L-210, issue #609): PR riêng, làm trước. Ticket ghi `auto_run: false` và ở `backlog` tới khi PR đó merge; plan của ticket này viết trên code đã có sửa đó.

## Rủi ro sơ bộ

Cao: `scripts/token-usage.py mark` là một phần của quy trình phiên tự chạy (`docs/auto-run.md` bước 1, và dòng `mark chung` khi task xong), nên chạm điểm chặn 7 của `risk-scoring.md`, cần duyệt chéo. `token_estimate` của plan sau dựa vào số này; `plan-check.py` chỉ đọc `token_estimate` để cảnh báo khi thiếu hay sai dạng, không chặn task.

## Định nghĩa hoàn thành

- [ ] `mark`, `report --run` làm như phạm vi trên, có test.
- [ ] `docs/ops/token-usage.md` và các dòng `mark` của `docs/auto-run.md` khớp script.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
