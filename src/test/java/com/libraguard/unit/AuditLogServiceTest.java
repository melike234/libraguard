package com.libraguard.unit;

import com.libraguard.service.*;

import com.libraguard.model.AuditLog;
import com.libraguard.repository.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    private AuditLogService auditLogService;

    @BeforeEach
    void setUp() {
        auditLogService = new AuditLogService(auditLogRepository);
    }

    // Test: Audit Log kaydının boşlukları temizlenerek veritabanına yazıldığını test eder.
    @Test
    void record_savesSanitizedAuditLog() {
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        AuditLog saved = auditLogService.record(" admin ", " STOK_ARTIRIM ", " 1984 ", " +3 kopya ");

        assertEquals("admin", saved.getActor());
        assertEquals("STOK_ARTIRIM", saved.getAction());
        assertEquals("1984", saved.getTarget());
        assertEquals("+3 kopya", saved.getDetails());
    }

    // Test: Audit Log listesinin filtre varsa filtreli, yoksa son 100 kaydı getirdiğini test eder.
    @Test
    void listRecent_usesFilterWhenProvidedOrTop100Otherwise() {
        when(auditLogRepository.findTop100ByOrderByCreatedAtDesc()).thenReturn(List.of());
        when(auditLogRepository.findByActionIgnoreCaseOrderByCreatedAtDesc("STOK_ARTIRIM")).thenReturn(List.of());

        auditLogService.listRecent(null);
        auditLogService.listRecent("STOK_ARTIRIM");

        verify(auditLogRepository).findTop100ByOrderByCreatedAtDesc();
        verify(auditLogRepository).findByActionIgnoreCaseOrderByCreatedAtDesc("STOK_ARTIRIM");
    }
}
