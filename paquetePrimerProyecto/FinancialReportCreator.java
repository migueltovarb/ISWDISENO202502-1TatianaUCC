package paquetePrimerProyecto;

public class FinancialReportCreator extends DocumentCreator {
    @Override
    public Document factoryMethod() {
        return new FinancialReport();
    }
}
