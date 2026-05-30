package com.tjun.vo;

import java.util.List;

public class FamilyInfoVO {

    private Long id;
    private String name;
    private Integer role;
    private String inviteCode;
    private List<MemberVO> members;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
    public List<MemberVO> getMembers() { return members; }
    public void setMembers(List<MemberVO> members) { this.members = members; }
}
