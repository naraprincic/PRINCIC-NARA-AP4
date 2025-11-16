package logica.util;

import logica.modelo.Usuario;

public class Sesion {
    private static Usuario usuarioActual;
    public static void setUsuarioActual(Usuario u) { usuarioActual = u; }
    public static Usuario getUsuarioActual() { return usuarioActual; }
}
