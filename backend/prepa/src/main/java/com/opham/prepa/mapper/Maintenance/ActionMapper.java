package com.opham.prepa.mapper.Maintenance;

import com.opham.prepa.model.Maintenance.Action;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ActionMapper implements RowMapper<Action> {
    @Override
    public Action mapRow(ResultSet rs, int rowNum) throws SQLException {
        Action tantara = new Action();
        tantara.setENUM_CODE(rs.getString("ENUM_CODE"));
        tantara.setORDRE(rs.getInt("ORDRE"));
        return tantara;

    }
}
