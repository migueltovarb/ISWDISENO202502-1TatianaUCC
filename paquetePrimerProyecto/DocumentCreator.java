package paquetePrimerProyecto;

import java.util.ArrayList;
import java.util.List;

public abstract class DocumentCreator {
    public abstract Document factoryMethod();

    public boolean processDocument() {
        Document doc = factoryMethod();
        System.out.println("Intentando procesar: " + doc.getName());
        try {
            validateFormat(doc.getFormat());
            doc.process();
            System.out.println("Documento procesado correctamente.\n");
            return true;
        } catch (Exception e) {
            System.out.println("Error en el procesamiento: " + e.getMessage() + "\n");
            return false;
        }
    }

    private void validateFormat(String format) throws Exception {
        List<String> validFormats = new ArrayList<>();
        validFormats.add("PDF");
        validFormats.add("DOCX");
        validFormats.add("XLSX");
        validFormats.add("TXT");
        validFormats.add("CSV");

        if (!validFormats.contains(format)) {
            throw new Exception("Formato no válido: " + format);
        }
    }
}
