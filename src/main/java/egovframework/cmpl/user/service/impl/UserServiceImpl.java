package egovframework.cmpl.user.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.user.service.LoginLogVO;
import egovframework.cmpl.user.service.UserSearchVO;
import egovframework.cmpl.user.service.UserService;
import egovframework.cmpl.user.service.UserVO;

@Service("userService")
public class UserServiceImpl extends EgovAbstractServiceImpl implements UserService {

    private static final String ID_PATTERN = "^[a-z][a-z0-9]{3,19}$";
    /** 8~20자, 영문/숫자/특수문자 각 1자 이상 */
    private static final String PW_PATTERN = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,20}$";
    private static final String TEL_PATTERN = "^0\\d{1,2}-\\d{3,4}-\\d{4}$";
    private static final String EMAIL_PATTERN = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final String LOGIN_FAIL_MSG = "아이디 또는 비밀번호가 올바르지 않습니다.";

    @Resource(name = "userMapper")
    private UserMapper userMapper;

    @Resource(name = "passwordEncoder")
    private PasswordEncoder passwordEncoder;

    /*
     * noRollbackFor = BizException
     *  로그인 실패 시 BizException 을 던지는데, 그대로 두면 바로 앞에서 올린
     *  "실패 횟수 +1"과 "실패 로그"까지 롤백되어 5회 잠금이 영원히 동작하지 않는다.
     *  (실제로 겪은 문제 → README 트러블슈팅 참고)
     */
    @Override
    @Transactional(noRollbackFor = BizException.class)
    public LoginVO login(String userId, String rawPassword, String loginIp) {
        if (isBlank(userId) || isBlank(rawPassword)) {
            throw new BizException("아이디와 비밀번호를 입력해 주세요.");
        }
        String id = userId.trim();
        UserVO user = userMapper.selectUser(id);

        if (user == null) {
            // 존재하지 않는 아이디도 같은 문구로 응답 (아이디 존재 여부 노출 방지)
            userMapper.insertLoginLog(new LoginLogVO(cut(id, 20), loginIp, "N", "존재하지 않는 아이디"));
            throw new BizException(LOGIN_FAIL_MSG);
        }
        if ("Y".equals(user.getLockYn())) {
            userMapper.insertLoginLog(new LoginLogVO(id, loginIp, "N", "잠긴 계정"));
            throw new BizException("비밀번호 " + MAX_LOGIN_FAIL + "회 오류로 계정이 잠겼습니다. 관리자에게 잠금 해제를 요청해 주세요.");
        }
        if (!passwordEncoder.matches(rawPassword, user.getUserPw())) {
            userMapper.increaseLoginFail(id);
            int failCnt = user.getLoginFailCnt() + 1;
            userMapper.insertLoginLog(new LoginLogVO(id, loginIp, "N", "비밀번호 불일치(" + failCnt + "회)"));
            if (failCnt >= MAX_LOGIN_FAIL) {
                throw new BizException("비밀번호 " + MAX_LOGIN_FAIL + "회 오류로 계정이 잠겼습니다. 관리자에게 잠금 해제를 요청해 주세요.");
            }
            throw new BizException(LOGIN_FAIL_MSG + " (" + failCnt + "/" + MAX_LOGIN_FAIL + "회, "
                    + MAX_LOGIN_FAIL + "회 틀리면 계정이 잠깁니다)");
        }

        userMapper.updateLoginSuccess(id);
        userMapper.insertLoginLog(new LoginLogVO(id, loginIp, "Y", null));
        return new LoginVO(user.getUserId(), user.getUserNm(), user.getAuthCd());
    }

    @Override
    @Transactional
    public void join(UserVO vo) {
        String id = vo.getUserId() == null ? "" : vo.getUserId().trim();
        if (!id.matches(ID_PATTERN)) {
            throw new BizException("아이디는 영문 소문자로 시작하는 영문 소문자/숫자 4~20자여야 합니다.");
        }
        validatePassword(vo.getUserPw(), vo.getUserPwConfirm());
        if (isBlank(vo.getUserNm()) || vo.getUserNm().trim().length() > 50) {
            throw new BizException("이름을 50자 이내로 입력해 주세요.");
        }
        validateContact(vo);
        if (userMapper.countUserId(id) > 0) {
            throw new BizException("이미 사용 중인 아이디입니다.");
        }

        vo.setUserId(id);
        vo.setUserNm(vo.getUserNm().trim());
        vo.setUserPw(passwordEncoder.encode(vo.getUserPw()));
        // 권한은 요청값을 절대 믿지 않는다 (authCd=ADMIN 을 끼워 보내도 무시)
        vo.setAuthCd("USER");
        userMapper.insertUser(vo);
    }

    @Override
    public boolean isUsableUserId(String userId) {
        return userId != null && userId.matches(ID_PATTERN) && userMapper.countUserId(userId) == 0;
    }

    @Override
    public UserVO selectUser(String userId) {
        UserVO user = userMapper.selectUser(userId);
        if (user != null) {
            user.setUserPw(null);
        }
        return user;
    }

    @Override
    @Transactional
    public void updateMyInfo(UserVO vo) {
        validateContact(vo);
        userMapper.updateMyInfo(vo);
    }

    @Override
    @Transactional
    public void changePassword(String userId, String currentPw, String newPw, String newPwConfirm) {
        UserVO user = userMapper.selectUser(userId);
        if (user == null || isBlank(currentPw) || !passwordEncoder.matches(currentPw, user.getUserPw())) {
            throw new BizException("현재 비밀번호가 올바르지 않습니다.");
        }
        validatePassword(newPw, newPwConfirm);
        if (passwordEncoder.matches(newPw, user.getUserPw())) {
            throw new BizException("현재 비밀번호와 다른 비밀번호를 사용해 주세요.");
        }
        UserVO param = new UserVO();
        param.setUserId(userId);
        param.setUserPw(passwordEncoder.encode(newPw));
        userMapper.updatePassword(param);
    }

    @Override
    public List<UserVO> selectUserList(UserSearchVO searchVO) {
        return userMapper.selectUserList(searchVO);
    }

    @Override
    public int selectUserListCnt(UserSearchVO searchVO) {
        return userMapper.selectUserListCnt(searchVO);
    }

    @Override
    @Transactional
    public void unlockUser(String userId) {
        if (userMapper.unlockUser(userId) == 0) {
            throw new BizException("대상 회원이 없습니다.");
        }
    }

    @Override
    public List<LoginLogVO> selectLoginLogList(UserSearchVO searchVO) {
        return userMapper.selectLoginLogList(searchVO);
    }

    @Override
    public int selectLoginLogListCnt(UserSearchVO searchVO) {
        return userMapper.selectLoginLogListCnt(searchVO);
    }

    private void validatePassword(String pw, String confirm) {
        if (pw == null || !pw.matches(PW_PATTERN)) {
            throw new BizException("비밀번호는 영문, 숫자, 특수문자를 모두 포함해 8~20자로 입력해 주세요.");
        }
        if (!pw.equals(confirm)) {
            throw new BizException("비밀번호 확인이 일치하지 않습니다.");
        }
    }

    private void validateContact(UserVO vo) {
        if (!isBlank(vo.getTelNo()) && !vo.getTelNo().trim().matches(TEL_PATTERN)) {
            throw new BizException("전화번호는 010-1234-5678 형식으로 입력해 주세요.");
        }
        if (!isBlank(vo.getEmail()) && (!vo.getEmail().trim().matches(EMAIL_PATTERN) || vo.getEmail().length() > 100)) {
            throw new BizException("이메일 형식이 올바르지 않습니다.");
        }
        vo.setTelNo(isBlank(vo.getTelNo()) ? null : vo.getTelNo().trim());
        vo.setEmail(isBlank(vo.getEmail()) ? null : vo.getEmail().trim());
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String cut(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }
}
