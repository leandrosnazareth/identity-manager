package com.leandrosnazareth.identity_manager.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.leandrosnazareth.identity_manager.dto.response.RoleResponse;
import com.leandrosnazareth.identity_manager.entity.Role;

@Mapper(componentModel = "spring", uses = PermissionMapper.class)
public interface RoleMapper {

	@Mapping(target = "permissions", source = "permissions")
	RoleResponse toResponse(Role role);
}
