package egovframework.cmpl.stat.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import egovframework.cmpl.stat.service.StatService;
import egovframework.cmpl.stat.service.StatVO;

@Service("statService")
public class StatServiceImpl extends EgovAbstractServiceImpl implements StatService {

    @Resource(name = "statMapper")
    private StatMapper statMapper;

    @Override
    public List<Integer> selectYearList() {
        return statMapper.selectYearList();
    }

    @Override
    public List<StatVO> selectMonthlyCount(int year) {
        Map<String, Integer> found = new HashMap<>();
        for (StatVO s : statMapper.selectMonthlyCount(year)) {
            found.put(s.getCode(), s.getCnt());
        }
        // GROUP BY 결과에는 0건인 달이 빠지므로 1~12월을 채워 준다
        List<StatVO> list = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            StatVO vo = new StatVO();
            vo.setCode(String.valueOf(m));
            vo.setLabel(m + "월");
            Integer cnt = found.get(String.valueOf(m));
            vo.setCnt(cnt == null ? 0 : cnt);
            list.add(vo);
        }
        return list;
    }

    @Override
    public List<StatVO> selectTypeStat(int year) {
        return statMapper.selectTypeStat(year);
    }

    @Override
    public List<StatVO> selectStatusCount(int year) {
        return statMapper.selectStatusCount(year);
    }

    @Override
    public double selectAvgProcDays(int year) {
        Double d = statMapper.selectAvgProcDays(year);
        return d == null ? 0 : d;
    }
}
