package com.stands.controlador;

import com.stands.excepciones.DatosInvalidosException;
import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.ReservacionCruzadaException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Reservacion;
import com.stands.persistencia.EditorialDAO;
import com.stands.persistencia.PagoDAO;
import com.stands.persistencia.ReservacionDAO;
import com.stands.persistencia.StandDAO;

import java.math.BigDecimal;
import java.util.List;

public class ReservacionController {

    private final ReservacionDAO dao;
    private final EditorialDAO editoriales;
    private final StandDAO stands;
    private final PagoDAO pagos;

    public ReservacionController(ReservacionDAO dao, EditorialDAO editoriales, StandDAO stands,
                                 PagoDAO pagos) {
        this.dao = dao;
        this.editoriales = editoriales;
        this.stands = stands;
        this.pagos = pagos;
    }

    public void crear(Reservacion r) throws StandsException {
        validar(r);
        verificarReferencias(r);
        verificarCruce(r);
        dao.insertar(r);
    }

    public void modificar(Reservacion r) throws StandsException {
        validar(r);
        if (dao.buscar(r.id()).isEmpty()) {
            throw new EntidadNoEncontradaException("Reservacion", r.id());
        }
        verificarReferencias(r);
        verificarCruce(r);
        BigDecimal pagado = pagos.totalPagado(r.id());
        if (r.costoTotal().compareTo(pagado) < 0) {
            throw new DatosInvalidosException("el nuevo total es menor a lo ya pagado ($" + pagado + ")");
        }
        dao.actualizar(r);
    }

    public void eliminar(int id) throws StandsException {
        dao.eliminar(id);
    }

    public Reservacion buscar(int id) throws StandsException {
        return dao.buscar(id).orElseThrow(() -> new EntidadNoEncontradaException("Reservacion", id));
    }

    public List<Reservacion> listar() throws StandsException {
        return dao.listar();
    }

    private void validar(Reservacion r) throws DatosInvalidosException {
        if (r.id() <= 0) {
            throw new DatosInvalidosException("el id debe ser positivo");
        }
        if (r.fechaFin().isBefore(r.fechaInicio())) {
            throw new DatosInvalidosException("la fecha final es anterior a la inicial");
        }
        if (r.costoTotal().signum() <= 0) {
            throw new DatosInvalidosException("el costo total debe ser mayor a cero");
        }
        if (r.fechaLimite().isAfter(r.fechaInicio())) {
            throw new DatosInvalidosException("la fecha limite de pago no puede ser posterior al inicio");
        }
    }

    private void verificarReferencias(Reservacion r) throws StandsException {
        if (editoriales.buscar(r.idEditorial()).isEmpty()) {
            throw new EntidadNoEncontradaException("Editorial", r.idEditorial());
        }
        if (stands.buscar(r.idStand()).isEmpty()) {
            throw new EntidadNoEncontradaException("Stand", r.idStand());
        }
    }

    private void verificarCruce(Reservacion r) throws StandsException {
        if (dao.existeCruce(r.idStand(), r.fechaInicio(), r.fechaFin(), r.id())) {
            throw new ReservacionCruzadaException(r.idStand(), r.fechaInicio(), r.fechaFin());
        }
    }
}
