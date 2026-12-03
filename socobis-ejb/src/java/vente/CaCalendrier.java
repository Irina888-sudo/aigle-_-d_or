package vente;

import bean.CGenUtil;
import utilitaire.UtilDB;
import utilitaire.Utilitaire;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

//gérer les réservations sur une période, les organiser par mois et par jour, puis calculer les montants totaux et moyens.
public class CaCalendrier {
    String[] listeMois;
    HashMap<String, Map<String, List<CaJourDetailPourCalendrier>>> caMensuels;
    String[] listeDate;
    HashMap<String, Vector> reservations;
    int [] jours;
    HashMap<String,Double[]> total = new HashMap<>();
    private int[] listeSemaines = new int[0];
    private final Map<String, Map<Integer, Double>> caHebdoParMois = new LinkedHashMap<>();
    private final Map<String, Map<Integer, Integer>> nombreVentesHebdoParMois = new LinkedHashMap<>();
    

//new CaCalendrier("01/11/2026", "30/11/2026") → crée un calendrier pour novembre 2026.    
    public CaCalendrier(String dtMin,String dtMax) throws Exception {
        Connection c=null;
        try {
            c = new UtilDB().GetConn();
            this.jours = new int[31];
            for (int i = 0; i < 31; i++) {
                jours[i] = i+1;
            }
            this.setListeDate(dtMin,dtMax);
            this.setReservations(dtMin,dtMax,c);
            this.setCaMensuels();
            this.calculerCaHebdomadaire();
            this.calculerNombreVentesHebdomadaire(dtMin, dtMax, c);
            this.setTotal();
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            if(c!=null)c.close();
        }
    }

    //Retourne [1, 2, 3, ..., 31]
    public int[] getJours() {
        return jours;
    }

    //setJours(new int[]{1,2,3}) → stocke [1,2,3].
    public void setJours(int[] jours) {
        this.jours = jours;
    }
    //Retourne ["01/11/2026", "02/11/2026", ...].
    public String[] getListeDate() {
        return listeDate;
    }

//01/11 au 03/11 → [01/11, 02/11, 03/11]
    public void setListeDate(String dtMin,String dtMax) {
//        if(Utilitaire.diffJourDaty(dtMax,dtMin)<0)throw new Exception("Date sup inferieur a date Inf");
        int day = Utilitaire.diffJourDaty(dtMax, dtMin);
        String liste[]=new String[day];
        for (int i = 0; i < day; i++) {
            liste[i]=Utilitaire.formatterDaty(Utilitaire.ajoutJourDate(dtMin,i))  ;
        }
        this.listeDate = liste;
    }

    public HashMap<String, Vector> getReservations() {
        return reservations;
    }

//setReservations("01/11/2026", "30/11/2026", c) → charge les réservations de cette période.
    public void setReservations(String dMin,String dMax,Connection c) throws Exception {
        CaJourDetailPourCalendrier res = new CaJourDetailPourCalendrier();
        if(dMin==null||dMin.compareToIgnoreCase("")==0)dMin=Utilitaire.formatterDaty(Utilitaire.getDebutSemaine(Utilitaire.dateDuJourSql())) ;
        String[] colInt={"daty"};
        String[] valInt={dMin,dMax};
        this.reservations= CGenUtil.rechercher2D(res,colInt,valInt,"daty",c,"");
    }

    public HashMap<String, Map<String, List<CaJourDetailPourCalendrier>>> getCaMensuels() {
        return caMensuels;
    }

   

    public void setCaMensuels(HashMap<String, Map<String, List<CaJourDetailPourCalendrier>>> caMensuels) {
        this.caMensuels = caMensuels;
    }

    public void setCaMensuels() {
        this.caMensuels = fusionParMois(this.getReservations());
        // Générer la liste complète de tous les mois entre min et max, même sans données
        this.listeMois = genererTousLesMois();
        
        // Initialiser les mois vides pour éviter les NullPointerException
        for (String mois : listeMois) {
            if (!caMensuels.containsKey(mois)) {
                caMensuels.put(mois, new HashMap<>());
            }
        }
    }

    

//Du 15/11/2026 au 10/01/2027 → ["novembre 2026", "décembre 2026", "janvier 2027"].
    private String[] genererTousLesMois() {
        if (listeDate == null || listeDate.length == 0) {
            return new String[]{};
        }
        
        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE);
        LinkedHashMap<String, Boolean> moisMap = new LinkedHashMap<>();
        
        // Extraire la première et dernière date pour parcourir tous les mois
        LocalDate debut = LocalDate.parse(listeDate[0], inputFormat);
        LocalDate fin = LocalDate.parse(listeDate[listeDate.length - 1], inputFormat);
        
        // Parcourir chaque jour et ajouter le mois correspondant
        LocalDate courant = debut;
        while (!courant.isAfter(fin)) {
            String cleMois = courant.getMonth().getDisplayName(TextStyle.FULL, Locale.FRANCE)
                    + " " + courant.getYear();
            moisMap.putIfAbsent(cleMois, true);
            courant = courant.plusMonths(1).withDayOfMonth(1);
        }
        
        return moisMap.keySet().toArray(new String[]{});
    }
    // -------------------------------------------- SEMAINE -----------------

    /**
     * Retourne les numéros de semaine présents dans la période, triés dans l'ordre.
     */
    public int[] getListeSemaines() {
        return listeSemaines.clone();
    }

    /**
     * Regroupe les montants journaliers par mois et par semaine du mois.
     * Les données journalières restent intactes pour l'onglet CA journalier.
     */
    private void calculerCaHebdomadaire() {
        caHebdoParMois.clear();
        Set<Integer> semainesTriees = new TreeSet<>();

        // Créer une entrée pour chaque mois de la période, même sans montant.
        for (String mois : listeMois) {
            Map<Integer, Double> montantsParSemaine = new TreeMap<>();
            caHebdoParMois.put(mois, montantsParSemaine);

            Map<String, List<CaJourDetailPourCalendrier>> joursDuMois = caMensuels.get(mois);
            if (joursDuMois == null) {
                continue;
            }

            // Chaque liste contient les détails d'un jour. Additionner chaque
            // montant dans la semaine à laquelle ce jour appartient.
            for (List<CaJourDetailPourCalendrier> detailsDuJour : joursDuMois.values()) {
                if (detailsDuJour == null) {
                    continue;
                }

                for (CaJourDetailPourCalendrier detail : detailsDuJour) {
                    if (detail == null) {
                        continue;
                    }

                    int numeroSemaine = detail.getSemainemois();
                    if (numeroSemaine <= 0) {
                        continue;
                    }

                    semainesTriees.add(numeroSemaine);
                    double montantActuel = montantsParSemaine.containsKey(numeroSemaine)
                            ? montantsParSemaine.get(numeroSemaine)
                            : 0.0;
                    montantsParSemaine.put(numeroSemaine, montantActuel + detail.getMontant());
                }
            }
        }

        // Garder les mêmes lignes pour tous les mois. Lorsqu'un mois n'a pas
        // cette semaine, son montant reste à zéro.
        for (Map<Integer, Double> montantsParSemaine : caHebdoParMois.values()) {
            for (Integer numeroSemaine : semainesTriees) {
                if (!montantsParSemaine.containsKey(numeroSemaine)) {
                    montantsParSemaine.put(numeroSemaine, 0.0);
                }
            }
        }

        listeSemaines = new int[semainesTriees.size()];
        int index = 0;
        for (Integer numeroSemaine : semainesTriees) {
            listeSemaines[index++] = numeroSemaine;
        }
    }

    private void calculerNombreVentesHebdomadaire(String dtMin, String dtMax, Connection c) throws Exception {
        nombreVentesHebdoParMois.clear();
        Map<java.sql.Date, Integer> ventesParDate = new HashMap<>();
        LocalDate debut = LocalDate.parse(dtMin, DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE));
        LocalDate fin = LocalDate.parse(dtMax, DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE)).plusDays(1);
        String sql = "SELECT DATY, COUNT(DISTINCT ID) AS NOMBRE FROM VENTE_CPL "
                + "WHERE DATY >= ? AND DATY < ? GROUP BY DATY";

        try (PreparedStatement statement = c.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(debut));
            statement.setDate(2, java.sql.Date.valueOf(fin));
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    ventesParDate.put(result.getDate("DATY"), result.getInt("NOMBRE"));
                }
            }
        }

        Set<java.sql.Date> datesTraitees = new HashSet<>();
        for (Map.Entry<String, Map<String, List<CaJourDetailPourCalendrier>>> moisEntry : caMensuels.entrySet()) {
            Map<Integer, Integer> ventesParSemaine = new TreeMap<>();
            nombreVentesHebdoParMois.put(moisEntry.getKey(), ventesParSemaine);

            for (List<CaJourDetailPourCalendrier> detailsDuJour : moisEntry.getValue().values()) {
                if (detailsDuJour == null) {
                    continue;
                }

                for (CaJourDetailPourCalendrier detail : detailsDuJour) {
                    if (detail == null || detail.getDaty() == null || !datesTraitees.add(detail.getDaty())) {
                        continue;
                    }

                    int nombreVentes = ventesParDate.containsKey(detail.getDaty())
                            ? ventesParDate.get(detail.getDaty())
                            : 0;
                    int numeroSemaine = detail.getSemainemois();
                    int totalSemaine = ventesParSemaine.containsKey(numeroSemaine)
                            ? ventesParSemaine.get(numeroSemaine)
                            : 0;
                    ventesParSemaine.put(numeroSemaine, totalSemaine + nombreVentes);
                }
            }
        }
    }

    /**
     * Retourne le CA total d'un mois pour une semaine donnée.
     * Retourne zéro si ce mois ne contient pas cette semaine.
     */
    public double getMontantHebdomadaire(String mois, int numeroSemaine) {
        Map<Integer, Double> montantsParSemaine = caHebdoParMois.get(mois);
        if (montantsParSemaine == null) {
            return 0.0;
        }

        Double montant = montantsParSemaine.get(numeroSemaine);
        return montant == null ? 0.0 : montant;
    }

    public int getNombreVentesHebdomadaire(String mois, int numeroSemaine) {
        Map<Integer, Integer> ventesParSemaine = nombreVentesHebdoParMois.get(mois);
        if (ventesParSemaine == null) {
            return 0;
        }

        Integer nombreVentes = ventesParSemaine.get(numeroSemaine);
        return nombreVentes == null ? 0 : nombreVentes;
    }

    /**
     * Retourne la somme de toutes les semaines d'un mois.
     */
    public double getTotalHebdomadaire(String mois) {
        Map<Integer, Double> montantsParSemaine = caHebdoParMois.get(mois);
        if (montantsParSemaine == null) {
            return 0.0;
        }

        double totalMois = 0.0;
        for (Double montant : montantsParSemaine.values()) {
            if (montant != null) {
                totalMois += montant;
            }
        }
        return totalMois;
    }

//Données du 01/11 et 02/11 → groupe Novembre.    
    public HashMap<String, Map<String,List<CaJourDetailPourCalendrier>>> fusionParMois(HashMap<String, Vector> caJour) {
        HashMap<String, Map<String,List<CaJourDetailPourCalendrier>>> resultat = new LinkedHashMap<>();
        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE);
        for (String dateStr:listeDate) {

            Vector valeursJour = caJour.get(dateStr);
            if (valeursJour!=null){
                LocalDate date = LocalDate.parse(dateStr, inputFormat);

                String cleMois = date.getMonth().getDisplayName(TextStyle.FULL, Locale.FRANCE)
                        + " " + date.getYear();
                String cleJour = String.valueOf(date.getDayOfMonth());
                resultat.putIfAbsent(cleMois, new HashMap<>());
                resultat.get(cleMois).putIfAbsent(cleJour, new ArrayList<>());
                resultat.get(cleMois).get(cleJour).addAll(valeursJour);
            }
        }
        return resultat;
    }


//Si novembre contient 100 000 Ar et 200 000 Ar → total = 300 000 Ar, moyenne = 150 000 Ar.
    public void setTotal() {
        // total[0] - Montant Total
        // total[1] - Moyenne Total
        this.total = new HashMap<>();
        for (String dt : listeMois) {
            double montantTotal = 0;
            double moyenne = 0;
            int count = 0;
            Map<String, List<CaJourDetailPourCalendrier>> caJours = this.caMensuels.get(dt);
            for (Map.Entry<String, List<CaJourDetailPourCalendrier>> entry : caJours.entrySet()) {
                String cle = entry.getKey();
                List<CaJourDetailPourCalendrier> v = entry.getValue();
                if (v != null) {
                    for (Object o:v){
                        CaJourDetailPourCalendrier res = (CaJourDetailPourCalendrier) o;
                        montantTotal += res.getMontant();
                    }
                    count += v.size();
                }
            }
            moyenne += montantTotal / count;
            total.put(dt,new Double[]{montantTotal,moyenne});
        }
    }

    //Retourne HashMap<String, Double[]> : total["novembre 2026"] = [300000.0, 150000.0].
    public HashMap<String, Double[]> getTotal() {
        return total;
    }

    //["novembre 2026", "décembre 2026"]
    public String[] getListeMois() {
        return listeMois;
    }

    //setListeMois(new String[]{"janvier 2027"}) → remplace la liste.
    public void setListeMois(String[] listeMois) {
        this.listeMois = listeMois;
    }

    public CaJourDetailPourCalendrier [] getReservationByTime(int jour, String mois) throws Exception {
        System.out.println(mois+"  "+jour);
        List<CaJourDetailPourCalendrier> res = this.caMensuels.get(mois).get(String.valueOf(jour));
        if (res == null) {
            return null;
        }
        System.out.println(res.size());
        return res.toArray(new CaJourDetailPourCalendrier[]{});
    }

   



}