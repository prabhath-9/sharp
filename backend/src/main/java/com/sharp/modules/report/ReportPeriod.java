package com.sharp.modules.report;

public enum ReportPeriod {
    DAILY(1, "Daily"),
    WEEKLY(7, "Weekly"),
    MONTHLY(30, "Monthly");

    private final int days;
    private final String label;

    ReportPeriod(int days, String label) {
        this.days = days;
        this.label = label;
    }

    public int days() {
        return days;
    }

    public String label() {
        return label;
    }
}
