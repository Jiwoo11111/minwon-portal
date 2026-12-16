package egovframework.cmpl.stat.web;

import java.time.LocalDate;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import egovframework.cmpl.stat.service.StatService;
import egovframework.cmpl.stat.service.StatVO;

@Controller
public class StatAdminController {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Resource(name = "statService")
    private StatService statService;

    @GetMapping("/admin/stat/main.do")
    public String main(@RequestParam(value = "year", required = false) Integer year, Model model)
            throws JsonProcessingException {
        int y = (year == null) ? LocalDate.now().getYear() : year;
        List<StatVO> monthly = statService.selectMonthlyCount(y);
        List<StatVO> byType = statService.selectTypeStat(y);
        List<StatVO> byStatus = statService.selectStatusCount(y);

        int total = 0;
        for (StatVO s : byStatus) {
            total += s.getCnt();
        }
        model.addAttribute("year", y);
        model.addAttribute("yearList", statService.selectYearList());
        model.addAttribute("total", total);
        model.addAttribute("avgDays", statService.selectAvgProcDays(y));
        model.addAttribute("monthly", monthly);
        model.addAttribute("byType", byType);
        model.addAttribute("byStatus", byStatus);
        // Chart.js 에 넘길 데이터 (Jackson 이 JSON 문자열 이스케이프를 처리)
        model.addAttribute("monthlyJson", toScriptJson(monthly));
        model.addAttribute("typeJson", toScriptJson(byType));
        model.addAttribute("statusJson", toScriptJson(byStatus));
        return "admin/stat/main";
    }

    /** <script> 안에 넣을 JSON : '</script>' 로 태그가 끊기지 않도록 < > & 를 유니코드로 이스케이프 */
    private String toScriptJson(Object o) throws JsonProcessingException {
        return objectMapper.writeValueAsString(o)
                .replace("<", "\\u003c").replace(">", "\\u003e").replace("&", "\\u0026");
    }
}
