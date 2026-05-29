package model;

public class Categoria {
    private int id;       // id_categoria
    private String nombre; // nombre de la categoría

    // **Constructor vacío (necesario para new Categoria() + setters)**
    public Categoria() {}

    // Constructor completo
    public Categoria(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public String toString() { return nombre; }
}
