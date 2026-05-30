package com.tjun.controller;

import com.tjun.common.Result;
import com.tjun.common.UserContext;
import com.tjun.dto.JoinFamilyDTO;
import com.tjun.dto.LoginDTO;
import com.tjun.service.UserService;
import com.tjun.vo.LoginVO;
import com.tjun.vo.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 微信授权登录 */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    /** 开发模式登录：直接用 openid 登录，跳过微信接口 */
    @PostMapping("/dev-login")
    public Result<LoginVO> devLogin(@RequestBody Map<String, String> body) {
        return Result.ok(userService.devLogin(body.get("openid")));
    }

    /** 获取当前用户信息 */
    @GetMapping("/info")
    public Result<UserInfoVO> info() {
        Long userId = UserContext.getUserId();
        UserInfoVO userInfo = userService.getUserInfo(userId);
        return Result.ok(userInfo);
    }

    /** 通过邀请码加入家庭 */
    @PostMapping("/join-family")
    public Result<Void> joinFamily(@Valid @RequestBody JoinFamilyDTO dto) {
        Long userId = UserContext.getUserId();
        userService.joinFamily(userId, dto);
        return Result.ok();
    }

    /** 修改个人昵称 */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, String> body) {
        Long userId = UserContext.getUserId();
        userService.updateProfile(userId, body.get("nickname"));
        return Result.ok();
    }

    /** 修改家庭名称（仅管理员） */
    @PutMapping("/family-name")
    public Result<Void> updateFamilyName(@RequestBody Map<String, Object> body) {
        Long userId = UserContext.getUserId();
        userService.updateFamilyName(userId,
                Long.valueOf(body.get("familyId").toString()),
                (String) body.get("name"));
        return Result.ok();
    }

    /** 上传头像 */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = UserContext.getUserId();
        try {
            String url = userService.updateAvatar(userId,
                    file.getOriginalFilename(), file.getBytes());
            return Result.ok(url);
        } catch (IOException e) {
            throw new RuntimeException("上传头像失败", e);
        }
    }
}
