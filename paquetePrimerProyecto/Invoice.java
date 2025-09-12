package paquetePrimerProyecto;

public class Invoice implements Document {
    @Override
    public void process() {
        System.out.println("Procesando Factura Electrónica en formato " + getFormat());
    }
    @Override
    public String getFormat() {
        return "PDF";
    }
    @Override
    public String getName() {
        return "Factura Electrónica";
    }
}
