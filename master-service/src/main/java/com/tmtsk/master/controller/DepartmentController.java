package com.tmtsk.master.controller;

import com.tmtsk.common.dto.ApiResponse;
import com.tmtsk.master.dto.DepartmentDTO;
import com.tmtsk.master.service.DepartmentService;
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
 * Department Master Controller
 */
@RestController
@RequestMapping("/api/v1/masters/departments")
@Tag(name = "Department Master", description = "Department Master Management APIs")
public class DepartmentController {

    private static final Logger log = LoggerFactory.getLogger(DepartmentController.class);

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    @Operation(summary = "Get All Departments", description = "Fetch all departments")
    public ResponseEntity<ApiResponse<List<DepartmentDTO>>> getAllDepartments() {
        log.info("GET request to fetch all departments");
        List<DepartmentDTO> departments = departmentService.getAllDepartments();
        return ResponseEntity.ok(ApiResponse.success(departments, "Departments retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Department by ID", description = "Fetch department by ID")
    public ResponseEntity<ApiResponse<DepartmentDTO>> getDepartmentById(@PathVariable Long id) {
        log.info("GET request to fetch department with id: {}", id);
        DepartmentDTO department = departmentService.getDepartmentById(id);
        return ResponseEntity.ok(ApiResponse.success(department, "Department retrieved successfully"));
    }

    @PostMapping
    @Operation(summary = "Create Department", description = "Create new department")
    public ResponseEntity<ApiResponse<DepartmentDTO>> createDepartment(
            @Valid @RequestBody DepartmentDTO dto,
            @RequestHeader("X-Username") String username) {
        log.info("POST request to create department");
        DepartmentDTO created = departmentService.createDepartment(dto, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Department created successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Department", description = "Update existing department")
    public ResponseEntity<ApiResponse<DepartmentDTO>> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentDTO dto,
            @RequestHeader("X-Username") String username) {
        log.info("PUT request to update department with id: {}", id);
        DepartmentDTO updated = departmentService.updateDepartment(id, dto, username);
        return ResponseEntity.ok(ApiResponse.success(updated, "Department updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Department", description = "Delete department by ID")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        log.info("DELETE request to delete department with id: {}", id);
        departmentService.deleteDepartment(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Department deleted successfully"));
    }
}