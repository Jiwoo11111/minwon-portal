package egovframework.cmpl.stat.service;

import java.io.Serializable;

/** 통계 한 줄 (구분코드/구분명/건수/평균처리일수) */
public class StatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;
    private String label;
    private int cnt;
    private double avgDays;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public int getCnt() { return cnt; }
    public void setCnt(int cnt) { this.cnt = cnt; }
    public double getAvgDays() { return avgDays; }
    public void setAvgDays(double avgDays) { this.avgDays = avgDays; }
}
