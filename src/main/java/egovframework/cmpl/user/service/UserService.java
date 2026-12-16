package egovframework.cmpl.user.service;

import java.util.List;

import egovframework.cmpl.cmm.vo.LoginVO;

public interface UserService {

    /** 연속 실패 허용 횟수. 이 횟수에 도달하면 계정 잠금 */
    int MAX_LOGIN_FAIL = 5;

    /**
     * 로그인. 실패하면 BizException (사용자에게 보여줄 메시지 포함).
     * 성공/실패 모두 TB_LOGIN_LOG 에 기록한다.
     */
    LoginVO login(String userId, String rawPassword, String loginIp);

    void join(UserVO vo);

    boolean isUsableUserId(String userId);

    UserVO selectUser(String userId);

    void updateMyInfo(UserVO vo);

    void changePassword(String userId, String currentPw, String newPw, String newPwConfirm);

    /* ===== 관리자 ===== */
    List<UserVO> selectUserList(UserSearchVO searchVO);

    int selectUserListCnt(UserSearchVO searchVO);

    void unlockUser(String userId);

    List<LoginLogVO> selectLoginLogList(UserSearchVO searchVO);

    int selectLoginLogListCnt(UserSearchVO searchVO);
}
