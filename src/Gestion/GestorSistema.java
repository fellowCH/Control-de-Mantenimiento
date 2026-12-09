package Gestion;

import Modelo.EquipoImagen;
import Modelo.EquipoMedico;
import Modelo.EquipoMonitoreo;
import java.util.ArrayList;

public class GestorSistema {

    private final ArrayList<EquipoMedico> listaEquipos;

    public GestorSistema() {
        listaEquipos = new ArrayList<>();
    }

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

        // Se editan los datos del mismo objeto para conservar su referencia.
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
        if (equipo == null) {
            return false;
        }
        // Incorporar aquí la consulta de órdenes al integrar ese módulo.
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
}
