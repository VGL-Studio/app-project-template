---
id: T-112
title: Commit test có ảnh chuẩn mới vẫn chạy hết test trên CI, có bằng chứng test viết trước đỏ
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là bài học L-201 (issue from-app #586); không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: approved              # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # sửa scripts/check.sh (cổng chất lượng): điểm chặn 7, plan rủi ro cao, duyệt chéo
size: S
depends_on: []
sprint:
plan: docs/features/quy-trinh/plans/T-112-anh-chuan-test-truoc.md
auto_run: false              # làm có người: sửa cổng chất lượng, như T-100
created: 2026-12-09
---

# T-112: COMMIT TEST CÓ ẢNH CHUẨN MỚI VẪN CHẠY HẾT TEST TRÊN CI, CÓ BẰNG CHỨNG TEST VIẾT TRƯỚC ĐỎ

## Mô tả

Trên CI, `scripts/check.sh` thấy một ảnh chuẩn mà screenshot test chụp chưa có trong repo thì dừng ngay ở bước kiểm thiếu ảnh, trước khi chạy Gradle. Commit test viết trước của một màn mới luôn có ảnh như vậy, nên khi bằng chứng lấy từ CI, không test nào chạy và test viết trước chỉ được kết luận đỏ bằng đọc mã. App Pocawall gặp ở ba task (issue `from-app` #586, bài học L-201 ở PR #592, người phụ trách dự án mẫu nhận qua dev tuanldas ngày 2026-12-08); hai task đi vòng bằng ảnh giữ chỗ chép từ một ảnh khác, một task đẩy commit test cùng commit code nên không có lần chạy nào trên commit test.

## Phạm vi

- `scripts/check.sh`: trên CI, ảnh chuẩn thiếu không làm script dừng trước cổng chất lượng. Module thiếu ảnh vẫn được kiểm ảnh (`verifyRoborazzi`), cổng chạy hết, rồi script báo từng ảnh thiếu và luôn thoát 1. Thông báo chỉ chỗ ảnh do CI vẽ trong artifact `build-and-test-reports`. Trên máy, hành vi giữ nguyên.
- `scripts/tests/run.sh`: test cho `check.sh` trên CI và trên máy, với `gradlew` giả, kèm đối chứng.
- `docs/auto-run.md` bước 3 và bảng của bước 5, `CLAUDE.md` mục Lệnh (ảnh chuẩn): khi bằng chứng test viết trước lấy từ CI (PR của task đã mở, không phải bản nháp) thì đẩy commit test một mình và chưa commit code cho tới khi `pr-check` của commit test xong; ảnh mới lấy được từ ảnh CI vẽ ở lần chạy của commit code; không thêm ảnh giữ chỗ.

**Không bao gồm:**

- Đổi `.github/workflows/` (artifact `build-and-test-reports` đã tải lên `**/build/outputs/roborazzi/` cả khi job đỏ).
- Đổi `scripts/failure-kind.sh` hay cách `main-guard` xếp lỗi.
- Cách `check.sh` ghi ảnh thiếu trên máy.

## Rủi ro sơ bộ

Sửa `scripts/check.sh`, điểm chặn 7 (`ci`): plan rủi ro cao, duyệt chéo. Sai hướng nới (ảnh thiếu mà CI vẫn xanh) làm ảnh chuẩn không vào repo; test đối chứng giữ hướng đó.

## Định nghĩa hoàn thành

- [ ] Trên CI, commit có ảnh chuẩn thiếu vẫn chạy hết cổng chất lượng (gồm `verifyRoborazzi` của module thiếu ảnh), rồi báo từng ảnh thiếu và thoát 1, kể cả khi cổng xanh.
- [ ] Thông báo thiếu ảnh chỉ tới `<module>/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports`.
- [ ] Không ảnh nào thiếu, hay chạy trên máy: hành vi như cũ.
- [ ] `docs/auto-run.md` và `CLAUDE.md` nói cách lấy bằng chứng test viết trước từ CI.
- [ ] Có test tự động cho từng điểm, kèm đối chứng.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính, `main-guard` xanh. L-201 `applied`.
