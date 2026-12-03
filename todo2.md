# TODO — Créer l'onglet CA hebdomadaire

## Objectif

Créer un onglet **CA hebdomadaire** avec les mêmes filtres de période que le
CA journalier, mais avec un tableau où :

- les colonnes représentent les mois ;
- les lignes représentent les semaines numérotées dans chaque mois ;
- chaque cellule affiche la somme du CA des jours de cette semaine et de ce mois.

Exemple :

| Semaine | Novembre 2026 | Décembre 2026 |
|---|---:|---:|
| Semaine 1 | somme des jours de la semaine 1 | somme des jours de la semaine 1 |
| Semaine 2 | somme des jours de la semaine 2 | somme des jours de la semaine 2 |

## Choix de conception recommandé

Utiliser le champ `semainemois` déjà fourni par `CA_JOUR_DETAILS_CA`.
Cela signifie que la semaine est numérotée **à l'intérieur du mois**. Par
exemple, la semaine 1 de novembre et la semaine 1 de décembre sont deux groupes
différents.

Cette option s'intègre au tableau mensuel existant et évite de modifier les
vues SQL. Elle ne signifie pas nécessairement « lundi à dimanche » : le numéro
est calculé par la vue SQL existante. Vérifier cette règle avant de valider les
résultats.

## État actuel constaté

- Le menu `MNDN00000001148` pointe vers `vente/analyse/ca-calendrier-v3.jsp`.
- `ca-calendrier-v3.jsp` possède déjà le filtre de période et le titre CA
  hebdomadaire.
- La page affiche encore les jours `1–31` et appelle les données journalières.
- `CaJourDetailPourCalendrier` contient déjà `mois`, `annee`, `semainemois` et
  `montant`.
- `CaCalendrier` organise actuellement les données par mois puis par jour.
- Le champ `semaine` n'est pas encore utilisé.
- La méthode `getCaHebdomadaire(int jour, String mois)` actuelle renvoie encore
  les données journalières depuis `caMensuels` ; elle ne calcule pas un CA
  hebdomadaire.

## Étapes à réaliser

### 1. Vérifier la définition des semaines

**Fichier à consulter :**

- `bdd/2025/socobis/2025-12-10-Fandresena.sql`
- ou `bdd/2025/socobis/achat/2025-12-23_Bruel-2.sql`
- pour PostgreSQL, consulter aussi
  `bdd/postgres/2026/2026-10/2026-10-20/2026-10-20-15_00-aigledor0110-migration-vues-postgres.sql`

**À comprendre :**

- `CA_JOUR_DETAILS_CA` fournit une ligne par date ;
- `semainemois` donne le numéro de semaine du mois ;
- le montant est journalier ; il faut donc l'additionner pour obtenir le
  montant hebdomadaire.

**Résultat attendu :** confirmer que l'affichage demandé utilise les semaines
du mois (`semainemois`), et non des semaines ISO lundi-dimanche.

### 2. Ajouter un stockage hebdomadaire séparé dans `CaCalendrier`

**Fichier :**

- `socobis-ejb/src/java/vente/CaCalendrier.java`

**À ajouter près des champs existants :**

- une liste ordonnée des numéros de semaine, par exemple `listeSemaines` ;
- une structure des montants organisée par mois puis numéro de semaine, par
  exemple `caHebdoParMois`.

La structure doit représenter :

```text
caHebdoParMois
  "novembre 2026"
    semaine 1 -> 330000
    semaine 2 -> 415000
  "décembre 2026"
    semaine 1 -> 290000
```

Utiliser une structure ordonnée (`LinkedHashMap`) pour que les mois et semaines
restent dans l'ordre attendu dans le tableau.

**Important :** ne pas remplacer `caMensuels`, `fusionParMois()` ou `setTotal()`.
Ils sont utilisés par le CA journalier via `ca-calendrier-v2.jsp`.

### 3. Créer la méthode qui fait le regroupement et la somme

**Fichier :**

- `socobis-ejb/src/java/vente/CaCalendrier.java`

**Méthode recommandée :**

```text
calculerCaHebdomadaire()
```

**Type de retour recommandé :** `void`, si la méthode remplit les champs
`listeSemaines` et `caHebdoParMois` de l'objet `CaCalendrier`.

**Rôle :**

1. parcourir les données déjà chargées dans `reservations` ;
2. récupérer les objets `CaJourDetailPourCalendrier` de chaque `Vector` ;
3. construire la clé du mois avec son année, par exemple `"novembre 2026"` ;
4. lire `getSemainemois()` et `getMontant()` ;
5. ajouter le montant au total de ce mois et de cette semaine ;
6. garder les numéros de semaine dans l'ordre.

Formule conceptuelle :

```text
total(mois, semaine) =
    somme de montant pour toutes les dates de ce mois et de cette semaine
```

**Où l'appeler :** dans le constructeur de `CaCalendrier`, après
`setReservations(...)` et après `setCaMensuels()`. `setCaMensuels()` initialise
notamment `listeMois`, dont la logique hebdomadaire peut avoir besoin. L'appel
hebdomadaire doit rester distinct de `setTotal()`, qui sert au total journalier.

### 4. Garantir l'affichage des semaines à zéro

**Fichier :**

- `socobis-ejb/src/java/vente/CaCalendrier.java`

Dans `calculerCaHebdomadaire()`, créer la case du mois/semaine avec `0` avant
d'ajouter son montant. Ainsi, une semaine sans vente peut être affichée avec
zéro ou transformée en tiret dans la JSP.

La vue `CA_JOUR_DETAILS_CA` part du calendrier et fait une jointure externe sur
les ventes. Vérifier qu'elle retourne bien les dates sans vente avec un montant
à zéro pour la période choisie. Ces lignes permettent aussi d'identifier les
semaines sans chiffre d'affaires.

### 5. Créer les getters consommés par la JSP

**Fichier :**

- `socobis-ejb/src/java/vente/CaCalendrier.java`

**Méthodes recommandées :**

```text
getListeSemaines()
```

- Retourne la liste ordonnée des semaines présentes dans la période.
- Type de retour : `String[]` si les libellés sont par exemple `"Semaine 1"`,
  ou `int[]` si la JSP construit elle-même les libellés.

```text
getMontantHebdomadaire(String mois, int numeroSemaine)
```

- Retourne le montant total pour un mois et une semaine.
- Type de retour : `double`.
- Si la combinaison n'existe pas, retourne `0` afin que la JSP puisse afficher
  un tiret.

```text
getTotalHebdomadaire(String mois)
```

- Retourne la somme de toutes les semaines du mois.
- Type de retour : `double`.
- Sert uniquement si le tableau doit avoir une ligne « Total du mois ».

**À propos de la méthode existante `getCaHebdomadaire(int jour, String mois)` :**
elle renvoie actuellement une liste de détails journaliers et son paramètre
`jour` sert de clé dans la map journalière. Ne pas l'utiliser comme source du
tableau hebdomadaire. La remplacer seulement après avoir vérifié qu'elle n'est
pas appelée ailleurs. Le getter `getMontantHebdomadaire(mois, semaine)` est
plus explicite pour la JSP.

### 6. Remplacer les lignes journalières dans la JSP v3

**Fichier :**

- `socobis-war/web/pages/vente/analyse/ca-calendrier-v3.jsp`

**À conserver :**

- les filtres mois/année ;
- l'appel au constructeur `new CaCalendrier(...)` ;
- la liste des mois fournie par `getListeMois()` ;
- le style et le conteneur du tableau si souhaité.

**À remplacer dans le tableau :**

- l'en-tête « Jours » par « Semaines » ;
- la boucle `getJours()` / `listeJours` par une boucle sur
  `getListeSemaines()` ;
- l'appel à `getReservationByTime(jour, mois)` par
  `getMontantHebdomadaire(mois, numeroSemaine)` ;
- l'affichage du jour de la semaine par le libellé de la semaine et le montant
  agrégé.

Les variables actuelles `listeDate` représentent en réalité les mois
(`eta.getListeMois()`). Les renommer en `listeMois` rendra les boucles plus
faciles à comprendre.

**Totaux :** conserver une ligne « Total CA » par mois si elle est utile.
Retirer « CA JR MOYEN » ou la redéfinir comme moyenne hebdomadaire seulement si
cette information est demandée.

### 7. Ne pas modifier le calendrier journalier

**Fichier à préserver :**

- `socobis-war/web/pages/vente/analyse/ca-calendrier-v2.jsp`

La page hebdomadaire peut réutiliser le même objet `CaCalendrier`, mais ses
nouvelles données et méthodes doivent être ajoutées sans changer les méthodes
journalières existantes. Cela évite de casser l'onglet CA journalier.

### 8. Vérifier le résultat

Tester dans l'application avec :

1. un mois ayant plusieurs jours de vente dans une même semaine ;
2. une semaine sans vente ;
3. une période contenant plusieurs mois ;
4. un mois dont les jours couvrent toutes les semaines numérotées disponibles.

Pour chaque semaine, vérifier manuellement que :

```text
montant hebdomadaire affiché
  = somme des montants journaliers de ce mois et de cette semaine
```

Vérifier également que :

```text
somme des semaines d'un mois = total journalier du même mois
```

Enfin, compiler le projet et confirmer que l'onglet journalier fonctionne
toujours.

## Résumé du flux final

```text
CA_JOUR_DETAILS_CA
  fournit une ligne par date, avec semainemois et montant
        ↓
CaCalendrier.calculerCaHebdomadaire()
  regroupe par mois + semainemois et additionne les montants
        ↓
getListeSemaines() et getMontantHebdomadaire(mois, semaine)
  exposent les données calculées
        ↓
ca-calendrier-v3.jsp
  affiche les semaines en lignes et les mois en colonnes
```


Lister moi tous les pages que j'en ai besoin pour concevoir cette cahebdomadaire. 
Et reformuler moi le process dans un schema.txt








