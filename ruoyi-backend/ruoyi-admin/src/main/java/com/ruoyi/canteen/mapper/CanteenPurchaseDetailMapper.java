package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenPurchaseDetail;

public interface CanteenPurchaseDetailMapper {
    List<CanteenPurchaseDetail> selectDetailsByPurchaseId(Long purchaseId);
    int insertPurchaseDetail(CanteenPurchaseDetail detail);
    int deleteDetailsByPurchaseId(Long purchaseId);
}
