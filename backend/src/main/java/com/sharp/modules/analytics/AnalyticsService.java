package com.sharp.modules.analytics;

import com.sharp.modules.analytics.dto.AdmissionTrendPoint;
import com.sharp.modules.analytics.dto.DashboardOverview;
import com.sharp.modules.analytics.dto.DepartmentLoadDetail;
import com.sharp.modules.analytics.dto.DoctorWorkloadSummary;
import com.sharp.modules.analytics.dto.PatientTrendPoint;
import com.sharp.modules.analytics.dto.ResourceUtilization;
import com.sharp.modules.analytics.dto.WaitingTimeStats;
import java.util.List;

public interface AnalyticsService {

    DashboardOverview overview();

    List<PatientTrendPoint> patientTrend(int days);

    List<DoctorWorkloadSummary> doctorWorkload();

    List<DepartmentLoadDetail> departmentLoad();

    WaitingTimeStats waitingTime();

    List<ResourceUtilization> resourceUtilization();

    List<AdmissionTrendPoint> admissionDischargeTrend(int days);
}
