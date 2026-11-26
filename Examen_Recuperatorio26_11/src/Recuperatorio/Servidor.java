package Recuperatorio;



import java.net.*; 
import java.io.*; 
import java.util.Set; 
import java.util.concurrent.*; 
import java.util.concurrent.atomic.AtomicBoolean; 

public class Servidor { 

   static final String CLAVE = "ClaveSecreta2026"; 

   static final String RESET = "\u001B[0m"; 
   static final String VERDE = "\u001B[32m"; 
   static final String CIAN = "\u001B[36m"; 
   static final String AMARILLO = "\u001B[33m"; 
   static final String ROJO = "\u001B[31m"; 

   static Set<ManejadorCliente> clientes = 
       ConcurrentHashMap.newKeySet(); 

   public static void main(String[] args) { 

       try (ServerSocket servidor = new ServerSocket(5000)) { 
           System.out.println( 
               VERDE + "Servidor iniciado en puerto 5000" + RESET 
           ); 

           while (true) { 

               Socket socket = servidor.accept(); 

               System.out.println( 
                   CIAN + "Nuevo cliente conectado: " 
                   + socket.getInetAddress() + RESET 
               ); 

               Thread hilo = new Thread( 
                   new ManejadorCliente(socket) 
               ); 

               hilo.start(); 
           } 

       } catch (IOException e) { 
           System.out.println(ROJO + "Error en el servidor" + RESET); 
       } 
   } 

   public static void broadcast(String mensaje) { 

       for (ManejadorCliente cliente : clientes) { 
           cliente.enviar(mensaje); 
       } 
   } 

   static class ManejadorCliente implements Runnable { 

       Socket socket; 
       BufferedReader entrada; 
       PrintWriter salida; 

       ScheduledExecutorService temporizador = 
           Executors.newSingleThreadScheduledExecutor(); 

       AtomicBoolean esperandoPong = new AtomicBoolean(false); 

       ManejadorCliente(Socket socket) { 
           this.socket = socket; 
       } 

       public void enviar(String mensaje) { 

           String cifrado = Cifrado.cifrar(CLAVE, mensaje); 

           synchronized (salida) { 
               salida.println(cifrado); 
           } 
       } 

       @Override 
       public void run() { 

           try { 
               entrada = new BufferedReader( 
                   new InputStreamReader( 
                       socket.getInputStream(), "UTF-8" 
                   ) 
               ); 

               salida = new PrintWriter( 
                   new OutputStreamWriter( 
                       socket.getOutputStream(), "UTF-8" 
                   ), true 
               ); 

               // La bienvenida se envía sin cifrar 
               salida.println("BIENVENIDO AL SERVIDOR LOCAL"); 

               clientes.add(this); 

               // Enviar PING cada 15 segundos 
               temporizador.scheduleAtFixedRate(() -> { 

                   if (socket.isClosed()) { 
                       return; 
                   } 

                   if (esperandoPong.get()) { 
                       return; 
                   } 

                   esperandoPong.set(true); 

                   enviar("/PING_CHECK"); 

                   System.out.println( 
                       AMARILLO + "PING enviado al cliente" + RESET 
                   ); 

                   // Esperar un máximo de 5 segundos 
                   temporizador.schedule(() -> { 

                       if (esperandoPong.get()) { 

                           System.out.println( 
                               ROJO + "Cliente expulsado por timeout" 
                               + RESET 
                           ); 

                           cerrarConexion(); 
                       } 

                   }, 5, TimeUnit.SECONDS); 

               }, 15, 15, TimeUnit.SECONDS); 

               String mensaje; 

               while ((mensaje = entrada.readLine()) != null) { 

                   String recibido = 
                       Cifrado.descifrar(CLAVE, mensaje); 

                   // Respuesta automática al PING 
                   if (recibido.equals("/PONG_ALIVE")) { 

                       esperandoPong.set(false); 

                       System.out.println( 
                           VERDE + "PONG recibido correctamente" + RESET 
                       ); 

                       continue; 
                   } 

                   if (recibido.equals("/logout")) { 
                       break; 
                   } 

                   System.out.println( 
                       CIAN + "Mensaje recibido: " 
                       + recibido + RESET 
                   ); 

                   broadcast(recibido); 
               } 

           } catch (IOException e) { 

               System.out.println("Cliente desconectado"); 

           } finally { 
               cerrarConexion(); 
           } 
       } 

       private void cerrarConexion() { 

           clientes.remove(this); 

           temporizador.shutdownNow(); 

           try { 
               if (!socket.isClosed()) { 
                   socket.close(); 
               } 
           } catch (IOException e) { 
                
           } 
       } 
   } 
} 

