---
id: T-111
title: ui-test của main-guard không coi app bị giết theo Google Play services là test chập chờn
feature: quy-trinh
spec:                        # ticket quy trình: yêu cầu là issue from-app #579 (bài học L-198), không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: on-staging             # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # sửa .github/workflows/main-guard.yml và script kết luận của ui-test: điểm chặn 7, duyệt chéo
size: M
depends_on: []
sprint:
plan: features/quy-trinh/plans/T-111-ui-test-giet-theo-play-services.md
auto_run: false              # làm có người: plan mục 8 câu 4, dev tuanldas chọn 2026-12-09
created: 2026-12-09
---

# T-111: UI-TEST CỦA MAIN-GUARD KHÔNG COI APP BỊ GIẾT THEO GOOGLE PLAY SERVICES LÀ TEST CHẬP CHỜN

## Mô tả

Emulator vừa khởi động thì Google Play services hay khởi động lại hoặc tự cập nhật, và Android giết mọi app đang giữ provider của nó (thường là provider phông chữ). Test mở app khi đó đỏ với "Instrumentation run failed due to Process crashed". Hiện `scripts/ui-test-verdict.sh` coi lần đầu đỏ như vậy là lỗi thật: lần chạy lại xanh thì kết luận `flaky`, `main-guard` mở hay bình luận vào issue `flaky`, làm issue này lẫn lỗi môi trường với test chập chờn thật (app Pocawall gặp bốn lần trong một ngày, issue #579). Sau ticket này, lần đầu đỏ chỉ vì hệ thống giết app theo một tiến trình đang chết thì kết luận `green`, không ghi issue `flaky`, và lý do hiện ở tóm tắt job.

## Phạm vi

- `scripts/ui-test-verdict.sh`: lần chạy mà log thiết bị có dòng hệ thống giết app theo tiến trình đang chết (biểu thức `KILLED_WITH` của `scripts/device-scenario.py`, đọc chung, không chép), app không tự dừng (`AndroidRuntime: Process: <app>`) và nhiều nhất một test đỏ, thì không phải lần đỏ thật. Lần chạy cuối như vậy vẫn `red` theo ADR-0043, lý do ghi thêm mã dòng bảng tra lỗi.
- `.github/workflows/main-guard.yml`, bước Phân loại kết quả emulator: ghi kết luận và lý do vào tóm tắt job.
- `scripts/ui-test-needed.sh`: thêm `scripts/device-scenario.py` vào danh sách đường dẫn, vì job `ui-test` nay đọc nó (ADR-0043).
- `docs/ops/failure-playbook.md`: một dòng mới cho mẫu log này, kèm tệp log thật trong `scripts/tests/playbook/`.
- Test trong `scripts/tests/run.sh`.

**Không bao gồm:**

- Chờ Play services ổn định trước khi chạy test (đề xuất 2 của issue): cần emulator thật để chọn khoảng chờ, không kiểm được bằng test script.
- Kết luận `infra` khi cả hai lần chạy đều bị giết: ADR-0043 ghi app dừng luôn là `red` và liệt kê đủ danh sách trắng, nên cần ADR mới (mục 8 của plan).
- Sửa `scripts/device-scenario.py`.

## Rủi ro sơ bộ

Sửa `.github/workflows/main-guard.yml` và script kết luận của cổng chất lượng emulator: điểm chặn 7 (`ci`), rủi ro cao, duyệt chéo. Miễn sai thì một lần app dừng thật bị kết luận `green` và mất dấu trong issue `flaky`; điều kiện miễn phải hẹp và có test cho từng đường.

## Định nghĩa hoàn thành

- [ ] Lần đầu đỏ vì app bị giết theo Google Play services, lần chạy lại xanh: kết luận `green`, không có bình luận hay issue `flaky`, tóm tắt job ghi lý do.
- [ ] App tự dừng, gói khác bị giết, hay có thêm test đỏ: kết luận như hiện nay.
- [ ] Bảng tra lỗi có dòng mới kèm tệp log thật; `scripts/tests/run.sh` có test cho từng đường.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
