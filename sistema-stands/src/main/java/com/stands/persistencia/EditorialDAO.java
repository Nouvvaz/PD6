package com.stands.persistencia;

import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Editorial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EditorialDAO implements CrudDAO<Editorial> {

    private static final String ENTIDAD = "Editorial";

    @Override
    public void insertar(Editorial e) throws StandsException {
        String sql = "INSERT INTO editorial (id, nombre, correo) VALUES (?, ?, ?)";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, e.id());
            ps.setString(2, e.nombre());
            ps.setString(3, e.correo());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw SqlErrores.traducir(ex, ENTIDAD, e.id());
        }
    }

    @Override
    public void actualizar(Editorial e) throws StandsException {
        String sql = "UPDATE editorial SET nombre = ?, correo = ? WHERE id = ?";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.nombre());
            ps.setString(2, e.correo());
            ps.setInt(3, e.id());
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, e.id());
            }
        } catch (SQLException ex) {
            throw SqlErrores.traducir(ex, ENTIDAD, e.id());
        }
    }

    @Override
    public void eliminar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("DELETE FROM editorial WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(ENTIDAD, id);
            }
        } catch (SQLException ex) {
            throw SqlErrores.traducir(ex, ENTIDAD, id);
        }
    }

    @Override
    public Optional<Editorial> buscar(int id) throws StandsException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM editorial WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw SqlErrores.traducir(ex, ENTIDAD, id);
        }
    }

    @Override
    public List<Editorial> listar() throws StandsException {
        List<Editorial> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM editorial ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw SqlErrores.traducir(ex, ENTIDAD, 0);
        }
        return lista;
    }

    private Editorial mapear(ResultSet rs) throws SQLException {
        return new Editorial(rs.getInt("id"), rs.getString("nombre"), rs.getString("correo"));
    }
}
