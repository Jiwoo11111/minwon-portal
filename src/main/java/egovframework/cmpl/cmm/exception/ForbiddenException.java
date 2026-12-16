package egovframework.cmpl.cmm.exception;

/** 권한 없음 (남의 민원 조회 시도 등) → 403 */
public class ForbiddenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(message);
    }
}
