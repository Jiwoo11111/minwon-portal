package egovframework.cmpl.complaint.service;

import java.util.LinkedHashMap;
import java.util.Map;

import egovframework.cmpl.cmm.vo.DefaultSearchVO;

public class ComplaintSearchVO extends DefaultSearchVO {

    private static final long serialVersionUID = 1L;

    /**
     * 정렬 화이트리스트.
     * ORDER BY 절은 #{} 바인딩이 안 돼서 ${} 를 써야 하는데,
     * 요청값을 그대로 넣으면 SQL Injection 이 된다.
     * → 요청값은 "키"로만 받고, 실제 SQL 조각은 서버에 정해 둔 값만 사용한다.
     */
    private static final Map<String, String> SORT_SQL = new LinkedHashMap<>();

    static {
        SORT_SQL.put("recent", "C.CMPL_ID DESC");
        SORT_SQL.put("old", "C.CMPL_ID ASC");
        SORT_SQL.put("status", "C.STATUS_CD ASC, C.CMPL_ID DESC");
        SORT_SQL.put("title", "C.TITLE ASC, C.CMPL_ID DESC");
    }

    private String searchStatusCd = "";
    private String searchTypeCd = "";
    /** 사용자 화면: 본인 민원만 (서버에서 세션 값으로 강제 세팅) */
    private String userId;
    private String sortKey = "recent";

    public String getSortSql() {
        String sql = SORT_SQL.get(sortKey);
        return sql != null ? sql : SORT_SQL.get("recent");
    }

    public String getSearchStatusCd() { return searchStatusCd; }
    public void setSearchStatusCd(String searchStatusCd) { this.searchStatusCd = searchStatusCd; }
    public String getSearchTypeCd() { return searchTypeCd; }
    public void setSearchTypeCd(String searchTypeCd) { this.searchTypeCd = searchTypeCd; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getSortKey() { return sortKey; }
    public void setSortKey(String sortKey) { this.sortKey = SORT_SQL.containsKey(sortKey) ? sortKey : "recent"; }
}
