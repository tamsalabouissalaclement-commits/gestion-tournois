package td.tournois.api.service;
import org.springframework.stereotype.Service;
import td.tournois.api.model.*; import td.tournois.api.repository.*;
import java.util.*; import java.util.stream.*;
@Service
public class ClassementService {
 private final EquipeRepository equipes; private final MatchRepository matchs; private final ScoreRepository scores;
 public ClassementService(EquipeRepository e,MatchRepository m,ScoreRepository s){equipes=e;matchs=m;scores=s;}
 public record Ligne(Long equipeId,String nom,int joues,int victoires,int nuls,int defaites,int butsPour,int butsContre,int difference,int points){}
 public List<Ligne> classement(){return classement(null);}
 public List<Ligne> classement(Long tournoiId){
  Map<Long,Score> scoreParMatch=scores.findAll().stream().filter(s->Boolean.TRUE.equals(s.getValide())).collect(Collectors.toMap(Score::getMatchId,s->s));
  List<MatchTournoi> termines=(tournoiId==null?matchs.findAll():matchs.findByTournoiId(tournoiId)).stream().filter(m->"TERMINE".equals(m.getStatut())&&scoreParMatch.containsKey(m.getId())).toList();
  return (tournoiId==null?equipes.findAll():equipes.findByTournoiId(tournoiId)).stream().map(eq->{
   var mes=termines.stream().filter(m->m.getEquipe1Id().equals(eq.getId())||m.getEquipe2Id().equals(eq.getId())).toList();
   int v=0,n=0,d=0,bp=0,bc=0;
   for(var m:mes){var s=scoreParMatch.get(m.getId()); boolean dom=m.getEquipe1Id().equals(eq.getId()); int pour=dom?s.getScore1():s.getScore2(); int contre=dom?s.getScore2():s.getScore1(); bp+=pour; bc+=contre; if(pour>contre)v++; else if(pour==contre)n++; else d++;}
   return new Ligne(eq.getId(),eq.getNom(),mes.size(),v,n,d,bp,bc,bp-bc,v*3+n);
  }).sorted(Comparator.comparingInt(Ligne::points).reversed().thenComparing(Comparator.comparingInt(Ligne::difference).reversed())).toList();
 }
}
