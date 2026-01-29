package LibrarySystem.model;

public class Usager {
    private String compte;
    private String pin;
    private String nom;
    private String prenom;

    public Usager(String compte, String pin) {
        this.compte = compte;
        this.pin = pin;
        this.nom = "";
        this.prenom = "";
    }

    public Usager(String compte, String pin, String nom, String prenom) {
        this.compte = compte;
        this.pin = pin;
        this.nom = nom;
        this.prenom = prenom;
    }

    public String getCompte() { return compte; }
    public String getPin() { return pin; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }

    // Valide le format du compte (ne peut pas être vide)
    public Boolean validerCompte() {
        if (compte.length() < 3) {
            return false;
        }
        return true; // Valide
    }

    // Valide le format du PIN (ne peut pas être vide, au minimum 4 chiffres)
    public Boolean validerPin() {
        if (pin.length() < 4 || !pin.matches("\\d{4}")) { //si moins de 4 chiffres ou non numérique
            return false;
        }
        return true;
    }

    // Valide les identifiants complets.
    public String validerIdentifiants() {
         if (validerCompte() || validerPin() ) {
             return null;
         }
         return "Le compte ou le NIP est invalide.";
    }

}
