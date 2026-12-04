package UD03CP03;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class ServidorMetricasUDP {

    private static final int PUERTO = 7070;
    private static final int TAMANO_BUFFER = 1024;

    public static void main(String[] args) {
        System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);

        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            byte[] bufferRecepcion = new byte[TAMANO_BUFFER];

            while (true) {
                DatagramPacket peticion = new DatagramPacket(bufferRecepcion, bufferRecepcion.length);
                socket.receive(peticion);

                String comando = new String(
                        peticion.getData(),
                        0,
                        peticion.getLength(),
                        StandardCharsets.UTF_8
                ).trim();

                InetAddress ipOrigen = peticion.getAddress();
                int puertoOrigen = peticion.getPort();

                System.out.println("Petición de " + ipOrigen + ":" + puertoOrigen + " -> " + comando);

                String respuesta = procesarComando(comando);
                byte[] bufferEnvio = respuesta.getBytes(StandardCharsets.UTF_8);

                DatagramPacket datagramaRespuesta = new DatagramPacket(
                        bufferEnvio,
                        bufferEnvio.length,
                        ipOrigen,
                        puertoOrigen
                );
                socket.send(datagramaRespuesta);
            }
        } catch (SocketException e) {
            System.err.println("Error en el socket UDP del servidor: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error de E/S en el servidor UDP: " + e.getMessage());
        }
    }

    private static String procesarComando(String comando) {
        switch (comando.toUpperCase()) {
            case "TIME":
                return OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            case "RAM":
                Runtime runtime = Runtime.getRuntime();
                long libreBytes = runtime.freeMemory();
                long instaladaBytes = runtime.totalMemory();
                long maximaBytes = runtime.maxMemory();

                long libreMB = libreBytes / (1024 * 1024);
                long instaladaMB = instaladaBytes / (1024 * 1024);
                long maximaMB = maximaBytes / (1024 * 1024);

                return String.format(
                        "RAM Libre = %d MB (%d bytes); instalada = %d MB (%d bytes); maxima = %d MB (%d bytes)",
                        libreMB, libreBytes,
                        instaladaMB, instaladaBytes,
                        maximaMB, maximaBytes
                );

            case "PING":
                return "PONG";

            default:
                return "ERROR: COMANDO_DESCONOCIDO";
        }
    }
}