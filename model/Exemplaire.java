package LibrarySystem.model;

public class Exemplaire {
    private String rfid;
    private Livre livre;
    private Boolean enEmprunt;
    private Boolean antivolActif;

    public Exemplaire(String rfid, Livre livre, Boolean enEmprunt, Boolean antivolActif) {
        this.rfid = rfid;
        this.livre = livre;
        this.enEmprunt = enEmprunt;
        this.antivolActif = antivolActif;
    }

    public String getRfid() {
        return this.rfid;
    }
    public Livre getLivre() {
        return this.livre;
    }
    public Boolean getEnEmprunt(){return this.enEmprunt;}
    public Boolean getAntivolActif(){return this.antivolActif;}

    // Valide le format du RFID (doit contenir 6 chiffres)
    public static String validerFormatRFID(String rfid) {
        if (rfid.trim().isEmpty()) {
            return "Le code RFID ne peut pas être vide.";
        }
        if (!rfid.matches("\\d{6}")) {
            return "Le code RFID doit contenir exactement 6 chiffres.";
        }
        return null; // Pas d'erreur
    }


    // Vérifie si l'exemplaire est disponible pour l'emprunt
    public boolean estDisponible() {
        return !enEmprunt && antivolActif;
    }
}

