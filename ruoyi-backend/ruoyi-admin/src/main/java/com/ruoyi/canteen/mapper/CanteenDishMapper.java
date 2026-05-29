package com.ruoyi.canteen.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.canteen.domain.CanteenDish;

public interface CanteenDishMapper {
    List<CanteenDish> selectDishList(CanteenDish dish);
    CanteenDish selectDishById(Long id);
    int insertDish(CanteenDish dish);
    int updateDish(CanteenDish dish);
    int deleteDishById(Long id);
    List<CanteenDish> selectHotDishes(@Param("limit") int limit);
    List<CanteenDish> selectRecommendedDishes(@Param("dishIds") List<Long> dishIds);
    int updateDishSales(@Param("dishId") Long dishId, @Param("quantity") int quantity);
    int updateDishRating(@Param("dishId") Long dishId);
}
