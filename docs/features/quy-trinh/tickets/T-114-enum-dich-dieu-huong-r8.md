---
id: T-114
title: Enum làm tham số của đích điều hướng phải có @Keep, kiểm bằng script trong cổng chất lượng
feature: quy-trinh
spec:                        # ticket quy trình: nguồn là issue from-app #587 (app Pocawall, bài học L-008 của app); không có spec nghiệp vụ
scenarios: []
owner: Nhật
status: approved              # backlog | ready | planned | approved | on-staging | accepted | released | stopped | cancelled
risk: high                   # sửa scripts/tests/run.sh (chạy trong cổng chất lượng) và CLAUDE.md: điểm chặn 7, duyệt chéo
size: M
depends_on: []
sprint:
plan: docs/features/quy-trinh/plans/T-114-enum-dich-dieu-huong-r8.md
auto_run: false              # làm có người theo dõi, dev tuanldas quyết 2026-12-09
created: 2026-12-09
---

# T-114: ENUM LÀM THAM SỐ CỦA ĐÍCH ĐIỀU HƯỚNG PHẢI CÓ @KEEP, KIỂM BẰNG SCRIPT TRONG CỔNG CHẤT LƯỢNG

## Mô tả

Việc 3 của issue `from-app` #587 (app Pocawall, bài học L-008 của app). Việc 1, 2 và 4 là T-113.

App thêm đích `PolicyDestination(val document: PolicyDocument)` với tham số kiểu enum. Navigation tìm lớp enum theo tên đầy đủ lúc dựng đồ thị điều hướng; bản staging đã qua R8 đổi tên lớp đó, nên app dừng ngay khi mở (`IllegalArgumentException: Cannot find class with name ...`, 10 crash). Không bước nào của CI thấy trước khi merge: `pr-check` chỉ build bản release khi PR đổi thư viện, tệp build hay luật R8; `ui-test` của `main-guard` chạy bản không rút gọn; chỉ `device-session` cuối phiên thấy, sau khi đã merge thêm 6 task. App sửa bằng `@Keep` trên lớp enum.

## Phạm vi

- Script mới `scripts/nav-keep-check.py`: tìm kiểu enum làm tham số của đích dùng trong `composable<X>`, `dialog<X>` hay `navigation<X>` ở mã vào bản build (mọi tập nguồn `src/<tập nguồn>/` như `src/main`, `src/staging`, trừ tập nguồn test), báo lỗi khi khai báo enum thiếu `@Keep`; nhận cả `List<Enum>` và kiểu nullable.
- `scripts/tests/run.sh`: test của script trên repo giả, và một câu chạy script trên chính repo (trong app, đó là chỗ cổng chất lượng bắt lỗi).
- `CLAUDE.md`: một câu ở bước 6 của Viết một feature mới, một dòng ở mục Lệnh.
- `docs/CLAUDE.md`, mục Khi viết plan: một gạch về đích có tham số enum.

**Không bao gồm:**

- CI build bản release khi PR thêm hay đổi đích `@Serializable`: build R8 vẫn qua khi thiếu `@Keep`, lỗi chỉ lộ lúc chạy (plan nêu bằng chứng, mục 3.1).
- `ui-test` chạy bản đã qua R8: việc lớn (ký, luật giữ lớp của test, thời gian của `main-guard`), plan đưa vào câu hỏi cho người duyệt.
- Luật giữ lớp trong tệp `.pro` thay cho `@Keep`: script chỉ nhận `@Keep` (plan nêu lý do).

## Rủi ro sơ bộ

Sửa `scripts/tests/run.sh` (chạy trong `scripts/check.sh`, cổng của mọi PR) và `CLAUDE.md` (quy trình): điểm chặn 7, plan rủi ro cao, duyệt chéo.

## Định nghĩa hoàn thành

- [ ] `scripts/nav-keep-check.py` có test trên repo giả: thiếu `@Keep` thì đỏ, có thì qua, kể cả `List<Enum>`, kiểu nullable, `dialog` và `navigation`; enum không làm tham số đích và mã test không bị báo.
- [ ] `scripts/tests/run.sh` chạy script trên repo thật và qua.
- [ ] `CLAUDE.md` và `docs/CLAUDE.md` có quy tắc `@Keep` cho enum làm tham số đích.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính, `main-guard` xanh.
