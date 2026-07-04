package com.sharp.modules.emergency;

import com.sharp.common.entity.BaseEntity;
import com.sharp.modules.doctor.Doctor;
import com.sharp.modules.patient.Patient;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Comparator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A triaged emergency arrival. Natural order is the priority order used by the
 * triage board: highest {@code priorityScore} first, earliest arrival breaks ties
 * (so nobody with an equal score is leap-frogged by a later arrival).
 */
@Getter
@Setter
@Entity
@Table(name = "emergency_cases")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyCase extends BaseEntity implements Comparable<EmergencyCase> {

    /** Tie-break-free ordering by how long a case has been waiting (longest first). */
    public static final Comparator<EmergencyCase> WAITING_TIME_COMPARATOR =
            Comparator.comparing(EmergencyCase::getArrivalTime);

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 15)
    private Severity severity;

    @Column(name = "emergency_type", nullable = false, length = 80)
    private String emergencyType;

    @Column(name = "age_snapshot")
    private Integer ageSnapshot;

    @Column(name = "priority_score", nullable = false)
    private double priorityScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 15)
    @Builder.Default
    private EmergencyStatus status = EmergencyStatus.WAITING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_doctor_id")
    private Doctor assignedDoctor;

    @Column(name = "arrival_time", nullable = false)
    @Builder.Default
    private LocalDateTime arrivalTime = LocalDateTime.now();

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Override
    public int compareTo(EmergencyCase other) {
        int byScore = Double.compare(other.priorityScore, this.priorityScore); // higher first
        if (byScore != 0) {
            return byScore;
        }
        return this.arrivalTime.compareTo(other.arrivalTime); // earlier first
    }
}
