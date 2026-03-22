package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import configuration.DatabaseConnection;
import model.Traitement;

public class TraitementDAOImpl {

    private Connection connection = DatabaseConnection.getInstance();

    // CREATE
    public void create(Traitement t) {
        String sql = "INSERT INTO traitement (description, dose, cout, id_consultation) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, t.getDescription());
            stmt.setString(2, t.getDose());
            stmt.setDouble(3, t.getCout());
            stmt.setInt(4, t.getIdConsultation());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // FIND ALL
    public List<Traitement> findAll() {
        List<Traitement> liste = new ArrayList<>();
        String sql = "SELECT * FROM traitement";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Traitement t = new Traitement();
                t.setIdTraitement(rs.getInt("id_traitement"));
                t.setDescription(rs.getString("description"));
                t.setDose(rs.getString("dose"));
                t.setCout(rs.getDouble("cout"));
                t.setIdConsultation(rs.getInt("id_consultation"));
                liste.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // FIND BY ID
    public Traitement findById(int id) {
        String sql = "SELECT * FROM traitement WHERE id_traitement = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Traitement t = new Traitement();
                t.setIdTraitement(rs.getInt("id_traitement"));
                t.setDescription(rs.getString("description"));
                t.setDose(rs.getString("dose"));
                t.setCout(rs.getDouble("cout"));
                t.setIdConsultation(rs.getInt("id_consultation"));
                return t;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // UPDATE
    public void update(Traitement t) {
        String sql = "UPDATE traitement SET description = ?, dose = ?, cout = ?, id_consultation = ? WHERE id_traitement = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, t.getDescription());
            stmt.setString(2, t.getDose());
            stmt.setDouble(3, t.getCout());
            stmt.setInt(4, t.getIdConsultation());
            stmt.setInt(5, t.getIdTraitement());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void delete(int id) {
        String sql = "DELETE FROM traitement WHERE id_traitement = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
