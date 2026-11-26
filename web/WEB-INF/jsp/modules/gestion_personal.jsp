<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Gestión de Personal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/pages/css/modules/gestion_personal.css" />
</head>
<body>
<div class="content-area">
    <h2>Expediente de Empleados</h2>
    <table id="tablaPersonalExpediente" class="display">
        <thead>
            <tr><th>ID</th><th>Nombre</th><th>Puesto</th><th>Planta</th><th>Fecha Ingreso</th><th>IMSS Alta</th></tr>
        </thead>
        <tbody>
            <c:forEach var="p" items="${listaPersonal}">
                <tr>
                    <td>${p.id}</td><td>${p.nombreCompleto}</td><td>${p.puesto}</td><td>${p.planta}</td><td>${p.fechaIngreso}</td><td>${p.fechaRegistro}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
<script src="${pageContext.request.contextPath}/resources/js/app-unified.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/modules/gestion_personal.js"></script>
</body>
</html>

