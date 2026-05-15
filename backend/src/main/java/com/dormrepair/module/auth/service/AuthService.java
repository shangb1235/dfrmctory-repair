package com.dormrepair.module.auth.service;

import com.dormrepair.module.auth.dto.LoginDTO;
import com.dormrepair.module.auth.dto.RegisterDTO;
import com.dormrepair.module.auth.entity.User;
import java.util.Map;

public interface AuthService {
    Map<String, Object> login(LoginDTO loginDTO);
    User register(RegisterDTO registerDTO);
    User getCurrentUser(Long userId);
}
