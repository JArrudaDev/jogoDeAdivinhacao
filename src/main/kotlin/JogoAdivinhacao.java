import java.io.*;
import java.util.*;

public class JogoAdivinhacao {

    private static final String ARQ_RANKING = "ranking.txt";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();

        List<Registro> ranking = carregarRanking();

        boolean rodando = true;
        while (rodando) {
            mostrarMenu();
            int opcao = lerInt(sc, "Escolha: ");

            switch (opcao) {
                case 1:
                    jogar(sc, random, ranking);
                    break;
                case 2:
                    mostrarRanking(ranking);
                    break;
                case 3:
                    ranking.clear();
                    salvarRanking(ranking);
                    System.out.println("Ranking limpo!");
                    break;
                case 0:
                    salvarRanking(ranking);
                    System.out.println("Saindo... (ranking salvo em " + ARQ_RANKING + ")");
                    rodando = false;
                    break;
                default:
                    System.out.println("Opcao invalida!");
            }

            System.out.println();
        }

        sc.close();
    }

    static void jogar(Scanner sc, Random random, List<Registro> ranking) {
        Dificuldade dif = escolherDificuldade(sc);
        int segredo = random.nextInt(dif.maxNumero) + 1;

        System.out.println("Beleza! Eu escolhi um numero entre 1 e " + dif.maxNumero + ".");
        System.out.println("Voce tem " + dif.maxTentativas + " tentativas.");

        int tentativas = 0;
        boolean acertou = false;

        while (tentativas < dif.maxTentativas) {
            int palpite = lerInt(sc, "Seu palpite: ");
            tentativas++;

            if (palpite == segredo) {
                acertou = true;
                break;
            } else if (palpite < segredo) {
                System.out.println("Mais alto!");
            } else {
                System.out.println("Mais baixo!");
            }

            int restantes = dif.maxTentativas - tentativas;
            System.out.println("Tentativas restantes: " + restantes);
        }

        if (acertou) {
            System.out.println("✅ Acertou! O numero era " + segredo + ".");
            System.out.println("Voce acertou em " + tentativas + " tentativa(s).");

            String nome = lerLinha(sc, "Seu nome para o ranking: ").trim();
            if (nome.length() == 0) nome = "Anonimo";

            ranking.add(new Registro(nome, dif.nome, tentativas, dif.maxNumero, dif.maxTentativas));
            ordenarRanking(ranking);
            cortarTop10(ranking);
            salvarRanking(ranking);

            System.out.println("🏆 Registro salvo no ranking!");
        } else {
            System.out.println("❌ Acabaram as tentativas! O numero era " + segredo + ".");
        }
    }


    static Dificuldade escolherDificuldade(Scanner sc) {
        System.out.println("Escolha a dificuldade:");
        System.out.println("1 - Facil   (1..20)  6 tentativas");
        System.out.println("2 - Medio   (1..50)  7 tentativas");
        System.out.println("3 - Dificil (1..100) 8 tentativas");

        while (true) {
            int op = lerInt(sc, "Opcao: ");
            switch (op) {
                case 1: return new Dificuldade("Facil", 20, 6);
                case 2: return new Dificuldade("Medio", 50, 7);
                case 3: return new Dificuldade("Dificil", 100, 8);
                default:
                    System.out.println("Opcao invalida, tente de novo.");
            }
        }
    }

    static void mostrarRanking(List<Registro> ranking) {
        System.out.println("==== RANKING (TOP 10) ====");
        if (ranking.isEmpty()) {
            System.out.println("(vazio)");
            return;
        }

        for (int i = 0; i < ranking.size(); i++) {
            Registro r = ranking.get(i);
            System.out.println((i + 1) + ") " + r.nome
                    + " | " + r.dificuldade
                    + " | tentativas: " + r.tentativas
                    + " | intervalo: 1.." + r.maxNumero
                    + " | limite: " + r.maxTentativas);
        }
    }

    static void ordenarRanking(List<Registro> ranking) {
        Collections.sort(ranking, new Comparator<Registro>() {
            public int compare(Registro a, Registro b) {

                if (a.tentativas < b.tentativas) return -1;
                if (a.tentativas > b.tentativas) return 1;

                if (a.maxNumero > b.maxNumero) return -1;
                if (a.maxNumero < b.maxNumero) return 1;

                return 0;
            }
        });
    }

    static void cortarTop10(List<Registro> ranking) {
        while (ranking.size() > 10) {
            ranking.remove(ranking.size() - 1);
        }
    }

    static void salvarRanking(List<Registro> ranking) {
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(ARQ_RANKING));
            for (int i = 0; i < ranking.size(); i++) {
                Registro r = ranking.get(i);
                bw.write(escape(r.nome) + "|" + r.dificuldade + "|" + r.tentativas + "|" + r.maxNumero + "|" + r.maxTentativas);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar ranking: " + e.getMessage());
        } finally {
            try { if (bw != null) bw.close(); } catch (IOException ignored) {}
        }
    }

    static List<Registro> carregarRanking() {
        List<Registro> ranking = new ArrayList<Registro>();
        File f = new File(ARQ_RANKING);
        if (!f.exists()) return ranking;

        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(f));
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.length() == 0) continue;

                String[] p = linha.split("\\|");
                if (p.length != 5) continue;

                String nome = unescape(p[0]);
                String dif = p[1];
                int tentativas = parseIntSafe(p[2]);
                int maxNumero = parseIntSafe(p[3]);
                int maxTent = parseIntSafe(p[4]);

                if (tentativas <= 0 || maxNumero <= 0 || maxTent <= 0) continue;

                ranking.add(new Registro(nome, dif, tentativas, maxNumero, maxTent));
            }
        } catch (IOException e) {
            System.out.println("Erro ao carregar ranking: " + e.getMessage());
        } finally {
            try { if (br != null) br.close(); } catch (IOException ignored) {}
        }

        ordenarRanking(ranking);
        cortarTop10(ranking);
        return ranking;
    }

    static int parseIntSafe(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return -1; }
    }

    static void mostrarMenu() {
        System.out.println("==== JOGO DE ADIVINHACAO ====");
        System.out.println("1 - Jogar");
        System.out.println("2 - Ver ranking");
        System.out.println("3 - Limpar ranking");
        System.out.println("0 - Sair");
    }

    static int lerInt(Scanner sc, String msg) {
        while (true) {
            System.out.print(msg);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero inteiro valido.");
            }
        }
    }

    static String lerLinha(Scanner sc, String msg) {
        System.out.print(msg);
        return sc.nextLine();
    }

    static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\|");
    }

    static String unescape(String s) {
        if (s == null) return "";
        String r = s;
        r = r.replace("\\|", "|");
        r = r.replace("\\\\", "\\");
        return r;
    }
    
    static class Dificuldade {
        String nome;
        int maxNumero;
        int maxTentativas;

        Dificuldade(String nome, int maxNumero, int maxTentativas) {
            this.nome = nome;
            this.maxNumero = maxNumero;
            this.maxTentativas = maxTentativas;
        }
    }

    static class Registro {
        String nome;
        String dificuldade;
        int tentativas;
        int maxNumero;
        int maxTentativas;

        Registro(String nome, String dificuldade, int tentativas, int maxNumero, int maxTentativas) {
            this.nome = nome;
            this.dificuldade = dificuldade;
            this.tentativas = tentativas;
            this.maxNumero = maxNumero;
            this.maxTentativas = maxTentativas;
        }
    }
}
