package com.zzy.consultant.controller;

import com.zzy.consultant.entity.DTO.LoginRequest;
import com.zzy.consultant.entity.DTO.RegisterRequest;
import com.zzy.consultant.entity.pojo.User;
import com.zzy.consultant.entity.vo.LoginResponse;
import com.zzy.consultant.mapper.UserMapper;
import com.zzy.consultant.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;




      @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // 1. 查数据库 活跃用户
        User user = userMapper.findByEmail(request.getEmail());
        if (user == null || !user.getIsActive()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户不存在或被禁用");
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("密码错误");
        }

        // 3. 生成 JWT token
        String token = JwtUtil.generateToken(user.getEmail());
        //或许用户id
           Long userId = user.getId();


        return ResponseEntity.ok(new LoginResponse(token, userId));
    }



    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // 检查邮箱是否已存在
            System.out.println(request.getEmail());
            if (userMapper.countByEmail(request.getEmail()) > 0) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("邮箱已被注册");
            }

            // 创建新用户
            User user = new User(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getNickname()
            );

            userMapper.insert(user);

            return ResponseEntity.ok("注册成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("注册失败");
        }
    }
}
