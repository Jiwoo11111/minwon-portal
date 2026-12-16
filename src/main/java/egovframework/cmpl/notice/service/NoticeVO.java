package egovframework.cmpl.notice.service;

import java.io.Serializable;
import java.util.Date;

public class NoticeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long noticeId;
    private String title;
    private String content;
    private int viewCnt;
    private String regId;
    private String regNm;
    private Date regDt;
    private String modId;
    private Date modDt;
    private int fileCnt;

    public long getNoticeId() { return noticeId; }
    public void setNoticeId(long noticeId) { this.noticeId = noticeId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getViewCnt() { return viewCnt; }
    public void setViewCnt(int viewCnt) { this.viewCnt = viewCnt; }
    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
    public String getRegNm() { return regNm; }
    public void setRegNm(String regNm) { this.regNm = regNm; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
    public String getModId() { return modId; }
    public void setModId(String modId) { this.modId = modId; }
    public Date getModDt() { return modDt; }
    public void setModDt(Date modDt) { this.modDt = modDt; }
    public int getFileCnt() { return fileCnt; }
    public void setFileCnt(int fileCnt) { this.fileCnt = fileCnt; }
}
