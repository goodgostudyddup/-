package com.example.backend;

import com.example.backend.entity.SysUser;
import com.example.backend.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BackEndApplicationTests {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void testUserMapper(){
        SysUser user = new SysUser();
        user.setUsername("testday2");
        user.setPassword("123456");
        user.setNickname("testday2");
        user.setMajor("testday2");
        user.setGrade("testday2");

        sysUserMapper.insert(user);
        System.out.println("插入后自增ID: " + user.getId());
        SysUser found = sysUserMapper.selectById(user.getId());
        System.out.println("查回结果: " + found);

        sysUserMapper.deleteById(user.getId());

    }

}
