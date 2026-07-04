package com.sharp.modules.department;

import com.sharp.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "departments")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department extends AuditableEntity {

    @Column(name = "name", nullable = false, unique = true, length = 80)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 15)
    private String code;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "floor")
    private Integer floor;

    @Column(name = "capacity", nullable = false)
    @Builder.Default
    private Integer capacity = 0;

    @Column(name = "head_doctor_id")
    private Long headDoctorId;
}
