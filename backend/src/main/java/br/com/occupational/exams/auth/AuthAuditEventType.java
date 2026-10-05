package br.com.occupational.exams.auth;

public enum AuthAuditEventType {
    LOGIN_SUCCESS,
    LOGIN_FAILURE,
    PASSWORD_CHANGED,
    PASSWORD_RESET_BY_ADMIN,
    USER_CREATED,
    USER_UPDATED,
    USER_DEACTIVATED,
    ROLE_CHANGED
}