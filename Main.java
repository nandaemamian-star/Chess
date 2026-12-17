import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String enginePath = args.length > 0 ? args[0] : "stockfish";
        String fen = args.length > 1
                ? args[1]
                : "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        Process p = new ProcessBuilder(enginePath).redirectErrorStream(true).start();
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(p.getOutputStream()));
        BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream()));

        send(out, "uci");
        waitFor(in, "uciok");
        send(out, "isready");
        waitFor(in, "readyok");

        send(out, "position fen " + fen);
        send(out, "go movetime 1000");

        String bestMove = null;
        String score = "نامشخص";
        String line;
        while ((line = in.readLine()) != null) {
            if (line.startsWith("info") && line.contains(" score ")) {
                score = parseScore(line);
            }
            if (line.startsWith("bestmove")) {
                bestMove = line.split(" ")[1];
                break;
            }
        }

        System.out.println("FEN: " + fen);
        System.out.println("بهترین حرکت: " + bestMove);
        System.out.println("ارزیابی: " + score);

        send(out, "quit");
        p.waitFor();
    }

    static void send(BufferedWriter out, String cmd) throws IOException {
        out.write(cmd + "\n");
        out.flush();
    }

    static void waitFor(BufferedReader in, String expected) throws IOException {
        String line;
        while ((line = in.readLine()) != null) {
            if (line.equals(expected)) return;
        }
        throw new IOException("Stockfish جواب " + expected + " نداد");
    }

    // امتیاز به صورت centipawn (cp) یا mate در خروجی Stockfish می‌آید
    static String parseScore(String info) {
        String[] parts = info.split(" ");
        for (int i = 0; i < parts.length - 2; i++) {
            if (parts[i].equals("score")) {
                if (parts[i + 1].equals("cp")) {
                    double pawns = Integer.parseInt(parts[i + 2]) / 100.0;
                    return String.format("%+.2f", pawns);
                }
                if (parts[i + 1].equals("mate")) {
                    return "مات در " + parts[i + 2] + " حرکت";
                }
            }
        }
        return "نامشخص";
    }
}
