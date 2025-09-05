package com.qwizz.repository;

import com.qwizz.model.QuizAttempt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class QuizAttemptRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<QuizAttempt> attemptRowMapper = new RowMapper<QuizAttempt>() {
        @Override
        public QuizAttempt mapRow(ResultSet rs, int rowNum) throws SQLException {
            QuizAttempt attempt = new QuizAttempt();
            attempt.setId(rs.getLong("id"));
            attempt.setUserId(rs.getLong("user_id"));
            attempt.setQuizId(rs.getLong("quiz_id"));
            attempt.setScore(rs.getInt("score"));
            attempt.setTotalQuestions(rs.getInt("total_questions"));
            attempt.setCorrectAnswers(rs.getInt("correct_answers"));
            attempt.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());

            if (rs.getTimestamp("end_time") != null) {
                attempt.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
            }

            attempt.setCompleted(rs.getBoolean("completed"));
            attempt.setStatus(rs.getString("status"));
            return attempt;
        }
    };

    public QuizAttempt save(QuizAttempt attempt) {
        if (attempt.getId() == null) {
            return create(attempt);
        } else {
            return update(attempt);
        }
    }

    private QuizAttempt create(QuizAttempt attempt) {
        String sql = "INSERT INTO quiz_attempts (user_id, quiz_id, score, total_questions, correct_answers, " +
                "start_time, end_time, completed, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, attempt.getUserId());
            ps.setLong(2, attempt.getQuizId());
            ps.setInt(3, attempt.getScore());
            ps.setInt(4, attempt.getTotalQuestions());
            ps.setInt(5, attempt.getCorrectAnswers());
            ps.setObject(6, attempt.getStartTime());
            ps.setObject(7, attempt.getEndTime());
            ps.setBoolean(8, attempt.isCompleted());
            ps.setString(9, attempt.getStatus());
            return ps;
        }, keyHolder);

        attempt.setId(keyHolder.getKey().longValue());
        return attempt;
    }

    private QuizAttempt update(QuizAttempt attempt) {
        String sql = "UPDATE quiz_attempts SET score = ?, correct_answers = ?, end_time = ?, " +
                "completed = ?, status = ? WHERE id = ?";

        jdbcTemplate.update(sql,
                attempt.getScore(),
                attempt.getCorrectAnswers(),
                attempt.getEndTime(),
                attempt.isCompleted(),
                attempt.getStatus(),
                attempt.getId());

        return attempt;
    }

    public Optional<QuizAttempt> findById(Long id) {
        String sql = "SELECT * FROM quiz_attempts WHERE id = ?";
        List<QuizAttempt> attempts = jdbcTemplate.query(sql, attemptRowMapper, id);
        return attempts.isEmpty() ? Optional.empty() : Optional.of(attempts.get(0));
    }

    public List<QuizAttempt> findByUserId(Long userId) {
        String sql = "SELECT * FROM quiz_attempts WHERE user_id = ? ORDER BY start_time DESC";
        return jdbcTemplate.query(sql, attemptRowMapper, userId);
    }

    public List<QuizAttempt> findByQuizId(Long quizId) {
        String sql = "SELECT * FROM quiz_attempts WHERE quiz_id = ? ORDER BY start_time DESC";
        return jdbcTemplate.query(sql, attemptRowMapper, quizId);
    }

    public List<QuizAttempt> findByUserIdAndQuizId(Long userId, Long quizId) {
        String sql = "SELECT * FROM quiz_attempts WHERE user_id = ? AND quiz_id = ? ORDER BY start_time DESC";
        return jdbcTemplate.query(sql, attemptRowMapper, userId, quizId);
    }

    public Optional<QuizAttempt> findActiveAttemptByUserIdAndQuizId(Long userId, Long quizId) {
        String sql = "SELECT * FROM quiz_attempts WHERE user_id = ? AND quiz_id = ? AND completed = false ORDER BY start_time DESC LIMIT 1";
        List<QuizAttempt> attempts = jdbcTemplate.query(sql, attemptRowMapper, userId, quizId);
        return attempts.isEmpty() ? Optional.empty() : Optional.of(attempts.get(0));
    }

    public List<QuizAttempt> findAll() {
        String sql = "SELECT * FROM quiz_attempts ORDER BY start_time DESC";
        return jdbcTemplate.query(sql, attemptRowMapper);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM quiz_attempts WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public long countByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM quiz_attempts WHERE user_id = ?";
        return jdbcTemplate.queryForObject(sql, Long.class, userId);
    }

    public long countCompletedByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM quiz_attempts WHERE user_id = ? AND completed = true";
        return jdbcTemplate.queryForObject(sql, Long.class, userId);
    }
}
