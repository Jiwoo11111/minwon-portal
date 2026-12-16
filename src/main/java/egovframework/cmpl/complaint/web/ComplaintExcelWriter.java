package egovframework.cmpl.complaint.web;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Component;

import egovframework.cmpl.cmm.util.DownloadUtil;
import egovframework.cmpl.complaint.service.ComplaintVO;

/**
 * 민원 목록 엑셀(xlsx) 생성.
 * SXSSFWorkbook : 메모리에 100행만 두고 나머지는 임시파일로 내려 쓰기 때문에
 * 수만 건을 내려받아도 OutOfMemory 가 나지 않는다.
 */
@Component("complaintExcelWriter")
public class ComplaintExcelWriter {

    private static final String[] HEADERS = {"민원번호", "유형", "제목", "신청자", "처리상태", "신청일시", "처리종료일시"};
    private static final int[] WIDTHS = {12, 14, 50, 12, 12, 20, 20};

    public void write(List<ComplaintVO> list, HttpServletResponse response) throws IOException {
        SimpleDateFormat dtf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        SXSSFWorkbook wb = new SXSSFWorkbook(100);
        try {
            Sheet sheet = wb.createSheet("민원목록");
            CellStyle head = headerStyle(wb);
            CellStyle body = wb.createCellStyle();
            setBorder(body);

            Row hr = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell c = hr.createCell(i);
                c.setCellValue(HEADERS[i]);
                c.setCellStyle(head);
                sheet.setColumnWidth(i, WIDTHS[i] * 256);
            }

            int r = 1;
            for (ComplaintVO vo : list) {
                Row row = sheet.createRow(r++);
                cell(row, 0, String.valueOf(vo.getCmplId()), body);
                cell(row, 1, vo.getCmplTypeNm(), body);
                cell(row, 2, vo.getTitle(), body);
                cell(row, 3, vo.getUserNmMasked(), body);   // 엑셀도 개인정보 마스킹
                cell(row, 4, vo.getStatusNm(), body);
                cell(row, 5, format(dtf, vo.getRegDt()), body);
                cell(row, 6, format(dtf, vo.getEndDt()), body);
            }
            sheet.createFreezePane(0, 1);

            String fileName = "민원목록_" + new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date()) + ".xlsx";
            DownloadUtil.setAttachment(response, fileName, -1,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            wb.write(response.getOutputStream());
            response.flushBuffer();
        } finally {
            wb.dispose();   // 임시파일 삭제
            wb.close();
        }
    }

    /** 문자열 셀로만 기록 → '=' 로 시작하는 값도 수식으로 실행되지 않음 (CSV/수식 인젝션 방지) */
    private static void cell(Row row, int idx, String value, CellStyle style) {
        Cell c = row.createCell(idx);
        c.setCellValue(value == null ? "" : value);
        c.setCellStyle(style);
    }

    private static String format(SimpleDateFormat f, Date d) {
        return d == null ? "" : f.format(d);
    }

    private static CellStyle headerStyle(SXSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        s.setFont(font);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        setBorder(s);
        return s;
    }

    private static void setBorder(CellStyle s) {
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
    }
}
