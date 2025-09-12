package paquetePrimerProyecto;

public class Contract implements Document {
    @Override
    public void process() {
        System.out.println("Procesando Contrato Legal en formato " + getFormat());
    }
    @Override
    public String getFormat() {
        return "DOCX";
    }
    @Override
    public String getName() {
        return "Contrato Legal";
    }
}
