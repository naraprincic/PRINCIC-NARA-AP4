package logica.modelo;

public class Usuario {
    private long id;
    private int dni;
    private String nombre, apellido, direccion, telefono, email, rol;

    public Usuario() {}

    public Usuario(long id, int dni, String nombre, String apellido, String direccion, String telefono, String email, String rol) {
        this.id = id; this.dni = dni; this.nombre = nombre; this.apellido = apellido;
        this.direccion = direccion; this.telefono = telefono; this.email = email; this.rol = rol;
    }

    public void setId(long id) { this.id = id; }
    public long getId() { return id; }
    public int getDni() { return dni; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
    public String getRol() { return rol; }
}