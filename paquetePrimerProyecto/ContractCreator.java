package paquetePrimerProyecto;

public class ContractCreator extends DocumentCreator {
    @Override
    public Document factoryMethod() {
        return new Contract();
    }
}
