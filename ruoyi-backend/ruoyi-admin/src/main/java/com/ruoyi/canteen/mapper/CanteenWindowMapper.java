package com.ruoyi.canteen.mapper;

import java.util.List;
import com.ruoyi.canteen.domain.CanteenWindow;

public interface CanteenWindowMapper {
    List<CanteenWindow> selectWindowList(CanteenWindow window);
    CanteenWindow selectWindowById(Long id);
    CanteenWindow selectWindowWithMaxCapacity();
    int insertWindow(CanteenWindow window);
    int updateWindow(CanteenWindow window);
    int deleteWindowById(Long id);
    int incrementLoad(Long windowId);
    int decrementLoad(Long windowId);
    int countPendingOrdersByWindowId(Long windowId);
}
