package com.qwizz.repository;

import com.qwizz.model.Quiz;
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
import java.util.List;
import java.util.Optional;

@Repository
public class QuizRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private QuestionRepository questionRepository;

    private final RowMapper<Quiz> quizRowMapper = new RowMapper<Quiz>() {
        @Override
        public Quiz mapRow(ResultSet rs, int rowNum) throws SQLException {
            Quiz quiz = new Quiz();
            quiz.setId(rs.getLong("id"));
            quiz.setTitle(rs.getString("title"));
            quiz.setDescription(rs.getString("description"));
            quiz.setCreatorId(rs.getLong("creator_id"));
            quiz.setDifficulty(rs.getString("difficulty"));
            quiz.setTimeLimit(rs.getInt("time_limit"));
            quiz.setPublic(rs.getBoolean("is_public"));
            quiz.setAiGenerated(rs.getBoolean("ai_generated"));
            quiz.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            quiz.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
            quiz.setActive(rs.getBoolean("active"));
            return quiz;
        }
    };

    public Quiz save(Quiz quiz) {
        if (quiz.getId() == null) {
            return create(quiz);
        } else {
            return update(quiz);
        }
    }

    private Quiz create(Quiz quiz) {
        String sql = "INSERT INTO quizzes (title, description, creator_id, difficulty, time_limit, is_public, " +
                "ai_generated, created_at, updated_at, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, quiz.getTitle());
            ps.setString(2, quiz.getDescription());
            ps.setLong(3, quiz.getCreatorId());
            ps.setString(4, quiz.getDifficulty());
            ps.setInt(5, quiz.getTimeLimit());
            ps.setBoolean(6, quiz.isPublic());
            ps.setBoolean(7, quiz.isAiGenerated());
            ps.setObject(8, quiz.getCreatedAt());
            ps.setObject(9, quiz.getUpdatedAt());
            ps.setBoolean(10, quiz.isActive());
            return ps;
        }, keyHolder);

        quiz.setId(keyHolder.getKey().longValue());
        return quiz;
    }

    private Quiz update(Quiz quiz) {
        String sql = "UPDATE quizzes SET title = ?, description = ?, difficulty = ?, time_limit = ?, " +
                "is_public = ?, updated_at = ?, active = ? WHERE id = ?";

        quiz.setUpdatedAt(LocalDateTime.now());

        jdbcTemplate.update(sql,
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getDifficulty(),
                quiz.getTimeLimit(),
                quiz.isPublic(),
                quiz.getUpdatedAt(),
                quiz.isActive(),
                quiz.getId());

        return quiz;
    }

    public Optional<Quiz> findById(Long id) {
        String sql = "SELECT * FROM quizzes WHERE id = ? AND active = true";
        List<Quiz> quizzes = jdbcTemplate.query(sql, quizRowMapper, id);
        if (quizzes.isEmpty()) {
            return Optional.empty();
        }

        Quiz quiz = quizzes.get(0);
        List<Question> questions = questionRepository.findByQuizId(quiz.getId());
        quiz.setQuestions(questions);
        return Optional.of(quiz);
    }

    public List<Quiz> findAll() {
        String sql = "SELECT * FROM quizzes WHERE active = true ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, quizRowMapper);
    }

    public List<Quiz> findByCreatorId(Long creatorId) {
        String sql = "SELECT * FROM quizzes WHERE creator_id = ? AND active = true ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, quizRowMapper, creatorId);
    }

    public List<Quiz> findPublicQuizzes() {
        String sql = "SELECT * FROM quizzes WHERE is_public = true AND active = true ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, quizRowMapper);
    }

    public List<Quiz> findByDifficulty(String difficulty) {
        String sql = "SELECT * FROM quizzes WHERE difficulty = ? AND is_public = true AND active = true ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, quizRowMapper, difficulty);
    }

    public List<Quiz> searchByTitle(String searchTerm) {
        String sql = "SELECT * FROM quizzes WHERE title LIKE ? AND is_public = true AND active = true ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, quizRowMapper, "%" + searchTerm + "%");
    }

    public void deleteById(Long id) {
        String sql = "UPDATE quizzes SET active = false, updated_at = ? WHERE id = ?";
        jdbcTemplate.update(sql, LocalDateTime.now(), id);
    }

    public long countByCreatorId(Long creatorId) {
        String sql = "SELECT COUNT(*) FROM quizzes WHERE creator_id = ? AND active = true";
        return jdbcTemplate.queryForObject(sql, Long.class, creatorId);
    }
}
