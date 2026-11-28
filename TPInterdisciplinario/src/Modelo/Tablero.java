
package Modelo;

import java.util.ArrayList;

public class Tablero {

    public static final int TAMANIO = 10;

    private ArrayList<ArrayList<Celda>> tablero;
    private ArrayList<Barco> barcos;

    public Tablero() {
        barcos = new ArrayList<Barco>();
        inicializarTablero();
    }

    public void inicializarTablero() {

        tablero = new ArrayList<ArrayList<Celda>>();

        for (int fila = 0; fila < TAMANIO; fila++) {

            ArrayList<Celda> nuevaFila = new ArrayList<Celda>();

            for (int col = 0; col < TAMANIO; col++) {
                nuevaFila.add(new Celda());
            }

            tablero.add(nuevaFila);
        }
    }

    public boolean colocarBarco(String nombre, int fila, int col,
            int longitud, boolean horizontal) {

        if (fila < 0 || fila >= TAMANIO ||
                col < 0 || col >= TAMANIO || longitud <= 0) {
            return false;
        }

        if (horizontal && col + longitud > TAMANIO) {
            return false;
        }

        if (!horizontal && fila + longitud > TAMANIO) {
            return false;
        }

        for (int i = 0; i < longitud; i++) {

            int f = fila;
            int c = col;

            if (horizontal) {
                c = col + i;
            } else {
                f = fila + i;
            }

            if (tablero.get(f).get(c).getTipo() != TipoCelda.AGUA) {
                return false;
            }
        }

        Barco nuevoBarco = new Barco(nombre, longitud);

        for (int i = 0; i < longitud; i++) {

            int f = fila;
            int c = col;

            if (horizontal) {
                c = col + i;
            } else {
                f = fila + i;
            }

            Celda celda = tablero.get(f).get(c);

            celda.setTipo(TipoCelda.BARCO);
            celda.setNombreBarco(nombre);
        }

        barcos.add(nuevoBarco);

        return true;
    }

    private Barco buscarBarco(String nombre) {

        for (Barco barco : barcos) {

            if (barco.getNombre().equals(nombre)) {
                return barco;
            }
        }

        return null;
    }

    public String disparar(int fila, int col) {

        if (fila < 0 || fila >= TAMANIO ||
                col < 0 || col >= TAMANIO) {
            return "Posicion fuera del tablero";
        }

        Celda celda = tablero.get(fila).get(col);

        if (celda.isDisparada()) {
            return "Ya disparaste en esta posicion";
        }

        celda.setDisparada(true);

        if (celda.getTipo() == TipoCelda.BARCO) {

            String nombre = celda.getNombreBarco();

            celda.setTipo(TipoCelda.IMPACTO);

            Barco barco = buscarBarco(nombre);

            if (barco != null) {
                barco.recibirImpacto();

                if (barco.estaHundido()) {
                    return "¡HUNDIDO! Hundiste el " + nombre;
                }
            }

            return "¡IMPACTO! Tocaste el " + nombre;
        }

        // Registrar el disparo al agua.
        celda.setTipo(TipoCelda.FALLO);

        return "Agua";
    }

    // Devuelve el tablero como texto para enviarlo al cliente.
    public String generarRepresentacion(boolean ocultarBarcos) {

        StringBuilder resultado = new StringBuilder();

        resultado.append("\n");

        resultado.append("    ");

        for (int col = 0; col < TAMANIO; col++) {
            resultado.append(String.format("%2d ", col));
        }

        resultado.append("\n");

        for (int fila = 0; fila < TAMANIO; fila++) {

            resultado.append(String.format("%2d  ", fila));

            for (int col = 0; col < TAMANIO; col++) {

                Celda celda = tablero.get(fila).get(col);

                char simbolo = '~';

                switch (celda.getTipo()) {

                    case AGUA:
                        simbolo = '~';
                        break;

                    case BARCO:

                        if (ocultarBarcos) {
                            simbolo = '~';
                        } else {
                            simbolo = 'B';
                        }

                        break;

                    case IMPACTO:
                        simbolo = 'X';
                        break;

                    case FALLO:
                        simbolo = 'O';
                        break;
                }

                resultado.append(" ").append(simbolo).append(" ");
            }

            resultado.append("\n");
        }

        return resultado.toString();
    }

    // Muestra el tablero directamente en consola.
    public void mostrarTablero(boolean ocultarBarcos) {

        System.out.println(generarRepresentacion(ocultarBarcos));
    }

    // Devuelve el estado de todos los barcos.
    public String obtenerEstadoBarcos() {

        StringBuilder resultado = new StringBuilder();

        resultado.append("\n--- ESTADO DE TUS BARCOS ---\n");

        for (Barco barco : barcos) {

            String estado = "ACTIVO";

            if (barco.estaHundido()) {
                estado = "HUNDIDO";
            }

            resultado.append(barco.getNombre())
                    .append(" | Longitud: ")
                    .append(barco.getLongitud())
                    .append(" | Impactos: ")
                    .append(barco.getImpactos())
                    .append(" | Estado: ")
                    .append(estado)
                    .append("\n");
        }

        return resultado.toString();
    }

    // Muestra el estado de los barcos directamente en consola.
    public void mostrarBarcos() {

        System.out.println(obtenerEstadoBarcos());
    }

    public boolean todosLosBarcosCaidos() {

        if (barcos.isEmpty()) {
            return false;
        }

        for (Barco barco : barcos) {

            if (!barco.estaHundido()) {
                return false;
            }
        }

        return true;
    }
}
