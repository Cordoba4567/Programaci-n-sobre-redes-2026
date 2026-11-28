
package Modelo;

public class Celda {

    private TipoCelda tipo;
    private boolean disparada;
    private String nombreBarco;

    // Constructor
    public Celda() {
        this.tipo = TipoCelda.AGUA;
        this.disparada = false;
        this.nombreBarco = null;
    }

    // Obtener el tipo de celda
    public TipoCelda getTipo() {
        return tipo;
    }

    // Obtener si fue disparada
    public boolean isDisparada() {
        return disparada;
    }

    // Obtener nombre del barco
    public String getNombreBarco() {
        return nombreBarco;
    }

    // Modificar el tipo
    public void setTipo(TipoCelda tipo) {
        this.tipo = tipo;
    }

    // Modificar estado del disparo
    public void setDisparada(boolean disparada) {
        this.disparada = disparada;
    }

    // Modificar nombre del barco
    public void setNombreBarco(String nombreBarco) {

        this.nombreBarco = nombreBarco;
    }
}
