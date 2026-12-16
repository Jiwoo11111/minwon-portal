package egovframework.cmpl.stat.service.impl;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.cmpl.stat.service.StatVO;

@Mapper("statMapper")
public interface StatMapper {

    List<Integer> selectYearList();

    List<StatVO> selectMonthlyCount(int year);

    List<StatVO> selectTypeStat(int year);

    List<StatVO> selectStatusCount(int year);

    Double selectAvgProcDays(int year);
}
