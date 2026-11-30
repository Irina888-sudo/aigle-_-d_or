But : Ajouter un CA mensuel 
 1- Comprendre le process de CA journalier
    -Table
    -page
    -Requete
    -Fonction

2- Ajout d'onglet CA mensuel
    - Modifier selon la base de donnee
    - Afficher dans l onglet
    
3- Creation SQL 
    - trouver la table et la requete
    - modifier jour en semaine 

4- Metier HahMap
    - Stocker par semaine dans hashmap
    - Faire un fonction
    - Somme par semaine 

5- Affichage simple
    -Sysout   

6- Affichage finale 
    -copie colle fichier d'affichage.jsp 
    -modification page 



# I-BASE DE DONNEES [OKAY]
Dans Bruel.sql [OKAY]
INSERT INTO MENUDYNAMIQUE (ID, LIBELLE, ICONE, HREF, RANG, NIVEAU, ID_PERE) VALUES ('MNDN00000001148', 'CA hebdomadaire', 'bar_chart', 'module.jsp?but=vente/ca/ca-calendrier-v3.jsp', 2, 3, 'MNDN000000010');

Dans 2026-04-21.sql [OKAY]
UPDATE menudynamique SET href = 'module.jsp?but=vente/analyse/ca-calendrier-v3.jsp' WHERE id = 'MNDN00000001148';


 # II-INTERFACE
    # 1-Creation de page D:\Documents\GitHub\aigle-_-d_or\socobis-war\web\pages\vente\analyse\ca-calendrier-v3.jsp [OKAY]
    Copie colle [OKAY]
    Modification 


    # 2-Logique metier
    CalendarUtil.java : programmation de tous les dates,Fournit des outils pour manipuler les dates
        -
    # 3-CaJourDetailPourCalendrier.java : correspond aux colonnes de la vue SQL CA_JOUR_DETAILS_CA, Contient les informations d'une journée
        - ou il y a la table 


    # 4-CaCalendrier.java : Organise les informations du calendrier
        -Ajout de fonction total par semaine


 # III-Les SQL
view : CA_JOUR_DETAILS_CA
2025-12-10-Fandresena.sql
 2025-12-23_Bruel-2.sql,
 2026-10-20-15_00-aigledor0110-migration-vues-postgres.sql,

# IV-la liste des jours : 
VENTE_CPL ;
VENTECPLJOUR ;
V_JOURS_2016_NOW.
JOURSEMAINE
CA_JOURNALIER ;
CA_JOURNALIER_UNION_GP ;
CA_JOUR_DETAILS_CA


# V- Breadcrumb
breadcrumb-dico.js 
Définit les textes affichés dans le fil d’Ariane pour ca-calendrier-v2













