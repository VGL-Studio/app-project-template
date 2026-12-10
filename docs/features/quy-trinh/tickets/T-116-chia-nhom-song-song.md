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
auto_run:
created: 2026-12-10
---

# T-116: RUN-CHECK.PY CHIA TICKET CỦA DANH SÁCH CHẠY THÀNH NHÓM CHẠY SONG SONG VÀ KIỂM DẤU NHÓM

## Mô tả

Phần chia nhóm và kiểm danh sách của bài học L-207 (issue `from-app` #554 của app Photune, #584 của app Pocawall). Hiện quy tắc cho làm lần lượt từng task, trong khi phần lớn thời gian phiên là chờ CI. Ticket này cho người lập danh sách chạy một lệnh chia ticket thành các nhóm không đụng nhau, và cho `run-check.py` kiểm nhóm mà danh sách ghi. Cách phiên thực thi các nhóm là T-117.

## Phạm vi

- `scripts/run-check.py --lanes N` (N là 2 hay 3) chia ticket thành nhóm theo các quan hệ buộc cùng nhóm:
  - `depends_on` bắc cầu;
  - chung tệp ở mục 3.2 của plan;
  - cùng tạo một tệp, hay plan nhắc tệp mà plan kia tạo;
  - câu thứ tự hay "không chạy song song" ở mục 6 của plan;
  - tài nguyên chỉ một task được giữ: lược đồ dữ liệu, `gradle/libs.versions.toml` và tệp build, vỏ app và manifest, tệp khai báo vị trí quảng cáo, `.github/` và `scripts/`, thiết kế của cùng feature.
- Cùng đầu vào cho cùng kết quả. Lệnh in số nhóm, nhóm lớn nhất và tổng `token_estimate` mỗi nhóm.
- Danh sách ghi nhóm song song thì `run-check.py` báo lỗi khi:
  - quá số nhóm tối đa;
  - hai ticket có quan hệ buộc cùng nhóm mà khác nhóm.

  Nó cũng in một dòng chú ý nhắc đo bộ nhớ của máy chạy trước khi chạy song song.
- `docs/templates/run.md`: dòng nhóm song song, và dòng chia nhóm ở Kiểm tra trước khi duyệt.
- Mọi script đọc bảng mục 1 của danh sách chạy (kể cả `merge-if-green.sh`, `resume-check.py`, `run-watchdog.py`, `plan-queue.py`) chịu được thay đổi, có test.
- Test cho từng quan hệ, từng tài nguyên, danh sách một nhóm, dấu nhóm sai. Dòng mới ở `docs/ops/pre-run-review.md` mục 1.
- Đo lại trên danh sách chạy thật của dự án mẫu và của app: số nhóm thật chia được. #554 đo ở Photune: 5 trong 6 danh sách chỉ ra 1 nhóm. Plan ghi số đo.

**Không bao gồm:**

- Quy tắc phiên thực thi nhóm song song (phiên con, worktree, thứ tự merge, dừng cả nhóm): T-117.
- `token-usage.py` theo nhiều task cùng lúc: T-118.

## Câu hỏi cần quyết trước khi viết plan

Ticket ở `backlog` tới khi người phụ trách dự án mẫu trả lời (L-207, đề xuất 4):

1. `.github/` và `scripts/` là một tài nguyên hay hai?
2. Mẫu tệp build để rộng (mọi `build.gradle.kts`, chặn mọi task đổi tệp build chạy cùng nhau) hay hẹp (chỉ tệp build chung)?
3. Lệnh chia nằm trong `run-check.py` (`--lanes N`) hay một script riêng?
4. Số nhóm tối đa: 3 (đề xuất của #554) hay 4? Pocawall đã chạy bốn phiên con cùng lúc một lần, chỉ ở chế độ kiểm bằng CI, chưa đo khi máy chạy test toàn bộ.

## Rủi ro sơ bộ

Cao: quy trình phiên tự chạy (điểm chặn 7 của `risk-scoring.md`), duyệt chéo. `merge-if-green.sh` là file cấm sửa: nếu nó phải đổi để đọc được dòng mới của bảng mục 1, plan ghi rõ. Chia sai làm hai task cùng sửa một tệp chạy song song, gây xung đột lúc merge.

## Định nghĩa hoàn thành

- [ ] `run-check.py` chia nhóm và kiểm dấu nhóm như phạm vi trên, có test cho từng quan hệ và tài nguyên.
- [ ] Mọi script đọc danh sách chạy qua test với danh sách có dòng nhóm song song.
- [ ] Mẫu danh sách chạy và `pre-run-review.md` có dòng mới.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
