package com.ruoyi.canteen.domain;

public class CanteenWindow {
    private Long id;
    private String windowNo;
    private Integer maxLoad;
    private Integer currentLoad;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getWindowNo() { return windowNo; }
    public void setWindowNo(String windowNo) { this.windowNo = windowNo; }
    public Integer getMaxLoad() { return maxLoad; }
    public void setMaxLoad(Integer maxLoad) { this.maxLoad = maxLoad; }
    public Integer getCurrentLoad() { return currentLoad; }
    public void setCurrentLoad(Integer currentLoad) { this.currentLoad = currentLoad; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
