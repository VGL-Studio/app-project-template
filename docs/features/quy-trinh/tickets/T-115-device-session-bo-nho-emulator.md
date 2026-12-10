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

Ở dự án mẫu không tái hiện được lỗi: repo mẫu là public, runner `ubuntu-latest` có 4 nhân, khoảng 16 GB RAM, và 5 lần chạy `device-session.yml` gần nhất của mẫu đều xanh. Ở mẫu chỉ kiểm được rằng các bước mới chạy (log có số đo bộ nhớ, daemon đã dừng). Hiệu quả thật (runner không còn bị tắt) chỉ đo được ở app private nguồn (issue #580) sau đợt đồng bộ đưa thay đổi về app.

## Phạm vi

- `device-session.yml`: sau bước build, dừng daemon Gradle và Kotlin (`./gradlew --stop`, và tiến trình `KotlinCompileDaemon` nếu `--stop` không dừng nó). Bước này luôn chạy, kể cả khi bước build lỗi, để log luôn có số đo.
- Ghi bộ nhớ trống (`free -m`) và tiến trình chiếm nhiều bộ nhớ nhất, trước khi khởi động emulator và trong tóm tắt job, để lần sau phân loại được.
- Test trong `scripts/tests/run.sh` kiểm workflow có các bước trên, theo cách các test workflow có sẵn đọc tệp YAML.
- Ở dự án mẫu: một lần chạy tay `device-session.yml` sau merge, kiểm log có số đo bộ nhớ và daemon đã dừng. Không so trước và sau ở mẫu, vì lỗi không xảy ra ở đây.
- Số đo ở app: sau đợt đồng bộ, người làm hay người theo dõi issue #580 lấy bộ nhớ trống và kết quả các lần chạy `device-session.yml` của app nguồn, ghi vào issue. Plan ghi việc này là kiểm tra thủ công sau merge, không chặn việc đóng plan ở mẫu.
- Dòng bảng tra lỗi cho "The runner has received a shutdown signal" ở job `emulator`: chỉ thêm khi số đo từ app cho thấy đúng là hết bộ nhớ, bằng một thay đổi sau; plan không thêm dòng này khi chưa có số đo từ app.

**Không bao gồm:**

- Bộ chọn nút "tiếp tục" theo ngôn ngữ (phần 2 của #580): PR riêng, không qua ticket.
- Tách build và emulator thành hai job (job emulator nhận APK qua artifact): không làm trong ticket này. Plan nêu đây là phương án dự phòng, chỉ dùng khi số đo từ app cho thấy dừng daemon chưa đủ bộ nhớ; khi đó làm bằng một ticket mới.
- Đổi runner của job (`HEAVY_RUNNER`, ADR-0042).

## Rủi ro sơ bộ

Cao: sửa `.github/workflows/`, chạm điểm chặn 7 của `risk-scoring.md`, cần duyệt chéo. Phiên mở plan này phải đẩy được thay đổi workflow (`scripts/push-probe.sh`, `docs/ops/session-capabilities.md`). Workflow chỉ chạy trên nhánh chính, nên kết quả ở mẫu chỉ có sau merge: plan ghi dòng kiểm tra thủ công chạy tay `device-session.yml`. Thay đổi có thể không đủ ở app (giả thuyết chưa đo); điều đó chỉ biết khi có số đo từ app.

## Định nghĩa hoàn thành

- [ ] Có test tự động cho các bước mới của workflow.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
- [ ] Một lần chạy tay `device-session.yml` của dự án mẫu sau merge: log của job `emulator` có bộ nhớ trống trước khi khởi động emulator, và daemon Gradle, Kotlin đã dừng; kết quả ghi vào nhật ký plan.
- [ ] Issue #580 có bình luận nhắc đo ở app nguồn sau đợt đồng bộ (bộ nhớ trống, kết quả các lần chạy), kèm hai điều kiện: thêm dòng bảng tra lỗi khi số đo cho thấy hết bộ nhớ, mở ticket tách hai job khi dừng daemon chưa đủ. Số đo từ app không thuộc định nghĩa hoàn thành của ticket này.
