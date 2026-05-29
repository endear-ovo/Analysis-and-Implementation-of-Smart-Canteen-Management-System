package com.ruoyi.canteen.service;

import java.util.List;
import com.ruoyi.canteen.domain.*;

public interface ICanteenDishService {
    // 分类
    List<CanteenCategory> selectCategoryList();
    CanteenCategory selectCategoryById(Long id);
    int insertCategory(CanteenCategory category);
    int updateCategory(CanteenCategory category);
    int deleteCategoryById(Long id);

    // 菜品
    List<CanteenDish> selectDishList(CanteenDish dish);
    CanteenDish selectDishById(Long id);
    int insertDish(CanteenDish dish);
    int updateDish(CanteenDish dish);
    int deleteDishById(Long id);
    List<CanteenDish> selectHotDishes(int limit);

    // 菜品原料关联
    List<CanteenDishMaterial> selectDishMaterials(Long dishId);
    int insertDishMaterial(CanteenDishMaterial dm);
    int updateDishMaterial(CanteenDishMaterial dm);
    int deleteDishMaterialById(Long id);

    // 收藏
    List<CanteenFavorite> selectFavorites(Long userId);
    int addFavorite(Long userId, Long dishId);
    int removeFavorite(Long userId, Long dishId);
    boolean isFavorite(Long userId, Long dishId);
}
