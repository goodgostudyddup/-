package com.example.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
//
// 画像查询返回对象
//

@Data
public class UpdateProfileRequest {

    @Size(max = 50 ,message = "昵称长度不超过50")
    private String nickname;

    @Size(max = 100,message = "专业长度不超过100")
    private String major;

    @Size(max = 30, message = "年级长度不超过30")
    private String grade;

    @Size(max = 10,message = "目标标签最多十个")
    private List<String> goalTags;
}
