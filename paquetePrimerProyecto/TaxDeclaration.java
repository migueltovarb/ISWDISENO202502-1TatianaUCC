package paquetePrimerProyecto;

public class TaxDeclaration implements Document {
    @Override
    public void process() {
        System.out.println("Procesando Declaración Tributaria en formato " + getFormat());
    }
    @Override
    public String getFormat() {
        return "CSV";
    }
    @Override
    public String getName() {
        return "Declaración Tributaria";
    }
}
