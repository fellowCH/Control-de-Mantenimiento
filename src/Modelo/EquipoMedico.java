package Modelo;

/** Define los datos y las operaciones que comparten todas las categorías de equipos. */
public abstract class EquipoMedico implements IExportable, IValidable {

    private String nombre;
    private String marca;
    private String modelo;
    private String numeroSerie;
    private String ubicacion;

    // El constructor usa los setters para aplicar las mismas reglas desde el inicio.
    public EquipoMedico(String nombre, String marca, String modelo,
            String numeroSerie, String ubicacion) {
        setNombre(nombre);
        setMarca(marca);
        setModelo(modelo);
        setNumeroSerie(numeroSerie);
        setUbicacion(ubicacion);
    }

    // Los getters consultan los atributos privados y los setters validan antes de asignarlos.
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

    // Cada subclase define su categoría, su detalle y sus verificaciones.
    public abstract String obtenerTipoEquipo();

    public abstract String obtenerListaVerificacion();

    public abstract String obtenerDetalleEspecifico();

    public abstract int calcularCantidadVerificaciones();

    // Comprueba los datos comunes. Cada categoría puede revisar también sus propios datos.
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

    // Identificación corta del equipo para mostrarla en selectores.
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

    // Las comillas conservan como un solo campo los valores con separadores o saltos de línea.
    protected static String campoCSV(String valor) {
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")
                || valor.contains("\r")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
