package Modelo;

/** Contrato para entregar los datos de una entidad al módulo de exportación. */
public interface IExportable {

    /** Devuelve una fila CSV sin escribir archivos. */
    String exportarCSV();
}
