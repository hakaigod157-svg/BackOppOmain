package com.opham.prepa.mapper.Maintenance;

import com.opham.prepa.model.Maintenance.Categorie;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CategorieMapper implements RowMapper<Categorie> {
    public Categorie mapRow(ResultSet rs, int rowNum) throws SQLException {
        Categorie gri = new Categorie();
        gri.setORDRE(rs.getInt("ORDRE"));
        gri.setLISTE(rs.getString("LISTE"));
        return gri;
    }
}
