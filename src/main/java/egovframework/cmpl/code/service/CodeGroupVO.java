package egovframework.cmpl.code.service;

import java.io.Serializable;
import java.util.Date;

public class CodeGroupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String groupCd;
    private String groupNm;
    private String groupDc;
    private String useYn = "Y";
    private int codeCnt;
    private String regId;
    private Date regDt;
    private String modId;
    private Date modDt;

    public String getGroupCd() { return groupCd; }
    public void setGroupCd(String groupCd) { this.groupCd = groupCd; }
    public String getGroupNm() { return groupNm; }
    public void setGroupNm(String groupNm) { this.groupNm = groupNm; }
    public String getGroupDc() { return groupDc; }
    public void setGroupDc(String groupDc) { this.groupDc = groupDc; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public int getCodeCnt() { return codeCnt; }
    public void setCodeCnt(int codeCnt) { this.codeCnt = codeCnt; }
    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
    public String getModId() { return modId; }
    public void setModId(String modId) { this.modId = modId; }
    public Date getModDt() { return modDt; }
    public void setModDt(Date modDt) { this.modDt = modDt; }
}
