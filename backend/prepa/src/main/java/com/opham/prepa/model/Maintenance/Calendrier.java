package com.opham.prepa.model.Maintenance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Date;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Calendrier implements Serializable {
    private String MAINT_CODE;
    private String MAINT_TYPE;
    private String VOIT_NUM;
    private Date MAINT_ETAPE_PREVU;
    private String MAINT_ETAPE_LIGNE;
}
