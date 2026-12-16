package egovframework.cmpl.cmm.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MaskingUtilTest {

    @Test
    public void 이름_마스킹() {
        assertEquals("홍*동", MaskingUtil.name("홍길동"));
        assertEquals("남**수", MaskingUtil.name("남궁민수"));
        assertEquals("김*", MaskingUtil.name("김민"));
        assertEquals("*", MaskingUtil.name("김"));
        assertEquals("", MaskingUtil.name(null));
        assertEquals("", MaskingUtil.name("  "));
    }

    @Test
    public void 전화번호_마스킹() {
        assertEquals("010-****-5678", MaskingUtil.tel("010-1234-5678"));
        assertEquals("010-****-5678", MaskingUtil.tel("01012345678"));
        assertEquals("02-****-5678", MaskingUtil.tel("02-123-5678"));
        assertEquals("031-****-5678", MaskingUtil.tel("031-123-5678"));
        assertEquals("****", MaskingUtil.tel("12345"));
        assertEquals("", MaskingUtil.tel(null));
    }

    @Test
    public void 이메일_마스킹() {
        assertEquals("ho**@naver.com", MaskingUtil.email("hong@naver.com"));
        assertEquals("a*@b.com", MaskingUtil.email("ab@b.com"));
        assertEquals("a*@b.com", MaskingUtil.email("a@b.com"));
        assertEquals("****", MaskingUtil.email("not-an-email"));
        assertEquals("", MaskingUtil.email(null));
    }
}
