package com.shriyansh.reviewms.review;

import com.shriyansh.reviewms.review.messaging.ReviewMessageProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {
    private ReviewService reviewService;
    private ReviewMessageProducer reviewMessageProducer;
    public ReviewController(ReviewService reviewService, ReviewMessageProducer reviewMessageProducer) {
        this.reviewService = reviewService;
        this.reviewMessageProducer = reviewMessageProducer;
    }

    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews(@RequestParam Long companyId) {
        return ResponseEntity.ok(reviewService.getAllReviews(companyId));
    }

    @PostMapping
    public ResponseEntity<String> addReview(@RequestParam Long companyId, @RequestBody Review review) {
        Boolean isAdded = reviewService.addReview(companyId, review);
        if(isAdded) {
            reviewMessageProducer.sendMessage(review);
            return ResponseEntity.status(HttpStatus.CREATED).body("Review added Successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Review Not Saved");
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<Review> getReview(@PathVariable Long reviewId) {
        Review review = reviewService.getReview(reviewId);
        if(review != null) {
            return ResponseEntity.ok(review);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<String> updateReview(@PathVariable Long reviewId, @RequestBody Review updatedReview) {
        Boolean isReviewUpdated = reviewService.updateReview(reviewId, updatedReview);
        if(isReviewUpdated) {
            return ResponseEntity.ok("Review updated successfully");
        }
        return ResponseEntity.status(404).body(null);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String> deleteReview(@PathVariable Long reviewId) {
        Boolean isReviewDeleted =  reviewService.deleteReview(reviewId);
        if(isReviewDeleted) {
            return ResponseEntity.ok("Review Deleted Successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No Review Found");
    }

    @GetMapping("/averageRating")
    public Double getCompanyAverageRating(@RequestParam(("companyId")) Long companyId) {
        return reviewService.getCompanyAverageRating(companyId);
    }
}
