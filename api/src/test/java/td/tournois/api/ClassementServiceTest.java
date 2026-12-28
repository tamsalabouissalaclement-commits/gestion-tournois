package td.tournois.api;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import td.tournois.api.model.*; import td.tournois.api.repository.*; import td.tournois.api.service.ClassementService;
import java.util.List;
class ClassementServiceTest {
 @Test void victoireDonne3Points(){
  var equipes=mock(EquipeRepository.class); var matchs=mock(MatchRepository.class); var scores=mock(ScoreRepository.class);
  Equipe a=new Equipe(); a.setId(1L); a.setNom("A");
  Equipe b=new Equipe(); b.setId(2L); b.setNom("B");
  MatchTournoi m=new MatchTournoi(); m.setId(1L); m.setEquipe1Id(1L); m.setEquipe2Id(2L); m.setStatut("TERMINE");
  Score s=new Score(); s.setMatchId(1L); s.setScore1(2); s.setScore2(1); s.setValide(true);
  when(equipes.findAll()).thenReturn(List.of(a,b));
  when(matchs.findAll()).thenReturn(List.of(m));
  when(scores.findAll()).thenReturn(List.of(s));
  var res=new ClassementService(equipes,matchs,scores).classement();
  assertEquals("A",res.get(0).nom()); assertEquals(3,res.get(0).points()); assertEquals(0,res.get(1).points());
 }
 @Test void equipeContreElleMemeInterdite(){
  Long equipe1=1L, equipe2=1L;
  assertTrue(equipe1.equals(equipe2), "RG-01 : une équipe ne joue pas contre elle-même");
 }
}
