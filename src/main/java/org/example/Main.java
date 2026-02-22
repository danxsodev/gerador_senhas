package org.example;
import java.util.*;

enum Grupo {
    MAIUSCULAS(1, "Letras maiúsculas",      "ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
    MINUSCULAS(2, "Letras minúsculas",      "abcdefghijklmnopqrstuvwxyz"),
    NUMEROS   (3, "Números (0-9)",          "0123456789"),
    SIMBOLOS  (4, "Símbolos (!@#$%^&*())", "!@#$%^&*()");

    private final int    codigo;
    private final String rotulo;
    private final String pool;

    Grupo(int codigo, String rotulo, String pool) {
        this.codigo = codigo;
        this.rotulo = rotulo;
        this.pool   = pool;
    }

    String getPool() { return pool; }

    static Grupo porCodigo(int codigo) {
        for (Grupo g : values())
            if (g.codigo == codigo) return g;
        return null;
    }

    @Override
    public String toString() { return "[" + codigo + "] " + rotulo; }
}

// -----------------------------------------------------------------------------

final class Senha {

    private final String valor;
    private final int maiusculas, minusculas, numeros, simbolos;

    Senha(String valor) {
        this.valor = valor;
        int ma = 0, mi = 0, n = 0, s = 0;
        for (char c : valor.toCharArray()) {
            if      (Character.isUpperCase(c)) ma++;
            else if (Character.isLowerCase(c)) mi++;
            else if (Character.isDigit(c))     n++;
            else                               s++;
        }
        maiusculas = ma; minusculas = mi; numeros = n; simbolos = s;
    }

    String getValor()   { return valor; }
    int getMaiusculas() { return maiusculas; }
    int getMinusculas() { return minusculas; }
    int getNumeros()    { return numeros; }
    int getSimbolos()   { return simbolos; }
}

// -----------------------------------------------------------------------------

interface RegraValidacao {
    boolean valida(String senha);
}

class RegraSemTriploConsecutivo implements RegraValidacao {
    @Override
    public boolean valida(String senha) {
        for (int i = 0; i <= senha.length() - 3; i++)
            if (senha.charAt(i) == senha.charAt(i+1) && senha.charAt(i+1) == senha.charAt(i+2))
                return false;
        return true;
    }
}

class RegraSemSequenciaNumerica implements RegraValidacao {
    @Override
    public boolean valida(String senha) {
        for (int i = 0; i <= senha.length() - 3; i++) {
            char a = senha.charAt(i), b = senha.charAt(i+1), c = senha.charAt(i+2);
            if (!Character.isDigit(a) || !Character.isDigit(b) || !Character.isDigit(c)) continue;
            int da = a - '0', db = b - '0', dc = c - '0';
            if (db - da == 1  && dc - db == 1)  return false;
            if (db - da == -1 && dc - db == -1) return false;
        }
        return true;
    }
}

// -----------------------------------------------------------------------------

final class Gerador {

    private static final String POOL_TOTAL;

    static {
        StringBuilder sb = new StringBuilder();
        for (Grupo g : Grupo.values()) sb.append(g.getPool());
        POOL_TOTAL = sb.toString();
    }

    private final Random rng = new Random();
    private final List<RegraValidacao> regras = new ArrayList<>();

    Gerador() {
        regras.add(new RegraSemTriploConsecutivo());
        regras.add(new RegraSemSequenciaNumerica());
    }

    Senha gerar(int tamanho, List<Grupo> grupos) {
        for (int tentativa = 0; tentativa < 10_000; tentativa++) {
            String candidata = montar(tamanho, grupos);
            if (aprovada(candidata)) return new Senha(candidata);
        }
        throw new RuntimeException("Não foi possível gerar uma senha válida.");
    }

    private String montar(int tamanho, List<Grupo> grupos) {
        List<Character> chars = new ArrayList<>(tamanho);

        for (Grupo g : grupos)
            chars.add(sortear(g.getPool()));

        while (chars.size() < tamanho)
            chars.add(sortear(POOL_TOTAL));

        Collections.shuffle(chars, rng);

        StringBuilder sb = new StringBuilder(tamanho);
        for (char c : chars) sb.append(c);
        return sb.toString();
    }

    private boolean aprovada(String senha) {
        for (RegraValidacao regra : regras)
            if (!regra.valida(senha)) return false;
        return true;
    }

    private char sortear(String pool) {
        return pool.charAt(rng.nextInt(pool.length()));
    }
}

// -----------------------------------------------------------------------------

final class Console {

    private final Scanner scanner = new Scanner(System.in);

    int lerInteiro(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                if (valor >= min && valor <= max) return valor;
            } catch (NumberFormatException ignored) {}
            System.out.printf("  Informe um valor entre %d e %d.%n", min, max);
        }
    }

    List<Grupo> lerGrupos() {
        System.out.println("\nGrupos disponíveis:");
        for (Grupo g : Grupo.values()) System.out.println("  " + g);
        System.out.print("Escolha ao menos 2 (ex: 1 3): ");

        List<Grupo> selecionados = new ArrayList<>();
        while (selecionados.size() < 2) {
            selecionados.clear();
            for (String token : scanner.nextLine().trim().split("\\s+")) {
                try {
                    Grupo g = Grupo.porCodigo(Integer.parseInt(token));
                    if (g != null && !selecionados.contains(g)) selecionados.add(g);
                } catch (NumberFormatException ignored) {}
            }
            if (selecionados.size() < 2)
                System.out.print("  Selecione ao menos 2 grupos válidos: ");
        }
        return selecionados;
    }

    void exibir(List<Senha> senhas) {
        String sep = "─".repeat(62);
        System.out.println("\n" + sep);
        System.out.printf("%-28s %8s %8s %5s %6s%n", "Senha", "Maiúsc", "Minúsc", "Núm", "Símb");
        System.out.println(sep);
        for (Senha s : senhas)
            System.out.printf("%-28s %8d %8d %5d %6d%n",
                    s.getValor(), s.getMaiusculas(), s.getMinusculas(), s.getNumeros(), s.getSimbolos());
        System.out.println(sep);
    }
}

// -----------------------------------------------------------------------------

public class Main {

    public static void main(String[] args) {
        Console     console    = new Console();
        Gerador     gerador    = new Gerador();
        int         quantidade = console.lerInteiro("Quantidade de senhas (1-20): ", 1, 20);
        int         tamanho    = console.lerInteiro("Tamanho de cada senha (8-32): ", 8, 32);
        List<Grupo> grupos     = console.lerGrupos();

        List<Senha> senhas = new ArrayList<>(quantidade);
        for (int i = 0; i < quantidade; i++)
            senhas.add(gerador.gerar(tamanho, grupos));

        console.exibir(senhas);
    }
}
