package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.EstadoPartida;
import co.edu.univalle.poe.mvc.model.GestorArchivos;
import co.edu.univalle.poe.mvc.model.Jugador;
import co.edu.univalle.poe.mvc.model.Partida;
import co.edu.univalle.poe.mvc.model.RegistroHistorial;
import co.edu.univalle.poe.mvc.model.ResultadoJugada;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.List;

public class HelloController {

    // Estos elementos vienen del archivo hello-view.fxml (por su fx:id).
    @FXML private TextField cajaNombre;
    @FXML private HBox contenedorLetras;
    @FXML private Label mensaje;
    @FXML private Label intentos;

    private GestorArchivos gestor = new GestorArchivos();
    private Partida partida;      // la partida actual (null si todavía no se ha iniciado)
    private Label[] casillas;     // una casilla por cada letra de la palabra

    // Se ejecuta al presionar el botón "Nueva partida".
    @FXML
    private void nuevaPartida() {
        String nombre = cajaNombre.getText();

        if (!Jugador.nombreValido(nombre)) {
            mensaje.setText("Ingresa un nombre válido");
            return;
        }
        try {
            String palabra = gestor.elegirPalabraAleatoria();
            Jugador jugador = new Jugador(nombre);
            partida = new Partida(jugador, palabra);
        } catch (IOException e) {
            mensaje.setText(e.getMessage());
            return;
        }

        crearCasillas();
        actualizarPantalla();
        mensaje.setText("Pulsa una letra en el teclado");
        contenedorLetras.requestFocus(); // para que reciba las teclas
    }

    // Se ejecuta cada vez que se escribe una tecla (con el foco en contenedorLetras).
    @FXML
    private void teclaPulsada(KeyEvent evento) {
        if (partida == null) {
            return;
        }

        String texto = evento.getCharacter();
        if (texto.isEmpty()) {
            return;
        }
        char letra = texto.charAt(0);

        ResultadoJugada resultado = partida.procesarLetra(letra);

        if (resultado == ResultadoJugada.ACIERTO) {
            mensaje.setText("¡Bien! La letra está en la palabra");
        } else if (resultado == ResultadoJugada.FALLO) {
            mensaje.setText("Esa letra no está en la palabra");
        } else if (resultado == ResultadoJugada.LETRA_REPETIDA) {
            mensaje.setText("Ya probaste esa letra");
        } else if (resultado == ResultadoJugada.DATO_INVALIDO) {
            mensaje.setText("Solo se permiten letras de la a a la z");
        } else if (resultado == ResultadoJugada.PARTIDA_TERMINADA) {
            mensaje.setText("La partida ya terminó. Pulsa Nueva partida");
        }

        actualizarPantalla();

        // Si esta jugada fue la que terminó la partida, se guarda el resultado.
        if (partida.estaTerminada()
                && (resultado == ResultadoJugada.ACIERTO || resultado == ResultadoJugada.FALLO)) {
            terminarPartida();
        }
    }

    // Se ejecuta al presionar el botón "Ver Historial".
    @FXML
    private void verHistorial() {
        if (!gestor.historialExiste()) {
            mensaje.setText("No hay partidas guardadas");
            return;
        }

        try {
            List<RegistroHistorial> registros = gestor.leerHistorial();
            String texto = "";
            for (RegistroHistorial registro : registros) {
                texto = texto + registro.getNombre() + " - " + registro.getPalabra()
                        + " - " + registro.getResultado()
                        + " - errores: " + registro.getErrores() + "\n";
            }

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Historial");
            alerta.setHeaderText("Partidas anteriores");
            alerta.setContentText(texto);
            alerta.showAndWait();
        } catch (IOException e) {
            mensaje.setText("No se pudo leer el historial");
        }

        if (partida != null) {
            contenedorLetras.requestFocus(); // para seguir jugando con el teclado
        }
    }

    // Crea una casilla (Label) por cada letra de la palabra secreta.
    private void crearCasillas() {
        contenedorLetras.getChildren().clear();
        casillas = new Label[partida.getCantidadLetras()];

        for (int i = 0; i < casillas.length; i++) {
            Label casilla = new Label("_");
            casilla.setPrefWidth(28);
            casilla.setPrefHeight(25);
            casilla.setAlignment(Pos.CENTER);
            casilla.setStyle("-fx-border-color: black;");
            casillas[i] = casilla;
            contenedorLetras.getChildren().add(casilla);
        }
    }

    // Copia el estado de la partida a lo que se ve en pantalla.
    private void actualizarPantalla() {
        for (int i = 0; i < casillas.length; i++) {
            casillas[i].setText(String.valueOf(partida.getLetraEn(i)));
        }
        intentos.setText("Intentos restantes: " + partida.getIntentosRestantes());
    }

    // Muestra el resultado final y guarda la partida en el historial.
    private void terminarPartida() {
        String resultado;

        if (partida.getEstado() == EstadoPartida.VICTORIA) {
            resultado = "Victoria";
            mensaje.setText("¡Ganaste! Pulsa Nueva partida para jugar otra vez");
        } else {
            resultado = "Derrota";
            mensaje.setText("Perdiste. La palabra era " + partida.getPalabraSecreta());
        }

        RegistroHistorial registro = new RegistroHistorial(
                partida.getJugador().getNombre(),
                partida.getPalabraSecreta(),
                resultado,
                partida.getErrores());

        try {
            gestor.guardarRegistro(registro);
        } catch (IOException e) {
            mensaje.setText("No se pudo guardar el historial");
        }
    }
}