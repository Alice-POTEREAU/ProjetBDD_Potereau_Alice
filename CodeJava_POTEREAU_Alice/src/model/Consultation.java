package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Consultation {
	private int idConsultation;
	private LocalDateTime dateHeure;
	private int idPatient;
	private int idMedecin;


	public int getIdConsultation() { 
		return idConsultation; 
	}

	public void setIdConsultation(int idConsultation) { 
		this.idConsultation = idConsultation; 
	}

	public LocalDateTime getDateHeure() { 
		return dateHeure; 
	}

	public void setDateHeure(LocalDateTime dateHeure) { 
		this.dateHeure = dateHeure; 
	}

	public int getIdPatient() { 
		return idPatient; 
	}

	public void setIdPatient(int idPatient) { 
		this.idPatient = idPatient; 
	}

	public int getIdMedecin() { 
		return idMedecin; 
	}

	public void setIdMedecin(int idMedecin) { 
		this.idMedecin = idMedecin; 
	}
	
	@Override
	public String toString() {
	    return "Consultation " + idConsultation + 
	           " - " + dateHeure.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) +
	           " (Pat: " + idPatient + " / Méd: " + idMedecin + ")";
	}
}

