param(
    [Parameter(Mandatory = $true)]
    [string]$Recipient,
    [string]$BaseUrl = "http://localhost:4001",
    [string]$ApiKey = $env:INTERNAL_API_KEY
)

if ([string]::IsNullOrWhiteSpace($ApiKey)) {
    throw "Set INTERNAL_API_KEY in the environment or pass -ApiKey."
}

$headers = @{
    "X-Internal-Api-Key" = $ApiKey
    "Content-Type" = "application/json"
}

$booking = @{
    recipientEmail = $Recipient
    customerName = "Khách kiểm thử SMTP"
    appointmentCode = "VET-SMOKE-001"
    petName = "Milo"
    serviceName = "Khám tổng quát"
    doctorName = "Bác sĩ kiểm thử"
    appointmentDate = "2026-12-02"
    appointmentTime = "09:30:00"
    totalAmount = 250000
    paymentStatus = "UNPAID"
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/notifications/booking-confirmation" -Headers $headers -Body $booking

$invoice = @{
    recipientEmail = $Recipient
    customerName = "Khách kiểm thử SMTP"
    appointmentCode = "VET-SMOKE-001"
    amount = 250000
    paymentMethod = "VNPAY"
    bankCode = "NCB"
    transactionNo = "SMOKE-TEST-001"
    paymentTime = "2026-12-02T10:00:00"
    status = "SUCCESS"
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/notifications/invoice" -Headers $headers -Body $invoice
