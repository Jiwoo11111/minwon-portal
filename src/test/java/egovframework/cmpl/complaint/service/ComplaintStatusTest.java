package egovframework.cmpl.complaint.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

public class ComplaintStatusTest {

    @Test
    public void 정상_흐름은_허용() {
        assertTrue(ComplaintStatus.canChange("S01", "S02"));
        assertTrue(ComplaintStatus.canChange("S02", "S03"));
        assertTrue(ComplaintStatus.canChange("S03", "S04"));
    }

    @Test
    public void 어느_단계에서든_반려_가능() {
        assertTrue(ComplaintStatus.canChange("S01", "S05"));
        assertTrue(ComplaintStatus.canChange("S02", "S05"));
        assertTrue(ComplaintStatus.canChange("S03", "S05"));
    }

    @Test
    public void 단계를_건너뛰거나_되돌릴_수_없음() {
        assertFalse(ComplaintStatus.canChange("S01", "S04"));
        assertFalse(ComplaintStatus.canChange("S03", "S02"));
        assertFalse(ComplaintStatus.canChange("S01", "S01"));
    }

    @Test
    public void 완료와_반려는_종료_상태() {
        assertTrue(ComplaintStatus.nextStatuses("S04").isEmpty());
        assertTrue(ComplaintStatus.nextStatuses("S05").isEmpty());
        assertFalse(ComplaintStatus.canChange("S04", "S05"));
        assertFalse(ComplaintStatus.canChange("S05", "S01"));
        assertTrue(ComplaintStatus.isFinished("S04"));
        assertFalse(ComplaintStatus.isFinished("S03"));
    }

    @Test
    public void 알수없는_상태() {
        assertFalse(ComplaintStatus.canChange("XXX", "S02"));
        assertFalse(ComplaintStatus.canChange(null, "S02"));
        assertEquals(Arrays.asList("S02", "S05"), ComplaintStatus.nextStatuses("S01"));
    }
}
