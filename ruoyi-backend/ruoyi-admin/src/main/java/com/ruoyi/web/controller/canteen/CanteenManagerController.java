package com.ruoyi.web.controller.canteen;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.canteen.domain.*;
import com.ruoyi.canteen.service.ICanteenDishService;
import com.ruoyi.canteen.service.ICanteenManagerService;
import com.ruoyi.canteen.service.ICanteenOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.service.ISysNoticeService;

@RestController
@RequestMapping("/canteen/manager")
public class CanteenManagerController extends BaseController {

    @Autowired private ICanteenManagerService managerService;
    @Autowired private ICanteenDishService dishService;
    @Autowired private ICanteenOrderService orderService;
    @Autowired private ISysNoticeService noticeService;

    // ===== 窗口管理 =====
    @GetMapping("/window/list")
    public TableDataInfo windowList(CanteenWindow window) { startPage(); return getDataTable(managerService.selectWindowList(window)); }
    @GetMapping("/window/{id}") public AjaxResult windowDetail(@PathVariable Long id) { return success(managerService.selectWindowById(id)); }
    @PostMapping("/window") public AjaxResult addWindow(@RequestBody CanteenWindow window) { return toAjax(managerService.insertWindow(window)); }
    @PutMapping("/window") public AjaxResult editWindow(@RequestBody CanteenWindow window) { return toAjax(managerService.updateWindow(window)); }
    @DeleteMapping("/window/{id}") public AjaxResult delWindow(@PathVariable Long id) {
        try { return toAjax(managerService.deleteWindowById(id)); } catch (Exception e) { return error(e.getMessage()); }
    }

    // ===== 经营状态 =====
    @Anonymous
    @GetMapping("/businessStatus") public AjaxResult businessStatus() { return AjaxResult.success("status", managerService.getBusinessStatus()); }
    @PostMapping("/businessStatus") public AjaxResult setBusinessStatus(@RequestBody Map<String, String> body) {
        managerService.setBusinessStatus(body.get("status")); return success();
    }

    // ===== 公告通知 =====
    @GetMapping("/notice/list")
    public TableDataInfo noticeList() {
        startPage();
        SysNotice notice = new SysNotice();
        notice.setStatus("0");
        return getDataTable(noticeService.selectNoticeList(notice));
    }

    @PostMapping("/notice/publish")
    public AjaxResult publishNotice(@RequestBody SysNotice notice) {
        notice.setCreateBy(SecurityUtils.getUsername());
        notice.setNoticeType("1");
        notice.setStatus("0");
        return toAjax(noticeService.insertNotice(notice));
    }

    @DeleteMapping("/notice/{noticeIds}")
    public AjaxResult deleteNotice(@PathVariable Long[] noticeIds) {
        return toAjax(noticeService.deleteNoticeByIds(noticeIds));
    }

    // ===== 菜品分类(与顾客端共享) =====
    @Anonymous
    @GetMapping("/category/list") public TableDataInfo categoryList() { return getDataTable(dishService.selectCategoryList()); }
    @GetMapping("/category/{id}") public AjaxResult categoryDetail(@PathVariable Long id) { return success(dishService.selectCategoryById(id)); }
    @PostMapping("/category") public AjaxResult addCategory(@RequestBody CanteenCategory c) { return toAjax(dishService.insertCategory(c)); }
    @PutMapping("/category") public AjaxResult editCategory(@RequestBody CanteenCategory c) { return toAjax(dishService.updateCategory(c)); }
    @DeleteMapping("/category/{id}") public AjaxResult delCategory(@PathVariable Long id) {
        try { return toAjax(dishService.deleteCategoryById(id)); } catch (Exception e) { return error(e.getMessage()); }
    }

    // ===== 菜品管理 =====
    @GetMapping("/dish/list") public TableDataInfo dishList(CanteenDish dish) { startPage(); return getDataTable(dishService.selectDishList(dish)); }
    @GetMapping("/dish/{id}") public AjaxResult dishDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("dish", dishService.selectDishById(id));
        result.put("materials", dishService.selectDishMaterials(id));
        return success(result);
    }
    @PostMapping("/dish") public AjaxResult addDish(@RequestBody CanteenDish dish) { return toAjax(dishService.insertDish(dish)); }
    @PutMapping("/dish") public AjaxResult editDish(@RequestBody CanteenDish dish) { return toAjax(dishService.updateDish(dish)); }
    @DeleteMapping("/dish/{id}") public AjaxResult delDish(@PathVariable Long id) { return toAjax(dishService.deleteDishById(id)); }

    // ===== 菜品原料配置 =====
    @PostMapping("/dishMaterial") public AjaxResult addDishMaterial(@RequestBody CanteenDishMaterial dm) { return toAjax(dishService.insertDishMaterial(dm)); }
    @PutMapping("/dishMaterial") public AjaxResult editDishMaterial(@RequestBody CanteenDishMaterial dm) { return toAjax(dishService.updateDishMaterial(dm)); }
    @DeleteMapping("/dishMaterial/{id}") public AjaxResult delDishMaterial(@PathVariable Long id) { return toAjax(dishService.deleteDishMaterialById(id)); }

    // ===== 原料管理 =====
    @GetMapping("/material/list") public TableDataInfo materialList(CanteenMaterial material) { startPage(); return getDataTable(managerService.selectMaterialList(material)); }
    @GetMapping("/material/{id}") public AjaxResult materialDetail(@PathVariable Long id) { return success(managerService.selectMaterialById(id)); }
    @PostMapping("/material") public AjaxResult addMaterial(@RequestBody CanteenMaterial m) { return toAjax(managerService.insertMaterial(m)); }
    @PutMapping("/material") public AjaxResult editMaterial(@RequestBody CanteenMaterial m) { return toAjax(managerService.updateMaterial(m)); }
    @DeleteMapping("/material/{id}") public AjaxResult delMaterial(@PathVariable Long id) {
        try { return toAjax(managerService.deleteMaterialById(id)); } catch (Exception e) { return error(e.getMessage()); }
    }

    // ===== 供应商管理 =====
    @GetMapping("/supplier/list") public TableDataInfo supplierList(CanteenSupplier s) { startPage(); return getDataTable(managerService.selectSupplierList(s)); }
    @GetMapping("/supplier/{id}") public AjaxResult supplierDetail(@PathVariable Long id) { return success(managerService.selectSupplierById(id)); }
    @PostMapping("/supplier") public AjaxResult addSupplier(@RequestBody CanteenSupplier s) { return toAjax(managerService.insertSupplier(s)); }
    @PutMapping("/supplier") public AjaxResult editSupplier(@RequestBody CanteenSupplier s) { return toAjax(managerService.updateSupplier(s)); }
    @DeleteMapping("/supplier/{id}") public AjaxResult delSupplier(@PathVariable Long id) { return toAjax(managerService.deleteSupplierById(id)); }

    // ===== 采购管理 =====
    @GetMapping("/purchase/list") public TableDataInfo purchaseList(CanteenPurchase p) { startPage(); return getDataTable(managerService.selectPurchaseList(p)); }
    @GetMapping("/purchase/{id}") public AjaxResult purchaseDetail(@PathVariable Long id) { return success(managerService.selectPurchaseById(id)); }
    @PostMapping("/purchase") public AjaxResult addPurchase(@RequestBody CanteenPurchase p) { return toAjax(managerService.insertPurchase(p)); }
    @PutMapping("/purchase") public AjaxResult editPurchase(@RequestBody CanteenPurchase p) {
        try { return toAjax(managerService.updatePurchase(p)); } catch (Exception e) { return error(e.getMessage()); }
    }
    @DeleteMapping("/purchase/{id}") public AjaxResult delPurchase(@PathVariable Long id) {
        try { return toAjax(managerService.deletePurchaseById(id)); } catch (Exception e) { return error(e.getMessage()); }
    }
    @PostMapping("/purchase/audit/{id}") public AjaxResult auditPurchase(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            return toAjax(managerService.auditPurchase(id, body.get("status"),
                    SecurityUtils.getUsername(), body.getOrDefault("remark", "")));
        } catch (Exception e) { return error(e.getMessage()); }
    }
    @PostMapping("/purchase/stockIn/{id}") public AjaxResult stockInPurchase(@PathVariable Long id) {
        try { return toAjax(managerService.stockInPurchase(id)); } catch (Exception e) { return error(e.getMessage()); }
    }

    // ===== 库存管理 =====
    @GetMapping("/inventory/list") public TableDataInfo inventoryList(CanteenInventory inv) { startPage(); return getDataTable(managerService.selectInventoryList(inv)); }
    @PutMapping("/inventory/stock") public AjaxResult updateStock(@RequestBody Map<String, Object> body) {
        Long materialId = Long.valueOf(body.get("materialId").toString());
        BigDecimal delta = new BigDecimal(body.get("delta").toString());
        return toAjax(managerService.updateStock(materialId, delta));
    }
    @PutMapping("/inventory/threshold") public AjaxResult updateThreshold(@RequestBody CanteenInventory inv) { return toAjax(managerService.updateAlertThreshold(inv)); }
    @GetMapping("/inventory/lowStock") public TableDataInfo lowStockList() { return getDataTable(managerService.selectLowStockList()); }

    // ===== 图片上传 =====
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String uploadDir = "C:/ruoyi/uploadPath/dish/";
            java.io.File dir = new java.io.File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            java.io.File dest = new java.io.File(uploadDir + fileName);
            file.transferTo(dest);
            return success("/profile/dish/" + fileName);
        } catch (Exception e) {
            return error("上传失败: " + e.getMessage());
        }
    }

    // ===== KPI仪表盘 =====
    @GetMapping("/analysis/kpi")
    public AjaxResult kpiDashboard() {
        Map<String, Object> kpi = new HashMap<>();
        kpi.put("todayRevenue", managerService.getSalesTrend("day").get("total"));
        kpi.put("todayOrders", managerService.getSalesTrend("day").get("count"));
        kpi.put("pendingOrders", orderService.selectOrdersByStatus("accepted").size());
        kpi.put("lowStockCount", managerService.selectLowStockList().size());
        return success(kpi);
    }

    // ===== 经营分析 =====
    @GetMapping("/analysis/salesTrend")
    public AjaxResult salesTrend(@RequestParam(defaultValue = "week") String period) {
        return success(managerService.getSalesTrend(period));
    }

    @GetMapping("/analysis/topDishes")
    public AjaxResult topDishes(@RequestParam(defaultValue = "10") int limit) {
        return success(managerService.getTopDishes(limit));
    }

    @GetMapping("/analysis/salesPrediction")
    public AjaxResult salesPrediction(@RequestParam(defaultValue = "3") int days) {
        return success(managerService.getSalesPrediction(days));
    }

    @GetMapping("/analysis/windowEfficiency")
    public AjaxResult windowEfficiency() { return success(managerService.getWindowEfficiency()); }

    @GetMapping("/analysis/reviewAnalysis")
    public AjaxResult reviewAnalysis(@RequestParam(required = false) Long dishId) {
        return success(managerService.getReviewAnalysis(dishId));
    }
}
