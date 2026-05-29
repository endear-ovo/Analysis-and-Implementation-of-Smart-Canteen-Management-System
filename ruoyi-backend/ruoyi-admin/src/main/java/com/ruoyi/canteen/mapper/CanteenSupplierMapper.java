package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenSupplier;

public interface CanteenSupplierMapper {
    List<CanteenSupplier> selectSupplierList(CanteenSupplier supplier);
    CanteenSupplier selectSupplierById(Long id);
    int insertSupplier(CanteenSupplier supplier);
    int updateSupplier(CanteenSupplier supplier);
    int deleteSupplierById(Long id);
}
