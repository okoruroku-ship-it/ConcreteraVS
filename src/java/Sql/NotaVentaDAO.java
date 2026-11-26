package Sql;

import Modelos.NotaVenta;
import Sql.Conexion;

import java.sql.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class NotaVentaDAO {

    Conexion conexion = new Conexion();

    private boolean resultSetTieneColumna(ResultSet rs, String columna) {
        try {
            ResultSetMetaData md = rs.getMetaData();
            int total = md.getColumnCount();
            for (int i = 1; i <= total; i++) {
                if (columna.equalsIgnoreCase(md.getColumnLabel(i)) || columna.equalsIgnoreCase(md.getColumnName(i))) {
                    return true;
                }
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    private boolean esCredito(String tipoPago) {
        if (tipoPago == null) {
            return false;
        }
        String normalizado = Normalizer.normalize(tipoPago.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return "credito".equalsIgnoreCase(normalizado);
    }

    private String resolverEstadoVentaPorTipoPago(String tipoPago) {
        if (esCredito(tipoPago)) {
            return "Pendiente para venta";
        }
        if (tipoPago != null && "contado".equalsIgnoreCase(tipoPago.trim())) {
            return "Venta finalizada y pagada";
        }
        return "Pendiente para venta";
    }

    private boolean tablaTieneColumna(String tabla, String columna) {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, columna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("WARN tablaTieneColumna notas_ventas: " + e.getMessage());
        }
        return false;
    }

   public List<NotaVenta> listar() {
    List<NotaVenta> lista = new ArrayList<>();
    // Usamos LEFT JOIN para que no se oculten notas si el cliente falla
    String sql = "SELECT n.*, IFNULL(c.nombre, 'Cliente no encontrado') AS nombreCliente "
               + "FROM notas_ventas n "
               + "LEFT JOIN clientes c ON n.cliente = c.id "
               + "ORDER BY n.fecha_registro DESC";

    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql); 
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            // USAR EL MAPEADOR QUE CORREGIMOS ANTES
            NotaVenta nv = mapearNotaVenta(rs);
            nv.setNombreCliente(rs.getString("nombreCliente")); 
            lista.add(nv);
        }
        System.out.println("DEBUG: Notas cargadas desde BD: " + lista.size()); // Mira tu consola de Java
    } catch (SQLException e) {
        System.err.println("Error en listar NotaVentaDAO: " + e.getMessage());
    }
    return lista;
}
public boolean insertarSimpleVenta(NotaVenta nv) throws SQLException {
    String sql = "INSERT INTO notas_ventas (cliente, fecha, tipo_pago, dias_credito, total, estatus, estado_venta, planta_id) "
               + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setInt(1, nv.getCliente());
        ps.setDate(2, new java.sql.Date(System.currentTimeMillis()));
        ps.setString(3, nv.getTipoPago());
        ps.setObject(4, nv.getDiasCredito());
        ps.setDouble(5, nv.getTotal());
        ps.setString(6, nv.getEstatus());
        ps.setString(7, nv.getEstadoVenta());
        ps.setInt(8, 1); // Planta por defecto
        
        return ps.executeUpdate() > 0;
    }
}
    public List<NotaVenta> listarPorEstadoPaginado(String estado, int page, int size) {
    List<NotaVenta> lista = new ArrayList<>();
    int offset = (page - 1) * size;

    // LEFT JOIN es vital aquÃƒÂ­ para no perder ventas si un cliente fue borrado
    String sql = "SELECT n.*, IFNULL(c.nombre, 'Cliente no registrado') AS nombreCliente "
               + "FROM notas_ventas n "
               + "LEFT JOIN clientes c ON n.cliente = c.id "
               + "WHERE n.estado_venta = ? "
               + "ORDER BY n.fecha_registro DESC "
               + "LIMIT ? OFFSET ?";

    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, estado);
        ps.setInt(2, size);
        ps.setInt(3, offset);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // Usamos el mapeador que ya tienes definido que maneja todos los campos
                NotaVenta nv = mapearNotaVenta(rs);
                // Asignamos el nombre del cliente obtenido del JOIN
                nv.setNombreCliente(rs.getString("nombreCliente"));
                lista.add(nv);
            }
        }
    } catch (SQLException e) {
        System.err.println("Error en listarPorEstadoPaginado: " + e.getMessage());
        e.printStackTrace();
    }
    return lista;
}

// AsegÃƒÂºrate de que contarPorEstado sea preciso
public int contarPorEstado(String estado) {
    String sql = "SELECT COUNT(*) FROM notas_ventas WHERE estado_venta = ?";
    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, estado);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
    } catch (SQLException e) {
        System.err.println("Error en contarPorEstado: " + e.getMessage());
    }
    return 0;
}

    // Listar cotizaciones pendientes para vendedor (estado 'Pendiente para venta')
    public List<NotaVenta> listarPendientesParaVenta() {
        List<NotaVenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM notas_ventas WHERE estado_venta = 'Pendiente para venta' ORDER BY fecha_registro DESC";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                NotaVenta nv = mapearNotaVenta(rs);
                lista.add(nv);
            }
        } catch (SQLException e) {
            System.err.println("Error en listarPendientesParaVenta NotaVentaDAO: " + e.getMessage());
        }
        return lista;
    }

    // Insertar detalle de nota de venta
    public boolean insertarDetalle(int notaId, int productoId, int cantidad, double precioUnitario) {
        String sql = "INSERT INTO nota_venta_detalle (nota_venta_id, producto_id, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, notaId);
            ps.setInt(2, productoId);
            ps.setInt(3, cantidad);
            ps.setDouble(4, precioUnitario);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en insertarDetalle NotaVentaDAO: " + e.getMessage());
            return false;
        }
    }
    // Insertar nueva nota y devolver id generado
    public int insertar(NotaVenta nv) {
        String sql = "INSERT INTO notas_ventas (cliente, fecha, total, estado_venta, tipo_pago, dias_credito, porcentaje_pagado, dias_restantes, planta_id, formula_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, nv.getCliente());
            ps.setDate(2, new java.sql.Date(nv.getFecha().getTime()));
            ps.setDouble(3, nv.getTotal());

            String tipoPago = nv.getTipoPago();
            ps.setString(4, resolverEstadoVentaPorTipoPago(tipoPago));
            ps.setString(5, tipoPago);

            if (esCredito(tipoPago)) {
                int diasCredito = nv.getDiasCredito() != null ? nv.getDiasCredito() : 30;
                int diasRestantes = nv.getDiasRestantes() != null ? nv.getDiasRestantes() : diasCredito;
                ps.setInt(6, diasCredito);
                ps.setDouble(7, nv.getPorcentajePagado());
                ps.setInt(8, diasRestantes);
            } else {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.INTEGER);
            }

            if (nv.getPlantaId() > 0) {
                ps.setInt(9, nv.getPlantaId());
            } else {
                ps.setNull(9, Types.INTEGER);
            }
            if (nv.getFormulaId() != null && nv.getFormulaId() > 0) {
                ps.setInt(10, nv.getFormulaId());
            } else {
                ps.setNull(10, Types.INTEGER);
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                return -1;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en insertar NotaVentaDAO: " + e.getMessage());
        }
        return -1;
    }
    // Obtener nota de venta por id
    public NotaVenta obtenerPorId(int id) {
        String sql = "SELECT * FROM notas_ventas WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearNotaVenta(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en obtenerPorId NotaVentaDAO: " + e.getMessage());
        }
        return null;
    }
    // Actualizar una nota de venta
    public boolean actualizar(NotaVenta nv) {
        String sql = "UPDATE notas_ventas SET cliente=?, fecha=?, total=?, estado_venta=?, tipo_pago=?, dias_credito=?, porcentaje_pagado=?, dias_restantes=?, formula_id=? WHERE id=?";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nv.getCliente());
            ps.setDate(2, new java.sql.Date(nv.getFecha().getTime()));
            ps.setDouble(3, nv.getTotal());

            String estadoVenta = nv.getEstadoVenta();
            if (estadoVenta == null || estadoVenta.trim().isEmpty() || "Estado desconocido".equalsIgnoreCase(estadoVenta.trim())) {
                estadoVenta = resolverEstadoVentaPorTipoPago(nv.getTipoPago());
            }
            ps.setString(4, estadoVenta);
            ps.setString(5, nv.getTipoPago());

            if (esCredito(nv.getTipoPago())) {
                int diasCredito = nv.getDiasCredito() != null ? nv.getDiasCredito() : 30;
                int diasRestantes = nv.getDiasRestantes() != null ? nv.getDiasRestantes() : diasCredito;
                ps.setInt(6, diasCredito);
                ps.setDouble(7, nv.getPorcentajePagado());
                ps.setInt(8, diasRestantes);
            } else {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.INTEGER);
            }

            if (nv.getFormulaId() != null && nv.getFormulaId() > 0) {
                ps.setInt(9, nv.getFormulaId());
            } else {
                ps.setNull(9, Types.INTEGER);
            }
            ps.setInt(10, nv.getId());

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizar NotaVentaDAO: " + e.getMessage());
            return false;
        }
    }
    // Eliminar una nota de venta por id
    public boolean eliminar(int id) {
        String sql = "DELETE FROM notas_ventas WHERE id=?";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error en eliminar NotaVentaDAO: " + e.getMessage());
            return false;
        }
    }
    // Insertar solo el total en una nota de venta (versiÃƒÂ³n simplificada)

    public boolean insertarTotal(double total) {
        String sql = "INSERT INTO notas_ventas (total) VALUES (?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, total);
            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error en insertarTotal NotaVentaDAO: " + e.getMessage());
            return false;
        }
    }

    public List<NotaVenta> obtenerNotasConSaldoPendiente() {
        List<NotaVenta> lista = new ArrayList<>();

        String sql = "SELECT n.*, c.nombre AS nombreCliente, "
                + "(n.total - IFNULL((SELECT SUM(monto) FROM pagos WHERE nota_venta_id = n.id), 0)) AS saldoPendiente "
                + "FROM notas_ventas n "
                + "JOIN clientes c ON n.cliente = c.id "
                + "WHERE (n.total - IFNULL((SELECT SUM(monto) FROM pagos WHERE nota_venta_id = n.id), 0)) > 0 "
                + "ORDER BY n.fecha DESC";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                NotaVenta nota = new NotaVenta();
                nota.setId(rs.getInt("id"));
                nota.setCliente(rs.getInt("cliente"));
                nota.setNombreCliente(rs.getString("nombreCliente"));
                nota.setFecha(rs.getDate("fecha"));
                nota.setTotal(rs.getDouble("total"));
                nota.setPlantaId(rs.getInt("planta_id"));
                nota.setTipoPago(rs.getString("tipo_pago"));
                nota.setEstadoVenta(rs.getString("estado_venta"));

                double totalPagado = rs.getDouble("total") - rs.getDouble("saldoPendiente");
                nota.setTotalPagado(totalPagado);

                lista.add(nota);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener notas con saldo pendiente: " + e.getMessage());
        }

        return lista;
    }

    public List<NotaVenta> obtenerVentasConcretadas() {
        List<NotaVenta> lista = new ArrayList<>();
        String sql = "SELECT n.*, c.nombre AS nombreCliente FROM notas_ventas n "
                + "JOIN clientes c ON n.cliente = c.id "
                + "WHERE n.estado_venta = 'completada' "
                + "ORDER BY n.fecha DESC";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NotaVenta nv = mapearNotaVenta(rs);
                    nv.setNombreCliente(rs.getString("nombreCliente"));
                    lista.add(nv);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en obtenerVentasConcretadas NotaVentaDAO: " + e.getMessage());
        }
        return lista;
    }

    public List<NotaVenta> listarParaFacturar(String estado, String fechaInicio, String fechaFin, int pagina) {
        List<NotaVenta> lista = new ArrayList<>();
        int size = 10; // TamaÃƒÂ±o de pÃƒÂ¡gina por defecto
        int offset = (pagina - 1) * size;

        // ConstrucciÃƒÂ³n dinÃƒÂ¡mica de la consulta SQL
        StringBuilder sql = new StringBuilder(
                "SELECT n.*, c.nombre AS nombreCliente FROM notas_ventas n "
                + "JOIN clientes c ON n.cliente = c.id WHERE 1=1");

        // Lista de parÃƒÂ¡metros para la consulta preparada
        List<Object> parametros = new ArrayList<>();

        // Filtro por estado
        if (estado != null && !estado.isEmpty() && !estado.equalsIgnoreCase("all")) {
            sql.append(" AND n.estado_venta = ?");
            parametros.add(estado);
        }

        // Filtro por fecha de inicio
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append(" AND n.fecha >= ?");
            parametros.add(fechaInicio);
        }

        // Filtro por fecha de fin
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append(" AND n.fecha <= ?");
            parametros.add(fechaFin);
        }

        // OrdenaciÃƒÂ³n y paginaciÃƒÂ³n
        sql.append(" ORDER BY n.fecha_registro DESC LIMIT ? OFFSET ?");
        parametros.add(size);
        parametros.add(offset);

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {

            // Asignar parÃƒÂ¡metros dinÃƒÂ¡micos
            for (int i = 0; i < parametros.size(); i++) {
                Object param = parametros.get(i);
                if (param instanceof String) {
                    ps.setString(i + 1, (String) param);
                } else if (param instanceof Integer) {
                    ps.setInt(i + 1, (Integer) param);
                } else if (param instanceof Date) {
                    ps.setDate(i + 1, new java.sql.Date(((Date) param).getTime()));
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NotaVenta nv = mapearNotaVenta(rs);
                    nv.setNombreCliente(rs.getString("nombreCliente"));
                    lista.add(nv);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en listarParaFacturar NotaVentaDAO: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }
public boolean insertarCompleto(NotaVenta nv) throws SQLException {
    String sql = "INSERT INTO notas_ventas (id_for, cliente, fecha, tipo_pago, dias_credito, total, estatus, estado_venta, autorizada_por_vendedor, aceptada_por_gerente, porcentaje_pagado, dias_restantes, planta_id, formula_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setObject(1, nv.getIdFor());
        ps.setInt(2, nv.getCliente());
        ps.setDate(3, new java.sql.Date(nv.getFecha() != null ? nv.getFecha().getTime() : System.currentTimeMillis()));
        ps.setString(4, nv.getTipoPago());
        ps.setObject(5, nv.getDiasCredito());
        ps.setDouble(6, nv.getTotal());
        
        // NormalizaciÃƒÂ³n de ENUM 'estatus' para evitar Error 500
        String est = nv.getEstatus();
        if (est == null || est.isEmpty()) est = "CotizaciÃƒÂ³n";
        ps.setString(7, est);
        
        ps.setString(8, nv.getEstadoVenta());
        ps.setInt(9, nv.isAutorizadaPorVendedor() ? 1 : 0);
        ps.setInt(10, nv.isAceptadaPorGerente() ? 1 : 0);
        ps.setDouble(11, nv.getPorcentajePagado());
        ps.setObject(12, nv.getDiasRestantes());
        ps.setInt(13, nv.getPlantaId());
        ps.setObject(14, nv.getFormulaId());
        
        return ps.executeUpdate() > 0;
    }
}

public int insertarVentaFormula(NotaVenta nv) throws SQLException {
    boolean cIdFor = tablaTieneColumna("notas_ventas", "id_for");
    boolean cCliente = tablaTieneColumna("notas_ventas", "cliente");
    boolean cClienteId = tablaTieneColumna("notas_ventas", "cliente_id");
    boolean cFecha = tablaTieneColumna("notas_ventas", "fecha");
    boolean cTipoPago = tablaTieneColumna("notas_ventas", "tipo_pago");
    boolean cDiasCredito = tablaTieneColumna("notas_ventas", "dias_credito");
    boolean cTotal = tablaTieneColumna("notas_ventas", "total");
    boolean cEstatus = tablaTieneColumna("notas_ventas", "estatus");
    boolean cEstadoVenta = tablaTieneColumna("notas_ventas", "estado_venta");
    boolean cAutVend = tablaTieneColumna("notas_ventas", "autorizada_por_vendedor");
    boolean cAceGer = tablaTieneColumna("notas_ventas", "aceptada_por_gerente");
    boolean cPctPagado = tablaTieneColumna("notas_ventas", "porcentaje_pagado");
    boolean cDiasRest = tablaTieneColumna("notas_ventas", "dias_restantes");
    boolean cDiasRestCred = tablaTieneColumna("notas_ventas", "dias_restantes_credito");
    boolean cPlanta = tablaTieneColumna("notas_ventas", "planta_id");
    boolean cFormula = tablaTieneColumna("notas_ventas", "formula_id");
    boolean cOrigen = tablaTieneColumna("notas_ventas", "origen_cotizacion");
    boolean cVol = tablaTieneColumna("notas_ventas", "volumen_m3");
    boolean cUbic = tablaTieneColumna("notas_ventas", "ubicacion_suministro");
    boolean cFechaSum = tablaTieneColumna("notas_ventas", "fecha_suministro");
    boolean cFechaProg = tablaTieneColumna("notas_ventas", "fecha_programada_surtir");
    boolean cClausPago = tablaTieneColumna("notas_ventas", "clausulas_pago");
    boolean cClausSum = tablaTieneColumna("notas_ventas", "clausulas_suministro");

    StringBuilder cols = new StringBuilder();
    StringBuilder vals = new StringBuilder();
    java.util.function.Consumer<String> addCol = (c) -> {
        if (cols.length() > 0) { cols.append(", "); vals.append(", "); }
        cols.append(c); vals.append("?");
    };

    if (cIdFor) addCol.accept("id_for");
    if (cCliente) addCol.accept("cliente");
    if (cClienteId) addCol.accept("cliente_id");
    if (cFecha) addCol.accept("fecha");
    if (cTipoPago) addCol.accept("tipo_pago");
    if (cDiasCredito) addCol.accept("dias_credito");
    if (cTotal) addCol.accept("total");
    if (cEstatus) addCol.accept("estatus");
    if (cEstadoVenta) addCol.accept("estado_venta");
    if (cAutVend) addCol.accept("autorizada_por_vendedor");
    if (cAceGer) addCol.accept("aceptada_por_gerente");
    if (cPctPagado) addCol.accept("porcentaje_pagado");
    if (cDiasRest) addCol.accept("dias_restantes");
    if (cDiasRestCred) addCol.accept("dias_restantes_credito");
    if (cPlanta) addCol.accept("planta_id");
    if (cFormula) addCol.accept("formula_id");
    if (cOrigen) addCol.accept("origen_cotizacion");
    if (cVol) addCol.accept("volumen_m3");
    if (cUbic) addCol.accept("ubicacion_suministro");
    if (cFechaSum) addCol.accept("fecha_suministro");
    if (cFechaProg) addCol.accept("fecha_programada_surtir");
    if (cClausPago) addCol.accept("clausulas_pago");
    if (cClausSum) addCol.accept("clausulas_suministro");

    if (cols.length() == 0) {
        throw new SQLException("No hay columnas disponibles en notas_ventas para insertar");
    }

    String sql = "INSERT INTO notas_ventas (" + cols + ") VALUES (" + vals + ")";
    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
        int i = 1;
        if (cIdFor) ps.setObject(i++, nv.getIdFor());
        if (cCliente) ps.setInt(i++, nv.getCliente());
        if (cClienteId) ps.setInt(i++, nv.getCliente());
        if (cFecha) ps.setDate(i++, new java.sql.Date(nv.getFecha() != null ? nv.getFecha().getTime() : System.currentTimeMillis()));
        if (cTipoPago) ps.setString(i++, nv.getTipoPago() != null ? nv.getTipoPago() : "Contado");
        if (cDiasCredito) ps.setObject(i++, nv.getDiasCredito());
        if (cTotal) ps.setDouble(i++, nv.getTotal());
        if (cEstatus) ps.setString(i++, (nv.getEstatus() == null || nv.getEstatus().isEmpty()) ? "Suministrada" : nv.getEstatus());
        if (cEstadoVenta) ps.setString(i++, (nv.getEstadoVenta() == null || nv.getEstadoVenta().isEmpty()) ? "Venta finalizada y pagada" : nv.getEstadoVenta());
        if (cAutVend) ps.setInt(i++, nv.isAutorizadaPorVendedor() ? 1 : 0);
        if (cAceGer) ps.setInt(i++, nv.isAceptadaPorGerente() ? 1 : 0);
        if (cPctPagado) ps.setDouble(i++, nv.getPorcentajePagado());
        if (cDiasRest) ps.setObject(i++, nv.getDiasRestantes());
        if (cDiasRestCred) ps.setObject(i++, nv.getDiasRestantes());
        if (cPlanta) {
            if (nv.getPlantaId() > 0) ps.setInt(i++, nv.getPlantaId()); else ps.setNull(i++, Types.INTEGER);
        }
        if (cFormula) ps.setObject(i++, nv.getFormulaId());
        if (cOrigen) ps.setString(i++, nv.getOrigenCotizacion() != null ? nv.getOrigenCotizacion() : "formula");
        if (cVol) ps.setObject(i++, nv.getVolumenM3());
        if (cUbic) ps.setString(i++, nv.getUbicacionSuministro());
        if (cFechaSum) {
            if (nv.getFechaSuministro() != null) ps.setDate(i++, new java.sql.Date(nv.getFechaSuministro().getTime()));
            else ps.setNull(i++, Types.DATE);
        }
        if (cFechaProg) {
            if (nv.getFechaProgramadaSurtir() != null) ps.setTimestamp(i++, nv.getFechaProgramadaSurtir());
            else ps.setNull(i++, Types.TIMESTAMP);
        }
        if (cClausPago) ps.setString(i++, nv.getClausulasPago());
        if (cClausSum) ps.setString(i++, nv.getClausulasSuministro());

        int filas = ps.executeUpdate();
        if (filas <= 0) return -1;
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) return rs.getInt(1);
        }
    } catch (SQLException e) {
        System.err.println("Error insertarVentaFormula NotaVentaDAO: " + e.getMessage());
        throw e;
    }
    return -1;
}

public boolean marcarComoFacturadaPrefactura(int notaId) {
    String updNota = "UPDATE notas_ventas SET estado_venta = 'Facturada', estatus = 'Facturada', fc_requerido = 1 WHERE id = ?";
    String insEvento = "INSERT INTO cfdi_eventos (nota_venta_id, tipo_evento, uuid, estatus, mensaje, fecha_evento) VALUES (?, 'TIMBRADO_LOCAL', ?, 'TIMBRADA_LOCAL', ?, NOW())";
    String upsertFactura = "INSERT INTO facturacion_remision (nota_venta_id, remision_id, numero_factura, fc_validado) VALUES (?, ?, ?, 1) "
            + "ON DUPLICATE KEY UPDATE numero_factura = VALUES(numero_factura), fc_validado = VALUES(fc_validado)";
    String selRemision = "SELECT id FROM remisiones WHERE nota_venta_id = ? ORDER BY id DESC LIMIT 1";
    try (Connection con = conexion.getDataSource().getConnection()) {
        con.setAutoCommit(false);
        try {
            String serie = "A";
            String folio = String.valueOf(100000 + notaId);
            String uuid = java.util.UUID.randomUUID().toString().toUpperCase();
            String numeroFactura = serie + "-" + folio;
            String selloDigital = java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase();
            String selloSAT = java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase();
            String mensajeSAT = "{"
                    + "\"version\":\"4.0\","
                    + "\"tipoComprobante\":\"I\","
                    + "\"serie\":\"" + serie + "\","
                    + "\"folio\":\"" + folio + "\","
                    + "\"uuid\":\"" + uuid + "\","
                    + "\"metodoPago\":\"PUE\","
                    + "\"formaPago\":\"03\","
                    + "\"usoCFDI\":\"G03\","
                    + "\"lugarExpedicion\":\"64000\","
                    + "\"regimenFiscal\":\"601\","
                    + "\"emisorRfc\":\"AAA010101AAA\","
                    + "\"receptorRfc\":\"XAXX010101000\","
                    + "\"selloCFD\":\"" + selloDigital + "\","
                    + "\"selloSAT\":\"" + selloSAT + "\","
                    + "\"nota\":\"Timbrado local de contingencia (sin PAC)\""
                    + "}";

            try (PreparedStatement ps = con.prepareStatement(updNota)) {
                ps.setInt(1, notaId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(insEvento)) {
                ps.setInt(1, notaId);
                ps.setString(2, uuid);
                ps.setString(3, mensajeSAT);
                ps.executeUpdate();
            }
            int remisionId = -1;
            try (PreparedStatement ps = con.prepareStatement(selRemision)) {
                ps.setInt(1, notaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        remisionId = rs.getInt("id");
                    }
                }
            }
            if (remisionId > 0) {
                try (PreparedStatement ps = con.prepareStatement(upsertFactura)) {
                    ps.setInt(1, notaId);
                    ps.setInt(2, remisionId);
                    ps.setString(3, numeroFactura);
                    ps.executeUpdate();
                }
            }
            con.commit();
            return true;
        } catch (SQLException ex) {
            con.rollback();
            throw ex;
        } finally {
            con.setAutoCommit(true);
        }
    } catch (SQLException e) {
        System.err.println("Error marcarComoFacturadaPrefactura: " + e.getMessage());
        return false;
    }
}

public boolean actualizarCompleto(NotaVenta nv) throws SQLException {
    String sql = "UPDATE notas_ventas SET id_for=?, cliente=?, fecha=?, tipo_pago=?, dias_credito=?, total=?, estatus=?, estado_venta=?, autorizada_por_vendedor=?, aceptada_por_gerente=?, porcentaje_pagado=?, dias_restantes=?, planta_id=?, formula_id=? WHERE id=?";
    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setObject(1, nv.getIdFor());
        ps.setInt(2, nv.getCliente());
        ps.setDate(3, new java.sql.Date(nv.getFecha() != null ? nv.getFecha().getTime() : System.currentTimeMillis()));
        ps.setString(4, nv.getTipoPago());
        ps.setObject(5, nv.getDiasCredito());
        ps.setDouble(6, nv.getTotal());
        ps.setString(7, nv.getEstatus());
        ps.setString(8, nv.getEstadoVenta());
        ps.setInt(9, nv.isAutorizadaPorVendedor() ? 1 : 0);
        ps.setInt(10, nv.isAceptadaPorGerente() ? 1 : 0);
        ps.setDouble(11, nv.getPorcentajePagado());
        ps.setObject(12, nv.getDiasRestantes());
        ps.setInt(13, nv.getPlantaId());
        ps.setObject(14, nv.getFormulaId());
        ps.setInt(15, nv.getId());
        
        return ps.executeUpdate() > 0;
    }
}

    public List<NotaVenta> listarFinalizadasPorFecha(String estado, Date fechaInicio, Date fechaFin) {
        List<NotaVenta> lista = new ArrayList<>();
        String sql = "SELECT n.*, c.nombre AS nombreCliente FROM notas_ventas n "
                + "JOIN clientes c ON n.cliente = c.id "
                + "WHERE n.estado_venta = ? AND n.fecha BETWEEN ? AND ? "
                + "ORDER BY n.fecha_registro DESC";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setDate(2, new java.sql.Date(fechaInicio.getTime()));
            ps.setDate(3, new java.sql.Date(fechaFin.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NotaVenta nv = mapearNotaVenta(rs);
                    nv.setNombreCliente(rs.getString("nombreCliente"));
                    lista.add(nv);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en listarFinalizadasPorFecha NotaVentaDAO: " + e.getMessage());
        }
        return lista;
    }
    // MÃƒÂ©todo auxiliar para mapear ResultSet a NotaVenta

   private NotaVenta mapearNotaVenta(ResultSet rs) throws SQLException {
    NotaVenta nv = new NotaVenta();
    nv.setId(rs.getInt("id"));
    if (resultSetTieneColumna(rs, "id_for")) nv.setIdFor((Integer) rs.getObject("id_for"));
    nv.setCliente(rs.getInt("cliente"));
    nv.setFecha(rs.getDate("fecha"));
    nv.setTipoPago(rs.getString("tipo_pago"));
    if (resultSetTieneColumna(rs, "dias_credito")) nv.setDiasCredito((Integer) rs.getObject("dias_credito"));
    nv.setTotal(rs.getDouble("total"));
    nv.setEstatus(rs.getString("estatus"));
    nv.setEstadoVenta(rs.getString("estado_venta"));
    if (resultSetTieneColumna(rs, "autorizada_por_vendedor")) nv.setAutorizadaPorVendedor(rs.getInt("autorizada_por_vendedor") == 1);
    if (resultSetTieneColumna(rs, "aceptada_por_gerente")) nv.setAceptadaPorGerente(rs.getInt("aceptada_por_gerente") == 1);
    if (resultSetTieneColumna(rs, "porcentaje_pagado")) nv.setPorcentajePagado(rs.getDouble("porcentaje_pagado"));
    if (resultSetTieneColumna(rs, "dias_restantes")) nv.setDiasRestantes((Integer) rs.getObject("dias_restantes"));
    if (resultSetTieneColumna(rs, "fecha_registro")) nv.setFechaRegistro(rs.getTimestamp("fecha_registro"));
    if (resultSetTieneColumna(rs, "planta_id")) nv.setPlantaId(rs.getInt("planta_id"));
    if (resultSetTieneColumna(rs, "formula_id")) nv.setFormulaId((Integer) rs.getObject("formula_id"));
    if (resultSetTieneColumna(rs, "origen_cotizacion")) nv.setOrigenCotizacion(rs.getString("origen_cotizacion"));
    if (resultSetTieneColumna(rs, "volumen_m3")) {
        Object v = rs.getObject("volumen_m3");
        if (v instanceof Number) nv.setVolumenM3(((Number) v).doubleValue());
    }
    if (resultSetTieneColumna(rs, "ubicacion_suministro")) nv.setUbicacionSuministro(rs.getString("ubicacion_suministro"));
    if (resultSetTieneColumna(rs, "fecha_suministro")) nv.setFechaSuministro(rs.getDate("fecha_suministro"));
    if (resultSetTieneColumna(rs, "fecha_programada_surtir")) nv.setFechaProgramadaSurtir(rs.getTimestamp("fecha_programada_surtir"));
    if (resultSetTieneColumna(rs, "clausulas_pago")) nv.setClausulasPago(rs.getString("clausulas_pago"));
    if (resultSetTieneColumna(rs, "clausulas_suministro")) nv.setClausulasSuministro(rs.getString("clausulas_suministro"));
    return nv;
}
}



