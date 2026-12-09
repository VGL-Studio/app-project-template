---
id: T-113
title: Thời hạn của pr-check, captureRoboImage trong dòng chú thích, không chạy hai bản build Gradle cùng lúc
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là issue from-app #587 (app Pocawall) và bài học L-202; không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: approved              # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # sửa .github/workflows/pr-check.yml và scripts/check.sh: điểm chặn 7, duyệt chéo
size: M
depends_on: []
sprint:
plan: docs/features/quy-trinh/plans/T-113-thoi-han-pr-check-va-check-sh.md
auto_run: false              # làm có người theo dõi, dev tuanldas quyết 2026-12-09
created: 2026-12-09
---

# T-113: THỜI HẠN CỦA PR-CHECK, CAPTUREROBOIMAGE TRONG DÒNG CHÚ THÍCH, KHÔNG CHẠY HAI BẢN BUILD GRADLE CÙNG LÚC

## Mô tả

Ba trong bốn việc của issue `from-app` #587 (app Pocawall, bài học L-202): việc 1, 2 và 4. Việc 3 (đích điều hướng có tham số enum bị R8 bỏ) là T-114. Mỗi ý dưới đây ghi số việc của #587.

- Việc 1 của #587. Job `build-and-test` của `pr-check` có `timeout-minutes: 45`. Ở app, bước "Cổng chất lượng" mất 30 tới 34 phút trên `ubuntu-latest`, bước "Build bản release (R8)" thêm 10 tới 15 phút, nên PR đổi tệp build bị hủy vì hết giờ. Dòng PB-16 của bảng tra lỗi bảo dừng task khi lần chạy lại vẫn hết giờ, còn `auto-run.md` mục Tiếp tục task đã dừng nói task chưa xong vì lỗi hạ tầng không bị coi là dừng.
- Việc 2 của #587. `scripts/check.sh` đếm chữ `captureRoboImage` có dấu mở ngoặc cả trong KDoc và dòng chú thích, nên báo đỏ giả.
- Việc 4 của #587. `check.sh` nền ở worktree riêng bị dừng ("Gradle build daemon disappeared unexpectedly") khi phiên con đầu tiên chạy Gradle cùng lúc. `auto-run.md` còn gợi ý phiên chính chạy `check.sh` nền trong lúc phiên con làm.

## Phạm vi

- `pr-check.yml`: nâng thời hạn của `build-and-test`; test trong `scripts/tests/run.sh`.
- `docs/ops/failure-playbook.md`: dòng PB-16 khớp `auto-run.md` mục Tiếp tục task đã dừng; dòng PB-21 nêu thêm nguyên nhân hai bản build cùng lúc.
- `docs/templates/run.md`, mục Số liệu: ghi thời gian bước "Cổng chất lượng" và "Build bản release (R8)" trên CI.
- `scripts/check.sh`: bỏ qua dòng chú thích (sau khoảng trắng đầu dòng là `//`, `/*`, dòng KDoc `* ...`, dòng ` */` hay dòng ` *` rỗng; dòng code bắt đầu bằng `*` đi liền chữ như `*arrayOf(...)` vẫn đếm) khi đếm lời gọi và khi lấy đường dẫn ảnh chuẩn; test trong `scripts/tests/run.sh`; bảng quy tắc ở `auto-run.md` bước 5.
- `docs/auto-run.md`: mỗi lúc chỉ một lệnh Gradle trong phiên (phiên chính và phiên con); chưa giao bước 3 đến 5 khi `check.sh` đầu phiên chưa xong.

**Không bao gồm:**

- Đích điều hướng có tham số enum bị R8 bỏ (việc 3 của #587): T-114.
- Tách bước build bản release thành job riêng (plan nêu lý do không làm, mục 3.1).

## Rủi ro sơ bộ

Sửa `.github/workflows/pr-check.yml` và `scripts/check.sh`: điểm chặn 7 (`ci`), plan rủi ro cao, duyệt chéo; phiên cần `workflow-push`.

## Định nghĩa hoàn thành

- [ ] `build-and-test` có thời hạn mới, có test.
- [ ] `check.sh` không đếm dòng chú thích, có test kèm đối chứng (lời gọi thật không có đường dẫn vẫn đỏ).
- [ ] PB-16 khớp `auto-run.md`; `auto-run.md` cấm hai bản build Gradle cùng lúc.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính, `main-guard` xanh.
