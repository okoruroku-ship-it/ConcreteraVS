<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SASVK</title>
    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&family=Nunito+Sans:wght@600;700;800&display=swap" rel="stylesheet" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app-unified.css?v=<%=System.currentTimeMillis()%>" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/responsive-global.css?v=<%=System.currentTimeMillis()%>" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/concrete-reference-theme.css?v=<%=System.currentTimeMillis()%>" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/modal-tailwind.css?v=<%=System.currentTimeMillis()%>" />
</head>
<c:set var="displayRoleLabel" value="${usuario.rol}" />
<c:set var="homeModule" value="${activeModule}" />
<c:choose>
    <c:when test="${usuario.rol eq 'GERENTE' or usuario.rol eq 'GERENTE_PRODUCCION'}">
        <c:set var="displayRoleLabel" value="DOSIFICADOR" />
        <c:set var="homeModule" value="gerente_miconcretera" />
    </c:when>
    <c:when test="${usuario.rol eq 'VENTA'}">
        <c:set var="displayRoleLabel" value="VENDEDOR" />
        <c:set var="homeModule" value="venta_clientes" />
    </c:when>
    <c:when test="${usuario.rol eq 'ADMINISTRACION'}">
        <c:set var="displayRoleLabel" value="LOGISTICA" />
        <c:set var="homeModule" value="contaduria_concreteras" />
    </c:when>
    <c:when test="${usuario.rol eq 'CONTADURIA'}">
        <c:set var="displayRoleLabel" value="ENCARGADO" />
        <c:set var="homeModule" value="contaduria_concreteras" />
    </c:when>
    <c:when test="${usuario.rol eq 'LABORATORIO'}">
        <c:set var="homeModule" value="laboratorio_muestras" />
    </c:when>
    <c:when test="${usuario.rol eq 'COMPRADOR'}">
        <c:set var="homeModule" value="comprador_ordenes" />
    </c:when>
    <c:when test="${usuario.rol eq 'ADMIN'}">
        <c:set var="homeModule" value="admin_clientes" />
    </c:when>
</c:choose>
<body data-active-module="${activeModule}" data-module-route="${moduleRoute}" data-ctx="${pageContext.request.contextPath}" data-role="${usuario.rol}">
<header class="header reference-topbar">
    <div class="topbar-left-cluster">
        <button type="button" class="shell-sidebar-toggle" id="shellSidebarToggle" aria-label="Abrir navegacion" aria-expanded="false">
            <i class="fa-solid fa-bars"></i>
        </button>
        <a class="reference-brand" href="${pageContext.request.contextPath}/app?m=${homeModule}">
            <span class="reference-brand-mark">
                <img src="${pageContext.request.contextPath}/resources/logo.png" alt="SASVK" />
            </span>
            <span class="reference-brand-copy">
                <strong>SASVK</strong>
                <small>Control operativo de planta</small>
            </span>
        </a>
    </div>
    <div class="topbar-center">
        <label class="top-search" for="globalSearchInput">
            <i class="fa-solid fa-magnifying-glass"></i>
            <input id="globalSearchInput" type="search" placeholder="Buscar en la plataforma..." />
            <span class="top-search-shortcut">Ctrl + K</span>
        </label>
    </div>
    <div class="topbar-right">
        <button type="button" class="top-icon-btn" data-user-action="theme" title="Apariencia">
            <i class="fa-solid fa-sun"></i>
        </button>
        <button type="button" class="top-icon-btn" data-user-action="history" title="Actividad reciente">
            <i class="fa-solid fa-clock-rotate-left"></i>
        </button>
        <button type="button" class="top-icon-btn" data-user-action="alerts" title="Notificaciones">
            <i class="fa-regular fa-bell"></i>
            <span class="icon-badge">3</span>
        </button>
        <div class="user-info" onclick="toggleUserDropdown(event)">
            <div class="user-avatar">
                <img src="${pageContext.request.contextPath}/resources/logo.png" alt="Perfil" class="avatar-img" />
                <span class="avatar-fallback">${usuario.nombreCompleto.charAt(0)}</span>
            </div>
            <div class="user-meta">
                <strong>${usuario.nombreCompleto}</strong>
                <small>${displayRoleLabel}</small>
            </div>
            <span class="user-brand-mark">SASVK</span>
            <span class="user-caret"><i class="fa-solid fa-chevron-down"></i></span>
        </div>
        <div id="userDropdown" class="user-dropdown">
            <a href="#" data-user-action="profile"><i class="fa-solid fa-id-badge"></i> Mi perfil</a>
            <a href="#" data-user-action="settings"><i class="fa-solid fa-gear"></i> Configuracion</a>
            <a href="#" data-user-action="theme"><i class="fa-solid fa-palette"></i> Apariencia</a>
            <a href="${pageContext.request.contextPath}/logout"><i class="fa-solid fa-right-from-bracket"></i> Cerrar sesion</a>
        </div>
    </div>
</header>
<div class="app-container app-reference-layout">
    <%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
    <button type="button" class="sidebar-drawer-backdrop" id="sidebarDrawerBackdrop" aria-label="Cerrar navegacion"></button>
    <div class="main-content" id="mainContent">
        <main class="content-area content-area-shell">
            <section class="module-hero" id="moduleHero">
                <div class="module-hero-main">
                    <span class="module-hero-icon" id="moduleHeroIcon"><i class="fa-solid fa-layer-group"></i></span>
                    <div>
                        <h1 id="moduleHeroTitle">Módulo</h1>
                        <p id="moduleHeroDesc">Gestión centralizada del módulo.</p>
                    </div>
                </div>
                <div class="module-hero-actions">
                    <button type="button" class="btn btn-primary" id="modulePrimaryAction"><i class="fa-solid fa-plus"></i> Nuevo</button>
                    <button type="button" class="btn" id="moduleSecondaryAction"><i class="fa-solid fa-file-export"></i> Exportar</button>
                </div>
            </section>
            <section id="appModuleRoot" class="spa-module-root"></section>
            <iframe
                id="legacyModuleFrame"
                title="Módulo"
                src="about:blank"
                class="module-frame">
            </iframe>
        </main>
    </div>
</div>
<aside id="settingsPanel" class="settings-panel" aria-hidden="true">
    <div class="settings-header">
        <h3><i class="fa-solid fa-sliders"></i> Configuración rápida</h3>
        <button type="button" class="settings-close" data-user-action="close-settings" title="Cerrar">
            <i class="fa-solid fa-xmark"></i>
        </button>
    </div>
    <div class="settings-body">
        <div class="settings-group">
            <span class="settings-label">Tema visual</span>
            <div class="settings-options">
                <button type="button" class="btn btn-sm" data-theme="default">Corporativo</button>
                <button type="button" class="btn btn-sm" data-theme="contrast">Alto contraste</button>
            </div>
        </div>
        <div class="settings-group">
            <span class="settings-label">Densidad</span>
            <div class="settings-options">
                <button type="button" class="btn btn-sm" data-density="comfortable">Cómoda</button>
                <button type="button" class="btn btn-sm" data-density="compact">Compacta</button>
            </div>
        </div>
        <div class="settings-group">
            <span class="settings-label">Preferencias</span>
            <label class="settings-switch">
                <input id="toggleGlass" type="checkbox" checked />
                <span>Efecto glass/blur</span>
            </label>
            <label class="settings-switch">
                <input id="toggleMotion" type="checkbox" checked />
                <span>Animaciones</span>
            </label>
        </div>
    </div>
</aside>
<div id="settingsBackdrop" class="settings-backdrop" data-user-action="close-settings"></div>
<script src="${pageContext.request.contextPath}/resources/js/app-unified.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<script src="${pageContext.request.contextPath}/resources/js/ui-modal.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/comprador/spa.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/contaduria/spa.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/venta/spa.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/laboratorio/spa.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/admin/spa.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/gerente/spa.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/pages/js/logistica/spa.js?v=<%=System.currentTimeMillis()%>"></script>
<script src="${pageContext.request.contextPath}/resources/js/app-shell.js?v=<%=System.currentTimeMillis()%>"></script>
</body>
</html>


