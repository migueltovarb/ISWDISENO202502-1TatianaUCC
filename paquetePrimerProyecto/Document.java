package paquetePrimerProyecto;

public interface Document {
    void process() throws Exception;
    String getFormat();
    String getName();
}
