package co.edu.univalle.poe.mvc.model;




public class RegistroHistorial {
    private String nombre;
    private String palabra;
    private String resultado;
    private int errores;

    public RegistroHistorial(String nombre, String palabra, String resultado, int errores) {
        this.nombre = nombre;
        this.palabra = palabra;
        this.resultado = resultado;
        this.errores = errores;
    }

    /*Crea la linea que se guarda en el historial.txt. Ejemplo: Sara,palabra,Victoria,2*/
    public String toLinea() {
        return nombre + "," + palabra + "," + resultado + "," + errores;
    }

    /*Esta seccion es para leer e interpretar cada linea del historial.txt y asi poder
    mostrarla en la app*/
    public static RegistroHistorial fromLinea(String linea) {
        /* split(",") parte el texto en pedazos usando la coma como divisor.
        "Sara,palabra,Victoria,2" queda en 4 partes*/
        String[] partes = linea.split(",");
        String nombre = partes[0];
        String palabra = partes[1];
        String resultado = partes[2];
        // Integer.parseInt convierte el texto "2" en el número 2.
        int errores = Integer.parseInt(partes[3].trim());
        return new RegistroHistorial(nombre, palabra, resultado, errores);
    }

    public String getNombre() {
        return nombre;
    }

    public String getPalabra() {
        return palabra;
    }

    public String getResultado() {
        return resultado;
    }

    public int getErrores() {
        return errores;
    }

}
