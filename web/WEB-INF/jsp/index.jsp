<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Acceso Seguro | SASVK</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css?v=20260218loginfix2" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css?v=20260218loginfix2" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/pages/css/index.css?v=20260218loginfix2" />
</head>
<body class="login-enterprise">
    <div class="login-visual-bg" aria-hidden="true">
        <span class="orb orb-a"></span>
        <span class="orb orb-b"></span>
        <span class="orb orb-c"></span>
        <span class="grid-overlay"></span>
    </div>

    <section class="left-section">
        <div class="left-content">
            <div class="brand-row">
                <img src="${pageContext.request.contextPath}/resources/logo.png" class="logo-img" alt="Logo SASVK">
                <div class="brand-copy">
                    <span class="brand-title">SASVK</span>
                    <span class="brand-subtitle">Plataforma Integral Concretera</span>
                </div>
            </div>

            <h1>Operación de concreto lista para escalar con control total.</h1>
            <p class="intro-copy">
                Ventas, producción, laboratorio, logística, compras, finanzas y BI en un solo entorno empresarial.
            </p>

            <div class="feature-grid">
                <article class="f-item"><i class="fa-solid fa-industry"></i> Flujo venta a remisión</article>
                <article class="f-item"><i class="fa-solid fa-flask-vial"></i> Aprobación de slump obligatoria</article>
                <article class="f-item"><i class="fa-solid fa-truck-moving"></i> Trazabilidad logística en ruta</article>
                <article class="f-item"><i class="fa-solid fa-chart-line"></i> KPIs e IA para decisión ejecutiva</article>
            </div>
        </div>
    </section>

    <section class="right-section">
        <div class="login-card">
            <header class="form-header">
                <span class="eyebrow">Acceso corporativo</span>
                <h2>Bienvenido</h2>
                <p>Ingresa con tu usuario autorizado para continuar.</p>
            </header>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">
                    <i class="fas fa-circle-exclamation"></i> ${error}
                </div>
            </c:if>

            <c:if test="${not empty mensaje}">
                <div class="alert alert-success">
                    <i class="fas fa-circle-check"></i> ${mensaje}
                </div>
            </c:if>

            <form method="POST" action="${pageContext.request.contextPath}/autenticar" novalidate>
                <div class="input-box">
                    <label for="usernameField">Usuario</label>
                    <input id="usernameField" type="text" name="username" placeholder="ej. admin_ventas" required autocomplete="username">
                    <i class="fas fa-user main-icon"></i>
                </div>

                <div class="input-box">
                    <label for="passInput">Contraseña</label>
                    <input type="password" name="password" id="passInput" placeholder="••••••••" required autocomplete="current-password">
                    <i class="fas fa-eye toggle-pass" id="toggleIcon" onclick="togglePassword()"></i>
                    <i class="fas fa-lock main-icon"></i>
                </div>

                <div class="helper-row">
                    <a href="#" aria-disabled="true">¿Olvidaste tu contraseña?</a>
                </div>

                <button type="submit" class="btn-submit">
                    Ingresar al Sistema <i class="fas fa-arrow-right"></i>
                </button>
            </form>

            <footer class="form-footer">
                ¿Problemas de acceso? <a href="#" aria-disabled="true">Contactar Soporte TI</a>
            </footer>
        </div>
    </section>

<script src="${pageContext.request.contextPath}/resources/js/app-unified.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/index.js"></script>
</body>
</html>

