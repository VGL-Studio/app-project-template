---
id: T-117
title: Phiên tự chạy làm các task của một nhóm song song bằng nhiều phiên con
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là issue from-app #584 (app Pocawall) và bài học L-207, đề xuất (2); không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: backlog              # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # quy trình phiên tự chạy: điểm chặn 7, duyệt chéo
size: M
depends_on: [T-116, T-118]
sprint:
plan:
auto_run:
created: 2026-12-10
---

# T-117: PHIÊN TỰ CHẠY LÀM CÁC TASK CỦA MỘT NHÓM SONG SONG BẰNG NHIỀU PHIÊN CON

## Mô tả

Phần thực thi của bài học L-207 (issue `from-app` #584, app Pocawall). Pocawall đã làm song song hai lần mà không có quy tắc, và hai phiên quyết khác nhau về thứ tự merge. Một lần bốn phiên con làm bước 3 cùng lúc, merge theo thứ tự danh sách, `main-guard` xanh, cả danh sách khoảng 22 giờ. Ticket này viết quy tắc để phiên làm song song các task mà danh sách chạy đã xếp vào cùng một nhóm (T-116).

## Phạm vi

`docs/CLAUDE.md` mục Trong phiên tự chạy, và `docs/auto-run.md` (mục Giao bước 3 đến 5, bước 1 và 9):

- Chỉ làm song song nhóm mà danh sách chạy ghi, ở chỗ mà câu trả lời 5 của T-116 chọn (frontmatter, cột của bảng mục 1, hay mục Lý do của thứ tự chạy). Người duyệt duyệt cả nhóm; phiên không tự lập nhóm.
- Số phiên con cùng lúc tối đa theo câu trả lời 4 của T-116.
- Mỗi phiên con một worktree, một nhánh, một `push-on-commit.sh`.
- Máy chạy Gradle thì chỉ một phiên con chạy Gradle một lúc, và không chạy `check.sh` nền. Quy tắc mỗi lúc một lệnh Gradle đã có ở mục Giao bước 3 đến 5; plan ghi cách xếp lượt.
- Mỗi task rà soát độc lập riêng.
- Merge theo thứ tự danh sách: `merge-if-green.sh --update` trước task sau.
- Issue `main-broken` hay `env-broken` dừng cả nhóm.
- Báo cáo phiên ghi nhóm đã chạy song song và thời gian so với chạy lần lượt. Đây là đề xuất của ticket này, nguồn (#584) không nêu.
- Cân nhắc một ADR của dự án mẫu cho việc đổi từ "làm lần lượt từng task" sang cho phép làm song song (app nguồn ghi việc này bằng một ADR riêng, ADR-1006 của Pocawall). Plan quyết có viết ADR không, ghi lý do; có ADR thì chạy `scripts/foundation.py` để sinh lại `docs/foundation.md`.

**Không bao gồm:**

- Chia nhóm và kiểm dấu nhóm: T-116.
- Số token theo task khi nhiều task cùng làm, kể cả dòng `scripts/token-usage.py mark` ở bước 1 của `docs/auto-run.md`: T-118 sửa dòng đó, ticket này không sửa.

## Rủi ro sơ bộ

Cao: quy trình phiên tự chạy (điểm chặn 7), duyệt chéo. Chạy song song trên máy yếu có thể hết bộ nhớ (PB-21). Plan cần một lần chạy thử có người theo dõi trước khi cho phiên routine dùng; điều kiện này là đề xuất của ticket này, nguồn (#584) không nêu.

## Định nghĩa hoàn thành

- [ ] Quy tắc trong `docs/CLAUDE.md` và `docs/auto-run.md` như phạm vi trên, nhất quán với `run-check.py` của T-116.
- [ ] Một phiên chạy thử có người theo dõi làm song song một nhóm thật (hơn một task trong nhóm), kết quả ghi vào nhật ký plan. Cần dự án mẫu hay một app có danh sách chạy chia được hơn một nhóm; theo #554 điều này hiếm. Dự án mẫu không có danh sách như vậy thì chạy thử ở app sau đợt đồng bộ, người theo dõi ghi kết quả vào issue #584 và nhật ký plan.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
