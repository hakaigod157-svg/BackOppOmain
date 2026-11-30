package com.opham.prepa.model.Maintenance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintEnumeration implements Serializable{
    private String ENUM_CODE;
    private String ENUM_VALEUR;
    private Integer ORDRE;
}
