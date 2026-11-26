<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Facturación</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/pages/css/modules/facturacion.css" />
</head>
<body>
<div class="content-area">
    <h2>Facturación y vínculo Nota/Remisión</h2>
    <table id="tablaFacturacionGlobal" class="display">
        <thead>
            <tr><th>ID Nota</th><th>Cliente</th><th>Total</th><th>Estatus</th><th>Planta</th></tr>
        </thead>
        <tbody>
            <c:forEach var="n" items="${ventasFacturables}">
                <tr>
                    <td>${n.id}</td><td>${n.nombreCliente}</td><td>${n.total}</td><td>${n.estadoVenta}</td><td>${n.plantaId}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
<script src="${pageContext.request.contextPath}/resources/js/app-unified.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/modules/facturacion.js"></script>
</body>
</html>

