package Pruebas;

import Gestion.GestorSistema;
import Vista.FrmEquipos;
import java.awt.EventQueue;

/** Abre el formulario por separado con un gestor de prueba en memoria. */
public class AbrirFrmEquipos {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            GestorSistema gestorDePrueba = new GestorSistema();
            FrmEquipos formulario = new FrmEquipos(gestorDePrueba);
            formulario.setVisible(true);
        });
    }
}
