package egovframework.cmpl.cmm.util;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;

import egovframework.cmpl.cmm.vo.DefaultSearchVO;

public final class PageUtil {

    private PageUtil() {}

    /** 검색VO 로 PaginationInfo 를 만들고, SQL 에서 쓸 LIMIT/OFFSET 값을 세팅한다 */
    public static PaginationInfo paging(DefaultSearchVO searchVO) {
        PaginationInfo p = new PaginationInfo();
        p.setCurrentPageNo(searchVO.getPageIndex());
        p.setRecordCountPerPage(searchVO.getPageUnit());
        p.setPageSize(searchVO.getPageSize());
        searchVO.setFirstIndex(p.getFirstRecordIndex());
        searchVO.setRecordCountPerPage(p.getRecordCountPerPage());
        return p;
    }
}
