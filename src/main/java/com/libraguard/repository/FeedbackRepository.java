package com.libraguard.repository;

import com.libraguard.model.Feedback;
import com.libraguard.model.FeedbackStatus;
import com.libraguard.model.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findAllByOrderByCreatedAtDesc();

    List<Feedback> findByTypeOrderByCreatedAtDesc(FeedbackType type);

    List<Feedback> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String userEmail);

    long countByType(FeedbackType type);

    long countByTypeAndStatus(FeedbackType type, FeedbackStatus status);

    long countByStatus(FeedbackStatus status);
}
