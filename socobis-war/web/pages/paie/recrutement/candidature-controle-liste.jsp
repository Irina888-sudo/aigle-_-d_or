<%@page import="affichage.PageRecherche"%>
<%@page import="personnel.CandidatureDecision"%>

<% try{
    CandidatureDecision t = new CandidatureDecision();
    t.setNomTable("v_candidature_decision");

    String listeCrt[] = {"id","nom","prenom","offre","decision"};
    String listeInt[] = { };
    String libEntete[] = {"id","nom","prenom","offre","niveau_candidat","niveau_min","decision"};
    String libEnteteAffiche[] = {"ID","Nom","Pr&eacute;nom","Offre","Niveau candidat","Niveau minimum","D&eacute;cision"};

    PageRecherche pr = new PageRecherche(t, request, listeCrt, listeInt, 3, libEntete, libEntete.length);
    pr.setTitre("Contr&ocirc;le des candidatures");
    pr.setUtilisateur((user.UserEJB) session.getValue("u"));
    pr.setLien((String) session.getValue("lien"));
    pr.setApres("paie/recrutement/candidature-controle-liste.jsp");
    String[] colSomme = null;
    pr.creerObjetPage(libEntete, colSomme);

    String lienTableau[] = {pr.getLien() + "?but=paie/recrutement/candidature-fiche.jsp"};
    String colonneLien[] = {"id"};
    pr.getTableau().setLien(lienTableau);
    pr.getTableau().setColonneLien(colonneLien);
    pr.getTableau().setLibelleAffiche(libEnteteAffiche);
%>
<div class="content-wrapper">
    <section class="content-header"><h1><%= pr.getTitre() %></h1></section>
    <section class="content">
        <form action="<%=pr.getLien()%>?but=<%= pr.getApres() %>" method="post">
            <% out.println(pr.getFormu().getHtmlEnsemble()); %>
        </form>
        <% out.println(pr.getTableauRecap().getHtml()); %>
        <br>
        <% out.println(pr.getTableau().getHtml());
           out.println(pr.getBasPage()); %>
    </section>
</div>
<%
    }catch(Exception e){ e.printStackTrace(); out.println("<pre>Erreur : " + e.getMessage() + "</pre>"); }
%>
