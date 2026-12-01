package com.vetcare.notification;

import com.vetcare.notification.controller.NotificationController;
import com.vetcare.notification.controller.HealthController;
import com.vetcare.notification.dto.NotificationResponse;
import com.vetcare.notification.service.EmailNotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({NotificationController.class, HealthController.class})
@Import(com.vetcare.notification.security.InternalApiKeyFilter.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmailNotificationService emailNotificationService;

    @MockBean
    private JavaMailSender mailSender;

    @Test
    void bookingEndpointRejectsMissingApiKey() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/booking-confirmation")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invoiceEndpointRejectsInvalidApiKey() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/invoice")
                        .header("X-Internal-Api-Key", "wrong")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void bookingEndpointAcceptsInternalApiKey() throws Exception {
        when(emailNotificationService.sendBookingConfirmation(any()))
                .thenReturn(new NotificationResponse("QUEUED", null, "customer@example.com"));

        mockMvc.perform(post("/api/v1/notifications/booking-confirmation")
                        .header("X-Internal-Api-Key", "test-internal-key")
                        .contentType("application/json")
                        .content("""
                                {"recipientEmail":"customer@example.com","customerName":"Test","appointmentCode":"VET-1"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void healthEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/health")).andExpect(status().isOk());
    }
}
