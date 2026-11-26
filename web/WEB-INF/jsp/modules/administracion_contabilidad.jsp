<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Administración y Contabilidad</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/pages/css/modules/administracion_contabilidad.css" />
</head>
<body>
<div class="content-area">
    <h2>Concentrado de Pagos</h2>
    <table id="tablaAdeudos" class="display">
        <thead>
            <tr><th>ID</th><th>Cliente</th><th>Total</th><th>Estatus</th><th>Planta</th></tr>
        </thead>
        <tbody>
            <c:forEach var="n" items="${notasAdeudo}">
                <tr>
                    <td>${n.id}</td><td>${n.nombreCliente}</td><td>${n.total}</td><td>${n.estadoVenta}</td><td>${n.plantaId}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <h2>Registro de Remisiones</h2>
    <table id="tablaRemisionesConta" class="display">
        <thead>
            <tr><th>ID</th><th>Folio</th><th>Cliente ID</th><th>Nota Venta</th><th>Fecha</th></tr>
        </thead>
        <tbody>
            <c:forEach var="r" items="${remisiones}">
                <tr>
                    <td>${r.id}</td><td>${r.folio}</td><td>${r.clienteId}</td><td>${r.notaVentaId}</td><td>${r.fechaEntrega}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
<script src="${pageContext.request.contextPath}/resources/js/app-unified.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/modules/administracion_contabilidad.js"></script>
</body>
</html>

