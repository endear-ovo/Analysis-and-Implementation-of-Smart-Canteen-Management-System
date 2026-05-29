package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenPurchase;

public interface CanteenPurchaseMapper {
    List<CanteenPurchase> selectPurchaseList(CanteenPurchase purchase);
    CanteenPurchase selectPurchaseById(Long id);
    int insertPurchase(CanteenPurchase purchase);
    int updatePurchase(CanteenPurchase purchase);
    int deletePurchaseById(Long id);
    List<CanteenPurchase> selectUnstockedPurchases();
}
