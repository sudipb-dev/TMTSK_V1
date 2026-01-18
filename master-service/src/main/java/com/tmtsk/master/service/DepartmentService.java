package com.tmtsk.master.service;

import com.tmtsk.common.exception.BusinessException;
import com.tmtsk.common.exception.ResourceNotFoundException;
import com.tmtsk.master.dto.DepartmentDTO;
import com.tmtsk.master.entity.Department;
import com.tmtsk.master.repository.DepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Department Service
 */
@Service
public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public List<DepartmentDTO> getAllDepartments() {
        log.debug("Fetching all departments");
        return departmentRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DepartmentDTO getDepartmentById(Long id) {
        log.debug("Fetching department with id: {}", id);
        return departmentRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }

    @Transactional
    public DepartmentDTO createDepartment(DepartmentDTO dto, String createdBy) {
        log.info("Creating department with code: {}", dto.getCode());

        if (departmentRepository.existsByCode(dto.getCode())) {
            throw new BusinessException("DEPT_CODE_EXISTS", "Department code already exists");
        }

        Department department = new Department();
        department.setCode(dto.getCode());
        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
        department.setIsActive(dto.getIsActive());
        department.setCreatedBy(createdBy);
        department.setUpdatedBy(createdBy);

        department = departmentRepository.save(department);
        log.info("Department created with id: {}", department.getId());
        return convertToDTO(department);
    }

    @Transactional
    public DepartmentDTO updateDepartment(Long id, DepartmentDTO dto, String updatedBy) {
        log.info("Updating department with id: {}", id);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));

        if (!department.getCode().equals(dto.getCode()) && departmentRepository.existsByCode(dto.getCode())) {
            throw new BusinessException("DEPT_CODE_EXISTS", "Department code already exists");
        }

        department.setCode(dto.getCode());
        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
        department.setIsActive(dto.getIsActive());
        department.setUpdatedBy(updatedBy);

        department = departmentRepository.save(department);
        log.info("Department updated with id: {}", department.getId());
        return convertToDTO(department);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        log.info("Deleting department with id: {}", id);

        if (!departmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Department", "id", id);
        }

        departmentRepository.deleteById(id);
        log.info("Department deleted with id: {}", id);
    }

    private DepartmentDTO convertToDTO(Department department) {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(department.getId());
        dto.setCode(department.getCode());
        dto.setName(department.getName());
        dto.setDescription(department.getDescription());
        dto.setIsActive(department.getIsActive());
        return dto;
    }
}