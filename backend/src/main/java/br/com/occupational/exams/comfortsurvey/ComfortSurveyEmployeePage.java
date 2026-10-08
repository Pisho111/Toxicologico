package br.com.occupational.exams.comfortsurvey;

import java.util.List;

public record ComfortSurveyEmployeePage(long totalElements, int totalPages, int page, int size,
                                       List<ComfortSurveyEmployeeOption> content) {
}