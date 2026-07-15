package com.ute.kyntra.mapper;

import com.ute.kyntra.dto.response.UserInfoResponse;
import com.ute.kyntra.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "createdAt", source = "createdAt")
    UserInfoResponse toUserResponse(User user);
}
