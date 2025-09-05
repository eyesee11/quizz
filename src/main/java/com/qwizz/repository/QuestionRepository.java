package com.qwizz.repository;

import com.qwizz.model.Question;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public class QuestionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Question> questionRowMapper = new RowMapper<Question>() {
        @Override
        public Question mapRow(ResultSet rs, int rowNum) throws SQLException {
            Question question = new Question();
            question.setId(rs.getLong("id"));
            question.setQuizId(rs.getLong("quiz_id"));
            question.setQuestionText(rs.getString("question_text"));
            question.setQuestionType(rs.getString("question_type"));
            question.setCorrectAnswer(rs.getString("correct_answer"));

            String optionsStr = rs.getString("options");
            if (optionsStr != null && !optionsStr.trim().isEmpty()) {
                question.setOptions(Arrays.asList(optionsStr.split("\\|")));
            }

            question.setPoints(rs.getInt("points"));
            question.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            question.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
            question.setActive(rs.getBoolean("active"));
            return question;
        }
    };

    public Question save(Question question) {
        if (question.getId() == null) {
            return create(question);
        } else {
            return update(question);
        }
    }

    private Question create(Question question) {
        String sql = "INSERT INTO questions (quiz_id, question_text, question_type, correct_answer, options, " +
                "points, created_at, updated_at, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, question.getQuizId());
            ps.setString(2, question.getQuestionText());
            ps.setString(3, question.getQuestionType());
            ps.setString(4, question.getCorrectAnswer());

            // Convert options list to pipe-separated string
            String optionsStr = question.getOptions() != null ? String.join("|", question.getOptions()) : null;
            ps.setString(5, optionsStr);

            ps.setInt(6, question.getPoints());
            ps.setObject(7, question.getCreatedAt());
            ps.setObject(8, question.getUpdatedAt());
            ps.setBoolean(9, question.isActive());
            return ps;
        }, keyHolder);

        question.setId(keyHolder.getKey().longValue());
        return question;
    }

    private Question update(Question question) {
        String sql = "UPDATE questions SET question_text = ?, question_type = ?, correct_answer = ?, " +
                "options = ?, points = ?, updated_at = ?, active = ? WHERE id = ?";

        question.setUpdatedAt(LocalDateTime.now());

        String optionsStr = question.getOptions() != null ? String.join("|", question.getOptions()) : null;

        jdbcTemplate.update(sql,
                question.getQuestionText(),
                question.getQuestionType(),
                question.getCorrectAnswer(),
                optionsStr,
                question.getPoints(),
                question.getUpdatedAt(),
                question.isActive(),
                question.getId());

        return question;
    }

    public Optional<Question> findById(Long id) {
        String sql = "SELECT * FROM questions WHERE id = ? AND active = true";
        List<Question> questions = jdbcTemplate.query(sql, questionRowMapper, id);
        return questions.isEmpty() ? Optional.empty() : Optional.of(questions.get(0));
    }

    public List<Question> findByQuizId(Long quizId) {
        String sql = "SELECT * FROM questions WHERE quiz_id = ? AND active = true ORDER BY id ASC";
        return jdbcTemplate.query(sql, questionRowMapper, quizId);
    }

    public List<Question> findAll() {
        String sql = "SELECT * FROM questions WHERE active = true ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, questionRowMapper);
    }

    public void deleteById(Long id) {
        String sql = "UPDATE questions SET active = false, updated_at = ? WHERE id = ?";
        jdbcTemplate.update(sql, LocalDateTime.now(), id);
    }

    public void deleteByQuizId(Long quizId) {
        String sql = "UPDATE questions SET active = false, updated_at = ? WHERE quiz_id = ?";
        jdbcTemplate.update(sql, LocalDateTime.now(), quizId);
    }

    public long countByQuizId(Long quizId) {
        String sql = "SELECT COUNT(*) FROM questions WHERE quiz_id = ? AND active = true";
        return jdbcTemplate.queryForObject(sql, Long.class, quizId);
    }
}
