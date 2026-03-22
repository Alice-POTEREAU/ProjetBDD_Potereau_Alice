package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import configuration.DatabaseConnection;
import model.Service;

public class ServiceDAOImpl {

    private Connection connection = DatabaseConnection.getInstance();

    // CREATE
    public void create(Service s) {
        String sql = "INSERT INTO service (nom_service, localisation) VALUES (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, s.getNomService());
            ps.setString(2, s.getLocalisation());
            ps.executeUpdate();
            System.out.println("Service ajouté avec succès");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // FIND ALL
    public List<Service> findAll() {
        List<Service> liste = new ArrayList<>();
        String sql = "SELECT * FROM service";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Service s = new Service();
                s.setIdService(rs.getInt("id_service"));
                s.setNomService(rs.getString("nom_service"));
                s.setLocalisation(rs.getString("localisation"));
                liste.add(s);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // FIND BY ID
    public Service findById(int id) {
        String sql = "SELECT * FROM service WHERE id_service = ?";
        Service s = null;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                s = new Service();
                s.setIdService(rs.getInt("id_service"));
                s.setNomService(rs.getString("nom_service"));
                s.setLocalisation(rs.getString("localisation"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return s;
    }

    // UPDATE
    public void update(Service s) {
        String sql = "UPDATE service SET nom_service = ?, localisation = ? WHERE id_service = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, s.getNomService());
            ps.setString(2, s.getLocalisation());
            ps.setInt(3, s.getIdService());

            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Service mis à jour");
            else System.out.println("Service non trouvé");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void delete(int idService) {
        String sql = "DELETE FROM service WHERE id_service = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idService);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Service supprimé");
            else System.out.println("Service non trouvé");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

