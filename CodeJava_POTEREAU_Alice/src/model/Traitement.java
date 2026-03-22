package model;

public class Traitement {

    private int idTraitement;
    private String description;
    private String dose;
    private double cout;
    private int idConsultation; // lien avec consultation

    // Constructeurs
    public Traitement() {}

    public Traitement(int idTraitement, String description, String dose, double cout, int idConsultation) {
        this.idTraitement = idTraitement;
        this.description = description;
        this.dose = dose;
        this.cout = cout;
        this.idConsultation = idConsultation;
    }

    // Getters et Setters
    public int getIdTraitement() {
        return idTraitement;
    }

    public void setIdTraitement(int idTraitement) {
        this.idTraitement = idTraitement;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDose() {
        return dose;
    }

    public void setDose(String dose) {
        this.dose = dose;
    }

    public double getCout() {
        return cout;
    }

    public void setCout(double cout) {
        this.cout = cout;
    }

    public int getIdConsultation() {
        return idConsultation;
    }

    public void setIdConsultation(int idConsultation) {
        this.idConsultation = idConsultation;
    }

    @Override
    public String toString() {
        return description + " (" + dose + ") - " + cout + " €";
    }
}
