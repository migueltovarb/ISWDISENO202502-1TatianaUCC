package Veterinaria;

public class Dueño {
    private String nombreCompleto;
    private String documento;
    private String numeroTelefono;

    public Dueño() {}

    public Dueño(String nombreCompleto, String documento, String numeroTelefono) {
        this.nombreCompleto = nombreCompleto;
        this.documento = documento;
        this.numeroTelefono = numeroTelefono;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getTelefono() {
        return numeroTelefono;
    }

    public void setTelefono(String telefono) {
        this.numeroTelefono = telefono;
    }

    public void registrarDueño() {
        System.out.println("Dueño registrado: " + nombreCompleto);
    }

    public void actualizarDatos() {
        System.out.println("Datos del dueño actualizados: " + nombreCompleto);
    }

    public void consultarMascotas() {
        System.out.println("Consultando mascotas del dueño: " + nombreCompleto);
    }

    @Override
    public String toString() {
        return "Dueño: " + nombreCompleto + " | Documento: " + documento + " | Teléfono: " + numeroTelefono;
    }
}
