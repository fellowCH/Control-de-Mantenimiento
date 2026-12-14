package Gestion;

import Modelo.EquipoImagen;
import Modelo.EquipoMedico;
import Modelo.EquipoMonitoreo;
import Modelo.OrdenMantenimiento;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Gestiona la persistencia local de equipos y órdenes y su exportación a CSV. */
public class GestorArchivos {

    private static final String CARPETA_DATOS = "datos";
    private static final String RUTA_EQUIPOS = CARPETA_DATOS + File.separator + "equipos.txt";
    private static final String RUTA_ORDENES = CARPETA_DATOS + File.separator + "ordenes.txt";
    private static final String SEPARADOR = "|";

    public void guardarSistema(GestorSistema gestor) throws IOException {
        if (gestor == null) {
            throw new IllegalArgumentException("El gestor del sistema es obligatorio.");
        }
        guardarEquipos(gestor.obtenerEquipos(), RUTA_EQUIPOS);
        guardarOrdenes(gestor.obtenerOrdenes(), RUTA_ORDENES);
    }

    public void cargarSistema(GestorSistema gestor) throws IOException {
        if (gestor == null) {
            throw new IllegalArgumentException("El gestor del sistema es obligatorio.");
        }
        List<EquipoMedico> equiposCargados = cargarEquipos(RUTA_EQUIPOS);
        GestorSistema temporal = new GestorSistema();
        for (EquipoMedico eq : equiposCargados) {
            temporal.registrarEquipo(eq);
        }
        List<OrdenMantenimiento> ordenesCargadas = cargarOrdenes(RUTA_ORDENES, temporal);
        gestor.reemplazarDatos(equiposCargados, ordenesCargadas);
    }

    public void guardarEquipos(List<EquipoMedico> equipos, String rutaArchivo) throws IOException {
        File archivo = prepararArchivoSalida(rutaArchivo);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            for (EquipoMedico eq : equipos) {
                String categoria;
                String detalle;
                if (eq instanceof EquipoImagen) {
                    categoria = "IMAGEN";
                    detalle = ((EquipoImagen) eq).getModalidadImagen();
                } else if (eq instanceof EquipoMonitoreo) {
                    categoria = "MONITOREO";
                    detalle = String.valueOf(((EquipoMonitoreo) eq).getCantidadParametros());
                } else {
                    continue;
                }

                String linea = String.join(SEPARADOR,
                        categoria,
                        escapar(eq.getNumeroSerie()),
                        escapar(eq.getNombre()),
                        escapar(eq.getMarca()),
                        escapar(eq.getModelo()),
                        escapar(eq.getUbicacion()),
                        escapar(detalle));
                writer.write(linea);
                writer.newLine();
            }
        }
    }

    public List<EquipoMedico> cargarEquipos(String rutaArchivo) throws IOException {
        List<EquipoMedico> equipos = new ArrayList<>();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return equipos;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = reader.readLine()) != null) {
                numeroLinea++;
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linea.split("\\|", -1);
                if (partes.length != 7) {
                    throw new IOException("Formato inválido en archivo de equipos (línea " + numeroLinea + ").");
                }

                String categoria = partes[0];
                String serie = desescapar(partes[1]);
                String nombre = desescapar(partes[2]);
                String marca = desescapar(partes[3]);
                String modelo = desescapar(partes[4]);
                String ubicacion = desescapar(partes[5]);
                String detalle = desescapar(partes[6]);

                try {
                    if ("IMAGEN".equals(categoria)) {
                        equipos.add(new EquipoImagen(nombre, marca, modelo, serie, ubicacion, detalle));
                    } else if ("MONITOREO".equals(categoria)) {
                        int parametros = Integer.parseInt(detalle);
                        equipos.add(new EquipoMonitoreo(nombre, marca, modelo, serie, ubicacion, parametros));
                    } else {
                        throw new IOException("Categoría de equipo desconocida en línea " + numeroLinea + ".");
                    }
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Datos corruptos en equipo (línea " + numeroLinea + "): " + ex.getMessage(), ex);
                }
            }
        }
        return equipos;
    }

    public void guardarOrdenes(List<OrdenMantenimiento> ordenes, String rutaArchivo) throws IOException {
        File archivo = prepararArchivoSalida(rutaArchivo);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            for (OrdenMantenimiento orden : ordenes) {
                String linea = String.join(SEPARADOR,
                        String.valueOf(orden.getNumeroOrden()),
                        escapar(orden.getEquipo().getNumeroSerie()),
                        escapar(orden.getTipoMantenimiento()),
                        escapar(orden.getTecnicoResponsable()),
                        escapar(orden.getFecha()),
                        escapar(orden.getEstado()),
                        String.valueOf(orden.isPrioritario()),
                        escapar(orden.getObservaciones()));
                writer.write(linea);
                writer.newLine();
            }
        }
    }

    public List<OrdenMantenimiento> cargarOrdenes(String rutaArchivo, GestorSistema gestor) throws IOException {
        List<OrdenMantenimiento> ordenes = new ArrayList<>();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return ordenes;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = reader.readLine()) != null) {
                numeroLinea++;
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linea.split("\\|", -1);
                if (partes.length != 8) {
                    throw new IOException("Formato inválido en archivo de órdenes (línea " + numeroLinea + ").");
                }

                try {
                    int numOrden = Integer.parseInt(partes[0]);
                    String serieEquipo = desescapar(partes[1]);
                    EquipoMedico equipo = gestor.buscarEquipo(serieEquipo);
                    if (equipo == null) {
                        throw new IOException("No existe el equipo con serie '" + serieEquipo
                                + "' asociado a la orden #" + numOrden + " (línea " + numeroLinea + ").");
                    }

                    String tipo = desescapar(partes[2]);
                    String tecnico = desescapar(partes[3]);
                    String fecha = desescapar(partes[4]);
                    String estado = desescapar(partes[5]);
                    boolean prioritario = Boolean.parseBoolean(partes[6]);
                    String observaciones = desescapar(partes[7]);

                    ordenes.add(new OrdenMantenimiento(
                            numOrden, equipo, tipo, tecnico, fecha, estado, observaciones, prioritario));
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Datos corruptos en orden (línea " + numeroLinea + "): " + ex.getMessage(), ex);
                }
            }
        }
        return ordenes;
    }

    public void exportarEquiposCSV(GestorSistema gestor, File archivoCSV) throws IOException {
        if (gestor == null || archivoCSV == null) {
            throw new IllegalArgumentException("El gestor y el archivo de destino son obligatorios.");
        }
        File archivo = prepararArchivoSalida(archivoCSV.getPath());
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF'); // BOM para compatibilidad de acentos en Microsoft Excel
            writer.write("Número de serie,Nombre,Marca,Modelo,Ubicación,Tipo de equipo,Detalle específico");
            writer.newLine();
            for (EquipoMedico equipo : gestor.obtenerEquipos()) {
                writer.write(equipo.exportarCSV());
                writer.newLine();
            }
        }
    }

    public void exportarOrdenesCSV(GestorSistema gestor, File archivoCSV) throws IOException {
        if (gestor == null || archivoCSV == null) {
            throw new IllegalArgumentException("El gestor y el archivo de destino son obligatorios.");
        }
        File archivo = prepararArchivoSalida(archivoCSV.getPath());
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            writer.write("Número de orden,Serie del equipo,Equipo,Tipo de mantenimiento,Técnico responsable,Fecha,Estado,Prioritario,Observaciones");
            writer.newLine();
            for (OrdenMantenimiento orden : gestor.obtenerOrdenes()) {
                writer.write(orden.exportarCSV());
                writer.newLine();
            }
        }
    }

    private File prepararArchivoSalida(String rutaArchivo) throws IOException {
        File archivo = new File(rutaArchivo);
        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists() && !carpetaPadre.mkdirs()) {
            throw new IOException("No se pudo crear el directorio: " + carpetaPadre.getAbsolutePath());
        }
        return archivo;
    }

    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\", "\\\\")
                .replace("|", "\\p")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private static String desescapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\n", "\n")
                .replace("\\p", "|")
                .replace("\\\\", "\\");
    }
}