package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenMaterial;

public interface CanteenMaterialMapper {
    List<CanteenMaterial> selectMaterialList(CanteenMaterial material);
    CanteenMaterial selectMaterialById(Long id);
    int insertMaterial(CanteenMaterial material);
    int updateMaterial(CanteenMaterial material);
    int deleteMaterialById(Long id);
    int countDishUseMaterial(Long materialId);
}
