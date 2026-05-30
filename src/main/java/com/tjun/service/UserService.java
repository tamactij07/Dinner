package com.tjun.service;

import com.tjun.dto.JoinFamilyDTO;
import com.tjun.dto.LoginDTO;
import com.tjun.vo.LoginVO;
import com.tjun.vo.UserInfoVO;

public interface UserService {

    /** 微信授权登录 */
    LoginVO login(LoginDTO dto);

    /** 开发模式登录：直接用 openid 登录，跳过微信接口 */
    LoginVO devLogin(String openid);

    /** 获取当前用户信息（含所属家庭列表） */
    UserInfoVO getUserInfo(Long userId);

    /** 通过邀请码加入家庭 */
    void joinFamily(Long userId, JoinFamilyDTO dto);

    /** 修改个人昵称 */
    void updateProfile(Long userId, String nickname);

    /** 修改家庭名称（仅管理员） */
    void updateFamilyName(Long userId, Long familyId, String name);

    /** 更新头像，返回访问URL */
    String updateAvatar(Long userId, String originalFilename, byte[] bytes);
}
