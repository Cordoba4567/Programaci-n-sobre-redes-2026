
package Servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import Modelo.Jugador;
import Modelo.Partida;

public class ServidorBatallaNaval {

    private static final int PUERTO = 5000;

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("     SERVIDOR BATALLA NAVAL");
        System.out.println("================================");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            System.out.println("Servidor iniciado correctamente.");
            System.out.println("Esperando jugadores en el puerto " + PUERTO);

            int numeroPartida = 1;

            while (true) {

                System.out.println("\nEsperando al primer jugador...");

                Socket socket1 = servidor.accept();

                System.out.println("Jugador 1 conectado: "
                        + socket1.getInetAddress());

                System.out.println("Esperando al segundo jugador...");

                Socket socket2 = servidor.accept();

                System.out.println("Jugador 2 conectado: "
                        + socket2.getInetAddress());

                Jugador jugador1 = new Jugador("Jugador 1");
                Jugador jugador2 = new Jugador("Jugador 2");

                Partida partida = new Partida(jugador1, jugador2);

                ManejadorJugador manejador1 =
                        new ManejadorJugador(socket1, jugador1, partida);

                ManejadorJugador manejador2 =
                        new ManejadorJugador(socket2, jugador2, partida);

                // Asignamos los oponentes antes de iniciar los hilos.
                manejador1.setOponente(manejador2);
                manejador2.setOponente(manejador1);

                System.out.println("\nComprobando oponentes...");

                System.out.println("Jugador 1 tiene oponente: "
                        + (manejador1.getOponente() != null));

                System.out.println("Jugador 2 tiene oponente: "
                        + (manejador2.getOponente() != null));

                System.out.println("\nPartida " + numeroPartida
                        + " creada correctamente.");

                manejador1.start();
                manejador2.start();

                numeroPartida++;
            }

        } catch (IOException e) {

            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }
}
