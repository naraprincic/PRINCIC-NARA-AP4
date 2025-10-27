package logica.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Slot {
    private LocalDate dia;
    private LocalTime hora;
    public Slot(LocalDate d, LocalTime h) { this.dia = d; this.hora = h; }
    public LocalDate getDia() { return dia; }
    public LocalTime getHora() { return hora; }


}
