package co.edu.univalle.poe.mvc.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static java.nio.file.Path.of;

public class GestorArchivos {
    private static final Path RUTA_PALABRAS = Path.of("src", "main", "java", "co", "edu", "univalle", "poe", "mvc", "model", "palabras.txt");
    private static final Path RUTA_HISTORIAL = Path.of("src", "main", "java", "co", "edu", "univalle", "poe", "mvc", "model", "historial.txt");

    // Sirve para sacar números al azar para elegir la palabra
    private final Random random = new Random();

    /*Este metodo lee palabras.txt línea por línea y devuelve las palabras en una lista.
    Si el archivo falta o está vacío, lanza un error con un mensaje claro para que la
    pantalla se lo muestre al jugador.*/
    public List<String> leerPalabras() throws IOException {
        if (!Files.exists(RUTA_PALABRAS)) {
            throw new IOException("No se encontró el palabras.txt");
        }
        List<String> palabras = new ArrayList<>();

        /* BufferedReader lee el archivo línea por línea.
        El try(...) lo cierra solo cuando termina. */
        try (BufferedReader lector = Files.newBufferedReader(RUTA_PALABRAS, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                // trim() quita espacios sobrantes; se ignoran las líneas vacías.
                String palabra = linea.trim();
                if (!palabra.isEmpty()) {
                    palabras.add(palabra);
                }
            }
        }
        if (palabras.isEmpty()) {
            throw new IOException("El archivo palabras.txt está vacío");
        }
        return palabras;
    }

    // Elige una palabra al azar de la lista que se leyó del archivo.
    public String elegirPalabraAleatoria() throws IOException {
        List<String> palabras = leerPalabras();
        int posicion = random.nextInt(palabras.size());
        return palabras.get(posicion);
    }

    /*Agrega UNA línea al final de historial.txt.
    CREATE: crea el archivo si todavía no existe.
    APPEND: escribe al final, así se conservan los registros anteriores.*/
    public void guardarRegistro(RegistroHistorial registro) throws IOException {
        // BufferedWriter escribe texto en el archivo.
        try (BufferedWriter escritor = Files.newBufferedWriter(RUTA_HISTORIAL, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            escritor.write(registro.toLinea());
            escritor.newLine(); // salto de línea para que el próximo registro quede aparte
        }
    }

    /*Lee historial.txt y convierte cada línea en un RegistroHistorial, esto
    para que el usuario pueda verlo */
    public List<RegistroHistorial> leerHistorial() throws IOException {
        List<RegistroHistorial> registros = new ArrayList<>();
        try (BufferedReader lector = Files.newBufferedReader(RUTA_HISTORIAL, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    registros.add(RegistroHistorial.fromLinea(linea));
                }
            }
        }
        return registros;
    }

    // Dice si historial.txt ya existe (así se sabe si hay partidas guardadas).
    public boolean historialExiste() {
        return Files.exists(RUTA_HISTORIAL);
    }

}

