
package Servidor;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;

import Modelo.Jugador;
import Modelo.Partida;
import Modelo.Mensaje;

public class ManejadorJugador extends Thread {

    private Socket socket;
    private Jugador jugador;
    private Partida partida;
    private ManejadorJugador oponente;

    private ObjectInputStream entrada;
    private ObjectOutputStream salida;

    private Set<String> barcosColocados;
    private volatile boolean listo;

    public ManejadorJugador(Socket socket, Jugador jugador, Partida partida) {

        this.socket = socket;
        this.jugador = jugador;
        this.partida = partida;

        this.barcosColocados = new HashSet<>();
        this.listo = false;
    }

    public void setOponente(ManejadorJugador oponente) {
        this.oponente = oponente;
    }

    public ManejadorJugador getOponente() {
        return oponente;
    }

    public boolean isListo() {
        return listo;
    }

    @Override
    public void run() {

        try {

            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();

            entrada = new ObjectInputStream(socket.getInputStream());

            enviarMensaje(new Mensaje(
                    "BIENVENIDA",
                    "Bienvenido a Batalla Naval. Sos " + jugador.getNombre()
            ));

            System.out.println(jugador.getNombre() + " conectado.");

            while (!socket.isClosed()) {

                Object objeto = entrada.readObject();

                if (objeto instanceof Mensaje) {

                    Mensaje mensaje = (Mensaje) objeto;

                    procesarMensaje(mensaje);
                }
            }

        } catch (IOException e) {

            System.out.println("Conexión perdida: " + jugador.getNombre());

        } catch (ClassNotFoundException e) {

            System.out.println("Error al recibir un mensaje.");

        } finally {

            cerrarConexion();
        }
    }

    private void procesarMensaje(Mensaje mensaje) {

        synchronized (partida) {

            if ("COLOCAR_BARCO".equals(mensaje.getTipo())) {

                colocarBarco(mensaje);

            } else if ("DISPARAR".equals(mensaje.getTipo())) {

                realizarDisparo(mensaje);
            }
        }
    }

    private void colocarBarco(Mensaje mensaje) {

        if (listo) {

            enviarMensaje(new Mensaje(
                    "ERROR",
                    "Ya terminaste de colocar tus barcos."
            ));

            return;
        }

        String nombre = mensaje.getNombreBarco();
        int longitud = mensaje.getLongitud();

        if (!esBarcoValido(nombre, longitud)) {

            enviarMensaje(new Mensaje(
                    "ERROR",
                    "El nombre o la longitud del barco no son válidos."
            ));

            return;
        }

        if (barcosColocados.contains(nombre)) {

            enviarMensaje(new Mensaje(
                    "ERROR",
                    "Ya colocaste ese barco."
            ));

            return;
        }

        boolean colocado = jugador.getTablero().colocarBarco(
                nombre,
                mensaje.getFila(),
                mensaje.getColumna(),
                longitud,
                mensaje.isHorizontal()
        );

        if (!colocado) {

            enviarMensaje(new Mensaje(
                    "ERROR",
                    "No se pudo colocar el barco. Revisá la posición."
            ));

            return;
        }

        barcosColocados.add(nombre);

        enviarMensaje(new Mensaje(
                "BARCO_OK",
                "Barco " + nombre + " colocado correctamente. "
                + barcosColocados.size() + "/5"
        ));

        System.out.println(
                jugador.getNombre() + " colocó el barco " + nombre
        );

        if (barcosColocados.size() == 5) {

            listo = true;

            enviarMensaje(new Mensaje(
                    "ESPERAR",
                    "Terminaste de colocar tus barcos. "
                    + "Esperando al otro jugador..."
            ));

            System.out.println(jugador.getNombre() + " está listo.");

            comprobarInicioPartida();
        }
    }

    private boolean esBarcoValido(String nombre, int longitud) {

        if (nombre == null) {
            return false;
        }

        switch (nombre) {

            case "Portaaviones":
                return longitud == 5;

            case "Acorazado":
                return longitud == 4;

            case "Crucero":
            case "Submarino":
                return longitud == 3;

            case "Destructor":
                return longitud == 2;

            default:
                return false;
        }
    }

    private void comprobarInicioPartida() {

        if (oponente == null) {

            System.out.println("ERROR: " + jugador.getNombre()
                    + " no tiene oponente asignado.");

            return;
        }

        System.out.println("Comprobando inicio:");

        System.out.println(jugador.getNombre() + " listo: " + listo);

        System.out.println(oponente.jugador.getNombre()
                + " listo: " + oponente.isListo());

        if (listo && oponente.isListo()) {

            System.out.println("¡LOS DOS JUGADORES ESTÁN LISTOS!");

            enviarMensaje(new Mensaje(
                    "INICIO",
                    "¡La partida comienza!"
            ));

            oponente.enviarMensaje(new Mensaje(
                    "INICIO",
                    "¡La partida comienza!"
            ));

            // Enviar los tableros personalizados a ambos jugadores.
            enviarEstadoTableros();
            oponente.enviarEstadoTableros();

            if (partida.getJugadorActual() == jugador) {

                enviarMensaje(new Mensaje(
                        "TURNO",
                        "Es tu turno."
                ));

                oponente.enviarMensaje(new Mensaje(
                        "TURNO",
                        "Esperá el turno de tu oponente."
                ));

            } else {

                oponente.enviarMensaje(new Mensaje(
                        "TURNO",
                        "Es tu turno."
                ));

                enviarMensaje(new Mensaje(
                        "TURNO",
                        "Esperá el turno de tu oponente."
                ));
            }

            System.out.println("Partida iniciada correctamente.");

        } else {

            System.out.println(
                    "Todavía falta que un jugador esté listo."
            );
        }
    }

    // Construye y envía los tableros correspondientes a este jugador.
    private void enviarEstadoTableros() {

        if (oponente == null) {
            return;
        }

        StringBuilder contenido = new StringBuilder();

        contenido.append("\n========== TU TABLERO ==========\n");

        contenido.append(
                jugador.getTablero().generarRepresentacion(false)
        );

        contenido.append("\n======= TABLERO ENEMIGO =======\n");

        contenido.append(
                oponente.jugador.getTablero().generarRepresentacion(true)
        );

        contenido.append(
                jugador.getTablero().obtenerEstadoBarcos()
        );

        enviarMensaje(new Mensaje(
                "TABLEROS",
                contenido.toString()
        ));
    }

    private void realizarDisparo(Mensaje mensaje) {

        if (!listo || oponente == null || !oponente.isListo()) {

            enviarMensaje(new Mensaje(
                    "ERROR",
                    "La partida todavía no comenzó."
            ));

            return;
        }

        if (partida.isTerminada()) {

            enviarMensaje(new Mensaje(
                    "ERROR",
                    "La partida ya terminó."
            ));

            return;
        }

        if (partida.getJugadorActual() != jugador) {

            enviarMensaje(new Mensaje(
                    "ERROR",
                    "No es tu turno."
            ));

            return;
        }

        String resultado = partida.realizarDisparo(
                mensaje.getFila(),
                mensaje.getColumna()
        );

        // Los disparos inválidos no cambian el turno.
        if (resultado.equals("Posicion fuera del tablero")
                || resultado.equals("Ya disparaste en esta posicion")) {

            enviarMensaje(new Mensaje("ERROR", resultado));

            enviarMensaje(new Mensaje(
                    "TURNO",
                    "Es tu turno."
            ));

            return;
        }

        enviarMensaje(new Mensaje("RESULTADO", resultado));

        oponente.enviarMensaje(new Mensaje(
                "OPONENTE_DISPARO",
                jugador.getNombre() + " realizó un disparo en fila "
                + mensaje.getFila() + ", columna " + mensaje.getColumna()
                + ". Resultado: " + resultado
        ));

        // Actualizar los tableros de ambos jugadores.
        enviarEstadoTableros();
        oponente.enviarEstadoTableros();

        if (partida.isTerminada()) {

            enviarMensaje(new Mensaje(
                    "FIN",
                    "¡Ganaste la partida!"
            ));

            oponente.enviarMensaje(new Mensaje(
                    "FIN",
                    "Perdiste la partida."
            ));

            System.out.println(
                    "Ganador: " + partida.getGanador().getNombre()
            );

        } else {

            if (partida.getJugadorActual() == jugador) {

                enviarMensaje(new Mensaje(
                        "TURNO",
                        "Es tu turno."
                ));

                oponente.enviarMensaje(new Mensaje(
                        "TURNO",
                        "Es el turno de tu oponente."
                ));

            } else {

                enviarMensaje(new Mensaje(
                        "TURNO",
                        "Es el turno de tu oponente."
                ));

                oponente.enviarMensaje(new Mensaje(
                        "TURNO",
                        "Es tu turno."
                ));
            }
        }
    }

    private synchronized void enviarMensaje(Mensaje mensaje) {

        try {

            if (salida != null) {

                salida.writeObject(mensaje);
                salida.flush();
                salida.reset();
            }

        } catch (IOException e) {

            System.out.println(
                    "No se pudo enviar el mensaje a " + jugador.getNombre()
            );
        }
    }

    private void cerrarConexion() {

        try {

            if (entrada != null) {
                entrada.close();
            }

            if (salida != null) {
                salida.close();
            }

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (IOException e) {

            System.out.println("Error al cerrar la conexión.");
        }
    }
}
