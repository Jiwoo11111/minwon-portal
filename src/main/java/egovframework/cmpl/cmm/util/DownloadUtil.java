package egovframework.cmpl.cmm.util;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletResponse;

public final class DownloadUtil {

    private DownloadUtil() {}

    /**
     * 다운로드 헤더. 한글 파일명이 브라우저마다 깨지지 않도록
     * RFC 5987 (filename*=UTF-8'') 형식과 기존 형식을 함께 내려준다.
     */
    public static void setAttachment(HttpServletResponse response, String fileName, long length, String contentType) {
        String encoded;
        try {
            encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);
        if (length >= 0) {
            response.setHeader("Content-Length", String.valueOf(length));
        }
        response.setHeader("Cache-Control", "no-store");
    }
}
