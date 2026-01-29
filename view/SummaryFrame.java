package LibrarySystem.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

import LibrarySystem.controller.AffichageController;
import LibrarySystem.model.Emprunt;
import LibrarySystem.model.Exemplaire;

public class SummaryFrame extends JFrame {

    public SummaryFrame(Emprunt emprunt, AffichageController controleur) {
        setTitle("Résumé des emprunts");
        setSize(550, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        //Initialisation du tableau d'affichage des exemplaires empruntés
        String[] columns = {"RFID", "Titre", "Auteur", "date de retour"};
        String[][] rows = new String[emprunt.getExemplaires().size()][6];

        int i = 0;
        for (Exemplaire ex : emprunt.getExemplaires()) {
            rows[i][0] = ex.getRfid();
            rows[i][1] = ex.getLivre().getTitre();
            rows[i][2] = ex.getLivre().getAuteur();
            rows[i][3] = String.valueOf(emprunt.getDateRetour());
      
            i++;
        }

        JTable table = new JTable(rows, columns);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(10, 10, 0, 10));

        // Ajouter les informations utilisateur
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        topPanel.add(new JLabel("Usager: " + emprunt.getUsager().getNom() + ", " + emprunt.getUsager().getPrenom()));
        

        JButton btnReceipt = new JButton("Terminer");
        btnReceipt.addActionListener(e -> {
            controleur.showAccueil();
            this.dispose();
        });
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottomPanel.add(btnReceipt);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

}
