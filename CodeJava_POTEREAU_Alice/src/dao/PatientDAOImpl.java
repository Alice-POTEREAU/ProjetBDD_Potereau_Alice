package dao;

import configuration.DatabaseConnection;
import model.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


 //Implémentation du pattern DAO pour l'entité Patient.
 //Utilise JDBC avec PreparedStatement (protection contre injections SQL).
 //Connexion singleton via DatabaseConnection.
 //Gestion des exceptions avec try-with-resources (fermeture auto des ressources).

public class PatientDAOImpl {

	private Connection connection;

	public PatientDAOImpl() {
		this.connection = DatabaseConnection.getInstance(); // Singleton 
	}

	//Récupère tous les patients de la table patient
    //return Liste complète des patients 
	public List<Patient> findAll() {
		List<Patient> patients = new ArrayList<>();
		String sql = "SELECT * FROM patient";

		try (Statement stmt = connection.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				Patient p = new Patient();
				p.setIdPatient(rs.getInt("id_patient"));
				p.setNomComplet(rs.getString("nom_complet"));
				p.setNumDossier(rs.getString("num_dossier"));
				p.setAdresse(rs.getString("adresse"));
				p.setTelephone(rs.getString("telephone"));
				p.setDateNaissance(
						rs.getDate("date_naissance").toLocalDate()
						);
				patients.add(p);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return patients;
	}

	//Recherche un patient par son ID clé primaire
	//utilise PreparedStatement pour sécurité et performance
	//le paramètre est l'identifiant du patient
	//return null si il n'a pas retrouvé
	public Patient findById(int id) {
		String sql = "SELECT * FROM patient WHERE id_patient = ?"; // Tri par ID pour cohérence
		Patient p = null;

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setInt(1, id);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				p = new Patient();
				p.setIdPatient(rs.getInt("id_patient"));
				p.setNomComplet(rs.getString("nom_complet"));
				p.setNumDossier(rs.getString("num_dossier"));
				p.setAdresse(rs.getString("adresse"));
				p.setTelephone(rs.getString("telephone"));
				p.setDateNaissance(rs.getDate("date_naissance").toLocalDate());
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return p;
	}

	//Crée un nouveau patient dans la base
	//Utilise PreparedStatement + try-with-resources
	// paramètre p objet Patient 
	public void create(Patient p) {
		String sql = """
				INSERT INTO patient
				(nom_complet, num_dossier, adresse, telephone, date_naissance)
				VALUES (?, ?, ?, ?, ?)
				""";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, p.getNomComplet());
			ps.setString(2, p.getNumDossier());
			ps.setString(3, p.getAdresse());
			ps.setString(4, p.getTelephone());
			ps.setDate(5, Date.valueOf(p.getDateNaissance()));

			ps.executeUpdate();
			System.out.println("Patient ajouté avec succès");

			int rows = ps.executeUpdate();
			System.out.println("Lignes insérées : " + rows);

		} catch (SQLException e) {
			e.printStackTrace();
		}   
	}

	//Supprime un patient par son ID.
	//Retourne un feedback console
	public void delete(int idPatient) {
		String sql =  "DELETE FROM patient WHERE id_patient = ?";

		try (PreparedStatement ps = connection.prepareStatement(sql)){
			ps.setInt(1, idPatient);
			int rows = ps.executeUpdate();

			if (rows > 0) {
				System.out.println("Patient supprimé avec succès (id=" + idPatient + ")");
			} else {
				System.out.println("Aucun patient trouvé avec cet id (" + idPatient + ")");
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	//Met à jour tous les champs d'un patient existant
    //gère erreur UNIQUE sur num_dossier (code SQL 23505).
    // paramètre p : patient
	public void update(Patient p) { //On met à jour tous les champs de l’objet Patient.
	    String sql = """
	        UPDATE patient
	        SET nom_complet = ?, 
	            num_dossier = ?, 
	            adresse = ?, 
	            telephone = ?, 
	            date_naissance = ?
	        WHERE id_patient = ?
	        """;

	    try (PreparedStatement ps = connection.prepareStatement(sql)) {
	        ps.setString(1, p.getNomComplet());
	        ps.setString(2, p.getNumDossier());
	        ps.setString(3, p.getAdresse());
	        ps.setString(4, p.getTelephone());
	        ps.setDate(5, Date.valueOf(p.getDateNaissance()));
	        ps.setInt(6, p.getIdPatient());

	        int rows = ps.executeUpdate();
	        if (rows > 0) {
	            System.out.println("Patient mis à jour avec succès (id=" + p.getIdPatient() + ")");
	        } else {
	            System.out.println("Aucun patient trouvé avec cet id (" + p.getIdPatient() + ")");
	        }

	    } catch (SQLException e) {
	        if ("23505".equals(e.getSQLState())) {
	            System.out.println("Erreur : numéro de dossier déjà existant");
	        } else {
	            e.printStackTrace();
	        }
	    }
	}



}
