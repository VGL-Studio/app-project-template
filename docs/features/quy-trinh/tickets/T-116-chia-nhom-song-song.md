---
id: T-116
title: run-check.py chia ticket của danh sách chạy thành nhóm chạy song song và kiểm dấu nhóm
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là issue from-app #554 (app Photune), #584 (app Pocawall) và bài học L-207, đề xuất (1) và (4); không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: backlog              # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # quy trình phiên tự chạy: điểm chặn 7, duyệt chéo
size: M
depends_on: []
sprint:
plan:
auto_run: false              # tạm thời, tới khi người phụ trách dự án mẫu trả lời các câu hỏi thiết kế; người bỏ dòng này
created: 2026-12-10
---

# T-116: RUN-CHECK.PY CHIA TICKET CỦA DANH SÁCH CHẠY THÀNH NHÓM CHẠY SONG SONG VÀ KIỂM DẤU NHÓM

## Mô tả

Phần chia nhóm và kiểm danh sách của bài học L-207 (issue `from-app` #554 của app Photune, #584 của app Pocawall). Hiện quy tắc cho làm lần lượt từng task, trong khi phần lớn thời gian phiên là chờ CI. Ticket này cho người lập danh sách chạy một lệnh chia ticket thành các nhóm không đụng nhau, và cho `run-check.py` kiểm nhóm mà danh sách ghi. Cách phiên thực thi các nhóm là T-117.

## Phạm vi

- `scripts/run-check.py --lanes N` (tên và chỗ của lệnh theo câu trả lời 3; N từ 2 tới số nhóm tối đa theo câu trả lời 4, tức 2 hay 3, hoặc 2 tới 4) chia ticket thành nhóm theo các quan hệ buộc cùng nhóm:
  - `depends_on` bắc cầu;
  - chung tệp ở mục 3.2 của plan;
  - cùng tạo một tệp, hay plan nhắc tệp mà plan kia tạo;
  - câu thứ tự, "không chạy song song" hay "không chạy chung phiên" ở mục 6 của plan;
  - tài nguyên chỉ một task được giữ: lược đồ dữ liệu, `gradle/libs.versions.toml` và tệp build, vỏ app và manifest, tệp khai báo vị trí quảng cáo, `.github/` và `scripts/`, thiết kế của cùng feature (tính cả khi plan chỉ nhắc `design-compare.sh <feature>`, không liệt kê tệp thiết kế).
- Cùng đầu vào cho cùng kết quả. Lệnh in số nhóm, nhóm lớn nhất và tổng `token_estimate` mỗi nhóm.
- Danh sách ghi nhóm song song (chỗ ghi theo câu trả lời 5) thì `run-check.py` báo lỗi khi:
  - quá số nhóm tối đa;
  - hai ticket có quan hệ buộc cùng nhóm mà khác nhóm.

  Nó cũng in một dòng chú ý nhắc đo bộ nhớ của máy chạy trước khi chạy song song.
- Danh sách không có dấu nhóm thì `run-check.py` kiểm và phiên chạy như cũ, có test.
- `docs/templates/run.md`: dòng nhóm song song, và dòng chia nhóm ở Kiểm tra trước khi duyệt.
- Chỉ khi câu trả lời 5 đổi bảng mục 1 (thêm cột): mọi script đọc bảng mục 1 của danh sách chạy (`merge-if-green.sh`, `resume-check.py`, `run-watchdog.py`, `scripts/status.py` (khoảng dòng 117–118), `scripts/run-check.py`) chịu được thay đổi, có test. Danh sách này lấy bằng `grep` mẫu `T-\d+` trong `scripts/`; plan tìm lại khi viết. `plan-queue.py` không đọc danh sách chạy nên không thuộc danh sách.
- Test cho từng quan hệ, từng tài nguyên, danh sách một nhóm, dấu nhóm sai. Dòng mới ở `docs/ops/pre-run-review.md` mục 1.
- Đo lại số nhóm thật chia được trên các danh sách chạy của dự án mẫu (`docs/runs/`), bằng lệnh của ticket này; plan ghi số đo. Số đo trên danh sách của app lấy từ issue: #554 (Photune: 5 trong 6 danh sách chỉ ra 1 nhóm, danh sách còn lại 3 nhóm, nhóm lớn nhất 9/11 ticket) và #584 (Pocawall: RUN-20261206-01 có 4/7 task độc lập). Phiên của dự án mẫu không đọc được repo app; số đo mới trên danh sách của app chỉ có khi người chạy lệnh ở app sau đợt đồng bộ.

**Không bao gồm:**

- Quy tắc phiên thực thi nhóm song song (phiên con, worktree, thứ tự merge, dừng cả nhóm): T-117.
- `token-usage.py` theo nhiều task cùng lúc: T-118.

## Câu hỏi cần quyết trước khi viết plan

Ticket ghi `auto_run: false` tới khi người phụ trách dự án mẫu trả lời các câu dưới (L-207, đề xuất 4): `scripts/plan-queue.py` nhận cả ticket `backlog` vào hàng chờ plan, nên trạng thái `backlog` không giữ được ticket. Trả lời xong thì người bỏ dòng `auto_run: false` và ghi câu trả lời vào ticket.

1. `.github/` và `scripts/` là một tài nguyên hay hai?
2. Mẫu tệp build để rộng (mọi `build.gradle.kts`, chặn mọi task đổi tệp build chạy cùng nhau) hay hẹp (chỉ tệp build chung)?
3. Lệnh chia nằm trong `run-check.py` (`--lanes N`) hay một script riêng?
4. Số nhóm tối đa: 3 (đề xuất của #554) hay 4? Pocawall đã chạy bốn phiên con cùng lúc một lần, chỉ ở chế độ kiểm bằng CI, chưa đo khi máy chạy test toàn bộ. Câu trả lời đặt miền của N trong `--lanes N` và giới hạn mà `run-check.py` kiểm.
5. Dấu nhóm ghi ở đâu: trường ở frontmatter của danh sách chạy (`lanes:` như #554), cột mới của bảng mục 1 (như #554), hay mục Lý do của thứ tự chạy (như Pocawall, #584)? Ghi ở mục Lý do thì bảng mục 1 không đổi, các script đọc bảng không phải đổi, và không phải chạm `merge-if-green.sh` (tệp cấm sửa). Thêm cột thì mọi script đọc bảng phải chịu được cột mới.

## Rủi ro sơ bộ

Cao: quy trình phiên tự chạy (điểm chặn 7 của `risk-scoring.md`), duyệt chéo. Chia sai làm hai task cùng sửa một tệp chạy song song, gây xung đột lúc merge.

Cỡ M khi câu trả lời 5 giữ nguyên bảng mục 1. Nếu bảng đổi, phần "mọi script đọc bảng chịu được thay đổi" (kể cả `merge-if-green.sh`, tệp cấm sửa, phải ghi rõ trong plan rủi ro cao) đẩy cỡ lên L: khi viết plan, tách phần đó thành một ticket riêng mà ticket này `depends_on`.

## Định nghĩa hoàn thành

- [ ] `run-check.py` chia nhóm và kiểm dấu nhóm như phạm vi trên, có test cho từng quan hệ và tài nguyên.
- [ ] Danh sách không có dấu nhóm vẫn qua `run-check.py` như cũ, có test.
- [ ] Mọi script đọc danh sách chạy qua test với danh sách có dấu nhóm song song (khi câu trả lời 5 đổi bảng mục 1: phần này có thể ở ticket tách ra).
- [ ] Mẫu danh sách chạy và `pre-run-review.md` có dòng mới.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
