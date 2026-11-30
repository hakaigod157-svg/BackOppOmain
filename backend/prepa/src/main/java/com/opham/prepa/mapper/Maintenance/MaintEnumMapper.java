package com.opham.prepa.mapper.Maintenance;

import com.opham.prepa.model.Maintenance.MaintEnumeration;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MaintEnumMapper implements RowMapper<MaintEnumeration> {
    @Override
    public MaintEnumeration mapRow(ResultSet rs, int rowNum) throws SQLException {
        MaintEnumeration maintEnum = new MaintEnumeration();
        maintEnum.setENUM_CODE(rs.getString("ENUM_CODE"));
        maintEnum.setENUM_VALEUR(rs.getString("ENUM_VALEUR"));
        maintEnum.setORDRE(rs.getInt("ORDRE"));
        return maintEnum;
    }
}
