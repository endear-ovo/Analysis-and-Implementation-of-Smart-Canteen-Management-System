package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenFavorite;

public interface CanteenFavoriteMapper {
    List<CanteenFavorite> selectFavoritesByUserId(Long userId);
    int insertFavorite(CanteenFavorite favorite);
    int deleteFavorite(@org.apache.ibatis.annotations.Param("userId") Long userId, @org.apache.ibatis.annotations.Param("dishId") Long dishId);
    int countFavorite(@org.apache.ibatis.annotations.Param("userId") Long userId, @org.apache.ibatis.annotations.Param("dishId") Long dishId);
}
