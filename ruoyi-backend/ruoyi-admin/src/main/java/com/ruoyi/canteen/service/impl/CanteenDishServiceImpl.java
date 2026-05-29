package com.ruoyi.canteen.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.canteen.domain.*;
import com.ruoyi.canteen.mapper.*;
import com.ruoyi.canteen.service.ICanteenDishService;
import com.ruoyi.common.exception.ServiceException;

@Service
public class CanteenDishServiceImpl implements ICanteenDishService {

    @Autowired private CanteenCategoryMapper categoryMapper;
    @Autowired private CanteenDishMapper dishMapper;
    @Autowired private CanteenDishMaterialMapper dishMaterialMapper;
    @Autowired private CanteenFavoriteMapper favoriteMapper;

    @Override public List<CanteenCategory> selectCategoryList() { return categoryMapper.selectCategoryList(null); }
    @Override public CanteenCategory selectCategoryById(Long id) { return categoryMapper.selectCategoryById(id); }
    @Override public int insertCategory(CanteenCategory category) { return categoryMapper.insertCategory(category); }
    @Override public int updateCategory(CanteenCategory category) { return categoryMapper.updateCategory(category); }

    @Override
    public int deleteCategoryById(Long id) {
        if (categoryMapper.countDishByCategoryId(id) > 0)
            throw new ServiceException("该分类下有菜品，无法删除");
        return categoryMapper.deleteCategoryById(id);
    }

    @Override public List<CanteenDish> selectDishList(CanteenDish dish) { return dishMapper.selectDishList(dish); }
    @Override public CanteenDish selectDishById(Long id) { return dishMapper.selectDishById(id); }
    @Override public int insertDish(CanteenDish dish) { return dishMapper.insertDish(dish); }
    @Override public int updateDish(CanteenDish dish) { return dishMapper.updateDish(dish); }

    @Override
    public int deleteDishById(Long id) {
        dishMaterialMapper.deleteDishMaterialsByDishId(id);
        return dishMapper.deleteDishById(id);
    }

    @Override public List<CanteenDish> selectHotDishes(int limit) { return dishMapper.selectHotDishes(limit); }
    @Override public List<CanteenDishMaterial> selectDishMaterials(Long dishId) { return dishMaterialMapper.selectDishMaterialsByDishId(dishId); }
    @Override public int insertDishMaterial(CanteenDishMaterial dm) { return dishMaterialMapper.insertDishMaterial(dm); }
    @Override public int updateDishMaterial(CanteenDishMaterial dm) { return dishMaterialMapper.updateDishMaterial(dm); }
    @Override public int deleteDishMaterialById(Long id) { return dishMaterialMapper.deleteDishMaterialById(id); }

    @Override public List<CanteenFavorite> selectFavorites(Long userId) { return favoriteMapper.selectFavoritesByUserId(userId); }
    @Override public int addFavorite(Long userId, Long dishId) {
        if (favoriteMapper.countFavorite(userId, dishId) > 0) return 0;
        CanteenFavorite f = new CanteenFavorite(); f.setUserId(userId); f.setDishId(dishId);
        return favoriteMapper.insertFavorite(f);
    }
    @Override public int removeFavorite(Long userId, Long dishId) { return favoriteMapper.deleteFavorite(userId, dishId); }
    @Override public boolean isFavorite(Long userId, Long dishId) { return favoriteMapper.countFavorite(userId, dishId) > 0; }
}
