<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Logística y Ventas</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/pages/css/modules/logistica_ventas.css" />
</head>
<body>
<div class="content-area">
    <h2>Agenda de Pedidos y Cronograma</h2>
    <table id="tablaLogisticaPedidos" class="display">
        <thead>
            <tr><th>ID</th><th>Cliente</th><th>Producto</th><th>Cantidad</th><th>Fecha</th><th>Estado</th></tr>
        </thead>
        <tbody>
            <c:forEach var="p" items="${listaPedidos}">
                <tr>
                    <td>${p.id}</td><td>${p.cliente}</td><td>${p.producto}</td><td>${p.cantidad}</td><td>${p.fecha}</td><td>${p.estado}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
<script src="${pageContext.request.contextPath}/resources/js/app-unified.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/modules/logistica_ventas.js"></script>
</body>
</html>

