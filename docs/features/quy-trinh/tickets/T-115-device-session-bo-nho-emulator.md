---
id: T-115
title: device-session dừng daemon Gradle sau bước build và ghi bộ nhớ trống trước khi khởi động emulator
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là issue from-app #580 phần 1 (app Pocawall) và bài học L-214; không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: ready                # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # sửa .github/workflows/device-session.yml: điểm chặn 7, duyệt chéo
size: S
depends_on: []
sprint:
plan:
auto_run:
created: 2026-12-10
---

# T-115: DEVICE-SESSION DỪNG DAEMON GRADLE SAU BƯỚC BUILD VÀ GHI BỘ NHỚ TRỐNG TRƯỚC KHI KHỞI ĐỘNG EMULATOR

## Mô tả

Phần 1 của issue `from-app` #580 (app Pocawall, bài học L-214). Người phụ trách dự án mẫu nhận phần này qua plan rủi ro cao (2026-12-10). Phần 2, bộ chọn nút "tiếp tục" của quảng cáo mở app theo ngôn ngữ, làm bằng PR riêng.

Job `emulator` của `device-session.yml` chạy trên `ubuntu-latest`. Job build bản release (`./gradlew :app:assembleStagingRelease`) rồi khởi động emulator trong cùng job, `timeout-minutes: 50`. Ở app, workflow đỏ 4 lần liên tiếp vì runner bị tắt ("The runner has received a shutdown signal") khi emulator đang chờ `sys.boot_completed`; một lần có thêm `Unable to connect to adb daemon on port: 5037`. Repo private nên máy có 2 nhân, khoảng 7 GB RAM. Giả thuyết chưa đo: daemon Gradle (`-Xmx4g`) và daemon Kotlin còn sống sau bước build, giữ bộ nhớ khi emulator khởi động. Hậu quả là phiên tự chạy không có kết quả kịch bản trên emulator.

## Phạm vi

- `device-session.yml`: sau bước build, dừng daemon Gradle và Kotlin (`./gradlew --stop`, và tiến trình `KotlinCompileDaemon` nếu `--stop` không dừng nó). Bước này luôn chạy, kể cả khi bước build lỗi, để log luôn có số đo.
- Ghi bộ nhớ trống (`free -m`) và tiến trình chiếm nhiều bộ nhớ nhất, trước khi khởi động emulator và trong tóm tắt job, để lần sau phân loại được.
- Test trong `scripts/tests/run.sh` kiểm workflow có các bước trên, theo cách các test workflow có sẵn đọc tệp YAML.
- Plan đo trước và sau: so bộ nhớ trống và kết quả các lần chạy tay `device-session.yml`.
- Dòng bảng tra lỗi cho "The runner has received a shutdown signal" ở job `emulator`, chỉ khi số đo cho thấy đúng là hết bộ nhớ; không thì plan ghi vì sao không thêm.

**Không bao gồm:**

- Bộ chọn nút "tiếp tục" theo ngôn ngữ (phần 2 của #580): PR riêng, không qua ticket.
- Tách build và emulator thành hai job (job emulator nhận APK qua artifact). Plan nêu đây là phương án dự phòng, kèm điều kiện chuyển: số đo cho thấy dừng daemon chưa đủ bộ nhớ.
- Đổi runner của job (`HEAVY_RUNNER`, ADR-0042).

## Rủi ro sơ bộ

Cao: sửa `.github/workflows/`, chạm điểm chặn 7 của `risk-scoring.md`, cần duyệt chéo. Phiên mở plan này phải đẩy được thay đổi workflow (`scripts/push-probe.sh`, `docs/ops/session-capabilities.md`). Workflow chỉ chạy trên nhánh chính, nên kết quả thật chỉ có sau merge: plan ghi dòng kiểm tra thủ công chạy tay `device-session.yml`.

## Định nghĩa hoàn thành

- [ ] Log của job `emulator` có bộ nhớ trống trước khi khởi động emulator, và daemon Gradle, Kotlin đã dừng.
- [ ] Có test tự động cho các bước mới của workflow.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
- [ ] Một lần chạy tay `device-session.yml` sau merge, kết quả và số đo ghi vào nhật ký plan.
