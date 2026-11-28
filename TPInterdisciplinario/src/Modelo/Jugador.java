
package Modelo;

public class Jugador {

    private String nombre;
    private Tablero tablero;

    // Constructor
    public Jugador(String nombre) {
        this.nombre = nombre;
        this.tablero = new Tablero();
    }

    // Obtener nombre
    public String getNombre() {
        return nombre;
    }

    // Obtener tablero
    public Tablero getTablero() {
        return tablero;
    }

    // Mostrar informacion
    public void mostrarInformacion() {
        System.out.println("Jugador: " + nombre);
        tablero.mostrarBarcos();
    }
}
