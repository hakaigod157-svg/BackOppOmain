package com.opham.prepa.repository.Maintenance;

import com.opham.prepa.model.Maintenance.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface MaintenanceRepository {

    List<Voiture> getVoiture(String sessionId);

    List<DemandeMaint> getDemandeMaintenance(
            String sessionId
//            String codeDemande
    );

    List<Maintenance> getMaintenance(
            String sessionId
    );

    String creerDemandeCode(String sessionId);

    String creeMtnceCode(String sessionId);


  void validerDemande(String sessionId, String demandeCode , Integer voitureKm , String classification);

    //void enregistrDmd(String sessionId, String demandeCode, String demandeVoiture, String demandeMarque, String demandeType, String demandeDescr);

    void enregistrDmd(String sessionId, String demandeCode, String demandeVoiture, String demandeMarque, String demandeType, String demandeDescr, Integer demandeKm);

    void updateDemande(
            String sessionId,
            String demandeCode,
            Date demandeDate,
            String demandeVoiture,
            String demandeMarque,
            String demandeType,
            String demandeAuteur,
            String demandeDescr
    );

    //void refuserDemande(String sessionId, String demandeCode);

    /*
    @Override
        public void refuserDemande(String sessionId, String demandeCode) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_UpdateDemande (3, ?)}";
        jdbcTemplate.update(sql, demandeCode);
    }
*/
    void refuserDemande(String sessionId, String demandeCode, String typeRefus, String descRefus);

    void supprDmd(String sessionId, String demandeCode);

  void DeleteDate(String sessionId, String maintCode, String etapeLigne);

  DemandeMaint getDmdbyCode(String sessionId, String demandeCode);

    Voiture getVoitureByNum(String sessionId, String numVoiture);

    Integer getVoitureLastKm(String sessionId, String numVoiture);



    List<Enumerat>getEnum(String sessionId, String enumValeur);

    List<Enumerat>getTypeMaintenance(String sessionId);

    List<Enumerat>getTypeClassific(String sessionId);

    List<Enumerat>getTypeExecution(String sessionId);

    List<Etape> getEtapesParClass(String sessionId, String natureEtape , String classification);


    void fermerDemande(String sessionId, String demandeCode);

    //String getLastEtape(String sessionId, String demandeCode);

    List<DemandeStatut> getDemandeStatus(String sessionId, String demandeCode);

    List<MaintStatus> getMaintStatus(String sessionId, String maintCode);

   // List<Historique> getHistoriqueDmd(String sessionId, String demandeCode);

    List<EtapeLigne> getEtapePrepa(String sessionId, String maintCode);

    List<Realisation> getEtapeReal(String sessionId, String maintCode);

   // void validerEtapePrepa(String sessionId, String maintCode, String etapeLigne, String intervenant);





    //void validerEtapePrepa(String sessionId, String maintCode, String etapeLigne);

    List<FicheVoiture> getListeVoiture(String sessionId);

    /**void validerEtapeReal(String sessionId, String maintCode, String intervReal,
                          String action, String fnr, Double prix, String marque, String dateReal);
     */

    /*void validerEtapeReal(String sessionId, String maintCode, String intervReal,
                          String action, String execution, String fnr, Double prix, String marque, String dateReal);
    */

    // void validerEtapePrepa(String sessionId,String maintCode,String etapeLigne,byte[] fichier);


  void validerEtapePrepa(String sessionId, String maintCode, String etapeLigne, String datePrepa, byte[] fichier);

  /* void validerEtapeReal(
            String sessionId,
            String maintCode,
            String intervReal,
            String action,
            String execution,
            String fnr,
            Double prix,
            String marque,
            String dateReal,
            byte[] fichier
    );
    
   */

    void addEtapeReal(String sessionId, String maintCode, String intervReal,
                      String datePrevu, String action, String fnr, Double prix, String marque);

    List<Enumerat> getTypeAction(String sessionId);

    List<Enumerat> getFournisseurs(String sessionId);

    List<Enumerat> getMarquePiece(String sessionId);

    List<Enumerat> getTypeRefus(String sessionId);

    List<FicheVoiture> getListeFicheVoiture(String sessionId);

    void validerEtapeReal(String sessionId, String maintCode, String intervReal, String action, String execution, String fnr, Double prix, String marque, String dateReal, byte[] fichier, String reference,String commentaire);

    byte[] getEtapePrepaPJ(
            String sessionId, String maintCode, String etapeLigne);

    byte[] getEtapeRealPJ(
            String sessionId, String maintCode, String intervReal);

  void updatePJReal(byte[] fichier, String sessionId, String maintCode, String etape);

  void updatePJ(byte[] fichier, String sessionId, String maintCode, String etape);

  List<Enumerat> getReferencePiece(String sessionId);

  List<Etape> getEtapesGlobales(String sessionid);

  List<DeadLine> getDateButoir(String sessionId, String maintCode);

  List<Maintenance> getMtVT(String sessionId, String VoitNum);

  List<EtapeEnCours> getEtapeMaint(String sessionId, String maintCode);

    //List<MaintEnumeration> editMaintEnum(String sessionId, String maintValeur);

  void editMaintEnum(String sessionId, String maintValeur, String payload);

  LocalDate getDateFinale(String sessionId, String maintCode);

  void DeleteDateREAL(String sessionId, String maintCode, String etapeLigne);

  List<Calendrier> affichageCalendrier(String sessionId);

  List<Categorie> getCategorieAction(String sessionId);

  List<Categorie> getCategorieActionPP(String sessionId, Integer etape);

  List<Enumerat> getRealisation(String sessionId, String classification);

  Integer PJChecker(String sessionId, String etape);

  /** DemandeMaint getDmdbyCode(String sessionId,String demandeCode); */
}