package Interface;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GestionHop extends JFrame {

	Color couleur1 = Color.decode("#1f4b4b"); //foncé
	Color couleur2 = Color.decode("#74a192"); //moyen
	Color couleur3 = Color.decode("#d9e3e0"); //clair 
	Color couleur5 = Color.decode("#f8f6f4"); 
	
    public GestionHop() {
        setTitle("Gestion de l'Hôpital");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

        // Panel principal
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout());
        panelPrincipal.setBackground(couleur3);
        
        // Titre       
        JLabel titre = new JLabel("Gestion de l'Hôpital", JLabel.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        titre.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        titre.setForeground(couleur1);
   
        //Sous titre
        JLabel sousTitre = new JLabel("Outil d'accès aux différentes gestions de l'hôpital", JLabel.CENTER);
        sousTitre.setFont(new Font("Arial", Font.PLAIN, 16));
        sousTitre.setForeground(couleur1);
        sousTitre.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
  
        //Panel pour les titres 
        JPanel panelTitre = new JPanel(new BorderLayout());
        panelTitre.setBackground(couleur3);
        panelTitre.add(titre, BorderLayout.NORTH);
        panelTitre.add(sousTitre, BorderLayout.SOUTH);

        panelPrincipal.add(panelTitre, BorderLayout.NORTH);


        // Panel pour les boutons
        JPanel panelBoutons = new JPanel();
        panelBoutons.setLayout(new GridLayout(2, 3, 20, 20)); 

        panelBoutons.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        panelBoutons.setBackground(couleur2);

        
        JButton btnPatients = new JButton("Patients");
        JButton btnMedecins = new JButton("Médecins");
        JButton btnServices = new JButton("Services");
        JButton btnConsultations = new JButton("Consultations");
        JButton btnTraitements = new JButton("Traitements");
        
        // Style des boutons
        Font fontBtn = new Font("Arial", Font.BOLD, 14);
        Color couleurBtn = couleur3; // bleu
        Color texteBtn = couleur1;

        JButton[] boutons = {btnPatients, btnMedecins, btnServices, btnConsultations, btnTraitements};
        for (JButton b : boutons) {
            b.setFont(fontBtn);
            b.setBackground(couleurBtn);
            b.setForeground(texteBtn);
            b.setFocusPainted(false);
        }

        // Actions des boutons
        btnPatients.addActionListener(e -> new GestionPatients());
        btnMedecins.addActionListener(e -> new GestionMedecins());
        btnServices.addActionListener(e -> new GestionServices());
        btnConsultations.addActionListener(e -> new GestionConsultations());
        btnTraitements.addActionListener(e -> new GestionTraitements());

        panelBoutons.add(btnPatients);
        panelBoutons.add(btnMedecins);
        panelBoutons.add(btnServices);
        panelBoutons.add(btnConsultations);
        panelBoutons.add(btnTraitements);

        panelPrincipal.add(panelBoutons, BorderLayout.CENTER);

        add(panelPrincipal);
        setVisible(true);
    }

}

