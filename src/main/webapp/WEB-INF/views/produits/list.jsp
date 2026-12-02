
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Liste des produits</title>
</head>
<body>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<h1>Gestion des produits</h1>

<c:if test="${not empty sessionScope.flash}">
    <p style="color: green;">
        <c:out value="${sessionScope.flash}" />
    </p>
    <c:remove var="flash" scope="session" />
</c:if>

<c:if test="${not empty sessionScope.flashSucces}">
    <p style="color: green;">
        <c:out value="${sessionScope.flashSucces}" />
    </p>
    <c:remove var="flashSucces" scope="session" />
</c:if>

<c:if test="${not empty sessionScope.flashErreur}">
    <p style="color: red;">
        <c:out value="${sessionScope.flashErreur}" />
    </p>
    <c:remove var="flashErreur" scope="session" />
</c:if>

<a href="${ctx}/produits?action=new">Ajouter un produit</a>

<h2>Recherche et tri</h2>

<form action="${ctx}/produits" method="get">

    <label>Rechercher :</label>

    <input type="text"
           name="motCle"
           value="<c:out value='${motCle}'/>"
           placeholder="Nom ou description">

    <label>Trier par :</label>

    <select name="tri">
        <option value="nom" ${tri == 'nom' ? 'selected' : ''}>
            Nom
        </option>

        <option value="prix" ${tri == 'prix' ? 'selected' : ''}>
            Prix croissant
        </option>

        <option value="prix_desc" ${tri == 'prix_desc' ? 'selected' : ''}>
            Prix décroissant
        </option>

        <option value="stock" ${tri == 'stock' ? 'selected' : ''}>
            Stock
        </option>
    </select>

    <button type="submit">Rechercher</button>

    <a href="${ctx}/produits">Réinitialiser</a>

</form>

<br>

<c:choose>

    <c:when test="${empty produits}">
        <p>Aucun produit disponible.</p>
    </c:when>

    <c:otherwise>

        <table border="1" cellpadding="10" cellspacing="0">

            <tr>
                <th>ID</th>
                <th>Nom</th>
                <th>Description</th>
                <th>Prix</th>
                <th>Stock</th>
                <th>Actions</th>
            </tr>

            <c:forEach var="p" items="${produits}">

                <tr>

                    <td>
                        <c:out value="${p.id}" />
                    </td>

                    <td>
                        <c:out value="${p.nom}" />
                    </td>

                    <td>
                        <c:out value="${p.description}" />
                    </td>

                    <td>
                        <fmt:formatNumber value="${p.prix}"
                                          minFractionDigits="2"
                                          maxFractionDigits="2" />
                    </td>

                    <td>

                        <c:choose>

                            <c:when test="${p.stock == 0}">
                                <span style="color: red;">
                                    Rupture de stock
                                </span>
                            </c:when>

                            <c:otherwise>
                                <c:out value="${p.stock}" />
                            </c:otherwise>

                        </c:choose>

                    </td>

                    <td>

                        <a href="${ctx}/produits?action=edit&id=${p.id}">
                            Modifier
                        </a>

                        <form action="${ctx}/produits"
                              method="post"
                              style="display: inline;"
                              onsubmit="return confirm('Voulez-vous vraiment supprimer ce produit ?');">

                            <input type="hidden" name="action" value="delete">

                            <input type="hidden" name="id" value="${p.id}">

                            <button type="submit">Supprimer</button>

                        </form>

                        <c:choose>

                            <c:when test="${p.stock > 0}">

                                <form action="${ctx}/ventes"
                                      method="post"
                                      style="display: inline;">

                                    <input type="hidden"
                                           name="produitId"
                                           value="${p.id}">

                                    <input type="number"
                                           name="quantite"
                                           min="1"
                                           max="${p.stock}"
                                           value="1"
                                           required>

                                    <button type="submit">
                                        Vendre
                                    </button>

                                </form>

                            </c:when>

                            <c:otherwise>

                                <button type="button" disabled>
                                    Indisponible
                                </button>

                            </c:otherwise>

                        </c:choose>

                    </td>

                </tr>

            </c:forEach>

        </table>

    </c:otherwise>

</c:choose>

<br>
<br>

<a href="${ctx}/dashboard">Retour au Dashboard</a>

</body>
</html>
