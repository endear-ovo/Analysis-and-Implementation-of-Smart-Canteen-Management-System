package com.ruoyi.canteen.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import com.ruoyi.canteen.domain.*;

public interface ICanteenManagerService {
    // 窗口管理
    List<CanteenWindow> selectWindowList(CanteenWindow window);
    CanteenWindow selectWindowById(Long id);
    int insertWindow(CanteenWindow window);
    int updateWindow(CanteenWindow window);
    int deleteWindowById(Long id);

    // 经营状态
    String getBusinessStatus();
    int setBusinessStatus(String status);

    // 原料管理
    List<CanteenMaterial> selectMaterialList(CanteenMaterial material);
    CanteenMaterial selectMaterialById(Long id);
    int insertMaterial(CanteenMaterial material);
    int updateMaterial(CanteenMaterial material);
    int deleteMaterialById(Long id);

    // 供应商管理
    List<CanteenSupplier> selectSupplierList(CanteenSupplier supplier);
    CanteenSupplier selectSupplierById(Long id);
    int insertSupplier(CanteenSupplier supplier);
    int updateSupplier(CanteenSupplier supplier);
    int deleteSupplierById(Long id);

    // 采购管理
    List<CanteenPurchase> selectPurchaseList(CanteenPurchase purchase);
    CanteenPurchase selectPurchaseById(Long id);
    int insertPurchase(CanteenPurchase purchase);
    int updatePurchase(CanteenPurchase purchase);
    int deletePurchaseById(Long id);
    int auditPurchase(Long id, String status, String auditBy, String remark);
    int stockInPurchase(Long id);

    // 库存管理
    List<CanteenInventory> selectInventoryList(CanteenInventory inventory);
    int updateStock(Long materialId, BigDecimal delta);
    int updateAlertThreshold(CanteenInventory inventory);
    List<CanteenInventory> selectLowStockList();

    // 经营分析
    Map<String, Object> getSalesTrend(String period);
    List<CanteenDish> getTopDishes(int limit);
    List<Map<String, Object>> getWindowEfficiency();
    Map<String, Object> getReviewAnalysis(Long dishId);
    List<Map<String, Object>> getSalesPrediction(int days);
}
