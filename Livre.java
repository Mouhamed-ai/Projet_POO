package model;

public class Livre {
    private int idLivre;
    private String titre, auteur, isbn;
    private int quantiteTotale, quantiteDisponible;

    public Livre(int idLivre, String titre, String auteur, String isbn, int qteT, int qteD) {
        this.idLivre = idLivre;
        this.titre = titre;
        this.auteur = auteur;
        this.isbn = isbn;
        this.quantiteTotale = qteT;
        this.quantiteDisponible = qteD;
    }

    // Getters pour TableView
    public int getIdLivre() { return idLivre; }
    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public String getIsbn() { return isbn; }
    public int getQuantiteTotale() { return quantiteTotale; }
    public int getQuantiteDisponible() { return quantiteDisponible; }

    // Setters
    public void setIdLivre(int id) { this.idLivre = id; }
    public void setTitre(String t) { this.titre = t; }
    public void setAuteur(String a) { this.auteur = a; }
    public void setIsbn(String i) { this.isbn = i; }
    public void setQuantiteTotale(int qteT) { this.quantiteTotale = qteT; }
    public void setQuantiteDisponible(int qteD) { this.quantiteDisponible = qteD; }
}