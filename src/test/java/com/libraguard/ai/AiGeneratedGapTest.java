package com.libraguard.ai;

import com.libraguard.service.LibraryPolicy;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bu test sinifi ai-agent/ai_gap_test_agent.py tarafindan JaCoCo bosluk (gap)
 * analizi sonucunda ayri klasore otomatik olarak uretilmistir.
 */
class AiGeneratedGapTest {

    // Test: AI Gap: 14. gün (0 TL), 15. gün (5 TL) ve 30+ gün (150 TL tavan) ceza sınırlarını test eder.
    @Test
    void policyFineBoundaryAroundDayFourteenAndThirty() {
        LocalDate due = LocalDate.of(2026, 5, 15);
        assertThat(LibraryPolicy.calculateFine(due, due)).isZero();
        assertThat(LibraryPolicy.calculateFine(due, due.plusDays(1))).isEqualTo(5);
        assertThat(LibraryPolicy.calculateFine(due, due.plusDays(29))).isEqualTo(145);
        assertThat(LibraryPolicy.calculateFine(due, due.plusDays(30))).isEqualTo(150);
        assertThat(LibraryPolicy.calculateFine(due, due.plusDays(45))).isEqualTo(150);
    }

    // Test: AI Gap: Teslim tarihinden önce, aynı gün ve sonra gecikme kontrolünü test eder.
    @Test
    void policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate() {
        LocalDate due = LocalDate.of(2026, 6, 10);
        assertThat(LibraryPolicy.isOverdue(due, due.minusDays(1))).isFalse();
        assertThat(LibraryPolicy.isOverdue(due, due)).isFalse();
        assertThat(LibraryPolicy.isOverdue(due, due.plusDays(1))).isTrue();
    }
}
