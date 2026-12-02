package com.vcn.products.service;

import com.vcn.products.exception.NotFoundException;
import com.vcn.products.model.Rating;
import com.vcn.products.model.ReviewResponse;
import com.vcn.products.repository.RatingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;

    public RatingServiceImpl(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    @Override
    public Rating findById(Long id) {
        return ratingRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Reseña no encontrada"));
    }

    @Override
    public Page<ReviewResponse> findReviewsFiltered(Long productId, Integer stars, Pageable pageable) {
        Page<Rating> ratings = stars == null
                ? ratingRepository.findByProductId(productId, pageable)
                : ratingRepository.findByProductIdAndStars(productId, stars, pageable);
        return ratings.map(this::toReviewResponse);
    }

    @Override
    public ReviewResponse findReviewByProductIdAndUsername(Long productId, String username) {
        Rating ratingDB = ratingRepository
                .findByProductIdAndUsername(productId, username)
                .orElseThrow(() -> new NotFoundException("Reseña no encontrada"));
        return toReviewResponse(ratingDB);
    }

    private ReviewResponse toReviewResponse(Rating rating) {
        return ReviewResponse.builder()
                .id(rating.getId())
                .stars(rating.getStars())
                .comment(rating.getComment())
                .customerName(rating.getCustomerName())
                .build();
    }
}
