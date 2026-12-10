---
id: T-118
title: token-usage.py tính token khi nhiều task làm cùng lúc và chỉ ghi task của danh sách chạy
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là issue from-app #584 (app Pocawall) và bài học L-207, đề xuất (3); không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: ready                # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: medium                 # script số liệu, không chặn phiên; đọc lại plan-check.py nếu nó dùng token_estimate
size: S
depends_on: []
sprint:
plan:
auto_run:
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
- `mark chung` khi phiên chính điều phối cả nhóm.
- `report --run` chỉ ghi task có trong danh sách chạy; dòng của task khác in cảnh báo, không vào CSV.
- Báo cáo ghi tổng của nhóm so với tổng ước tính.
- `docs/ops/token-usage.md` cập nhật. Test trong `scripts/tests/run.sh`.

**Không bao gồm:**

- Nhận dòng `Task:` khi tin đầu của transcript phiên con do môi trường chèn (L-210, issue #609): PR riêng, làm trước. Plan của ticket này viết trên code đã có sửa đó.

## Rủi ro sơ bộ

Trung bình: chỉ đổi script số liệu và tài liệu của nó, không chặn phiên, nhưng `token_estimate` của plan sau dựa vào số này. Không chạm điểm chặn của `risk-scoring.md` mục 1.

## Định nghĩa hoàn thành

- [ ] `mark`, `report --run` làm như phạm vi trên, có test.
- [ ] `docs/ops/token-usage.md` khớp script.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
