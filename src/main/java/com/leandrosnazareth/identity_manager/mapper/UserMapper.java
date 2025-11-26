package com.leandrosnazareth.identity_manager.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.leandrosnazareth.identity_manager.dto.response.UserResponse;
import com.leandrosnazareth.identity_manager.entity.SystemUser;

@Mapper(componentModel = "spring", uses = RoleMapper.class)
public interface UserMapper {

	@Mapping(target = "roles", source = "roles")
	UserResponse toResponse(SystemUser user);
}
