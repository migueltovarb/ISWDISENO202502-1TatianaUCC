package Veterinaria;

import java.util.ArrayList;
import java.util.List;

public class Mascota {
    private String nombre;
    private String especie;
    private int edad;
    private Dueño dueño;
    private List<ControlVeterinario> controles;

    public Mascota() {
        controles = new ArrayList<>();
    }

    public Mascota(String nombre, String especie, int edad, Dueño dueño) {
        this.nombre = nombre;
        this.especie = especie;
        this.edad = edad;
        this.dueño = dueño;
        this.controles = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public Dueño getDueño() {
        return dueño;
    }

    public void setDueño(Dueño dueño) {
        this.dueño = dueño;
    }

    public List<ControlVeterinario> getControles() {
        return controles;
    }

    public void agregarControl(ControlVeterinario control) {
        controles.add(control);
    }

    public void registrarMascota() {
        System.out.println("Mascota registrada: " + nombre);
    }

    public void actualizarDatos() {
        System.out.println("Datos actualizados para la mascota: " + nombre);
    }

    public void consultarHistorial() {
        System.out.println("\n📋 Historial médico de " + nombre + ":");
        for (ControlVeterinario c : controles) {
            System.out.println(" - " + c);
        }
    }

    public String generarResumen() {
        return " Mascota: " + nombre + " (" + especie + "), Controles realizados: " + controles.size();
    }

    @Override
    public String toString() {
        return "Mascota: " + nombre + " | Especie: " + especie + " | Edad: " + edad + 
               " | Dueño: " + dueño.getNombreCompleto();
    }
}
