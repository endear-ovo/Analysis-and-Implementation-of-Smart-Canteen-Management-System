package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenCategory;

public interface CanteenCategoryMapper {
    List<CanteenCategory> selectCategoryList(CanteenCategory category);
    CanteenCategory selectCategoryById(Long id);
    int insertCategory(CanteenCategory category);
    int updateCategory(CanteenCategory category);
    int deleteCategoryById(Long id);
    int countDishByCategoryId(Long categoryId);
}
