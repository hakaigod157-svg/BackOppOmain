package com.opham.prepa.controller;
import com.opham.prepa.model.Maintenance.*;
import com.opham.prepa.service.MaintenanceService;
import org.apache.coyote.Response;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.opham.prepa.repository.Maintenance.MaintenanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api")

public class MaintenanceController {
    @Autowired
    private MaintenanceRepository mtnceRepo;

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/listDmdMntc")
    public ResponseEntity<List<DemandeMaint>> onListDemandeMtnce(@RequestHeader("Authorization") String sessionId)
    {
        try {
            List<DemandeMaint> demande = mtnceRepo.getDemandeMaintenance(sessionId);
            if (demande.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(demande, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


    @GetMapping("/listMtnce")
    public ResponseEntity<List<Maintenance>> onListMtnce(
            @RequestHeader("Authorization") String sessionId
            ) {
        try {
            List<Maintenance> mtnce = mtnceRepo.getMaintenance(sessionId);
            if (mtnce.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(mtnce, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


    @PostMapping("/valider")
    public ResponseEntity<Void> validerDemande(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam String demandeCode,
            @RequestParam Integer kmVoiture,
            @RequestParam String classification
    ) {
        mtnceRepo.validerDemande(sessionId, demandeCode,kmVoiture,classification);
        return ResponseEntity.ok().build();
    }

@PostMapping("/refuser")
    public ResponseEntity<Void> refuserDemande(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam String demandeCode,
            @RequestParam String typeRefus,
            @RequestParam (required = false) String descRefus
    ) {
        maintenanceService.refuserDemande(sessionId, demandeCode , typeRefus , descRefus);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/suppr")
    public ResponseEntity<Void> supprimerDemande(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam String demandeCode
    ) {
        maintenanceService.supprDmd(sessionId, demandeCode);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/update")
    public ResponseEntity<Void> updateDemande(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam String demandeCode,
            @RequestBody DemandeMaint demande
    ) {
        maintenanceService.updateDemande(
                sessionId,
                demandeCode,
                demande.getDEMANDE_DATE(),
                demande.getDEMANDE_VOITURE(),
                demande.getDEMANDE_MARQUE(),
                demande.getDEMANDE_TYPE(),
                demande.getDEMANDE_AUTEUR(),
                demande.getDEMANDE_DESCR()
        );
        return ResponseEntity.ok().build();
    }

    @GetMapping("/dmdCode")
    public ResponseEntity<String> getNextCode( @RequestHeader("Authorization") String sessionId) {
        String codeGenere = maintenanceService.creerDemandeCode(sessionId);
        return ResponseEntity.ok(codeGenere);
    }

    @GetMapping("/getDemandeByCode")
    public ResponseEntity<DemandeMaint> getDemandbyCode( @RequestHeader("Authorization") String sessionId , @RequestParam String demandeCode) {
        try {
            DemandeMaint demande = maintenanceService.getDmdbyCode(sessionId,demandeCode);
            if (demande == null) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(demande, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping("/enregistrer")
    public ResponseEntity<Void> saveDmd(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam String demandeCode,
            @RequestParam String demandeVoiture,
            @RequestParam String demandeMarque,
            @RequestParam String demandeType,
            @RequestParam String demandeDescr,
            @RequestParam Integer demandeKm
    ) {
        maintenanceService.enregistrDmd(sessionId,demandeCode,demandeVoiture,demandeMarque,demandeType,demandeDescr,demandeKm);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/allVoiture")
    public ResponseEntity<List<Voiture>> getVoiture(@RequestHeader("Authorization") String sessionId){

    List<Voiture> voitrKm = mtnceRepo.getVoiture(sessionId);
        if (voitrKm.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(voitrKm, HttpStatus.OK);
    }


    @GetMapping("/getVoitureTokana")
    public ResponseEntity<Voiture> getVoitureTokana(@RequestHeader("Authorization") String sessionId,@RequestParam("VOIT_NUM") String numVoiture){

    Voiture voitrKm = mtnceRepo.getVoitureByNum(sessionId,numVoiture);
        if (voitrKm.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(voitrKm, HttpStatus.OK);
    }

    @GetMapping("/getKmVoit")
    public ResponseEntity<Integer> getVoitureKm(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("VOIT_NUM") String numVoiture) {

        Integer km = mtnceRepo.getVoitureLastKm(sessionId, numVoiture);
        if (km == null) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return ResponseEntity.ok(km);
    }

    @GetMapping("/getEnumerat")
        public ResponseEntity<List<Enumerat>> getEnumerat(@RequestHeader ("Authorization") String sessionId , @RequestParam ("ENUM_VALEUR") String enumValeur){
            List<Enumerat> enumerate = mtnceRepo.getEnum(sessionId , enumValeur);
            if (enumerate.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(enumerate, HttpStatus.OK);
        }

     @GetMapping("/getTypeMaint")
            public ResponseEntity<List<Enumerat>> getTypeMaint(@RequestHeader ("Authorization") String sessionId ){
                List<Enumerat> enumerate = mtnceRepo.getTypeMaintenance(sessionId );
                if (enumerate.isEmpty()) {
                    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
                }
                return new ResponseEntity<>(enumerate, HttpStatus.OK);
            }


    @GetMapping("/getClassification")
    public ResponseEntity<List<Enumerat>> getClassification(@RequestHeader ("Authorization") String sessionId ){
        List<Enumerat> enumerate = mtnceRepo.getTypeClassific(sessionId);
        if (enumerate.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(enumerate, HttpStatus.OK);
    }

/*
    @GetMapping("/getEtapeListe")
    public ResponseEntity<List<Etape>>getListEtape(
            @RequestHeader ("Authorization") String sessionId ,
            @RequestParam ("NATURE") String natureEtape,
            @RequestParam ("CLASSIFICATION") String classification)
    {
        List<Etape> etapeList = mtnceRepo.getEtapesParClass(sessionId,natureEtape,classification);
        if (etapeList.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(etapeList, HttpStatus.OK);
    }

 */


    @GetMapping("/etapeEnCours")
    public ResponseEntity<List<DemandeStatut>>getEtapeEnCours( @RequestHeader ("Authorization") String sessionId ,@RequestParam("DEMANDE_CODE") String demandeCode){
       List<DemandeStatut> farany = mtnceRepo.getDemandeStatus(sessionId,demandeCode);
        return new ResponseEntity<>(farany, HttpStatus.OK);
    }

    @GetMapping("/etapeMaint")
    public ResponseEntity<List<EtapeEnCours>>getEtapeMaint( @RequestHeader ("Authorization") String sessionId ,@RequestParam("MAINT_CODE") String maintCode){
       List<EtapeEnCours> farany = mtnceRepo.getEtapeMaint(sessionId,maintCode);
        return new ResponseEntity<>(farany, HttpStatus.OK);
    }

    /*@GetMapping("/etapeEnCours")
    public ResponseEntity<List<MaintStatus>>getEtapeEnCours( @RequestHeader ("Authorization") String sessionId ,@RequestParam("MAINT_CODE") String demandeCode){
       List<MaintStatus> farany = mtnceRepo.getMaintStatus(sessionId,demandeCode);
        return new ResponseEntity<>(farany, HttpStatus.OK);
    }*/

  /* @PostMapping("/validEtape")
    public ResponseEntity<Void>validEtape(@RequestHeader ("Authorization") String sessionId, @RequestParam("DEMANDE_CODE") String demandeCode){
        mtnceRepo.validerEtape(sessionId,demandeCode);
        return ResponseEntity.ok().build();
    }
   */

    @PostMapping("/terminerDmd")
    public ResponseEntity<Void> fermerDemande(@RequestHeader ("Authorization") String sessionId, @RequestParam("MAINT_CODE") String demandeCode) {
        mtnceRepo.fermerDemande(sessionId, demandeCode);
        return ResponseEntity.ok().build();
    }



    @GetMapping("/getPrepaMaint")
    public ResponseEntity<List<EtapeLigne>> getPrepaMaint(@RequestHeader("Authorization")String sessionId, @RequestParam("MAINT_CODE_LIGNE") String maintCode){
        List<EtapeLigne> prepa = mtnceRepo.getEtapePrepa(sessionId,maintCode);
                if(prepa.isEmpty()){
                    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
                }
                return new ResponseEntity<>(prepa,HttpStatus.OK);
     }


    @GetMapping("/getRealMaint")
    public ResponseEntity<List<Realisation>> getRealMaint(@RequestHeader("Authorization")String sessionId, @RequestParam("MAINT_CODE_REAL") String maintCode){
        List<Realisation> realMadrid = mtnceRepo.getEtapeReal(sessionId,maintCode);
         if(realMadrid.isEmpty()){
             return new ResponseEntity<>(HttpStatus.NO_CONTENT);
         }
         return new ResponseEntity<>(realMadrid,HttpStatus.OK);
    }


    @PostMapping("/addEtapeReal")
    public ResponseEntity<?> addEtapeReal(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("MAINT_CODE_REAL") String maintCode,
            @RequestParam("MAINT_INTERV_REAL") String intervReal,
            @RequestParam(value = "MAINT_DATE_PREVU", required = false) String datePrevu,
            @RequestParam(value = "MAINT_ACTION_REAL", required = false) String action,
            @RequestParam(value = "MAINT_FNR_REAL", required = false) String fnr,
            @RequestParam(value = "MAINT_PRIX_REAL", required = false) Double prix,
            @RequestParam(value = "MAINT_MRAQUE_MARQUE", required = false) String marque) {
        mtnceRepo.addEtapeReal(sessionId, maintCode, intervReal, datePrevu, action, fnr, prix, marque);
        return ResponseEntity.ok(Collections.singletonMap("success", true));
    }


    @GetMapping("/getActions")
    public ResponseEntity<List<Enumerat>> getActions(@RequestHeader("Authorization") String sessionId){
        List<Enumerat> action = mtnceRepo.getTypeAction(sessionId);
        if(action.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(action, HttpStatus.OK);
    }


    @GetMapping("/getMarque")
    public ResponseEntity<List<Enumerat>> getMarquePiece(@RequestHeader("Authorization") String sessionId){
        List<Enumerat> marquePiece = mtnceRepo.getMarquePiece(sessionId);
        if(marquePiece.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(marquePiece, HttpStatus.OK);
    }

    @GetMapping("/getFnr")
    public ResponseEntity<List<Enumerat>> getFournisseurs(@RequestHeader("Authorization") String sessionId){
        List<Enumerat> fournisseurs = mtnceRepo.getFournisseurs(sessionId);
        if(fournisseurs.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(fournisseurs, HttpStatus.OK);
    }

    @GetMapping("/getTypeRefus")
    public ResponseEntity<List<Enumerat>> getTypeRefus(@RequestHeader("Authorization") String sessionId){
        List<Enumerat> refus = mtnceRepo.getTypeRefus(sessionId);
        if(refus.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(refus, HttpStatus.OK);
    }

    @GetMapping("/getTypeExecution")
    public ResponseEntity<List<Enumerat>> getTypeExecution(@RequestHeader("Authorization") String sessionId){
        List<Enumerat> exec = mtnceRepo.getTypeExecution(sessionId);
        if(exec.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(exec, HttpStatus.OK);
    }





    ///////////////////// TALOHA
  /*  @PostMapping("/validerEtapePrepa")
    public ResponseEntity<?> validerEtapePrepa(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("MAINT_CODE_LIGNE") String maintCode,
            @RequestParam("MAINT_ETAPE_LIGNE") String etapeLigne)
            {
        mtnceRepo.validerEtapePrepa(sessionId, maintCode, etapeLigne);
        return ResponseEntity.ok(Collections.singletonMap("success", true));
    }

    @PostMapping("/validerEtapeReal")
    public ResponseEntity<?> validerEtapeReal(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("MAINT_CODE_REAL") String maintCode,
            @RequestParam("MAINT_INTERV_REAL") String intervReal,
            @RequestParam(value = "MAINT_ACTION_REAL") String action,
            @RequestParam(value = "MAINT_EXECUTION") String execution,
            @RequestParam(value = "MAINT_FNR_REAL", required = false) String fnr,
            @RequestParam(value = "MAINT_PRIX_REAL", required = false) Double prix,
            @RequestParam(value = "MAINT_MRAQUE_MARQUE", required = false) String marque,
            @RequestParam(value = "MAINT_DATE_REAL", required = false) String dateReal) {
        mtnceRepo.validerEtapeReal(sessionId, maintCode, intervReal, action, execution,fnr, prix, marque, dateReal);
        return ResponseEntity.ok(Collections.singletonMap("success", true));
    }
   */


    @PostMapping(value = "/validerEtapePrepa",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> validerEtapePrepa(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("MAINT_CODE_LIGNE") String maintCode,
            @RequestParam("MAINT_ETAPE_LIGNE") String etapeLigne,
            @RequestParam("MAINT_ETAPE_REEL" ) String datePrepa,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws IOException {

        byte[] contenu = file != null && !file.isEmpty()
                ? file.getBytes()
                : null;
        maintenanceService.validerEtapePrepa(sessionId,maintCode,etapeLigne,datePrepa,contenu);

        return ResponseEntity.ok(
                Collections.singletonMap("success", true)
        );
    }


    @PostMapping(value = "/validerEtapeReal",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> validerEtapeReal(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("MAINT_CODE_REAL") String maintCode,
            @RequestParam("MAINT_INTERV_REAL") String intervReal,
            @RequestParam(value = "MAINT_ACTION_REAL", required = false) String action,
            @RequestParam(value = "MAINT_EXECUTION", required = false) String execution,
            @RequestParam(value = "MAINT_FNR_REAL", required = false) String fnr,
            @RequestParam(value = "MAINT_PRIX_REAL", required = false) Double prix,
            @RequestParam(value = "MAINT_MRAQUE_MARQUE", required = false) String marque,
            @RequestParam(value = "MAINT_REFERENCE_PIECE", required = false) String reference,
            @RequestParam(value = "MAINT_COMM_REAL" ,required = false)String commentaire,
            @RequestParam(value = "MAINT_DATE_REAL") String dateReal,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws IOException {

        byte[] contenu = file != null && !file.isEmpty()
                ? file.getBytes()
                : null;

        maintenanceService.validerEtapeReal(sessionId,maintCode,intervReal,action,execution,fnr,prix,marque,dateReal,contenu,reference,commentaire);

        return ResponseEntity.ok(
                Collections.singletonMap("success", true)
        );
    }



    @GetMapping("/getEtapePrepaPJ")
    public ResponseEntity<String> getEtapePrepaPJ(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("MAINT_CODE_LIGNE") String maintCode,
            @RequestParam("MAINT_ETAPE_LIGNE") String etapeLigne
    ) {
        byte[] fichier = maintenanceService.getEtapePrepaPJ(
                sessionId, maintCode, etapeLigne
        );
        if (fichier == null || fichier.length == 0) {
            return ResponseEntity.notFound().build();
        }
        String base64 = Base64.getEncoder().encodeToString(fichier);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(base64);
    }


    @GetMapping("/getEtapeRealPJ")
    public ResponseEntity<String> getEtapeRealPJ(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("MAINT_CODE_REAL") String maintCode,
            @RequestParam("MAINT_INTERV_REAL") String intervReal
    ) {
        byte[] fichier = maintenanceService.getEtapeRealPJ(
                sessionId, maintCode, intervReal
        );
        if (fichier == null || fichier.length == 0) {
            return ResponseEntity.notFound().build();
        }
        String base64 = Base64.getEncoder().encodeToString(fichier);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(base64);
    }


    @GetMapping ("/getRef")
    public ResponseEntity<List<Enumerat>> getReference (@RequestHeader ("Authorization") String sessionId){
        List<Enumerat> exec = mtnceRepo.getReferencePiece(sessionId);
        if(exec.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(exec, HttpStatus.OK);
    }

    @GetMapping ("/getParametreRhtra")
    public ResponseEntity<List<Etape>> getEtapesGlob (@RequestHeader ("Authorization") String sessionId){
        List<Etape> exec = mtnceRepo.getEtapesGlobales(sessionId);
        if(exec.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(exec, HttpStatus.OK);
    }

    @GetMapping("/getRealisation")
        public ResponseEntity<List<Enumerat>> getRealisationList(@RequestHeader("Authorization") String sessionId ,@RequestParam("MAINT_CLASSIFICATION") String classif ){
        List<Enumerat> real = mtnceRepo.getRealisation(sessionId,classif);
        if(real.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(real, HttpStatus.OK);

    }


    @GetMapping("/getDeadline")
    public ResponseEntity<List<DeadLine>> getDeadlineTechnique ( @RequestHeader("Authorization") String sessionId , @RequestParam("MAINT_CODE") String maintCode){
        List<DeadLine> temps = mtnceRepo.getDateButoir(sessionId,maintCode);
        if (temps.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(temps, HttpStatus.OK);
    }

    @GetMapping("/getMaxTechnique")
    public ResponseEntity<LocalDate> getDateFinInterv (@RequestHeader("Authorization") String sessionId , @RequestParam("MAINT_CODE") String maintCode){
        LocalDate IntervMax = mtnceRepo.getDateFinale(sessionId,maintCode);
        if (IntervMax == null){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(IntervMax, HttpStatus.OK);
    }



    @GetMapping("/voitureMaint")
    public ResponseEntity<List<Maintenance>> getVoitureMaintenance(@RequestHeader("Authorization") String sessionId , @RequestParam("VOIT_NUM") String VoitImmatrcl){
        List<Maintenance> maintVoiture = mtnceRepo.getMtVT(sessionId,VoitImmatrcl);
        if (maintVoiture.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(maintVoiture,HttpStatus.OK);
    }


    @PostMapping("/updaTypeMaint")
    public ResponseEntity<Void> editEtapeMaint(@RequestHeader("Authorization") String sessionId ,@RequestParam("valeur") String ENUM_VALEUR , @RequestParam("PAYLOAD") String payload){
        mtnceRepo.editMaintEnum(sessionId,ENUM_VALEUR,payload);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/updatePJ")
    public ResponseEntity<Void>editPJ(@RequestHeader("Authorization") String sessionId ){
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/DeleteDate")
    public ResponseEntity<Void> SupprimerDate(@RequestHeader("Authorization") String sessionId , @RequestParam("MAINT_CODE_LIGNE") String maintCode , @RequestParam("MAINT_ETAPE_LIGNE") String etapeLigne){
        mtnceRepo.DeleteDate(sessionId, maintCode,etapeLigne);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/DeleteDateREAL")
    public ResponseEntity<Void> SupprimerDateREAL(@RequestHeader("Authorization") String sessionId , @RequestParam("MAINT_CODE_REAL") String maintCode , @RequestParam("MAINT_INTERV_REAL") String etapeLigne){
        mtnceRepo.DeleteDateREAL(sessionId, maintCode,etapeLigne);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/afficheCalendar")
    public ResponseEntity<List<Calendrier>> getCalendrier(@RequestHeader("Authorization") String sessionId ) {
        List<Calendrier> cal = mtnceRepo.affichageCalendrier(sessionId);
        if (cal.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(cal,HttpStatus.OK);
    }

    @GetMapping("/getFicheVoitures")
    public ResponseEntity<List<FicheVoiture>> getFicheVoit(@RequestHeader("Authorization") String sessionId){
        List<FicheVoiture> fvoiture = mtnceRepo.getListeVoiture(sessionId);
        if(fvoiture.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(fvoiture,HttpStatus.OK);
    }

    @GetMapping("/catgris")
    public ResponseEntity<List<Categorie>>getCategAction(@RequestHeader("Authorization") String sessionId){
        List<Categorie> gri = mtnceRepo.getCategorieAction(sessionId);
        if (gri.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(gri,HttpStatus.OK);
    }


    @GetMapping("/catAct")
    public ResponseEntity<List<Categorie>>getCategActionPP(@RequestHeader("Authorization") String sessionId ,@RequestParam("ORDRE")Integer ordre){
        List<Categorie> a = mtnceRepo.getCategorieActionPP(sessionId,ordre);
        if (a.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(a,HttpStatus.OK);

    }

    @GetMapping("/actionOrd")
    public ResponseEntity<List<Action>> getActionOrd(@RequestHeader ("Authorization") String sessionId){
        List<Action> aaa  = maintenanceService.getActionOrdonnee(sessionId);
        if (aaa.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(aaa,HttpStatus.OK);
    }


    @GetMapping("/pjCheck")
    public ResponseEntity<Integer> PJTester(@RequestHeader("Authorization")String sesionId , @RequestParam("CODE") String code){
       Integer aona =  mtnceRepo.PJChecker(sesionId,code);
        return new ResponseEntity<>(aona,HttpStatus.OK);
    }

    @PutMapping("/updatePj")
    public ResponseEntity<Void> PjUpdater(@RequestHeader("Authorization")String sessionId,@RequestParam("MAINT_CODE_LIGNE")String maintCode , @RequestParam("MAINT_ETAPE_LIGNE") String etape ,@RequestPart("MAINT_PJ_REAL") byte[] fich){
        mtnceRepo.updatePJ(fich,sessionId,maintCode,etape);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/updatePjReal")
    public ResponseEntity<Void> PjREALUpdater(@RequestHeader("Authorization")String sessionId,@RequestParam("MAINT_CODE_REAL")String maintCode , @RequestParam("MAINT_INTERV_REAL") String real , @RequestPart("MAINT_PJ_REAL")byte[] fich){
        mtnceRepo.updatePJReal(fich,sessionId,maintCode,real);
        return new ResponseEntity<>(HttpStatus.OK);
    }


    @PostMapping(value = "/addFicheVoiture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addFicheVoiture(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("IMMATRICULATION") String immatriculation,
            @RequestParam("MARQUE") String marque,
            @RequestParam("ANNEE") Integer annee,
            @RequestParam("MODELE") String modele,
            @RequestParam(value = "BENEFICIAIRE", required = false, defaultValue = "") String beneficiaire,
            @RequestParam("KM") Integer km,
            @RequestParam(value = "ETAT", required = false, defaultValue = "1") Integer etat,
            @RequestParam(value = "IMAGE", required = false) MultipartFile image) {
        try {
            byte[] imageBytes = (image != null && !image.isEmpty()) ? image.getBytes() : null;
            maintenanceService.addFicheVoiture(
                    sessionId,
                    immatriculation.trim().toUpperCase(),
                    marque.trim().toUpperCase(),
                    annee,
                    modele.trim(),
                    beneficiaire.trim(),
                    km,
                    etat,
                    imageBytes
            );
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Collections.singletonMap("success", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Impossible de lire l'image envoyée.");
        }
    }

    @PutMapping(value = "/updateFicheVoiture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateFicheVoiture(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("IMMATRICULATION") String immatriculation,
            @RequestParam("MARQUE") String marque,
            @RequestParam("ANNEE") Integer annee,
            @RequestParam("MODELE") String modele,
            @RequestParam(value = "BENEFICIAIRE", required = false, defaultValue = "") String beneficiaire,
            @RequestParam("KM") Integer km,
            @RequestParam(value = "ETAT", required = false, defaultValue = "1") Integer etat,
            @RequestParam(value = "IMAGE", required = false) MultipartFile image) {
        try {
            byte[] imageBytes = (image != null && !image.isEmpty()) ? image.getBytes() : null;
            maintenanceService.updateFicheVoiture(
                    sessionId,
                    immatriculation.trim().toUpperCase(),
                    marque.trim().toUpperCase(),
                    annee,
                    modele.trim(),
                    beneficiaire.trim(),
                    km,
                    etat,
                    imageBytes
            );
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Impossible de lire l'image envoyée.");
        }
    }



    @GetMapping("/getVoitureImage")
    public ResponseEntity<String> getVoitureImage(
            @RequestHeader("Authorization") String sessionId,
            @RequestParam("IMMATRICULATION") String immatriculation) {
        String base64 = maintenanceService.getVoitureImage(sessionId, immatriculation.trim().toUpperCase());
        if (base64 == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(base64);
    }


}




