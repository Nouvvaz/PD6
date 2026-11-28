package com.stands.persistencia;

import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Pago;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PagoDAO implements CrudDAO<Pago> {

    private static final String ENTIDAD = "Pago";

    @Override
    public void insertar(Pago p) throws StandsException {
        String sql = "INSERT INTO pago (id, id_reservacion, monto, fecha) VALUES (?, ?, ?, ?)";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.id());
            ps.setInt(2, p.idReservacion());
            ps.setBigDecimal(3, p.monto());
            ps.setDate(4, Date.valueOf(p.fecha()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, p.id());
        }
    }

    @Override
    public void actualizar(Pago p) throws StandsException {
        String sql = "UPDATE pago SET id_reservacion = ?, monto = ?, fecha = ? WHERE id = ?";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.idReservacion());
            ps.setBigDecimal(2, p.monto());
            ps.setDate(3, Date.valueOf(p.fecha()));
            ps.setInt(4, p.id());
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, p.id());
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, p.id());
        }
    }

    @Override
    public void eliminar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pago WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, id);
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, id);
        }
    }

    @Override
    public Optional<Pago> buscar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM pago WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, id);
        }
    }

    @Override
    public List<Pago> listar() throws StandsException {
        return consultar("SELECT * FROM pago ORDER BY fecha, id", 0);
    }

    public List<Pago> listarPorReservacion(int idReservacion) throws StandsException {
        String sql = "SELECT * FROM pago WHERE id_reservacion = ? ORDER BY fecha, id";
        return consultar(sql, idReservacion);
    }

    public List<Pago> listarPorMes(YearMonth mes) throws StandsException {
        String sql = "SELECT * FROM pago WHERE fecha >= ? AND fecha < ? ORDER BY fecha, id";
        List<Pago> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(mes.atDay(1)));
            ps.setDate(2, Date.valueOf(mes.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, 0);
        }
        return lista;
    }

    public BigDecimal totalPagado(int idReservacion) throws StandsException {
        String sql = "SELECT COALESCE(SUM(monto), 0) FROM pago WHERE id_reservacion = ?";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idReservacion);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, idReservacion);
        }
    }

    private List<Pago> consultar(String sql, int idReservacion) throws StandsException {
        List<Pago> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (idReservacion != 0) {
                ps.setInt(1, idReservacion);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, idReservacion);
        }
        return lista;
    }

    private Pago mapear(ResultSet rs) throws SQLException {
        return new Pago(rs.getInt("id"), rs.getInt("id_reservacion"), rs.getBigDecimal("monto"),
                rs.getDate("fecha").toLocalDate());
    }
}
