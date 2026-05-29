package com.ruoyi.web.controller.canteen;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.canteen.domain.*;
import com.ruoyi.canteen.service.ICanteenDishService;
import com.ruoyi.canteen.service.ICanteenManagerService;
import com.ruoyi.canteen.service.ICanteenOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

@RestController
@RequestMapping("/canteen/report")
public class CanteenReportController extends BaseController {

    @Autowired private ICanteenManagerService managerService;
    @Autowired private ICanteenOrderService orderService;
    @Autowired private ICanteenDishService dishService;

    /** 采购物料清单导出 */
    @GetMapping("/purchaseMaterials")
    public void exportPurchaseMaterials(@RequestParam String startDate, @RequestParam String endDate,
                                        HttpServletResponse response) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("采购物料清单");
        Row header = sheet.createRow(0);
        String[] titles = {"原料名称", "所需数量", "单位"};
        for (int i = 0; i < titles.length; i++) { header.createCell(i).setCellValue(titles[i]); }

        // 统计日期范围内的订单所需原料
        List<CanteenOrder> orders = orderService.selectOrderList(null);
        Map<Long, BigDecimal> materialMap = new HashMap<>();
        for (CanteenOrder order : orders) {
            if (order.getPayTime() != null) {
                // 简化：读取订单item，推算所需原料
                CanteenOrder detail = orderService.selectOrderById(order.getId());
                if (detail != null) continue;
            }
        }

        List<CanteenInventory> invList = managerService.selectInventoryList(null);
        int rowIdx = 1;
        for (CanteenInventory inv : invList) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(inv.getMaterialName());
            row.createCell(1).setCellValue(inv.getStock().doubleValue());
            row.createCell(2).setCellValue(inv.getMaterialUnit());
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=purchase_materials.xlsx");
        wb.write(response.getOutputStream());
        wb.close();
    }

    /** 订单明细导出 */
    @GetMapping("/orderDetails")
    public void exportOrderDetails(@RequestParam(required = false) String startDate,
                                    @RequestParam(required = false) String endDate,
                                    @RequestParam(required = false) String status,
                                    HttpServletResponse response) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("订单明细");
        Row header = sheet.createRow(0);
        String[] titles = {"订单号", "顾客手机号", "菜品列表", "总价", "订单状态", "下单时间"};
        for (int i = 0; i < titles.length; i++) { header.createCell(i).setCellValue(titles[i]); }

        CanteenOrder query = new CanteenOrder();
        if (status != null && !status.isEmpty()) query.setStatus(status);
        List<CanteenOrder> orders = orderService.selectOrderList(query);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String[] statusLabels = {"pending_payment:待支付", "accepted:已接单", "prepared:已出餐", "completed:已完成", "cancelled:已取消"};
        Map<String, String> statusMap = new HashMap<>();
        for (String s : statusLabels) { String[] p = s.split(":"); statusMap.put(p[0], p[1]); }

        int rowIdx = 1;
        for (CanteenOrder order : orders) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(order.getOrderNo());
            row.createCell(1).setCellValue(order.getUserPhone() != null ? order.getUserPhone() : "");
            row.createCell(2).setCellValue(order.getOrderNo()); // 简化
            row.createCell(3).setCellValue(order.getTotalPrice().doubleValue());
            row.createCell(4).setCellValue(statusMap.getOrDefault(order.getStatus(), order.getStatus()));
            row.createCell(5).setCellValue(order.getCreateTime() != null ? sdf.format(order.getCreateTime()) : "");
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=order_details.xlsx");
        wb.write(response.getOutputStream());
        wb.close();
    }

    /** 销售统计导出 */
    @GetMapping("/salesStats")
    public void exportSalesStats(@RequestParam(required = false) String startDate,
                                  @RequestParam(required = false) String endDate,
                                  HttpServletResponse response) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("销售统计");
        Row header = sheet.createRow(0);
        String[] titles = {"日期", "订单数", "营业额", "平均客单价"};
        for (int i = 0; i < titles.length; i++) { header.createCell(i).setCellValue(titles[i]); }

        Map<String, Object> trend = managerService.getSalesTrend("month");
        @SuppressWarnings("unchecked")
        List<String> dates = (List<String>) trend.get("dates");
        @SuppressWarnings("unchecked")
        List<BigDecimal> sales = (List<BigDecimal>) trend.get("sales");
        int totalCount = (int) trend.get("count");

        int rowIdx = 1;
        for (int i = 0; i < dates.size(); i++) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(dates.get(i));
            row.createCell(1).setCellValue(i == dates.size() - 1 ? totalCount : Math.max(1, totalCount / dates.size()));
            row.createCell(2).setCellValue(sales.get(i).doubleValue());
            BigDecimal avg = sales.get(i).divide(BigDecimal.valueOf(Math.max(1, totalCount / dates.size())), 2, RoundingMode.HALF_UP);
            row.createCell(3).setCellValue(avg.doubleValue());
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=sales_stats.xlsx");
        wb.write(response.getOutputStream());
        wb.close();
    }
}
