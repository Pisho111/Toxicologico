package br.com.occupational.exams.comfortsurvey;

public final class ComfortSurveyOptions {

    private ComfortSurveyOptions() {
    }

    public enum ProtectorModel {
        THREE_M_PLUG,
        THREE_M_HELMET_MUFF,
        MSA_MUFF,
        THREE_M_HEADSET,
        MSA_HEADSET
    }

    public enum ComfortAnswer {
        COMFORTABLE,
        REGULAR,
        UNCOMFORTABLE,
        VERY_UNCOMFORTABLE
    }

    public enum FitAnswer {
        FIRM,
        LOOSE,
        TOO_TIGHT,
        ITCHY_HOT_SWEATY
    }

    public enum AllDayAnswer {
        YES,
        SOMETIMES,
        NO
    }

    public enum HearingAnswer {
        YES_PERFECTLY,
        SOME_DIFFICULTY,
        NEED_TO_REMOVE
    }

    public enum DiscomfortAnswer {
        NONE,
        PRESSURE,
        HEAT_OR_SWEAT,
        WEIGHT,
        SIZE_OR_FIT,
        MOVEMENT,
        OTHER_PPE,
        COMMUNICATION,
        OTHER
    }
}