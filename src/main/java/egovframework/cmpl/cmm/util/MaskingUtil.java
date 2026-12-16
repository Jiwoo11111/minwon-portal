package egovframework.cmpl.cmm.util;

/**
 * 개인정보 마스킹 유틸.
 * 목록/엑셀처럼 여러 사람의 정보가 한 번에 노출되는 화면에 적용한다.
 *  - 이름   : 홍길동 → 홍*동, 남궁민수 → 남**수, 김민 → 김*
 *  - 전화   : 010-1234-5678 → 010-****-5678
 *  - 이메일 : hong@naver.com → ho**@naver.com
 */
public final class MaskingUtil {

    private MaskingUtil() {}

    public static String name(String name) {
        if (isEmpty(name)) {
            return "";
        }
        String n = name.trim();
        int len = n.length();
        if (len == 1) {
            return "*";
        }
        if (len == 2) {
            return n.charAt(0) + "*";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(n.charAt(0));
        for (int i = 1; i < len - 1; i++) {
            sb.append('*');
        }
        sb.append(n.charAt(len - 1));
        return sb.toString();
    }

    public static String tel(String tel) {
        if (isEmpty(tel)) {
            return "";
        }
        String digits = tel.replaceAll("[^0-9]", "");
        if (digits.length() < 9) {
            return "****";
        }
        // 앞자리(지역번호/식별번호), 가운데, 뒤 4자리 분리
        String last = digits.substring(digits.length() - 4);
        String first;
        if (digits.startsWith("02")) {
            first = "02";
        } else {
            first = digits.substring(0, 3);
        }
        return first + "-****-" + last;
    }

    public static String email(String email) {
        if (isEmpty(email) || email.indexOf('@') < 1) {
            return isEmpty(email) ? "" : "****";
        }
        int at = email.indexOf('@');
        String id = email.substring(0, at);
        String domain = email.substring(at);
        int show = Math.min(2, id.length() > 2 ? 2 : 1);
        StringBuilder sb = new StringBuilder(id.substring(0, show));
        for (int i = show; i < Math.max(id.length(), show + 1); i++) {
            sb.append('*');
        }
        return sb.append(domain).toString();
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
