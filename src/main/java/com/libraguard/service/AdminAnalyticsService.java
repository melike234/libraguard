package com.libraguard.service;

import com.libraguard.dto.BookResponse;
import com.libraguard.dto.LoanResponse;
import com.libraguard.dto.ReservationResponse;
import com.libraguard.model.ReservationStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminAnalyticsService {

    public record StockAlert(
            Long bookId,
            String title,
            String author,
            String category,
            int totalCopies,
            int availableCopies,
            long loanCount,
            long waitingCount,
            int recommendedAdd,
            String reason
    ) {}

    private final BookService bookService;
    private final LoanService loanService;
    private final ReservationService reservationService;

    public AdminAnalyticsService(
            BookService bookService,
            LoanService loanService,
            ReservationService reservationService
    ) {
        this.bookService = bookService;
        this.loanService = loanService;
        this.reservationService = reservationService;
    }

    public List<StockAlert> getStockAlerts() {
        List<BookResponse> books = bookService.listBooks(null, null);
        List<LoanResponse> loans = loanService.listLoans(null);
        List<ReservationResponse> waiting = reservationService.listReservations(ReservationStatus.WAITING);

        Map<Long, Long> loanCounts = new HashMap<>();
        for (LoanResponse l : loans) {
            loanCounts.merge(l.bookId(), 1L, Long::sum);
        }
        Map<Long, Long> waitingCounts = new HashMap<>();
        for (ReservationResponse r : waiting) {
            waitingCounts.merge(r.bookId(), 1L, Long::sum);
        }

        return books.stream()
                .filter(b -> {
                    long wc = waitingCounts.getOrDefault(b.id(), 0L);
                    long lc = loanCounts.getOrDefault(b.id(), 0L);
                    return b.availableCopies() == 0
                            || (wc > 0 && b.availableCopies() < wc)
                            || (b.availableCopies() == 1 && lc >= 1);
                })
                .map(b -> {
                    long lc = loanCounts.getOrDefault(b.id(), 0L);
                    long wc = waitingCounts.getOrDefault(b.id(), 0L);
                    int add = (int) Math.max(1, wc - b.availableCopies() + 1);
                    String reason = b.availableCopies() == 0 && wc > 0
                            ? "Stok tükendi · " + wc + " üye sırada bekliyor"
                            : b.availableCopies() == 0
                            ? "Rafta kopya kalmadı · yüksek talep"
                            : wc > b.availableCopies()
                            ? "Sırada " + wc + " üye var · rafta " + b.availableCopies() + " adet"
                            : "Kritik stok (1 adet kaldı)";
                    return new StockAlert(
                            b.id(), b.title(), b.author(), b.category(),
                            b.totalCopies(), b.availableCopies(), lc, wc, add, reason
                    );
                })
                .sorted(Comparator.comparingLong(StockAlert::waitingCount).reversed()
                        .thenComparingLong(StockAlert::loanCount).reversed())
                .toList();
    }

    public Map<String, Long> getCategoryDistribution() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (BookResponse b : bookService.listBooks(null, null)) {
            counts.merge(b.category(), 1L, Long::sum);
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll);
    }

    public Map<String, Long> getTopDemandedBooks(int limit) {
        List<LoanResponse> loans = loanService.listLoans(null);
        List<ReservationResponse> waiting = reservationService.listReservations(ReservationStatus.WAITING);

        Map<String, Long> scores = new HashMap<>();
        for (LoanResponse l : loans) {
            scores.merge(l.bookTitle(), 1L, Long::sum);
        }
        for (ReservationResponse r : waiting) {
            scores.merge(r.bookTitle(), 1L, Long::sum);
        }

        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll);
    }

    public Map<String, Long> getTopFavoritedBooks(int limit) {
        return bookService.listBooks(null, null).stream()
                .filter(b -> b.favoriteCount() != null && b.favoriteCount() > 0)
                .sorted(Comparator.comparingInt(BookResponse::favoriteCount).reversed())
                .limit(limit)
                .collect(LinkedHashMap::new, (m, b) -> m.put(b.title(), b.favoriteCount().longValue()), Map::putAll);
    }
}
