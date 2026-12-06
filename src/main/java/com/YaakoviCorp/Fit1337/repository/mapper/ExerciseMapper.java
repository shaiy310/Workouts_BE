package com.YaakoviCorp.Fit1337.repository.mapper;

import com.YaakoviCorp.Fit1337.model.Equipment;
import com.YaakoviCorp.Fit1337.model.Exercise;
import com.YaakoviCorp.Fit1337.model.MuscleGroup;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class ExerciseMapper implements RowMapper<Exercise> {
    @Override
    public Exercise mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
        return new Exercise(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                MuscleGroup.valueOf(rs.getString("muscle_group")),
                Equipment.valueOf(rs.getString("equipment")),
                rs.getDouble("weight"),
                rs.getString("image_path"));
    }
}
