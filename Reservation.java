package model;
import java.time.LocalDate;

public class Reservation {
    private int idReservation;
    private int idUtilisateur;
    private int idLivre;
    private LocalDate dateReservation;
    private String statut;
    
    // Champs pour l'affichage facile dans le tableau
    private String nomUtilisateur; 
    private String titreLivre;

    public Reservation(int idRes, int idUser, int idLivre, LocalDate date, String statut, String nomU, String titreL) {
        this.idReservation = idRes;
        this.idUtilisateur = idUser;
        this.idLivre = idLivre;
        this.dateReservation = date;
        this.statut = statut;
        this.nomUtilisateur = nomU;
        this.titreLivre = titreL;
    }

    // Getters pour JavaFX
    public int getIdReservation() { return idReservation; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public String getTitreLivre() { return titreLivre; }
    public LocalDate getDateReservation() { return dateReservation; }
    public String getStatut() { return statut; }
}