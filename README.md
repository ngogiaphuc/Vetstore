# 🐾 VetCare Clinic - Hệ Thống Quản Lý Phòng Khám & Đặt Lịch Dịch Vụ Thú Y

Hệ thống quản lý phòng khám và đặt lịch khám thú y trực tuyến được xây dựng trên nền tảng **Spring Boot 3 (Java 21)**, **Spring Security 6**, **JWT**, **Spring Data JPA**, **MySQL**, kết hợp giao diện **React 19 + Vite + Tailwind CSS**.

Tài liệu báo cáo chi tiết đầy đủ xem tại: [BAO_CAO_DO_AN_THU_Y.md](./BAO_CAO_DO_AN_THU_Y.md)

---

## 🌟 TÍNH NĂNG NỔI BẬT ĐÁP ỨNG TIÊU CHÍ ĐỒ ÁN

- [x] **Đăng nhập Google (Gmail)**: Hỗ trợ 1-click Google Sign-in tại màn hình Login, tự động tạo tài khoản và đồng bộ JWT token.
- [x] **Phân quyền người dùng (3 nhóm)**:
  - `CUSTOMER` / `USER`: Khách hàng, quản lý thú cưng, đặt lịch khám, thanh toán VNPay, chat AI.
  - `VET`: Bác sĩ thú y, duyệt ca khám, ghi bệnh án và kê đơn thuốc điện tử.
  - `ADMIN`: Quản trị viên, quản lý gói dịch vụ thú y, đối soát doanh thu VNPay.
- [x] **Thanh toán trực tuyến VNPay Sandbox**: Tích hợp thuật toán HMAC-SHA512, sinh URL thanh toán an toàn, xác thực chữ ký số Return/IPN và cập nhật trạng thái `PAID`.
- [x] **Spring Data JPA & Hibernate**: Thiết kế đầy đủ Entity: `Pet`, `Doctor`, `VetService`, `Appointment`, `MedicalRecord`, `Payment`, `VetReview`.
- [x] **Gửi Email bằng Spring Email**: Tự động gửi email HTML xác nhận lịch hẹn và email hóa đơn thanh toán VNPay.
- [x] **Kiến trúc phân tách chuẩn**: Dự án Backend (`vetstore-api`) + Dự án Frontend (`vetstore-user`).
- [x] **Giao diện hiện đại (14 màn hình)**: Trang chủ, Danh mục dịch vụ, Đặt lịch khám, Hồ sơ thú cưng, Lịch hẹn của tôi, Thanh toán VNPay, Chatbot AI Bác sĩ Thú y, Đăng nhập, Đăng ký, Profile, Dashboard Admin, Quản lý ca khám & Bệnh án, Quản lý dịch vụ, Lịch sử thanh toán.
- [x] **⭐ Tích hợp AI (Điểm cộng)**: Chatbot Bác sĩ Thú y AI (Google Gemini 2.5 + Expert Rule Engine) tư vấn triệu chứng nôn ói, sốt, tiêu chảy, hướng dẫn sơ cứu thú cưng 24/7.
- [x] **⭐ Kiến trúc Microservice & Cloud (Điểm cộng)**: Docker Compose trọn gói, tài liệu hướng dẫn deploy Render / Railway / Vercel.

## Notification Microservice & SMTP

Hệ thống có notification-service độc lập tại cổng `4001`, giao tiếp với backend qua REST và API key nội bộ.
Chi tiết cấu hình Gmail SMTP, Docker Compose, healthcheck và smoke test SMTP:
[docs/MICROSERVICE_AND_SMTP_GUIDE.md](./docs/MICROSERVICE_AND_SMTP_GUIDE.md)

---

## 🚀 HƯỚNG DẪN KHỞI CHẠY HỆ THỐNG

### 1. Khởi chạy Backend (`vetstore-api`)
```powershell
cd vetstore-api
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

# H2 trong bộ nhớ: dữ liệu mất khi backend dừng
.\mvnw.cmd spring-boot:run "-Dstart-class=com.vetstore.VetStoreApiApplication" "-Dspring-boot.run.profiles=h2"
```
- Dùng MySQL: cấu hình `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` rồi bỏ tùy chọn profile H2.
- JWT secret nên được lưu an toàn và giữ ổn định giữa các lần chạy. Cấu hình riêng VNPay, Azure và email nếu cần dùng các dịch vụ đó.
- API Base URL: `http://localhost:8080/api`
- Swagger UI Documentation: `http://localhost:8080/swagger-ui.html`

### 2. Khởi chạy Frontend (`vetstore-user`)
```bash
cd vetstore-user

# Khởi chạy server phát triển
npm run dev
```
- Truy cập trình duyệt: `http://localhost:5173`

---

## 🔑 TÀI KHOẢN MẪU THỬ NGHIỆM

| Nhóm quyền | Username | Password | Vai trò & Chức năng |
|:---|:---|:---|:---|
| **Khách hàng (Customer)** | `customer` | `customer123` | Quản lý thú cưng, đặt lịch, thanh toán VNPay |
| **Bác sĩ thú y (Vet)** | `vet` | `vet123` | Quản lý ca khám, kê đơn thuốc, ghi bệnh án |
| **Quản trị viên (Admin)** | `admin` | `admin123` | Toàn quyền quản trị hệ thống, doanh thu, dịch vụ |
| **Đăng nhập Google** | Nút trên giao diện | - | Tự động tạo tài khoản qua Gmail |
