<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Acceso Seguro | SASVK</title>
    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&family=Poppins:wght@600;700&display=swap" rel="stylesheet" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css?v=20260218saas3" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css?v=20260218saas3" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/responsive-global.css?v=20260219r1" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/pages/css/login.css?v=20260218saas3" />
</head>
<body class="login-page">
    <div class="login-layout">
        <aside class="login-brand-panel">
            <h1>SASVK</h1>
            <p>Gestion de concreteras con experiencia SaaS moderna.</p>
        </aside>
        <div class="login-container">
            <div class="login-header">
                <h2>Iniciar sesion</h2>
                <p>Accede a tu panel de trabajo.</p>
            </div>
            <div class="login-body">
                <c:if test="${not empty error}">
                    <div class="error-message">${error}</div>
                </c:if>
                <form method="POST" action="${pageContext.request.contextPath}/autenticar">
                    <div class="form-group">
                        <label for="username">Usuario</label>
                        <input type="text" id="username" name="username" class="form-control" required autofocus>
                    </div>
                    <div class="form-group">
                        <label for="password">Contrasena</label>
                        <input type="password" id="password" name="password" class="form-control" required>
                    </div>
                    <button type="submit" class="btn-login">Entrar</button>
                </form>
            </div>
            <div class="login-footer">
                Sistema SASVK
            </div>
        </div>
    </div>
<script src="${pageContext.request.contextPath}/resources/js/app-unified.js?v=20260218saas3"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js?v=20260218saas3"></script>
</body>
</html>
