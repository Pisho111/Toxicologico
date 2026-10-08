package br.com.occupational.exams.comfortsurvey;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static br.com.occupational.exams.comfortsurvey.ComfortSurveyOptions.*;

public record ComfortSurveyView(
        Long id,
        Long employeeId,
        String employeeName,
        String employeeRegistration,
        LocalDate surveyDate,
        ProtectorModel protectorModel,
        ComfortAnswer comfortAnswer,
        FitAnswer fitAnswer,
        AllDayAnswer allDayAnswer,
        HearingAnswer hearingAnswer,
        DiscomfortAnswer discomfortAnswer,
        String discomfortOther,
        String comments,
        String responsibleName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ComfortSurveyView from(HearingProtectorComfortSurveyEntity survey) {
        return new ComfortSurveyView(survey.getId(), survey.getEmployee().getId(), survey.getEmployeeNameSnapshot(),
                survey.getEmployeeRegistrationSnapshot(), survey.getSurveyDate(), survey.getProtectorModel(),
                survey.getComfortAnswer(), survey.getFitAnswer(), survey.getAllDayAnswer(), survey.getHearingAnswer(),
                survey.getDiscomfortAnswer(), survey.getDiscomfortOther(), survey.getComments(),
                survey.getUpdatedByNameSnapshot(), survey.getCreatedAt(), survey.getUpdatedAt());
    }
}