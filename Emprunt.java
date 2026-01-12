package model;
import java.time.LocalDate;

public class Emprunt {
    private int id_emprunt, id_utilisateur, id_livre;
    private LocalDate date_emprunt, date_retour_prevue, date_retour_effective;
    private double penalite;
    private String nomUtilisateur, titreLivre;

    // --- GETTERS (Obligatoires pour l'affichage) ---
    public int getId_emprunt() { return id_emprunt; }
    public int getId_utilisateur() { return id_utilisateur; }
    public int getId_livre() { return id_livre; }
    public LocalDate getDate_emprunt() { return date_emprunt; }
    public LocalDate getDate_retour_prevue() { return date_retour_prevue; }
    public LocalDate getDate_retour_effective() { return date_retour_effective; }
    public double getPenalite() { return penalite; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public String getTitreLivre() { return titreLivre; }

    // --- SETTERS (Utilisés par le DAO pour remplir l'objet) ---
    public void setId_emprunt(int id) { this.id_emprunt = id; }
    public void setId_utilisateur(int id) { this.id_utilisateur = id; }
    public void setId_livre(int id) { this.id_livre = id; }
    public void setDate_emprunt(LocalDate date) { this.date_emprunt = date; }
    public void setDate_retour_prevue(LocalDate date) { this.date_retour_prevue = date; }
    public void setDate_retour_effective(LocalDate date) { this.date_retour_effective = date; }
    public void setPenalite(double penalite) { this.penalite = penalite; }
    public void setNomUtilisateur(String nom) { this.nomUtilisateur = nom; }
    public void setTitreLivre(String titre) { this.titreLivre = titre; }
}