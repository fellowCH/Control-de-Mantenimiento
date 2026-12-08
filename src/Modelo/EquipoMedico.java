package Modelo;

public abstract class EquipoMedico implements IExportable, IValidable {

    private String nombre;
    private String marca;
    private String modelo;
    private String numeroSerie;
    private String ubicacion;

    public EquipoMedico(String nombre, String marca, String modelo,
            String numeroSerie, String ubicacion) {
        setNombre(nombre);
        setMarca(marca);
        setModelo(modelo);
        setNumeroSerie(numeroSerie);
        setUbicacion(ubicacion);
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, "El nombre");
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) {
        this.marca = validarTexto(marca, "La marca");
    }

    public String getModelo() {
        return modelo;
    }

    public final void setModelo(String modelo) {
        this.modelo = validarTexto(modelo, "El modelo");
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public final void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = validarTexto(numeroSerie, "El número de serie");
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public final void setUbicacion(String ubicacion) {
        this.ubicacion = validarTexto(ubicacion, "La ubicación");
    }

    public abstract String obtenerTipoEquipo();

    public abstract String obtenerListaVerificacion();

    public abstract String obtenerDetalleEspecifico();

    public abstract int calcularCantidadVerificaciones();

    @Override
    public boolean validarDatos() {
        return tieneTexto(nombre) && tieneTexto(marca) && tieneTexto(modelo)
                && tieneTexto(numeroSerie) && tieneTexto(ubicacion);
    }

    /** Exporta las columnas comunes. Cada subclase agrega su dato específico. */
    @Override
    public String exportarCSV() {
        return campoCSV(numeroSerie) + "," + campoCSV(nombre) + "," + campoCSV(marca)
                + "," + campoCSV(modelo) + "," + campoCSV(ubicacion) + ","
                + campoCSV(obtenerTipoEquipo());
    }

    @Override
    public String toString() {
        return numeroSerie + " - " + nombre + " - " + marca + " - " + modelo;
    }

    protected static String validarTexto(String texto, String campo) {
        if (!tieneTexto(texto)) {
            throw new IllegalArgumentException(campo + " no puede quedar en blanco.");
        }
        return texto.trim();
    }

    private static boolean tieneTexto(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    protected static String campoCSV(String valor) {
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")
                || valor.contains("\r")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
