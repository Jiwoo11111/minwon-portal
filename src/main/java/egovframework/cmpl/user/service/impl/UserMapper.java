package egovframework.cmpl.user.service.impl;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.cmpl.user.service.LoginLogVO;
import egovframework.cmpl.user.service.UserSearchVO;
import egovframework.cmpl.user.service.UserVO;

@Mapper("userMapper")
public interface UserMapper {

    UserVO selectUser(String userId);

    int countUserId(String userId);

    int insertUser(UserVO vo);

    int updateMyInfo(UserVO vo);

    int updatePassword(UserVO vo);

    /** 실패 횟수 +1, 기준 도달 시 LOCK_YN='Y' (한 문장으로 처리해 동시 요청에도 안전) */
    int increaseLoginFail(String userId);

    int updateLoginSuccess(String userId);

    int unlockUser(String userId);

    List<UserVO> selectUserList(UserSearchVO searchVO);

    int selectUserListCnt(UserSearchVO searchVO);

    int insertLoginLog(LoginLogVO vo);

    List<LoginLogVO> selectLoginLogList(UserSearchVO searchVO);

    int selectLoginLogListCnt(UserSearchVO searchVO);
}
