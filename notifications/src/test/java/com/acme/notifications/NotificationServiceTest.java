package com.acme.notifications;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

class NotificationServiceTest {

    private final ReportsClient reports = mock(ReportsClient.class);
    private final NotificationService service = new NotificationService(reports);

    @Test
    void reportsSentNotifications() {
        service.send(new NotificationRequest("order-1", "shopper@example.com", "payment.receipt", "Thanks"));

        verify(reports).record("notification.sent", "order-1", null);
    }

    @Test
    void rejectsMissingRecipient() {
        assertThatThrownBy(() -> service.send(new NotificationRequest("order-1", " ", "payment.receipt", "Thanks")))
                .isInstanceOf(IllegalArgumentException.class);

        verify(reports, never()).record(anyString(), anyString(), any());
    }
}
