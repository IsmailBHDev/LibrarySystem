package LibrarySystem.view;

import LibrarySystem.controller.AffichageController;
import LibrarySystem.model.Emprunt;
import LibrarySystem.model.Exemplaire;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ScannerFrame extends JFrame {

    private final AffichageController controleur;
    private final Emprunt emprunt;
    private final DefaultListModel<String> displayModel = new DefaultListModel<>();

    public ScannerFrame(AffichageController controleur, Emprunt emprunt) {
        this.controleur = controleur;
        this.emprunt = emprunt;
        setTitle("Scanner les documents");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Input section
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JTextField txtRFID = new JTextField();
        JButton btnAdd = new JButton("Ajouter");

        inputPanel.add(new JLabel("Entrer le code RFID (6 chiffres) :"), BorderLayout.NORTH);
        inputPanel.add(txtRFID, BorderLayout.CENTER);
        inputPanel.add(btnAdd, BorderLayout.EAST);

        // List of scanned codes
        JList<String> list = new JList<>(displayModel);
        JScrollPane scrollPane = new JScrollPane(list);

        JButton btnFinish = new JButton("Terminer");

        // Add button action
        btnAdd.addActionListener(e -> {
            String code = txtRFID.getText().trim();

            // Valider le format RFID
            String rfidError = Exemplaire.validerFormatRFID(code);
            if (rfidError != null) {
                JOptionPane.showMessageDialog(this, rfidError, "Format invalide", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Déléguer au contrôleur d'affichage - retourne exemplaire ou null
            Exemplaire ex = controleur.ScannerRFID(code, this, emprunt);

            // Mise à jour de l'affichage - seulement si exemplaire trouvé
            if (ex != null) {
                String info = ex.getRfid() + " – " + ex.getLivre().getTitre();
                displayModel.addElement(info);
            }
            txtRFID.setText("");
        });

        btnFinish.addActionListener(e -> {
            // Finaliser l'emprunt puis naviguer vers le résumé via le contrôleur
            controleur.terminerEmprunt(this, emprunt);
        });

        JButton btnCancel = new JButton("Annuler");
        btnCancel.addActionListener(e -> {
            // Appeler le contrôleur pour annuler la transaction
            controleur.cancellerEmprunt(this);
        });

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottomPanel.add(btnFinish);
        bottomPanel.add(btnCancel);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
}
