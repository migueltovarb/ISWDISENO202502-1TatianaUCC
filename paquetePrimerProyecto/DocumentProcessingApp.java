package paquetePrimerProyecto;

public class DocumentProcessingApp {
    public static void main(String[] args) {
        DocumentCreator[] creators = {
            new InvoiceCreator(),
            new ContractCreator(),
            new FinancialReportCreator(),
            new DigitalCertificateCreator(),
            new TaxDeclarationCreator(),
            new UnknownDocumentCreator()
        };

        int success = 0;
        int fail = 0;

        for (DocumentCreator creator : creators) {
            boolean result = creator.processDocument();
            if (result) success++;
            else fail++;
        }

        System.out.println("Resumen: " + success + " documentos procesados correctamente, " + fail + " con error.");
    }
}
