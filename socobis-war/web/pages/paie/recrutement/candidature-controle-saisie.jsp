<%@page import="personnel.CandidatureControlee"%>
<%@ page import="user.*"%>
<%@ page import="bean.*"%>
<%@ page import="utilitaire.*"%>
<%@ page import="affichage.*"%>
<%
    CandidatureControlee t = new CandidatureControlee();
    String mapping = "personnel.CandidatureControlee",
           nomtable = "candidatures",
           apres = "paie/recrutement/candidature-controle-liste.jsp";
    PageInsert pi = new PageInsert(t, request, (user.UserEJB) session.getValue("u"));
    pi.setLien((String) session.getValue("lien"));
    pi.setTitre("Nouvelle candidature");
    String lien = (String) session.getValue("lien");
    pi.getFormu().getChamp("idcandidat").setLibelle("Candidat (id)");
    pi.getFormu().getChamp("idoffreemploie").setLibelle("Offre (id)");
    pi.preparerDataFormu();
%>
<div class="content-wrapper">
    <div class="row">
        <div class="col-md-3"></div>
        <div class="col-md-6">
            <div class="box-fiche"><div class="box">
                <h1 class="box-title"><%= pi.getTitre() %></h1>
                <form action="<%= lien %>?but=apresTarif.jsp" method="post">
                    <% out.println(pi.getFormu().getHtmlInsert()); %>
                    <div class="row"><div class="col-md-11">
                        <button class="btn btn-primary pull-right" name="Submit2" type="submit">Valider</button>
                    </div><br><br></div>
                    <input name="acte" type="hidden" id="acte" value="insert">
                    <input name="bute" type="hidden" id="bute" value="<%= apres %>">
                    <input name="classe" type="hidden" id="classe" value="<%= mapping %>">
                    <input name="nomtable" type="hidden" id="nomtable" value="<%= nomtable %>">
                </form>
            </div></div>
        </div>
    </div>
</div>