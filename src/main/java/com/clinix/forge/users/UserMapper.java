package com.clinix.forge.users;

import com.clinix.forge.users.dto.CreateUserRequest;
import com.clinix.forge.users.dto.UpdateUserRequest;
import com.clinix.forge.users.dto.UserResponse;
import com.clinix.forge.users.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        builder = @org.mapstruct.Builder(disableBuilder = true)
)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "password", ignore = true)
        // Set manually in service
    UserEntity toEntity(CreateUserRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "password", ignore = true)
        // Set manually in service
    void updateEntityFromRequest(UpdateUserRequest request, @MappingTarget UserEntity entity);

    UserResponse toResponse(UserEntity entity);
}
