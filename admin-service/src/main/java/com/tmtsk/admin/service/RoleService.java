package com.tmtsk.admin.service;

import com.tmtsk.common.exception.BusinessException;
import com.tmtsk.common.exception.ResourceNotFoundException;
import com.tmtsk.admin.dto.RoleDTO;
import com.tmtsk.admin.entity.Role;
import com.tmtsk.admin.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Role Service
 */
@Service
public class RoleService {

    private static final Logger log = LoggerFactory.getLogger(RoleService.class);

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public List<RoleDTO> getAllRoles() {
        log.debug("Fetching all roles");
        return roleRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RoleDTO getRoleById(Long id) {
        log.debug("Fetching role with id: {}", id);
        return roleRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
    }

    @Transactional
    public RoleDTO createRole(RoleDTO dto, String createdBy) {
        log.info("Creating role with code: {}", dto.getCode());

        if (roleRepository.existsByCode(dto.getCode())) {
            throw new BusinessException("ROLE_CODE_EXISTS", "Role code already exists");
        }

        Role role = new Role();
        role.setCode(dto.getCode());
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        role.setIsActive(dto.getIsActive());
        role.setCreatedBy(createdBy);
        role.setUpdatedBy(createdBy);

        role = roleRepository.save(role);
        log.info("Role created with id: {}", role.getId());
        return convertToDTO(role);
    }

    @Transactional
    public RoleDTO updateRole(Long id, RoleDTO dto, String updatedBy) {
        log.info("Updating role with id: {}", id);

        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        if (!role.getCode().equals(dto.getCode()) && roleRepository.existsByCode(dto.getCode())) {
            throw new BusinessException("ROLE_CODE_EXISTS", "Role code already exists");
        }

        role.setCode(dto.getCode());
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        role.setIsActive(dto.getIsActive());
        role.setUpdatedBy(updatedBy);

        role = roleRepository.save(role);
        log.info("Role updated with id: {}", role.getId());
        return convertToDTO(role);
    }

    @Transactional
    public void deleteRole(Long id) {
        log.info("Deleting role with id: {}", id);

        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Role", "id", id);
        }

        roleRepository.deleteById(id);
        log.info("Role deleted with id: {}", id);
    }

    private RoleDTO convertToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setCode(role.getCode());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        dto.setIsActive(role.getIsActive());
        return dto;
    }
}