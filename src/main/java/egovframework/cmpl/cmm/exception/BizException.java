package egovframework.cmpl.cmm.exception;

/**
 * 업무 규칙 위반 (사용자에게 그대로 보여줘도 되는 메시지).
 * RuntimeException 이므로 @Transactional 메서드에서 발생하면 롤백된다.
 */
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BizException(String message) {
        super(message);
    }
}
