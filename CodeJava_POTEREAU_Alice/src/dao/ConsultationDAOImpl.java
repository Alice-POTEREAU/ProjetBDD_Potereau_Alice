package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import configuration.DatabaseConnection;
import model.Consultation;

public class ConsultationDAOImpl {

    private Connection connection = DatabaseConnection.getInstance();

    public void create(Consultation c) {
        String sql = "INSERT INTO consultation(date_heure, id_patient, id_medecin) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(c.getDateHeure()));
            stmt.setInt(2, c.getIdPatient());
            stmt.setInt(3, c.getIdMedecin());
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Consultation> findAll() {
        List<Consultation> liste = new ArrayList<>();
        String sql = "SELECT * FROM consultation";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Consultation c = new Consultation();
                c.setIdConsultation(rs.getInt("id_consultation"));
                c.setDateHeure(rs.getTimestamp("date_heure").toLocalDateTime());
                c.setIdPatient(rs.getInt("id_patient"));
                c.setIdMedecin(rs.getInt("id_medecin"));
                liste.add(c);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Consultation findById(int id) {
        String sql = "SELECT * FROM consultation WHERE id_consultation = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Consultation c = new Consultation();
                c.setIdConsultation(rs.getInt("id_consultation"));
                c.setDateHeure(rs.getTimestamp("date_heure").toLocalDateTime());
                c.setIdPatient(rs.getInt("id_patient"));
                c.setIdMedecin(rs.getInt("id_medecin"));
                return c;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void update(Consultation c) {
        String sql = "UPDATE consultation SET date_heure=?, id_patient=?, id_medecin=? WHERE id_consultation=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(c.getDateHeure()));
            stmt.setInt(2, c.getIdPatient());
            stmt.setInt(3, c.getIdMedecin());
            stmt.setInt(4, c.getIdConsultation());
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM consultation WHERE id_consultation=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
