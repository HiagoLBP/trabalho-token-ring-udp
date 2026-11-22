import java.net.*;
import java.io.*;

public class Escravo {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Uso: java Escravo <id> <operacao> <voltas> [ip_proximo_no]");
            return;
        }

        int id = 0;
        int operacao = 0;
        int voltas = 0;

        try {
            id = Integer.parseInt(args[0]);
            operacao = Integer.parseInt(args[1]);
            voltas = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            System.out.println("Erro: <id>, <operacao> e <voltas> devem ser numeros inteiros.");
            return;
        }

        if (id < 1 || id > 3) {
            System.out.println("Erro: o ID do Escravo deve ser 1, 2 ou 3.");
            return;
        }
        if (operacao != 0 && operacao != 1) {
            System.out.println("Erro: operacao invalida. Use 0 (+1) ou 1 (*2).");
            return;
        }
        if (voltas < 1) {
            System.out.println("Erro: a quantidade de voltas deve ser maior ou igual a 1.");
            return;
        }

        int portaBase = 5000;
        int minhaPorta = portaBase + id;
        int proximoId = (id + 1) % 4; // % 4 
        int proximaPorta = portaBase + proximoId;

        String proximoHost = "localhost";
        if (args.length >= 4) {
            proximoHost = args[3];
        }

        DatagramSocket aSocket = null;
        try {
            aSocket = new DatagramSocket(minhaPorta);
            InetAddress aHost = InetAddress.getByName(proximoHost);

            System.out.println("=== ESCRAVO " + id + " INICIALIZADO ===");
            System.out.println("Escutando na porta: " + minhaPorta);
            System.out.println("Sucessor no anel: No " + proximoId + " (" + proximoHost + ":" + proximaPorta + ")");
            System.out.println("Aguardando chegada do token...\n");

            for (int volta = 1; volta <= voltas; volta++) {
                byte[] buffer = new byte[1000];
                DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                aSocket.receive(request);

                String texto = new String(request.getData(), 0, request.getLength()).trim();
                long token = Long.parseLong(texto);
                String origemIp = request.getAddress().getHostAddress();

                System.out.println(">>> [VOLTA " + volta + "/" + voltas + "] Token recebido: " + token + " (de " + origemIp + ":" + request.getPort() + ")");

                Thread.sleep(800);

                long tokenProcessado;
                if (operacao == 0) {
                    tokenProcessado = token + 1;
                    System.out.println("    [OPERACAO 0] " + token + " + 1 = " + tokenProcessado);
                } else {
                    tokenProcessado = token * 2;
                    System.out.println("    [OPERACAO 1] " + token + " * 2 = " + tokenProcessado);
                }

                Thread.sleep(400);

                byte[] msg = String.valueOf(tokenProcessado).getBytes();
                DatagramPacket envio = new DatagramPacket(msg, msg.length, aHost, proximaPorta);
                aSocket.send(envio);

                System.out.println("    [REPASSE] Token " + tokenProcessado + " enviado para No " + proximoId + " (" + proximoHost + ":" + proximaPorta + ")\n");
            }

            System.out.println("Escravo " + id + " completou as " + voltas + " volta(s). Encerrando.");

        } catch (SocketException e) {
            System.out.println("Socket: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("IO: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Erro: pacote recebido nao contem um numero valido.");
        } catch (InterruptedException e) {
            System.out.println("Interrupcao: " + e.getMessage());
        } finally {
            if (aSocket != null) {
                aSocket.close();
            }
        }
    }
}
