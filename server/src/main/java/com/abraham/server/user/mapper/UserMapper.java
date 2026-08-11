package com.abraham.server.user.mapper;

import org.springframework.stereotype.Component;

import com.abraham.server.user.dto.UserSummaryResponse;
import com.abraham.server.user.entity.User;

@Component
public class UserMapper {
    public UserSummaryResponse toUserSummaryResponse(User user){
        return new UserSummaryResponse(
            user.getId(),
            user.getName(),
            user.getProfession(),
            user.getLocation()
        );
    }
}
