# Parcours : comprendre le CA journalier puis créer le CA hebdomadaire

## Objectif

Suivre le chemin des données du CA journalier, de la base jusqu'à l'écran, puis réutiliser cette compréhension pour créer le CA hebdomadaire. Avancer dans l'ordre et coder soi-même après avoir répondu aux questions de chaque étape.

## 1. Partir de la page affichée

- [OKAY ] Lire `socobis-war/web/pages/vente/analyse/ca-calendrier-v2.jsp`.
- [OKAY] Repérer les paramètres envoyés par le formulaire et les dates calculées.
- [OKAY ] Repérer où la page crée `CaCalendrier` et quelles méthodes elle appelle.
- [ OKAY] Repérer comment les données et les totaux sont placés dans le tableau HTML.
- [OKAY ] Résumer le trajet : paramètres → logique Java → données → affichage.

## 2. Suivre la logique Java appelée par cette page

- OKAY[ ] Lire `socobis-ejb/src/java/vente/CaCalendrier.java`.
- [OKAY ] Comprendre, dans cet ordre :
  - le constructeur et l'ordre des traitements ;
  - `setReservations()` : comment les données sont lues ;
  - `fusionParMois()` : comment elles sont rangées par mois puis par jour ;
  - `setTotal()` : comment les montants sont additionnés ;
  - `getReservationByTime()` et les accesseurs utilisés par la JSP.
- [OKAY ] Lire `socobis-ejb/src/java/vente/CaJourDetailPourCalendrier.java` pour identifier les champs de chaque ligne de donnée.
- [OKAY ] Lire `socobis-ejb/src/java/utils/CalendarUtil.java` pour comprendre la période et les dates.
- [OKAY ] Dessiner le rangement des données avec un petit exemple : mois → jour → montants.

## 3. Vérifier la source dans PostgreSQL

- [OKAY ] Dans `psql`, utiliser `\d+ public.ca_jour_details_ca` pour lire les colonnes et la définition de la vue.
- [ OKAY] Comprendre quelle source fournit les montants et comment les données sont regroupées.
- [ OKAY] Repérer les règles d'exclusion ou de filtrage dans la définition SQL.
- [OKAY ] Comparer la définition de la base avec les scripts du dépôt, notamment :
  - `bdd/2025/socobis/2025-12-10-Fandresena.sql`
  - `bdd/2025/socobis/achat/2025-12-23_Bruel-2.sql`
  - `bdd-async/postgres/2026/2026-10/2026-10-20-15_00-aigledor0110-migration-vues-postgres.sql`
- [ ] Vérifier la définition réellement installée en base : elle fait foi si elle diffère des scripts.

## 4. Distinguer les deux chemins « journalier »

- [ ] Comprendre que `ca-calendrier-v2.jsp` utilise `CaCalendrier` et `CA_JOUR_DETAILS_CA` pour son tableau calendrier.
- [ ] Lire `socobis-ejb/src/java/vente/GrapheCaJournalier.java` séparément.
- [ ] Comprendre que `getDataChart()` lit `CA_JOURNALIER` pour fournir les données d'un graphique, sous la forme date → montant.
- [ ] Comprendre que `getDataChartCaMensuel()` lit `CA_MENSUEL` pour fournir les données d'un graphique, sous la forme mois → montant.
- [ ] Ne pas confondre ces méthodes de graphiques avec le chemin du tableau calendrier ; les réutiliser seulement si le CA hebdomadaire a aussi besoin d'un graphique.

## 5. Définir précisément ce que signifie « semaine »

- [ ] Choisir et noter la règle métier avant de coder : semaine du lundi au dimanche, autre découpage, semaine traversant deux mois/années, etc.
- [ ] Décider comment nommer une semaine dans l'écran et dans les données.
- [ ] Déterminer ce qui doit être affiché : total par semaine, détail par jour, moyenne, ou combinaison.
- [ ] Vérifier comment traiter une semaine sans vente et les périodes partielles au début ou à la fin.
- [ ] Comparer la règle choisie avec les champs de semaine disponibles dans `CA_JOUR_DETAILS_CA`, sans supposer qu'ils correspondent automatiquement à la règle voulue.

## 6. Concevoir le regroupement hebdomadaire avant l'implémentation

- [ ] Écrire sur papier un exemple de quelques journées réparties sur deux semaines.
- [ ] Décrire la clé qui identifiera chaque semaine et la valeur qui y sera rangée.
- [ ] Décrire comment plusieurs montants journaliers deviendront un total hebdomadaire.
- [ ] Identifier le niveau où le regroupement doit se faire (SQL ou Java) en le comparant au chemin journalier.
- [ ] Vérifier que les semaines qui traversent un mois ou une année ne sont ni coupées ni comptées deux fois.

## 7. Créer et vérifier le CA hebdomadaire

- [x] Entrée de menu « CA hebdomadaire » ajoutée dans `bdd/2025/socobis/achat/2025-12-23_Bruel.sql`.
- [x] Le lien du menu pointe vers `vente/analyse/ca-calendrier-v3.jsp` dans `bdd-async/2026/2026-04/2026-04-21.sql`.
- [x] Page créée : `socobis-war/web/pages/vente/analyse/ca-calendrier-v3.jsp`.
- [ ] Vérifier que le menu pointe vers la bonne page et que la page est accessible.
- [ ] Avant de modifier la page, expliquer le rôle prévu de chaque fichier et le trajet des données hebdomadaires.
- [ ] Implémenter soi-même le regroupement et l'affichage, en suivant le parcours compris plus haut.
- [ ] Tester des dates normales, une semaine chevauchant deux mois, une semaine chevauchant deux années, et une période sans données.
- [ ] Comparer quelques totaux affichés avec une requête SQL indépendante.

## Repères rapides

| Rôle | Fichier ou objet |
|---|---|
| Tableau CA journalier | `socobis-war/web/pages/vente/analyse/ca-calendrier-v2.jsp` |
| Organisation des données du calendrier | `socobis-ejb/src/java/vente/CaCalendrier.java` |
| Structure d'une ligne de détail | `socobis-ejb/src/java/vente/CaJourDetailPourCalendrier.java` |
| Calculs de dates | `socobis-ejb/src/java/utils/CalendarUtil.java` |
| Données des graphiques journalier/mensuel | `socobis-ejb/src/java/vente/GrapheCaJournalier.java` |
| Vue détaillée utilisée par le calendrier | `CA_JOUR_DETAILS_CA` |
| Vue journalière utilisée pour un graphique | `CA_JOURNALIER` |
| Vue mensuelle utilisée pour un graphique | `CA_MENSUEL` |





Les parties que j'ai modifier 
Bruel.sql : creation onglet et lien
2025-12-10-Fandresena.sql : creation view
Creation de ca-calendrier-v3.jsp :
GrapheCaJournalier.java



CaJourDetailPourCalendrier.java : Classe Java qui représente une ligne de CA_JOUR_DETAILS_CA. Elle contient toutes les valeurs d’un jour.

CalendarUtil.java : Calcule la période demandée avec les mois et années du formulaire.

CaCalendrier.java : Classe principale du calendrier. Elle demande les données SQL, les range par mois et par jour, puis calcule les totaux.

ca-calendrier-v2.jsp : Page affichée à l’utilisateur. Elle reçoit les paramètres, appelle CaCalendrier, puis construit les lignes et colonnes HTML.



CaCalendrier.java
calculerCaHebdomadaire() : additionne les montants des jours par mois + numéro semainemois. Il ne modifie pas les données journalières.
getListeSemaines() : retourne les numéros de semaine triés.
getMontantHebdomadaire(mois, semaine) : retourne le CA d’une semaine dans un mois.
getTotalHebdomadaire(mois) : retourne le total des semaines d’un mois.