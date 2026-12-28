package td.tournois.api.controller;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import td.tournois.api.model.*; import td.tournois.api.repository.*; import td.tournois.api.service.ClassementService;
import java.util.*;
@RestController @RequestMapping("/api") @CrossOrigin
public class ApiController {
 private final EquipeRepository equipes; private final MatchRepository matchs; private final ScoreRepository scores; private final JoueurRepository joueurs; private final TournoiRepository tournois; private final ClassementService classement;
 public ApiController(EquipeRepository e,MatchRepository m,ScoreRepository s,ClassementService c,JoueurRepository j,TournoiRepository t){equipes=e;matchs=m;scores=s;classement=c;joueurs=j;tournois=t;}
 Map<String,Object> ok(Object data){return Map.of("success",true,"message","Opération effectuée","data",data);}
 Map<String,Object> err(String msg){return Map.of("success",false,"message",msg);}
 @GetMapping("/tournois") public Object listTournois(){return ok(tournois.findAll());}
@GetMapping("/tournois/{id}") public ResponseEntity<?> getTournoi(@PathVariable Long id){
 var opt=tournois.findById(id); if(opt.isEmpty()) return ResponseEntity.status(404).body(err("Tournoi introuvable"));
 return ResponseEntity.ok(ok(opt.get()));}
@PostMapping("/tournois") public ResponseEntity<?> creerTournoi(@RequestBody Tournoi t){
 if(t.getNom()==null||t.getNom().isBlank()) return ResponseEntity.badRequest().body(err("Nom obligatoire"));
 if(t.getDateDebut()!=null&&t.getDateFin()!=null&&t.getDateFin().isBefore(t.getDateDebut())) return ResponseEntity.badRequest().body(err("Date de fin avant date de debut"));
 if(t.getStatut()==null||t.getStatut().isBlank()) t.setStatut("EN_COURS");
 return ResponseEntity.status(201).body(ok(tournois.save(t)));}
@PutMapping("/tournois/{id}") public ResponseEntity<?> modifTournoi(@PathVariable Long id,@RequestBody Tournoi t){
 var opt=tournois.findById(id); if(opt.isEmpty()) return ResponseEntity.status(404).body(err("Tournoi introuvable"));
 var to=opt.get();
 if(t.getNom()!=null&&!t.getNom().isBlank()) to.setNom(t.getNom());
 if(t.getDateDebut()!=null) to.setDateDebut(t.getDateDebut());
 if(t.getDateFin()!=null) to.setDateFin(t.getDateFin());
 if(to.getDateDebut()!=null&&to.getDateFin()!=null&&to.getDateFin().isBefore(to.getDateDebut())) return ResponseEntity.badRequest().body(err("Date de fin avant date de debut"));
 if(t.getStatut()!=null&&!t.getStatut().isBlank()) to.setStatut(t.getStatut());
 return ResponseEntity.ok(ok(tournois.save(to)));}
@DeleteMapping("/tournois/{id}") public Object supprTournoi(@PathVariable Long id){tournois.deleteById(id); return ok("supprime");}
@GetMapping("/equipes") public Object listEquipes(@RequestParam(required=false) Long tournoiId){return ok(tournoiId==null?equipes.findAll():equipes.findByTournoiId(tournoiId));}
@GetMapping("/scores") public Object listScores(){return ok(scores.findAll());}
 @PostMapping("/equipes") public ResponseEntity<?> creerEquipe(@RequestBody Equipe e){
  if(e.getNom()==null||e.getNom().isBlank()) return ResponseEntity.badRequest().body(err("Nom obligatoire"));
  return ResponseEntity.status(201).body(ok(equipes.save(e)));}
 @DeleteMapping("/equipes/{id}") public Object supprEquipe(@PathVariable Long id){equipes.deleteById(id); return ok("supprimée");}
 @GetMapping("/matchs") public Object listMatchs(@RequestParam(required=false) Long tournoiId){return ok(tournoiId==null?matchs.findAll():matchs.findByTournoiId(tournoiId));}
 @PostMapping("/matchs") public ResponseEntity<?> creerMatch(@RequestBody MatchTournoi m){
  if(m.getEquipe1Id()==null||m.getEquipe2Id()==null) return ResponseEntity.badRequest().body(err("Deux équipes obligatoires"));
  if(m.getEquipe1Id().equals(m.getEquipe2Id())) return ResponseEntity.badRequest().body(Map.of("success",false,"message","Données invalides","errors",Map.of("equipe2","Doit être différente de equipe1")));
  if(!equipes.existsById(m.getEquipe1Id())||!equipes.existsById(m.getEquipe2Id())) return ResponseEntity.badRequest().body(err("Équipe inexistante"));
  return ResponseEntity.status(201).body(ok(matchs.save(m)));}
 @DeleteMapping("/matchs/{id}") public Object supprMatch(@PathVariable Long id){matchs.deleteById(id); return ok("supprimé");}
 public record ScoreReq(Integer score1,Integer score2){}
 @PostMapping("/matchs/{id}/score") public ResponseEntity<?> saisirScore(@PathVariable Long id,@RequestBody ScoreReq r){
  if(r.score1()==null||r.score2()==null||r.score1()<0||r.score2()<0) return ResponseEntity.badRequest().body(err("Score négatif interdit"));
  var match=matchs.findById(id); if(match.isEmpty()) return ResponseEntity.status(404).body(err("Match introuvable"));
  Score s=scores.findByMatchId(id).orElse(new Score()); s.setMatchId(id); s.setScore1(r.score1()); s.setScore2(r.score2()); s.setValide(true);
  scores.save(s); var m=match.get(); m.setStatut("TERMINE"); matchs.save(m);
  return ResponseEntity.ok(ok(s));}
 @GetMapping("/classement") public Object classement(@RequestParam(required=false) Long tournoiId){return ok(classement.classement(tournoiId));}
 @GetMapping("/statistiques/equipes") public Object stats(@RequestParam(required=false) Long tournoiId){return ok(classement.classement(tournoiId));}
@GetMapping("/joueurs") public Object listJoueurs(){return ok(joueurs.findAll());}
@PostMapping("/joueurs") public ResponseEntity<?> creerJoueur(@RequestBody Joueur j){
if(j.getNom()==null||j.getNom().isBlank()) return ResponseEntity.badRequest().body(err("Nom obligatoire"));
if(j.getEquipeId()==null||!equipes.existsById(j.getEquipeId())) return ResponseEntity.badRequest().body(err("Equipe inexistante"));
if(j.getButs()==null) j.setButs(0);
return ResponseEntity.status(201).body(ok(joueurs.save(j)));}
@DeleteMapping("/joueurs/{id}") public Object supprJoueur(@PathVariable Long id){joueurs.deleteById(id); return ok("supprime");}
@PostMapping("/joueurs/{id}/but") public ResponseEntity<?> ajouterBut(@PathVariable Long id){
var j=joueurs.findById(id); if(j.isEmpty()) return ResponseEntity.status(404).body(err("Joueur introuvable"));
var joueur=j.get(); joueur.setButs((joueur.getButs()==null?0:joueur.getButs())+1);
return ResponseEntity.ok(ok(joueurs.save(joueur)));}


@PutMapping("/equipes/{id}") public ResponseEntity<?> modifEquipe(@PathVariable Long id,@RequestBody Equipe e){
 var opt=equipes.findById(id); if(opt.isEmpty()) return ResponseEntity.status(404).body(err("Equipe introuvable"));
 var eq=opt.get();
 if(e.getNom()!=null&&!e.getNom().isBlank()) eq.setNom(e.getNom());
 if(e.getVille()!=null) eq.setVille(e.getVille());
 if(e.getTournoiId()!=null) eq.setTournoiId(e.getTournoiId());
 if(e.getActif()!=null) eq.setActif(e.getActif());
 return ResponseEntity.ok(ok(equipes.save(eq)));}
@PutMapping("/matchs/{id}") public ResponseEntity<?> modifMatch(@PathVariable Long id,@RequestBody MatchTournoi m){
 var opt=matchs.findById(id); if(opt.isEmpty()) return ResponseEntity.status(404).body(err("Match introuvable"));
 var ma=opt.get();
 if(m.getEquipe1Id()!=null) ma.setEquipe1Id(m.getEquipe1Id());
 if(m.getEquipe2Id()!=null) ma.setEquipe2Id(m.getEquipe2Id());
 if(ma.getEquipe1Id().equals(ma.getEquipe2Id())) return ResponseEntity.badRequest().body(err("Deux equipes differentes obligatoires"));
 if(m.getDateMatch()!=null) ma.setDateMatch(m.getDateMatch());
 if(m.getLieu()!=null) ma.setLieu(m.getLieu());
 if(m.getStatut()!=null) ma.setStatut(m.getStatut());
 if(m.getTournoiId()!=null) ma.setTournoiId(m.getTournoiId());
 return ResponseEntity.ok(ok(matchs.save(ma)));}
@DeleteMapping("/matchs/{id}/score") public ResponseEntity<?> supprScore(@PathVariable Long id){
 var opt=matchs.findById(id); if(opt.isEmpty()) return ResponseEntity.status(404).body(err("Match introuvable"));
 scores.findByMatchId(id).ifPresent(s->scores.delete(s));
 var ma=opt.get(); ma.setStatut("PROGRAMME"); matchs.save(ma);
 return ResponseEntity.ok(ok("score supprime, match reprogramme"));}
@PutMapping("/joueurs/{id}") public ResponseEntity<?> modifJoueur(@PathVariable Long id,@RequestBody Joueur j){
 var opt=joueurs.findById(id); if(opt.isEmpty()) return ResponseEntity.status(404).body(err("Joueur introuvable"));
 var jo=opt.get();
 if(j.getNom()!=null&&!j.getNom().isBlank()) jo.setNom(j.getNom());
 if(j.getPoste()!=null) jo.setPoste(j.getPoste());
 if(j.getNumero()!=null) jo.setNumero(j.getNumero());
 if(j.getEquipeId()!=null) jo.setEquipeId(j.getEquipeId());
 if(j.getButs()!=null) jo.setButs(j.getButs());
 return ResponseEntity.ok(ok(joueurs.save(jo)));}
}
