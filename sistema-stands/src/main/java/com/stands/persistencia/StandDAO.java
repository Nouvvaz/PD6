package com.stands.persistencia;

import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.EstadoStand;
import com.stands.modelo.Stand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StandDAO implements CrudDAO<Stand> {

    private static final String ENTIDAD = "Stand";

    @Override
    public void insertar(Stand s) throws StandsException {
        String sql = "INSERT INTO stand (id, nombre, area, estado) VALUES (?, ?, ?, ?)";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.id());
            ps.setString(2, s.nombre());
            ps.setDouble(3, s.area());
            ps.setString(4, s.estado().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, s.id());
        }
    }

    @Override
    public void actualizar(Stand s) throws StandsException {
        String sql = "UPDATE stand SET nombre = ?, area = ?, estado = ? WHERE id = ?";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.nombre());
            ps.setDouble(2, s.area());
            ps.setString(3, s.estado().name());
            ps.setInt(4, s.id());
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, s.id());
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, s.id());
        }
    }

    @Override
    public void eliminar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("DELETE FROM stand WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, id);
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, id);
        }
    }

    @Override
    public Optional<Stand> buscar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM stand WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, id);
        }
    }

    @Override
    public List<Stand> listar() throws StandsException {
        List<Stand> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM stand ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw SqlErrores.traducir(e, ENTIDAD, 0);
        }
        return lista;
    }

    private Stand mapear(ResultSet rs) throws SQLException {
        return new Stand(rs.getInt("id"), rs.getString("nombre"), rs.getDouble("area"),
                EstadoStand.valueOf(rs.getString("estado")));
    }
}
