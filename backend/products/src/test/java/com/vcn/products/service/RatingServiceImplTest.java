package com.vcn.products.service;

import com.vcn.products.model.Rating;
import com.vcn.products.model.ReviewResponse;
import com.vcn.products.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RatingServiceImplTest {

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingServiceImpl ratingService;

    @Test
    void findReviewsFiltered_withStars_returnsPageReviewResponse() {
        Pageable pageable = PageRequest.of(0, 5);
        List<Rating> ratings = List.of(rating(1L, 1), rating(3L, 3));
        Page<Rating> page = new PageImpl<>(ratings, pageable, 2);
        when(ratingRepository.findByProductIdAndStars(1L, 3, pageable)).thenReturn(page);

        Page<ReviewResponse> reviews = ratingService.findReviewsFiltered(1L, 3, pageable);

        assertThat(reviews.getContent()).extracting(
                ReviewResponse::id,
                ReviewResponse::stars,
                ReviewResponse::comment,
                ReviewResponse::customerName
        ).containsExactly(
                tuple(1L, 1, "bla bla bla", "vicente"),
                tuple(3L, 3, "bla bla bla", "vicente"));
        assertThat(reviews).hasSize(2);
        assertThat(reviews.getNumber()).isZero();
        assertThat(reviews.getTotalPages()).isOne();
        assertThat(reviews.getContent().getFirst().stars()).isEqualTo(1);
        verify(ratingRepository, never()).findByProductId(any(), any());
    }

    @Test
    void findReviewsFiltered_withoutStars_returnsPageReviewResponse() {
        Pageable pageable = PageRequest.of(0, 5);
        List<Rating> ratings = List.of(rating(1L, 1), rating(3L, 3));

        Page<Rating> page = new PageImpl<>(ratings, pageable, 2);

        when(ratingRepository.findByProductId(1L, pageable)).thenReturn(page);

        Page<ReviewResponse> reviews = ratingService.findReviewsFiltered(1L, null, pageable);

        assertThat(reviews.getContent()).extracting(
                ReviewResponse::id,
                ReviewResponse::stars,
                ReviewResponse::comment,
                ReviewResponse::customerName
        ).containsExactly(
                tuple(1L, 1, "bla bla bla", "vicente"),
                tuple(3L, 3, "bla bla bla", "vicente")
        );
        assertThat(reviews).hasSize(2);
        assertThat(reviews.getNumber()).isZero();
        assertThat(reviews.getTotalPages()).isOne();
        assertThat(reviews.getContent().getFirst().stars()).isEqualTo(1);
        verify(ratingRepository, never()).findByProductIdAndStars(any(), anyInt(), any());
    }

    private Rating rating(Long id, Integer stars) {
        return Rating
                .builder()
                .id(id)
                .stars(stars)
                .comment("bla bla bla")
                .customerName("vicente")
                .username("vicente@gmail.com")
                .product(null)
                .build();
    }
}
