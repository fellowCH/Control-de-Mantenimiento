package Modelo;

public class EquipoMonitoreo extends EquipoMedico {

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

    @Override
    public boolean validarDatos() {
        return super.validarDatos() && cantidadParametros > 0;
    }

    @Override
    public String exportarCSV() {
        return super.exportarCSV() + "," + cantidadParametros;
    }
}
