package paquetePrimerProyecto;

public class FinancialReport implements Document {
    @Override
    public void process() {
        System.out.println("Procesando Reporte Financiero en formato " + getFormat());
    }
    @Override
    public String getFormat() {
        return "XLSX";
    }
    @Override
    public String getName() {
        return "Reporte Financiero";
    }
}
