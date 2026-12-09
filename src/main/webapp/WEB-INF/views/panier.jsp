<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
    <title>Mon Panier</title>
</head>
<body>
    <h1>Mon Panier</h1>
    <c:if test="${not empty sessionScope.flash}">
        <p style="color: green; font-weight: bold;"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p style="color: red; font-weight: bold;"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>
    <c:choose>
        <c:when test="${empty lignes}">
            <p>Votre panier est vide.</p>
        </c:when>
        <c:otherwise>
            <table border="1" cellpadding="8" cellspacing="0">
                <thead>
                    <tr>
                        <th>Produit</th>
                        <th>Prix unitaire</th>
                        <th>Quantité</th>
                        <th>Sous-total</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="l" items="${lignes}">
                        <tr>
                            <td><c:out value="${l.produit.nom}"/></td>
                            <td><fmt:formatNumber value="${l.produit.prix}" type="currency" currencySymbol="DH"/></td>
                            <td><c:out value="${l.quantite}"/></td>
                            <td><fmt:formatNumber value="${l.sousTotal}" type="currency" currencySymbol="DH"/></td>
                            <td>
                                <form action="${ctx}/panier" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="retirer">
                                    <input type="hidden" name="produitId" value="${l.produit.id}">
                                    <button type="submit">Retirer</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
                <tfoot>
                    <tr>
                        <th colspan="3" style="text-align: right;">Total :</th>
                        <th colspan="2"><fmt:formatNumber value="${total}" type="currency" currencySymbol="DH"/></th>
                    </tr>
                </tfoot>
            </table>
            <br>
            <form action="${ctx}/panier" method="post">
                <input type="hidden" name="action" value="commander">
                <button type="submit">Commander</button>
            </form>
        </c:otherwise>
    </c:choose>
    <br>
    <a href="${ctx}/produits">Continuer mes achats</a>
</body>
</html>