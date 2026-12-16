package egovframework.cmpl.stat.service;

import java.util.List;

public interface StatService {

    List<Integer> selectYearList();

    /** 1~12월 건수 (데이터 없는 달은 0) */
    List<StatVO> selectMonthlyCount(int year);

    /** 유형별 건수 + 평균 처리일수(완료 건 기준) */
    List<StatVO> selectTypeStat(int year);

    List<StatVO> selectStatusCount(int year);

    /** 연간 전체 평균 처리일수 (완료 건 기준) */
    double selectAvgProcDays(int year);
}
