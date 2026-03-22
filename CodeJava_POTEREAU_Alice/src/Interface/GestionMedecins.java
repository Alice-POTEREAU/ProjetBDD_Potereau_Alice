package Interface;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.MedecinDAOImpl;
import dao.ServiceDAOImpl;
import model.Medecin;
import model.Patient;
import model.Service;

public class GestionMedecins extends JFrame {

	private MedecinDAOImpl medecinDAO = new MedecinDAOImpl();
	private ServiceDAOImpl serviceDAO = new ServiceDAOImpl();

	private JTable table;
	private DefaultTableModel model;

	Color couleur1 = Color.decode("#1f4b4b");
	Color couleur2 = Color.decode("#74a192");
	Color couleur3 = Color.decode("#d9e3e0");

	public GestionMedecins() {
		setTitle("Gestion des Médecins");
		setSize(700, 400);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(couleur3);

		JLabel titre = new JLabel("Médecins", JLabel.CENTER);
		titre.setFont(new Font("Arial", Font.BOLD, 20));
		titre.setForeground(couleur1);
		panel.add(titre, BorderLayout.NORTH);
		
		//Panel de recherche
        JPanel panelRecherche = new JPanel();
        panelRecherche.setLayout(new FlowLayout());
        //panelRecherche.setBackground(couleur3);

        JLabel labelId = new JLabel("ID Medecin :");
        JTextField textId = new JTextField(10); 
        JButton btnRechercher = new JButton("Rechercher");

        panelRecherche.add(labelId);
        panelRecherche.add(textId);
        panelRecherche.add(btnRechercher);

        add(panelRecherche, BorderLayout.NORTH); // en haut de la fenêtre
        btnRechercher.addActionListener(e -> {
            String saisie = textId.getText().trim();
            if (saisie.isEmpty()) {
                rechargerTable();
                return;
            }
            try {
                int id = Integer.parseInt(saisie);
                Medecin m = medecinDAO.findById(id);
                model.setRowCount(0);
                if (m != null) {
                    model.addRow(new Object[]{
                        m.getIdMedecin(),
                        m.getNomComplet(),
                        m.getSpecialite(),
                        m.getEmail(),
                        m.getIdService()
                    });
                } else {
                    JOptionPane.showMessageDialog(this, "Aucun médecin trouvé avec cet ID");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Merci d’entrer un ID valide (nombre)");
            }
        });

        
        
        //Tableau
		String[] colonnes = {"ID", "Nom", "Spécialité", "Email", "Service"};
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

		btnAjouter.addActionListener(e -> ajouterMedecin());
		btnModifier.addActionListener(e -> modifierMedecin());
		btnSupprimer.addActionListener(e -> supprimerMedecin());
		btnRetour.addActionListener(e -> {
			dispose();            // ferme la fenêtre actuelle
		    new GestionHop();     // rouvre l’accueil
		});

		setVisible(true);
	}

	private void rechargerTable() {
		model.setRowCount(0);
		List<Medecin> medecins = medecinDAO.findAll();
		for (Medecin med : medecins) {
			model.addRow(new Object[]{
					med.getIdMedecin(),
					med.getNomComplet(),
					med.getSpecialite(),
					med.getEmail(),
					med.getIdService()
			});
		}
	}

	private void ajouterMedecin() {
		JTextField nom = new JTextField();
		JTextField spec = new JTextField();
		JTextField email = new JTextField();

		//ici qu'est-ce
		JComboBox<Service> comboService = new JComboBox<>();
		for (Service s : serviceDAO.findAll()) {
			comboService.addItem(s);
		}

		Object[] message = {
				"Nom complet :", nom,
				"Spécialité :", spec,
				"Email :", email,
				"Service :", comboService
		};

		int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Médecin", JOptionPane.OK_CANCEL_OPTION);
		if (option == JOptionPane.OK_OPTION) {
			try {
				Service ser = (Service) comboService.getSelectedItem();
				Medecin med = new Medecin();
				med.setNomComplet(nom.getText());
				med.setSpecialite(spec.getText());
				med.setEmail(email.getText());
				med.setIdService(ser.getIdService());
				medecinDAO.create(med);
				rechargerTable();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout du médecin: " + ex.getMessage());
			}
		}
	}

	private void modifierMedecin() {
		int select = table.getSelectedRow();

		if (select >= 0) {
			int id = (int) table.getValueAt(select, 0);
			Medecin medecin = medecinDAO.findById(id);

			if (medecin != null) {
				JTextField nom = new JTextField(medecin.getNomComplet());
				JTextField specialite = new JTextField(medecin.getSpecialite());
				JTextField email = new JTextField(medecin.getEmail());
				
				//a quoi ca sert et pq comboService
				JComboBox<Service> comboService = new JComboBox<>();
	            for (Service s : serviceDAO.findAll()) {
	                comboService.addItem(s);
	                if (s.getIdService() == medecin.getIdService()) {
	                    comboService.setSelectedItem(s);
	                }
	            }

				Object[] donneesEntree = {
						"Nom complet :", nom,
		                "Spécialité :", specialite,
		                "Email :", email,
		                "Service :", comboService
				};

				int option = JOptionPane.showConfirmDialog(this, donneesEntree, "Modifier Service", JOptionPane.OK_CANCEL_OPTION);
				if (option == JOptionPane.OK_OPTION) {
					try {
						Service s = (Service) comboService.getSelectedItem();
						medecin.setNomComplet(nom.getText());
						medecin.setSpecialite(specialite.getText());
						medecin.setEmail(email.getText());
						medecin.setIdService(s.getIdService());
	                    medecinDAO.update(medecin);
	                    rechargerTable();
					} catch (Exception ex) {
						JOptionPane.showMessageDialog(this, "Erreur lors de la modification: " + ex.getMessage());
					}
				}
			}
		} else {
			JOptionPane.showMessageDialog(this, "Sélectionnez un médecin à modifier");
		}
	}

	private void supprimerMedecin() {
		int select = table.getSelectedRow();
		if (select >= 0) {
			int id = (int) table.getValueAt(select, 0);
			int message = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce patient ?", "Supprimer Patient", JOptionPane.YES_NO_OPTION);
			if (message == JOptionPane.YES_OPTION) {
				medecinDAO.delete(id);
				rechargerTable();
			}
		} else {
			JOptionPane.showMessageDialog(this, "Sélectionnez un médecin");
		}
	}
	//main ? 
}

