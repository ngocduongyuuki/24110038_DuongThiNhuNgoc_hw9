# Bài tập Lập Trình Web (WEBPR330479) - Spring Boot & Spring Security

Repository tổng hợp 3 bài thực hành xây dựng hệ thống xác thực, phân quyền và quản lý Shop bằng **Spring Boot 4.1.1**, **Spring Security**, **SQL Server**, **Thymeleaf**, **MapStruct**, **Gmail SMTP** và **Cloudinary**.

---

## 1. Thông tin chung & Công nghệ sử dụng

| Thành phần | Công nghệ / Phiên bản |
| :--- | :--- |
| **Framework** | Spring Boot `4.1.1` (Java `21`) |
| **Bảo mật & Session** | Spring Security (`BCryptPasswordEncoder`, Form Login, Session Management, CSRF) |
| **Cơ sở dữ liệu** | Microsoft SQL Server (`mssql-jdbc`, Spring Data JPA / Hibernate `ddl-auto=update`) |
| **Giao diện (View)** | Thymeleaf, `thymeleaf-extras-springsecurity6`, `thymeleaf-layout-dialect` (Bài 2 & 3) |
| **Object Mapping** | MapStruct `1.6.3` + `mapstruct-processor` + `lombok-mapstruct-binding` `0.2.0` + Lombok |
| **Gửi Email OTP** | Spring Boot Starter Mail (`smtp.gmail.com` TLS port `587`) |
| **Lưu trữ ảnh** | Cloudinary (`cloudinary-http5` `2.0.0`) |

### Cấu trúc thư mục

```text
24110038_DuongThiNhuNgoc_hw9/
├── bai1-login-email/              # Bài 1: Đăng nhập Email + Thymeleaf fragment thuần (Port 8080)
├── bai2-custom-login-dialect/     # Bài 2: Custom Login Username/Email + Layout Dialect (Port 8081)
├── bai3-shop-otp-cloudinary/      # Bài 3: Shop OTP Email + CRUD User/Product + Cloudinary (Port 8082)
├── screenshots/                   # Thư mục lưu ảnh chụp giao diện minh họa
│   ├── bai1/
│   ├── bai2/
│   └── bai3/
├── .gitignore
└── README.md
```

---

## 2. Hướng dẫn cấu hình & Chạy từng bài

### Bước 1: Chuẩn bị Database trên SQL Server
Tạo sẵn 2 database trong SQL Server Management Studio (SSMS):
```sql
CREATE DATABASE webst4;
CREATE DATABASE webst_chung;
```
> **Lưu ý:** Nếu SQL Server chạy trên cổng động (ví dụ `56562`) hoặc cổng mặc định `1433`, hãy cập nhật đúng cổng trong biến `DB_URL` của từng file `.env`.

### Bước 2: Cấu hình file `.env` trong từng project
Mỗi project đọc cấu hình từ `.env` thông qua `spring.config.import` trong `application.properties` (các file `.env` đã được chặn bởi `.gitignore`).

| Project | Port | Database | Các biến cần cấu hình trong `.env` |
| :--- | :---: | :--- | :--- |
| `bai1-login-email` | `8080` | `webst4` | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT=8080` |
| `bai2-custom-login-dialect` | `8081` | `webst_chung` | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT=8081` |
| `bai3-shop-otp-cloudinary` | `8082` | `webst_chung` | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT=8082`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` (Gmail App Password), `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` |

### Bước 3: Lệnh chạy từng bài
Từ thư mục gốc `24110038_DuongThiNhuNgoc_hw9`:

```powershell
# Chạy Bài 1 (Port 8080)
mvn -f bai1-login-email\pom.xml spring-boot:run

# Chạy Bài 2 (Port 8081)
mvn -f bai2-custom-login-dialect\pom.xml spring-boot:run

# Chạy Bài 3 (Port 8082)
mvn -f bai3-shop-otp-cloudinary\pom.xml spring-boot:run
```

---

## 3. Chi tiết tài khoản đăng nhập & Hướng dẫn sử dụng

### 3.1. Bài 1: `bai1-login-email` (`http://localhost:8080`)
**Tài khoản mẫu** (khởi tạo tự động trong `DataInitializer`):

| Email | Mật khẩu | Họ và tên | Quyền (`Role`) |
| :--- | :---: | :--- | :---: |
| `admin@gmail.com` | `123456` | Quản trị viên | `ADMIN` |
| `user@gmail.com` | `123456` | Người dùng | `USER` |

**Hướng dẫn test:**
1. Truy cập `http://localhost:8080/login`.
2. Đăng nhập bằng `admin@gmail.com` hoặc `user@gmail.com` (mật khẩu `123456`).
3. Kiểm tra trang `/home`: hiển thị thông tin người dùng từ `UserDTO` (map qua `UserMapper`) và email trên `header.html` (`th:replace`).
4. Bấm nút **Đăng xuất** trên header để kiểm tra chuyển hướng về `/login?logout=true`.

---

### 3.2. Bài 2: `bai2-custom-login-dialect` (`http://localhost:8081`)
**Tài khoản mẫu** (khởi tạo tự động trong `DataInitializer` dùng chung DB `webst_chung`):

| Username | Email | Mật khẩu | Họ và tên | Quyền (`Role`) |
| :--- | :--- | :---: | :--- | :---: |
| `user01` | `user01@gmail.com` | `123456` | Người dùng 01 | `ROLE_USER` |
| `admin` | `admin@gmail.com` | `123456` | Quản trị viên | `ROLE_ADMIN` |

> Các tài khoản đã đăng ký và kích hoạt OTP ở **Bài 3** cũng có thể đăng nhập trực tiếp vào **Bài 2** vì dùng chung database `webst_chung`.

**Hướng dẫn test:**
1. Truy cập `http://localhost:8081/login`.
2. Thử đăng nhập bằng **Username** (`user01`) hoặc **Email** (`user01@gmail.com`) với mật khẩu `123456`.
3. Kiểm tra trên `header.html` và trang chủ (`layout:decorate="~{layouts/layout}"`): hiển thị Avatar (`/images/avatar-default.png`), Họ tên, Username, Email và Role từ `CustomUserDetails` & `UserDTO`.

---

### 3.3. Bài 3: `bai3-shop-otp-cloudinary` (`http://localhost:8082`)
**Tài khoản mẫu** (khởi tạo tự động trong `DataInitializer`):

| Username | Email | Mật khẩu | Họ và tên | Quyền (`Role`) |
| :--- | :--- | :---: | :--- | :---: |
| `admin` | `admin@iotstar.vn` *(hoặc `admin@gmail.com` nếu đã chạy Bài 2)* | `123456` | Quản trị viên | `ROLE_ADMIN` |

**Sản phẩm mẫu** (tự động tạo khi bảng `products` trống):
- **Áo dài truyền thống lụa tơ tằm** (`1.250.000 đ`)
- **Túi xách da thủ công cao cấp** (`1.890.000 đ`)

**Hướng dẫn test các chức năng:**
1. **Đăng ký & Xác thực OTP (`/register` → `/verify-otp`):**
   - Nhập Username, Email (Gmail thật), Họ tên, Mật khẩu → tài khoản được tạo với `enabled = false` và gửi mã OTP 6 số (hiệu lực 5 phút, tối đa 5 lần nhập sai) tới Gmail.
   - Nhập mã OTP từ Gmail để kích hoạt tài khoản (`enabled = true`), sau đó đăng nhập.
2. **Quên mật khẩu (`/forgot-password` → `/verify-otp` → `/reset-password`):**
   - Nhập Email đã đăng ký → nhận mã OTP qua Gmail → xác thực OTP → đặt mật khẩu mới.
3. **Phân quyền ADMIN / USER:**
   - Đăng nhập bằng `ROLE_USER` và truy cập `/users` → bị chặn quyền `403 Forbidden` (hiển thị trang báo lỗi).
   - Đăng nhập bằng `ROLE_ADMIN` (`admin`) → thấy menu **Người dùng** trên header và truy cập được `/users`.
4. **CRUD + Tìm kiếm + Phân trang User (`/users`) & Thống kê:**
   - Xem tổng số User và tổng số Product trên Dashboard (`/`).
   - Xem cột **Số SP** đếm số sản phẩm của từng User trên bảng `/users`.
   - Thử tìm kiếm theo từ khóa, chuyển trang, thêm mới (mật khẩu mặc định `123456`), sửa họ tên tiếng Việt có dấu, xóa user.
5. **CRUD + Tìm kiếm + Phân trang Product & Upload Cloudinary (`/products`):**
   - Thêm sản phẩm mới có chọn ảnh → ảnh được upload lên folder `shop/products` trên Cloudinary và lưu dạng `secure_url|public_id` vào DB.
   - Sửa sản phẩm (chọn ảnh mới thay thế → xóa ảnh cũ trên Cloudinary) hoặc xóa sản phẩm (tự động xóa ảnh trên Cloudinary).

---

## 4. Ảnh chụp giao diện (Screenshots)

### Bài 1: `bai1-login-email`
- **Trang đăng nhập:**
  ![Bài 1 - Trang đăng nhập](<img width="1917" height="1092" alt="image" src="https://github.com/user-attachments/assets/75ade608-8e4c-4616-b20f-a07b051611e6" />
)
- **Trang chủ sau khi đăng nhập (hiển thị thông tin trên header):**
  ![Bài 1 - Trang chủ](<img width="1917" height="1087" alt="image" src="https://github.com/user-attachments/assets/cc10a5c8-df1e-413b-94e5-9a66ab2a724b" />
)

### Bài 2: `bai2-custom-login-dialect`
- **Trang đăng nhập:**
  ![Bài 2 - Trang đăng nhập](<img width="1917" height="1092" alt="image" src="https://github.com/user-attachments/assets/9f86e6a6-46dd-4f44-b52b-c35862498d5c" />
)
- **Trang chủ đăng nhập bằng Username/Email (hiển thị Avatar + FullName trên header):**
  ![Bài 2 - Trang chủ](<img width="1916" height="1087" alt="image" src="https://github.com/user-attachments/assets/00173dfa-4d3c-4a41-9577-80bef5d6a64e" />
)

### Bài 3: `bai3-shop-otp-cloudinary`
- **Trang đăng nhập:**
  ![Bài 3 - Trang đăng nhập](<img width="1917" height="1092" alt="image" src="https://github.com/user-attachments/assets/2c21bb98-da82-4f5b-8557-7f3e698b398d" />
)
- **Trang đăng ký tài khoản:**
  ![Bài 3 - Trang đăng ký](<img width="1917" height="1092" alt="image" src="https://github.com/user-attachments/assets/2df6a45a-e95d-4f50-9e05-d055abbac68a" />
)
- **Email nhận mã OTP & Trang xác thực OTP:**
  ![Bài 3 - Xác thực OTP](<img width="1917" height="1090" alt="image" src="https://github.com/user-attachments/assets/4e621f9b-f526-4c71-a5ac-54fc5156970a" />
)
- **Trang chủ Dashboard (thống kê tổng User & Product):**
  ![Bài 3 - Trang chủ Dashboard](<img width="1917" height="1092" alt="image" src="https://github.com/user-attachments/assets/f1304a0d-f3ed-4e83-8693-c5066bf46b9f" />
)
- **Quản lý User (Danh sách, Tìm kiếm, Phân trang, Số SP):**
  ![Bài 3 - Danh sách người dùng](<img width="1917" height="1087" alt="image" src="https://github.com/user-attachments/assets/1007dca6-3a54-4072-bc56-00cf698f20aa" />
)
- **Form thêm/sửa User:**
  ![Bài 3 - Form người dùng](<img width="1917" height="1086" alt="image" src="https://github.com/user-attachments/assets/0e6d40a2-44f4-4617-b1d3-75779dfd8e9d" />
)
- **Quản lý Product (Danh sách, Tìm kiếm, Phân trang):**
  ![Bài 3 - Danh sách sản phẩm](<img width="1917" height="1087" alt="image" src="https://github.com/user-attachments/assets/0c522ea4-c196-4aa0-b97f-51f6fb60051c" />
)
- **Form thêm/sửa Product (Upload ảnh Cloudinary):**
  ![Bài 3 - Form sản phẩm](<img width="1917" height="1092" alt="image" src="https://github.com/user-attachments/assets/13e417d5-7e77-4d09-bf8d-f404f443b5ed" />
)

