package com.tjun.vo;

import java.util.List;

public class UserInfoVO {

    private Long id;
    private String nickname;
    private String avatar;
    private List<FamilyInfoVO> families;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public List<FamilyInfoVO> getFamilies() { return families; }
    public void setFamilies(List<FamilyInfoVO> families) { this.families = families; }
}
