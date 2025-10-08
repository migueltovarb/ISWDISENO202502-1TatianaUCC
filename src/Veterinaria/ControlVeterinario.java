package Veterinaria;

import java.util.Date;

public class ControlVeterinario {
    private Date fecha;
    private TipoControl tipoControl;
    private String observaciones;
    private Mascota mascota;

    public ControlVeterinario() {}

    public ControlVeterinario(Date fecha, TipoControl tipoControl, String observaciones, Mascota mascota) {
        this.fecha = fecha;
        this.tipoControl = tipoControl;
        this.observaciones = observaciones;
        this.mascota = mascota;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public TipoControl getTipoControl() {
        return tipoControl;
    }

    public void setTipoControl(TipoControl tipoControl) {
        this.tipoControl = tipoControl;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    public void registrarControl() {
        System.out.println(" Control veterinario registrado para: " + mascota.getNombre());
    }

    public void editarControl() {
        System.out.println("Control veterinario actualizado para: " + mascota.getNombre());
    }

    public void consultarControl() {
        System.out.println("Consultando control del " + fecha + " para " + mascota.getNombre());
    }

    @Override
    public String toString() {
        return "[" + tipoControl + "] " + fecha + " - " + observaciones;
    }
}
