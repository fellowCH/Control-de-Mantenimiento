package Gestion;

import Modelo.EquipoImagen;
import Modelo.EquipoMedico;
import Modelo.EquipoMonitoreo;
import Modelo.OrdenMantenimiento;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Administra los registros de equipos y órdenes de mantenimiento del sistema. */
public class GestorSistema {

    private final ArrayList<EquipoMedico> listaEquipos;
    private final ArrayList<OrdenMantenimiento> listaOrdenes;

    public GestorSistema() {
        listaEquipos = new ArrayList<>();
        listaOrdenes = new ArrayList<>();
    }

    // ==================== GESTIÓN DE EQUIPOS (RAFAEL) ====================

    public boolean registrarEquipo(EquipoMedico equipo) {
        if (equipo == null || !equipo.validarDatos() || existeEquipo(equipo.getNumeroSerie())) {
            return false;
        }
        return listaEquipos.add(equipo);
    }

    public EquipoMedico buscarEquipo(String numeroSerie) {
        if (numeroSerie == null || numeroSerie.trim().isEmpty()) {
            return null;
        }

        String serieBuscada = numeroSerie.trim();
        for (EquipoMedico equipo : listaEquipos) {
            if (equipo.getNumeroSerie().equalsIgnoreCase(serieBuscada)) {
                return equipo;
            }
        }
        return null;
    }

    public boolean existeEquipo(String numeroSerie) {
        return buscarEquipo(numeroSerie) != null;
    }

    public boolean modificarEquipo(String serieOriginal, EquipoMedico equipoActualizado) {
        EquipoMedico equipoRegistrado = buscarEquipo(serieOriginal);
        if (equipoRegistrado == null || equipoActualizado == null || !equipoActualizado.validarDatos()) {
            return false;
        }
        if (!equipoRegistrado.getNumeroSerie().equalsIgnoreCase(equipoActualizado.getNumeroSerie())
                || equipoRegistrado.getClass() != equipoActualizado.getClass()) {
            return false;
        }

        equipoRegistrado.setNombre(equipoActualizado.getNombre());
        equipoRegistrado.setMarca(equipoActualizado.getMarca());
        equipoRegistrado.setModelo(equipoActualizado.getModelo());
        equipoRegistrado.setUbicacion(equipoActualizado.getUbicacion());

        if (equipoRegistrado instanceof EquipoImagen) {
            EquipoImagen imagenRegistrada = (EquipoImagen) equipoRegistrado;
            EquipoImagen imagenActualizada = (EquipoImagen) equipoActualizado;
            imagenRegistrada.setModalidadImagen(imagenActualizada.getModalidadImagen());
        } else if (equipoRegistrado instanceof EquipoMonitoreo) {
            EquipoMonitoreo monitorRegistrado = (EquipoMonitoreo) equipoRegistrado;
            EquipoMonitoreo monitorActualizado = (EquipoMonitoreo) equipoActualizado;
            monitorRegistrado.setCantidadParametros(monitorActualizado.getCantidadParametros());
        }
        return true;
    }

    public boolean eliminarEquipo(String numeroSerie) {
        EquipoMedico equipo = buscarEquipo(numeroSerie);
        if (equipo == null || tieneOrdenesAsociadas(numeroSerie)) {
            return false;
        }
        return listaEquipos.remove(equipo);
    }

    public ArrayList<EquipoMedico> obtenerEquipos() {
        return new ArrayList<>(listaEquipos);
    }

    public int contarEquipos() {
        return listaEquipos.size();
    }

    public int contarEquiposImagen() {
        return contarPorTipo("Equipo de imagen");
    }

    public int contarEquiposMonitoreo() {
        return contarPorTipo("Equipo de monitoreo");
    }

    public int calcularTotalVerificaciones() {
        int total = 0;
        for (EquipoMedico equipo : listaEquipos) {
            total += equipo.calcularCantidadVerificaciones();
        }
        return total;
    }

    private int contarPorTipo(String tipo) {
        int total = 0;
        for (EquipoMedico equipo : listaEquipos) {
            if (tipo.equals(equipo.obtenerTipoEquipo())) {
                total++;
            }
        }
        return total;
    }

    // ==================== GESTIÓN DE ÓRDENES (RICARDO) ====================

    public boolean registrarOrden(OrdenMantenimiento orden) {
        if (orden == null || !orden.validarDatos() || existeOrden(orden.getNumeroOrden())) {
            return false;
        }
        EquipoMedico equipoRegistrado = buscarEquipo(orden.getEquipo().getNumeroSerie());
        if (equipoRegistrado == null) {
            return false;
        }
        orden.setEquipo(equipoRegistrado);
        return listaOrdenes.add(orden);
    }

    public OrdenMantenimiento buscarOrden(int numeroOrden) {
        for (OrdenMantenimiento orden : listaOrdenes) {
            if (orden.getNumeroOrden() == numeroOrden) {
                return orden;
            }
        }
        return null;
    }

    public boolean existeOrden(int numeroOrden) {
        return buscarOrden(numeroOrden) != null;
    }

    public boolean modificarOrden(int numeroOrdenOriginal, OrdenMantenimiento ordenActualizada) {
        OrdenMantenimiento ordenRegistrada = buscarOrden(numeroOrdenOriginal);
        if (ordenRegistrada == null || ordenActualizada == null || !ordenActualizada.validarDatos()) {
            return false;
        }
        if (ordenRegistrada.getNumeroOrden() != ordenActualizada.getNumeroOrden()) {
            return false;
        }

        EquipoMedico equipoRegistrado = buscarEquipo(ordenActualizada.getEquipo().getNumeroSerie());
        if (equipoRegistrado == null) {
            return false;
        }

        ordenRegistrada.setEquipo(equipoRegistrado);
        ordenRegistrada.setTipoMantenimiento(ordenActualizada.getTipoMantenimiento());
        ordenRegistrada.setTecnicoResponsable(ordenActualizada.getTecnicoResponsable());
        ordenRegistrada.setFecha(ordenActualizada.getFecha());
        ordenRegistrada.setEstado(ordenActualizada.getEstado());
        ordenRegistrada.setObservaciones(ordenActualizada.getObservaciones());
        ordenRegistrada.setPrioritario(ordenActualizada.isPrioritario());
        return true;
    }

    public boolean eliminarOrden(int numeroOrden) {
        OrdenMantenimiento orden = buscarOrden(numeroOrden);
        if (orden == null) {
            return false;
        }
        return listaOrdenes.remove(orden);
    }

    public boolean actualizarEstadoOrden(int numeroOrden, String nuevoEstado) {
        OrdenMantenimiento orden = buscarOrden(numeroOrden);
        if (orden == null) {
            return false;
        }
        orden.setEstado(nuevoEstado);
        return true;
    }

    /**
     * Devuelve todas las órdenes ordenadas:
     * 1. Prioritarias no finalizadas
     * 2. No prioritarias no finalizadas
     * 3. Finalizadas
     */
    public ArrayList<OrdenMantenimiento> obtenerOrdenes() {
        ArrayList<OrdenMantenimiento> ordenadas = new ArrayList<>(listaOrdenes);
        ordenadas.sort(Comparator
                .comparingInt(GestorSistema::obtenerNivelPrioridad)
                .thenComparingInt(OrdenMantenimiento::getNumeroOrden));
        return ordenadas;
    }

    public ArrayList<OrdenMantenimiento> obtenerOrdenesPorEquipo(String numeroSerie) {
        ArrayList<OrdenMantenimiento> resultado = new ArrayList<>();
        if (numeroSerie == null || numeroSerie.trim().isEmpty()) {
            return resultado;
        }
        String serieBuscada = numeroSerie.trim();
        for (OrdenMantenimiento orden : obtenerOrdenes()) {
            if (orden.getEquipo().getNumeroSerie().equalsIgnoreCase(serieBuscada)) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    public boolean tieneOrdenesAsociadas(String numeroSerie) {
        return !obtenerOrdenesPorEquipo(numeroSerie).isEmpty();
    }

    public ArrayList<OrdenMantenimiento> obtenerOrdenesPrioritarias() {
        ArrayList<OrdenMantenimiento> prioritarias = new ArrayList<>();
        for (OrdenMantenimiento orden : obtenerOrdenes()) {
            if (orden.isPrioritario() && !orden.estaFinalizada()) {
                prioritarias.add(orden);
            }
        }
        return prioritarias;
    }

    public int contarOrdenes() {
        return listaOrdenes.size();
    }

    public int contarOrdenesPrioritariasActivas() {
        return obtenerOrdenesPrioritarias().size();
    }

    public int contarOrdenesPorEstado(String estado) {
        int total = 0;
        for (OrdenMantenimiento orden : listaOrdenes) {
            if (orden.getEstado().equalsIgnoreCase(estado)) {
                total++;
            }
        }
        return total;
    }

    public int contarOrdenesPendientes() {
        return contarOrdenesPorEstado("Pendiente");
    }

    public int contarOrdenesEnProceso() {
        return contarOrdenesPorEstado("En proceso");
    }

    public int contarOrdenesFinalizadas() {
        return contarOrdenesPorEstado("Finalizado");
    }

    public void reemplazarDatos(List<EquipoMedico> equipos, List<OrdenMantenimiento> ordenes) {
        listaOrdenes.clear();
        listaEquipos.clear();
        if (equipos != null) {
            for (EquipoMedico equipo : equipos) {
                registrarEquipo(equipo);
            }
        }
        if (ordenes != null) {
            for (OrdenMantenimiento orden : ordenes) {
                registrarOrden(orden);
            }
        }
    }

    private static int obtenerNivelPrioridad(OrdenMantenimiento orden) {
        if (orden.estaFinalizada()) {
            return 2;
        }
        return orden.isPrioritario() ? 0 : 1;
    }
}