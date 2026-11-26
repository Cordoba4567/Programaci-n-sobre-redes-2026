package Recuperatorio;

import java.net.*; 
import java.io.*; 
 
public class Cliente { 
 
    // Clave de la clase 
    static final String CLAVE = "ClaveSecreta2026"; 
 
    // Colores 
    static final String RESET = "\u001B[0m"; 
    static final String VERDE = "\u001B[32m"; 
    static final String CIAN = "\u001B[36m"; 
    static final String MORADO = "\u001B[35m"; 
    static final String ROJO = "\u001B[31m"; 
    static final String AMARILLO = "\u001B[33m"; 
 
    public static void main(String[] args) { 
 
        try { 
          
            BufferedReader teclado = new BufferedReader( 
                new InputStreamReader(System.in, "UTF-8") 
            ); 
 
            
            String ip = "130.10.2.254"; 
            int puerto = 5000; 
 
            System.out.println(VERDE + "Conectando al servidor..." + RESET); 
 
           
            Socket socket = new Socket(ip, puerto); 
 
             
            BufferedReader entrada = new BufferedReader( 
                new InputStreamReader( 
                    socket.getInputStream(), "UTF-8" 
                ) 
            ); 
 
            PrintWriter salida = new PrintWriter( 
                new OutputStreamWriter( 
                    socket.getOutputStream(), "UTF-8" 
                ), 
                true 
            ); 
 
            System.out.println(VERDE + "Conectado correctamente." + RESET); 
 
            // Recibir bienvenida SIN descifrar 
            String bienvenida = entrada.readLine(); 
 
            System.out.println( 
                CIAN + "\n" + bienvenida + RESET 
            ); 
 
            // -------------------------------- 
            // HILO RECEPTOR 
            // -------------------------------- 
 
            Thread receptor = new Thread(() -> { 
 
                try { 
                    String mensaje; 
 
                    while ((mensaje = entrada.readLine()) != null) { 
 
                        // Descifrar mensaje recibido 
                        String mensajeRecibido = 
                            Cifrado.descifrar(CLAVE, mensaje); 
 
                        // Detectar Ping Check 
                        if (mensajeRecibido.equals("/PING_CHECK")) { 
 
                            // Crear respuesta automática 
                            String respuesta = 
                                Cifrado.cifrar( 
                                    CLAVE, 
                                    "/PONG_ALIVE" 
                                ); 
 
                            // Enviar respuesta cifrada 
                            synchronized (salida) { 
                                salida.println(respuesta); 
                            } 
 
                            // No mostrarlo en consola 
                            continue; 
                        } 
 
                        // Mostrar mensajes del servidor 
                        System.out.println( 
                            MORADO + "\n[Servidor] " 
                            + mensajeRecibido + RESET 
                        ); 
                    } 
 
                } catch (IOException e) { 
                    // Conexión finalizada 
                } 
            }); 
 
            // -------------------------------- 
            // HILO EMISOR 
            // -------------------------------- 
 
            Thread emisor = new Thread(() -> { 
 
                try { 
                    String mensaje; 
 
                    while ((mensaje = teclado.readLine()) != null) { 
 
                        // Cifrar mensaje del usuario 
                        String mensajeCifrado = 
                            Cifrado.cifrar(CLAVE, mensaje); 
 
                        // Enviar mensaje al servidor 
                        synchronized (salida) { 
                            salida.println(mensajeCifrado); 
                        } 
 
                        // Salir si escribe logout 
                        if (mensaje.equals("/logout")) { 
                            break; 
                        } 
                    } 
 
                } catch (IOException e) { 
                    // Conexión finalizada 
                } 
            }); 
 
            // Iniciar hilos 
            receptor.start(); 
            emisor.start(); 
 
            // Esperar finalización 
            emisor.join(); 
            receptor.join(); 
 
            // Cerrar conexión 
            socket.close(); 
 
            System.out.println( 
                AMARILLO + "Conexión finalizada." + RESET 
            ); 
 
        } catch (Exception e) { 
 
            System.out.println( 
                ROJO + "No se pudo conectar al servidor." + RESET 
            ); 
        } 
    } 
}