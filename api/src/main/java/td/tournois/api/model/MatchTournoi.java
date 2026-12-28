package td.tournois.api.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="match_tournoi")
public class MatchTournoi {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="tournoi_id") private Long tournoiId;
 @Column(name="equipe_1_id",nullable=false) private Long equipe1Id;
 @Column(name="equipe_2_id",nullable=false) private Long equipe2Id;
 @Column(name="date_match",nullable=false) private LocalDateTime dateMatch;
 private String lieu;
 private String statut="PROGRAMME";
 @Column(name="date_creation") private LocalDateTime dateCreation=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public Long getTournoiId(){return tournoiId;} public void setTournoiId(Long t){tournoiId=t;}
 public Long getEquipe1Id(){return equipe1Id;} public void setEquipe1Id(Long e){equipe1Id=e;}
 public Long getEquipe2Id(){return equipe2Id;} public void setEquipe2Id(Long e){equipe2Id=e;}
 public LocalDateTime getDateMatch(){return dateMatch;} public void setDateMatch(LocalDateTime d){dateMatch=d;}
 public String getLieu(){return lieu;} public void setLieu(String l){lieu=l;}
 public String getStatut(){return statut;} public void setStatut(String s){statut=s;}
 public LocalDateTime getDateCreation(){return dateCreation;}
}
