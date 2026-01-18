package com.tmtsk.admin.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Function/Permission DTO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FunctionDTO {

    private Long id;

    @NotBlank(message = "Function code is required")
    @Size(min = 2, max = 50, message = "Function code must be between 2 and 50 characters")
    private String code;

    @NotBlank(message = "Function name is required")
    @Size(min = 2, max = 100, message = "Function name must be between 2 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotBlank(message = "Module is required")
    @Size(min = 2, max = 50, message = "Module must be between 2 and 50 characters")
    private String module;

    private Boolean isActive = true;

    public FunctionDTO() {
    }

    public FunctionDTO(Long id, String code, String name, String description, String module, Boolean isActive) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.module = module;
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

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}