import java.io.*;
import java.net.*;
import java.util.regex.*;

public class Servidor{
    public static void main(String[] args) {
        try {
            // Se abre el puerto 5000 para el servidor
            ServerSocket servidor = new ServerSocket(5000);
            System.out.println("Servidor iniciado. Esperando paciente...");

            // El servidor se queda a la espera de una conexión
            Socket cliente = servidor.accept();
            System.out.println("Paciente conectado desde: " + cliente.getInetAddress().getHostAddress());

            // Flujos de entrada y salida
            BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter out = new PrintWriter(cliente.getOutputStream(), true);

            // 1. Compilamos las Expresiones Regulares para agrupar palabras clave por emoción
            Pattern patTristeza = Pattern.compile("(triste|mal|deprimido|llorar|solo)");
            Pattern patAnsiedad = Pattern.compile("(nervioso|estrés|estres|ansiedad|preocupado|miedo)");
            Pattern patFelicidad = Pattern.compile("(feliz|alegre|excelente|bien|tranquilo)");

            out.println("--- ANALIZADOR DE EMOCIONES VIRTUAL ---");
            out.println("Escribe cómo te sientes hoy o cómo te fue en la semana:");
            out.println("ESPERANDO_RESPUESTA");

            boolean salir = false;

            // Bucle principal para mantener el chat abierto
            while (!salir) {
                String mensaje = in.readLine();

                if (mensaje != null) {
                    System.out.println("[LOG SERVIDOR] Frase recibida: " + mensaje);

                    if (mensaje.equalsIgnoreCase("SALIR")) {
                        out.println("FIN");
                        salir = true;
                        System.out.println("El cliente ha solicitado cerrar la conexión.");
                    } else {
                        // Convertimos todo a minúsculas para facilitar la búsqueda
                        String textoNormalizado = mensaje.toLowerCase();

                        // Pasamos el texto del cliente a los objetos Matcher
                        Matcher mTristeza = patTristeza.matcher(textoNormalizado);
                        Matcher mAnsiedad = patAnsiedad.matcher(textoNormalizado);
                        Matcher mFelicidad = patFelicidad.matcher(textoNormalizado);

                        String diagnostico = ">> DIAGNÓSTICO: ";
                        boolean detectado = false;

                        // El método find() busca si el patrón existe dentro de la cadena
                        if (mTristeza.find()) {
                            diagnostico += "[Tristeza/Desánimo] Es importante hablar de lo que sientes. ";
                            detectado = true;
                        }
                        if (mAnsiedad.find()) {
                            diagnostico += "[Estrés/Ansiedad] Noto tensión. Recuerda tomar descansos profundos. ";
                            detectado = true;
                        }
                        if (mFelicidad.find()) {
                            diagnostico += "[Alegría/Tranquilidad] ¡Qué bueno! Percibo emociones positivas. ";
                            detectado = true;
                        }

                        // Si no detectó ninguna de las palabras clave anteriores
                        if (!detectado) {
                            diagnostico += "[Neutral] Tu frase es equilibrada o no detecté una emoción fuerte.";
                        }

                        out.println(diagnostico);
                        out.println("\n¿Quieres contarme algo más? (o escribe 'SALIR' para desconectar)");
                        out.println("ESPERANDO_RESPUESTA");
                    }
                }
            }

            // Cerramos la conexión ordenadamente
            cliente.close();
            servidor.close();
            System.out.println("Servidor desconectado.");

        } catch (IOException e) {
            System.out.println("Error de E/S en el servidor: " + e.getMessage());
        }
    }
}