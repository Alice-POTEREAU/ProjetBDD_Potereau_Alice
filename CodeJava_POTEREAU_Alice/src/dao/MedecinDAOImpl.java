package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import configuration.DatabaseConnection;
import model.Medecin;

public class MedecinDAOImpl {

    private Connection connection = DatabaseConnection.getInstance();

    // CREATE
    public void create(Medecin m) {
        String sql = """
            INSERT INTO medecin (nom_complet, specialite, email, id_service)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, m.getNomComplet());
            ps.setString(2, m.getSpecialite());
            ps.setString(3, m.getEmail());
            ps.setInt(4, m.getIdService());
            ps.executeUpdate();
            System.out.println("Médecin ajouté avec succès");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // FIND ALL
    public List<Medecin> findAll() {
        List<Medecin> liste = new ArrayList<>();
        String sql = "SELECT * FROM medecin";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Medecin m = new Medecin();
                m.setIdMedecin(rs.getInt("id_medecin"));
                m.setNomComplet(rs.getString("nom_complet"));
                m.setSpecialite(rs.getString("specialite"));
                m.setEmail(rs.getString("email"));
                m.setIdService(rs.getInt("id_service"));
                liste.add(m);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // FIND BY ID
    public Medecin findById(int id) {
        String sql = "SELECT * FROM medecin WHERE id_medecin = ?";
        Medecin m = null;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                m = new Medecin();
                m.setIdMedecin(rs.getInt("id_medecin"));
                m.setNomComplet(rs.getString("nom_complet"));
                m.setSpecialite(rs.getString("specialite"));
                m.setEmail(rs.getString("email"));
                m.setIdService(rs.getInt("id_service"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return m;
    }

    // UPDATE
    public void update(Medecin m) {
        String sql = """
            UPDATE medecin
            SET nom_complet = ?, specialite = ?, email = ?, id_service = ?
            WHERE id_medecin = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, m.getNomComplet());
            ps.setString(2, m.getSpecialite());
            ps.setString(3, m.getEmail());
            ps.setInt(4, m.getIdService());
            ps.setInt(5, m.getIdMedecin());

            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Médecin mis à jour");
            else System.out.println("Médecin non trouvé");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void delete(int idMedecin) {
        String sql = "DELETE FROM medecin WHERE id_medecin = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idMedecin);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Médecin supprimé");
            else System.out.println("Médecin non trouvé");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
