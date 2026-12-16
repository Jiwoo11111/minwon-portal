package egovframework.cmpl.cmm.web;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.AbstractPaginationRenderer;

/**
 * &lt;ui:pagination type="text"&gt; 출력 형식.
 * {0}=자바스크립트 함수명, {1}=이동할 페이지 번호, {2}=표시할 번호
 */
public class CmplPaginationRenderer extends AbstractPaginationRenderer {

    public CmplPaginationRenderer() {
        firstPageLabel    = "<a href=\"#\" class=\"pg-btn\" onclick=\"{0}({1}); return false;\" title=\"처음 페이지\">&laquo;</a>";
        previousPageLabel = "<a href=\"#\" class=\"pg-btn\" onclick=\"{0}({1}); return false;\" title=\"이전 페이지\">&lsaquo;</a>";
        currentPageLabel  = "<strong class=\"pg-on\" title=\"현재 페이지\">{0}</strong>";
        otherPageLabel    = "<a href=\"#\" onclick=\"{0}({1}); return false;\">{2}</a>";
        nextPageLabel     = "<a href=\"#\" class=\"pg-btn\" onclick=\"{0}({1}); return false;\" title=\"다음 페이지\">&rsaquo;</a>";
        lastPageLabel     = "<a href=\"#\" class=\"pg-btn\" onclick=\"{0}({1}); return false;\" title=\"마지막 페이지\">&raquo;</a>";
    }
}
