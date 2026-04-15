import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        try {
            // Nos conectamos a localhost en el puerto 5000
            Socket socket = new Socket("localhost", 5000);

            // Flujos de lectura y escritura a través de la red
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);
            String mensajeServidor;
            boolean salir = false;

            System.out.println("Conectando al servidor...");

            while (!salir) {
                mensajeServidor = in.readLine(); // Leemos lo que manda el servidor

                if (mensajeServidor == null || mensajeServidor.equals("FIN")) {
                    // Si el servidor nos avisa de desconexión, salimos del bucle
                    salir = true;
                }
                else if (mensajeServidor.equals("ESPERANDO_RESPUESTA")) {
                    // Es nuestro turno de escribir
                    System.out.print("> ");
                    String miMensaje = sc.nextLine();
                    out.println(miMensaje); // Enviamos el texto al servidor
                }
                else {
                    // Imprimimos el texto normal enviado por el servidor
                    System.out.println(mensajeServidor);
                }
            }

            // Limpieza y desconexión
            sc.close();
            socket.close();
            System.out.println("\nTe has desconectado exitosamente.");

        } catch (UnknownHostException e) {
            System.out.println("No se encuentra el servidor");
        } catch (IOException e) {
            System.out.println("Error de red: " + e.getMessage());
        }
    }
}