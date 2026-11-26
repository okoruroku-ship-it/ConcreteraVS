<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Inventario de agregados</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/pages/css/modules/inventario_materia_prima.css" />
</head>
<body>
<div class="content-area">
    <h2>Inventario de agregados</h2>
    <table id="tablaInventarioMP" class="display">
        <thead>
            <tr>
                <c:choose>
                    <c:when test="${not empty listaAgregados}">
                        <th>ID</th><th>Tipo</th><th>Nombre</th><th>Cantidad</th><th>Unidad</th><th>Precio unitario</th><th>Precio total stock</th><th>Ultima actualizacion</th><th>Planta</th>
                    </c:when>
                    <c:otherwise>
                        <th>ID</th><th>Material</th><th>Cantidad</th><th>Ubicación</th><th>Planta</th>
                    </c:otherwise>
                </c:choose>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${not empty listaAgregados}">
                    <c:forEach var="a" items="${listaAgregados}">
                        <tr>
                            <td>${a.id}</td>
                            <td>${a.materialTipo}</td>
                            <td>${a.nombreEspecifico}</td>
                            <td>${a.cantidad}</td>
                            <td>${a.unidadMedida}</td>
                            <td>${a.precioUnitario}</td>
                            <td>${a.precioTotalStock}</td>
                            <td>${a.ultimaActualizacion}</td>
                            <td>${a.plantaId}</td>
                        </tr>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach var="i" items="${listaInventarios}">
                        <tr>
                            <td>${i.id}</td>
                            <td>${i.producto}</td>
                            <td>${i.cantidad}</td>
                            <td>${i.ubicacion}</td>
                            <td>${i.planta}</td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>
</div>
<script src="${pageContext.request.contextPath}/resources/js/app-unified.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/modules/inventario_materia_prima.js"></script>
</body>
</html>

