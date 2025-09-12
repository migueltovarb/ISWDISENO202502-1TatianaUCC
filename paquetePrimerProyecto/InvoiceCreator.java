package paquetePrimerProyecto;

public class InvoiceCreator extends DocumentCreator {
    @Override
    public Document factoryMethod() {
        return new Invoice();
    }
}
