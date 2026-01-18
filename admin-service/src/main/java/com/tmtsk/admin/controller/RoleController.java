package com.tmtsk.admin.controller;

import com.tmtsk.common.dto.ApiResponse;
import com.tmtsk.admin.dto.RoleDTO;
import com.tmtsk.admin.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Role Controller
 */
@RestController
@RequestMapping("/api/v1/admin/roles")
@Tag(name = "Role Management", description = "Role Management APIs")
public class RoleController {

    private static final Logger log = LoggerFactory.getLogger(RoleController.class);

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    @Operation(summary = "Get All Roles", description = "Fetch all roles")
    public ResponseEntity<ApiResponse<List<RoleDTO>>> getAllRoles() {
        log.info("GET request to fetch all roles");
        List<RoleDTO> roles = roleService.getAllRoles();
        return ResponseEntity.ok(ApiResponse.success(roles, "Roles retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Role by ID", description = "Fetch role by ID")
    public ResponseEntity<ApiResponse<RoleDTO>> getRoleById(@PathVariable Long id) {
        log.info("GET request to fetch role with id: {}", id);
        RoleDTO role = roleService.getRoleById(id);
        return ResponseEntity.ok(ApiResponse.success(role, "Role retrieved successfully"));
    }

    @PostMapping
    @Operation(summary = "Create Role", description = "Create new role")
    public ResponseEntity<ApiResponse<RoleDTO>> createRole(
            @Valid @RequestBody RoleDTO dto,
            @RequestHeader("X-Username") String username) {
        log.info("POST request to create role");
        RoleDTO created = roleService.createRole(dto, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Role created successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Role", description = "Update existing role")
    public ResponseEntity<ApiResponse<RoleDTO>> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleDTO dto,
            @RequestHeader("X-Username") String username) {
        log.info("PUT request to update role with id: {}", id);
        RoleDTO updated = roleService.updateRole(id, dto, username);
        return ResponseEntity.ok(ApiResponse.success(updated, "Role updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Role", description = "Delete role by ID")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable Long id) {
        log.info("DELETE request to delete role with id: {}", id);
        roleService.deleteRole(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Role deleted successfully"));
    }
}