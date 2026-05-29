package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenDishMaterial;

public interface CanteenDishMaterialMapper {
    List<CanteenDishMaterial> selectDishMaterialsByDishId(Long dishId);
    int insertDishMaterial(CanteenDishMaterial dm);
    int updateDishMaterial(CanteenDishMaterial dm);
    int deleteDishMaterialById(Long id);
    int deleteDishMaterialsByDishId(Long dishId);
}
