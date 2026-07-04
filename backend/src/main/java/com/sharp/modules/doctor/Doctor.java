package com.sharp.modules.doctor;

import com.sharp.common.entity.AuditableEntity;
import com.sharp.modules.department.Department;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "doctors")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor extends AuditableEntity {

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    /** Optional link to a login account. */
    @Column(name = "user_id")
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "specialization", nullable = false, length = 100)
    private String specialization;

    @Column(name = "license_no", nullable = false, unique = true, length = 50)
    private String licenseNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability", nullable = false, length = 20)
    @Builder.Default
    private DoctorAvailability availability = DoctorAvailability.AVAILABLE;

    @Column(name = "max_daily_patients", nullable = false)
    @Builder.Default
    private Integer maxDailyPatients = 20;
}
