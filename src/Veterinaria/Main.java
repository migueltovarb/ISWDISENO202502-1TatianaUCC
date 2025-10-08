package Veterinaria;

import java.util.Date;

public class Main {
    public static void main(String[] args) {

        Dueño dueño1 = new Dueño("Laura Pérez", "1098765432", "3104567890");
        dueño1.registrarDueño();

        Mascota mascota1 = new Mascota("Firulais", "Perro", 3, dueño1);
        mascota1.registrarMascota();

        ControlVeterinario control1 = new ControlVeterinario(new Date(), TipoControl.VACUNA, "Vacuna antirrábica aplicada", mascota1);
        ControlVeterinario control2 = new ControlVeterinario(new Date(), TipoControl.CHEQUEO, "Chequeo general, todo normal", mascota1);
        ControlVeterinario control3 = new ControlVeterinario(new Date(), TipoControl.DESPARASITACION, "Desparasitación interna", mascota1);

        control1.registrarControl();
        control2.registrarControl();
        control3.registrarControl();

        mascota1.agregarControl(control1);
        mascota1.agregarControl(control2);
        mascota1.agregarControl(control3);
        
        mascota1.consultarHistorial();


        System.out.println("resumen " + mascota1.generarResumen());


        System.out.println("Datos completos:" + mascota1);
        System.out.println(dueño1);
    }
}
