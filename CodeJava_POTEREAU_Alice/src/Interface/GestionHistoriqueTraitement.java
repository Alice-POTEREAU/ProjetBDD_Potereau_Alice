package Interface;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import configuration.DatabaseConnection;

public class GestionHistoriqueTraitement extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    Color couleur1 = Color.decode("#1f4b4b");
    Color couleur3 = Color.decode("#d9e3e0");

    public GestionHistoriqueTraitement() {
        setTitle("Historique des Traitements");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleur3);

        JLabel titre = new JLabel("Historique des Traitements", JLabel.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setForeground(couleur1);
        panel.add(titre, BorderLayout.NORTH);

        // Tableau
        String[] colonnes = {"ID Historique", "ID Traitement", "Consultation", "Description", "Dose", "Coût", "Action", "Date Action"};
        model = new DefaultTableModel(colonnes, 0);
        table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Bouton retour
        JButton btnRetour = new JButton("Retour");
        btnRetour.addActionListener(e -> dispose());
        JPanel panelBouton = new JPanel();
        panelBouton.add(btnRetour);
        panel.add(panelBouton, BorderLayout.SOUTH);

        add(panel);

        // Charger l'historique
        rechargerTable();

        setVisible(true);
    }

    private void rechargerTable() {
        model.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getInstance();

            String sql = "SELECT * FROM v_historique_traitements";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet t = stmt.executeQuery();


            while (t.next()) {
            	model.addRow(new Object[]{
            		    t.getInt("id_historique"),
            		    t.getInt("id_traitement"),
            		    t.getInt("id_consultation"),
            		    t.getString("description"),
            		    t.getString("dose"),
            		    t.getDouble("cout"),
            		    t.getString("action"),
            		    t.getTimestamp("date_action")
            		});

            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement de l'historique : " + ex.getMessage());
        }
    }
}
