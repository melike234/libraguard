package com.libraguard.service;

import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Feedback;
import com.libraguard.model.FeedbackStatus;
import com.libraguard.model.FeedbackType;
import com.libraguard.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    @Transactional
    public Feedback create(
            FeedbackType type,
            String category,
            String subject,
            String message,
            String userName,
            String userEmail
    ) {
        if (subject == null || subject.isBlank()) {
            throw new BusinessRuleException("Konu başlığı boş olamaz.");
        }
        if (message == null || message.isBlank()) {
            throw new BusinessRuleException("Açıklama alanı boş olamaz.");
        }
        String safeCategory = (category == null || category.isBlank()) ? "Genel" : category.trim();
        Feedback fb = new Feedback(
                type != null ? type : FeedbackType.SUGGESTION,
                safeCategory,
                subject.trim(),
                message.trim(),
                userName,
                userEmail
        );
        return feedbackRepository.save(fb);
    }

    @Transactional(readOnly = true)
    public List<Feedback> listAll() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Feedback> listByType(FeedbackType type) {
        return feedbackRepository.findByTypeOrderByCreatedAtDesc(type);
    }

    @Transactional(readOnly = true)
    public List<Feedback> listByUserEmail(String email) {
        return feedbackRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @Transactional
    public Feedback respond(Long id, FeedbackStatus status, String adminReply) {
        Feedback fb = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bildirim bulunamadı: " + id));
        if (status != null) {
            fb.setStatus(status);
        }
        if (adminReply != null) {
            fb.setAdminReply(adminReply.trim());
        }
        fb.setUpdatedAt(LocalDateTime.now());
        return feedbackRepository.save(fb);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> buildAnalytics() {
        List<Feedback> all = feedbackRepository.findAllByOrderByCreatedAtDesc();
        long total = all.size();
        long complaints = all.stream().filter(f -> f.getType() == FeedbackType.COMPLAINT).count();
        long suggestions = all.stream().filter(f -> f.getType() == FeedbackType.SUGGESTION).count();
        long openComplaints = all.stream()
                .filter(f -> f.getType() == FeedbackType.COMPLAINT && f.getStatus() != FeedbackStatus.RESOLVED)
                .count();
        long openSuggestions = all.stream()
                .filter(f -> f.getType() == FeedbackType.SUGGESTION && f.getStatus() != FeedbackStatus.RESOLVED)
                .count();
        long resolved = all.stream().filter(f -> f.getStatus() == FeedbackStatus.RESOLVED).count();
        int resolutionRate = total == 0 ? 0 : (int) Math.round((resolved * 100.0) / total);

        Map<String, Long> categoryBreakdown = new LinkedHashMap<>();
        for (Feedback f : all) {
            categoryBreakdown.merge(f.getCategory(), 1L, Long::sum);
        }

        String topTopic = categoryBreakdown.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Henüz veri yok");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("complaints", complaints);
        result.put("suggestions", suggestions);
        result.put("openComplaints", openComplaints);
        result.put("openSuggestions", openSuggestions);
        result.put("resolved", resolved);
        result.put("resolutionRate", resolutionRate);
        result.put("categoryBreakdown", categoryBreakdown);
        result.put("topTopic", topTopic);
        return result;
    }
}
