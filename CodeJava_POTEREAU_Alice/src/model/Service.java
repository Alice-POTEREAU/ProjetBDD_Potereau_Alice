package model;

public class Service {

    private int idService;
    private String nomService;
    private String localisation;

    public Service() {}

    // Getters / Setters
    public int getIdService() { 
    	return idService; 
    }
    
    public void setIdService(int idService) { 
    	this.idService = idService; 
    }
    
    public String getNomService() { 
    	return nomService; 
    }
    
    public void setNomService(String nomService) { 
    	this.nomService = nomService; 
    }
    
    public String getLocalisation() { 
    	return localisation; 
    }
    
    public void setLocalisation(String localisation) { 
    	this.localisation = localisation; 
    }
}

