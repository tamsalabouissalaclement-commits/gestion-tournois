package td.tournois.mobile;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;
public class MainActivity extends Activity {
    static final String API = "http://192.168.1.64:8080/api";
    TextView txt;
    EditText nom, ville, lieu, date, score1, score2, recherche, nomJoueur, posteJoueur, numeroJoueur, nomTournoi, dateDebutTo, dateFinTo;
    Spinner sp1, sp2, spMatch, spDelEq, spEqJoueur, spJoueur, spTournoi, spTournoiActif, spStatutTo;
    int tournoiActifId = 0;
    String q(){ return tournoiActifId>0 ? "?tournoiId="+tournoiActifId : ""; }
    List<Integer> joueurIds = new ArrayList<>();
    List<Integer> tournoiIds = new ArrayList<>();
    List<Integer> matchIds = new ArrayList<>();
    List<Integer> ids = new ArrayList<>();
    List<String> nomsEq = new ArrayList<>();
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll = new ScrollView(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(36,36,36,36); l.setBackgroundColor(0xFFF2F4F7);
        TextView titre = new TextView(this);
        titre.setText("⚽ Gestion des Tournois"); titre.setTextSize(27);
titre.setTextColor(Color.WHITE); titre.setTypeface(null, Typeface.BOLD);
titre.setGravity(Gravity.CENTER); titre.setPadding(0,44,0,44);
titre.setBackground(fond(0xFF002654, 36));
        Button bEq = new Button(this); bEq.setText("Equipes"); styleButton(bEq, 0xFF002654);
        Button bMa = new Button(this); bMa.setText("Matchs"); styleButton(bMa, 0xFFFECB00);
        Button bCl = new Button(this); bCl.setText("Classement"); styleButton(bCl, 0xFFC60C30);
        Button bJo = new Button(this); bJo.setText("Joueurs"); styleButton(bJo, 0xFF0B6E4F);
        Button bPartage = new Button(this); bPartage.setText("Partager le classement"); styleButton(bPartage, 0xFF128C7E);
        Button bTo = new Button(this); bTo.setText("Tournois"); styleButton(bTo, 0xFF6A1B9A);
        spTournoiActif = new Spinner(this);
        spTournoiActif.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> par, View v, int pos, long id){
                if (pos < tournoiIds.size() && tournoiIds.get(pos) != tournoiActifId){
                    tournoiActifId = tournoiIds.get(pos);
                    txt.setText("Tournoi actif : " + par.getItemAtPosition(pos));
                    remplirListes(); remplirMatchs(); remplirJoueurs();
                }
            }
            public void onNothingSelected(AdapterView<?> par){}
        });
        nomTournoi = new EditText(this); nomTournoi.setHint("Nom du tournoi");
        dateDebutTo = new EditText(this); dateDebutTo.setHint("Date debut (2026-12-28)");
        dateFinTo = new EditText(this); dateFinTo.setHint("Date fin (2027-01-05)");
        spStatutTo = new Spinner(this);
        spStatutTo.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"EN_COURS","A_VENIR","TERMINE"}));
        spTournoi = new Spinner(this);
        Button bAddTo = new Button(this); bAddTo.setText("Creer le tournoi"); styleButton(bAddTo, 0xFF6A1B9A);
        Button bModTo = new Button(this); bModTo.setText("Modifier le tournoi selectionne (nom/dates/statut)"); styleButton(bModTo, 0xFF6A1B9A);
        Button bDelTo = new Button(this); bDelTo.setText("Supprimer le tournoi selectionne"); styleButton(bDelTo, 0xFF7A0C1E);
        nom = new EditText(this); nom.setHint("Nom de l'equipe");
        recherche = new EditText(this); recherche.setHint("Rechercher une equipe");
        ville = new EditText(this); ville.setHint("Ville");
        Button bAdd = new Button(this); bAdd.setText("Ajouter l'equipe"); styleButton(bAdd, 0xFF002654);
        Button bDelEq = new Button(this); bDelEq.setText("Supprimer l'equipe selectionnee"); styleButton(bDelEq, 0xFF7A0C1E);
        Button bModEq = new Button(this); bModEq.setText("Modifier l'equipe selectionnee (nom/ville ci-dessus)"); styleButton(bModEq, 0xFF002654);
        TextView t2 = new TextView(this);
        t2.setText("Nouveau match"); t2.setTextSize(20); styleSection(t2);
        sp1 = new Spinner(this); sp2 = new Spinner(this);
        spDelEq = new Spinner(this);
        lieu = new EditText(this); lieu.setHint("Lieu du match");
        date = new EditText(this); date.setText("2026-12-29T16:00:00");
        date.setFocusable(false); date.setOnClickListener(v -> choisirDate());
        Button bMatch = new Button(this); bMatch.setText("Creer le match"); styleButton(bMatch, 0xFF1B7A43);
        Button bCal = new Button(this); bCal.setText("Generer le calendrier (aller simple)"); styleButton(bCal, 0xFF002654);
        TextView t3 = new TextView(this);
        t3.setText("Saisir un score"); t3.setTextSize(20); styleSection(t3);
        spMatch = new Spinner(this);
        score1 = new EditText(this); score1.setHint("Score equipe 1");
        score1.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        score2 = new EditText(this); score2.setHint("Score equipe 2");
        score2.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        Button bScore = new Button(this); bScore.setText("Enregistrer le score"); styleButton(bScore, 0xFFC60C30);
        Button bDel = new Button(this); bDel.setText("Supprimer le match selectionne"); styleButton(bDel, 0xFF7A0C1E);
        Button bAnnScore = new Button(this); bAnnScore.setText("Annuler le score du match selectionne"); styleButton(bAnnScore, 0xFFFECB00);
        nomJoueur = new EditText(this); nomJoueur.setHint("Nom du joueur");
        posteJoueur = new EditText(this); posteJoueur.setHint("Poste (ex: Attaquant)");
        numeroJoueur = new EditText(this); numeroJoueur.setHint("Numero");
        numeroJoueur.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        spEqJoueur = new Spinner(this); spJoueur = new Spinner(this);
        Button bAddJo = new Button(this); bAddJo.setText("Ajouter le joueur"); styleButton(bAddJo, 0xFF0B6E4F);
        Button bBut = new Button(this); bBut.setText("+1 but au joueur selectionne"); styleButton(bBut, 0xFFFECB00);
        Button bDelJo = new Button(this); bDelJo.setText("Supprimer le joueur selectionne"); styleButton(bDelJo, 0xFF7A0C1E);
        Button bModJo = new Button(this); bModJo.setText("Modifier le joueur selectionne (champs ci-dessus)"); styleButton(bModJo, 0xFF0B6E4F);
        txt = new TextView(this); txt.setText("Choisis un bouton");
txt.setTextSize(16); txt.setTextColor(0xFF1A1A2E);
txt.setPadding(36,36,36,36); txt.setBackground(fond(Color.WHITE, 30));
txt.setLineSpacing(0, 1.35f);
        bEq.setOnClickListener(v -> charger("/equipes"+q()));
        bMa.setOnClickListener(v -> chargerMatchs());
        bCl.setOnClickListener(v -> charger("/classement"+q()));
        bPartage.setOnClickListener(v -> partagerClassement());
        bJo.setOnClickListener(v -> chargerJoueurs());
        bTo.setOnClickListener(v -> chargerTournois());
        bAddTo.setOnClickListener(v -> ajouterTournoi());
        bModTo.setOnClickListener(v -> modifierTournoi());
        bDelTo.setOnClickListener(v -> supprimerTournoi());
        bAddJo.setOnClickListener(v -> ajouterJoueur());
        bBut.setOnClickListener(v -> butJoueur());
        bDelJo.setOnClickListener(v -> supprimerJoueur());
        bAdd.setOnClickListener(v -> ajouter());
        bDelEq.setOnClickListener(v -> confirmerSuppressionEquipe());
        bModEq.setOnClickListener(v -> modifierEquipe());
        bAnnScore.setOnClickListener(v -> annulerScore());
        bModJo.setOnClickListener(v -> modifierJoueur());
        bMatch.setOnClickListener(v -> creerMatch());
        bCal.setOnClickListener(v -> confirmerCalendrier());
        bScore.setOnClickListener(v -> saisirScore());
        bDel.setOnClickListener(v -> confirmerSuppression());
        l.addView(titre);
        TextView labTo = new TextView(this); labTo.setText("Tournoi actif"); styleSection(labTo);
        l.addView(labTo); styleChamp(spTournoiActif); l.addView(spTournoiActif);
        Button bAdmin=new Button(this); bAdmin.setText("Connexion admin"); styleButton(bAdmin,0xFF333333); l.addView(bAdmin);
        l.addView(bTo); l.addView(bEq); l.addView(bMa); l.addView(bCl); l.addView(bJo); l.addView(bPartage);
        LinearLayout secEq = new LinearLayout(this); secEq.setOrientation(LinearLayout.VERTICAL);
        LinearLayout secMa = new LinearLayout(this); secMa.setOrientation(LinearLayout.VERTICAL);
        LinearLayout secSc = new LinearLayout(this); secSc.setOrientation(LinearLayout.VERTICAL);
        LinearLayout secJo = new LinearLayout(this); secJo.setOrientation(LinearLayout.VERTICAL);
        LinearLayout secTo = new LinearLayout(this); secTo.setOrientation(LinearLayout.VERTICAL);
        Button togEq = new Button(this); togEq.setText("+ Ajouter une equipe"); styleButton(togEq, 0xFF002654);
        Button togMa = new Button(this); togMa.setText("+ Nouveau match"); styleButton(togMa, 0xFF1B7A43);
        Button togSc = new Button(this); togSc.setText("+ Saisir un score / Supprimer"); styleButton(togSc, 0xFFC60C30);
        Button togJo = new Button(this); togJo.setText("+ Ajouter un joueur / Buts"); styleButton(togJo, 0xFF0B6E4F);
        Button togTo = new Button(this); togTo.setText("+ Gerer les tournois"); styleButton(togTo, 0xFF6A1B9A);
        secEq.setVisibility(View.GONE); secMa.setVisibility(View.GONE); secSc.setVisibility(View.GONE); secJo.setVisibility(View.GONE); secTo.setVisibility(View.GONE);
        togEq.setOnClickListener(v -> secEq.setVisibility(secEq.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        togMa.setOnClickListener(v -> secMa.setVisibility(secMa.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        togSc.setOnClickListener(v -> secSc.setVisibility(secSc.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        togJo.setOnClickListener(v -> secJo.setVisibility(secJo.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        togTo.setOnClickListener(v -> secTo.setVisibility(secTo.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        
        View[] vuesAdmin={togEq,togMa,togSc,togJo,togTo};
        for(View v:vuesAdmin) v.setVisibility(View.GONE);
        final boolean[] admin={false};
        bAdmin.setOnClickListener(v->{
         if(admin[0]){admin[0]=false;bAdmin.setText("Connexion admin");
          for(View x:vuesAdmin)x.setVisibility(View.GONE);
          secEq.setVisibility(View.GONE);secMa.setVisibility(View.GONE);secSc.setVisibility(View.GONE);secJo.setVisibility(View.GONE);secTo.setVisibility(View.GONE);return;}
         EditText mdp=new EditText(this); mdp.setHint("Mot de passe admin");
         mdp.setInputType(129);
         new android.app.AlertDialog.Builder(this).setTitle("Compte admin").setView(mdp)
          .setPositiveButton("Se connecter",(d,w)->{
           if("admin123".equals(mdp.getText().toString())){admin[0]=true;
            bAdmin.setText("Admin connecte (deconnexion)");
            for(View x:vuesAdmin)x.setVisibility(View.VISIBLE);}
           else txt.setText("Mot de passe incorrect");})
          .setNegativeButton("Annuler",null).show();});
        styleChamp(recherche); secEq.addView(recherche);
        Button bRech = new Button(this); bRech.setText("Rechercher"); styleButton(bRech, 0xFF0B6E4F); bRech.setOnClickListener(v -> rechercher()); secEq.addView(bRech);
        styleChamp(nom); secEq.addView(nom); styleChamp(ville); secEq.addView(ville); secEq.addView(bAdd);
        styleChamp(spDelEq); secEq.addView(spDelEq); secEq.addView(bModEq); secEq.addView(bDelEq);
        styleChamp(sp1); secMa.addView(sp1); styleChamp(sp2); secMa.addView(sp2);
        styleChamp(lieu); secMa.addView(lieu); styleChamp(date); secMa.addView(date); secMa.addView(bMatch); secMa.addView(bCal);
        styleChamp(spMatch); secSc.addView(spMatch); styleChamp(score1); secSc.addView(score1); styleChamp(score2); secSc.addView(score2);
        secSc.addView(bScore); secSc.addView(bAnnScore); secSc.addView(bDel);
        styleChamp(nomJoueur); secJo.addView(nomJoueur);
        styleChamp(posteJoueur); secJo.addView(posteJoueur);
        styleChamp(numeroJoueur); secJo.addView(numeroJoueur);
        styleChamp(spEqJoueur); secJo.addView(spEqJoueur); secJo.addView(bAddJo);
        styleChamp(spJoueur); secJo.addView(spJoueur); secJo.addView(bBut); secJo.addView(bModJo); secJo.addView(bDelJo);
        l.addView(txt, 5);
        l.addView(togEq); l.addView(secEq);
        l.addView(togMa); l.addView(secMa);
        l.addView(togSc); l.addView(secSc);
        styleChamp(nomTournoi); secTo.addView(nomTournoi);
        styleChamp(dateDebutTo); secTo.addView(dateDebutTo);
        styleChamp(dateFinTo); secTo.addView(dateFinTo);
        styleChamp(spStatutTo); secTo.addView(spStatutTo); secTo.addView(bAddTo);
        styleChamp(spTournoi); secTo.addView(spTournoi); secTo.addView(bModTo); secTo.addView(bDelTo);
        l.addView(togTo); l.addView(secTo);
        l.addView(togJo); l.addView(secJo);
        scroll.addView(l); setContentView(scroll);
        remplirListes(); remplirMatchs(); remplirJoueurs(); remplirTournois();
    }
    String lire(HttpURLConnection c) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream()));
        StringBuilder s = new StringBuilder(); String line;
        while ((line = r.readLine()) != null) s.append(line);
        return s.toString();
    }
    JSONArray get(String chemin) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API + chemin).openConnection();
        c.setConnectTimeout(5000);
        JSONArray a = new JSONObject(lire(c)).optJSONArray("data");
        return a == null ? new JSONArray() : a;
    }
    void remplirListes() {
        new Thread(() -> {
            try {
                JSONArray arr = get("/equipes"+q());
                ids.clear(); nomsEq.clear();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    ids.add(o.optInt("id")); nomsEq.add(o.optString("nom"));
                }
                runOnUiThread(() -> {
                    ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_dropdown_item, nomsEq);
                    sp1.setAdapter(ad); sp2.setAdapter(ad); spDelEq.setAdapter(ad); spEqJoueur.setAdapter(ad);
                    if (nomsEq.size() > 1) sp2.setSelection(1);
                });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur listes: " + ex.getMessage()));
            }
        }).start();
    }
    void charger(String chemin) {
        txt.setText("Chargement...");
        new Thread(() -> {
            try {
                JSONArray arr = get(chemin);
                StringBuilder out = new StringBuilder();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (chemin.startsWith("/equipes")) {
                        out.append(i+1).append(". ").append(o.optString("nom"))
                           .append(" (").append(o.optString("ville")).append(")\n");
                    } else {
                        out.append(i+1).append(". ").append(o.optString("nom"))
                           .append(" : ").append(o.optInt("points")).append(" pts")
                           .append("  J").append(o.optInt("joues"))
                           .append(" V").append(o.optInt("victoires"))
                           .append(" N").append(o.optInt("nuls"))
                           .append(" D").append(o.optInt("defaites"))
                           .append("  Diff ").append(o.optInt("difference")).append("\n");
                    }
                }
                String res = arr.length() == 0 ? "Rien a afficher" : out.toString();
                runOnUiThread(() -> txt.setText(res));
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void chargerMatchs() {
        txt.setText("Chargement...");
        new Thread(() -> {
            try {
                JSONArray eqs = get("/equipes"+q());
                Map<Integer,String> noms = new HashMap<>();
                for (int i = 0; i < eqs.length(); i++) {
                    JSONObject e = eqs.getJSONObject(i);
                    noms.put(e.optInt("id"), e.optString("nom"));
                }
                JSONArray arr = get("/matchs"+q());
                JSONArray scs = get("/scores");
                Map<Integer,JSONObject> scores = new HashMap<>();
                for (int i = 0; i < scs.length(); i++) {
                    JSONObject sc0 = scs.getJSONObject(i);
                    scores.put(sc0.optInt("matchId"), sc0);
                }
                StringBuilder out = new StringBuilder();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    String n1 = noms.get(o.optInt("equipe1Id"));
                    String n2 = noms.get(o.optInt("equipe2Id"));
                    JSONObject sc = scores.get(o.optInt("id"));
                boolean fini = sc != null;
                    out.append(n1 == null ? "Equipe " + o.optInt("equipe1Id") : n1)
                       .append(fini ? "  " + sc.optInt("score1") + " - " + sc.optInt("score2") + "  " : " vs ")
                       .append(n2 == null ? "Equipe " + o.optInt("equipe2Id") : n2)
                       .append("\n").append(o.optString("lieu"))
                       .append(" - ").append(o.optString("statut"))
                       .append("\n").append(o.optString("dateMatch").replace("T", " a "))
                       .append("\n\n");
                }
                String res = arr.length() == 0 ? "Aucun match" : out.toString();
                runOnUiThread(() -> txt.setText(res));
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    int post(String chemin, JSONObject body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API + chemin).openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        c.getOutputStream().write(body.toString().getBytes("UTF-8"));
        return c.getResponseCode();
    }
    int put(String chemin, JSONObject body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API + chemin).openConnection();
        c.setRequestMethod("PUT");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        c.getOutputStream().write(body.toString().getBytes("UTF-8"));
        return c.getResponseCode();
    }
    void modifierEquipe() {
        if (ids.isEmpty()) { txt.setText("Aucune equipe"); return; }
        String n = nom.getText().toString().trim();
        String v = ville.getText().toString().trim();
        if (n.isEmpty() && v.isEmpty()) { txt.setText("Ecris le nouveau nom ou la nouvelle ville"); return; }
        int id = ids.get(spDelEq.getSelectedItemPosition());
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                if (!n.isEmpty()) body.put("nom", n);
                if (!v.isEmpty()) body.put("ville", v);
                int code = put("/equipes/" + id, body);
                runOnUiThread(() -> { txt.setText("Equipe modifiee, code " + code); nom.setText(""); ville.setText(""); remplirListes(); charger("/equipes"+q()); });
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
        }).start();
    }
    void annulerScore() {
        if (matchIds.isEmpty()) { txt.setText("Aucun match"); return; }
        int id = matchIds.get(spMatch.getSelectedItemPosition());
        new Thread(() -> {
            try {
                int code = delete("/matchs/" + id + "/score");
                runOnUiThread(() -> { txt.setText("Score annule, match reprogramme, code " + code); remplirMatchs(); charger("/classement"+q()); });
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
        }).start();
    }
    void modifierJoueur() {
        if (joueurIds.isEmpty()) { txt.setText("Aucun joueur"); return; }
        String n = nomJoueur.getText().toString().trim();
        String p = posteJoueur.getText().toString().trim();
        String num = numeroJoueur.getText().toString().trim();
        if (n.isEmpty() && p.isEmpty() && num.isEmpty()) { txt.setText("Ecris au moins un champ a modifier"); return; }
        int id = joueurIds.get(spJoueur.getSelectedItemPosition());
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                if (!n.isEmpty()) body.put("nom", n);
                if (!p.isEmpty()) body.put("poste", p);
                if (!num.isEmpty()) body.put("numero", Integer.parseInt(num));
                int code = put("/joueurs/" + id, body);
                runOnUiThread(() -> { txt.setText("Joueur modifie, code " + code); nomJoueur.setText(""); posteJoueur.setText(""); numeroJoueur.setText(""); remplirJoueurs(); chargerJoueurs(); });
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
        }).start();
    }
    void remplirTournois() {
        new Thread(() -> {
            try {
                JSONArray arr = get("/tournois");
                List<String> labels = new ArrayList<>(); List<Integer> tmp = new ArrayList<>();
                for (int i=0;i<arr.length();i++){ JSONObject o=arr.getJSONObject(i); tmp.add(o.optInt("id")); labels.add(o.optString("nom")+" ("+o.optString("statut")+")"); }
                runOnUiThread(() -> { tournoiIds = tmp;
                    spTournoi.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
                    spTournoiActif.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
                    int idx = tournoiIds.indexOf(tournoiActifId);
                    if (idx >= 0) spTournoiActif.setSelection(idx);
                });
            } catch (Exception ex) {}
        }).start();
    }
    void chargerTournois() {
        txt.setText("Chargement...");
        new Thread(() -> {
            try {
                JSONArray arr = get("/tournois");
                StringBuilder out = new StringBuilder();
                for (int i=0;i<arr.length();i++){ JSONObject o=arr.getJSONObject(i);
                    out.append(i+1).append(". ").append(o.optString("nom")).append(" - ").append(o.optString("statut"));
                    if (!o.isNull("dateDebut")) out.append("\n   du ").append(o.optString("dateDebut")).append(" au ").append(o.optString("dateFin"));
                    out.append("\n"); }
                String res = arr.length()==0 ? "Aucun tournoi" : out.toString();
                runOnUiThread(() -> txt.setText(res));
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
        }).start();
    }
    boolean dateOk(String d) { return d.matches("\\d{4}-\\d{2}-\\d{2}"); }
    void ajouterTournoi() {
        String n = nomTournoi.getText().toString().trim();
        String dd = dateDebutTo.getText().toString().trim();
        String df = dateFinTo.getText().toString().trim();
        if (n.isEmpty()) { txt.setText("Ecris le nom du tournoi"); return; }
        if ((!dd.isEmpty() && !dateOk(dd)) || (!df.isEmpty() && !dateOk(df))) { txt.setText("Dates au format 2026-12-28"); return; }
        String statut = String.valueOf(spStatutTo.getSelectedItem());
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject(); body.put("nom", n); body.put("statut", statut);
                if (!dd.isEmpty()) body.put("dateDebut", dd);
                if (!df.isEmpty()) body.put("dateFin", df);
                int code = post("/tournois", body);
                runOnUiThread(() -> { txt.setText("Tournoi cree, code " + code); nomTournoi.setText(""); dateDebutTo.setText(""); dateFinTo.setText(""); remplirTournois(); chargerTournois(); });
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
        }).start();
    }
    void modifierTournoi() {
        if (tournoiIds.isEmpty()) { txt.setText("Aucun tournoi"); return; }
        String n = nomTournoi.getText().toString().trim();
        String dd = dateDebutTo.getText().toString().trim();
        String df = dateFinTo.getText().toString().trim();
        if ((!dd.isEmpty() && !dateOk(dd)) || (!df.isEmpty() && !dateOk(df))) { txt.setText("Dates au format 2026-12-28"); return; }
        int id = tournoiIds.get(spTournoi.getSelectedItemPosition());
        String statut = String.valueOf(spStatutTo.getSelectedItem());
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject(); body.put("statut", statut);
                if (!n.isEmpty()) body.put("nom", n);
                if (!dd.isEmpty()) body.put("dateDebut", dd);
                if (!df.isEmpty()) body.put("dateFin", df);
                int code = put("/tournois/" + id, body);
                runOnUiThread(() -> { txt.setText("Tournoi modifie, code " + code); nomTournoi.setText(""); dateDebutTo.setText(""); dateFinTo.setText(""); remplirTournois(); chargerTournois(); });
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
        }).start();
    }
    void supprimerTournoi() {
        if (tournoiIds.isEmpty()) { txt.setText("Aucun tournoi"); return; }
        int id = tournoiIds.get(spTournoi.getSelectedItemPosition());
        String label = String.valueOf(spTournoi.getSelectedItem());
        new android.app.AlertDialog.Builder(this)
            .setTitle("Supprimer ce tournoi ?")
            .setMessage(label + " (refuse si des equipes ou matchs y sont rattaches)")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer", (d, w) -> new Thread(() -> {
                try {
                    int code = delete("/tournois/" + id);
                    runOnUiThread(() -> { txt.setText("Suppression tournoi, code " + code); remplirTournois(); chargerTournois(); });
                } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
            }).start())
            .show();
    }
    void ajouter() {
        String n = nom.getText().toString().trim();
        String v = ville.getText().toString().trim();
        if (n.isEmpty()) { txt.setText("Ecris le nom de l'equipe"); return; }
        txt.setText("Ajout en cours...");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("nom", n); body.put("ville", v); if (tournoiActifId>0) body.put("tournoiId", tournoiActifId);
                int code = post("/equipes", body);
                runOnUiThread(() -> {
                    txt.setText("Equipe ajoutee, code " + code);
                    nom.setText(""); ville.setText("");
                    remplirListes(); charger("/equipes"+q());
                });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }

    void remplirMatchs() {
        new Thread(() -> {
            try {
                JSONArray eqs = get("/equipes"+q());
                Map<Integer,String> noms = new HashMap<>();
                for (int i = 0; i < eqs.length(); i++) {
                    JSONObject e = eqs.getJSONObject(i);
                    noms.put(e.optInt("id"), e.optString("nom"));
                }
                JSONArray arr = get("/matchs"+q());
                JSONArray scs = get("/scores");
                Map<Integer,JSONObject> scores = new HashMap<>();
                for (int i = 0; i < scs.length(); i++) {
                    JSONObject sc0 = scs.getJSONObject(i);
                    scores.put(sc0.optInt("matchId"), sc0);
                }
                matchIds.clear();
                List<String> labels = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    matchIds.add(o.optInt("id"));
                    labels.add(noms.get(o.optInt("equipe1Id")) + " vs "
                        + noms.get(o.optInt("equipe2Id"))
                        + " (" + o.optString("statut") + ")");
                }
                runOnUiThread(() -> spMatch.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, labels)));
            } catch (Exception ex) { }
        }).start();
    }

    void chargerJoueurs() {
        txt.setText("Chargement...");
        new Thread(() -> {
            try {
                JSONArray eqs = get("/equipes"+q());
                Map<Integer,String> noms = new HashMap<>();
                for (int i = 0; i < eqs.length(); i++) {
                    JSONObject e = eqs.getJSONObject(i);
                    noms.put(e.optInt("id"), e.optString("nom"));
                }
                JSONArray arr = get("/joueurs");
                List<JSONObject> liste = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) { JSONObject j = arr.getJSONObject(i); if (tournoiActifId<=0 || noms.containsKey(j.optInt("equipeId"))) liste.add(j); }
                Collections.sort(liste, (x, y) -> y.optInt("buts") - x.optInt("buts"));
                StringBuilder out = new StringBuilder();
                for (int i = 0; i < liste.size(); i++) {
                    JSONObject o = liste.get(i);
                    String eq = noms.get(o.optInt("equipeId"));
                    out.append(i+1).append(". ").append(o.optString("nom"));
                    if (o.optInt("numero") > 0) out.append("  n").append(o.optInt("numero"));
                    out.append("\n").append(eq == null ? "?" : eq);
                    if (!o.optString("poste").isEmpty()) out.append(" - ").append(o.optString("poste"));
                    out.append("  |  ").append(o.optInt("buts")).append(" but(s)\n\n");
                }
                String res = liste.isEmpty() ? "Aucun joueur. Ajoute-en un ci-dessous." : out.toString();
                runOnUiThread(() -> txt.setText(res));
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void remplirJoueurs() {
        new Thread(() -> {
            try {
                JSONArray arr = get("/joueurs");
                joueurIds.clear();
                List<String> labels = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    joueurIds.add(o.optInt("id"));
                    labels.add(o.optString("nom") + " (" + o.optInt("buts") + " buts)");
                }
                runOnUiThread(() -> spJoueur.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, labels)));
            } catch (Exception ex) { }
        }).start();
    }
    void ajouterJoueur() {
        String n = nomJoueur.getText().toString().trim();
        if (n.isEmpty()) { txt.setText("Ecris le nom du joueur"); return; }
        if (ids.isEmpty()) { txt.setText("Aucune equipe"); return; }
        int eqId = ids.get(spEqJoueur.getSelectedItemPosition());
        String poste = posteJoueur.getText().toString().trim();
        String num = numeroJoueur.getText().toString().trim();
        txt.setText("Ajout en cours...");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("nom", n); body.put("poste", poste);
                body.put("numero", num.isEmpty() ? 0 : Integer.parseInt(num));
                body.put("equipeId", eqId);
                int code = post("/joueurs", body);
                runOnUiThread(() -> {
                    txt.setText("Joueur ajoute, code " + code);
                    nomJoueur.setText(""); posteJoueur.setText(""); numeroJoueur.setText("");
                    remplirJoueurs(); chargerJoueurs();
                });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void butJoueur() {
        if (joueurIds.isEmpty()) { txt.setText("Aucun joueur"); return; }
        int id = joueurIds.get(spJoueur.getSelectedItemPosition());
        new Thread(() -> {
            try {
                int code = post("/joueurs/" + id + "/but", new JSONObject());
                runOnUiThread(() -> { txt.setText("But enregistre, code " + code); remplirJoueurs(); chargerJoueurs(); });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void supprimerJoueur() {
        if (joueurIds.isEmpty()) { txt.setText("Aucun joueur"); return; }
        int id = joueurIds.get(spJoueur.getSelectedItemPosition());
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(API + "/joueurs/" + id).openConnection();
                c.setRequestMethod("DELETE");
                int code = c.getResponseCode();
                runOnUiThread(() -> { txt.setText("Joueur supprime, code " + code); remplirJoueurs(); chargerJoueurs(); });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void saisirScore() {
        if (matchIds.isEmpty()) { txt.setText("Aucun match"); return; }
        String a = score1.getText().toString().trim();
        String b = score2.getText().toString().trim();
        if (a.isEmpty() || b.isEmpty()) { txt.setText("Ecris les 2 scores"); return; }
        int id = matchIds.get(spMatch.getSelectedItemPosition());
        txt.setText("Enregistrement du score...");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("score1", Integer.parseInt(a));
                body.put("score2", Integer.parseInt(b));
                int code = post("/matchs/" + id + "/score", body);
                runOnUiThread(() -> {
                    txt.setText("Score enregistre, code " + code);
                    score1.setText(""); score2.setText("");
                    remplirMatchs(); charger("/classement"+q());
                });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void partagerClassement() {
        String tournoi = spTournoiActif.getSelectedItem()==null ? "" : String.valueOf(spTournoiActif.getSelectedItem());
        txt.setText("Preparation du classement...");
        new Thread(() -> {
            try {
                JSONArray arr = get("/classement"+q());
                StringBuilder out = new StringBuilder();
                out.append("Classement");
                if (!tournoi.isEmpty()) out.append(" - ").append(tournoi);
                out.append("\n\n");
                for (int i=0;i<arr.length();i++){ JSONObject o=arr.getJSONObject(i);
                    out.append(i+1).append(". ").append(o.optString("nom"))
                       .append(" : ").append(o.optInt("points")).append(" pts")
                       .append("  J").append(o.optInt("joues"))
                       .append(" V").append(o.optInt("victoires"))
                       .append(" N").append(o.optInt("nuls"))
                       .append(" D").append(o.optInt("defaites"))
                       .append("  Diff ").append(o.optInt("difference")).append("\n"); }
                String texte = arr.length()==0 ? "Classement vide" : out.toString();
                runOnUiThread(() -> {
                    txt.setText(texte);
                    Intent envoi = new Intent(Intent.ACTION_SEND);
                    envoi.setType("text/plain");
                    envoi.putExtra(Intent.EXTRA_TEXT, texte);
                    startActivity(Intent.createChooser(envoi, "Partager le classement"));
                });
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: "+ex.getMessage())); }
        }).start();
    }
    void confirmerCalendrier() {
        if (tournoiActifId<=0) { txt.setText("Choisis d'abord un tournoi actif"); return; }
        if (ids.size()<2) { txt.setText("Il faut au moins 2 equipes dans ce tournoi"); return; }
        int total = ids.size()*(ids.size()-1)/2;
        new android.app.AlertDialog.Builder(this)
            .setTitle("Generer le calendrier ?")
            .setMessage(ids.size()+" equipes = "+total+" matchs aller simple. Ceux qui existent deja seront ignores. Lieu et date ci-dessus seront utilises s'ils sont remplis.")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Generer", (d,w) -> genererCalendrier())
            .show();
    }
    void genererCalendrier() {
        List<Integer> eqs = new ArrayList<>(ids);
        String li = lieu.getText().toString().trim();
        String da = date.getText().toString().trim();
        txt.setText("Generation du calendrier...");
        new Thread(() -> {
            try {
                JSONArray arr = get("/matchs"+q());
                Set<String> existants = new HashSet<>();
                for (int i=0;i<arr.length();i++){ JSONObject o=arr.getJSONObject(i);
                    int a=o.optInt("equipe1Id"), b=o.optInt("equipe2Id");
                    existants.add(Math.min(a,b)+"-"+Math.max(a,b)); }
                int crees=0, ignores=0;
                for (int i=0;i<eqs.size();i++) for (int j=i+1;j<eqs.size();j++) {
                    int a=eqs.get(i), b=eqs.get(j);
                    if (existants.contains(Math.min(a,b)+"-"+Math.max(a,b))) { ignores++; continue; }
                    JSONObject body=new JSONObject();
                    body.put("equipe1Id",a); body.put("equipe2Id",b);
                    body.put("lieu",li); body.put("dateMatch",da);
                    body.put("statut","PROGRAMME"); body.put("tournoiId",tournoiActifId);
                    if (post("/matchs",body)==201) crees++; else ignores++;
                }
                String msg="Calendrier : "+crees+" match(s) cree(s), "+ignores+" deja existant(s) ignore(s)";
                runOnUiThread(() -> { txt.setText(msg); remplirMatchs(); chargerMatchs(); });
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: "+ex.getMessage())); }
        }).start();
    }
    void creerMatch() {
        if (ids.size() < 2) { txt.setText("Il faut au moins 2 equipes"); return; }
        int id1 = ids.get(sp1.getSelectedItemPosition());
        int id2 = ids.get(sp2.getSelectedItemPosition());
        if (id1 == id2) { txt.setText("Choisis 2 equipes differentes"); return; }
        txt.setText("Creation du match...");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("equipe1Id", id1);
                body.put("equipe2Id", id2);
                body.put("lieu", lieu.getText().toString().trim());
                body.put("dateMatch", date.getText().toString().trim());
                body.put("statut", "PROGRAMME"); if (tournoiActifId>0) body.put("tournoiId", tournoiActifId);
                int code = post("/matchs", body);
                runOnUiThread(() -> {
                    txt.setText("Match cree, code " + code);
                    remplirMatchs(); chargerMatchs();
                });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }

    int delete(String chemin) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API + chemin).openConnection();
        c.setRequestMethod("DELETE");
        return c.getResponseCode();
    }
    void confirmerSuppression() {
        if (matchIds.isEmpty()) { txt.setText("Aucun match"); return; }
        int id = matchIds.get(spMatch.getSelectedItemPosition());
        String label = String.valueOf(spMatch.getSelectedItem());
        new android.app.AlertDialog.Builder(this)
            .setTitle("Supprimer ce match ?")
            .setMessage(label)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer", (d, w) -> supprimerMatch(id))
            .show();
    }
    void supprimerMatch(int id) {
        txt.setText("Suppression...");
        new Thread(() -> {
            try {
                int code = delete("/matchs/" + id);
                runOnUiThread(() -> {
                    txt.setText("Match supprime, code " + code);
                    remplirMatchs(); chargerMatchs();
                });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void confirmerSuppressionEquipe() {
        if (ids.isEmpty()) { txt.setText("Aucune equipe"); return; }
        int id = ids.get(spDelEq.getSelectedItemPosition());
        String label = String.valueOf(spDelEq.getSelectedItem());
        new android.app.AlertDialog.Builder(this)
            .setTitle("Supprimer cette equipe ?")
            .setMessage(label + " (ses matchs peuvent bloquer la suppression)")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer", (d, w) -> supprimerEquipe(id))
            .show();
    }
    void supprimerEquipe(int id) {
        txt.setText("Suppression...");
        new Thread(() -> {
            try {
                int code = delete("/equipes/" + id);
                runOnUiThread(() -> {
                    txt.setText("Equipe supprimee, code " + code);
                    remplirListes(); remplirMatchs(); charger("/equipes"+q());
                });
            } catch (Exception ex) {
                runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage()));
            }
        }).start();
    }
    void choisirDate() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        new android.app.DatePickerDialog(this, (v, an, mo, jo) -> {
            new android.app.TimePickerDialog(this, (v2, h, mi) -> {
                date.setText(String.format("%04d-%02d-%02dT%02d:%02d:00", an, mo+1, jo, h, mi));
            }, 16, 0, true).show();
        }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).show();
    }
    void rechercher() {
        String q = recherche.getText().toString().trim().toLowerCase();
        txt.setText("Recherche...");
        new Thread(() -> {
            try {
                java.net.HttpURLConnection cx = (java.net.HttpURLConnection) new java.net.URL("http://192.168.1.64:8080/api/equipes").openConnection();
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(cx.getInputStream()));
                StringBuilder sb = new StringBuilder(); String l;
                while ((l = br.readLine()) != null) sb.append(l);
                org.json.JSONArray arr = new org.json.JSONObject(sb.toString()).getJSONArray("data");
                StringBuilder out = new StringBuilder();
                for (int i=0;i<arr.length();i++) {
                    org.json.JSONObject e = arr.getJSONObject(i);
                    String n = e.optString("nom");
                    if (q.isEmpty() || n.toLowerCase().contains(q))
                        out.append(e.optInt("id")).append(" - ").append(n).append(" (").append(e.optString("ville")).append(")\n");
                }
                String res = out.length()==0 ? "Aucune equipe trouvee" : out.toString();
                runOnUiThread(() -> txt.setText(res));
            } catch (Exception ex) { runOnUiThread(() -> txt.setText("Erreur: " + ex.getMessage())); }
        }).start();
    }
    GradientDrawable fond(int couleur, int rayon) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(couleur); g.setCornerRadius(rayon);
        return g;
    }
    void styleButton(Button b, int couleur) {
        b.setBackground(fond(couleur, 30));
        b.setTextColor(couleur == 0xFFFECB00 ? Color.BLACK : Color.WHITE);
        b.setTextSize(16); b.setTypeface(null, Typeface.BOLD);
        b.setAllCaps(false); b.setPadding(0, 28, 0, 28);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 14, 0, 14); b.setLayoutParams(p);
    }
    void styleSection(TextView t) {
        t.setTextColor(0xFF002654); t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, 44, 0, 16);
    }
    void styleChamp(View v) {
        v.setBackground(fond(Color.WHITE, 24));
        v.setPadding(32, 30, 32, 30);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 8, 0, 8); v.setLayoutParams(p);
    }
}
