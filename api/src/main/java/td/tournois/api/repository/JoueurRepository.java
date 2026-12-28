package td.tournois.api.repository;
import org.springframework.data.jpa.repository.JpaRepository; import td.tournois.api.model.Joueur;
public interface JoueurRepository extends JpaRepository<Joueur,Long>{}
