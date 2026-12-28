package td.tournois.api.repository;
import org.springframework.data.jpa.repository.JpaRepository; import td.tournois.api.model.Score; import java.util.Optional;
public interface ScoreRepository extends JpaRepository<Score,Long>{ Optional<Score> findByMatchId(Long matchId); }
