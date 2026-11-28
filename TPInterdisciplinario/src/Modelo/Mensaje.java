
package Modelo;

import java.io.Serializable;

public class Mensaje implements Serializable {

    private static final long serialVersionUID = 1L;

    private String tipo;
    private String contenido;

    private int fila;
    private int columna;

    private String nombreBarco;
    private int longitud;
    private boolean horizontal;

    // Mensaje general
    public Mensaje(String tipo, String contenido) {

        this.tipo = tipo;
        this.contenido = contenido;
        this.fila = -1;
        this.columna = -1;
    }

    // Mensaje de disparo
    public Mensaje(String tipo, int fila, int columna) {

        this.tipo = tipo;
        this.fila = fila;
        this.columna = columna;
        this.contenido = "";
    }

    // Mensaje para colocar un barco
    public Mensaje(String tipo, String nombreBarco,
                   int fila, int columna,
                   int longitud, boolean horizontal) {

        this.tipo = tipo;
        this.nombreBarco = nombreBarco;
        this.fila = fila;
        this.columna = columna;
        this.longitud = longitud;
        this.horizontal = horizontal;
        this.contenido = "";
    }

    public String getTipo() {
        return tipo;
    }

    public String getContenido() {
        return contenido;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public String getNombreBarco() {
        return nombreBarco;
    }

    public int getLongitud() {
        return longitud;
    }

    public boolean isHorizontal() {
        return horizontal;
    }
}
