
package Modelo;

public class Partida {

    private Jugador jugador1;
    private Jugador jugador2;

    private Jugador jugadorActual;
    private Jugador ganador;

    private boolean terminada;

    // Constructor
    public Partida(Jugador jugador1, Jugador jugador2) {

        this.jugador1 = jugador1;
        this.jugador2 = jugador2;

        this.jugadorActual = jugador1;
        this.ganador = null;
        this.terminada = false;
    }

    // Obtener jugador actual
    public Jugador getJugadorActual() {
        return jugadorActual;
    }

    // Obtener ganador
    public Jugador getGanador() {
        return ganador;
    }

    // Verificar si termino la partida
    public boolean isTerminada() {
        return terminada;
    }

    // Obtener oponente
    public Jugador getOponente() {

        if (jugadorActual == jugador1) {
            return jugador2;
        } else {
            return jugador1;
        }
    }

    // Cambiar turno
    public void cambiarTurno() {

        if (jugadorActual == jugador1) {
            jugadorActual = jugador2;
        } else {
            jugadorActual = jugador1;
        }
    }

    // Realizar disparo
    public String realizarDisparo(int fila, int col) {

        if (terminada) {
            return "La partida ya termino";
        }

        Jugador oponente = getOponente();

        String resultado = oponente.getTablero().disparar(fila, col);

        // Si el disparo no fue valido, no cambia el turno
        if (resultado.equals("Posicion fuera del tablero") ||
                resultado.equals("Ya disparaste en esta posicion")) {

            return resultado;
        }

        // Comprobar si el oponente perdio
        if (oponente.getTablero().todosLosBarcosCaidos()) {

            ganador = jugadorActual;
            terminada = true;

            return resultado + "\n¡" + ganador.getNombre()
                    + " GANO LA PARTIDA!";
        }

        // Cambiar turno
        cambiarTurno();

        return resultado;
    }

    // Mostrar estado de la partida
    public void mostrarEstado() {

        System.out.println("\n===== BATALLA NAVAL =====");

        System.out.println("Turno de: "
                + jugadorActual.getNombre());

        if (terminada) {
            System.out.println("Ganador: "
                    + ganador.getNombre());
        }
    }
}
