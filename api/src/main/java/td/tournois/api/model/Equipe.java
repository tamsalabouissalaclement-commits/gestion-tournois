package td.tournois.api.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="equipe")
public class Equipe {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String nom;
 private String ville;
 @Column(name="tournoi_id") private Long tournoiId;
 private Boolean actif=true;
 @Column(name="date_creation") private LocalDateTime dateCreation=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getNom(){return nom;} public void setNom(String n){nom=n;}
 public String getVille(){return ville;} public void setVille(String v){ville=v;}
 public Long getTournoiId(){return tournoiId;} public void setTournoiId(Long t){tournoiId=t;}
 public Boolean getActif(){return actif;} public void setActif(Boolean a){actif=a;}
 public LocalDateTime getDateCreation(){return dateCreation;}
}
