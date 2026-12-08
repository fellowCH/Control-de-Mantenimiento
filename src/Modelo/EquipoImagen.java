package Modelo;

public class EquipoImagen extends EquipoMedico {

    private static final String[] VERIFICACIONES = {
        "Inspección visual",
        "Condiciones ambientales",
        "Alimentación eléctrica",
        "Conexiones y accesorios",
        "Funcionalidad general de adquisición de imágenes",
        "Mensajes y registros de errores"
    };

    private String modalidadImagen;

    public EquipoImagen(String nombre, String marca, String modelo,
            String numeroSerie, String ubicacion, String modalidadImagen) {
        super(nombre, marca, modelo, numeroSerie, ubicacion);
        setModalidadImagen(modalidadImagen);
    }

    public String getModalidadImagen() {
        return modalidadImagen;
    }

    public final void setModalidadImagen(String modalidadImagen) {
        this.modalidadImagen = validarTexto(modalidadImagen, "La modalidad de imagen");
    }

    @Override
    public String obtenerTipoEquipo() {
        return "Equipo de imagen";
    }

    @Override
    public String obtenerListaVerificacion() {
        return String.join("\n", VERIFICACIONES);
    }

    @Override
    public String obtenerDetalleEspecifico() {
        return modalidadImagen;
    }

    @Override
    public int calcularCantidadVerificaciones() {
        return VERIFICACIONES.length;
    }

    @Override
    public boolean validarDatos() {
        return super.validarDatos() && modalidadImagen != null && !modalidadImagen.trim().isEmpty();
    }

    @Override
    public String exportarCSV() {
        return super.exportarCSV() + "," + campoCSV(modalidadImagen);
    }
}
