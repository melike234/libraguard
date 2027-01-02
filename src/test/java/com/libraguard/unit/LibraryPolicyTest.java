package com.libraguard.unit;

import com.libraguard.service.*;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class LibraryPolicyTest {

    // Test: Ödünç alındığında son teslim tarihine 14 gün eklendiğini test eder.
    @Test
    void calculateDueDate_addsFourteenDays() {
        LocalDate borrowDate = LocalDate.of(2026, 1, 1);
        assertThat(LibraryPolicy.calculateDueDate(borrowDate))
                .isEqualTo(LocalDate.of(2026, 1, 15));
    }

    // Test: 14 gün ve içindeki iadelerde gecikme cezasının 0 TL olduğunu test eder.
    @Test
    void calculateFine_returnsZeroWithinFourteenDays() {
        LocalDate dueDate = LocalDate.of(2026, 1, 15);

        assertThat(LibraryPolicy.calculateFine(dueDate, LocalDate.of(2026, 1, 10))).isZero();
        assertThat(LibraryPolicy.calculateFine(dueDate, dueDate)).isZero();
    }

    // Test: Geciken her gün için 5 TL ceza hesaplandığını test eder.
    @Test
    void calculateFine_chargesFiveTlPerLateDay() {
        LocalDate dueDate = LocalDate.of(2026, 1, 15);

        assertThat(LibraryPolicy.calculateFine(dueDate, LocalDate.of(2026, 1, 16))).isEqualTo(5);
        assertThat(LibraryPolicy.calculateFine(dueDate, LocalDate.of(2026, 1, 20))).isEqualTo(25);
    }

    // Test: Gecikme cezasının 150 TL üst sınırını aşmadığını test eder.
    @Test
    void calculateFine_capsAtOneHundredFiftyTl() {
        LocalDate dueDate = LocalDate.of(2026, 1, 15);

        assertThat(LibraryPolicy.calculateFine(dueDate, dueDate.plusDays(30))).isEqualTo(150);
        assertThat(LibraryPolicy.calculateFine(dueDate, dueDate.plusDays(60))).isEqualTo(150);
    }

    // Test: Sadece son teslim tarihi geçtikten sonra gecikmiş (true) döndüğünü test eder.
    @Test
    void isOverdue_returnsTrueOnlyAfterDueDate() {
        LocalDate dueDate = LocalDate.of(2026, 1, 15);

        assertThat(LibraryPolicy.isOverdue(dueDate, dueDate)).isFalse();
        assertThat(LibraryPolicy.isOverdue(dueDate, dueDate.plusDays(1))).isTrue();
    }
}
