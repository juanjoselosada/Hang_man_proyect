package co.edu.univalle.poe.mvc.model;

public class Jugador {
    private static final int LONGITUD_MAXIMA = 20;

    private final String nombre;

    public Jugador(String nombre) {
        if (!nombreValido(nombre)) {
            throw new IllegalArgumentException(
                    "El nombre no puede estar vacío, tener más de " + LONGITUD_MAXIMA
                            + " caracteres ni contener ','");
        }

        this.nombre = nombre.trim();
    }

    public static boolean nombreValido(String nombre) {

        if (nombre == null) {
            return false;}

        String limpio = nombre.trim();

        if (limpio.isEmpty() || limpio.length() > LONGITUD_MAXIMA || limpio.contains(";")) {
            return false;}

        return true;
    }

    public String getNombre() {
        return nombre;
    }

}