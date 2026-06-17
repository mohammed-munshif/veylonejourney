package com.veylone.reviews.service;

import com.veylone.reviews.dto.ReviewRequest;
import com.veylone.reviews.dto.ReviewResponse;
import com.veylone.reviews.model.Review;
import com.veylone.reviews.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy");

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<ReviewResponse> getApprovedReviews() {
        return reviewRepository.findByApprovedTrueOrderByCreatedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ReviewResponse createReview(ReviewRequest req) {
        Review review = new Review();
        review.setName(req.getName());
        review.setCountry(req.getCountry() != null ? req.getCountry() : "Traveller");
        review.setFlag(req.getFlag() != null ? req.getFlag() : "🌍");
        review.setRating(req.getRating());
        review.setText(req.getText());
        Review saved = reviewRepository.save(review);
        log.info("Review saved id={}", saved.getId());
        return toResponse(saved);
    }

    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ReviewResponse approveReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found: " + id));
        review.setApproved(true);
        return toResponse(reviewRepository.save(review));
    }

    public void deleteReview(Long id) {
        if (!reviewRepository.existsById(id)) throw new RuntimeException("Review not found: " + id);
        reviewRepository.deleteById(id);
    }

    private ReviewResponse toResponse(Review r) {
        ReviewResponse res = new ReviewResponse();
        res.setId(r.getId());
        res.setName(r.getName());
        res.setCountry(r.getCountry());
        res.setFlag(r.getFlag());
        res.setRating(r.getRating());
        res.setText(r.getText());
        res.setDate(r.getCreatedAt() != null ? r.getCreatedAt().format(DISPLAY_FORMAT) : "");
        res.setCreatedAt(r.getCreatedAt());
        res.setApproved(r.isApproved());
        return res;
    }
}
