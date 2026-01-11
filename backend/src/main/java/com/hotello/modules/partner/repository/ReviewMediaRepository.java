package com.hotello.modules.partner.repository;

import com.hotello.modules.partner.model.ReviewMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewMediaRepository extends JpaRepository<ReviewMedia, Integer> {

    List<ReviewMedia> findByReview_IdOrderByDisplayOrderAsc(Integer reviewId);
}
