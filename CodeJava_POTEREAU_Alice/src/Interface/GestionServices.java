package Interface;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ServiceDAOImpl;
import model.Medecin;
import model.Patient;
import model.Service;

public class GestionServices extends JFrame {

	private ServiceDAOImpl serviceDAO = new ServiceDAOImpl();
	private JTable table;
	private DefaultTableModel model;

	Color couleur1 = Color.decode("#1f4b4b");
	Color couleur2 = Color.decode("#74a192");
	Color couleur3 = Color.decode("#d9e3e0");

	public GestionServices() {
		setTitle("Gestion des Services");
		setSize(700, 400);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		// Panel principal
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(couleur3);

		JLabel titre = new JLabel("Services", JLabel.CENTER);
		titre.setFont(new Font("Arial", Font.BOLD, 20));
		titre.setForeground(couleur1);
		panel.add(titre, BorderLayout.NORTH);

		//Panel de recherche
		JPanel panelRecherche = new JPanel();
		panelRecherche.setLayout(new FlowLayout());
		
		JLabel labelId = new JLabel("ID Service :");
		JTextField textId = new JTextField(10);
		JButton btnRechercher = new JButton("Rechercher");

		panelRecherche.add(labelId);
		panelRecherche.add(textId);
		panelRecherche.add(btnRechercher);

		panel.add(panelRecherche, BorderLayout.NORTH);

		btnRechercher.addActionListener(e -> {
			String saisie = textId.getText().trim();
			if (saisie.isEmpty()) {
				rechargerTable();
				return;
			}
			try {
				int id = Integer.parseInt(saisie);
				Service s = serviceDAO.findById(id);
				model.setRowCount(0);
				if (s != null) {
					model.addRow(new Object[]{
							s.getIdService(),
							s.getNomService(),
							s.getLocalisation()
					});
				} else {
					JOptionPane.showMessageDialog(this, "Aucun service trouvé avec cet ID");
				}
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Merci d’entrer un ID valide (nombre)");
			}
		});

		// Tableau
		String[] colonnes = {"ID", "Nom", "Localisation"};
		model = new DefaultTableModel(colonnes, 0);
		table = new JTable(model);
		//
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

		// Remplir le tableau
		rechargerTable();

		btnAjouter.addActionListener(e -> ajouterService());
		btnModifier.addActionListener(e -> modifierService());
		btnSupprimer.addActionListener(e -> supprimerService());
		btnRetour.addActionListener(e -> {
			dispose();            // ferme la fenêtre actuelle
			new GestionHop();     // rouvre l’accueil
		});

		setVisible(true);
	}

	private void rechargerTable() {
		model.setRowCount(0); // vider le tableau
		List<Service> services = serviceDAO.findAll();
		for (Service service : services) {
			model.addRow(new Object[]{
					service.getIdService(),
					service.getNomService(),
					service.getLocalisation()
			});
		}
	}

	private void ajouterService() {
		JTextField nom = new JTextField();
		JTextField loc = new JTextField();

		Object[] message = {
				"Nom du service :", nom,
				"Localisation :", loc
		};

		int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Service", JOptionPane.OK_CANCEL_OPTION);
		if (option == JOptionPane.OK_OPTION) {
			Service serv = new Service();
			serv.setNomService(nom.getText());
			serv.setLocalisation(loc.getText());
			serviceDAO.create(serv);
			rechargerTable();
		}
	}

	private void modifierService() {
		int select = table.getSelectedRow();
		if (select >= 0) {
			int id = (int) table.getValueAt(select, 0);
			Service service = serviceDAO.findById(id);
			if (service != null) {
				JTextField nom = new JTextField(service.getNomService());
				JTextField localisation  = new JTextField(service.getLocalisation());

				Object[] message = {
						"Nom service:", nom,
						"Numéro dossier:", localisation ,
				};

				int option = JOptionPane.showConfirmDialog(this, message, "Modifier Service", JOptionPane.OK_CANCEL_OPTION);
				if (option == JOptionPane.OK_OPTION) {
					try {
						service.setNomService(nom.getText());
						service.setLocalisation(localisation.getText());
						serviceDAO.update(service);
						rechargerTable();
					} catch (Exception ex) {
						JOptionPane.showMessageDialog(this, "Erreur lors de la modification: " + ex.getMessage());
					}
				}
			}
		} else {
			JOptionPane.showMessageDialog(this, "Sélectionnez un service à modifier");
		}
	}

	private void supprimerService() {
		int row = table.getSelectedRow();
		if (row >= 0) {
			int id = (int) table.getValueAt(row, 0);
			int message = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce service ?", "Supprimer Service", JOptionPane.YES_NO_OPTION);
			if (message == JOptionPane.YES_OPTION) {
				serviceDAO.delete(id);
				rechargerTable();
			}
		} else {
			JOptionPane.showMessageDialog(this, "Sélectionnez un service");
		}
	}
}

