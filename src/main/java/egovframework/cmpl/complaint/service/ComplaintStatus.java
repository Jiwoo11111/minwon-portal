package egovframework.cmpl.complaint.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;

/**
 * 민원 처리상태와 허용되는 상태 변경 규칙.
 * 코드명(화면 표시)은 공통코드 CMPL_STATUS 에서 관리하고,
 * 여기서는 "어떤 상태에서 어떤 상태로 갈 수 있는가"라는 업무 규칙만 둔다.
 *
 *   S01 신청 ─▶ S02 접수 ─▶ S03 처리중 ─▶ S04 완료
 *     │           │            │
 *     └───────────┴────────────┴──▶ S05 반려
 */
public final class ComplaintStatus {

    public static final String APPLIED = "S01";
    public static final String RECEIVED = "S02";
    public static final String PROCESSING = "S03";
    public static final String COMPLETED = "S04";
    public static final String REJECTED = "S05";

    private static final Map<String, List<String>> FLOW = new HashMap<>();

    static {
        FLOW.put(APPLIED, asList(RECEIVED, REJECTED));
        FLOW.put(RECEIVED, asList(PROCESSING, REJECTED));
        FLOW.put(PROCESSING, asList(COMPLETED, REJECTED));
        FLOW.put(COMPLETED, Collections.<String>emptyList());
        FLOW.put(REJECTED, Collections.<String>emptyList());
    }

    private ComplaintStatus() {}

    public static boolean canChange(String from, String to) {
        List<String> next = FLOW.get(from);
        return next != null && next.contains(to);
    }

    /** 현재 상태에서 선택할 수 있는 다음 상태 */
    public static List<String> nextStatuses(String from) {
        List<String> next = FLOW.get(from);
        return next == null ? Collections.<String>emptyList() : next;
    }

    public static boolean isFinished(String status) {
        return COMPLETED.equals(status) || REJECTED.equals(status);
    }
}
