package Principal;

import Gestion.GestorArchivos;
import Gestion.GestorSistema;
import Modelo.EquipoImagen;
import Modelo.EquipoMonitoreo;
import Modelo.OrdenMantenimiento;
import Vista.FrmPrincipal;
import java.awt.EventQueue;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            GestorSistema gestor = new GestorSistema();
            GestorArchivos archivos = new GestorArchivos();

            try {
                archivos.cargarSistema(gestor);
            } catch (IOException ex) {
                System.err.println("Aviso al cargar datos: " + ex.getMessage());
            }

            if (gestor.contarEquipos() == 0) {
                EquipoImagen rx = new EquipoImagen(
                        "Rayos X Digital", "Siemens", "Multix Impact", "RX-1001", "Radiología", "Rayos X");
                EquipoMonitoreo monitor = new EquipoMonitoreo(
                        "Monitor Multiparámetro", "Philips", "IntelliVue MX40", "MN-2001", "UCI", 6);

                gestor.registrarEquipo(rx);
                gestor.registrarEquipo(monitor);

                gestor.registrarOrden(new OrdenMantenimiento(
                        101, rx, "Preventivo", "Carlos Méndez", "13/12/2026",
                        "Pendiente", "Revisión general anual", false));
                gestor.registrarOrden(new OrdenMantenimiento(
                        102, monitor, "Correctivo", "Ana López", "13/12/2026",
                        "En proceso", "Falla en sensor de SpO2", true));
            }

            new FrmPrincipal(gestor).setVisible(true);
        });
    }
}