<%--
  Created by IntelliJ IDEA.
  User: tokiniaina_judicael
  Date: 11/04/2025
  Time: 10:45
  To change this template use File | Settings | File Templates.
--%>
<%@ page import="java.time.LocalDate" %>
<%@ page import="vente.CaCalendrier" %>
<%@ page import="utils.CalendarUtil" %>

<style>
    .ca-hebdo-page .table-container {
        max-width: 100%;
        max-height: 70vh;
        overflow-y: auto;
        overflow-x: auto;
        border: 1px solid #ccc;
        background: #fff;
    }

    .ca-hebdo-page table {
        border-collapse: collapse;
        width: 100%;
        min-width: 700px;
    }

    .ca-hebdo-page th,
    .ca-hebdo-page td {
        border: 1px solid #999;
        padding: 9px 12px;
        font-size: 13px;
    }

    .ca-hebdo-page thead th {
        background-color: #f2f2f2;
        text-align: center;
        position: sticky;
        top: 0;
        z-index: 3;
    }

    .ca-hebdo-page .semaine-col {
        text-align: center;
        position: sticky;
        left: 0;
        min-width: 150px;
        background: #f8f9fa;
        z-index: 2;
    }

    .ca-hebdo-page thead .semaine-col {
        z-index: 4;
    }

    .ca-hebdo-page .montant {
        text-align: right;
        white-space: nowrap;
    }

    .ca-hebdo-page tfoot th,
    .ca-hebdo-page tfoot td {
        background: #f2f2f2;
        font-weight: bold;
    }
</style>


<%
    try{
        String lien = (String) session.getAttribute("lien");
        LocalDate dtJour = LocalDate.now();
        int anneeCourante = dtJour.getYear();
        String moisDebutParam = request.getParameter("moisDebut");
        String anneeDebutParam = request.getParameter("anneeDebut");
        String moisFinParam = request.getParameter("moisFin");
        String anneeFinParam = request.getParameter("anneeFin");
        int moisDebut = moisDebutParam == null || moisDebutParam.trim().isEmpty() ? 1 : Integer.parseInt(moisDebutParam);
        int anneeDebut = anneeDebutParam == null || anneeDebutParam.trim().isEmpty() ? anneeCourante : Integer.parseInt(anneeDebutParam);
        int moisFin = moisFinParam == null || moisFinParam.trim().isEmpty() ? 12 : Integer.parseInt(moisFinParam);
        int anneeFin = anneeFinParam == null || anneeFinParam.trim().isEmpty() ? anneeCourante : Integer.parseInt(anneeFinParam);
        if (moisDebut < 1 || moisDebut > 12 || moisFin < 1 || moisFin > 12) {
            throw new IllegalArgumentException("Le mois doit être compris entre 1 et 12.");
        }
        if (anneeDebut > anneeFin || (anneeDebut == anneeFin && moisDebut > moisFin)) {
            throw new IllegalArgumentException("Le mois de début doit précéder le mois de fin.");
        }

        String debutEtFinDePeriode[]=CalendarUtil.getDebutFinAnnee(dtJour,String.valueOf(moisDebut),String.valueOf(anneeDebut),String.valueOf(moisFin),String.valueOf(anneeFin));
        CaCalendrier eta=new CaCalendrier(debutEtFinDePeriode[0],debutEtFinDePeriode[1]);
        String[] listeMois=eta.getListeMois();
        int[] listeSemaines = eta.getListeSemaines();
        String bute = "vente/analyse/ca-calendrier-v3.jsp";

        String[] mois = {
                "Janvier", "F&eacute;vrier", "Mars",
                "Avril", "Mai", "Juin",
                "Juillet", "Aout", "Septembre",
                "Octobre", "Novembre", "D&eacute;cembre"
        };
%>
<div class="content-wrapper ca-hebdo-page">
    <section class="content-header">
        <h1>Tableau du CA hebdomadaire</h1>
        
    </section>
    <div style="width: 100%;display: flex;justify-content: space-between;align-items: end">
        <form class="col-md-6 col-xs-12 nopadding" action="<%=lien%>?but=<%= bute %>" method="Get" style="border-radius: 8px;display: flex;align-items: end;">
            <div class="form-input col-md-4 col-xs-12 nopadding">
                <label class="input-label">Mois & Ann&eacute;e D&eacute;but</label>
                <span style="display: flex;gap: 2px">
                    <select class="form-control" name="moisDebut">
                        <% for (int i = 0; i < mois.length; i++) {
                            String isSelected = "";
                            if (moisDebut == i + 1){
                                isSelected = "selected";
                            }
                        %>
                            <option value="<%=i+1%>" <%=isSelected%>><%=mois[i]%></option>
                        <% } %>
                    </select>
                    <input class="form-control" type="number" name="anneeDebut" value="<%= anneeDebut %>">
                </span>
            </div>
            <div class="form-input col-md-4 col-xs-12">
                <label class="input-label">Mois & Anne Fin</label>
                <span style="display: flex;gap: 2px">
                    <select class="form-control" name="moisFin">
                        <% for (int i = 0; i < mois.length; i++) {
                            String isSelected = "";
                            if (moisFin == i + 1){
                                isSelected = "selected";
                            }
                        %>
                            <option value="<%=i+1%>" <%=isSelected%>><%=mois[i]%></option>
                        <% } %>
                    </select>
                    <input class="form-control" type="number" name="anneeFin" value="<%= anneeFin %>">
                </span>
            </div>
            <input type='hidden' value='<%=bute%>' name='but'>
            <div class="form-input col-md-4 col-xs-12">
                <button class="btn btn-primary btn-small" style="width: 70%;height: 32px;text-align: center" type="submit">Afficher</button>
            </div>
        </form>
    </div>

    <div class="table-container">
        <table class="table table-bordered">
            <thead>
            <tr>
                <th class="semaine-col">Semaine du mois</th>
                <% for (String moisAffiche : listeMois) { %>
                <th><%= moisAffiche.toUpperCase() %></th>
                <% } %>
                <th>Total période</th>
            </tr>
            </thead>
            <tbody>
            <% if (listeSemaines.length == 0) { %>
                <tr>
                    <td colspan="<%= listeMois.length + 2 %>">Aucune semaine disponible pour cette période.</td>
                </tr>
            <% } else {
                for (int numeroSemaine : listeSemaines) {
                    double totalSemaine = 0.0;
            %>
                <tr>
                    <th scope="row" class="semaine-col">Semaine <%= numeroSemaine %></th>
                    <% for (String moisAffiche : listeMois) {
                        double montant = eta.getMontantHebdomadaire(moisAffiche, numeroSemaine);
                        totalSemaine += montant;
                    %>
                    <td class="montant"><%= montant == 0.0 ? "-" : String.format("%,.2f", montant) %></td>
                    <% } %>
                    <td class="montant"><%= totalSemaine == 0.0 ? "-" : String.format("%,.2f", totalSemaine) %></td>
                </tr>
            <%  }
               } %>
            </tbody>
            <tfoot>
            <tr>
                <th class="semaine-col">TOTAL DU MOIS</th>
                <%
                    double totalPeriode = 0.0;
                    for (String moisAffiche : listeMois) {
                        double totalMois = eta.getTotalHebdomadaire(moisAffiche);
                        totalPeriode += totalMois;
                %>
                <td class="montant"><%= totalMois == 0.0 ? "-" : String.format("%,.2f", totalMois) %></td>
                <% } %>
                <td class="montant"><%= totalPeriode == 0.0 ? "-" : String.format("%,.2f", totalPeriode) %></td>
            </tr>
            </tfoot>
        </table>
    </div>

    <h3 style="margin: 20px 0 8px 0;">Nombre de ventes par semaine</h3>
    <div class="table-container">
        <table class="table table-bordered">
            <thead>
            <tr>
                <th class="semaine-col">Semaine du mois</th>
                <% for (String moisAffiche : listeMois) { %>
                <th><%= moisAffiche.toUpperCase() %></th>
                <% } %>
                <th>Total p&eacute;riode</th>
            </tr>
            </thead>
            <tbody>
            <% if (listeSemaines.length == 0) { %>
                <tr>
                    <td colspan="<%= listeMois.length + 2 %>">Aucune semaine disponible pour cette p&eacute;riode.</td>
                </tr>
            <% } else {
                for (int numeroSemaine : listeSemaines) {
                    int totalSemaineNb = 0;
            %>
                <tr>
                    <th scope="row" class="semaine-col">Semaine <%= numeroSemaine %></th>
                    <% for (String moisAffiche : listeMois) {
                        int nb = eta.getNbVenteHebdomadaire(moisAffiche, numeroSemaine);
                        totalSemaineNb += nb;
                    %>
                    <td class="montant"><%= nb == 0 ? "-" : String.valueOf(nb) %></td>
                    <% } %>
                    <td class="montant"><%= totalSemaineNb == 0 ? "-" : String.valueOf(totalSemaineNb) %></td>
                </tr>
            <%  }
               } %>
            </tbody>
            <tfoot>
            <tr>
                <th class="semaine-col">TOTAL DU MOIS</th>
                <%
                    int totalPeriodeNb = 0;
                    for (String moisAffiche : listeMois) {
                        int totalMoisNb = eta.getTotalNbVenteHebdomadaire(moisAffiche);
                        totalPeriodeNb += totalMoisNb;
                %>
                <td class="montant"><%= totalMoisNb == 0 ? "-" : String.valueOf(totalMoisNb) %></td>
                <% } %>
                <td class="montant"><%= totalPeriodeNb == 0 ? "-" : String.valueOf(totalPeriodeNb) %></td>
            </tr>
            </tfoot>
        </table>
    </div>
</div>

<%
    } catch (Exception e) {
        e.printStackTrace();
        out.println("<div class='alert alert-danger' role='alert'>Impossible de charger le chiffre d'affaires hebdomadaire. Vérifiez la période et la vue CA_JOUR_DETAILS_CA, puis consultez les logs du serveur.</div>");
    }
%>

