# Bài tập Lập Trình Web (WEBPR330479) - Spring Security 6

Repository tổng hợp 3 ví dụ thực hành **Spring Boot + Spring Security 6 + Thymeleaf + SQL Server**:

## Cấu trúc thư mục

| Project | Port | Database | Mô tả chính |
| :--- | :---: | :--- | :--- |
| [`bai1-login-email`](./bai1-login-email) | `8080` | `webst4` (riêng) | Đăng nhập bằng Email với Spring Security, Thymeleaf fragment thuần (`th:replace`), hiển thị thông tin người dùng lên `header.html`. |
| [`bai2-custom-login-dialect`](./bai2-custom-login-dialect) | `8081` | `webst_chung` (dùng chung) | Custom Login cho phép đăng nhập bằng Username hoặc Email, Thymeleaf Layout Dialect, `CustomUserDetails` hiển thị Avatar, FullName, Username, Email, Role lên `header.html`. |
| [`bai3-shop-otp-cloudinary`](./bai3-shop-otp-cloudinary) | `8082` | `webst_chung` (dùng chung) | Hệ thống quản lý Shop hoàn chỉnh: Đăng ký & Quên mật khẩu xác thực OTP qua Gmail SMTP, quản lý Session, CRUD + Tìm kiếm + Phân trang User & Product, Upload/Xóa ảnh lên Cloudinary, thống kê Dashboard. |

## Hướng dẫn cấu hình & chạy từng project

1. Tạo database trên SQL Server:
   - `webst4` cho `bai1-login-email`
   - `webst_chung` cho `bai2-custom-login-dialect` và `bai3-shop-otp-cloudinary`
2. Cập nhật thông tin kết nối (`DB_PASSWORD`, Gmail SMTP, Cloudinary...) trong file `.env` bên trong từng thư mục project.
3. Chạy project bằng Maven:

```bash
# Ví dụ 1 (Port 8080)
cd bai1-login-email
mvn spring-boot:run

# Ví dụ 2 (Port 8081)
cd bai2-custom-login-dialect
mvn spring-boot:run

# Ví dụ 3 (Port 8082)
cd bai3-shop-otp-cloudinary
mvn spring-boot:run
```
