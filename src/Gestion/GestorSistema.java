package Gestion;

import Modelo.EquipoImagen;
import Modelo.EquipoMedico;
import Modelo.EquipoMonitoreo;
import java.util.ArrayList;

/** Administra los registros de equipos y aplica las reglas del módulo. */
public class GestorSistema {

    // Una sola colección admite ambas categorías a través del tipo EquipoMedico.
    private final ArrayList<EquipoMedico> listaEquipos;

    public GestorSistema() {
        listaEquipos = new ArrayList<>();
    }

    // El registro comprueba los datos del objeto y que su serie sea única.
    public boolean registrarEquipo(EquipoMedico equipo) {
        if (equipo == null || !equipo.validarDatos() || existeEquipo(equipo.getNumeroSerie())) {
            return false;
        }
        return listaEquipos.add(equipo);
    }

    // La serie identifica al equipo. La búsqueda ignora espacios exteriores y mayúsculas.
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

    // Primero se comprueba que los datos correspondan al mismo equipo y a su categoría.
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

    // La copia protege la colección interna y conserva las referencias a los equipos.
    public ArrayList<EquipoMedico> obtenerEquipos() {
        return new ArrayList<>(listaEquipos);
    }

    // Los indicadores resumen el inventario. Cada equipo aporta su propio conteo de verificaciones.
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
