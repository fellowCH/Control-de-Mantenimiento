package Modelo;

/** Especializa el modelo común con la cantidad de parámetros y su lista de verificación. */
public class EquipoMonitoreo extends EquipoMedico {

    // La lista y el conteo se obtienen de este mismo arreglo.
    private static final String[] VERIFICACIONES = {
        "Inspección visual",
        "Alimentación eléctrica",
        "Batería",
        "Cables y sensores",
        "Alarmas",
        "Pantalla y controles",
        "Parámetros disponibles",
        "Accesorios"
    };

    private int cantidadParametros;

    // super inicializa los datos comunes. Esta clase exige al menos un parámetro.
    public EquipoMonitoreo(String nombre, String marca, String modelo,
            String numeroSerie, String ubicacion, int cantidadParametros) {
        super(nombre, marca, modelo, numeroSerie, ubicacion);
        setCantidadParametros(cantidadParametros);
    }

    public int getCantidadParametros() {
        return cantidadParametros;
    }

    public final void setCantidadParametros(int cantidadParametros) {
        if (cantidadParametros <= 0) {
            throw new IllegalArgumentException("La cantidad de parámetros debe ser mayor que cero.");
        }
        this.cantidadParametros = cantidadParametros;
    }

    @Override
    public String obtenerTipoEquipo() {
        return "Equipo de monitoreo";
    }

    @Override
    public String obtenerListaVerificacion() {
        return String.join("\n", VERIFICACIONES);
    }

    @Override
    public String obtenerDetalleEspecifico() {
        if (cantidadParametros == 1) {
            return "1 parámetro";
        }
        return cantidadParametros + " parámetros";
    }

    @Override
    public int calcularCantidadVerificaciones() {
        return VERIFICACIONES.length;
    }

    // Complementa la validación común y agrega la cantidad de parámetros a la fila CSV.
    @Override
    public boolean validarDatos() {
        return super.validarDatos() && cantidadParametros > 0;
    }

    @Override
    public String exportarCSV() {
        return super.exportarCSV() + "," + cantidadParametros;
    }
}
