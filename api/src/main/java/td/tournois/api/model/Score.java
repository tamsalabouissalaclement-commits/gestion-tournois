package td.tournois.api.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="score")
public class Score {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="match_id",nullable=false,unique=true) private Long matchId;
 @Column(name="score_1",nullable=false) private Integer score1;
 @Column(name="score_2",nullable=false) private Integer score2;
 private Boolean valide=true;
 @Column(name="date_creation") private LocalDateTime dateCreation=LocalDateTime.now();
 @Column(name="date_modification") private LocalDateTime dateModification=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public Long getMatchId(){return matchId;} public void setMatchId(Long m){matchId=m;}
 public Integer getScore1(){return score1;} public void setScore1(Integer s){score1=s;}
 public Integer getScore2(){return score2;} public void setScore2(Integer s){score2=s;}
 public Boolean getValide(){return valide;} public void setValide(Boolean v){valide=v;}
 public LocalDateTime getDateCreation(){return dateCreation;}
 public LocalDateTime getDateModification(){return dateModification;} public void setDateModification(LocalDateTime d){dateModification=d;}
}
