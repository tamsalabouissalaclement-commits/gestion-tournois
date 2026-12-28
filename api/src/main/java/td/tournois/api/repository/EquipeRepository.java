package td.tournois.api.repository;
import org.springframework.data.jpa.repository.JpaRepository; import td.tournois.api.model.Equipe;
import java.util.List;
public interface EquipeRepository extends JpaRepository<Equipe,Long>{ List<Equipe> findByTournoiId(Long tournoiId); }
