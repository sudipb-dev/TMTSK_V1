package com.tmtsk.master.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Designation DTO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DesignationDTO {

    private Long id;

    @NotBlank(message = "Designation code is required")
    @Size(min = 2, max = 50, message = "Designation code must be between 2 and 50 characters")
    private String code;

    @NotBlank(message = "Designation name is required")
    @Size(min = 2, max = 100, message = "Designation name must be between 2 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Department ID is required")
    private Long departmentId;

    private Boolean isActive = true;

    public DesignationDTO() {
    }

    public DesignationDTO(Long id, String code, String name, String description, Long departmentId, Boolean isActive) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.departmentId = departmentId;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}