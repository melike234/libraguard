package com.libraguard.unit;

import com.libraguard.service.*;

import com.libraguard.dto.BookResponse;
import com.libraguard.dto.LoanResponse;
import com.libraguard.dto.ReservationResponse;
import com.libraguard.model.LoanStatus;
import com.libraguard.model.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAnalyticsServiceTest {

    @Mock
    private BookService bookService;

    @Mock
    private LoanService loanService;

    @Mock
    private ReservationService reservationService;

    private AdminAnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AdminAnalyticsService(bookService, loanService, reservationService);
    }

    // Test: Tükenen kitapların sıra talebine göre sıralı stok uyarısı ürettiğini test eder.
    @Test
    void getStockAlerts_returnsDepletedBooksSortedByWaitingDemand() {
        BookResponse depleted = new BookResponse(1L, "1984", "Orwell", "9780451524935", "Roman", 1, 0, null, null);
        BookResponse plenty = new BookResponse(2L, "Clean Code", "Martin", "9780132350884", "Yazılım", 4, 3, null, null);
        when(bookService.listBooks(null, null)).thenReturn(List.of(depleted, plenty));
        when(loanService.listLoans(null)).thenReturn(List.of(
                new LoanResponse(1L, 1L, "1984", "9780451524935", 1L, "Elif", LocalDate.now(), LocalDate.now().plusDays(14), null, LoanStatus.ACTIVE, false, 0)
        ));
        when(reservationService.listReservations(ReservationStatus.WAITING)).thenReturn(List.of(
                new ReservationResponse(1L, 1L, "1984", "Orwell", 2L, "Ayşe", ReservationStatus.WAITING, LocalDateTime.now()),
                new ReservationResponse(2L, 1L, "1984", "Orwell", 3L, "Mehmet", ReservationStatus.WAITING, LocalDateTime.now())
        ));

        List<AdminAnalyticsService.StockAlert> alerts = analyticsService.getStockAlerts();

        assertEquals(1, alerts.size());
        assertEquals("1984", alerts.get(0).title());
        assertEquals(2L, alerts.get(0).waitingCount());
        assertEquals(3, alerts.get(0).recommendedAdd());
    }

    // Test: Kategori dağılımının doğru gruplanıp büyükten küçüğe sıralandığını test eder.
    @Test
    void getCategoryDistribution_groupsAndSortsDescending() {
        when(bookService.listBooks(null, null)).thenReturn(List.of(
                new BookResponse(1L, "A", "X", "1111111111", "Yazılım", 2, 2, null, null),
                new BookResponse(2L, "B", "Y", "2222222222", "Roman", 2, 2, null, null),
                new BookResponse(3L, "C", "Z", "3333333333", "Yazılım", 2, 2, null, null)
        ));

        Map<String, Long> dist = analyticsService.getCategoryDistribution();

        assertEquals(2L, dist.get("Yazılım"));
        assertEquals(1L, dist.get("Roman"));
        assertEquals("Yazılım", dist.keySet().iterator().next());
    }
}
