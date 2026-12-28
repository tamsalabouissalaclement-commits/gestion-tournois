package td.tournois.api.model;
import jakarta.persistence.*; import java.time.*;
@Entity @Table(name="tournoi")
public class Tournoi {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=150) private String nom;
 @Column(name="date_debut") private LocalDate dateDebut;
 @Column(name="date_fin") private LocalDate dateFin;
 @Column(length=30) private String statut="EN_COURS";
 @Column(name="date_creation") private LocalDateTime dateCreation=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getNom(){return nom;} public void setNom(String n){nom=n;}
 public LocalDate getDateDebut(){return dateDebut;} public void setDateDebut(LocalDate d){dateDebut=d;}
 public LocalDate getDateFin(){return dateFin;} public void setDateFin(LocalDate d){dateFin=d;}
 public String getStatut(){return statut;} public void setStatut(String s){statut=s;}
 public LocalDateTime getDateCreation(){return dateCreation;}
}
