package egovframework.cmpl.cmm.exception;

/** 대상 데이터 없음 (삭제되었거나 존재하지 않는 번호) → 404 */
public class NotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
