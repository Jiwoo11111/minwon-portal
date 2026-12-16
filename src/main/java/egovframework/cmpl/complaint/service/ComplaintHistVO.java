package egovframework.cmpl.complaint.service;

import java.io.Serializable;
import java.util.Date;

public class ComplaintHistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long histId;
    private long cmplId;
    private String beforeStatus;
    private String beforeStatusNm;
    private String afterStatus;
    private String afterStatusNm;
    private String procId;
    private String procNm;
    private Date procDt;
    private String memo;

    public ComplaintHistVO() {}

    public ComplaintHistVO(long cmplId, String beforeStatus, String afterStatus, String procId, String memo) {
        this.cmplId = cmplId;
        this.beforeStatus = beforeStatus;
        this.afterStatus = afterStatus;
        this.procId = procId;
        this.memo = memo;
    }

    public long getHistId() { return histId; }
    public void setHistId(long histId) { this.histId = histId; }
    public long getCmplId() { return cmplId; }
    public void setCmplId(long cmplId) { this.cmplId = cmplId; }
    public String getBeforeStatus() { return beforeStatus; }
    public void setBeforeStatus(String beforeStatus) { this.beforeStatus = beforeStatus; }
    public String getBeforeStatusNm() { return beforeStatusNm; }
    public void setBeforeStatusNm(String beforeStatusNm) { this.beforeStatusNm = beforeStatusNm; }
    public String getAfterStatus() { return afterStatus; }
    public void setAfterStatus(String afterStatus) { this.afterStatus = afterStatus; }
    public String getAfterStatusNm() { return afterStatusNm; }
    public void setAfterStatusNm(String afterStatusNm) { this.afterStatusNm = afterStatusNm; }
    public String getProcId() { return procId; }
    public void setProcId(String procId) { this.procId = procId; }
    public String getProcNm() { return procNm; }
    public void setProcNm(String procNm) { this.procNm = procNm; }
    public Date getProcDt() { return procDt; }
    public void setProcDt(Date procDt) { this.procDt = procDt; }
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
}
