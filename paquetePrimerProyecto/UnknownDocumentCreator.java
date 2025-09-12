package paquetePrimerProyecto;

public class UnknownDocumentCreator extends DocumentCreator {
    @Override
    public Document factoryMethod() {
        return new UnknownDocument();
    }
}
