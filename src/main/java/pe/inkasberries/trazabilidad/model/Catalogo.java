package pe.inkasberries.trazabilidad.model;

/**
 * Elemento genérico de catálogo (fundo, campo, variedad o campaña) para
 * poblar listas desplegables. {@code grupo} permite agrupar campos por fundo.
 */
public class Catalogo {

    private final int id;
    private final String nombre;
    private final String grupo;

    public Catalogo(int id, String nombre) {
        this(id, nombre, null);
    }

    public Catalogo(int id, String nombre, String grupo) {
        this.id = id;
        this.nombre = nombre;
        this.grupo = grupo;
    }

    public int getId() { return id; }

    public String getNombre() { return nombre; }

    public String getGrupo() { return grupo; }
}
