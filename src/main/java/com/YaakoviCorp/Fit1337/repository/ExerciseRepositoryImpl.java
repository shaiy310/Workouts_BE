package com.YaakoviCorp.Fit1337.repository;

import com.YaakoviCorp.Fit1337.model.Equipment;
import com.YaakoviCorp.Fit1337.model.Exercise;
import com.YaakoviCorp.Fit1337.model.MuscleGroup;
import com.YaakoviCorp.Fit1337.repository.redis.CacheRepository;
import com.YaakoviCorp.Fit1337.repository.mapper.ExerciseMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ExerciseRepositoryImpl implements ExerciseRepository {
    static final String EXERCISE_TABLE_NAME = "exercises";
    static final Logger log = LoggerFactory.getLogger(ExerciseRepositoryImpl.class);

    private final NamedParameterJdbcTemplate jdbc;
    CacheRepository cacheRepository;
    private ObjectMapper objectMapper;

    ExerciseRepositoryImpl(NamedParameterJdbcTemplate jdbc, CacheRepository cacheRepository,
            ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.cacheRepository = cacheRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @SuppressWarnings("null")
    public Exercise createExercise(Exercise exercise) throws JsonProcessingException {
        String sql = """
                INSERT INTO %s (name, muscle_group, equipment, weight, image_path) VALUES
                (:name, :muscleGroup, :equipment, :weight, :imagePath)
                """.formatted(EXERCISE_TABLE_NAME);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", exercise.getName())
                .addValue("muscleGroup", exercise.getMuscleGroup().name())
                .addValue("equipment", exercise.getEquipment().name())
                .addValue("weight", exercise.getWeight())
                .addValue("imagePath", exercise.getImagePath());
        jdbc.update(sql, params);

        Exercise created = getExerciseFromDB(exercise.getName());
        log.debug("repository=exercise_create outcome=success exerciseName={}", created.getName());
        return created;
    }

    @Override
    @SuppressWarnings("null")
    public Exercise updateExercise(Exercise exercise) throws JsonProcessingException {
        String sql = """
                UPDATE %s SET muscle_group=:muscleGroup, equipment=:equipment, weight=:weight, image_path=:imagePath
                WHERE name=:name
                """
                .formatted(EXERCISE_TABLE_NAME);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("muscleGroup", exercise.getMuscleGroup().name())
                .addValue("equipment", exercise.getEquipment().name())
                .addValue("weight", exercise.getWeight())
                .addValue("imagePath", exercise.getImagePath())
                .addValue("name", exercise.getName());
        jdbc.update(sql, params);

        Exercise updated = getExerciseFromDB(exercise.getName());
        log.debug("repository=exercise_update outcome=success exerciseName={}", updated.getName());
        return updated;
    }

    @Override
    public Exercise getExercise(String name) throws JsonProcessingException {
        String cacheExercise = cacheRepository.getCacheEntity(name);
        if (cacheExercise != null) {
            Exercise exercise = objectMapper.readValue(cacheExercise, Exercise.class);
            log.debug("repository=exercise_read outcome=success source=cache exerciseName={}", name);
            return exercise;
        }

        Exercise exercise = getExerciseFromDB(name);
        log.debug("repository=exercise_read outcome=success source=db exerciseName={}", name);
        return exercise;
    }

    @Override
    @SuppressWarnings("null")
    public void deleteExercise(String name) {
        String sql = """
                DELETE FROM %s WHERE name=:name
                """.formatted(EXERCISE_TABLE_NAME);
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("name", name);
        jdbc.update(sql, params);
        cacheRepository.removeCacheEntity(name);

        log.debug("repository=exercise_delete outcome=success exerciseName={}", name);
    }

    @Override
    @SuppressWarnings("null")
    public List<Exercise> getAllExercises() {
        String sql = """
                SELECT * FROM %s
                """.formatted(EXERCISE_TABLE_NAME);
        try {
            List<Exercise> exercises = jdbc.query(sql, new ExerciseMapper());

            log.debug("repository=exercise_list outcome=success resultCount={}", exercises.size());
            return exercises;

        } catch (EmptyResultDataAccessException e) {
            log.error("repository=exercise_list outcome=failed reason=no_exercises");
            return null;
        }
    }

    @Override
    @SuppressWarnings("null")
    public List<Exercise> getExercisesByEquipment(Equipment equipment) {
        String sql = """
                SELECT * FROM %s WHERE equipment=:equipment
                """.formatted(EXERCISE_TABLE_NAME);
        try {
            List<Exercise> exercises = jdbc.query(sql,
                    new MapSqlParameterSource().addValue("equipment", equipment.name()), new ExerciseMapper());

            log.debug("repository=exercise_list outcome=success filter=equipment equipment={} resultCount={}",
                    equipment, exercises.size());
            return exercises;

        } catch (EmptyResultDataAccessException e) {
            log.error("repository=exercise_list outcome=failed reason=no_exercises filter=equipment equipment={}",
                    equipment);
            return null;
        }
    }

    @Override
    @SuppressWarnings("null")
    public List<Exercise> getExercisesByMuscleGroup(MuscleGroup muscleGroup) {
        String sql = """
                SELECT * FROM %s WHERE muscle_group=:muscleGroup
                """.formatted(EXERCISE_TABLE_NAME);
        List<Exercise> exercises = jdbc.query(sql,
                new MapSqlParameterSource().addValue("muscleGroup", muscleGroup.name()), new ExerciseMapper());

        log.debug("repository=exercise_list outcome=success filter=muscle_group muscleGroup={} resultCount={}",
                muscleGroup, exercises.size());
        return exercises;
    }

    @SuppressWarnings("null")
    private Exercise getExerciseFromDB(String name) throws JsonProcessingException {
        String sql = "SELECT * FROM %s WHERE name=:name".formatted(EXERCISE_TABLE_NAME);
        Exercise exercise = jdbc.queryForObject(sql, new MapSqlParameterSource().addValue("name", name),
                new ExerciseMapper());

        assert exercise != null;
        String exerciseString = objectMapper.writeValueAsString(exercise);
        cacheRepository.createCacheEntity(exercise.getName(), exerciseString);

        return exercise;
    }

}
