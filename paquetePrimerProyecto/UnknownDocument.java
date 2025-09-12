package paquetePrimerProyecto;

public class UnknownDocument implements Document {
    @Override
    public void process() {
        System.out.println("Procesando Documento Desconocido en formato " + getFormat());
    }
    @Override
    public String getFormat() {
        return "XML";
    }
    @Override
    public String getName() {
        return "Documento Desconocido";
    }
}
