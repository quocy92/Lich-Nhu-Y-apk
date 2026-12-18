# Hướng dẫn áp dụng gói sửa lỗi Lịch Như Ý

Giải nén file zip này vào thư mục gốc của repo `Lich-Nhu-Y-apk`:
1. `app/src/main/java/com/licham/viet/ui/LichAmApp.kt` — bổ sung route `tool/astro/{section}` cho `VanKhanScreen` và `TuViChartScreen`.
2. `app/src/main/java/com/licham/viet/ui/screens/SettingsScreen.kt` — bổ sung `TinyLunarWidget().updateAll(context)` khi đồng bộ widget.
3. `PATCH_AppRepository.txt` — thêm `refreshWidgetsSafely()` vào cuối `updateProfile(profile: UserProfile)` trong `AppRepository.kt`.
