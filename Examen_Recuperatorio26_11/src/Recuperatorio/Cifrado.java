
package Recuperatorio;


import javax.crypto.Cipher; 
import javax.crypto.spec.IvParameterSpec; 
import javax.crypto.spec.SecretKeySpec; 
 
import java.nio.charset.StandardCharsets; 
import java.security.SecureRandom; 
import java.util.Base64; 
 
public class Cifrado { 
 
    // Cifrar un mensaje 
    public static String cifrar(String clave, String mensaje) { 
 
        try { 
            // Convertir la clave a bytes 
            byte[] claveBytes = 
                clave.getBytes(StandardCharsets.UTF_8); 
 
            SecretKeySpec claveAES = 
                new SecretKeySpec(claveBytes, "AES"); 
 
            // Generar un IV aleatorio de 16 bytes 
            byte[] iv = new byte[16]; 
            SecureRandom random = new SecureRandom(); 
            random.nextBytes(iv); 
 
            IvParameterSpec ivSpec = 
                new IvParameterSpec(iv); 
 
            // Configurar AES 
            Cipher cifrador = 
                Cipher.getInstance("AES/CBC/PKCS5Padding"); 
 
            cifrador.init( 
                Cipher.ENCRYPT_MODE, 
                claveAES, 
                ivSpec 
            ); 
 
            // Cifrar el mensaje 
            byte[] mensajeCifrado = cifrador.doFinal( 
                mensaje.getBytes(StandardCharsets.UTF_8) 
            ); 
 
            // Convertir IV y mensaje cifrado a Base64 
            String ivBase64 = 
                Base64.getEncoder().encodeToString(iv); 
 
            String mensajeBase64 = 
                Base64.getEncoder().encodeToString(mensajeCifrado); 
 
            // Devolver IV:MENSAJE 
            return ivBase64 + ":" + mensajeBase64; 
 
        } catch (Exception e) { 
            // Error de cifrado 
            return mensaje; 
        } 
    } 
 
    // Descifrar un mensaje 
    public static String descifrar(String clave, String mensaje) { 
 
        try { 
            // Buscar el separador 
            int separador = mensaje.indexOf(":"); 
 
            // Si no tiene separador, devolver el mensaje original 
            if (separador == -1) { 
                return mensaje; 
            } 
 
            // Separar IV y mensaje cifrado 
            String ivBase64 = 
                mensaje.substring(0, separador); 
 
            String mensajeBase64 = 
                mensaje.substring(separador + 1); 
 
            // Decodificar Base64 
            byte[] iv = 
                Base64.getDecoder().decode(ivBase64); 
 
            byte[] datosCifrados = 
                Base64.getDecoder().decode(mensajeBase64); 
 
            // Preparar la clave 
            SecretKeySpec claveAES = 
                new SecretKeySpec( 
                    clave.getBytes(StandardCharsets.UTF_8), 
                    "AES" 
                ); 
 
            IvParameterSpec ivSpec = 
                new IvParameterSpec(iv); 
 
            // Configurar AES 
            Cipher descifrador = 
                Cipher.getInstance("AES/CBC/PKCS5Padding"); 
 
            descifrador.init( 
                Cipher.DECRYPT_MODE, 
                claveAES, 
                ivSpec 
            ); 
 
            // Descifrar 
            byte[] datosOriginales = 
                descifrador.doFinal(datosCifrados); 
 
            return new String( 
                datosOriginales, 
                StandardCharsets.UTF_8 
            ); 
 
        } catch (Exception e) { 
            // Si no se puede descifrar, devolver el original 
            return mensaje; 
        } 
    } 
}