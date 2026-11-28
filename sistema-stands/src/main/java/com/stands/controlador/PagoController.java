package com.stands.controlador;

import com.stands.excepciones.DatosInvalidosException;
import com.stands.excepciones.EntidadNoEncontradaException;
import com.stands.excepciones.PagoInvalidoException;
import com.stands.excepciones.StandsException;
import com.stands.modelo.Pago;
import com.stands.modelo.Reservacion;
import com.stands.persistencia.PagoDAO;
import com.stands.persistencia.ReservacionDAO;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public class PagoController {

    public record EstadoCuenta(int idReservacion, BigDecimal total, BigDecimal pagado, BigDecimal saldo) {

        @Override
        public String toString() {
            return String.format("Reservacion %d | total $%s | pagado $%s | saldo $%s%s",
                    idReservacion, total, pagado, saldo, saldo.signum() == 0 ? " (liquidada)" : "");
        }
    }

    private final PagoDAO dao;
    private final ReservacionDAO reservaciones;

    public PagoController(PagoDAO dao, ReservacionDAO reservaciones) {
        this.dao = dao;
        this.reservaciones = reservaciones;
    }

    public void registrar(Pago pago) throws StandsException {
        Reservacion r = buscarReservacion(pago.idReservacion());
        validar(pago, r, dao.totalPagado(r.id()));
        dao.insertar(pago);
    }

    public void modificar(Pago nuevo) throws StandsException {
        Pago anterior = buscar(nuevo.id());
        if (anterior.idReservacion() != nuevo.idReservacion()) {
            throw new DatosInvalidosException("un pago no puede cambiar de reservacion");
        }
        Reservacion r = buscarReservacion(nuevo.idReservacion());
        BigDecimal pagadoSinEste = dao.totalPagado(r.id()).subtract(anterior.monto());
        validar(nuevo, r, pagadoSinEste);
        dao.actualizar(nuevo);
    }

    public void eliminar(int id) throws StandsException {
        dao.eliminar(id);
    }

    public Pago buscar(int id) throws StandsException {
        return dao.buscar(id).orElseThrow(() -> new EntidadNoEncontradaException("Pago", id));
    }

    public List<Pago> listar() throws StandsException {
        return dao.listar();
    }

    public List<Pago> listarPorMes(int anio, int mes) throws StandsException {
        if (mes < 1 || mes > 12) {
            throw new DatosInvalidosException("el mes debe estar entre 1 y 12");
        }
        return dao.listarPorMes(YearMonth.of(anio, mes));
    }

    public List<Pago> listarPorReservacion(int idReservacion) throws StandsException {
        buscarReservacion(idReservacion);
        return dao.listarPorReservacion(idReservacion);
    }

    public EstadoCuenta estadoCuenta(int idReservacion) throws StandsException {
        Reservacion r = buscarReservacion(idReservacion);
        BigDecimal pagado = dao.totalPagado(idReservacion);
        return new EstadoCuenta(idReservacion, r.costoTotal(), pagado, r.costoTotal().subtract(pagado));
    }

    private Reservacion buscarReservacion(int id) throws StandsException {
        return reservaciones.buscar(id).orElseThrow(() -> new EntidadNoEncontradaException("Reservacion", id));
    }

    private void validar(Pago p, Reservacion r, BigDecimal pagadoPrevio) throws StandsException {
        if (p.id() <= 0) {
            throw new DatosInvalidosException("el id debe ser positivo");
        }
        if (p.monto().signum() <= 0) {
            throw new PagoInvalidoException("el monto debe ser mayor a cero");
        }
        if (p.fecha().isAfter(r.fechaLimite())) {
            throw new PagoInvalidoException("la fecha del pago es posterior a la fecha limite (" + r.fechaLimite() + ")");
        }
        BigDecimal saldo = r.costoTotal().subtract(pagadoPrevio);
        if (p.monto().compareTo(saldo) > 0) {
            throw new PagoInvalidoException("el monto excede el saldo pendiente ($" + saldo + ")");
        }
    }
}
