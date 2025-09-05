package com.qwizz.service;

import com.qwizz.model.Quiz;
import com.qwizz.model.Question;
import com.qwizz.repository.QuizRepository;
import com.qwizz.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    public Quiz createQuiz(Quiz quiz) {
        quiz.setCreatedAt(LocalDateTime.now());
        quiz.setUpdatedAt(LocalDateTime.now());
        quiz.setActive(true);
        return quizRepository.save(quiz);
    }

    public Quiz updateQuiz(Quiz quiz) {
        quiz.setUpdatedAt(LocalDateTime.now());
        return quizRepository.save(quiz);
    }

    public Optional<Quiz> findById(Long id) {
        return quizRepository.findById(id);
    }

    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    public List<Quiz> getPublicQuizzes() {
        return quizRepository.findPublicQuizzes();
    }

    public List<Quiz> getQuizzesByCreator(Long creatorId) {
        return quizRepository.findByCreatorId(creatorId);
    }

    public List<Quiz> getQuizzesByDifficulty(String difficulty) {
        return quizRepository.findByDifficulty(difficulty);
    }

    public List<Quiz> searchQuizzes(String searchTerm) {
        return quizRepository.searchByTitle(searchTerm);
    }

    public void deleteQuiz(Long quizId) {
        // First delete all questions in this quiz
        questionRepository.deleteByQuizId(quizId);
        // Then delete the quiz
        quizRepository.deleteById(quizId);
    }

    public Question addQuestionToQuiz(Long quizId, Question question) {
        question.setQuizId(quizId);
        question.setCreatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        question.setActive(true);
        return questionRepository.save(question);
    }

    public Question updateQuestion(Question question) {
        question.setUpdatedAt(LocalDateTime.now());
        return questionRepository.save(question);
    }

    public Optional<Question> findQuestionById(Long questionId) {
        return questionRepository.findById(questionId);
    }

    public List<Question> getQuestionsByQuizId(Long quizId) {
        return questionRepository.findByQuizId(quizId);
    }

    public void deleteQuestion(Long questionId) {
        questionRepository.deleteById(questionId);
    }

    public long getQuizCount(Long creatorId) {
        return quizRepository.countByCreatorId(creatorId);
    }

    public long getQuestionCount(Long quizId) {
        return questionRepository.countByQuizId(quizId);
    }

    public Quiz generateAIQuiz(String topic, String difficulty, int questionCount, Long creatorId) {
        // This is a placeholder for AI integration
        // In a real implementation, you would integrate with an AI service

        Quiz quiz = new Quiz();
        quiz.setTitle("AI Generated Quiz: " + topic);
        quiz.setDescription("AI generated quiz about " + topic + " with " + difficulty + " difficulty");
        quiz.setCreatorId(creatorId);
        quiz.setDifficulty(difficulty);
        quiz.setTimeLimit(questionCount * 2); // 2 minutes per question
        quiz.setPublic(true);
        quiz.setAiGenerated(true);

        Quiz savedQuiz = createQuiz(quiz);

        // Generate sample questions (in real implementation, this would come from AI)
        for (int i = 1; i <= questionCount; i++) {
            Question question = new Question();
            question.setQuizId(savedQuiz.getId());
            question.setQuestionText("Sample AI generated question " + i + " about " + topic);
            question.setQuestionType("MULTIPLE_CHOICE");
            question.setCorrectAnswer("Option A");
            question.setOptions(List.of("Option A", "Option B", "Option C", "Option D"));
            question.setPoints(10);
            addQuestionToQuiz(savedQuiz.getId(), question);
        }

        return findById(savedQuiz.getId()).orElse(savedQuiz);
    }

    public boolean canUserEditQuiz(Long quizId, Long userId) {
        Optional<Quiz> quizOpt = findById(quizId);
        return quizOpt.isPresent() && quizOpt.get().getCreatorId().equals(userId);
    }
}
