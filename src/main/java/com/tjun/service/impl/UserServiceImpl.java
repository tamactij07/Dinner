package com.tjun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tjun.common.JwtUtil;
import com.tjun.dto.JoinFamilyDTO;
import com.tjun.dto.LoginDTO;
import com.tjun.mapper.FamilyMapper;
import com.tjun.mapper.UserFamilyMapper;
import com.tjun.mapper.UserMapper;
import com.tjun.model.Family;
import com.tjun.model.User;
import com.tjun.model.UserFamily;
import com.tjun.service.UserService;
import com.tjun.vo.FamilyInfoVO;
import com.tjun.vo.LoginVO;
import com.tjun.vo.MemberVO;
import com.tjun.vo.UserInfoVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final FamilyMapper familyMapper;
    private final UserFamilyMapper userFamilyMapper;
    private final JwtUtil jwtUtil;
    private final RestTemplate restTemplate;

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.secret}")
    private String secret;

    @Value("${app.upload-path:./uploads}")
    private String uploadPath;

    public UserServiceImpl(UserMapper userMapper, FamilyMapper familyMapper,
                           UserFamilyMapper userFamilyMapper, JwtUtil jwtUtil,
                           RestTemplate restTemplate) {
        this.userMapper = userMapper;
        this.familyMapper = familyMapper;
        this.userFamilyMapper = userFamilyMapper;
        this.jwtUtil = jwtUtil;
        this.restTemplate = restTemplate;
    }

    @Override
    @Transactional
    public LoginVO devLogin(String openid) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getWechatOpenid, openid));

        boolean isNew = false;
        if (user == null) {
            user = new User();
            user.setWechatOpenid(openid);
            user.setNickname("用户" + System.currentTimeMillis() % 100000);
            user.setAvatar("");
            userMapper.insert(user);
            isNew = true;
        }

        if (isNew) {
            createDefaultFamily(user.getId());
        }

        String token = jwtUtil.createToken(user.getId(), openid);
        return new LoginVO(token, buildUserInfo(user));
    }

    @Override
    @Transactional
    public LoginVO login(LoginDTO dto) {
        String url = "https://api.weixin.qq.com/sns/jscode2session"
                + "?appid=" + appid
                + "&secret=" + secret
                + "&js_code=" + dto.getCode()
                + "&grant_type=authorization_code";

        @SuppressWarnings("unchecked")
        Map<String, Object> wxResp = restTemplate.getForObject(url, Map.class);

        if (wxResp == null || wxResp.get("errcode") != null) {
            throw new RuntimeException("微信登录失败: " + wxResp);
        }

        String openid = (String) wxResp.get("openid");

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getWechatOpenid, openid));

        boolean isNew = false;
        if (user == null) {
            user = new User();
            user.setWechatOpenid(openid);
            user.setNickname(dto.getNickname() != null ? dto.getNickname() : "");
            user.setAvatar(dto.getAvatar() != null ? dto.getAvatar() : "");
            userMapper.insert(user);
            isNew = true;
        }

        if (isNew) {
            createDefaultFamily(user.getId());
        }

        String token = jwtUtil.createToken(user.getId(), openid);
        return new LoginVO(token, buildUserInfo(user));
    }

    @Override
    public UserInfoVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return buildUserInfo(user);
    }

    @Override
    @Transactional
    public void joinFamily(Long userId, JoinFamilyDTO dto) {
        Family family = familyMapper.selectOne(
                new LambdaQueryWrapper<Family>().eq(Family::getInviteCode, dto.getInviteCode()));

        if (family == null) {
            throw new RuntimeException("邀请码无效");
        }

        boolean exists = userFamilyMapper.exists(
                new LambdaQueryWrapper<UserFamily>()
                        .eq(UserFamily::getUserId, userId)
                        .eq(UserFamily::getFamilyId, family.getId()));

        if (exists) {
            throw new RuntimeException("你已在该家庭中");
        }

        UserFamily uf = new UserFamily();
        uf.setUserId(userId);
        uf.setFamilyId(family.getId());
        uf.setRole(0);
        userFamilyMapper.insert(uf);
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, String nickname) {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new RuntimeException("昵称不能为空");
        }
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setNickname(nickname.trim());
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void updateFamilyName(Long userId, Long familyId, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("家庭名称不能为空");
        }
        UserFamily uf = userFamilyMapper.selectOne(
                new LambdaQueryWrapper<UserFamily>()
                        .eq(UserFamily::getUserId, userId)
                        .eq(UserFamily::getFamilyId, familyId));
        if (uf == null || uf.getRole() != 1) {
            throw new RuntimeException("仅管理员可修改家庭名称");
        }
        Family family = familyMapper.selectById(familyId);
        if (family == null) throw new RuntimeException("家庭不存在");
        family.setName(name.trim());
        familyMapper.updateById(family);
    }

    @Override
    @Transactional
    public String updateAvatar(Long userId, String originalFilename, byte[] bytes) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");

        // 删除旧头像文件
        if (user.getAvatar() != null && user.getAvatar().contains("/uploads/")) {
            String oldPath = uploadPath + user.getAvatar().substring(user.getAvatar().indexOf("/uploads/") + 8);
            try { Files.deleteIfExists(Paths.get(oldPath)); } catch (IOException ignored) {}
        }

        // 保存新头像
        String ext = ".png";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = "avatar_" + userId + "_" + System.currentTimeMillis() + ext;
        File dir = new File(uploadPath, "avatar");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, filename);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(bytes);
        } catch (IOException e) {
            throw new RuntimeException("保存头像失败", e);
        }

        String avatarUrl = "/uploads/avatar/" + filename;
        user.setAvatar(avatarUrl);
        userMapper.updateById(user);
        return avatarUrl;
    }

    private void createDefaultFamily(Long userId) {
        Family family = new Family();
        family.setName("我的家庭");
        family.setInviteCode(UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        family.setCreatorId(userId);
        familyMapper.insert(family);

        UserFamily uf = new UserFamily();
        uf.setUserId(userId);
        uf.setFamilyId(family.getId());
        uf.setRole(1);
        userFamilyMapper.insert(uf);
    }

    private UserInfoVO buildUserInfo(User user) {
        UserInfoVO info = new UserInfoVO();
        info.setId(user.getId());
        info.setNickname(user.getNickname());
        info.setAvatar(user.getAvatar());

        List<UserFamily> ufList = userFamilyMapper.selectList(
                new LambdaQueryWrapper<UserFamily>().eq(UserFamily::getUserId, user.getId()));

        List<FamilyInfoVO> families = new ArrayList<>();
        if (!ufList.isEmpty()) {
            List<Long> familyIds = ufList.stream().map(UserFamily::getFamilyId).toList();
            List<Family> familyList = familyMapper.selectBatchIds(familyIds);
            Map<Long, Integer> roleMap = new HashMap<>();
            for (UserFamily uf : ufList) {
                roleMap.put(uf.getFamilyId(), uf.getRole());
            }
            for (Family f : familyList) {
                FamilyInfoVO fm = new FamilyInfoVO();
                fm.setId(f.getId());
                fm.setName(f.getName());
                fm.setRole(roleMap.get(f.getId()));
                fm.setInviteCode(f.getInviteCode());

                // 查询该家庭的所有成员
                List<UserFamily> memberUfs = userFamilyMapper.selectList(
                        new LambdaQueryWrapper<UserFamily>().eq(UserFamily::getFamilyId, f.getId()));
                List<Long> memberUserIds = memberUfs.stream().map(UserFamily::getUserId).toList();
                Map<Long, Integer> memberRoleMap = new HashMap<>();
                for (UserFamily uf : memberUfs) {
                    memberRoleMap.put(uf.getUserId(), uf.getRole());
                }
                if (!memberUserIds.isEmpty()) {
                    List<User> memberUsers = userMapper.selectBatchIds(memberUserIds);
                    List<MemberVO> members = new ArrayList<>();
                    for (User mu : memberUsers) {
                        MemberVO mv = new MemberVO();
                        mv.setId(mu.getId());
                        mv.setNickname(mu.getNickname());
                        mv.setAvatar(mu.getAvatar());
                        mv.setRole(memberRoleMap.get(mu.getId()));
                        // 格式化加入时间
                        for (UserFamily uf : memberUfs) {
                            if (uf.getUserId().equals(mu.getId()) && uf.getCreateTime() != null) {
                                mv.setJoinTime(uf.getCreateTime().toLocalDate().toString());
                                break;
                            }
                        }
                        members.add(mv);
                    }
                    fm.setMembers(members);
                }
                families.add(fm);
            }
        }
        info.setFamilies(families);
        return info;
    }
}
