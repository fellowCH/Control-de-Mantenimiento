package Pruebas;

import Modelo.EquipoImagen;
import Modelo.EquipoMedico;
import Modelo.EquipoMonitoreo;
import java.util.ArrayList;

/** Demostración por consola de la herencia, la validación y el polimorfismo del modelo. */
public class PruebaModelo {

    public static void main(String[] args) {
        // Datos ficticios de ambas categorías en una sola colección.
        ArrayList<EquipoMedico> equipos = new ArrayList<>();
        equipos.add(new EquipoImagen("Tomógrafo", "Neusoft", "NeuViz ACE SP",
                "TC001", "Hospital A", "Tomografía"));
        equipos.add(new EquipoMonitoreo("Monitor multiparámetros", "LEPU", "UP-7000",
                "MP001", "Hospital B", 5));

        verificar(equipos.size() == 2, "Una lista contiene los dos equipos");
        // Cada objeto responde a los mismos métodos según su propia categoría.
        int total = 0;
        for (EquipoMedico equipo : equipos) {
            String tipo = equipo.obtenerTipoEquipo();
            String detalle = equipo.obtenerDetalleEspecifico();
            String lista = equipo.obtenerListaVerificacion();
            int cantidad = equipo.calcularCantidadVerificaciones();
            boolean datosValidos = equipo.validarDatos();
            String csv = equipo.exportarCSV();

            System.out.println("\n" + equipo.getNumeroSerie() + " | " + tipo + " | " + detalle);
            System.out.println(lista);
            System.out.println("Verificaciones: " + cantidad + " | Datos válidos: " + datosValidos);
            System.out.println("CSV: " + csv);

            verificar(datosValidos && lista.split("\n").length == cantidad,
                    "Validación y lista coherentes para " + equipo.getNumeroSerie());
            total += cantidad;
        }

        verificar(equipos.get(0).calcularCantidadVerificaciones() == 6, "TC001 devuelve 6");
        verificar(equipos.get(1).calcularCantidadVerificaciones() == 8, "MP001 devuelve 8");
        verificar(total == 14, "Total de verificaciones = " + total);

        // Se prueba un cambio válido y se comprueba que un cambio rechazado conserve el valor.
        EquipoMedico primerEquipo = equipos.get(0);
        primerEquipo.setMarca(" Neusoft Nueva ");
        String marcaActual = primerEquipo.getMarca();
        verificar("Neusoft Nueva".equals(marcaActual), "La marca válida se actualiza sin espacios exteriores");
        try {
            primerEquipo.setMarca("   ");
            throw new AssertionError("La marca en blanco debía rechazarse");
        } catch (IllegalArgumentException error) {
            verificar(marcaActual.equals(primerEquipo.getMarca()),
                    "Marca en blanco rechazada y valor anterior conservado");
        }
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError(descripcion);
        }
        System.out.println("APROBADA - " + descripcion);
    }
}
