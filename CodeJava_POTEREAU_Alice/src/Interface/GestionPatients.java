package Interface;

import java.awt.*;
import java.awt.event.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.PatientDAOImpl;
import model.Patient;


 //Fenêtre de gestion des patients (CRUD + recherche par ID).
 //Interface graphique avec Swing, couleurs cohérentes avec le projet.

public class GestionPatients extends JFrame {

	private PatientDAOImpl patientDAO = new PatientDAOImpl();
	private JTable table;
	private DefaultTableModel model;

	Color couleur1 = Color.decode("#1f4b4b");
	Color couleur2 = Color.decode("#74a192");
	Color couleur3 = Color.decode("#d9e3e0");

	public GestionPatients() {
		
		// Configuration de la fenêtre principale
		setTitle("Gestion des Patients");
		setSize(700, 400);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // ferme uniquement cette fenêtre

		// Panel principal avec BorderLayout
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(couleur3);

		//Titre
		JLabel titre = new JLabel("Patients", JLabel.CENTER);
		titre.setFont(new Font("Arial", Font.BOLD, 20));
		titre.setForeground(couleur1);
		panel.add(titre, BorderLayout.NORTH);

		// Panel de recherche par ID
		JPanel panelRecherche = new JPanel();
		panelRecherche.setLayout(new FlowLayout());

		JLabel labelId = new JLabel("ID patient :");
		JTextField textId = new JTextField(10); 
		JButton btnRechercher = new JButton("Rechercher");

		panelRecherche.add(labelId);
		panelRecherche.add(textId);
		panelRecherche.add(btnRechercher);
		add(panelRecherche, BorderLayout.NORTH);
		
		// Action de recherche : filtre le tableau ou réinitialise
		btnRechercher.addActionListener(e -> {
		    String saisie = textId.getText().trim();
		    if (saisie.isEmpty()) {
		        rechargerTable(); // Réinitialisation complète du tableau
		        return;
		    }
		    try {
		        int id = Integer.parseInt(saisie);
		        Patient p = patientDAO.findById(id); // Méthode DAO existante
		        model.setRowCount(0); // Nettoyage avant affichage filtré
		        if (p != null) {
		            model.addRow(new Object[]{
		                p.getIdPatient(),
		                p.getNomComplet(),
		                p.getNumDossier(),
		                p.getAdresse(),
		                p.getTelephone(),
		                p.getDateNaissance()
		            });
		        } else {
		            JOptionPane.showMessageDialog(this, "Aucun patient trouvé avec cet ID");
		        }
		    } catch (NumberFormatException ex) {
		        JOptionPane.showMessageDialog(this, "Merci d’entrer un ID valide (nombre)");
		    }
		});

		// Configuration du tableau (JTable + DefaultTableModel)
		String[] colonnes = {"ID", "Nom", "Num Dossier", "Adresse", "Téléphone", "Date Naissance"};
		model = new DefaultTableModel(colonnes, 0);
		table = new JTable(model);
		panel.add(new JScrollPane(table), BorderLayout.CENTER);

		// Panel Barre de boutons (FlowLayout implicite)
		JPanel panelBoutons = new JPanel();
		panelBoutons.setBackground(Color.decode("#74a192"));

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

		// Remplissage initial du tableau
		rechargerTable();

		// Actions boutons
		btnAjouter.addActionListener(e -> ajouterPatient());
		btnModifier.addActionListener(e -> modifierPatient());
		btnSupprimer.addActionListener(e -> supprimerPatient());
		btnRetour.addActionListener(e -> {
			dispose();            // ferme la fenêtre actuelle
			new GestionHop(); // Retour à la fenêtre d'accueil
		});


		setVisible(true);
	}

	//méthode rechargerTable : Recharge complètement le tableau avec tous les patients
	private void rechargerTable() {
		model.setRowCount(0); // vider le tableau
		List<Patient> liste = patientDAO.findAll();
		for (Patient patient : liste) {
			model.addRow(new Object[]{
					patient.getIdPatient(),
					patient.getNomComplet(),
					patient.getNumDossier(),
					patient.getAdresse(),
					patient.getTelephone(),
					patient.getDateNaissance()
			});
		}
	}

	// méthode ajouterPatient : Ajoute un nouveau patient dans le tableau 
	private void ajouterPatient() {
		JTextField nom = new JTextField();
		JTextField numDoss = new JTextField();
		JTextField adresse = new JTextField();
		JTextField tel = new JTextField();
		JTextField date = new JTextField();

		Object[] message = {
				"Nom complet:", nom,
				"Numéro dossier:", numDoss,
				"Adresse:", adresse,
				"Téléphone:", tel,
				"Date naissance (année-mois-date):", date
		};

		int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Patient", JOptionPane.OK_CANCEL_OPTION);
		if (option == JOptionPane.OK_OPTION) {
			try {
				Patient patient = new Patient();
				patient.setNomComplet(nom.getText());
				patient.setNumDossier(numDoss.getText());
				patient.setAdresse(adresse.getText());
				patient.setTelephone(tel.getText());
				patient.setDateNaissance(LocalDate.parse(date.getText()));
				patientDAO.create(patient);
				rechargerTable();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout du patient: " + ex.getMessage());
			}
		}
	}
	
	// méthode modifierPatient : modification  d'un patient sélectionné puis mise à jour
	private void modifierPatient() {
		int selected = table.getSelectedRow();
		if (selected >= 0) {
			int id = (int) table.getValueAt(selected, 0);
			Patient p = patientDAO.findById(id);
			if (p != null) {
				JTextField nom = new JTextField(p.getNomComplet());
				JTextField numDoss = new JTextField(p.getNumDossier());
				JTextField adresse = new JTextField(p.getAdresse());
				JTextField tel = new JTextField(p.getTelephone());
				JTextField date = new JTextField(p.getDateNaissance().toString());

				Object[] message = {
						"Nom complet:", nom,
						"Numéro dossier:", numDoss,
						"Adresse:", adresse,
						"Téléphone:", tel,
						"Date naissance (année-mois-date):", date
				};

				int option = JOptionPane.showConfirmDialog(this, message, "Modifier Patient", JOptionPane.OK_CANCEL_OPTION);
				if (option == JOptionPane.OK_OPTION) {
					try {
						p.setNomComplet(nom.getText());
						p.setNumDossier(numDoss.getText());
						p.setAdresse(adresse.getText());
						p.setTelephone(tel.getText());
						p.setDateNaissance(LocalDate.parse(date.getText()));
						patientDAO.update(p);
						rechargerTable();
					} catch (Exception ex) {
						JOptionPane.showMessageDialog(this, "Erreur lors de la modification: " + ex.getMessage());
					}
				}
			}
		} else { //getSelectedRow() renvoie -1 si rien n’est sélectionné
			JOptionPane.showMessageDialog(this, "Sélectionnez un patient à modifier");
		}
	}

	// méthode : supprimerPatient : Suppression d'un patient après confirmation
	private void supprimerPatient() {
		int select = table.getSelectedRow();
		if (select >= 0) {
			int id = (int) table.getValueAt(select, 0);
			int message = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce patient ?", "Supprimer Patient", JOptionPane.YES_NO_OPTION);
			if (message == JOptionPane.YES_OPTION) {
				patientDAO.delete(id);
				rechargerTable();
			}
		} else {
			JOptionPane.showMessageDialog(this, "Sélectionnez un patient à supprimer");
		}
	}


}
