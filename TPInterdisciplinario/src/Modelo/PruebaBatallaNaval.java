
package Modelo;

public class PruebaBatallaNaval {

    public static void main(String[] args) {

        Jugador jugador1 = new Jugador("Jugador 1");
        Jugador jugador2 = new Jugador("Jugador 2");

        // Colocar barcos del jugador 1
        jugador1.getTablero().colocarBarco(
            "Portaaviones", 0, 0, 5, true);

        jugador1.getTablero().colocarBarco(
            "Acorazado", 2, 0, 4, true);

        // Colocar barcos del jugador 2
        jugador2.getTablero().colocarBarco(
            "Portaaviones", 0, 0, 5, true);

        jugador2.getTablero().colocarBarco(
            "Acorazado", 2, 0, 4, true);

        // Crear partida
        Partida partida = new Partida(jugador1, jugador2);

        // Mostrar tablero del jugador 1
        System.out.println("TABLERO JUGADOR 1");
        jugador1.getTablero().mostrarTablero(false);

        // Mostrar tablero del jugador 2
        System.out.println("TABLERO JUGADOR 2");
        jugador2.getTablero().mostrarTablero(false);

        // Realizar disparos
        System.out.println("\nPRIMER DISPARO:");

        System.out.println(partida.realizarDisparo(0, 0));

        System.out.println("\nSEGUNDO DISPARO:");

        System.out.println(partida.realizarDisparo(0, 1));

        // Mostrar estado
        partida.mostrarEstado();
    }
}
