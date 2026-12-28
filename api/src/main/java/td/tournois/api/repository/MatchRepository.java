package td.tournois.api.repository;
import org.springframework.data.jpa.repository.JpaRepository; import td.tournois.api.model.MatchTournoi;
import java.util.List;
public interface MatchRepository extends JpaRepository<MatchTournoi,Long>{ List<MatchTournoi> findByTournoiId(Long tournoiId); }
