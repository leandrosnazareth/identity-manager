package com.leandrosnazareth.identity_manager.mapper;

import org.mapstruct.Mapper;

import com.leandrosnazareth.identity_manager.dto.response.PermissionResponse;
import com.leandrosnazareth.identity_manager.entity.Permission;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
	PermissionResponse toResponse(Permission permission);
}
