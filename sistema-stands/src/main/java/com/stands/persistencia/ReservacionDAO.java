package com.stands.persistencia;

import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Reservacion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservacionDAO implements CrudDAO<Reservacion> {

    private static final String ENTIDAD = "Reservacion";

    @Override
    public void insertar(Reservacion r) throws StandsException {
        String sql = "INSERT INTO reservacion (id, id_editorial, id_stand, fecha_inicio, fecha_fin, "
                + "costo_total, fecha_limite) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.id());
            ps.setInt(2, r.idEditorial());
            ps.setInt(3, r.idStand());
            ps.setDate(4, Date.valueOf(r.fechaInicio()));
            ps.setDate(5, Date.valueOf(r.fechaFin()));
            ps.setBigDecimal(6, r.costoTotal());
            ps.setDate(7, Date.valueOf(r.fechaLimite()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, r.id());
        }
    }

    @Override
    public void actualizar(Reservacion r) throws StandsException {
        String sql = "UPDATE reservacion SET id_editorial = ?, id_stand = ?, fecha_inicio = ?, "
                + "fecha_fin = ?, costo_total = ?, fecha_limite = ? WHERE id = ?";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.idEditorial());
            ps.setInt(2, r.idStand());
            ps.setDate(3, Date.valueOf(r.fechaInicio()));
            ps.setDate(4, Date.valueOf(r.fechaFin()));
            ps.setBigDecimal(5, r.costoTotal());
            ps.setDate(6, Date.valueOf(r.fechaLimite()));
            ps.setInt(7, r.id());
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, r.id());
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, r.id());
        }
    }

    @Override
    public void eliminar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("DELETE FROM reservacion WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, id);
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, id);
        }
    }

    @Override
    public Optional<Reservacion> buscar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM reservacion WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, id);
        }
    }

    @Override
    public List<Reservacion> listar() throws StandsException {
        List<Reservacion> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM reservacion ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, 0);
        }
        return lista;
    }

    public boolean existeCruce(int idStand, LocalDate inicio, LocalDate fin, int excluirId)
            throws StandsException {
        String sql = "SELECT COUNT(*) FROM reservacion WHERE id_stand = ? AND id <> ? "
                + "AND fecha_inicio <= ? AND fecha_fin >= ?";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idStand);
            ps.setInt(2, excluirId);
            ps.setDate(3, Date.valueOf(fin));
            ps.setDate(4, Date.valueOf(inicio));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, idStand);
        }
    }

    private Reservacion mapear(ResultSet rs) throws SQLException {
        return new Reservacion(rs.getInt("id"), rs.getInt("id_editorial"), rs.getInt("id_stand"),
                rs.getDate("fecha_inicio").toLocalDate(), rs.getDate("fecha_fin").toLocalDate(),
                rs.getBigDecimal("costo_total"), rs.getDate("fecha_limite").toLocalDate());
    }
}
