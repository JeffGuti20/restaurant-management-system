package model;

public class Usuario {
    private int idUsuario;
    private String nombre;
    private String correo;
    private String direccion; // nueva propiedad
    private String contraseña;
    private Rol rol;

    // Constructor completo
    public Usuario(int idUsuario, String nombre, String correo, String direccion, String contraseña, Rol rol){
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.direccion = direccion;
        this.contraseña = contraseña;
        this.rol = rol;
    }

    // Constructor para registro (sin id, se asigna en BD)
    public Usuario(String nombre, String correo, String direccion, String contraseña, Rol rol){
        this.nombre = nombre;
        this.correo = correo;
        this.direccion = direccion;
        this.contraseña = contraseña;
        this.rol = rol;
    }

    // Getters y setters
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getDireccion() { return direccion; } // nuevo getter
    public void setDireccion(String direccion) { this.direccion = direccion; } // nuevo setter

    public String getContraseña() { return contraseña; }
    public void setContraseña(String contraseña) { this.contraseña = contraseña; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}
