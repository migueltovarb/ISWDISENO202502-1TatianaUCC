package paquetePrimerProyecto;

public class DigitalCertificate implements Document {
    @Override
    public void process() {
        System.out.println("Procesando Certificado Digital en formato " + getFormat());
    }
    @Override
    public String getFormat() {
        return "TXT";
    }
    @Override
    public String getName() {
        return "Certificado Digital";
    }
}
