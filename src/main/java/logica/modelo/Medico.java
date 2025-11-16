package logica.modelo;

public class Medico {
    private long idUsuario;
    private String nombre;
    private String apellido;
    private String matricula;
    private String especialidades;

    public Medico(long idUsuario, String nombre, String apellido, String matricula) {
        this(idUsuario, nombre, apellido, matricula, null);
    }

    public Medico(long idUsuario, String nombre, String apellido, String matricula, String especialidades) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.matricula = matricula;
        this.especialidades = especialidades;
    }

    public long getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getMatricula() { return matricula; }

    public String getEspecialidades() {
        return especialidades == null ? "" : especialidades;
    }

    @Override
    public String toString() {
        String ape = apellido == null ? "" : apellido;
        String nom = nombre == null ? "" : nombre;
        if (ape.isBlank()) return nom;
        if (nom.isBlank()) return ape;
        return ape + ", " + nom;
    }
}
