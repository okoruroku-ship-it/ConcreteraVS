<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="sessionUser" value="${sessionScope.usuario}" />
<c:set var="rolActual" value="${not empty sessionUser ? sessionUser.rol : ''}" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<c:if test="${param.embed ne '1'}">
<div class="sidebar" id="sidebar">
    <button id="toggleSidebar" type="button" aria-label="Alternar menu"><i class="fa-solid fa-bars"></i></button>
    <h2>Navegacion</h2>
    <a class="sidebar-link sidebar-link-home" data-home-link="1" href="${ctx}/app?m=${homeModule}">
        <span class="sidebar-link-glyph"><i class="fa-solid fa-house"></i></span>
        <span class="sidebar-link-label">Inicio</span>
    </a>

    <c:choose>
        <c:when test="${rolActual eq 'ADMIN'}">
            <details class="sidebar-section section-admin-global" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Admin Global</span></summary>
                <div class="sidebar-section-links">
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=admin_dashboard"><span class="sidebar-link-glyph"><i class="fa-solid fa-gauge"></i></span><span class="sidebar-link-label">Dashboard</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=admin_pedidos"><span class="sidebar-link-glyph"><i class="fa-solid fa-clipboard-list"></i></span><span class="sidebar-link-label">Pedidos</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_clientes"><span class="sidebar-link-glyph"><i class="fa-solid fa-users"></i></span><span class="sidebar-link-label">Clientes</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_notaventa"><span class="sidebar-link-glyph"><i class="fa-solid fa-receipt"></i></span><span class="sidebar-link-label">Notas de venta</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_facturar"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice-dollar"></i></span><span class="sidebar-link-label">Facturar</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_usuarios"><span class="sidebar-link-glyph"><i class="fa-solid fa-user-shield"></i></span><span class="sidebar-link-label">Usuarios</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_concreteras"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-monster"></i></span><span class="sidebar-link-label">Concreteras</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_reportes"><span class="sidebar-link-glyph"><i class="fa-solid fa-chart-line"></i></span><span class="sidebar-link-label">Reportes</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_inventarios"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventarios</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_produccion"><span class="sidebar-link-glyph"><i class="fa-solid fa-industry"></i></span><span class="sidebar-link-label">Produccion</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=admin_flota"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-field"></i></span><span class="sidebar-link-label">Flota y CMMS</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_mantenimiento"><span class="sidebar-link-glyph"><i class="fa-solid fa-screwdriver-wrench"></i></span><span class="sidebar-link-label">Mantenimiento</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_carga_diesel"><span class="sidebar-link-glyph"><i class="fa-solid fa-gas-pump"></i></span><span class="sidebar-link-label">Carga de diesel</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=admin_rh"><span class="sidebar-link-glyph"><i class="fa-solid fa-people-group"></i></span><span class="sidebar-link-label">RH</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_biia"><span class="sidebar-link-glyph"><i class="fa-solid fa-brain"></i></span><span class="sidebar-link-label">BI e IA</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_control_agregados"><span class="sidebar-link-glyph"><i class="fa-solid fa-oil-can"></i></span><span class="sidebar-link-label">Control agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_rbac"><span class="sidebar-link-glyph"><i class="fa-solid fa-user-lock"></i></span><span class="sidebar-link-label">RBAC</span></a>
                </div>
            </details>
            <details class="sidebar-section section-ventas" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Sesion Venta</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=venta_clientes"><span class="sidebar-link-glyph"><i class="fa-solid fa-users"></i></span><span class="sidebar-link-label">Clientes</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_notaventa"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-signature"></i></span><span class="sidebar-link-label">Cotizaciones</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_formulas_precios_venta"><span class="sidebar-link-glyph"><i class="fa-solid fa-tags"></i></span><span class="sidebar-link-label">Lista de precios por resistencia</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_formulas_precios"><span class="sidebar-link-glyph"><i class="fa-solid fa-flask"></i></span><span class="sidebar-link-label">Lista de costos por resistencia</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_pagos"><span class="sidebar-link-glyph"><i class="fa-solid fa-money-bill-wave"></i></span><span class="sidebar-link-label">Pagos</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_ventas"><span class="sidebar-link-glyph"><i class="fa-solid fa-cart-shopping"></i></span><span class="sidebar-link-label">Ventas</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_facturar"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice-dollar"></i></span><span class="sidebar-link-label">Facturacion</span></a>
                </div>
            </details>
            <details class="sidebar-section section-finanzas" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Sesion Contaduria</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_notaventa"><span class="sidebar-link-glyph"><i class="fa-solid fa-receipt"></i></span><span class="sidebar-link-label">Notas de venta</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_facturar"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice-dollar"></i></span><span class="sidebar-link-label">Facturacion</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_concreteras"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-monster"></i></span><span class="sidebar-link-label">Mi concretera</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_inventarios"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventario almacen</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_agregados"><span class="sidebar-link-glyph"><i class="fa-solid fa-cubes-stacked"></i></span><span class="sidebar-link-label">Inventario agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_formulas_precios"><span class="sidebar-link-glyph"><i class="fa-solid fa-flask"></i></span><span class="sidebar-link-label">Config. precios por resistencia</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_formulas_precios_venta"><span class="sidebar-link-glyph"><i class="fa-solid fa-tags"></i></span><span class="sidebar-link-label">Lista de precios</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_personal"><span class="sidebar-link-glyph"><i class="fa-solid fa-id-badge"></i></span><span class="sidebar-link-label">Personal</span></a>
                    <c:choose>
                        <c:when test="${rolActual eq 'ADMINISTRACION'}">
                            <a class="sidebar-link" href="${ctx}/app?m=admin_mantenimiento"><span class="sidebar-link-glyph"><i class="fa-solid fa-screwdriver-wrench"></i></span><span class="sidebar-link-label">Bitacora de mantenimientos</span></a>
                            <a class="sidebar-link" href="${ctx}/app?m=admin_carga_diesel"><span class="sidebar-link-glyph"><i class="fa-solid fa-gas-pump"></i></span><span class="sidebar-link-label">Despacho de diesel</span></a>
                        </c:when>
                        <c:otherwise>
                            <a class="sidebar-link" href="${ctx}/app?m=contaduria_mantenimientos"><span class="sidebar-link-glyph"><i class="fa-solid fa-screwdriver-wrench"></i></span><span class="sidebar-link-label">Bitacora de mantenimientos</span></a>
                            <a class="sidebar-link" href="${ctx}/app?m=contaduria_carga_diesel"><span class="sidebar-link-glyph"><i class="fa-solid fa-gas-pump"></i></span><span class="sidebar-link-label">Despacho de diesel</span></a>
                        </c:otherwise>
                    </c:choose>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_consumo"><span class="sidebar-link-glyph"><i class="fa-solid fa-chart-column"></i></span><span class="sidebar-link-label">Consumo</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_control_agregados"><span class="sidebar-link-glyph"><i class="fa-solid fa-oil-can"></i></span><span class="sidebar-link-label">Control agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_adminconta"><span class="sidebar-link-glyph"><i class="fa-solid fa-scale-balanced"></i></span><span class="sidebar-link-label">Admin/Conta+</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_expedientes"><span class="sidebar-link-glyph"><i class="fa-solid fa-address-book"></i></span><span class="sidebar-link-label">Expedientes</span></a>
                </div>
            </details>
            <details class="sidebar-section section-compras" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Sesion Comprador</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_ordenes"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-import"></i></span><span class="sidebar-link-label">Ordenes</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_recepcion"><span class="sidebar-link-glyph"><i class="fa-solid fa-box-open"></i></span><span class="sidebar-link-label">Recepcion</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_flujo"><span class="sidebar-link-glyph"><i class="fa-solid fa-diagram-project"></i></span><span class="sidebar-link-label">Flujo Requisicion-OC</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_inventario"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventario</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_consumo"><span class="sidebar-link-glyph"><i class="fa-solid fa-chart-column"></i></span><span class="sidebar-link-label">Consumo</span></a>
                </div>
            </details>
            <details class="sidebar-section section-calidad" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Sesion Laboratorio</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=laboratorio_muestras"><span class="sidebar-link-glyph"><i class="fa-solid fa-vials"></i></span><span class="sidebar-link-label">Muestras</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=laboratorio_formulas"><span class="sidebar-link-glyph"><i class="fa-solid fa-flask"></i></span><span class="sidebar-link-label">Agregar resistencias</span></a>
                </div>
            </details>
            <details class="sidebar-section section-operacion" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Sesion Gerente</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_cronograma"><span class="sidebar-link-glyph"><i class="fa-solid fa-calendar-days"></i></span><span class="sidebar-link-label">Calendario de trabajo</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_entradas"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-circle-check"></i></span><span class="sidebar-link-label">Agregar agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_dosificacion"><span class="sidebar-link-glyph"><i class="fa-solid fa-scale-balanced"></i></span><span class="sidebar-link-label">Calculadora de resistencias</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_miconcretera"><span class="sidebar-link-glyph"><i class="fa-solid fa-building"></i></span><span class="sidebar-link-label">Mi concretera</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_inventario"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventario</span></a>
                </div>
            </details>
            <%-- Seccion desactivada por solicitud:
            <details class="sidebar-section section-ventas" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Logistica y Transversal</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_despacho"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-moving"></i></span><span class="sidebar-link-label">Logistica despacho</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_pod"><span class="sidebar-link-glyph"><i class="fa-solid fa-signature"></i></span><span class="sidebar-link-label">Logistica POD</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_devoluciones"><span class="sidebar-link-glyph"><i class="fa-solid fa-rotate-left"></i></span><span class="sidebar-link-label">Devoluciones</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_telemetria"><span class="sidebar-link-glyph"><i class="fa-solid fa-location-dot"></i></span><span class="sidebar-link-label">Telemetria</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=mod_inventario_mp"><span class="sidebar-link-glyph"><i class="fa-solid fa-cubes-stacked"></i></span><span class="sidebar-link-label">Inventario MP</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=mod_admin_conta"><span class="sidebar-link-glyph"><i class="fa-solid fa-scale-balanced"></i></span><span class="sidebar-link-label">Admin/Conta</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=mod_personal"><span class="sidebar-link-glyph"><i class="fa-solid fa-address-book"></i></span><span class="sidebar-link-label">Expedientes</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=mod_facturacion"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice"></i></span><span class="sidebar-link-label">Facturacion+</span></a>
                </div>
            </details>
            --%>
        </c:when>

        <c:when test="${rolActual eq 'VENTA'}">
            <details class="sidebar-section section-finanzas" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Ventas</span></summary>
                <div class="sidebar-section-links">
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=venta_dashboard"><span class="sidebar-link-glyph"><i class="fa-solid fa-gauge"></i></span><span class="sidebar-link-label">Dashboard</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_clientes"><span class="sidebar-link-glyph"><i class="fa-solid fa-users"></i></span><span class="sidebar-link-label">Clientes</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_notaventa"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-signature"></i></span><span class="sidebar-link-label">Cotizaciones</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_pagos"><span class="sidebar-link-glyph"><i class="fa-solid fa-money-bill-wave"></i></span><span class="sidebar-link-label">Pagos</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_ventas"><span class="sidebar-link-glyph"><i class="fa-solid fa-cart-shopping"></i></span><span class="sidebar-link-label">Ventas</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=venta_contratos"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-contract"></i></span><span class="sidebar-link-label">Precios y contratos</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=venta_crm"><span class="sidebar-link-glyph"><i class="fa-solid fa-funnel-dollar"></i></span><span class="sidebar-link-label">CRM pipeline</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=venta_portal"><span class="sidebar-link-glyph"><i class="fa-solid fa-user-gear"></i></span><span class="sidebar-link-label">Portal cliente</span></a> --%>
                </div>
            </details>
            <%-- <details class="sidebar-section" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Operacion</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_despacho"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-moving"></i></span><span class="sidebar-link-label">Agenda logistica</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_pod"><span class="sidebar-link-glyph"><i class="fa-solid fa-signature"></i></span><span class="sidebar-link-label">POD digital</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_devoluciones"><span class="sidebar-link-glyph"><i class="fa-solid fa-rotate-left"></i></span><span class="sidebar-link-label">Devoluciones</span></a>
                </div>
            </details> --%>
            <%-- <details class="sidebar-section" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Configuracion</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=mod_facturacion"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice"></i></span><span class="sidebar-link-label">Facturacion+</span></a>
                </div>
            </details> --%>
        </c:when>

        <c:when test="${rolActual eq 'CONTADURIA'}">
            <details class="sidebar-section section-operacion" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Finanzas</span></summary>
                <div class="sidebar-section-links">
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=contaduria_dashboard"><span class="sidebar-link-glyph"><i class="fa-solid fa-gauge"></i></span><span class="sidebar-link-label">Dashboard</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_notaventa"><span class="sidebar-link-glyph"><i class="fa-solid fa-receipt"></i></span><span class="sidebar-link-label">Notas de venta</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_facturar"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice-dollar"></i></span><span class="sidebar-link-label">Facturacion</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=contaduria_finanzas"><span class="sidebar-link-glyph"><i class="fa-solid fa-building-columns"></i></span><span class="sidebar-link-label">CxP/Bancos/Polizas</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=contaduria_presupuesto"><span class="sidebar-link-glyph"><i class="fa-solid fa-scale-balanced"></i></span><span class="sidebar-link-label">Presupuesto vs real</span></a> --%>
                </div>
            </details>
            <details class="sidebar-section section-configuracion" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Operacion</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_concreteras"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-monster"></i></span><span class="sidebar-link-label">Mi concretera</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_cronograma"><span class="sidebar-link-glyph"><i class="fa-solid fa-calendar-days"></i></span><span class="sidebar-link-label">Calendario de trabajo</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_entradas"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-circle-check"></i></span><span class="sidebar-link-label">Agregar agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_inventarios"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventario almacen</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_agregados"><span class="sidebar-link-glyph"><i class="fa-solid fa-cubes-stacked"></i></span><span class="sidebar-link-label">Inventario agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_formulas_precios"><span class="sidebar-link-glyph"><i class="fa-solid fa-flask"></i></span><span class="sidebar-link-label">Config. precios por resistencia</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_formulas_precios_venta"><span class="sidebar-link-glyph"><i class="fa-solid fa-tags"></i></span><span class="sidebar-link-label">Lista de precios</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_personal"><span class="sidebar-link-glyph"><i class="fa-solid fa-id-badge"></i></span><span class="sidebar-link-label">Personal</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_mantenimiento"><span class="sidebar-link-glyph"><i class="fa-solid fa-screwdriver-wrench"></i></span><span class="sidebar-link-label">Bitacora de mantenimientos</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_carga_diesel"><span class="sidebar-link-glyph"><i class="fa-solid fa-gas-pump"></i></span><span class="sidebar-link-label">Despacho de diesel</span></a>
                </div>
            </details>
            <details class="sidebar-section section-operacion" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Configuracion</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_expedientes"><span class="sidebar-link-glyph"><i class="fa-solid fa-address-book"></i></span><span class="sidebar-link-label">Expedientes</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=mod_facturacion"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice"></i></span><span class="sidebar-link-label">Facturacion+</span></a> --%>
                </div>
            </details>
        </c:when>

        <c:when test="${rolActual eq 'ADMINISTRACION'}">
            <details class="sidebar-section section-compras" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Operacion</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_concreteras"><span class="sidebar-link-glyph"><i class="fa-solid fa-building"></i></span><span class="sidebar-link-label">Mi concretera</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_produccion"><span class="sidebar-link-glyph"><i class="fa-solid fa-industry"></i></span><span class="sidebar-link-label">Remisiones</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_mantenimiento"><span class="sidebar-link-glyph"><i class="fa-solid fa-screwdriver-wrench"></i></span><span class="sidebar-link-label">Bitacora de mantenimientos</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=admin_carga_diesel"><span class="sidebar-link-glyph"><i class="fa-solid fa-gas-pump"></i></span><span class="sidebar-link-label">Despacho de diesel</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_inventarios"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventario almacen</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_agregados"><span class="sidebar-link-glyph"><i class="fa-solid fa-cubes-stacked"></i></span><span class="sidebar-link-label">Inventario agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=venta_formulas_precios_venta"><span class="sidebar-link-glyph"><i class="fa-solid fa-tags"></i></span><span class="sidebar-link-label">Lista de precios</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_personal"><span class="sidebar-link-glyph"><i class="fa-solid fa-id-badge"></i></span><span class="sidebar-link-label">Personal</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_expedientes"><span class="sidebar-link-glyph"><i class="fa-solid fa-address-book"></i></span><span class="sidebar-link-label">Expedientes</span></a>

                    <%-- Opciones ocultas por solicitud (ADMINISTRACION):
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_notaventa"><span class="sidebar-link-glyph"><i class="fa-solid fa-receipt"></i></span><span class="sidebar-link-label">Notas de venta</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_facturar"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-invoice-dollar"></i></span><span class="sidebar-link-label">Facturacion</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_consumo"><span class="sidebar-link-glyph"><i class="fa-solid fa-chart-column"></i></span><span class="sidebar-link-label">Consumo</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_control_agregados"><span class="sidebar-link-glyph"><i class="fa-solid fa-oil-can"></i></span><span class="sidebar-link-label">Control agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=contaduria_adminconta"><span class="sidebar-link-glyph"><i class="fa-solid fa-scale-balanced"></i></span><span class="sidebar-link-label">Admin/Conta+</span></a>
                    --%>
                </div>
            </details>
        </c:when>

        <c:when test="${rolActual eq 'COMPRADOR'}">
            <details class="sidebar-section section-inventario" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Compras</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_ordenes"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-import"></i></span><span class="sidebar-link-label">Ordenes</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_recepcion"><span class="sidebar-link-glyph"><i class="fa-solid fa-box-open"></i></span><span class="sidebar-link-label">Recepcion</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_flujo"><span class="sidebar-link-glyph"><i class="fa-solid fa-diagram-project"></i></span><span class="sidebar-link-label">Flujo Requisicion-OC</span></a>
                </div>
            </details>
            <details class="sidebar-section section-operacion" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Inventario</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_inventario"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventario</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=comprador_consumo"><span class="sidebar-link-glyph"><i class="fa-solid fa-chart-column"></i></span><span class="sidebar-link-label">Consumo</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=mod_inventario_mp"><span class="sidebar-link-glyph"><i class="fa-solid fa-cubes-stacked"></i></span><span class="sidebar-link-label">Inventario MP</span></a>
                </div>
            </details>
            <details class="sidebar-section section-calidad" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Operacion</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=logistica_despacho"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-moving"></i></span><span class="sidebar-link-label">Logistica despacho</span></a>
                </div>
            </details>
        </c:when>

        <c:when test="${rolActual eq 'LABORATORIO'}">
            <details class="sidebar-section section-inventario" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Calidad</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=laboratorio_muestras"><span class="sidebar-link-glyph"><i class="fa-solid fa-vials"></i></span><span class="sidebar-link-label">Muestras</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=laboratorio_noconformidad"><span class="sidebar-link-glyph"><i class="fa-solid fa-triangle-exclamation"></i></span><span class="sidebar-link-label">No conformidades</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=laboratorio_formulas"><span class="sidebar-link-glyph"><i class="fa-solid fa-flask"></i></span><span class="sidebar-link-label">Agregar resistencias</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=laboratorio_pruebas"><span class="sidebar-link-glyph"><i class="fa-solid fa-vials"></i></span><span class="sidebar-link-label">Pruebas</span></a> --%>
                </div>
            </details>
            <details class="sidebar-section section-operacion" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Inventario</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=mod_inventario_mp"><span class="sidebar-link-glyph"><i class="fa-solid fa-cubes-stacked"></i></span><span class="sidebar-link-label">Inventario de agregados</span></a>
                </div>
            </details>
        </c:when>

        <c:when test="${rolActual eq 'GERENTE_PRODUCCION' or rolActual eq 'GERENTE'}">
            <details class="sidebar-section section-inventario" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Operacion</span></summary>
                <div class="sidebar-section-links">
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=gerente_dashboard"><span class="sidebar-link-glyph"><i class="fa-solid fa-gauge"></i></span><span class="sidebar-link-label">Dashboard</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_cronograma"><span class="sidebar-link-glyph"><i class="fa-solid fa-calendar-days"></i></span><span class="sidebar-link-label">Calendario de trabajo</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=gerente_surtido"><span class="sidebar-link-glyph"><i class="fa-solid fa-industry"></i></span><span class="sidebar-link-label">Surtir produccion</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_entradas"><span class="sidebar-link-glyph"><i class="fa-solid fa-file-circle-check"></i></span><span class="sidebar-link-label">Agregar agregados</span></a>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_dosificacion"><span class="sidebar-link-glyph"><i class="fa-solid fa-scale-balanced"></i></span><span class="sidebar-link-label">Calculadora de resistencias</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=gerente_remisiones"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-fast"></i></span><span class="sidebar-link-label">Remisiones</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=gerente_unidades"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck"></i></span><span class="sidebar-link-label">Unidades</span></a> --%>
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_miconcretera"><span class="sidebar-link-glyph"><i class="fa-solid fa-building"></i></span><span class="sidebar-link-label">Mi concretera</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=logistica_despacho"><span class="sidebar-link-glyph"><i class="fa-solid fa-truck-moving"></i></span><span class="sidebar-link-label">Logistica despacho</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=logistica_pod"><span class="sidebar-link-glyph"><i class="fa-solid fa-signature"></i></span><span class="sidebar-link-label">POD digital</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=logistica_devoluciones"><span class="sidebar-link-glyph"><i class="fa-solid fa-rotate-left"></i></span><span class="sidebar-link-label">Devoluciones</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=logistica_telemetria"><span class="sidebar-link-glyph"><i class="fa-solid fa-location-dot"></i></span><span class="sidebar-link-label">Telemetria</span></a> --%>
                </div>
            </details>
            <details class="sidebar-section" open>
                <summary><i class="fa-solid fa-chevron-down"></i><span>Inventario y Personal</span></summary>
                <div class="sidebar-section-links">
                    <a class="sidebar-link" href="${ctx}/app?m=gerente_inventario"><span class="sidebar-link-glyph"><i class="fa-solid fa-boxes-stacked"></i></span><span class="sidebar-link-label">Inventario</span></a>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=gerente_personal"><span class="sidebar-link-glyph"><i class="fa-solid fa-id-badge"></i></span><span class="sidebar-link-label">Personal</span></a> --%>
                    <%-- <a class="sidebar-link" href="${ctx}/app?m=mod_inventario_mp"><span class="sidebar-link-glyph"><i class="fa-solid fa-cubes-stacked"></i></span><span class="sidebar-link-label">Inventario MP</span></a> --%>
                </div>
            </details>
        </c:when>
    </c:choose>

    <div class="sidebar-footer">
        <div class="sidebar-footer-card">
            <div class="sidebar-footer-status">
                <span class="sidebar-status-icon"><i class="fa-solid fa-shield-check"></i></span>
                <span class="sidebar-status-text">Sesion segura activa</span>
                <span class="sidebar-status-dot" aria-hidden="true"></span>
            </div>
            <a class="sidebar-link sidebar-link-logout" href="${ctx}/logout">
                <span class="sidebar-link-glyph"><i class="fa-solid fa-right-from-bracket"></i></span>
                <span class="sidebar-link-label">Cerrar sesion</span>
            </a>
        </div>
    </div>
</div>
</c:if>
