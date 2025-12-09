package com.udhayan.flagship.mapper;

import com.udhayan.flagship.dto.UserRequestDTO;
import com.udhayan.flagship.dto.UserResponseDTO;
import com.udhayan.flagship.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring") // Makes it a Spring Bean (@Autowired)
public interface UserMapper {

    // Entity to Response DTO
    UserResponseDTO toResponse(User user);

    // Request DTO to Entity (for creation)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "provider", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "active", constant = "true") 
    User toEntity(UserRequestDTO dto);

    // Update existing Entity from DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true) // Handled manually in service
    void updateEntityFromDto(UserRequestDTO dto, @MappingTarget User user);
    @Mapping(target = "password", ignore = true) // Handled manually in service
    void updateEntityFromDto(UserRequestDTO dto, @MappingTarget User user);
}
