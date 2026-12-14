# Lịch Âm Việt — Android App (Kotlin + Jetpack Compose + Glance Widgets)

Ứng dụng Lịch Âm & Phong Thủy hiện đại dành cho Android, xây dựng bằng **Kotlin**, **Jetpack Compose (Material 3)** và **Jetpack Glance** cho các Widget màn hình chính.

## Tính năng chính
- **Trang chủ**: Lịch ngày Dương/Âm chuẩn theo thuật toán Hồ Ngọc Đức (UTC+7), Can Chi Năm/Tháng/Ngày/Giờ, Tiết khí, Ngũ hành Nạp âm, 28 Sao, 12 Trực, Giờ Hoàng Đạo, biểu đồ `Điểm ngày tốt` 7 ngày, `Thầy Lão Đại`, Tử vi 12 cung hoàng đạo, và `Gieo quẻ` (Cây Phúc Lành).
- **Chi tiết ngày**: Luận giải theo tuổi cá nhân, yếu tố tốt/xấu, việc nên làm / nên tránh, màu hợp, số may mắn, lưu ngày đẹp.
- **Sự kiện**: Bộ lọc `Tất cả`, `Ngày giỗ`, `Ngày sinh nhật`, tự động tính ngày lễ Dương/Âm lịch và hỗ trợ thêm sự kiện theo ngày Âm hoặc Dương.
- **Tiện ích**:
  - Đổi ngày Âm ↔ Dương & lịch tháng trực quan
  - Xem ngày tốt theo mục đích (Kết hôn, Động thổ, Xuất hành, Nhập trạch, Khai trương, Ký hợp đồng...)
  - Phong thủy Bát Trạch (xem hướng nhà, bàn thờ, bếp, bàn làm việc)
  - La bàn phong thủy (hỗ trợ cảm biến xoay thiết bị)
  - Thước Lỗ Ban (52.2 cm, 42.9 cm, 38.8 cm)
  - Lá số tử vi, Thần số học, Văn khấn cổ truyền, Xem tuổi hợp, Đặt tên cho con
- **Home Screen Widgets (Jetpack Glance)**:
  - `2×2` Ngày hôm nay
  - `4×2` Lịch tuần + Can Chi
  - `4×4` Lịch tháng đầy đủ Âm/Dương

## Xem trước giao diện ngay trên trình duyệt
Mở file `preview/index.html` bằng trình duyệt bất kỳ để trải nghiệm toàn bộ các màn hình và cả 3 kích thước Widget Android.

## Đưa lên GitHub và xuất file `.apk` tự động
1. Tạo repository mới trên GitHub và đẩy toàn bộ thư mục dự án lên nhánh `main`:
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Lich Am Viet Android"
   git branch -M main
   git remote add origin https://github.com/<username>/<repo>.git
   git push -u origin main
   ```
2. Vào tab **Actions** trên GitHub -> chọn workflow **Build Android APK** -> tải về artifact `LichAmViet-debug-apk` chứa file `.apk`.
