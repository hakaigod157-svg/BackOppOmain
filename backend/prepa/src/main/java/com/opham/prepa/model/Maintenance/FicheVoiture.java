package com.opham.prepa.model.Maintenance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class FicheVoiture implements Serializable {
    private String IMMATRICULATION;
    private String MARQUE;
    private String MODELE;
    private String BENEFICIAIRE;
    private Integer ANNEE;
    private Integer KM;

}
