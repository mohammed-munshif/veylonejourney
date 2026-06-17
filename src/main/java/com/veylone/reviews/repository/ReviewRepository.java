package com.veylone.reviews.repository;

import com.veylone.reviews.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // All approved reviews, newest first
    List<Review> findByApprovedTrueOrderByCreatedAtDesc();

    // All reviews for admin (approved + pending), newest first
    List<Review> findAllByOrderByCreatedAtDesc();

    // Count approved reviews
    long countByApprovedTrue();
}
