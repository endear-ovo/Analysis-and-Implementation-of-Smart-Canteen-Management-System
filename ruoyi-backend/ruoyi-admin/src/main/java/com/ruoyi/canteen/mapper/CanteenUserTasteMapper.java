package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenUserTaste;

public interface CanteenUserTasteMapper {
    List<CanteenUserTaste> selectTastesByUserId(Long userId);
    int insertUserTaste(CanteenUserTaste taste);
    int deleteTastesByUserId(Long userId);
    List<Long> selectSimilarUserIds(List<String> tasteTags);
    List<Long> selectDishIdsByUserId(@org.apache.ibatis.annotations.Param("userId") Long userId, @org.apache.ibatis.annotations.Param("limit") int limit);
}
