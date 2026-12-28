package td.tournois.api.model;
import jakarta.persistence.*;
@Entity @Table(name="joueurs")
public class Joueur{
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
@Column(nullable=false) private String nom;
private String poste; private Integer numero; private Long equipeId;
private Integer buts=0;
public Joueur(){}
public Long getId(){return id;} public void setId(Long id){this.id=id;}
public String getNom(){return nom;} public void setNom(String nom){this.nom=nom;}
public String getPoste(){return poste;} public void setPoste(String poste){this.poste=poste;}
public Integer getNumero(){return numero;} public void setNumero(Integer numero){this.numero=numero;}
public Long getEquipeId(){return equipeId;} public void setEquipeId(Long equipeId){this.equipeId=equipeId;}
public Integer getButs(){return buts;} public void setButs(Integer buts){this.buts=buts;}
}
