package egovframework.cmpl.user.service;

import egovframework.cmpl.cmm.vo.DefaultSearchVO;

public class UserSearchVO extends DefaultSearchVO {

    private static final long serialVersionUID = 1L;

    /** 잠금 여부 필터 (Y/N/빈값) */
    private String searchLockYn = "";
    /** 로그인 로그: 성공여부 필터 */
    private String searchSuccessYn = "";

    public String getSearchLockYn() { return searchLockYn; }
    public void setSearchLockYn(String searchLockYn) { this.searchLockYn = searchLockYn; }
    public String getSearchSuccessYn() { return searchSuccessYn; }
    public void setSearchSuccessYn(String searchSuccessYn) { this.searchSuccessYn = searchSuccessYn; }
}
