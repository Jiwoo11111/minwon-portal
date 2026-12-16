package egovframework.cmpl.complaint.service;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** ORDER BY ${sortSql} 에 들어가는 값은 화이트리스트에서만 나와야 한다 */
public class ComplaintSearchVOTest {

    @Test
    public void 허용된_정렬키() {
        ComplaintSearchVO vo = new ComplaintSearchVO();
        vo.setSortKey("status");
        assertEquals("C.STATUS_CD ASC, C.CMPL_ID DESC", vo.getSortSql());
    }

    @Test
    public void SQL_인젝션_시도는_기본정렬로() {
        ComplaintSearchVO vo = new ComplaintSearchVO();
        vo.setSortKey("REG_DT; DROP TABLE TB_USER --");
        assertEquals("recent", vo.getSortKey());
        assertEquals("C.CMPL_ID DESC", vo.getSortSql());
    }

    @Test
    public void 기간검색_형식검증() {
        ComplaintSearchVO vo = new ComplaintSearchVO();
        vo.setSearchBgnDe("2026-01-01");
        vo.setSearchEndDe("2026-01-01' OR '1'='1");
        assertEquals(true, vo.isValidBgnDe());
        assertEquals(false, vo.isValidEndDe());
    }
}
