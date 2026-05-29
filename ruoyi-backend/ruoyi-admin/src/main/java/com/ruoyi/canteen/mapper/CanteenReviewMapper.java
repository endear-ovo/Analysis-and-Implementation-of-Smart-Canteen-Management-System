package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenReview;

public interface CanteenReviewMapper {
    List<CanteenReview> selectReviewList(CanteenReview review);
    List<CanteenReview> selectReviewsByDishId(Long dishId);
    int insertReview(CanteenReview review);
    int countByRatingRange(@org.apache.ibatis.annotations.Param("dishId") Long dishId, @org.apache.ibatis.annotations.Param("minRating") int minRating, @org.apache.ibatis.annotations.Param("maxRating") int maxRating);
}
