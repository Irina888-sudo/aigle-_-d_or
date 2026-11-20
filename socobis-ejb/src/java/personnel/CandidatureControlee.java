package personnel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import bean.ClassMAPTable;

public class CandidatureControlee extends ClassMAPTable {

    // Bloc 1 : colonnes de la table candidatures
    String id, idcandidat, idoffreemploie, remarque, raisonrefus;

    // Bloc 2 : constructeur vers la TABLE
    public CandidatureControlee() {
        setNomTable("candidatures");
    }

    @Override
    public String getTuppleID() { return id; }

    @Override
    public String getAttributIDName() { return "id"; }

    // Bloc 3 : identifiant généré par notre séquence (CDT000001...)
    @Override
    public void construirePK(Connection c) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 'CDT' || lpad(nextval('seq_candidature')::text, 6, '0')");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            setId(rs.getString(1));
        }
    }

    // Bloc 4 : LA RÈGLE, exécutée avant l'enregistrement
    @Override
    public ClassMAPTable createObject(String u, Connection c) throws Exception {
        System.out.println("DEBUG createObject candidature : " + idcandidat + " / " + idoffreemploie);
        if (idcandidat == null || idcandidat.isEmpty()
                || idoffreemploie == null || idoffreemploie.isEmpty())
                 {
            throw new Exception("Candidat et offre obligatoires");
           
        }

         try (PreparedStatement pd = c.prepareStatement(
        "SELECT 1 FROM candidatures WHERE idcandidat = ? AND idoffreemploie = ?")) {
    pd.setString(1, idcandidat);
    pd.setString(2, idoffreemploie);
    try (ResultSet rd = pd.executeQuery()) {
        if (rd.next()) throw new Exception("Ce candidat a d&eacute;j&agrave; postul&eacute; &agrave; cette offre");
    }
}




        String sql = "SELECT q.niveau, p.niveau_min FROM candidat c "
                + "JOIN qualification_paie q ON q.id = c.idqualification "
                + "JOIN offre_emploi o ON o.id = ? "
                + "JOIN fiche_poste fp ON fp.id = o.idficheposte "
                + "JOIN qualification_paie qp ON qp.id = fp.idqualificationpaie "
                + "JOIN poste p ON p.id = qp.idposte "
                + "WHERE c.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idoffreemploie);
            ps.setString(2, idcandidat);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new Exception("Contr&ocirc;le impossible : candidat sans qualification, ou offre sans fiche/poste");
                }
                int niveau = rs.getInt("niveau");
                int min = rs.getInt("niveau_min");
                if (niveau < min) {
                    throw new Exception("Qualification insuffisante : niveau " + niveau + " < minimum " + min);
                }
            }
        }
        return super.createObject(u, c);
    }

    // Bloc 5 : mots-clés
    @Override
    public String[] getMotCles() { return new String[]{"id","idcandidat","idoffreemploie"}; }

    @Override
    public String[] getValMotCles() { return new String[]{"id","idcandidat","idoffreemploie"}; }

    // Bloc 6 : getters et setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdcandidat() { return idcandidat; }
    public void setIdcandidat(String idcandidat) { this.idcandidat = idcandidat; }
    public String getIdoffreemploie() { return idoffreemploie; }
    public void setIdoffreemploie(String idoffreemploie) { this.idoffreemploie = idoffreemploie; }
    public String getRemarque() { return remarque; }
    public void setRemarque(String remarque) { this.remarque = remarque; }
    public String getRaisonrefus() { return raisonrefus; }
    public void setRaisonrefus(String raisonrefus) { this.raisonrefus = raisonrefus; }
}