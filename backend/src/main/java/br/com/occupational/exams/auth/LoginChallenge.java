package br.com.occupational.exams.auth;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

record LoginChallenge(List<Long> userIds, LocalDateTime expiresAt) implements Serializable {
}