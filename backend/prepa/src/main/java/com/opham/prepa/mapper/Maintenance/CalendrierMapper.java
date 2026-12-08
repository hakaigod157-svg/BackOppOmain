package com.opham.prepa.mapper.Maintenance;

import com.opham.prepa.model.Maintenance.Calendrier;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CalendrierMapper implements RowMapper<Calendrier> {
    @Override
    public Calendrier mapRow(ResultSet rs, int rowNum) throws SQLException {
        Calendrier cal = new Calendrier();
        cal.setMAINT_CODE(rs.getString("MAINT_CODE"));
        cal.setMAINT_TYPE(rs.getString("MAINT_TYPE"));
        cal.setVOIT_NUM(rs.getString("VOIT_NUM"));
        cal.setMAINT_ETAPE_PREVU(rs.getDate("MAINT_ETAPE_PREVU"));
        cal.setMAINT_ETAPE_LIGNE(rs.getString("MAINT_ETAPE_LIGNE"));
        return cal;

    }
}
