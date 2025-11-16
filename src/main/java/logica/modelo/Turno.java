package logica.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Turno {

    private long idTurno;

    private LocalDate fecha;
    private LocalTime hora;
    private String especialidad;
    private String medico;
    private String estado;

    public Turno(long idTurno, LocalDate fecha, LocalTime hora, String especialidad, String medico, String estado) {
        this.idTurno = idTurno;
        this.fecha = fecha;
        this.hora = hora;
        this.especialidad = especialidad;
        this.medico = medico;
        this.estado = estado;
    }

    public long getId() {
        return idTurno;
    }
    public long getIdTurno() {
        return idTurno;
    }
    public LocalDate getFecha() {
        return fecha;
    }
    public LocalTime getHora() {
        return hora;
    }
    public String getEspecialidad() {
        return especialidad;
    }
    public String getMedico() {
        return medico;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
