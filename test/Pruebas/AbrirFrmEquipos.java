package Pruebas;

import Gestion.GestorSistema;
import Vista.FrmEquipos;
import java.awt.EventQueue;

public class AbrirFrmEquipos {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            GestorSistema gestorDePrueba = new GestorSistema();
            FrmEquipos formulario = new FrmEquipos(gestorDePrueba);
            formulario.setVisible(true);
        });
    }
}
