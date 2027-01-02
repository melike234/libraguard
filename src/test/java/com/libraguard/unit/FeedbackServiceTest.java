package com.libraguard.unit;

import com.libraguard.service.*;

import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Feedback;
import com.libraguard.model.FeedbackStatus;
import com.libraguard.model.FeedbackType;
import com.libraguard.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService(feedbackRepository);
    }

    // Test: Şikayet/öneri kaydının alanları temizlenerek OPEN durumunda kaydedildiğini test eder.
    @Test
    void create_savesComplaintWithTrimmedFields() {
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0));

        Feedback saved = feedbackService.create(
                FeedbackType.COMPLAINT,
                " Stok Yetersizliği ",
                " 1984 tükendi ",
                " Yeni kopya eklensin ",
                "Ayşe Yılmaz",
                "ayse@libraguard.local"
        );

        assertEquals(FeedbackType.COMPLAINT, saved.getType());
        assertEquals(FeedbackStatus.OPEN, saved.getStatus());
        assertEquals("Stok Yetersizliği", saved.getCategory());
        assertEquals("1984 tükendi", saved.getSubject());
    }

    // Test: Boş başlık veya açıklamayla bildirim gönderilemediğini test eder.
    @Test
    void create_rejectsBlankSubjectOrMessage() {
        assertThrows(BusinessRuleException.class, () ->
                feedbackService.create(FeedbackType.SUGGESTION, "Genel", "   ", "Mesaj", "Ayşe", "ayse@x.com"));
        assertThrows(BusinessRuleException.class, () ->
                feedbackService.create(FeedbackType.SUGGESTION, "Genel", "Başlık", "  ", "Ayşe", "ayse@x.com"));
    }

    // Test: Admin yanıtının ve durum güncellemesinin kaydedildiğini test eder.
    @Test
    void respond_updatesStatusAndAdminReply() {
        Feedback existing = new Feedback(
                FeedbackType.COMPLAINT, "Stok Yetersizliği", "Başlık", "Mesaj", "Ayşe", "ayse@x.com"
        );
        existing.setId(5L);
        when(feedbackRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0));

        Feedback updated = feedbackService.respond(5L, FeedbackStatus.RESOLVED, " +3 kopya eklendi ");

        assertEquals(FeedbackStatus.RESOLVED, updated.getStatus());
        assertEquals("+3 kopya eklendi", updated.getAdminReply());
        assertNotNull(updated.getUpdatedAt());
    }

    // Test: Olmayan bildirime yanıt verilmeye çalışıldığında hata fırlatıldığını test eder.
    @Test
    void respond_throwsWhenNotFound() {
        when(feedbackRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
                feedbackService.respond(99L, FeedbackStatus.IN_PROGRESS, "İnceleniyor"));
    }

    // Test: Şikayet/öneri sayıları, çözüm oranı (%) ve en yoğun konunun doğru hesaplandığını test eder.
    @Test
    void buildAnalytics_calculatesCountsResolutionRateAndTopTopic() {
        Feedback f1 = new Feedback(FeedbackType.COMPLAINT, "Stok Yetersizliği", "A", "M", "U1", "u1@x.com");
        Feedback f2 = new Feedback(FeedbackType.SUGGESTION, "Stok Yetersizliği", "B", "M", "U2", "u2@x.com");
        f2.setStatus(FeedbackStatus.RESOLVED);
        Feedback f3 = new Feedback(FeedbackType.SUGGESTION, "Arayüz", "C", "M", "U3", "u3@x.com");
        f3.setStatus(FeedbackStatus.IN_PROGRESS);
        when(feedbackRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(f1, f2, f3));

        Map<String, Object> analytics = feedbackService.buildAnalytics();

        assertEquals(3L, analytics.get("total"));
        assertEquals(1L, analytics.get("complaints"));
        assertEquals(2L, analytics.get("suggestions"));
        assertEquals(1L, analytics.get("openComplaints"));
        assertEquals(1L, analytics.get("openSuggestions"));
        assertEquals(1L, analytics.get("resolved"));
        assertEquals(33, analytics.get("resolutionRate"));
        assertEquals("Stok Yetersizliği", analytics.get("topTopic"));
    }
}
