package Interface;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ConsultationDAOImpl;
import dao.TraitementDAOImpl;
import model.Consultation;
import model.Traitement;

public class GestionTraitements extends JFrame {

    private TraitementDAOImpl traitementDAO = new TraitementDAOImpl();
    private ConsultationDAOImpl consultationDAO = new ConsultationDAOImpl();

    private JTable table;
    private DefaultTableModel model;

    Color couleur1 = Color.decode("#1f4b4b");
    Color couleur2 = Color.decode("#74a192");
    Color couleur3 = Color.decode("#d9e3e0");

    public GestionTraitements() {
        setTitle("Gestion des Traitements");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleur3);

        JLabel titre = new JLabel("Traitements", JLabel.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setForeground(couleur1);
        panel.add(titre, BorderLayout.NORTH);

        // Tableau
        String[] colonnes = {"ID", "Consultation", "Description","Dose", "Coût (€)"};
        model = new DefaultTableModel(colonnes, 0);
        table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel boutons
        JPanel panelBoutons = new JPanel();
        panelBoutons.setBackground(couleur2);

        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnRetour = new JButton("Retour à l'accueil");
        JButton btnHistorique = new JButton("Historique des traitements");

        panelBoutons.add(btnAjouter);
        panelBoutons.add(btnModifier);
        panelBoutons.add(btnSupprimer);
        panelBoutons.add(btnHistorique);
        panelBoutons.add(btnRetour);
        
        panel.add(panelBoutons, BorderLayout.SOUTH);

        add(panel);

        rechargerTable();

        btnAjouter.addActionListener(e -> ajouterTraitement());
        btnModifier.addActionListener(e -> modifierTraitement());
        btnSupprimer.addActionListener(e -> supprimerTraitement());
        btnHistorique.addActionListener(e -> new GestionHistoriqueTraitement());
        btnRetour.addActionListener(e ->  new GestionHop());
        

        setVisible(true);
    }

    private void rechargerTable() {
        model.setRowCount(0);
        List<Traitement> liste = traitementDAO.findAll();
        for (Traitement t : liste) {
            Consultation c = consultationDAO.findById(t.getIdConsultation());
            model.addRow(new Object[]{
                t.getIdTraitement(),
                c != null ? "ID " + c.getIdConsultation() : "Inconnue",
                t.getDescription(),
                t.getDose(),     
                t.getCout()
            });
        }
    }

    private void ajouterTraitement() {
        JComboBox<Consultation> comboConsult = new JComboBox<>();
        for (Consultation c : consultationDAO.findAll()) comboConsult.addItem(c);

        JTextField desc = new JTextField();
        JTextField doseField = new JTextField();
        JTextField coutField = new JTextField(); 
        
        Object[] message = {
            "Consultation :", comboConsult,
            "Description :", desc,
            "Dose :", doseField,
            "Coût (€) :", coutField
            
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Traitement", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Traitement t = new Traitement();
                t.setIdConsultation(((Consultation) comboConsult.getSelectedItem()).getIdConsultation());
                t.setDescription(desc.getText());
                t.setDose(doseField.getText());
                double cout = Double.parseDouble(coutField.getText());
                if (cout <= 0) {  
                    JOptionPane.showMessageDialog(this, "Le coût doit être supérieur à 0"); 
                    return; 
                }
                t.setCout(cout); 
                
                traitementDAO.create(t);
                rechargerTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            }
        }
    }

    private void modifierTraitement() {
        int selected = table.getSelectedRow();
        if (selected >= 0) {
            int id = (int) table.getValueAt(selected, 0);
            Traitement t = traitementDAO.findById(id);
            if (t != null) {
                JComboBox<Consultation> comboConsult = new JComboBox<>();
                for (Consultation c : consultationDAO.findAll()) {
                    comboConsult.addItem(c);
                    if (c.getIdConsultation() == t.getIdConsultation()) comboConsult.setSelectedItem(c);
                }

                JTextField desc = new JTextField(t.getDescription());
                JTextField doseField = new JTextField();
                JTextField coutField = new JTextField(); 
                
                Object[] message = {
                    "Consultation :", comboConsult,
                    "Description :", desc,
                    "Dose :", doseField,
                    "Coût (€) :", coutField
                    
                };

                int option = JOptionPane.showConfirmDialog(this, message, "Modifier Traitement", JOptionPane.OK_CANCEL_OPTION);
                if (option == JOptionPane.OK_OPTION) {
                    try {
                        t.setIdConsultation(((Consultation) comboConsult.getSelectedItem()).getIdConsultation());
                        t.setDescription(desc.getText());
                        t.setDose(doseField.getText());
                        double cout = Double.parseDouble(coutField.getText());
                        if (cout <= 0) { 
                            JOptionPane.showMessageDialog(this, "Le coût doit être supérieur à 0");
                            return;
                        }
                        t.setCout(cout); 
                        traitementDAO.update(t);
                        rechargerTable();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Sélectionnez un traitement");
        }
    }

    private void supprimerTraitement() {
        int selected = table.getSelectedRow();
        if (selected >= 0) {
            int id = (int) table.getValueAt(selected, 0);
            int conf = JOptionPane.showConfirmDialog(this, "Supprimer ce traitement ? Ce traitement sera enregister dans l'historique des traitements. ", "Supprimer", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                traitementDAO.delete(id);
                rechargerTable();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Sélectionnez un traitement");
        }
    }
    

}

