package egovframework.cmpl.cmm.web;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.exception.ForbiddenException;
import egovframework.cmpl.cmm.exception.NotFoundException;

/**
 * 공통 예외 처리.
 * 사용자에게는 정해진 안내 문구만 보여주고, 상세 내용(스택트레이스)은 서버 로그에만 남긴다.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 업무 규칙 위반: 알림창을 띄우고 이전 화면으로 */
    @ExceptionHandler(BizException.class)
    public String handleBiz(BizException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "cmm/alert";
    }

    @ExceptionHandler({MaxUploadSizeExceededException.class, MultipartException.class})
    public String handleUpload(Exception e, Model model) {
        LOGGER.warn("업로드 실패: {}", e.getMessage());
        model.addAttribute("message", "첨부파일은 파일당 10MB, 전체 30MB 이하만 올릴 수 있습니다.");
        return "cmm/alert";
    }

    @ExceptionHandler(ForbiddenException.class)
    public String handleForbidden(ForbiddenException e, HttpServletRequest request, HttpServletResponse response, Model model) {
        LOGGER.warn("권한 없는 접근 uri={} msg={}", request.getRequestURI(), e.getMessage());
        return error(response, model, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFound(NotFoundException e, HttpServletResponse response, Model model) {
        return error(response, model, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class, BindException.class})
    public String handleBadRequest(Exception e, HttpServletResponse response, Model model) {
        LOGGER.debug("잘못된 요청 파라미터: {}", e.getMessage());
        return error(response, model, HttpServletResponse.SC_BAD_REQUEST, "요청 값이 올바르지 않습니다.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public String handleMethod(Exception e, HttpServletResponse response, Model model) {
        return error(response, model, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "허용되지 않은 요청 방식입니다.");
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, HttpServletRequest request, HttpServletResponse response, Model model) {
        LOGGER.error("처리 중 오류 uri=" + request.getRequestURI(), e);
        return error(response, model, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "일시적인 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
    }

    private String error(HttpServletResponse response, Model model, int status, String message) {
        response.setStatus(status);
        model.addAttribute("errorStatus", status);
        model.addAttribute("errorMessage", message);
        return "cmm/error";
    }
}
