package com.ruoyi.canteen.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.canteen.domain.*;
import com.ruoyi.canteen.mapper.*;
import com.ruoyi.canteen.service.ICanteenManagerService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;

@Service
public class CanteenManagerServiceImpl implements ICanteenManagerService {

    @Autowired private CanteenWindowMapper windowMapper;
    @Autowired private CanteenConfigMapper configMapper;
    @Autowired private CanteenMaterialMapper materialMapper;
    @Autowired private CanteenSupplierMapper supplierMapper;
    @Autowired private CanteenPurchaseMapper purchaseMapper;
    @Autowired private CanteenPurchaseDetailMapper purchaseDetailMapper;
    @Autowired private CanteenInventoryMapper inventoryMapper;
    @Autowired private CanteenDishMapper dishMapper;
    @Autowired private CanteenOrderMapper orderMapper;
    @Autowired private CanteenReviewMapper reviewMapper;

    // ========== 窗口管理 ==========
    @Override public List<CanteenWindow> selectWindowList(CanteenWindow window) { return windowMapper.selectWindowList(window); }
    @Override public CanteenWindow selectWindowById(Long id) { return windowMapper.selectWindowById(id); }
    @Override public int insertWindow(CanteenWindow window) { return windowMapper.insertWindow(window); }
    @Override public int updateWindow(CanteenWindow window) { return windowMapper.updateWindow(window); }

    @Override
    public int deleteWindowById(Long id) {
        if (windowMapper.countPendingOrdersByWindowId(id) > 0)
            throw new ServiceException("该窗口有待取餐订单，无法删除");
        return windowMapper.deleteWindowById(id);
    }

    // ========== 经营状态 ==========
    @Override
    public String getBusinessStatus() {
        CanteenConfig config = configMapper.selectConfigByKey("business_status");
        return config != null ? config.getConfigValue() : "open";
    }

    @Override
    public int setBusinessStatus(String status) {
        CanteenConfig config = new CanteenConfig();
        config.setConfigKey("business_status");
        config.setConfigValue(status);
        return configMapper.updateConfigValue(config);
    }

    // ========== 原料管理 ==========
    @Override public List<CanteenMaterial> selectMaterialList(CanteenMaterial material) { return materialMapper.selectMaterialList(material); }
    @Override public CanteenMaterial selectMaterialById(Long id) { return materialMapper.selectMaterialById(id); }
    @Override public int insertMaterial(CanteenMaterial material) { return materialMapper.insertMaterial(material); }
    @Override public int updateMaterial(CanteenMaterial material) { return materialMapper.updateMaterial(material); }

    @Override
    public int deleteMaterialById(Long id) {
        if (materialMapper.countDishUseMaterial(id) > 0)
            throw new ServiceException("该原料已被菜品使用，无法删除");
        return materialMapper.deleteMaterialById(id);
    }

    // ========== 供应商管理 ==========
    @Override public List<CanteenSupplier> selectSupplierList(CanteenSupplier supplier) { return supplierMapper.selectSupplierList(supplier); }
    @Override public CanteenSupplier selectSupplierById(Long id) { return supplierMapper.selectSupplierById(id); }
    @Override public int insertSupplier(CanteenSupplier supplier) { return supplierMapper.insertSupplier(supplier); }
    @Override public int updateSupplier(CanteenSupplier supplier) { return supplierMapper.updateSupplier(supplier); }
    @Override public int deleteSupplierById(Long id) { return supplierMapper.deleteSupplierById(id); }

    // ========== 采购管理 ==========
    @Override public List<CanteenPurchase> selectPurchaseList(CanteenPurchase purchase) { return purchaseMapper.selectPurchaseList(purchase); }
    @Override public CanteenPurchase selectPurchaseById(Long id) {
        CanteenPurchase purchase = purchaseMapper.selectPurchaseById(id);
        if (purchase != null) purchase.setDetails(purchaseDetailMapper.selectDetailsByPurchaseId(id));
        return purchase;
    }

    @Override
    @Transactional
    public int insertPurchase(CanteenPurchase purchase) {
        purchase.setPurchaseNo("P" + System.currentTimeMillis());
        purchase.setStatus("pending");
        purchaseMapper.insertPurchase(purchase);
        if (purchase.getDetails() != null) {
            for (CanteenPurchaseDetail detail : purchase.getDetails()) {
                detail.setPurchaseId(purchase.getId());
                purchaseDetailMapper.insertPurchaseDetail(detail);
            }
        }
        return 1;
    }

    @Override
    @Transactional
    public int updatePurchase(CanteenPurchase purchase) {
        CanteenPurchase exist = purchaseMapper.selectPurchaseById(purchase.getId());
        if (!"pending".equals(exist.getStatus())) throw new ServiceException("仅待审核状态可编辑");
        purchaseDetailMapper.deleteDetailsByPurchaseId(purchase.getId());
        if (purchase.getDetails() != null) {
            for (CanteenPurchaseDetail detail : purchase.getDetails()) {
                detail.setPurchaseId(purchase.getId());
                purchaseDetailMapper.insertPurchaseDetail(detail);
            }
        }
        return purchaseMapper.updatePurchase(purchase);
    }

    @Override
    public int deletePurchaseById(Long id) {
        CanteenPurchase exist = purchaseMapper.selectPurchaseById(id);
        if (!"pending".equals(exist.getStatus())) throw new ServiceException("仅待审核状态可删除");
        purchaseDetailMapper.deleteDetailsByPurchaseId(id);
        return purchaseMapper.deletePurchaseById(id);
    }

    @Override
    public int auditPurchase(Long id, String status, String auditBy, String remark) {
        if (!"approved".equals(status) && !"rejected".equals(status))
            throw new ServiceException("审核状态无效");
        CanteenPurchase purchase = purchaseMapper.selectPurchaseById(id);
        if (!"pending".equals(purchase.getStatus())) throw new ServiceException("该采购单已审核，无法重复操作");
        purchase.setStatus(status);
        purchase.setAuditBy(auditBy);
        purchase.setAuditTime(new Date());
        purchase.setAuditRemark(remark);
        return purchaseMapper.updatePurchase(purchase);
    }

    @Override
    @Transactional
    public int stockInPurchase(Long id) {
        CanteenPurchase purchase = purchaseMapper.selectPurchaseById(id);
        if (!"approved".equals(purchase.getStatus())) throw new ServiceException("采购单状态异常，无法入库");
        List<CanteenPurchaseDetail> details = purchaseDetailMapper.selectDetailsByPurchaseId(id);
        for (CanteenPurchaseDetail detail : details) {
            CanteenInventory inv = inventoryMapper.selectInventoryByMaterialId(detail.getMaterialId());
            if (inv == null) {
                inv = new CanteenInventory();
                inv.setMaterialId(detail.getMaterialId());
                inv.setStock(BigDecimal.ZERO);
                inv.setAlertThreshold(BigDecimal.valueOf(100));
                inventoryMapper.insertInventory(inv);
            }
            inventoryMapper.updateStock(detail.getMaterialId(), detail.getQuantity());
        }
        purchase.setStatus("stocked");
        return purchaseMapper.updatePurchase(purchase);
    }

    // ========== 库存管理 ==========
    @Override public List<CanteenInventory> selectInventoryList(CanteenInventory inventory) { return inventoryMapper.selectInventoryList(inventory); }
    @Override public int updateStock(Long materialId, BigDecimal delta) { return inventoryMapper.updateStock(materialId, delta); }
    @Override public int updateAlertThreshold(CanteenInventory inventory) { return inventoryMapper.updateAlertThreshold(inventory); }
    @Override public List<CanteenInventory> selectLowStockList() { return inventoryMapper.selectLowStockList(); }

    // ========== 经营分析 ==========
    @Override
    public Map<String, Object> getSalesTrend(String period) {
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();
        int days = "week".equals(period) ? 7 : ("month".equals(period) ? 30 : 7);
        cal.add(Calendar.DAY_OF_MONTH, -days);
        Date startDate = cal.getTime();

        List<CanteenOrder> orders = orderMapper.selectSalesTrend(startDate, endDate);
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<BigDecimal> sales = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        for (CanteenOrder o : orders) {
            dates.add(sdf.format(o.getCreateTime()));
            sales.add(o.getTotalPrice());
        }
        result.put("dates", dates);
        result.put("sales", sales);
        result.put("total", sales.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put("count", orderMapper.countOrdersByDateRange(startDate, endDate));
        return result;
    }

    @Override
    public List<CanteenDish> getTopDishes(int limit) { return dishMapper.selectHotDishes(limit); }

    @Override
    public List<Map<String, Object>> getWindowEfficiency() {
        List<CanteenWindow> windows = windowMapper.selectWindowList(null);
        // 查询每个窗口的订单量和平均出餐时间
        List<CanteenOrder> allOrders = orderMapper.selectOrderList(null);
        Map<Long, List<CanteenOrder>> grouped = new HashMap<>();
        for (CanteenOrder o : allOrders) {
            if (o.getWindowId() != null && o.getPrepareTime() != null && o.getPayTime() != null) {
                grouped.computeIfAbsent(o.getWindowId(), k -> new ArrayList<>()).add(o);
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (CanteenWindow w : windows) {
            Map<String, Object> item = new HashMap<>();
            item.put("windowId", w.getId());
            item.put("windowNo", w.getWindowNo());
            item.put("maxLoad", w.getMaxLoad());
            item.put("currentLoad", w.getCurrentLoad());
            item.put("status", w.getStatus());
            List<CanteenOrder> windowOrders = grouped.getOrDefault(w.getId(), Collections.emptyList());
            item.put("orderCount", windowOrders.size());
            if (!windowOrders.isEmpty()) {
                long totalSec = 0;
                for (CanteenOrder o : windowOrders) {
                    totalSec += (o.getPrepareTime().getTime() - o.getPayTime().getTime()) / 1000;
                }
                item.put("avgProcessTime", totalSec / windowOrders.size());
            } else {
                item.put("avgProcessTime", 0);
            }
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> getReviewAnalysis(Long dishId) {
        Map<String, Object> result = new HashMap<>();
        List<Integer> ratingCounts = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            ratingCounts.add(reviewMapper.countByRatingRange(dishId, i, i));
        }
        result.put("ratingCounts", ratingCounts);

        if (dishId != null) {
            CanteenReview query = new CanteenReview();
            query.setDishId(dishId);
            query.setRating(3);
            List<CanteenReview> lowRated = reviewMapper.selectReviewList(query);
            result.put("lowRated", lowRated);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getSalesPrediction(int days) {
        // 移动平均法: 取过去N天平均作为预测
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date startDate = cal.getTime();

        List<CanteenOrder> history = orderMapper.selectSalesTrend(startDate, endDate);
        BigDecimal total = BigDecimal.ZERO;
        for (CanteenOrder o : history) total = total.add(o.getTotalPrice());
        BigDecimal avg = history.isEmpty() ? BigDecimal.ZERO :
                total.divide(BigDecimal.valueOf(history.size()), 2, RoundingMode.HALF_UP);

        List<Map<String, Object>> predictions = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        for (int i = 1; i <= days; i++) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, i);
            Map<String, Object> item = new HashMap<>();
            item.put("date", sdf.format(cal.getTime()));
            item.put("predictedSales", avg);
            predictions.add(item);
        }
        return predictions;
    }
}
