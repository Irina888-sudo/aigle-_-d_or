package personnel;

import java.sql.Connection;
import bean.ClassMAPTable;

public class CandidatureDecision extends ClassMAPTable {

    String id, nom, prenom, offre, niveau_candidat, niveau_min, decision;

    public CandidatureDecision() { setNomTable("v_candidature_decision"); }

    @Override
    public String getTuppleID() { return id; }

    @Override
    public String getAttributIDName() { return "id"; }

    @Override
    public void construirePK(Connection c) throws Exception { }   // vue en lecture seule

    @Override
    public String[] getMotCles() { return new String[]{"id","nom","prenom","offre","decision"}; }

    @Override
    public String[] getValMotCles() { return new String[]{"id","nom","prenom","offre","decision"}; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getOffre() { return offre; }
    public void setOffre(String offre) { this.offre = offre; }
    public String getNiveau_candidat() { return niveau_candidat; }
    public void setNiveau_candidat(String v) { this.niveau_candidat = v; }
    public String getNiveau_min() { return niveau_min; }
    public void setNiveau_min(String v) { this.niveau_min = v; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
}