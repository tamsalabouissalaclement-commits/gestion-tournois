package td.tournois.api.repository;
import org.springframework.data.jpa.repository.JpaRepository; import td.tournois.api.model.Tournoi;
public interface TournoiRepository extends JpaRepository<Tournoi,Long>{}
