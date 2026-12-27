# Lịch Như Ý
Lịch âm Việt Nam cho Android (`com.licham.viet`), 4 widget: 2x1, 2x2, 4x2, 4x4.

## Chạy
Cần JDK 17 và Android SDK 35 (Android Studio bản mới). Mở thư mục dự án, hoặc:

    ./gradlew testDebugUnitTest assembleDebug

APK: `app/build/outputs/apk/debug/app-debug.apk`. Trên GitHub: tab Actions > lần chạy mới nhất > Artifacts.

## Đẩy lên GitHub
Tạo repo **trống** `Lich-Nhu-Y-apk` trên GitHub, rồi thay `<USER>`:

    git init
    git branch -M main
    git add .
    git update-index --chmod=+x gradlew
    git status
    git commit -m "Khoi tao Lich Nhu Y"
    git remote add origin https://github.com/<USER>/Lich-Nhu-Y-apk.git
    git push -u origin main

Đăng nhập bằng Git Credential Manager hoặc `gh auth login`. Không dán token vào URL hay file;
không commit keystore, mật khẩu, `local.properties`.

## Lưu ý
- "Hôm nay" luôn tính theo giờ Việt Nam (UTC+7).
- Android 12+: nếu chưa cấp quyền "Báo thức và lời nhắc", widget có thể đổi ngày trễ vài phút hoặc hơn.
