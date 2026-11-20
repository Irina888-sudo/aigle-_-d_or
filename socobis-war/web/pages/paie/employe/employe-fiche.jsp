    // Bloc 1 : on lit la vue des infos PERSONNELLES
    EmployePerso t = new EmployePerso();
    t.setNomTable("v_employe_perso");
    PageConsulte pc = new PageConsulte(t, request, (user.UserEJB) session.getValue("u"));
    String id = pc.getBase().getTuppleID();
    String lien = (String) session.getValue("lien");
    pc.setTitre("Informations personnelles");

    // Bloc 2 : titres lisibles
    pc.getChampByName("id").setLibelle("ID");
    pc.getChampByName("nom").setLibelle("Nom");
    pc.getChampByName("prenom").setLibelle("Pr&eacute;nom");
    pc.getChampByName("date_naissance").setLibelle("Date de naissance");
    pc.getChampByName("lieu_naissance_commune").setLibelle("Lieu de naissance");
    pc.getChampByName("sexe").setLibelle("Sexe");
    pc.getChampByName("numero_cin").setLibelle("N&deg; CIN");
    pc.getChampByName("date_cin").setLibelle("Date CIN");
    pc.getChampByName("nationalite").setLibelle("Nationalit&eacute;");
    pc.getChampByName("adresse").setLibelle("Adresse");
    pc.getChampByName("fokotany").setLibelle("Fokotany");
    pc.getChampByName("telephone").setLibelle("T&eacute;l&eacute;phone");
    pc.getChampByName("mail").setLibelle("Mail");
    pc.getChampByName("situation_matrimonial").setLibelle("Situation matrimoniale");
    pc.getChampByName("mere").setLibelle("M&egrave;re");
    pc.getChampByName("pere").setLibelle("P&egrave;re");