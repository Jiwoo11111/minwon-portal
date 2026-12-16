package egovframework.cmpl.complaint.service;

import java.io.Serializable;
import java.util.Date;

import egovframework.cmpl.cmm.util.MaskingUtil;

public class ComplaintVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long cmplId;
    private String userId;
    private String userNm;
    private String telNo;
    private String email;
    private String cmplTypeCd;
    private String cmplTypeNm;
    private String title;
    private String content;
    private String statusCd;
    private String statusNm;
    private String answer;
    private String answerId;
    private String answerNm;
    private Date answerDt;
    private Date endDt;
    private Date regDt;
    private String modId;
    private Date modDt;
    private int fileCnt;

    public String getUserNmMasked() { return MaskingUtil.name(userNm); }
    public String getTelNoMasked() { return MaskingUtil.tel(telNo); }
    public String getEmailMasked() { return MaskingUtil.email(email); }

    public long getCmplId() { return cmplId; }
    public void setCmplId(long cmplId) { this.cmplId = cmplId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserNm() { return userNm; }
    public void setUserNm(String userNm) { this.userNm = userNm; }
    public String getTelNo() { return telNo; }
    public void setTelNo(String telNo) { this.telNo = telNo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCmplTypeCd() { return cmplTypeCd; }
    public void setCmplTypeCd(String cmplTypeCd) { this.cmplTypeCd = cmplTypeCd; }
    public String getCmplTypeNm() { return cmplTypeNm; }
    public void setCmplTypeNm(String cmplTypeNm) { this.cmplTypeNm = cmplTypeNm; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getStatusCd() { return statusCd; }
    public void setStatusCd(String statusCd) { this.statusCd = statusCd; }
    public String getStatusNm() { return statusNm; }
    public void setStatusNm(String statusNm) { this.statusNm = statusNm; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getAnswerId() { return answerId; }
    public void setAnswerId(String answerId) { this.answerId = answerId; }
    public String getAnswerNm() { return answerNm; }
    public void setAnswerNm(String answerNm) { this.answerNm = answerNm; }
    public Date getAnswerDt() { return answerDt; }
    public void setAnswerDt(Date answerDt) { this.answerDt = answerDt; }
    public Date getEndDt() { return endDt; }
    public void setEndDt(Date endDt) { this.endDt = endDt; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
    public String getModId() { return modId; }
    public void setModId(String modId) { this.modId = modId; }
    public Date getModDt() { return modDt; }
    public void setModDt(Date modDt) { this.modDt = modDt; }
    public int getFileCnt() { return fileCnt; }
    public void setFileCnt(int fileCnt) { this.fileCnt = fileCnt; }
}
