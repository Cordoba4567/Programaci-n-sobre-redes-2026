package Cliente;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import Modelo.Mensaje;

public class ClienteBatallaNaval {

    private static final String IP_SERVIDOR = "192.168.1.37";
    private static final int PUERTO = 5000;

    private static final String[] NOMBRES = {
        "Portaaviones",
        "Acorazado",
        "Crucero",
        "Submarino",
        "Destructor"
    };

    private static final int[] LONGITUDES = {
        5, 4, 3, 3, 2
    };

    public static void main(String[] args) {

        try (
            Socket socket = new Socket(IP_SERVIDOR, PUERTO);
            Scanner teclado = new Scanner(System.in)
        ) {

            System.out.println("================================");
            System.out.println("       BATALLA NAVAL");
            System.out.println("================================");

            System.out.println("Conectando al servidor...");

            ObjectOutputStream salida =
                    new ObjectOutputStream(socket.getOutputStream());

            salida.flush();

            ObjectInputStream entrada =
                    new ObjectInputStream(socket.getInputStream());

            Mensaje bienvenida = (Mensaje) entrada.readObject();

            System.out.println("\n" + bienvenida.getContenido());

            BlockingQueue<Mensaje> respuestasColocacion =
                    new LinkedBlockingQueue<>();

            AtomicBoolean colocando = new AtomicBoolean(true);
            AtomicBoolean partidaIniciada = new AtomicBoolean(false);
            AtomicBoolean miTurno = new AtomicBoolean(false);
            AtomicBoolean partidaTerminada = new AtomicBoolean(false);

            // Hilo encargado de recibir mensajes
            Thread receptor = new Thread(() -> {

                try {

                    while (!socket.isClosed()) {

                        Object objeto = entrada.readObject();

                        if (objeto instanceof Mensaje) {

                            Mensaje mensaje = (Mensaje) objeto;

                            String tipo = mensaje.getTipo();

                            if (tipo.equals("BARCO_OK")
                                    || tipo.equals("ERROR")) {

                                if (colocando.get()) {
                                    respuestasColocacion.offer(mensaje);
                                    continue;
                                }
                            }

                            System.out.println(
                                    "\n[ SERVIDOR ] " + mensaje.getContenido()
                            );

                            if (tipo.equals("INICIO")) {
                                partidaIniciada.set(true);
                            }

                            if (tipo.equals("TURNO")) {

                                miTurno.set(
                                    mensaje.getContenido().equals("Es tu turno.")
                                );
                            }

                            if (tipo.equals("FIN")) {
                                partidaTerminada.set(true);
                                miTurno.set(false);
                            }
                        }
                    }

                } catch (IOException | ClassNotFoundException e) {

                    if (!socket.isClosed()) {
                        System.out.println(
                                "\nSe perdió la conexión con el servidor."
                        );
                    }
                }
            });

            receptor.setDaemon(true);
            receptor.start();

            // =====================================
            // COLOCACIÓN DE LOS CINCO BARCOS
            // =====================================

            System.out.println("\n===== COLOCACIÓN DE BARCOS =====");

            for (int i = 0; i < NOMBRES.length; i++) {

                boolean colocado = false;

                while (!colocado) {

                    System.out.println("\nBarco: " + NOMBRES[i]);
                    System.out.println("Longitud: " + LONGITUDES[i]);

                    int fila = leerEntero(teclado, "Fila inicial (0-9): ");
                    int columna = leerEntero(teclado, "Columna inicial (0-9): ");

                    System.out.println("Orientación:");
                    System.out.println("1. Horizontal");
                    System.out.println("2. Vertical");

                    int orientacion = leerEntero(teclado, "Elegí: ");

                    if (fila < 0 || fila > 9 ||
                        columna < 0 || columna > 9 ||
                        (orientacion != 1 && orientacion != 2)) {

                        System.out.println("Datos inválidos. Intentá nuevamente.");
                        continue;
                    }

                    boolean horizontal = orientacion == 1;

                    Mensaje mensaje = new Mensaje(
                            "COLOCAR_BARCO",
                            NOMBRES[i],
                            fila,
                            columna,
                            LONGITUDES[i],
                            horizontal
                    );

                    synchronized (salida) {
                        salida.writeObject(mensaje);
                        salida.flush();
                        salida.reset();
                    }

                    try {

                        Mensaje respuesta = respuestasColocacion.poll(
                                30, TimeUnit.SECONDS
                        );

                        if (respuesta == null) {
                            System.out.println(
                                    "El servidor no respondió. Revisá la conexión."
                            );
                            return;
                        }

                        System.out.println(
                                "\n[ SERVIDOR ] " + respuesta.getContenido()
                        );

                        if (respuesta.getTipo().equals("BARCO_OK")) {
                            colocado = true;
                        }

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }

            colocando.set(false);

            System.out.println("\n¡Terminaste de colocar tu flota!");
            System.out.println("Esperando que el otro jugador esté listo...");

            // =====================================
            // MENÚ DE JUEGO
            // =====================================

            while (!partidaTerminada.get()) {

                System.out.println("\n===== BATALLA NAVAL =====");
                System.out.println("1. Realizar disparo");
                System.out.println("2. Salir");

                int opcion = leerEntero(teclado, "Opción: ");

                if (opcion == 1) {

                    if (!partidaIniciada.get()) {
                        System.out.println(
                                "La partida todavía no comenzó."
                        );
                        continue;
                    }

                    if (!miTurno.get()) {
                        System.out.println(
                                "No es tu turno. Esperá al oponente."
                        );
                        continue;
                    }

                    int fila = leerEntero(teclado, "Fila (0-9): ");
                    int columna = leerEntero(teclado, "Columna (0-9): ");

                    if (fila < 0 || fila > 9 ||
                        columna < 0 || columna > 9) {

                        System.out.println("Coordenadas inválidas.");
                        continue;
                    }

                    Mensaje disparo = new Mensaje(
                            "DISPARAR",
                            fila,
                            columna
                    );

                    synchronized (salida) {
                        salida.writeObject(disparo);
                        salida.flush();
                        salida.reset();
                    }

                    miTurno.set(false);

                    System.out.println("Disparo enviado.");
                }

                else if (opcion == 2) {

                    System.out.println("Desconectando...");
                    socket.close();
                    break;
                }

                else {

                    System.out.println("Opción incorrecta.");
                }
            }

        } catch (IOException e) {

            System.out.println("No se pudo conectar al servidor.");
            System.out.println("Detalle: " + e.getMessage());

        } catch (ClassNotFoundException e) {

            System.out.println("Error al recibir información del servidor.");
        }
    }

    private static int leerEntero(Scanner teclado, String mensaje) {

        while (true) {

            System.out.print(mensaje);

            try {

                return Integer.parseInt(teclado.nextLine());

            } catch (NumberFormatException e) {

                System.out.println("Ingresá un número válido.");
            }
        }
    }
}
