package br.com.occupational.exams.comfortsurvey;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import static br.com.occupational.exams.comfortsurvey.ComfortSurveyOptions.*;

public record ComfortSurveyRequest(
        @NotNull Long employeeId,
        @NotNull LocalDate surveyDate,
        @NotNull ProtectorModel protectorModel,
        @NotNull ComfortAnswer comfortAnswer,
        @NotNull FitAnswer fitAnswer,
        @NotNull AllDayAnswer allDayAnswer,
        @NotNull HearingAnswer hearingAnswer,
        @NotNull DiscomfortAnswer discomfortAnswer,
        @Size(max = 255) String discomfortOther,
        @Size(max = 4000) String comments
) {
}