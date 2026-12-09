package Modelo;

/** Contrato que permite al gestor consultar si un objeto cumple sus propias reglas. */
public interface IValidable {

    /** Indica si los atributos del objeto cumplen sus reglas de validación. */
    boolean validarDatos();
}
