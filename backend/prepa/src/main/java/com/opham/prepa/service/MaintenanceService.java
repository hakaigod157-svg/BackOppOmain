package com.opham.prepa.service;

import com.opham.prepa.Utils.UserSessionManager;
import com.opham.prepa.mapper.Maintenance.*;
import com.opham.prepa.model.Maintenance.*;
import com.opham.prepa.partage.CodeGenerator;
import com.opham.prepa.repository.Maintenance.MaintenanceRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Date;
import java.util.List;

@Repository
public class MaintenanceService implements MaintenanceRepository {

    private final UserSessionManager userSessionManager;
    private final CodeGenerator code;
    private final JdbcTemplate jdbcTemplate;

    public MaintenanceService(
            UserSessionManager userSessionManager,
            CodeGenerator code,
            JdbcTemplate jdbcTemplate) {
        this.userSessionManager = userSessionManager;
        this.code = code;
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public List<DemandeMaint> getDemandeMaintenance(String sessionId) {

        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);

        String sql ="SELECT * FROM MAINT_OPHAM..MAINT_DEMANDE ";

        System.out.println(sql);
        return jdbcTemplate.query(
                sql,
               // new Object[]{codeDemande},
                new DemandeMaintenanceMapper()
        );
    }



    @Override
    public List<Maintenance> getMaintenance(String sessionId) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT * FROM MAINT_OPHAM..MAINT_MAINTENANCE";
        return jdbcTemplate.query(sql,new MaintenanceListMapper());
    }


    @Override
    public String creerDemandeCode(String sessionId) {
        return code.generateCode(sessionId,"DM");
    }

    @Override
    public String creeMtnceCode(String sessionId) {
        return code.generateCode(sessionId, "MT");
    }


    /*
    @Override
    public void validerDemande(String sessionId, String demandeCode) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String maintCode = creeMtnceCode(sessionId);
        String sql = "{call MAINT_OPHAM..x_ValiderDemande (?, ?)}";
        jdbcTemplate.update(sql, demandeCode, maintCode);
    }
    */


    @Override
    public void validerDemande(
            String sessionId,
            String demandeCode,
            Integer voitureKm,
            String classification
    ) {
        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);

        String maintCode = creeMtnceCode(sessionId);

        String sql =
                "{call MAINT_OPHAM..x_ValiderDemande (?, ?, ?, ?)}";

        jdbcTemplate.update(
                sql,
                demandeCode,
                maintCode,
                voitureKm,
                classification
        );
    }



    @Override
    public void enregistrDmd(String sessionId, String demandeCode, String demandeVoiture, String demandeMarque, String demandeType, String demandeDescr, Integer demandeKm) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_CreateDemande (?,?,?,?,?,?)}";
        jdbcTemplate.update(sql, demandeCode, demandeVoiture,demandeMarque,demandeType,demandeDescr,demandeKm);
    }

    @Override
    public void updateDemande(String sessionId, String demandeCode, Date demandeDate, String demandeVoiture, String demandeMarque, String demandeType, String demandeAuteur, String demandeDescr) {
        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);

        String sql = "{call MAINT_OPHAM..x_Update_Edit (?, ?, ?, ?, ?, ?, ?)}";

        jdbcTemplate.update(
                sql,
                demandeCode,
                demandeDate,
                demandeVoiture,
                demandeMarque,
                demandeType,
                demandeAuteur,
                demandeDescr
        );
    }

    /*
    @Override
        public void refuserDemande(String sessionId, String demandeCode) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_UpdateDemande (3, ?)}";
        jdbcTemplate.update(sql, demandeCode);
    }
*/
    @Override
    public void refuserDemande(String sessionId, String demandeCode, String typeRefus, String descRefus) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_RefuserDemande (?, ?,?)}";
        jdbcTemplate.update(sql, demandeCode,typeRefus,descRefus);
    }

    @Override
    public void supprDmd(String sessionId, String demandeCode) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_DeleteDemande (?)}";
        jdbcTemplate.update(sql, demandeCode);
    }





    @Override
    public DemandeMaint getDmdbyCode(String sessionId, String demandeCode) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);

        String sql = "{call MAINT_OPHAM..x_GetDemandeByCode(?)}";

        List<DemandeMaint> resultat = jdbcTemplate.query(
                sql,new Object[] { demandeCode },new DemandeMaintenanceMapper()
        );
        return resultat.isEmpty() ? null : resultat.get(0);
    }


    @Override
    public List<Voiture> getVoiture(String sessionId) {
        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_ListeVoiture}";
        return jdbcTemplate.query(sql,new VoitureMapper()
        );
    }

@Override
    public Voiture getVoitureByNum(String sessionId, String numVoiture){
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_GetVoitureByNum(?)}";
        List<Voiture> resultat = jdbcTemplate.query(sql,new Object[] { numVoiture },new VoitureMapper());
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public Integer getVoitureLastKm(String sessionId, String numVoiture) {
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_GetVoitureLastKm(?)}";

        return jdbcTemplate.queryForObject(sql, Integer.class, numVoiture);
    }

    @Override
    public List<Enumerat>getEnum(String sessionId, String enumValeur) {

        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_GetEnumeration(?)}";
        return jdbcTemplate.query(sql,new Object[] { enumValeur },new EnumeratMapper());
    }


    @Override
    public List<Enumerat>getTypeMaintenance(String sessionId ) {

        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_TYPE_MAINTENANCE";
        return jdbcTemplate.query(sql,new EnumeratMapper());
    }



    @Override
    public List<Enumerat>getTypeClassific(String sessionId ) {

        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_TYPE_CLASSIFICATION";
        return jdbcTemplate.query(sql,new EnumeratMapper());
    }



    @Override
    public List<Enumerat>getTypeExecution(String sessionId) {

        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_TYPE_EXECUTION";
        return jdbcTemplate.query(sql,new EnumeratMapper());
    }

    @Override
    public List<Etape>getEtapesParClass(String sessionId, String natureEtape, String classification) {

        JdbcTemplate jdbcTemplate =
                userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_ListeEtapeByClassification(?,?)}";

        return jdbcTemplate.query(sql,new Object[] {natureEtape, classification} ,new EtapeMapper());
    }



    @Override
    public void fermerDemande(String sessionId, String demandeCode){
        JdbcTemplate jdbcTemplate = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_CloturerDemande(?)}";
        jdbcTemplate.update(sql, demandeCode);
    }
/*
   @Override
    public String getLastEtape(String sessionId, String demandeCode){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql="{call MAINT_OPHAM..x_GetDemandeEtat(?)}";
        return jdb.queryForObject(sql, String.class, demandeCode);
    }
    */

    @Override
    public List<DemandeStatut> getDemandeStatus(String sessionId, String demandeCode){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql="{call MAINT_OPHAM..x_GetDemandeEtat(?)}";
        return jdb.query(sql, new Object[]{ demandeCode }, new DemandeStatutMapper());
    }

    @Override
    public List<MaintStatus> getMaintStatus(String sessionId, String maintCode){
        JdbcTemplate jj = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql="{call MAINT_OPHAM..x_GetStatutMaintenance(?)}";
        return jj.query(sql,new Object[]{maintCode}, new MaintStatusMapper());
    }
/*
    @Override
    public List<Historique> getHistoriqueDmd(String sessionId, String demandeCode) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_GetDemandeHistorique(?)}";

        return jdb.query(sql,  new Object[]{ demandeCode},new HistoriqueMapper());
    }

 */



    @Override
    public List<EtapeLigne> getEtapePrepa(String sessionId , String maintCode){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_GetEtapeMaintP(?)}";
        return jdb.query(sql, new Object[] {maintCode},new EtapeLigneMapper());

    }

    @Override
    public List<Realisation> getEtapeReal(String sessionId, String maintCode){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_GetEtapeMaintR(?)}";
        return jdb.query(sql, new Object[] {maintCode},new RealisationMapper());
    }
////////////////////////////////


    /* @Override
    public void validerEtapePrepa(String sessionId, String maintCode, String etapeLigne, String intervenant) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_ValiderEtapePrepa(?, ?, ?)}";
        jdb.update(sql, maintCode, etapeLigne, intervenant);
    }
    */




    /*
    @Override
    public void validerEtapePrepa(String sessionId, String maintCode, String etapeLigne) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_ValiderEtapePrepa(?, ?)}";
        jdb.update(sql, maintCode, etapeLigne);
    }

    @Override
    public void validerEtapeReal(String sessionId, String maintCode, String intervReal,
                                 String action, String execution, String fnr, Double prix, String marque, String dateReal) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_ValiderEtapeReal(?, ?, ?, ?, ?, ?, ?, ?)}";
        jdb.update(sql, maintCode, intervReal, action,execution, fnr, prix, marque, dateReal);
    }


    */



    @Override
    public void addEtapeReal(String sessionId, String maintCode, String intervReal,
                             String datePrevu, String action, String fnr, Double prix, String marque) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "{call MAINT_OPHAM..x_CreateEtapeReal(?, ?, ?, ?, ?, ?, ?)}";
        jdb.update(sql, maintCode, intervReal, datePrevu, action, fnr, prix, marque);
    }


    @Override
    public List<Enumerat> getTypeAction(String sessionId){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_TYPE_ACTION";
        return jdb.query(sql,new EnumeratMapper());

    }




    @Override
    public List<Enumerat> getFournisseurs(String sessionId){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_FOURNISSEURS";
        return jdb.query(sql,new EnumeratMapper());
    }
    @Override
    public List<Enumerat> getMarquePiece(String sessionId) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_MARQUE_PIECE";
        return jdb.query(sql,new EnumeratMapper());
    }


    @Override
    public List<Enumerat> getTypeRefus(String sessionId){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_TYPE_REFUS";
        return jdb.query(sql,new EnumeratMapper());

    }

    @Override
    public List<FicheVoiture> getListeFicheVoiture(String sessionId){
        JdbcTemplate jdbVoiture = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql="{call MAINT_OPHAM..x_VEHICULE}";
        return jdbVoiture.query(sql,new FicheVoitureMapper());
    }

    @Override
    public List<FicheVoiture> getListeVoiture(String sessionId){
        JdbcTemplate jdbVoiture = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql="SELECT * FROM MAINT_OPHAM..MAINT_VOITURE";
        return jdbVoiture.query(sql,new FicheVoitureMapper());
    }

    @Override
    public void validerEtapePrepa(String sessionId,String maintCode,String etapeLigne,String datePrepa, byte[] fichier) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);

        // La PJ est optionnelle. Si elle est présente, on la met à jour avant validation.
        if (fichier != null && fichier.length > 0) {
            String sqlUpdate = """
            UPDATE MAINT_OPHAM..MAINT_ETAPE_LIGNE
            SET MAINT_ETAPE_PJ = ?
            WHERE MAINT_CODE_LIGNE = ?
              AND MAINT_ETAPE_LIGNE = ?
            """;

            jdb.update(sqlUpdate, fichier, maintCode, etapeLigne);
        }
        String sqlValidation =
                "{call MAINT_OPHAM..x_ValiderEtapePrepa(?, ?,?)}";
        jdb.update(sqlValidation, maintCode, etapeLigne,datePrepa);
    }


    @Override
    public void validerEtapeReal(String sessionId,String maintCode,String intervReal,String action,String execution,String fnr,Double prix,String marque,String dateReal,byte[] fichier, String reference) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        // La PJ est optionnelle. Si elle est présente, on la met à jour avant validation.
        if (fichier != null && fichier.length > 0) {
            String sqlUpdate = """
            UPDATE MAINT_OPHAM..MAINT_REALISATION
            SET MAINT_PJ_REAL = ?
            WHERE MAINT_CODE_REAL = ?
              AND MAINT_INTERV_REAL = ?
            """;

            jdb.update(sqlUpdate, fichier, maintCode, intervReal);
        }

        String sqlValidation =
                "{call MAINT_OPHAM..x_ValiderEtapeReal(?, ?, ?, ?, ?, ?, ?, ?,?)}";

        jdb.update(sqlValidation,maintCode,intervReal,action,execution,fnr,prix,marque,dateReal,reference);
    }

    @Override
    public byte[] getEtapePrepaPJ(
            String sessionId, String maintCode, String etapeLigne) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);

        String sql = "{call MAINT_OPHAM..x_GetEtapePrepaPJ(?, ?)}";

        List<byte[]> resultat = jdb.query(sql, (rs, rowNum) -> rs.getBytes(1), maintCode,etapeLigne);

        return resultat.isEmpty() ? null : resultat.get(0);
    }


    @Override
    public byte[] getEtapeRealPJ(
            String sessionId, String maintCode, String intervReal) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);

        String sql = "{call MAINT_OPHAM..x_GetEtapeRealPJ(?, ?)}";

        List<byte[]> resultat = jdb.query(sql,(rs, rowNum) -> rs.getBytes(1), maintCode,intervReal);

        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public void updatePJReal(byte[] fichier,String sessionId,String maintCode,String etape){
        JdbcTemplate jz = userSessionManager.getUserJdbcTemplate(sessionId);

        if (fichier != null && fichier.length > 0) {
            String sqlUpdate =
             """
                UPDATE MAINT_OPHAM..MAINT_REALISATION
                SET MAINT_PJ_REAL = ?
                WHERE MAINT_CODE_REAL = ?
                AND MAINT_INTERV_REAL = ?
            """;

            jz.update(sqlUpdate, fichier, maintCode, etape);
        }
    }

    @Override
    public void updatePJ(byte[] fichier,String sessionId,String maintCode,String etape){
        JdbcTemplate jz = userSessionManager.getUserJdbcTemplate(sessionId);

        if (fichier != null && fichier.length > 0) {
            String sqlUpdate =
             """
                UPDATE MAINT_OPHAM..MAINT_REALISATION
                SET MAINT_ETAPE_PJ = ?
                WHERE MAINT_CODE_LIGNE = ?
                AND MAINT_ETAPE_LIGNE = ?
            """;

            jz.update(sqlUpdate, fichier, maintCode, etape);
        }
    }


    @Override
    public List<Enumerat> getReferencePiece (String sessionId ) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE FROM MAINT_OPHAM..VIEW_REFERENCE";
        return jdb.query(sql,new EnumeratMapper());
    }

    @Override
    public List<Etape> getEtapesGlobales (String sessionid){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionid);
        String sql = "SELECT CODE FROM MAINT_OPHAM..MAINT_PARAMETRE";
        return jUser.query(sql,new EtapeMapper());
    }


    @Override
    public List<DeadLine> getDateButoir(String sessionId,String maintCode){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "{call MAINT_OPHAM..x_GetRealisationDeadline(?)}";
        return jUser.query(sqlGet,new Object[]{maintCode} ,new DeadLineMapper());
    }


    @Override
    public List<Maintenance> getMtVT(String sessionId , String VoitNum){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "{call MAINT_OPHAM..x_VoitMaintenance(?)}";
        return jUser.query(sqlGet,new Object[]{VoitNum},new MaintenanceListMapper());

    }

    @Override
    public List<EtapeEnCours> getEtapeMaint(String sessionId , String maintCode){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "{call MAINT_OPHAM..x_GetDemandeEtat(?)}";
        return jUser.query(sqlGet,new Object[]{maintCode},new EtapeEnCoursMapper());

    }

    @Override
    public void editMaintEnum(String sessionId, String maintValeur, String payload){
    JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "{call MAINT_OPHAM..x_EditReparation(?,?)}";
        jUser.update(sqlGet,maintValeur,payload);
    }


    @Override
    public LocalDate getDateFinale(String sessionId, String maintCode){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "SELECT MAX(MAINT_DATE_REAL) FROM MAINT_OPHAM..MAINT_REALISATION WHERE MAINT_CODE_REAL = ?";
       return jUser.queryForObject(sqlGet,LocalDate.class,maintCode);
    }

    @Override
    public void DeleteDate(String sessionId, String maintCode, String etapeLigne){
        JdbcTemplate jUSze = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "UPDATE MAINT_OPHAM..MAINT_ETAPE_LIGNE SET MAINT_ETAPE_REEL= null  WHERE MAINT_CODE_LIGNE = ? AND MAINT_ETAPE_LIGNE = ?";
        jUSze.update(sql,maintCode,etapeLigne);
    }


    @Override
    public void DeleteDateREAL(String sessionId, String maintCode, String etapeLigne){
        JdbcTemplate jUSze = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "UPDATE MAINT_OPHAM..MAINT_REALISATION SET MAINT_DATE_REAL= null , MAINT_EXECUTION = null , MAINT_ACTION_REAL = null ,MAINT_REFERENCE_PIECE = null , MAINT_FNR_REAL =null , MAINT_MRAQUE_MARQUE= null, MAINT_PRIX_REAL = NULL , MAINT_PJ_REAL = NULL  WHERE MAINT_CODE_REAL = ? AND MAINT_INTERV_REAL = ?";
        jUSze.update(sql,maintCode,etapeLigne);
    }

    @Override
    public List<Calendrier> affichageCalendrier(String sessionId){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "{call MAINT_OPHAM..x_EtapeCalendrier}";
        return jUser.query(sqlGet,new CalendrierMapper());
    }

    @Override
    public List<Categorie> getCategorieAction(String sessionId){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "SELECT * FROM MAINT_OPHAM..VIEW_CATEGORIE_ACTION";
        return jUser.query(sqlGet,new CategorieMapper());
    }

    @Override
    public List<Categorie> getCategorieActionPP(String sessionId, Integer etape){
        JdbcTemplate jUser = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "SELECT * FROM MAINT_OPHAM..VIEW_CATEGORIE_ACTION WHERE ORDRE = ? ";
        return jUser.query(sqlGet,new Object[]{etape},new CategorieMapper());
    }

    public List<Action> getActionOrdonnee(String sessionId ){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE,ORDRE FROM MAINT_OPHAM..VIEW_TYPE_ACTION";
        return jdb.query(sql,new ActionMapper());
    }



    public List<Action> getActffionOrdonnee(String sessionId, List<Integer> M){
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);
        String sql = "SELECT ENUM_CODE,ORDRE FROM MAINT_OPHAM..VIEW_TYPE_ACTION WHERE ORDRE IN ?";
        return jdb.query(sql,new Object[]{M}, new ActionMapper());
    }



    @Override
    public List<Enumerat> getRealisation(String sessionId, String classification){
        JdbcTemplate jZ = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlget = "SELECT DISTINCT ENUM_CODE FROM MAINT_OPHAM..MAINT_ENUMERATION WHERE ENUM_VALEUR LIKE '%ETAPE_REAL_%' AND ENUM_CODE NOT IN (SELECT ENUM_CODE FROM MAINT_OPHAM..MAINT_ENUMERATION WHERE ENUM_VALEUR LIKE '%ETAPE_REAL_' + ? +'%')";
        return jZ.query(sqlget,new Object[]{classification},new EnumeratMapper());
    }

   @Override
    public Integer PJChecker(String sessionId,String etape){
        JdbcTemplate jZ = userSessionManager.getUserJdbcTemplate(sessionId);
        String sqlGet = "SELECT PJ from MAINT_OPHAM..MAINT_PARAMETRE WHERE CODE = ?";
        return jZ.queryForObject(sqlGet,Integer.class,etape);
    }




    public void addFicheVoiture(
            String sessionId,
            String immatriculation,
            String marque,
            Integer annee,
            String modele,
            String beneficiaire,
            Integer km,
            Integer etat,
            byte[] imageBytes) {

        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);

        String checkSql = "SELECT COUNT(*) FROM MAINT_OPHAM..MAINT_VOITURE WHERE IMMATRICULATION = ?";
        Integer count = jdb.queryForObject(checkSql, Integer.class, immatriculation);
        if (count != null && count > 0) {
            throw new IllegalArgumentException("Un véhicule avec cette immatriculation existe déjà.");
        }

        String sql = "INSERT INTO MAINT_OPHAM..MAINT_VOITURE "
                + "(IMMATRICULATION, MARQUE, ANNEE, MODELE, BENEFICIAIRE, KM, ETAT, IMAGE) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        jdb.update(
                sql,
                immatriculation,
                marque,
                annee,
                modele,
                beneficiaire,
                km != null ? km : 0,
                etat != null ? etat : 1,
                new SqlParameterValue(Types.LONGVARBINARY, imageBytes)
        );
    }

    // 2. MODIFICATION DANS MAINT_VOITURE
    public void updateFicheVoiture(
            String sessionId,
            String immatriculation,
            String marque,
            Integer annee,
            String modele,
            String beneficiaire,
            Integer km,
            Integer etat,
            byte[] imageBytes) {

        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);

        if (imageBytes != null && imageBytes.length > 0) {
            String sql = "UPDATE MAINT_OPHAM..MAINT_VOITURE SET "
                    + "MARQUE = ?, "
                    + "ANNEE = ?, "
                    + "MODELE = ?, "
                    + "BENEFICIAIRE = ?, "
                    + "KM = ?, "
                    + "ETAT = ?, "
                    + "IMAGE = ? "
                    + "WHERE IMMATRICULATION = ?";

            jdb.update(
                    sql,
                    marque,
                    annee,
                    modele,
                    beneficiaire,
                    km != null ? km : 0,
                    etat != null ? etat : 1,
                    new SqlParameterValue(Types.LONGVARBINARY, imageBytes),
                    immatriculation
            );
        } else {
            // Ne pas écraser IMAGE si aucune nouvelle photo n'a été envoyée
            String sql = "UPDATE MAINT_OPHAM..MAINT_VOITURE SET "
                    + "MARQUE = ?, "
                    + "ANNEE = ?, "
                    + "MODELE = ?, "
                    + "BENEFICIAIRE = ?, "
                    + "KM = ?, "
                    + "ETAT = ? "
                    + "WHERE IMMATRICULATION = ?";

            jdb.update(
                    sql,
                    marque,
                    annee,
                    modele,
                    beneficiaire,
                    km != null ? km : 0,
                    etat != null ? etat : 1,
                    immatriculation
            );
        }
    }

    public String getVoitureImage(String sessionId, String immatriculation) {
        JdbcTemplate jdb = userSessionManager.getUserJdbcTemplate(sessionId);


        jdb.execute("SET TEXTSIZE 10485760");

        String sql = "SELECT IMAGE FROM MAINT_OPHAM..MAINT_VOITURE WHERE IMMATRICULATION = ?";
        List<byte[]> rows = jdb.query(sql, (rs, rowNum) -> rs.getBytes("IMAGE"), immatriculation);

        if (rows.isEmpty() || rows.get(0) == null || rows.get(0).length == 0) {
            return null;
        }
        return Base64.getEncoder().encodeToString(rows.get(0));
    }


}