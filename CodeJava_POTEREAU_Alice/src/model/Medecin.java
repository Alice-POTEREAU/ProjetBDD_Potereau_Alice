package model;

public class Medecin {

	private int idMedecin;
	private String nomComplet;
	private String specialite;
	private String email;
	private int idService; // clé étrangère

	public Medecin() {}

	// Getters et Setters
	public int getIdMedecin() { 
		return idMedecin; 
	}
	
	public void setIdMedecin(int idMedecin) { 
		this.idMedecin = idMedecin; 
		}
	
	public String getNomComplet() { 
		return nomComplet; 
	}
	
	
	public void setNomComplet(String nomComplet) { 
		this.nomComplet = nomComplet; 
		}
	
	public String getSpecialite() { 
		return specialite; 
		}
	
	public void setSpecialite(String specialite) { 
		this.specialite = specialite; 
	}
	
	public String getEmail() { 
		return email; 
	}
	
	public void setEmail(String email) { 
		this.email = email; 
	}
	
	public int getIdService() { 
		return idService; 
	}
	
	public void setIdService(int idService) { 
		this.idService = idService; 
	}
	
	@Override
	public String toString() {
	    return nomComplet + " - " + specialite;
	}
}

