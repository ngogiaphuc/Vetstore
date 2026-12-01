# Notification Microservice & SMTP

## Kiến trúc

```mermaid
flowchart LR
    C[React Client] --> B[Backend Spring Boot]
    B -->|REST + X-Internal-Api-Key| N[Notification Service :4001]
    N -->|SMTP| S[SMTP Server]
```

## Biến môi trường

| Biến | Service | Mặc định | Ý nghĩa |
|---|---|---:|---|
| NOTIFICATION_SERVICE_URL | Backend | http://localhost:4001 | URL nội bộ của notification-service |
| INTERNAL_API_KEY | Backend + Notification | change-me-in-production | Khóa xác thực giao tiếp nội bộ |
| NOTIFICATION_SERVICE_TIMEOUT_MS | Backend | 5000 | Timeout mỗi lần gọi HTTP |
| MAIL_ENABLED | Notification | true | Bật/tắt gửi SMTP |
| SMTP_HOST | Notification | rỗng | Máy chủ SMTP |
| SMTP_PORT | Notification | 587 | Cổng SMTP |
| SMTP_SECURE | Notification | false | Bật SSL cho cổng 465 |
| SMTP_USER | Notification | rỗng | Tài khoản SMTP |
| SMTP_PASS | Notification | rỗng | Mật khẩu/App Password; không log |
| SMTP_FROM_NAME | Notification | VetCare Clinic | Tên người gửi |
| SMTP_FROM_EMAIL | Notification | SMTP_USER | Địa chỉ người gửi |

## Cấu hình Gmail

1. Bật xác minh 2 bước cho tài khoản Gmail.
2. Tạo App Password trong phần Google Account -> Security -> App passwords.
3. Cấu hình cổng 587:
   - `SMTP_HOST=smtp.gmail.com`
   - `SMTP_PORT=587`
   - `SMTP_SECURE=false`
   - `SMTP_USER=<gmail>`
   - `SMTP_PASS=<16 ký tự App Password>`
4. Với cổng 465 đặt `SMTP_SECURE=true`, `SMTP_PORT=465`; đặt `SMTP_STARTTLS=false` nếu chạy provider yêu cầu SSL trực tiếp.

## Chạy local độc lập

Terminal 1:

```powershell
cd services/notification-service
..\..\vetstore-api\mvnw.cmd spring-boot:run
```

Terminal 2:

```powershell
cd vetstore-api
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd vetstore-user
npm run dev
```

## Chạy Docker Compose

Tạo file `.env` ở root từ `.env.example` của từng service rồi chạy:

```powershell
docker compose up --build
```

## Kiểm tra health

```powershell
curl.exe http://localhost:4001/health
curl.exe http://localhost:8080/swagger-ui.html
```

## Smoke SMTP thật

```powershell
$env:INTERNAL_API_KEY="giá-trị-trùng-compose"
.\scripts\test-smtp-email.ps1 -Recipient "dia-chi-nhan@example.com"
```

Lệnh gửi lần lượt email xác nhận đặt lịch và email hóa đơn. Không SMTP thật thì đặt `MAIL_ENABLED=false` để chạy ở chế độ queued.

## Kiểm thử API

Thiếu hoặc sai API key phải trả `401/403`:

```powershell
curl.exe -i http://localhost:4001/api/v1/notifications/invoice
```

Gửi payload booking với key hợp lệ:

```powershell
curl.exe -X POST http://localhost:4001/api/v1/notifications/booking-confirmation `
  -H "X-Internal-Api-Key: $env:INTERNAL_API_KEY" `
  -H "Content-Type: application/json" `
  -d '{"recipientEmail":"customer@example.com","customerName":"Test","appointmentCode":"VET-TEST","petName":"Milo","serviceName":"Kham","doctorName":"Dr Linh","appointmentDate":"2026-12-02","appointmentTime":"09:30:00","totalAmount":250000,"paymentStatus":"UNPAID"}'
```

Log backend ghi trạng thái request và các lỗi kết nối. Notification service ghi `messageId`, recipient và lỗi SMTP nhưng không ghi `SMTP_PASS`.
