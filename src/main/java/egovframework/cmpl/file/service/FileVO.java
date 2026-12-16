package egovframework.cmpl.file.service;

import java.io.Serializable;
import java.util.Date;

public class FileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 참조 구분 : 공지사항 / 민원 첨부를 같은 테이블에서 관리 */
    public static final String REF_NOTICE = "NOTICE";
    public static final String REF_COMPLAINT = "COMPLAINT";

    private long fileId;
    private String refType;
    private long refId;
    private String orgFileNm;
    private String saveFileNm;
    private String filePath;
    private String fileExt;
    private long fileSize;
    private String regId;
    private Date regDt;

    /** 화면 표시용 파일 크기 (예: 1.2 MB) */
    public String getFileSizeText() {
        if (fileSize < 1024) {
            return fileSize + " B";
        }
        if (fileSize < 1024 * 1024) {
            return String.format("%.1f KB", fileSize / 1024.0);
        }
        return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
    }

    public long getFileId() { return fileId; }
    public void setFileId(long fileId) { this.fileId = fileId; }
    public String getRefType() { return refType; }
    public void setRefType(String refType) { this.refType = refType; }
    public long getRefId() { return refId; }
    public void setRefId(long refId) { this.refId = refId; }
    public String getOrgFileNm() { return orgFileNm; }
    public void setOrgFileNm(String orgFileNm) { this.orgFileNm = orgFileNm; }
    public String getSaveFileNm() { return saveFileNm; }
    public void setSaveFileNm(String saveFileNm) { this.saveFileNm = saveFileNm; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getFileExt() { return fileExt; }
    public void setFileExt(String fileExt) { this.fileExt = fileExt; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    public String getRegId() { return regId; }
    public void setRegId(String regId) { this.regId = regId; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
}
