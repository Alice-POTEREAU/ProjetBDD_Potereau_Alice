package model;

import java.time.LocalDate;

 //Classe POJO représentant un patient dans la base de données.
 //Cette classe est utilisée pour mapper les enregistrements de la table "patient".
 //Elle est identique en structure à Medecin (getters/setters + toString).


public class Patient {

    private int idPatient;
    private String nomComplet;
    private String numDossier;
    private String adresse;
    private String telephone;
    private LocalDate dateNaissance;

    // Constructeur vide 
    public Patient() {
    }


    // Getters et Setters
    public int getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(int idPatient) {
        this.idPatient = idPatient;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getNumDossier() {
        return numDossier;
    }

    public void setNumDossier(String numDossier) {
        this.numDossier = numDossier;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }
    

     //Utilisation de toString() pour un affichage lisible dans les JComboBox.
     //Exemple : Alice Potereau (Dossier DOSS001)
    @Override
    public String toString() {
        return nomComplet + " (Dossier " + numDossier + ")";
    }
}
