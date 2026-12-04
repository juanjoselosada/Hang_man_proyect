package co.edu.univalle.poe.mvc.model;

public class Jugador {

    private final String nombre;

    public Jugador(String nombre) {
        if (!nombreValido(nombre)) {
            throw new IllegalArgumentException(
                    "El nombre no puede estar vacío, tener más de 20 caracteres ni contener ';'");
        }

        this.nombre = nombre.trim();
    }

    public static boolean nombreValido(String nombre) {

        if (nombre == null) {
            return false;}

        String limpio = nombre.trim();

        if (limpio.isEmpty() || limpio.length() > 20 || limpio.contains(";")) {
            return false;}

        return true;
    }

    public String getNombre() {
        return nombre;
    }

}