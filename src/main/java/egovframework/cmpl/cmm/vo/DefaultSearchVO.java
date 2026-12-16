package egovframework.cmpl.cmm.vo;

import java.io.Serializable;

/**
 * 목록 조회 공통 검색/페이징 조건.
 * eGovFrame PaginationInfo 와 함께 사용한다.
 */
public class DefaultSearchVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 검색 조건 (예: title / content / writer) */
    private String searchCondition = "";
    /** 검색어 */
    private String searchKeyword = "";
    /** 기간검색 시작일 (yyyy-MM-dd) */
    private String searchBgnDe = "";
    /** 기간검색 종료일 (yyyy-MM-dd) */
    private String searchEndDe = "";

    /** 현재 페이지 */
    private int pageIndex = 1;
    /** 페이지당 건수 */
    private int pageUnit = 10;
    /** 페이지 목록 크기 */
    private int pageSize = 10;
    /** LIMIT OFFSET 용 */
    private int firstIndex = 0;
    private int recordCountPerPage = 10;

    public String getSearchCondition() { return searchCondition; }
    public void setSearchCondition(String searchCondition) { this.searchCondition = searchCondition; }
    public String getSearchKeyword() { return searchKeyword; }
    public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword == null ? "" : searchKeyword.trim(); }
    public String getSearchBgnDe() { return searchBgnDe; }
    public void setSearchBgnDe(String searchBgnDe) { this.searchBgnDe = searchBgnDe; }
    public String getSearchEndDe() { return searchEndDe; }
    public void setSearchEndDe(String searchEndDe) { this.searchEndDe = searchEndDe; }
    public int getPageIndex() { return pageIndex; }
    public void setPageIndex(int pageIndex) { this.pageIndex = Math.max(pageIndex, 1); }
    public int getPageUnit() { return pageUnit; }
    public void setPageUnit(int pageUnit) { this.pageUnit = (pageUnit < 1 || pageUnit > 100) ? 10 : pageUnit; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public int getFirstIndex() { return firstIndex; }
    public void setFirstIndex(int firstIndex) { this.firstIndex = firstIndex; }
    public int getRecordCountPerPage() { return recordCountPerPage; }
    public void setRecordCountPerPage(int recordCountPerPage) { this.recordCountPerPage = recordCountPerPage; }

    /** 기간 검색값이 yyyy-MM-dd 형식인지 (아니면 SQL 에서 무시) */
    public boolean isValidBgnDe() { return searchBgnDe != null && searchBgnDe.matches("\\d{4}-\\d{2}-\\d{2}"); }
    public boolean isValidEndDe() { return searchEndDe != null && searchEndDe.matches("\\d{4}-\\d{2}-\\d{2}"); }
}
