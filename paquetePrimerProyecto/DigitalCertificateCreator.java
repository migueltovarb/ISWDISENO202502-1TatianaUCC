package paquetePrimerProyecto;

public class DigitalCertificateCreator extends DocumentCreator {
    @Override
    public Document factoryMethod() {
        return new DigitalCertificate();
    }
}
