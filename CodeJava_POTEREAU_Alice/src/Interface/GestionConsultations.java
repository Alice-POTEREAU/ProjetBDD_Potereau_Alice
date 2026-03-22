package Interface;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.ConsultationDAOImpl;
import dao.PatientDAOImpl;
import dao.MedecinDAOImpl;
import model.Consultation;
import model.Patient;
import model.Medecin;

public class GestionConsultations extends JFrame {

    private ConsultationDAOImpl consultationDAO = new ConsultationDAOImpl();
    private PatientDAOImpl patientDAO = new PatientDAOImpl();
    private MedecinDAOImpl medecinDAO = new MedecinDAOImpl();

    private JTable table;
    private DefaultTableModel model;

    Color couleur1 = Color.decode("#1f4b4b");
    Color couleur2 = Color.decode("#74a192");
    Color couleur3 = Color.decode("#d9e3e0");

    public GestionConsultations() {
        setTitle("Gestion des Consultations");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleur3);

        JLabel titre = new JLabel("Consultations", JLabel.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setForeground(couleur1);
        panel.add(titre, BorderLayout.NORTH);

        // Tableau
        String[] colonnes = {"ID", "Patient", "Médecin", "Date/Heure"};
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

        panelBoutons.add(btnAjouter);
        panelBoutons.add(btnModifier);
        panelBoutons.add(btnSupprimer);
        panelBoutons.add(btnRetour);
        panel.add(panelBoutons, BorderLayout.SOUTH);

        add(panel);

        rechargerTable();

        btnAjouter.addActionListener(e -> ajouterConsultation());
        btnModifier.addActionListener(e -> modifierConsultation());
        btnSupprimer.addActionListener(e -> supprimerConsultation());
        btnRetour.addActionListener(e -> {
            dispose();
            new GestionHop();
        });

        setVisible(true);
    }

    private void rechargerTable() {
        model.setRowCount(0);
        List<Consultation> liste = consultationDAO.findAll();
        for (Consultation c : liste) {
            Patient p = patientDAO.findById(c.getIdPatient());
            Medecin m = medecinDAO.findById(c.getIdMedecin());
            model.addRow(new Object[]{
                c.getIdConsultation(),
                p != null ? p.getNomComplet() : "Inconnu",
                m != null ? m.getNomComplet() : "Inconnu",
                c.getDateHeure().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            });
        }
    }

    private void ajouterConsultation() {
        JComboBox<Patient> comboPatient = new JComboBox<>();
        for (Patient p : patientDAO.findAll()) comboPatient.addItem(p);

        JComboBox<Medecin> comboMedecin = new JComboBox<>();
        for (Medecin m : medecinDAO.findAll()) comboMedecin.addItem(m);

        JTextField dateHeure = new JTextField("2026-01-06 09:30");

        Object[] message = {
            "Patient :", comboPatient,
            "Médecin :", comboMedecin,
            "Date/Heure (YYYY-MM-DD HH:MM) :", dateHeure
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Consultation", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Consultation c = new Consultation();
                c.setIdPatient(((Patient) comboPatient.getSelectedItem()).getIdPatient());
                c.setIdMedecin(((Medecin) comboMedecin.getSelectedItem()).getIdMedecin());
                c.setDateHeure(LocalDateTime.parse(dateHeure.getText() + ":00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                consultationDAO.create(c);
                rechargerTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            }
        }
    }

    private void modifierConsultation() {
        int selected = table.getSelectedRow();
        if (selected >= 0) {
            int id = (int) table.getValueAt(selected, 0);
            Consultation c = consultationDAO.findById(id);
            if (c != null) {
                JComboBox<Patient> comboPatient = new JComboBox<>();
                for (Patient p : patientDAO.findAll()) {
                    comboPatient.addItem(p);
                    if (p.getIdPatient() == c.getIdPatient()) comboPatient.setSelectedItem(p);
                }

                JComboBox<Medecin> comboMedecin = new JComboBox<>();
                for (Medecin m : medecinDAO.findAll()) {
                    comboMedecin.addItem(m);
                    if (m.getIdMedecin() == c.getIdMedecin()) comboMedecin.setSelectedItem(m);
                }

                JTextField dateHeure = new JTextField(c.getDateHeure().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

                Object[] message = {
                    "Patient :", comboPatient,
                    "Médecin :", comboMedecin,
                    "Date/Heure (année-mois-date heure:minutes) :", dateHeure
                };

                int option = JOptionPane.showConfirmDialog(this, message, "Modifier Consultation", JOptionPane.OK_CANCEL_OPTION);
                if (option == JOptionPane.OK_OPTION) {
                    try {
                        c.setIdPatient(((Patient) comboPatient.getSelectedItem()).getIdPatient());
                        c.setIdMedecin(((Medecin) comboMedecin.getSelectedItem()).getIdMedecin());
                        c.setDateHeure(LocalDateTime.parse(dateHeure.getText() + ":00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        consultationDAO.update(c);
                        rechargerTable();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Sélectionnez une consultation");
        }
    }

    private void supprimerConsultation() {
        int selected = table.getSelectedRow();
        if (selected >= 0) {
            int id = (int) table.getValueAt(selected, 0);
            int conf = JOptionPane.showConfirmDialog(this, "Supprimer cette consultation ?", "Supprimer", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                consultationDAO.delete(id);
                rechargerTable();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Sélectionnez une consultation");
        }
    }
}
