package personnel;

import java.sql.Connection;
import java.sql.Date;
import bean.ClassMAPTable;

public class EmployePerso extends ClassMAPTable {

    // Bloc 1 : un attribut par colonne de la vue (même nom exact)
    String id, nom, prenom, lieu_naissance_commune, sexe, numero_cin,
           nationalite, adresse, fokotany, telephone, mail,
           situation_matrimonial, mere, pere;
    Date date_naissance, date_cin;

    // Bloc 2 : constructeur vers la VUE
    public EmployePerso() {
        setNomTable("v_employe_perso");
    }

    // Bloc 3 : identifiant, vue en lecture seule
    @Override
    public String getTuppleID() { return id; }

    @Override
    public String getAttributIDName() { return "id"; }

    @Override
    public void construirePK(Connection c) throws Exception {
    }

    // Bloc 4 : mots-clés (texte seulement, listes identiques)
    @Override
    public String[] getMotCles() {
        return new String[]{"id","nom","prenom","numero_cin"};
    }

    @Override
    public String[] getValMotCles() {
        return new String[]{"id","nom","prenom","numero_cin"};
    }

    // Bloc 5 : getters et setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public Date getDate_naissance() { return date_naissance; }
    public void setDate_naissance(Date date_naissance) { this.date_naissance = date_naissance; }
    public String getLieu_naissance_commune() { return lieu_naissance_commune; }
    public void setLieu_naissance_commune(String v) { this.lieu_naissance_commune = v; }
    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }
    public String getNumero_cin() { return numero_cin; }
    public void setNumero_cin(String numero_cin) { this.numero_cin = numero_cin; }
    public Date getDate_cin() { return date_cin; }
    public void setDate_cin(Date date_cin) { this.date_cin = date_cin; }
    public String getNationalite() { return nationalite; }
    public void setNationalite(String nationalite) { this.nationalite = nationalite; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getFokotany() { return fokotany; }
    public void setFokotany(String fokotany) { this.fokotany = fokotany; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }
    public String getSituation_matrimonial() { return situation_matrimonial; }
    public void setSituation_matrimonial(String v) { this.situation_matrimonial = v; }
    public String getMere() { return mere; }
    public void setMere(String mere) { this.mere = mere; }
    public String getPere() { return pere; }
    public void setPere(String pere) { this.pere = pere; }
}