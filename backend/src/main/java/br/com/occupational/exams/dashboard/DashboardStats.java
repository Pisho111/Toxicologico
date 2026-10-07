package br.com.occupational.exams.dashboard;

public record DashboardStats(
        long totalExams,
        long draftExams,
        long finalizedExams,
        long cancelledExams,
        long toxicologicalExams,
        long breathalyzerExams,
        long openAttendances,
        long dischargedAttendances,
        long activeEmployees,
        long inactiveEmployees
) {
}
