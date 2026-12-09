package Pruebas;

import Gestion.GestorSistema;
import Modelo.EquipoImagen;
import Modelo.EquipoMedico;
import Modelo.EquipoMonitoreo;
import java.util.ArrayList;

/** Prueba las operaciones de equipos por consola con datos ficticios. */
public class PruebaGestorEquipos {

    public static void main(String[] args) {
        GestorSistema gestor = new GestorSistema();
        EquipoImagen imagen = new EquipoImagen("Tomógrafo", "Neusoft", "NeuViz ACE SP",
                "TC001", "Hospital A", "Tomografía");
        EquipoMonitoreo monitor = new EquipoMonitoreo("Monitor multiparámetros", "LEPU",
                "UP-7000", "MP001", "Hospital B", 5);

        // Pruebas de registro y búsqueda con datos válidos, duplicados y ausentes.
        verificar(gestor.contarEquipos() == 0 && gestor.calcularTotalVerificaciones() == 0,
                "El gestor comienza vacío");
        verificar(gestor.registrarEquipo(imagen) && gestor.registrarEquipo(monitor),
                "Registro de TC001 y MP001");
        EquipoImagen duplicado = new EquipoImagen("Otro", "Neusoft", "NeuViz", " tc001 ",
                "Hospital A", "Tomografía");
        verificar(!gestor.registrarEquipo(duplicado) && gestor.contarEquipos() == 2,
                "Rechaza serie duplicada sin distinguir espacios exteriores ni mayúsculas");
        verificar(!gestor.registrarEquipo(null), "Registro rechaza null");
        EquipoImagen invalido = new EquipoImagen("Inválido", "Neusoft", "NeuViz", "TC002",
                "Hospital A", "Tomografía") {
            @Override
            public boolean validarDatos() {
                return false;
            }
        };
        verificar(!gestor.registrarEquipo(invalido) && gestor.contarEquipos() == 2,
                "Registro rechaza equipo que no pasa validarDatos()");

        EquipoMedico referencia = gestor.buscarEquipo("  tc001  ");
        verificar(referencia == imagen && gestor.existeEquipo("TC001"),
                "Búsqueda por serie devuelve el objeto registrado");
        verificar(gestor.buscarEquipo("XX999") == null && !gestor.existeEquipo("XX999")
                && gestor.buscarEquipo(null) == null && gestor.buscarEquipo("  ") == null,
                "Búsqueda inexistente, nula o vacía devuelve null");

        // La modificación debe conservar la serie, la categoría y la referencia original.
        EquipoImagen cambioImagen = new EquipoImagen("Tomógrafo nuevo", "Neusoft 2", "NeuViz 2",
                "tc001", "Hospital C", "Tomografía dental");
        verificar(gestor.modificarEquipo("TC001", cambioImagen)
                && gestor.buscarEquipo("TC001") == referencia
                && "TC001".equals(referencia.getNumeroSerie())
                && "Tomógrafo nuevo".equals(imagen.getNombre())
                && "Neusoft 2".equals(imagen.getMarca()) && "NeuViz 2".equals(imagen.getModelo())
                && "Hospital C".equals(imagen.getUbicacion())
                && "Tomografía dental".equals(imagen.getModalidadImagen()),
                "Actualización de TC001 conserva referencia y serie y modifica datos de imagen");

        EquipoMonitoreo cambioMonitor = new EquipoMonitoreo("Monitor multiparámetros", "LEPU",
                "UP-7000", "MP001", "Hospital B", 7);
        verificar(gestor.modificarEquipo("MP001", cambioMonitor)
                && gestor.buscarEquipo("MP001") == monitor && monitor.getCantidadParametros() == 7,
                "Actualización de MP001 conserva referencia y modifica cantidad de parámetros");

        String filaAnterior = imagen.exportarCSV();
        EquipoImagen otraSerie = new EquipoImagen("Otro", "Neusoft", "NeuViz", "TC999",
                "Hospital D", "Tomografía");
        EquipoMonitoreo otroTipo = new EquipoMonitoreo("Otro", "LEPU", "UP-7000", "TC001",
                "Hospital D", 5);
        verificar(!gestor.modificarEquipo("TC001", otraSerie)
                && !gestor.modificarEquipo("TC001", otroTipo)
                && !gestor.modificarEquipo("TC001", null)
                && !gestor.modificarEquipo("TC001", invalido)
                && !gestor.modificarEquipo("XX999", cambioImagen)
                && filaAnterior.equals(imagen.exportarCSV()),
                "Modificaciones inválidas se rechazan y conservan todos los datos anteriores");

        // Se comprueban los conteos, la copia de la colección y la eliminación.
        ArrayList<EquipoMedico> copia = gestor.obtenerEquipos();
        verificar(copia.size() == 2 && copia.get(0) == imagen && copia.get(1) == monitor,
                "La copia de la lista contiene las referencias originales");
        copia.clear();
        verificar(gestor.contarEquipos() == 2 && gestor.contarEquiposImagen() == 1
                && gestor.contarEquiposMonitoreo() == 1 && gestor.calcularTotalVerificaciones() == 14,
                "Vaciar la copia no afecta al gestor: 2 equipos, 1 por categoría, 14 verificaciones");

        verificar(!gestor.eliminarEquipo("XX999") && !gestor.eliminarEquipo(null),
                "Eliminación inexistente o nula se rechaza");
        verificar(gestor.eliminarEquipo(" mp001 ") && gestor.buscarEquipo("MP001") == null
                && gestor.contarEquiposImagen() == 1 && gestor.contarEquiposMonitoreo() == 0
                && gestor.calcularTotalVerificaciones() == 6,
                "Eliminación de MP001 sin órdenes: queda TC001 con 6 verificaciones");
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError(descripcion);
        }
        System.out.println("APROBADA - " + descripcion);
    }
}
