package com.YaakoviCorp.Fit1337.repository;

import com.YaakoviCorp.Fit1337.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

@Repository
public class ActivityEventRepositoryImpl implements ActivityEventRepository {
    private static final Logger log = LoggerFactory.getLogger(ActivityEventRepositoryImpl.class);

    static final String EVENT_TABLE_NAME = "activity_events";

    private final NamedParameterJdbcTemplate jdbc;

    public ActivityEventRepositoryImpl(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<ActivityEvent> EVENT_ROW_MAPPER = ActivityEventRepositoryImpl::mapRow;

    @Override
    @SuppressWarnings("null")
    public List<ActivityEvent> findAllByUserId(UUID userId, LocalDate start, LocalDate end) {
        StringBuilder sql = new StringBuilder(
                """
                        SELECT id, event_type, event_date, exercise_name, prev_weight, new_weight, workout_name, workout_description
                        FROM %s
                        WHERE user_id = :userId
                        """
                        .formatted(EVENT_TABLE_NAME));

        MapSqlParameterSource params = new MapSqlParameterSource("userId", userId);

        if (start != null) {
            sql.append(" AND event_date >= :start");
            params.addValue("start", start);
        }

        if (end != null) {
            sql.append(" AND event_date < :end");
            params.addValue("end", end);
        }

        sql.append(" ORDER BY event_date DESC, id DESC");

        List<ActivityEvent> events = jdbc.query(sql.toString(), params, EVENT_ROW_MAPPER);
        log.debug("repository=activity_events_read outcome=success userId={} resultCount={}", userId, events.size());
        return events;
    }

    @Override
    @SuppressWarnings("null")
    public Optional<WorkoutEvent> findWorkoutEventByUserAndDate(UUID userId, LocalDate date) {
        String sql = """
                SELECT id, event_type, event_date, exercise_name, prev_weight, new_weight, workout_name, workout_description
                FROM %s
                WHERE user_id = :userId AND event_type = 'workout' AND event_date = :date
                """
                .formatted(EVENT_TABLE_NAME);

        List<ActivityEvent> rows = jdbc.query(
                sql,
                new MapSqlParameterSource().addValue("userId", userId).addValue("date", date),
                EVENT_ROW_MAPPER);
        Optional<WorkoutEvent> event = rows.stream().filter(WorkoutEvent.class::isInstance)
                .map(WorkoutEvent.class::cast).findFirst();
        log.debug("repository=workout_event_read outcome={} userId={} eventDate={}",
                event.isPresent() ? "success" : "not_found", userId, date);
        return event;
    }

    @Override
    @SuppressWarnings("null")
    public Optional<WeightChangeEvent> findWeightEventByUserExerciseAndDate(UUID userId, String exerciseName,
            LocalDate date) {
        String sql = """
                SELECT id, event_type, event_date, exercise_name, prev_weight, new_weight, workout_name, workout_description
                FROM %s
                WHERE user_id = :userId
                  AND event_type = 'weight'
                  AND LOWER(exercise_name) = LOWER(:exerciseName)
                  AND event_date = :date
                """
                .formatted(EVENT_TABLE_NAME);

        List<ActivityEvent> rows = jdbc.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("exerciseName", exerciseName)
                        .addValue("date", date),
                EVENT_ROW_MAPPER);
        Optional<WeightChangeEvent> event = rows.stream().filter(WeightChangeEvent.class::isInstance)
                .map(WeightChangeEvent.class::cast).findFirst();
        log.debug("repository=weight_event_read outcome={} userId={} exerciseName={} eventDate={}",
                event.isPresent() ? "success" : "not_found", userId, exerciseName, date);
        return event;
    }

    @Override
    @SuppressWarnings("null")
    public WorkoutEvent saveWorkoutEvent(UUID userId, WorkoutEvent event) {
        UUID id = event.id() != null ? event.id() : UUID.randomUUID();
        String sql = """
                INSERT INTO %s (id, user_id, event_type, event_date, workout_name, workout_description)
                VALUES (:id, :userId, 'workout', :date, :workoutName, :workoutDescription)
                """.formatted(EVENT_TABLE_NAME);

        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("userId", userId)
                .addValue("date", event.date())
                .addValue("workoutName", event.workoutName())
                .addValue("workoutDescription", event.workoutDescription()));

        WorkoutEvent saved = new WorkoutEvent(id, event.date(), event.workoutName(), event.workoutDescription());
        log.debug("repository=workout_event_save outcome=success eventId={} userId={}", id, userId);
        return saved;
    }

    @Override
    @SuppressWarnings("null")
    public WorkoutEvent updateWorkoutEvent(UUID userId, WorkoutEvent event) {
        String sql = """
                UPDATE %s
                SET workout_name = :workoutName,
                    workout_description = :workoutDescription
                WHERE id = :id AND user_id = :userId
                """.formatted(EVENT_TABLE_NAME);

        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", event.id())
                .addValue("userId", userId)
                .addValue("workoutName", event.workoutName())
                .addValue("workoutDescription", event.workoutDescription()));

        log.debug("repository=workout_event_update outcome=success eventId={} userId={}", event.id(), userId);
        return event;
    }

    @Override
    @SuppressWarnings("null")
    public WeightChangeEvent saveWeightEvent(UUID userId, WeightChangeEvent event) {
        UUID id = event.id() != null ? event.id() : UUID.randomUUID();
        String sql = """
                INSERT INTO %s (id, user_id, event_type, event_date, exercise_name, prev_weight, new_weight)
                VALUES (:id, :userId, 'weight', :date, :exerciseName, :prevWeight, :newWeight)
                """.formatted(EVENT_TABLE_NAME);

        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("userId", userId)
                .addValue("date", event.date())
                .addValue("exerciseName", event.exerciseName())
                .addValue("prevWeight", event.prevWeight())
                .addValue("newWeight", event.newWeight()));

        WeightChangeEvent saved = new WeightChangeEvent(id, event.date(), event.exerciseName(), event.prevWeight(),
                event.newWeight());
        log.debug("repository=weight_event_save outcome=success eventId={} userId={}", id, userId);
        return saved;
    }

    @Override
    @SuppressWarnings("null")
    public WeightChangeEvent updateWeightEvent(UUID userId, WeightChangeEvent event) {
        String sql = """
                UPDATE %s
                SET prev_weight = :prevWeight,
                    new_weight = :newWeight
                WHERE id = :id AND user_id = :userId
                """.formatted(EVENT_TABLE_NAME);

        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", event.id())
                .addValue("userId", userId)
                .addValue("prevWeight", event.prevWeight())
                .addValue("newWeight", event.newWeight()));

        log.debug("repository=weight_event_update outcome=success eventId={} userId={}", event.id(), userId);
        return event;
    }

    @Override
    @SuppressWarnings("null")
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        String sql = "DELETE FROM %s WHERE id = :id AND user_id = :userId".formatted(EVENT_TABLE_NAME);
        jdbc.update(sql, new MapSqlParameterSource().addValue("id", id).addValue("userId", userId));
        log.debug("repository=activity_event_delete outcome=success eventId={} userId={}", id, userId);
    }

    @Override
    @SuppressWarnings("null")
    public PagedActivityEventsResponse findPagedByUserId(
            UUID userId,
            LocalDate start,
            LocalDate end,
            String exerciseName,
            String eventType,
            int page,
            int size) {
        StringBuilder whereClause = new StringBuilder(" WHERE user_id = :userId");
        MapSqlParameterSource params = new MapSqlParameterSource("userId", userId);

        if (start != null) {
            whereClause.append(" AND event_date >= :start");
            params.addValue("start", start);
        }
        if (end != null) {
            whereClause.append(" AND event_date < :end");
            params.addValue("end", end);
        }
        if (exerciseName != null && !exerciseName.isBlank()) {
            whereClause.append(" AND LOWER(exercise_name) = LOWER(:exerciseName)");
            params.addValue("exerciseName", exerciseName.trim());
        }
        if (eventType != null && !eventType.isBlank()) {
            whereClause.append(" AND LOWER(event_type) = LOWER(:eventType)");
            params.addValue("eventType", eventType.trim());
        }

        String countSql = "SELECT COUNT(*) FROM " + EVENT_TABLE_NAME + whereClause;
        Long totalObj = jdbc.queryForObject(countSql, params, Long.class);
        long totalCount = totalObj != null ? totalObj : 0L;

        int offset = page * size;
        params.addValue("limit", size);
        params.addValue("offset", offset);

        String dataSql = """
                SELECT id, event_type, event_date, exercise_name, prev_weight, new_weight, workout_name, workout_description
                FROM %s
                %s
                ORDER BY event_date DESC, id DESC
                LIMIT :limit OFFSET :offset
                """
                .formatted(EVENT_TABLE_NAME, whereClause);

        List<ActivityEvent> items = jdbc.query(dataSql, params, EVENT_ROW_MAPPER);
        log.debug(
                "repository=activity_events_paged outcome=success userId={} page={} size={} totalCount={} returned={}",
                userId, page, size, totalCount, items.size());

        return new PagedActivityEventsResponse(items, totalCount, page, size);
    }

    @Override
    @SuppressWarnings("null")
    public Map<String, WeightChangeSummaryEntry> getWeightChangeSummary(UUID userId, String exerciseName) {
        StringBuilder sql = new StringBuilder("""
                SELECT exercise_name,
                       COUNT(*) AS weight_change_count,
                       MAX(event_date) AS latest_event_at
                FROM %s
                WHERE user_id = :userId
                  AND event_type = 'weight'
                  AND exercise_name IS NOT NULL
                """.formatted(EVENT_TABLE_NAME));

        MapSqlParameterSource params = new MapSqlParameterSource("userId", userId);

        if (exerciseName != null && !exerciseName.isBlank()) {
            sql.append(" AND LOWER(exercise_name) = LOWER(:exerciseName)");
            params.addValue("exerciseName", exerciseName.trim());
        }

        sql.append(" GROUP BY exercise_name ORDER BY exercise_name ASC");

        Map<String, WeightChangeSummaryEntry> summary = new LinkedHashMap<>();
        jdbc.query(sql.toString(), params, (rs) -> {
            String name = rs.getString("exercise_name");
            long count = rs.getLong("weight_change_count");
            LocalDate latest = rs.getObject("latest_event_at", LocalDate.class);
            summary.put(name, new WeightChangeSummaryEntry(count, latest));
        });

        log.debug("repository=weight_change_summary outcome=success userId={} exerciseName={} entries={}",
                userId, exerciseName, summary.size());
        return summary;
    }

    private static ActivityEvent mapRow(ResultSet rs, int rowNum) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        String type = rs.getString("event_type");
        LocalDate date = rs.getObject("event_date", LocalDate.class);

        return switch (type) {
            case "weight" -> new WeightChangeEvent(
                    id,
                    date,
                    rs.getString("exercise_name"),
                    rs.getDouble("prev_weight"),
                    rs.getDouble("new_weight"));
            case "workout" -> new WorkoutEvent(
                    id,
                    date,
                    rs.getString("workout_name"),
                    rs.getString("workout_description"));
            default -> throw new IllegalStateException("Unknown event_type: " + type);
        };
    }
}
