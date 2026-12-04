package UD03CP04;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteClavesTCP {

    private static final String HOST_SERVIDOR = "127.0.0.1";
    private static final int PUERTO_SERVIDOR = 5100;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST_SERVIDOR, PUERTO_SERVIDOR);
             BufferedReader entradaServidor = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salidaServidor = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado al servicio de contraseñas.");

            while (true) {
                mostrarMenu();
                System.out.print("Elige una opción: ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String opcion = scanner.nextLine().trim();

                switch (opcion) {
                    case "1":
                        System.out.print("Introduce la contraseña a evaluar: ");
                        String password = scanner.hasNextLine() ? scanner.nextLine() : "";
                        salidaServidor.println("EVALUAR " + password);
                        String respuestaEvaluar = entradaServidor.readLine();
                        if (respuestaEvaluar == null) {
                            System.out.println("El servidor cerró la conexión inesperadamente.");
                            return;
                        }
                        System.out.println("Fortaleza: " + respuestaEvaluar);
                        break;

                    case "2":
                        System.out.print("Introduce la longitud (8-32): ");
                        String longitud = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
                        salidaServidor.println("GENERAR " + longitud);
                        String respuestaGenerar = entradaServidor.readLine();
                        if (respuestaGenerar == null) {
                            System.out.println("El servidor cerró la conexión inesperadamente.");
                            return;
                        }
                        System.out.println("Respuesta: " + respuestaGenerar);
                        break;

                    case "3":
                        salidaServidor.println("FIN");
                        String respuestaFin = entradaServidor.readLine();
                        if (respuestaFin != null) {
                            System.out.println("Servidor: " + respuestaFin);
                        }
                        return;

                    default:
                        System.out.println("Opción no válida. Elige 1, 2 o 3.");
                        break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error de conexión con el servidor TCP: " + e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.println("1. Evaluar contraseña");
        System.out.println("2. Generar contraseña");
        System.out.println("3. Salir");
    }
}
