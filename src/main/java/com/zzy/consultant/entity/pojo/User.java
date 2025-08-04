package com.zzy.consultant.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("user") // 指定数据库表名，如与类名一致可省略
public class User implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "email")
    private String email;

    private String password;

    private String nickname;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Boolean isActive = true;

    // 构造方法可保留，也可以用 Lombok 注解简化
    public User() {}

    public User(String email, String password, String nickname) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }
}
