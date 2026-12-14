package Modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Representa una orden de mantenimiento asociada a un equipo médico. */
public class OrdenMantenimiento implements IExportable, IValidable {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_ISO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private int numeroOrden;
    private EquipoMedico equipo;
    private String tipoMantenimiento;
    private String tecnicoResponsable;
    private String fecha;
    private String estado;
    private String observaciones;
    private boolean prioritario;

    public OrdenMantenimiento(int numeroOrden, EquipoMedico equipo, String tipoMantenimiento,
            String tecnicoResponsable, String fecha, String estado,
            String observaciones, boolean prioritario) {
        setNumeroOrden(numeroOrden);
        setEquipo(equipo);
        setTipoMantenimiento(tipoMantenimiento);
        setTecnicoResponsable(tecnicoResponsable);
        setFecha(fecha);
        setEstado(estado);
        setObservaciones(observaciones);
        setPrioritario(prioritario);
    }

    public int getNumeroOrden() {
        return numeroOrden;
    }

    public final void setNumeroOrden(int numeroOrden) {
        if (numeroOrden <= 0) {
            throw new IllegalArgumentException("El número de orden debe ser mayor que cero.");
        }
        this.numeroOrden = numeroOrden;
    }

    public EquipoMedico getEquipo() {
        return equipo;
    }

    public final void setEquipo(EquipoMedico equipo) {
        if (equipo == null || !equipo.validarDatos()) {
            throw new IllegalArgumentException("Debe seleccionar un equipo médico válido.");
        }
        this.equipo = equipo;
    }

    public String getTipoMantenimiento() {
        return tipoMantenimiento;
    }

    public final void setTipoMantenimiento(String tipoMantenimiento) {
        if (!tieneTexto(tipoMantenimiento)) {
            throw new IllegalArgumentException("El tipo de mantenimiento es obligatorio.");
        }
        String valor = tipoMantenimiento.trim();
        if (valor.equalsIgnoreCase("Preventivo")) {
            this.tipoMantenimiento = "Preventivo";
        } else if (valor.equalsIgnoreCase("Correctivo")) {
            this.tipoMantenimiento = "Correctivo";
        } else {
            throw new IllegalArgumentException("El tipo de mantenimiento debe ser Preventivo o Correctivo.");
        }
    }

    public String getTecnicoResponsable() {
        return tecnicoResponsable;
    }

    public final void setTecnicoResponsable(String tecnicoResponsable) {
        if (!tieneTexto(tecnicoResponsable)) {
            throw new IllegalArgumentException("El técnico responsable no puede quedar en blanco.");
        }
        this.tecnicoResponsable = tecnicoResponsable.trim();
    }

    public String getFecha() {
        return fecha;
    }

    public final void setFecha(String fecha) {
        if (!tieneTexto(fecha)) {
            throw new IllegalArgumentException("La fecha del servicio es obligatoria.");
        }
        String textoFecha = fecha.trim();
        LocalDate fechaValida = parsearFecha(textoFecha);
        if (fechaValida == null) {
            throw new IllegalArgumentException(
                    "Ingrese una fecha válida en formato dd/MM/aaaa (ejemplo: 13/12/2026).");
        }
        this.fecha = fechaValida.format(FORMATO_FECHA);
    }

    public String getEstado() {
        return estado;
    }

    public final void setEstado(String estado) {
        if (!tieneTexto(estado)) {
            throw new IllegalArgumentException("El estado del mantenimiento es obligatorio.");
        }
        String valor = estado.trim();
        if (valor.equalsIgnoreCase("Pendiente")) {
            this.estado = "Pendiente";
        } else if (valor.equalsIgnoreCase("En proceso")) {
            this.estado = "En proceso";
        } else if (valor.equalsIgnoreCase("Finalizado")) {
            this.estado = "Finalizado";
        } else {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En proceso o Finalizado.");
        }
    }

    public String getObservaciones() {
        return observaciones;
    }

    public final void setObservaciones(String observaciones) {
        this.observaciones = (observaciones == null) ? "" : observaciones.trim();
    }

    public boolean isPrioritario() {
        return prioritario;
    }

    public final void setPrioritario(boolean prioritario) {
        this.prioritario = prioritario;
    }

    public boolean estaFinalizada() {
        return "Finalizado".equalsIgnoreCase(estado);
    }

    @Override
    public boolean validarDatos() {
        return numeroOrden > 0
                && equipo != null && equipo.validarDatos()
                && ("Preventivo".equals(tipoMantenimiento) || "Correctivo".equals(tipoMantenimiento))
                && tieneTexto(tecnicoResponsable)
                && parsearFecha(fecha) != null
                && ("Pendiente".equals(estado) || "En proceso".equals(estado) || "Finalizado".equals(estado))
                && observaciones != null;
    }

    @Override
    public String exportarCSV() {
        return numeroOrden + ","
                + EquipoMedico.campoCSV(equipo.getNumeroSerie()) + ","
                + EquipoMedico.campoCSV(equipo.getNombre()) + ","
                + EquipoMedico.campoCSV(tipoMantenimiento) + ","
                + EquipoMedico.campoCSV(tecnicoResponsable) + ","
                + EquipoMedico.campoCSV(fecha) + ","
                + EquipoMedico.campoCSV(estado) + ","
                + (prioritario ? "Sí" : "No") + ","
                + EquipoMedico.campoCSV(observaciones);
    }

    @Override
    public String toString() {
        return "Orden #" + numeroOrden + " - " + equipo.getNumeroSerie()
                + " (" + tipoMantenimiento + " | " + estado + ")";
    }

    private static boolean tieneTexto(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    private static LocalDate parsearFecha(String texto) {
        if (!tieneTexto(texto)) {
            return null;
        }
        try {
            return LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            try {
                return LocalDate.parse(texto, FORMATO_ISO);
            } catch (DateTimeParseException ex2) {
                return null;
            }
        }
    }
}