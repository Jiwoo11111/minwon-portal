package egovframework.cmpl.code.service;

import java.io.Serializable;
import java.util.Date;

public class CodeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String groupCd;
    private String code;
    private String codeNm;
    private int sortOrd;
    private String useYn = "Y";
    private String regId;
    private Date regDt;
    private String modId;
    private Date modDt;

    public String getGroupCd() { return groupCd; }
    public void setGroupCd(String groupCd) { this.groupCd = groupCd; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getCodeNm() { return codeNm; }
    public void setCodeNm(String codeNm) { this.codeNm = codeNm; }
    public int getSortOrd() { return sortOrd; }
    public void setSortOrd(int sortOrd) { this.sortOrd = sortOrd; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
    public String getModId() { return modId; }
    public void setModId(String modId) { this.modId = modId; }
    public Date getModDt() { return modDt; }
    public void setModDt(Date modDt) { this.modDt = modDt; }
}
