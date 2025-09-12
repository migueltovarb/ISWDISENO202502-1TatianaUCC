package paquetePrimerProyecto;

public class TaxDeclarationCreator extends DocumentCreator {
    @Override
    public Document factoryMethod() {
        return new TaxDeclaration();
    }
}
