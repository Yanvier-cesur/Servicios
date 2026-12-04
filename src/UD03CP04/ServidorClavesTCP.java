package UD03CP04;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class ServidorClavesTCP {

    private static final int PUERTO = 5100;
    private static final String CARACTERES_ALEATORIOS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static void main(String[] args) {
        System.out.println("ServidorClavesTCP escuchando en el puerto " + PUERTO + "...");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            while (true) {
                try (Socket clienteSocket = serverSocket.accept();
                     BufferedReader entrada = new BufferedReader(
                             new InputStreamReader(clienteSocket.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter salida = new PrintWriter(
                             new OutputStreamWriter(clienteSocket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                    String ipCliente = clienteSocket.getInetAddress().getHostAddress();
                    System.out.println("Cliente conectado desde " + ipCliente);

                    String linea;
                    while ((linea = entrada.readLine()) != null) {
                        String comandoLimpio = linea.trim();
                        if (comandoLimpio.equalsIgnoreCase("FIN")) {
                            salida.println("ADIOS");
                            break;
                        }

                        String respuesta = procesarComando(comandoLimpio);
                        salida.println(respuesta);
                    }

                    System.out.println("Cliente desconectado (" + ipCliente + ")");
                } catch (IOException e) {
                    System.err.println("Error al atender al cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor en el puerto " + PUERTO + ": " + e.getMessage());
        }
    }

    private static String procesarComando(String linea) {
        if (linea.isEmpty()) {
            return "ERROR_PARAMETRO";
        }

        String[] partes = linea.split("\\s+", 2);
        String comando = partes[0].toUpperCase();

        switch (comando) {
            case "EVALUAR":
                if (partes.length < 2 || partes[1].isEmpty()) {
                    return "ERROR_PARAMETRO";
                }
                return evaluarPassword(partes[1]);

            case "GENERAR":
                if (partes.length < 2) {
                    return "ERROR_PARAMETRO";
                }
                return generarPassword(partes[1].trim());

            default:
                return "ERROR_PARAMETRO";
        }
    }

    private static String evaluarPassword(String password) {
        boolean tieneLongitudMinimaFuerte = password.length() >= 8;
        boolean tieneMayuscula = false;
        boolean tieneMinuscula = false;
        boolean tieneDigito = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                tieneMayuscula = true;
            } else if (Character.isLowerCase(c)) {
                tieneMinuscula = true;
            } else if (Character.isDigit(c)) {
                tieneDigito = true;
            }
        }

        if (tieneLongitudMinimaFuerte && tieneMayuscula && tieneMinuscula && tieneDigito) {
            return "FUERTE";
        } else if (password.length() >= 6) {
            return "MEDIA";
        } else {
            return "DEBIL";
        }
    }

    private static String generarPassword(String longitudTexto) {
        int longitud;
        try {
            longitud = Integer.parseInt(longitudTexto);
        } catch (NumberFormatException e) {
            return "ERROR_PARAMETRO";
        }

        if (longitud < 8 || longitud > 32) {
            return "ERROR_PARAMETRO";
        }

        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            int indice = RANDOM.nextInt(CARACTERES_ALEATORIOS.length());
            sb.append(CARACTERES_ALEATORIOS.charAt(indice));
        }
        return sb.toString();
    }
}
