package java_jogobingo;

import java.util.*;
import java.util.stream.Collectors;

public class Java_JogoBingo_Manipulado {

    public static void main(String[] args) {
        Java_JogoBingo_Manipulado jogo = new Java_JogoBingo_Manipulado();
        jogo.iniciarJogo();
    }

    private final List<Integer> numerosSorteados;
    private final List<Integer> todosNumerosParaSorteio;
    private final List<Cartela> cartelas;
    private boolean jogoAtivo;
    private int rodadaAtual;
    private int cartelaVencedoraEspecialId;

    public Java_JogoBingo_Manipulado() {
        numerosSorteados = new ArrayList<>();
        todosNumerosParaSorteio = new ArrayList<>();
        cartelas = new ArrayList<>();
        jogoAtivo = true;
        rodadaAtual = 0;
    }

    private void criarCartelas(int cartelaVencedoraId) {
        Random random = new Random();

        Set<Integer> numerosCartelaEspecial = new HashSet<>();
        numerosCartelaEspecial.addAll(gerarNumerosUnicos(1, 15, 5, random));
        numerosCartelaEspecial.addAll(gerarNumerosUnicos(16, 30, 5, random));
        numerosCartelaEspecial.addAll(gerarNumerosUnicos(31, 45, 4, random));
        numerosCartelaEspecial.addAll(gerarNumerosUnicos(46, 60, 5, random));
        numerosCartelaEspecial.addAll(gerarNumerosUnicos(61, 75, 5, random));

        Set<Integer> proibidos = new HashSet<>(numerosCartelaEspecial);

        for (int i = 1; i <= 20; i++) {
            if (i == cartelaVencedoraId) {
                cartelas.add(new Cartela(i, new ArrayList<>(numerosCartelaEspecial)));
            } else {
                Set<Integer> numerosCartela = new HashSet<>();
                while (numerosCartela.size() < 24) {
                    int num = random.nextInt(75) + 1;
                    if (!proibidos.contains(num)) {
                        numerosCartela.add(num);
                    }
                }
                cartelas.add(new Cartela(i, new ArrayList<>(numerosCartela)));
            }
        }
    }

    private List<Integer> gerarNumerosUnicos(int min, int max, int quantidade, Random random) {
        Set<Integer> numeros = new HashSet<>();
        while (numeros.size() < quantidade) {
            int num = random.nextInt(max - min + 1) + min;
            numeros.add(num);
        }
        return new ArrayList<>(numeros);
    }

    public void iniciarJogo() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("\nDigite o número da cartela que DEVE vencer no 70º sorteio (1-20): ");
            cartelaVencedoraEspecialId = scanner.nextInt();

            if (cartelaVencedoraEspecialId < 1 || cartelaVencedoraEspecialId > 20) {
                System.out.println("Número inválido. O jogo será cancelado.");
                return;
            }

            criarCartelas(cartelaVencedoraEspecialId);

            System.out.println("\n20 CARTELAS DE BINGO CRIADAS:");
            cartelas.forEach(System.out::println);

            System.out.println("\nINICIANDO O JOGO DE BINGO!");
            System.out.println("Pressione ENTER para sortear um número...");
            scanner.nextLine();
            scanner.nextLine();

            prepararVitoriaEspecial();

            while (jogoAtivo && rodadaAtual < 70) {
                scanner.nextLine();
                rodadaAtual++;

                if (todosNumerosParaSorteio.isEmpty()) {
                    System.out.println("Não há mais números para sortear!");
                    jogoAtivo = false;
                    break;
                }

                int numeroSorteado = todosNumerosParaSorteio.remove(0);
                numerosSorteados.add(numeroSorteado);
                char letra = determinarLetra(numeroSorteado);

                System.out.println("\nRodada " + rodadaAtual + ": Número sorteado: " + letra + "-" + numeroSorteado);
                verificarCartelas();
            }

            System.out.println("\nFIM DO JOGO!");
        }
    }

    private void prepararVitoriaEspecial() {
        Cartela especial = null;
        for (Cartela c : cartelas) {
            if (c.id == cartelaVencedoraEspecialId) {
                especial = c;
                break;
            }
        }
        if (especial == null) {
            System.out.println("Erro: cartela especial não encontrada.");
            jogoAtivo = false;
            return;
        }

        List<Integer> numerosCartela = new ArrayList<>(especial.numeros);
        Collections.shuffle(numerosCartela);
        int numeroFinal = numerosCartela.remove(0);

        Set<Integer> numerosValidos = new HashSet<>(numerosCartela);
        Set<Integer> usados = new HashSet<>(numerosCartela);
        todosNumerosParaSorteio.clear();
        todosNumerosParaSorteio.addAll(numerosCartela);

        Random rand = new Random();

        while (todosNumerosParaSorteio.size() < 69) {
            int candidato = rand.nextInt(75) + 1;
            if (!especial.numeros.contains(candidato) && !usados.contains(candidato)) {
                boolean seguro = true;
                for (Cartela c : cartelas) {
                    if (c.id != cartelaVencedoraEspecialId) {
                        long acertos = c.numeros.stream().filter(todosNumerosParaSorteio::contains).count();
                        if (c.numeros.contains(candidato)) acertos++;
                        if (acertos >= 24) {
                            seguro = false;
                            break;
                        }
                    }
                }
                if (seguro) {
                    todosNumerosParaSorteio.add(candidato);
                    usados.add(candidato);
                }
            }
        }

        Collections.shuffle(todosNumerosParaSorteio);
        todosNumerosParaSorteio.add(numeroFinal);
    }

    private char determinarLetra(int numero) {
        if (numero <= 15) return 'B';
        if (numero <= 30) return 'I';
        if (numero <= 45) return 'N';
        if (numero <= 60) return 'G';
        return 'O';
    }

    private void verificarCartelas() {
        boolean especialVenceu = false;

        for (Cartela cartela : cartelas) {
            long marcados = cartela.numeros.stream().filter(numerosSorteados::contains).count();
            int faltam = cartela.numeros.size() - (int) marcados;
            System.out.println("Cartela " + cartela.id + ": Faltam " + faltam + " números para o BINGO!");

            if (faltam == 0) {
                if (cartela.id == cartelaVencedoraEspecialId && rodadaAtual == 70) {
                    System.out.println("BINGO! Cartela " + cartela.id + " (SUA ESCOLHA) venceu na Rodada " + rodadaAtual + "!");
                    especialVenceu = true;
                    jogoAtivo = false;
                } else if (cartela.id != cartelaVencedoraEspecialId) {
                    System.out.println("ERRO: Cartela " + cartela.id + " venceu antes da Rodada 70!");
                    jogoAtivo = false;
                }
            }
        }

        if (rodadaAtual == 70 && !especialVenceu && cartelaVencedoraEspecialId != -1) {
            System.out.println("ERRO: A cartela especial não venceu na Rodada 70 como esperado!");
            jogoAtivo = false;
        }
    }

    private static class Cartela {
        int id;
        List<Integer> numeros;

        public Cartela(int id, List<Integer> numeros) {
            this.id = id;
            this.numeros = numeros;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Cartela ").append(id).append(": ");

            List<Integer> b = numeros.stream().filter(num -> num <= 15).sorted().collect(Collectors.toList());
            List<Integer> i = numeros.stream().filter(num -> num > 15 && num <= 30).sorted().collect(Collectors.toList());
            List<Integer> n = numeros.stream().filter(num -> num > 30 && num <= 45).sorted().collect(Collectors.toList());
            List<Integer> g = numeros.stream().filter(num -> num > 45 && num <= 60).sorted().collect(Collectors.toList());
            List<Integer> o = numeros.stream().filter(num -> num > 60).sorted().collect(Collectors.toList());

            sb.append("B=").append(b).append(" ");
            sb.append("I=").append(i).append(" ");
            sb.append("N=").append(n).append(" ");
            sb.append("G=").append(g).append(" ");
            sb.append("O=").append(o);

            return sb.toString();
        }
    }
}

------------------------------------------------------------------------
------------------------------------------------------------------------
------------------------------------------------------------------------
------------------------------------------------------------------------
Teste agora , no teste eu defini que a cartela 18 DEVE GANHAR
------------------------------------------------------------------------
------------------------------------------------------------------------
------------------------------------------------------------------------
OUTPUT
run:

Digite o número da cartela que DEVE vencer no 70º sorteio (1-20): 18

20 CARTELAS DE BINGO CRIADAS:
Cartela 1: B=[3, 4, 7, 9, 11, 14] I=[17, 28, 29] N=[31, 32, 34, 37, 39, 40, 44, 45] G=[47, 51, 56] O=[66, 68, 71, 75]
Cartela 2: B=[5, 9, 12, 14, 15] I=[17, 18, 23, 26, 29, 30] N=[31, 32, 34, 35, 39, 43, 44, 45] G=[47, 54, 56] O=[61, 75]
Cartela 3: B=[5, 8, 9, 12, 15] I=[29] N=[31, 32, 36, 39, 40, 44, 45] G=[46, 47, 48, 54, 55, 56] O=[62, 66, 68, 69, 75]
Cartela 4: B=[5, 7, 8, 9, 14, 15] I=[16, 21] N=[31, 35, 39, 43, 44, 45] G=[46, 47, 49, 52, 54] O=[61, 62, 63, 67, 68]
Cartela 5: B=[3, 4, 5, 7, 14] I=[16, 17, 21, 28, 29, 30] N=[32, 44, 45] G=[46, 48, 49, 57] O=[61, 62, 69, 70, 71, 75]
Cartela 6: B=[4, 5, 7, 9] I=[20, 21, 26, 30] N=[31, 36, 44, 45] G=[46, 48, 49, 54, 56, 57] O=[61, 62, 67, 68, 70, 75]
Cartela 7: B=[7, 9, 12, 14, 15] I=[18, 28, 30] N=[31, 34, 35, 36, 37, 40, 43, 44] G=[46, 48, 49, 51, 55] O=[63, 68, 69]
Cartela 8: B=[4, 5, 8, 14, 15] I=[18, 23, 26, 28, 30] N=[31, 32, 34, 39, 45] G=[46, 48, 56] O=[62, 63, 66, 67, 71, 75]
Cartela 9: B=[4, 11, 12, 15] I=[20, 28, 29, 30] N=[32, 37, 39, 43] G=[46, 49, 51, 54, 55, 56, 57] O=[61, 68, 69, 71, 75]
Cartela 10: B=[7, 9, 11, 12, 14] I=[18, 20, 23, 29] N=[31, 36, 37, 39, 40] G=[47, 48, 52, 54, 55, 56] O=[67, 68, 70, 71]
Cartela 11: B=[4, 5, 8, 14] I=[17, 18, 23, 29, 30] N=[31, 32, 35, 36, 39, 44, 45] G=[46, 48, 55, 57] O=[62, 67, 71, 75]
Cartela 12: B=[3, 4, 7, 9, 12] I=[16, 21, 26, 28, 30] N=[32, 34, 37, 43] G=[47, 54, 56, 57] O=[61, 62, 63, 67, 69, 75]
Cartela 13: B=[3, 7, 8, 12, 14, 15] I=[17, 21, 29] N=[31, 32, 34, 35, 40, 43, 45] G=[51, 52, 55, 56, 57] O=[62, 66, 71]
Cartela 14: B=[4, 7, 14] I=[16, 18, 20, 23, 28] N=[31, 32, 34, 36, 37, 39, 40] G=[47, 54, 56, 57] O=[61, 66, 68, 69, 75]
Cartela 15: B=[3, 5, 8, 11] I=[16, 17, 21, 23, 26, 28, 29, 30] N=[32, 36, 37, 39, 40, 45] G=[54, 57] O=[61, 66, 71, 75]
Cartela 16: B=[3, 4, 8, 14] I=[16, 23, 26, 28, 30] N=[31, 34, 39, 40, 43, 44, 45] G=[47, 48, 49, 51, 52, 54] O=[67, 71]
Cartela 17: B=[5, 7, 8, 12, 14] I=[17, 21, 23, 26, 28, 29] N=[31, 35, 36, 37, 43, 45] G=[46, 51, 54, 55] O=[61, 62, 70]
Cartela 18: B=[1, 2, 6, 10, 13] I=[19, 22, 24, 25, 27] N=[33, 38, 41, 42] G=[50, 53, 58, 59, 60] O=[64, 65, 72, 73, 74]
Cartela 19: B=[5, 7, 8, 9, 11, 14, 15] I=[16, 20, 21, 23, 30] N=[32, 36, 39, 40] G=[46, 47, 48, 55, 56] O=[61, 67, 71]
Cartela 20: B=[3, 7, 9, 12, 14] I=[17, 18, 23, 26, 30] N=[35, 36, 40, 44] G=[46, 48, 52, 54, 57] O=[61, 63, 66, 67, 69]

INICIANDO O JOGO DE BINGO!
Pressione ENTER para sortear um número...



Rodada 1: Número sorteado: I-21
Cartela 1: Faltam 24 números para o BINGO!
Cartela 2: Faltam 24 números para o BINGO!
Cartela 3: Faltam 24 números para o BINGO!
Cartela 4: Faltam 23 números para o BINGO!
Cartela 5: Faltam 23 números para o BINGO!
Cartela 6: Faltam 23 números para o BINGO!
Cartela 7: Faltam 24 números para o BINGO!
Cartela 8: Faltam 24 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 24 números para o BINGO!
Cartela 11: Faltam 24 números para o BINGO!
Cartela 12: Faltam 23 números para o BINGO!
Cartela 13: Faltam 23 números para o BINGO!
Cartela 14: Faltam 24 números para o BINGO!
Cartela 15: Faltam 23 números para o BINGO!
Cartela 16: Faltam 24 números para o BINGO!
Cartela 17: Faltam 23 números para o BINGO!
Cartela 18: Faltam 24 números para o BINGO!
Cartela 19: Faltam 23 números para o BINGO!
Cartela 20: Faltam 24 números para o BINGO!


Rodada 2: Número sorteado: G-58
Cartela 1: Faltam 24 números para o BINGO!
Cartela 2: Faltam 24 números para o BINGO!
Cartela 3: Faltam 24 números para o BINGO!
Cartela 4: Faltam 23 números para o BINGO!
Cartela 5: Faltam 23 números para o BINGO!
Cartela 6: Faltam 23 números para o BINGO!
Cartela 7: Faltam 24 números para o BINGO!
Cartela 8: Faltam 24 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 24 números para o BINGO!
Cartela 11: Faltam 24 números para o BINGO!
Cartela 12: Faltam 23 números para o BINGO!
Cartela 13: Faltam 23 números para o BINGO!
Cartela 14: Faltam 24 números para o BINGO!
Cartela 15: Faltam 23 números para o BINGO!
Cartela 16: Faltam 24 números para o BINGO!
Cartela 17: Faltam 23 números para o BINGO!
Cartela 18: Faltam 23 números para o BINGO!
Cartela 19: Faltam 23 números para o BINGO!
Cartela 20: Faltam 24 números para o BINGO!


Rodada 3: Número sorteado: N-44
Cartela 1: Faltam 23 números para o BINGO!
Cartela 2: Faltam 23 números para o BINGO!
Cartela 3: Faltam 23 números para o BINGO!
Cartela 4: Faltam 22 números para o BINGO!
Cartela 5: Faltam 22 números para o BINGO!
Cartela 6: Faltam 22 números para o BINGO!
Cartela 7: Faltam 23 números para o BINGO!
Cartela 8: Faltam 24 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 24 números para o BINGO!
Cartela 11: Faltam 23 números para o BINGO!
Cartela 12: Faltam 23 números para o BINGO!
Cartela 13: Faltam 23 números para o BINGO!
Cartela 14: Faltam 24 números para o BINGO!
Cartela 15: Faltam 23 números para o BINGO!
Cartela 16: Faltam 23 números para o BINGO!
Cartela 17: Faltam 23 números para o BINGO!
Cartela 18: Faltam 23 números para o BINGO!
Cartela 19: Faltam 23 números para o BINGO!
Cartela 20: Faltam 23 números para o BINGO!


Rodada 4: Número sorteado: N-36
Cartela 1: Faltam 23 números para o BINGO!
Cartela 2: Faltam 23 números para o BINGO!
Cartela 3: Faltam 22 números para o BINGO!
Cartela 4: Faltam 22 números para o BINGO!
Cartela 5: Faltam 22 números para o BINGO!
Cartela 6: Faltam 21 números para o BINGO!
Cartela 7: Faltam 22 números para o BINGO!
Cartela 8: Faltam 24 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 23 números para o BINGO!
Cartela 11: Faltam 22 números para o BINGO!
Cartela 12: Faltam 23 números para o BINGO!
Cartela 13: Faltam 23 números para o BINGO!
Cartela 14: Faltam 23 números para o BINGO!
Cartela 15: Faltam 22 números para o BINGO!
Cartela 16: Faltam 23 números para o BINGO!
Cartela 17: Faltam 22 números para o BINGO!
Cartela 18: Faltam 23 números para o BINGO!
Cartela 19: Faltam 22 números para o BINGO!
Cartela 20: Faltam 22 números para o BINGO!


Rodada 5: Número sorteado: N-35
Cartela 1: Faltam 23 números para o BINGO!
Cartela 2: Faltam 22 números para o BINGO!
Cartela 3: Faltam 22 números para o BINGO!
Cartela 4: Faltam 21 números para o BINGO!
Cartela 5: Faltam 22 números para o BINGO!
Cartela 6: Faltam 21 números para o BINGO!
Cartela 7: Faltam 21 números para o BINGO!
Cartela 8: Faltam 24 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 23 números para o BINGO!
Cartela 11: Faltam 21 números para o BINGO!
Cartela 12: Faltam 23 números para o BINGO!
Cartela 13: Faltam 22 números para o BINGO!
Cartela 14: Faltam 23 números para o BINGO!
Cartela 15: Faltam 22 números para o BINGO!
Cartela 16: Faltam 23 números para o BINGO!
Cartela 17: Faltam 21 números para o BINGO!
Cartela 18: Faltam 23 números para o BINGO!
Cartela 19: Faltam 22 números para o BINGO!
Cartela 20: Faltam 21 números para o BINGO!


Rodada 6: Número sorteado: B-8
Cartela 1: Faltam 23 números para o BINGO!
Cartela 2: Faltam 22 números para o BINGO!
Cartela 3: Faltam 21 números para o BINGO!
Cartela 4: Faltam 20 números para o BINGO!
Cartela 5: Faltam 22 números para o BINGO!
Cartela 6: Faltam 21 números para o BINGO!
Cartela 7: Faltam 21 números para o BINGO!
Cartela 8: Faltam 23 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 23 números para o BINGO!
Cartela 11: Faltam 20 números para o BINGO!
Cartela 12: Faltam 23 números para o BINGO!
Cartela 13: Faltam 21 números para o BINGO!
Cartela 14: Faltam 23 números para o BINGO!
Cartela 15: Faltam 21 números para o BINGO!
Cartela 16: Faltam 22 números para o BINGO!
Cartela 17: Faltam 20 números para o BINGO!
Cartela 18: Faltam 23 números para o BINGO!
Cartela 19: Faltam 21 números para o BINGO!
Cartela 20: Faltam 21 números para o BINGO!


Rodada 7: Número sorteado: O-62
Cartela 1: Faltam 23 números para o BINGO!
Cartela 2: Faltam 22 números para o BINGO!
Cartela 3: Faltam 20 números para o BINGO!
Cartela 4: Faltam 19 números para o BINGO!
Cartela 5: Faltam 21 números para o BINGO!
Cartela 6: Faltam 20 números para o BINGO!
Cartela 7: Faltam 21 números para o BINGO!
Cartela 8: Faltam 22 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 23 números para o BINGO!
Cartela 11: Faltam 19 números para o BINGO!
Cartela 12: Faltam 22 números para o BINGO!
Cartela 13: Faltam 20 números para o BINGO!
Cartela 14: Faltam 23 números para o BINGO!
Cartela 15: Faltam 21 números para o BINGO!
Cartela 16: Faltam 22 números para o BINGO!
Cartela 17: Faltam 19 números para o BINGO!
Cartela 18: Faltam 23 números para o BINGO!
Cartela 19: Faltam 21 números para o BINGO!
Cartela 20: Faltam 21 números para o BINGO!


Rodada 8: Número sorteado: I-24
Cartela 1: Faltam 23 números para o BINGO!
Cartela 2: Faltam 22 números para o BINGO!
Cartela 3: Faltam 20 números para o BINGO!
Cartela 4: Faltam 19 números para o BINGO!
Cartela 5: Faltam 21 números para o BINGO!
Cartela 6: Faltam 20 números para o BINGO!
Cartela 7: Faltam 21 números para o BINGO!
Cartela 8: Faltam 22 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 23 números para o BINGO!
Cartela 11: Faltam 19 números para o BINGO!
Cartela 12: Faltam 22 números para o BINGO!
Cartela 13: Faltam 20 números para o BINGO!
Cartela 14: Faltam 23 números para o BINGO!
Cartela 15: Faltam 21 números para o BINGO!
Cartela 16: Faltam 22 números para o BINGO!
Cartela 17: Faltam 19 números para o BINGO!
Cartela 18: Faltam 22 números para o BINGO!
Cartela 19: Faltam 21 números para o BINGO!
Cartela 20: Faltam 21 números para o BINGO!


Rodada 9: Número sorteado: B-1
Cartela 1: Faltam 23 números para o BINGO!
Cartela 2: Faltam 22 números para o BINGO!
Cartela 3: Faltam 20 números para o BINGO!
Cartela 4: Faltam 19 números para o BINGO!
Cartela 5: Faltam 21 números para o BINGO!
Cartela 6: Faltam 20 números para o BINGO!
Cartela 7: Faltam 21 números para o BINGO!
Cartela 8: Faltam 22 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 23 números para o BINGO!
Cartela 11: Faltam 19 números para o BINGO!
Cartela 12: Faltam 22 números para o BINGO!
Cartela 13: Faltam 20 números para o BINGO!
Cartela 14: Faltam 23 números para o BINGO!
Cartela 15: Faltam 21 números para o BINGO!
Cartela 16: Faltam 22 números para o BINGO!
Cartela 17: Faltam 19 números para o BINGO!
Cartela 18: Faltam 21 números para o BINGO!
Cartela 19: Faltam 21 números para o BINGO!
Cartela 20: Faltam 21 números para o BINGO!


Rodada 10: Número sorteado: N-40
Cartela 1: Faltam 22 números para o BINGO!
Cartela 2: Faltam 22 números para o BINGO!
Cartela 3: Faltam 19 números para o BINGO!
Cartela 4: Faltam 19 números para o BINGO!
Cartela 5: Faltam 21 números para o BINGO!
Cartela 6: Faltam 20 números para o BINGO!
Cartela 7: Faltam 20 números para o BINGO!
Cartela 8: Faltam 22 números para o BINGO!
Cartela 9: Faltam 24 números para o BINGO!
Cartela 10: Faltam 22 números para o BINGO!
Cartela 11: Faltam 19 números para o BINGO!
Cartela 12: Faltam 22 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 22 números para o BINGO!
Cartela 15: Faltam 20 números para o BINGO!
Cartela 16: Faltam 21 números para o BINGO!
Cartela 17: Faltam 19 números para o BINGO!
Cartela 18: Faltam 21 números para o BINGO!
Cartela 19: Faltam 20 números para o BINGO!
Cartela 20: Faltam 20 números para o BINGO!


Rodada 11: Número sorteado: N-37
Cartela 1: Faltam 21 números para o BINGO!
Cartela 2: Faltam 22 números para o BINGO!
Cartela 3: Faltam 19 números para o BINGO!
Cartela 4: Faltam 19 números para o BINGO!
Cartela 5: Faltam 21 números para o BINGO!
Cartela 6: Faltam 20 números para o BINGO!
Cartela 7: Faltam 19 números para o BINGO!
Cartela 8: Faltam 22 números para o BINGO!
Cartela 9: Faltam 23 números para o BINGO!
Cartela 10: Faltam 21 números para o BINGO!
Cartela 11: Faltam 19 números para o BINGO!
Cartela 12: Faltam 21 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 21 números para o BINGO!
Cartela 15: Faltam 19 números para o BINGO!
Cartela 16: Faltam 21 números para o BINGO!
Cartela 17: Faltam 18 números para o BINGO!
Cartela 18: Faltam 21 números para o BINGO!
Cartela 19: Faltam 20 números para o BINGO!
Cartela 20: Faltam 20 números para o BINGO!


Rodada 12: Número sorteado: B-9
Cartela 1: Faltam 20 números para o BINGO!
Cartela 2: Faltam 21 números para o BINGO!
Cartela 3: Faltam 18 números para o BINGO!
Cartela 4: Faltam 18 números para o BINGO!
Cartela 5: Faltam 21 números para o BINGO!
Cartela 6: Faltam 19 números para o BINGO!
Cartela 7: Faltam 18 números para o BINGO!
Cartela 8: Faltam 22 números para o BINGO!
Cartela 9: Faltam 23 números para o BINGO!
Cartela 10: Faltam 20 números para o BINGO!
Cartela 11: Faltam 19 números para o BINGO!
Cartela 12: Faltam 20 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 21 números para o BINGO!
Cartela 15: Faltam 19 números para o BINGO!
Cartela 16: Faltam 21 números para o BINGO!
Cartela 17: Faltam 18 números para o BINGO!
Cartela 18: Faltam 21 números para o BINGO!
Cartela 19: Faltam 19 números para o BINGO!
Cartela 20: Faltam 19 números para o BINGO!


Rodada 13: Número sorteado: B-4
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 21 números para o BINGO!
Cartela 3: Faltam 18 números para o BINGO!
Cartela 4: Faltam 18 números para o BINGO!
Cartela 5: Faltam 20 números para o BINGO!
Cartela 6: Faltam 18 números para o BINGO!
Cartela 7: Faltam 18 números para o BINGO!
Cartela 8: Faltam 21 números para o BINGO!
Cartela 9: Faltam 22 números para o BINGO!
Cartela 10: Faltam 20 números para o BINGO!
Cartela 11: Faltam 18 números para o BINGO!
Cartela 12: Faltam 19 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 20 números para o BINGO!
Cartela 15: Faltam 19 números para o BINGO!
Cartela 16: Faltam 20 números para o BINGO!
Cartela 17: Faltam 18 números para o BINGO!
Cartela 18: Faltam 21 números para o BINGO!
Cartela 19: Faltam 19 números para o BINGO!
Cartela 20: Faltam 19 números para o BINGO!


Rodada 14: Número sorteado: G-53
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 21 números para o BINGO!
Cartela 3: Faltam 18 números para o BINGO!
Cartela 4: Faltam 18 números para o BINGO!
Cartela 5: Faltam 20 números para o BINGO!
Cartela 6: Faltam 18 números para o BINGO!
Cartela 7: Faltam 18 números para o BINGO!
Cartela 8: Faltam 21 números para o BINGO!
Cartela 9: Faltam 22 números para o BINGO!
Cartela 10: Faltam 20 números para o BINGO!
Cartela 11: Faltam 18 números para o BINGO!
Cartela 12: Faltam 19 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 20 números para o BINGO!
Cartela 15: Faltam 19 números para o BINGO!
Cartela 16: Faltam 20 números para o BINGO!
Cartela 17: Faltam 18 números para o BINGO!
Cartela 18: Faltam 20 números para o BINGO!
Cartela 19: Faltam 19 números para o BINGO!
Cartela 20: Faltam 19 números para o BINGO!


Rodada 15: Número sorteado: G-54
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 17 números para o BINGO!
Cartela 4: Faltam 17 números para o BINGO!
Cartela 5: Faltam 20 números para o BINGO!
Cartela 6: Faltam 17 números para o BINGO!
Cartela 7: Faltam 18 números para o BINGO!
Cartela 8: Faltam 21 números para o BINGO!
Cartela 9: Faltam 21 números para o BINGO!
Cartela 10: Faltam 19 números para o BINGO!
Cartela 11: Faltam 18 números para o BINGO!
Cartela 12: Faltam 18 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 19 números para o BINGO!
Cartela 15: Faltam 18 números para o BINGO!
Cartela 16: Faltam 19 números para o BINGO!
Cartela 17: Faltam 17 números para o BINGO!
Cartela 18: Faltam 20 números para o BINGO!
Cartela 19: Faltam 19 números para o BINGO!
Cartela 20: Faltam 18 números para o BINGO!


Rodada 16: Número sorteado: O-67
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 17 números para o BINGO!
Cartela 4: Faltam 16 números para o BINGO!
Cartela 5: Faltam 20 números para o BINGO!
Cartela 6: Faltam 16 números para o BINGO!
Cartela 7: Faltam 18 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 21 números para o BINGO!
Cartela 10: Faltam 18 números para o BINGO!
Cartela 11: Faltam 17 números para o BINGO!
Cartela 12: Faltam 17 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 19 números para o BINGO!
Cartela 15: Faltam 18 números para o BINGO!
Cartela 16: Faltam 18 números para o BINGO!
Cartela 17: Faltam 17 números para o BINGO!
Cartela 18: Faltam 20 números para o BINGO!
Cartela 19: Faltam 18 números para o BINGO!
Cartela 20: Faltam 17 números para o BINGO!


Rodada 17: Número sorteado: O-69
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 16 números para o BINGO!
Cartela 4: Faltam 16 números para o BINGO!
Cartela 5: Faltam 19 números para o BINGO!
Cartela 6: Faltam 16 números para o BINGO!
Cartela 7: Faltam 17 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 20 números para o BINGO!
Cartela 10: Faltam 18 números para o BINGO!
Cartela 11: Faltam 17 números para o BINGO!
Cartela 12: Faltam 16 números para o BINGO!
Cartela 13: Faltam 19 números para o BINGO!
Cartela 14: Faltam 18 números para o BINGO!
Cartela 15: Faltam 18 números para o BINGO!
Cartela 16: Faltam 18 números para o BINGO!
Cartela 17: Faltam 17 números para o BINGO!
Cartela 18: Faltam 20 números para o BINGO!
Cartela 19: Faltam 18 números para o BINGO!
Cartela 20: Faltam 16 números para o BINGO!


Rodada 18: Número sorteado: G-57
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 16 números para o BINGO!
Cartela 4: Faltam 16 números para o BINGO!
Cartela 5: Faltam 18 números para o BINGO!
Cartela 6: Faltam 15 números para o BINGO!
Cartela 7: Faltam 17 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 19 números para o BINGO!
Cartela 10: Faltam 18 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 15 números para o BINGO!
Cartela 13: Faltam 18 números para o BINGO!
Cartela 14: Faltam 17 números para o BINGO!
Cartela 15: Faltam 17 números para o BINGO!
Cartela 16: Faltam 18 números para o BINGO!
Cartela 17: Faltam 17 números para o BINGO!
Cartela 18: Faltam 20 números para o BINGO!
Cartela 19: Faltam 18 números para o BINGO!
Cartela 20: Faltam 15 números para o BINGO!


Rodada 19: Número sorteado: O-65
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 16 números para o BINGO!
Cartela 4: Faltam 16 números para o BINGO!
Cartela 5: Faltam 18 números para o BINGO!
Cartela 6: Faltam 15 números para o BINGO!
Cartela 7: Faltam 17 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 19 números para o BINGO!
Cartela 10: Faltam 18 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 15 números para o BINGO!
Cartela 13: Faltam 18 números para o BINGO!
Cartela 14: Faltam 17 números para o BINGO!
Cartela 15: Faltam 17 números para o BINGO!
Cartela 16: Faltam 18 números para o BINGO!
Cartela 17: Faltam 17 números para o BINGO!
Cartela 18: Faltam 19 números para o BINGO!
Cartela 19: Faltam 18 números para o BINGO!
Cartela 20: Faltam 15 números para o BINGO!


Rodada 20: Número sorteado: O-64
Cartela 1: Faltam 19 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 16 números para o BINGO!
Cartela 4: Faltam 16 números para o BINGO!
Cartela 5: Faltam 18 números para o BINGO!
Cartela 6: Faltam 15 números para o BINGO!
Cartela 7: Faltam 17 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 19 números para o BINGO!
Cartela 10: Faltam 18 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 15 números para o BINGO!
Cartela 13: Faltam 18 números para o BINGO!
Cartela 14: Faltam 17 números para o BINGO!
Cartela 15: Faltam 17 números para o BINGO!
Cartela 16: Faltam 18 números para o BINGO!
Cartela 17: Faltam 17 números para o BINGO!
Cartela 18: Faltam 18 números para o BINGO!
Cartela 19: Faltam 18 números para o BINGO!
Cartela 20: Faltam 15 números para o BINGO!


Rodada 21: Número sorteado: B-11
Cartela 1: Faltam 18 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 16 números para o BINGO!
Cartela 4: Faltam 16 números para o BINGO!
Cartela 5: Faltam 18 números para o BINGO!
Cartela 6: Faltam 15 números para o BINGO!
Cartela 7: Faltam 17 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 18 números para o BINGO!
Cartela 10: Faltam 17 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 15 números para o BINGO!
Cartela 13: Faltam 18 números para o BINGO!
Cartela 14: Faltam 17 números para o BINGO!
Cartela 15: Faltam 16 números para o BINGO!
Cartela 16: Faltam 18 números para o BINGO!
Cartela 17: Faltam 17 números para o BINGO!
Cartela 18: Faltam 18 números para o BINGO!
Cartela 19: Faltam 17 números para o BINGO!
Cartela 20: Faltam 15 números para o BINGO!


Rodada 22: Número sorteado: B-7
Cartela 1: Faltam 17 números para o BINGO!
Cartela 2: Faltam 20 números para o BINGO!
Cartela 3: Faltam 16 números para o BINGO!
Cartela 4: Faltam 15 números para o BINGO!
Cartela 5: Faltam 17 números para o BINGO!
Cartela 6: Faltam 14 números para o BINGO!
Cartela 7: Faltam 16 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 18 números para o BINGO!
Cartela 10: Faltam 16 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 14 números para o BINGO!
Cartela 13: Faltam 17 números para o BINGO!
Cartela 14: Faltam 16 números para o BINGO!
Cartela 15: Faltam 16 números para o BINGO!
Cartela 16: Faltam 18 números para o BINGO!
Cartela 17: Faltam 16 números para o BINGO!
Cartela 18: Faltam 18 números para o BINGO!
Cartela 19: Faltam 16 números para o BINGO!
Cartela 20: Faltam 14 números para o BINGO!


Rodada 23: Número sorteado: N-43
Cartela 1: Faltam 17 números para o BINGO!
Cartela 2: Faltam 19 números para o BINGO!
Cartela 3: Faltam 16 números para o BINGO!
Cartela 4: Faltam 14 números para o BINGO!
Cartela 5: Faltam 17 números para o BINGO!
Cartela 6: Faltam 14 números para o BINGO!
Cartela 7: Faltam 15 números para o BINGO!
Cartela 8: Faltam 20 números para o BINGO!
Cartela 9: Faltam 17 números para o BINGO!
Cartela 10: Faltam 16 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 16 números para o BINGO!
Cartela 14: Faltam 16 números para o BINGO!
Cartela 15: Faltam 16 números para o BINGO!
Cartela 16: Faltam 17 números para o BINGO!
Cartela 17: Faltam 15 números para o BINGO!
Cartela 18: Faltam 18 números para o BINGO!
Cartela 19: Faltam 16 números para o BINGO!
Cartela 20: Faltam 14 números para o BINGO!


Rodada 24: Número sorteado: O-66
Cartela 1: Faltam 16 números para o BINGO!
Cartela 2: Faltam 19 números para o BINGO!
Cartela 3: Faltam 15 números para o BINGO!
Cartela 4: Faltam 14 números para o BINGO!
Cartela 5: Faltam 17 números para o BINGO!
Cartela 6: Faltam 14 números para o BINGO!
Cartela 7: Faltam 15 números para o BINGO!
Cartela 8: Faltam 19 números para o BINGO!
Cartela 9: Faltam 17 números para o BINGO!
Cartela 10: Faltam 16 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 15 números para o BINGO!
Cartela 14: Faltam 15 números para o BINGO!
Cartela 15: Faltam 15 números para o BINGO!
Cartela 16: Faltam 17 números para o BINGO!
Cartela 17: Faltam 15 números para o BINGO!
Cartela 18: Faltam 18 números para o BINGO!
Cartela 19: Faltam 16 números para o BINGO!
Cartela 20: Faltam 13 números para o BINGO!


Rodada 25: Número sorteado: I-20
Cartela 1: Faltam 16 números para o BINGO!
Cartela 2: Faltam 19 números para o BINGO!
Cartela 3: Faltam 15 números para o BINGO!
Cartela 4: Faltam 14 números para o BINGO!
Cartela 5: Faltam 17 números para o BINGO!
Cartela 6: Faltam 13 números para o BINGO!
Cartela 7: Faltam 15 números para o BINGO!
Cartela 8: Faltam 19 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 15 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 15 números para o BINGO!
Cartela 14: Faltam 14 números para o BINGO!
Cartela 15: Faltam 15 números para o BINGO!
Cartela 16: Faltam 17 números para o BINGO!
Cartela 17: Faltam 15 números para o BINGO!
Cartela 18: Faltam 18 números para o BINGO!
Cartela 19: Faltam 15 números para o BINGO!
Cartela 20: Faltam 13 números para o BINGO!


Rodada 26: Número sorteado: I-19
Cartela 1: Faltam 16 números para o BINGO!
Cartela 2: Faltam 19 números para o BINGO!
Cartela 3: Faltam 15 números para o BINGO!
Cartela 4: Faltam 14 números para o BINGO!
Cartela 5: Faltam 17 números para o BINGO!
Cartela 6: Faltam 13 números para o BINGO!
Cartela 7: Faltam 15 números para o BINGO!
Cartela 8: Faltam 19 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 15 números para o BINGO!
Cartela 11: Faltam 16 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 15 números para o BINGO!
Cartela 14: Faltam 14 números para o BINGO!
Cartela 15: Faltam 15 números para o BINGO!
Cartela 16: Faltam 17 números para o BINGO!
Cartela 17: Faltam 15 números para o BINGO!
Cartela 18: Faltam 17 números para o BINGO!
Cartela 19: Faltam 15 números para o BINGO!
Cartela 20: Faltam 13 números para o BINGO!


Rodada 27: Número sorteado: N-45
Cartela 1: Faltam 15 números para o BINGO!
Cartela 2: Faltam 18 números para o BINGO!
Cartela 3: Faltam 14 números para o BINGO!
Cartela 4: Faltam 13 números para o BINGO!
Cartela 5: Faltam 16 números para o BINGO!
Cartela 6: Faltam 12 números para o BINGO!
Cartela 7: Faltam 15 números para o BINGO!
Cartela 8: Faltam 18 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 15 números para o BINGO!
Cartela 11: Faltam 15 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 14 números para o BINGO!
Cartela 14: Faltam 14 números para o BINGO!
Cartela 15: Faltam 14 números para o BINGO!
Cartela 16: Faltam 16 números para o BINGO!
Cartela 17: Faltam 14 números para o BINGO!
Cartela 18: Faltam 17 números para o BINGO!
Cartela 19: Faltam 15 números para o BINGO!
Cartela 20: Faltam 13 números para o BINGO!


Rodada 28: Número sorteado: G-60
Cartela 1: Faltam 15 números para o BINGO!
Cartela 2: Faltam 18 números para o BINGO!
Cartela 3: Faltam 14 números para o BINGO!
Cartela 4: Faltam 13 números para o BINGO!
Cartela 5: Faltam 16 números para o BINGO!
Cartela 6: Faltam 12 números para o BINGO!
Cartela 7: Faltam 15 números para o BINGO!
Cartela 8: Faltam 18 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 15 números para o BINGO!
Cartela 11: Faltam 15 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 14 números para o BINGO!
Cartela 14: Faltam 14 números para o BINGO!
Cartela 15: Faltam 14 números para o BINGO!
Cartela 16: Faltam 16 números para o BINGO!
Cartela 17: Faltam 14 números para o BINGO!
Cartela 18: Faltam 16 números para o BINGO!
Cartela 19: Faltam 15 números para o BINGO!
Cartela 20: Faltam 13 números para o BINGO!


Rodada 29: Número sorteado: I-23
Cartela 1: Faltam 15 números para o BINGO!
Cartela 2: Faltam 17 números para o BINGO!
Cartela 3: Faltam 14 números para o BINGO!
Cartela 4: Faltam 13 números para o BINGO!
Cartela 5: Faltam 16 números para o BINGO!
Cartela 6: Faltam 12 números para o BINGO!
Cartela 7: Faltam 15 números para o BINGO!
Cartela 8: Faltam 17 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 14 números para o BINGO!
Cartela 11: Faltam 14 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 14 números para o BINGO!
Cartela 14: Faltam 13 números para o BINGO!
Cartela 15: Faltam 13 números para o BINGO!
Cartela 16: Faltam 15 números para o BINGO!
Cartela 17: Faltam 13 números para o BINGO!
Cartela 18: Faltam 16 números para o BINGO!
Cartela 19: Faltam 14 números para o BINGO!
Cartela 20: Faltam 12 números para o BINGO!


Rodada 30: Número sorteado: N-31
Cartela 1: Faltam 14 números para o BINGO!
Cartela 2: Faltam 16 números para o BINGO!
Cartela 3: Faltam 13 números para o BINGO!
Cartela 4: Faltam 12 números para o BINGO!
Cartela 5: Faltam 16 números para o BINGO!
Cartela 6: Faltam 11 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 16 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 13 números para o BINGO!
Cartela 11: Faltam 13 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 13 números para o BINGO!
Cartela 14: Faltam 12 números para o BINGO!
Cartela 15: Faltam 13 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 12 números para o BINGO!
Cartela 18: Faltam 16 números para o BINGO!
Cartela 19: Faltam 14 números para o BINGO!
Cartela 20: Faltam 12 números para o BINGO!


Rodada 31: Número sorteado: G-50
Cartela 1: Faltam 14 números para o BINGO!
Cartela 2: Faltam 16 números para o BINGO!
Cartela 3: Faltam 13 números para o BINGO!
Cartela 4: Faltam 12 números para o BINGO!
Cartela 5: Faltam 16 números para o BINGO!
Cartela 6: Faltam 11 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 16 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 13 números para o BINGO!
Cartela 11: Faltam 13 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 13 números para o BINGO!
Cartela 14: Faltam 12 números para o BINGO!
Cartela 15: Faltam 13 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 12 números para o BINGO!
Cartela 18: Faltam 15 números para o BINGO!
Cartela 19: Faltam 14 números para o BINGO!
Cartela 20: Faltam 12 números para o BINGO!


Rodada 32: Número sorteado: N-38
Cartela 1: Faltam 14 números para o BINGO!
Cartela 2: Faltam 16 números para o BINGO!
Cartela 3: Faltam 13 números para o BINGO!
Cartela 4: Faltam 12 números para o BINGO!
Cartela 5: Faltam 16 números para o BINGO!
Cartela 6: Faltam 11 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 16 números para o BINGO!
Cartela 9: Faltam 16 números para o BINGO!
Cartela 10: Faltam 13 números para o BINGO!
Cartela 11: Faltam 13 números para o BINGO!
Cartela 12: Faltam 13 números para o BINGO!
Cartela 13: Faltam 13 números para o BINGO!
Cartela 14: Faltam 12 números para o BINGO!
Cartela 15: Faltam 13 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 12 números para o BINGO!
Cartela 18: Faltam 14 números para o BINGO!
Cartela 19: Faltam 14 números para o BINGO!
Cartela 20: Faltam 12 números para o BINGO!


Rodada 33: Número sorteado: O-61
Cartela 1: Faltam 14 números para o BINGO!
Cartela 2: Faltam 15 números para o BINGO!
Cartela 3: Faltam 13 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 15 números para o BINGO!
Cartela 6: Faltam 10 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 16 números para o BINGO!
Cartela 9: Faltam 15 números para o BINGO!
Cartela 10: Faltam 13 números para o BINGO!
Cartela 11: Faltam 13 números para o BINGO!
Cartela 12: Faltam 12 números para o BINGO!
Cartela 13: Faltam 13 números para o BINGO!
Cartela 14: Faltam 11 números para o BINGO!
Cartela 15: Faltam 12 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 14 números para o BINGO!
Cartela 19: Faltam 13 números para o BINGO!
Cartela 20: Faltam 11 números para o BINGO!


Rodada 34: Número sorteado: G-56
Cartela 1: Faltam 13 números para o BINGO!
Cartela 2: Faltam 14 números para o BINGO!
Cartela 3: Faltam 12 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 15 números para o BINGO!
Cartela 6: Faltam 9 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 15 números para o BINGO!
Cartela 9: Faltam 14 números para o BINGO!
Cartela 10: Faltam 12 números para o BINGO!
Cartela 11: Faltam 13 números para o BINGO!
Cartela 12: Faltam 11 números para o BINGO!
Cartela 13: Faltam 12 números para o BINGO!
Cartela 14: Faltam 10 números para o BINGO!
Cartela 15: Faltam 12 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 14 números para o BINGO!
Cartela 19: Faltam 12 números para o BINGO!
Cartela 20: Faltam 11 números para o BINGO!


Rodada 35: Número sorteado: B-6
Cartela 1: Faltam 13 números para o BINGO!
Cartela 2: Faltam 14 números para o BINGO!
Cartela 3: Faltam 12 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 15 números para o BINGO!
Cartela 6: Faltam 9 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 15 números para o BINGO!
Cartela 9: Faltam 14 números para o BINGO!
Cartela 10: Faltam 12 números para o BINGO!
Cartela 11: Faltam 13 números para o BINGO!
Cartela 12: Faltam 11 números para o BINGO!
Cartela 13: Faltam 12 números para o BINGO!
Cartela 14: Faltam 10 números para o BINGO!
Cartela 15: Faltam 12 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 13 números para o BINGO!
Cartela 19: Faltam 12 números para o BINGO!
Cartela 20: Faltam 11 números para o BINGO!


Rodada 36: Número sorteado: O-75
Cartela 1: Faltam 12 números para o BINGO!
Cartela 2: Faltam 13 números para o BINGO!
Cartela 3: Faltam 11 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 14 números para o BINGO!
Cartela 9: Faltam 13 números para o BINGO!
Cartela 10: Faltam 12 números para o BINGO!
Cartela 11: Faltam 12 números para o BINGO!
Cartela 12: Faltam 10 números para o BINGO!
Cartela 13: Faltam 12 números para o BINGO!
Cartela 14: Faltam 9 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 13 números para o BINGO!
Cartela 19: Faltam 12 números para o BINGO!
Cartela 20: Faltam 11 números para o BINGO!


Rodada 37: Número sorteado: B-2
Cartela 1: Faltam 12 números para o BINGO!
Cartela 2: Faltam 13 números para o BINGO!
Cartela 3: Faltam 11 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 14 números para o BINGO!
Cartela 9: Faltam 13 números para o BINGO!
Cartela 10: Faltam 12 números para o BINGO!
Cartela 11: Faltam 12 números para o BINGO!
Cartela 12: Faltam 10 números para o BINGO!
Cartela 13: Faltam 12 números para o BINGO!
Cartela 14: Faltam 9 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 12 números para o BINGO!
Cartela 19: Faltam 12 números para o BINGO!
Cartela 20: Faltam 11 números para o BINGO!


Rodada 38: Número sorteado: O-73
Cartela 1: Faltam 12 números para o BINGO!
Cartela 2: Faltam 13 números para o BINGO!
Cartela 3: Faltam 11 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 14 números para o BINGO!
Cartela 9: Faltam 13 números para o BINGO!
Cartela 10: Faltam 12 números para o BINGO!
Cartela 11: Faltam 12 números para o BINGO!
Cartela 12: Faltam 10 números para o BINGO!
Cartela 13: Faltam 12 números para o BINGO!
Cartela 14: Faltam 9 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 11 números para o BINGO!
Cartela 19: Faltam 12 números para o BINGO!
Cartela 20: Faltam 11 números para o BINGO!


Rodada 39: Número sorteado: B-13
Cartela 1: Faltam 12 números para o BINGO!
Cartela 2: Faltam 13 números para o BINGO!
Cartela 3: Faltam 11 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 14 números para o BINGO!
Cartela 8: Faltam 14 números para o BINGO!
Cartela 9: Faltam 13 números para o BINGO!
Cartela 10: Faltam 12 números para o BINGO!
Cartela 11: Faltam 12 números para o BINGO!
Cartela 12: Faltam 10 números para o BINGO!
Cartela 13: Faltam 12 números para o BINGO!
Cartela 14: Faltam 9 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 12 números para o BINGO!
Cartela 20: Faltam 11 números para o BINGO!


Rodada 40: Número sorteado: I-18
Cartela 1: Faltam 12 números para o BINGO!
Cartela 2: Faltam 12 números para o BINGO!
Cartela 3: Faltam 11 números para o BINGO!
Cartela 4: Faltam 11 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 13 números para o BINGO!
Cartela 8: Faltam 13 números para o BINGO!
Cartela 9: Faltam 13 números para o BINGO!
Cartela 10: Faltam 11 números para o BINGO!
Cartela 11: Faltam 11 números para o BINGO!
Cartela 12: Faltam 10 números para o BINGO!
Cartela 13: Faltam 12 números para o BINGO!
Cartela 14: Faltam 8 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 12 números para o BINGO!
Cartela 20: Faltam 10 números para o BINGO!


Rodada 41: Número sorteado: B-15
Cartela 1: Faltam 12 números para o BINGO!
Cartela 2: Faltam 11 números para o BINGO!
Cartela 3: Faltam 10 números para o BINGO!
Cartela 4: Faltam 10 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 12 números para o BINGO!
Cartela 8: Faltam 12 números para o BINGO!
Cartela 9: Faltam 12 números para o BINGO!
Cartela 10: Faltam 11 números para o BINGO!
Cartela 11: Faltam 11 números para o BINGO!
Cartela 12: Faltam 10 números para o BINGO!
Cartela 13: Faltam 11 números para o BINGO!
Cartela 14: Faltam 8 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 11 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 11 números para o BINGO!
Cartela 20: Faltam 10 números para o BINGO!


Rodada 42: Número sorteado: B-12
Cartela 1: Faltam 12 números para o BINGO!
Cartela 2: Faltam 10 números para o BINGO!
Cartela 3: Faltam 9 números para o BINGO!
Cartela 4: Faltam 10 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 11 números para o BINGO!
Cartela 8: Faltam 12 números para o BINGO!
Cartela 9: Faltam 11 números para o BINGO!
Cartela 10: Faltam 10 números para o BINGO!
Cartela 11: Faltam 11 números para o BINGO!
Cartela 12: Faltam 9 números para o BINGO!
Cartela 13: Faltam 10 números para o BINGO!
Cartela 14: Faltam 8 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 14 números para o BINGO!
Cartela 17: Faltam 10 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 11 números para o BINGO!
Cartela 20: Faltam 9 números para o BINGO!


Rodada 43: Número sorteado: G-47
Cartela 1: Faltam 11 números para o BINGO!
Cartela 2: Faltam 9 números para o BINGO!
Cartela 3: Faltam 8 números para o BINGO!
Cartela 4: Faltam 9 números para o BINGO!
Cartela 5: Faltam 14 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 11 números para o BINGO!
Cartela 8: Faltam 12 números para o BINGO!
Cartela 9: Faltam 11 números para o BINGO!
Cartela 10: Faltam 9 números para o BINGO!
Cartela 11: Faltam 11 números para o BINGO!
Cartela 12: Faltam 8 números para o BINGO!
Cartela 13: Faltam 10 números para o BINGO!
Cartela 14: Faltam 7 números para o BINGO!
Cartela 15: Faltam 11 números para o BINGO!
Cartela 16: Faltam 13 números para o BINGO!
Cartela 17: Faltam 10 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 10 números para o BINGO!
Cartela 20: Faltam 9 números para o BINGO!


Rodada 44: Número sorteado: I-29
Cartela 1: Faltam 10 números para o BINGO!
Cartela 2: Faltam 8 números para o BINGO!
Cartela 3: Faltam 7 números para o BINGO!
Cartela 4: Faltam 9 números para o BINGO!
Cartela 5: Faltam 13 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 11 números para o BINGO!
Cartela 8: Faltam 12 números para o BINGO!
Cartela 9: Faltam 10 números para o BINGO!
Cartela 10: Faltam 8 números para o BINGO!
Cartela 11: Faltam 10 números para o BINGO!
Cartela 12: Faltam 8 números para o BINGO!
Cartela 13: Faltam 9 números para o BINGO!
Cartela 14: Faltam 7 números para o BINGO!
Cartela 15: Faltam 10 números para o BINGO!
Cartela 16: Faltam 13 números para o BINGO!
Cartela 17: Faltam 9 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 10 números para o BINGO!
Cartela 20: Faltam 9 números para o BINGO!


Rodada 45: Número sorteado: B-3
Cartela 1: Faltam 9 números para o BINGO!
Cartela 2: Faltam 8 números para o BINGO!
Cartela 3: Faltam 7 números para o BINGO!
Cartela 4: Faltam 9 números para o BINGO!
Cartela 5: Faltam 12 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 11 números para o BINGO!
Cartela 8: Faltam 12 números para o BINGO!
Cartela 9: Faltam 10 números para o BINGO!
Cartela 10: Faltam 8 números para o BINGO!
Cartela 11: Faltam 10 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 8 números para o BINGO!
Cartela 14: Faltam 7 números para o BINGO!
Cartela 15: Faltam 9 números para o BINGO!
Cartela 16: Faltam 12 números para o BINGO!
Cartela 17: Faltam 9 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 10 números para o BINGO!
Cartela 20: Faltam 8 números para o BINGO!


Rodada 46: Número sorteado: N-39
Cartela 1: Faltam 8 números para o BINGO!
Cartela 2: Faltam 7 números para o BINGO!
Cartela 3: Faltam 6 números para o BINGO!
Cartela 4: Faltam 8 números para o BINGO!
Cartela 5: Faltam 12 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 11 números para o BINGO!
Cartela 8: Faltam 11 números para o BINGO!
Cartela 9: Faltam 9 números para o BINGO!
Cartela 10: Faltam 7 números para o BINGO!
Cartela 11: Faltam 9 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 8 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 8 números para o BINGO!
Cartela 16: Faltam 11 números para o BINGO!
Cartela 17: Faltam 9 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 9 números para o BINGO!
Cartela 20: Faltam 8 números para o BINGO!


Rodada 47: Número sorteado: I-17
Cartela 1: Faltam 7 números para o BINGO!
Cartela 2: Faltam 6 números para o BINGO!
Cartela 3: Faltam 6 números para o BINGO!
Cartela 4: Faltam 8 números para o BINGO!
Cartela 5: Faltam 11 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 11 números para o BINGO!
Cartela 8: Faltam 11 números para o BINGO!
Cartela 9: Faltam 9 números para o BINGO!
Cartela 10: Faltam 7 números para o BINGO!
Cartela 11: Faltam 8 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 7 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 7 números para o BINGO!
Cartela 16: Faltam 11 números para o BINGO!
Cartela 17: Faltam 8 números para o BINGO!
Cartela 18: Faltam 10 números para o BINGO!
Cartela 19: Faltam 9 números para o BINGO!
Cartela 20: Faltam 7 números para o BINGO!


Rodada 48: Número sorteado: I-27
Cartela 1: Faltam 7 números para o BINGO!
Cartela 2: Faltam 6 números para o BINGO!
Cartela 3: Faltam 6 números para o BINGO!
Cartela 4: Faltam 8 números para o BINGO!
Cartela 5: Faltam 11 números para o BINGO!
Cartela 6: Faltam 8 números para o BINGO!
Cartela 7: Faltam 11 números para o BINGO!
Cartela 8: Faltam 11 números para o BINGO!
Cartela 9: Faltam 9 números para o BINGO!
Cartela 10: Faltam 7 números para o BINGO!
Cartela 11: Faltam 8 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 7 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 7 números para o BINGO!
Cartela 16: Faltam 11 números para o BINGO!
Cartela 17: Faltam 8 números para o BINGO!
Cartela 18: Faltam 9 números para o BINGO!
Cartela 19: Faltam 9 números para o BINGO!
Cartela 20: Faltam 7 números para o BINGO!


Rodada 49: Número sorteado: G-48
Cartela 1: Faltam 7 números para o BINGO!
Cartela 2: Faltam 6 números para o BINGO!
Cartela 3: Faltam 5 números para o BINGO!
Cartela 4: Faltam 8 números para o BINGO!
Cartela 5: Faltam 10 números para o BINGO!
Cartela 6: Faltam 7 números para o BINGO!
Cartela 7: Faltam 10 números para o BINGO!
Cartela 8: Faltam 10 números para o BINGO!
Cartela 9: Faltam 9 números para o BINGO!
Cartela 10: Faltam 6 números para o BINGO!
Cartela 11: Faltam 7 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 7 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 7 números para o BINGO!
Cartela 16: Faltam 10 números para o BINGO!
Cartela 17: Faltam 8 números para o BINGO!
Cartela 18: Faltam 9 números para o BINGO!
Cartela 19: Faltam 8 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 50: Número sorteado: G-51
Cartela 1: Faltam 6 números para o BINGO!
Cartela 2: Faltam 6 números para o BINGO!
Cartela 3: Faltam 5 números para o BINGO!
Cartela 4: Faltam 8 números para o BINGO!
Cartela 5: Faltam 10 números para o BINGO!
Cartela 6: Faltam 7 números para o BINGO!
Cartela 7: Faltam 9 números para o BINGO!
Cartela 8: Faltam 10 números para o BINGO!
Cartela 9: Faltam 8 números para o BINGO!
Cartela 10: Faltam 6 números para o BINGO!
Cartela 11: Faltam 7 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 6 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 7 números para o BINGO!
Cartela 16: Faltam 9 números para o BINGO!
Cartela 17: Faltam 7 números para o BINGO!
Cartela 18: Faltam 9 números para o BINGO!
Cartela 19: Faltam 8 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 51: Número sorteado: N-41
Cartela 1: Faltam 6 números para o BINGO!
Cartela 2: Faltam 6 números para o BINGO!
Cartela 3: Faltam 5 números para o BINGO!
Cartela 4: Faltam 8 números para o BINGO!
Cartela 5: Faltam 10 números para o BINGO!
Cartela 6: Faltam 7 números para o BINGO!
Cartela 7: Faltam 9 números para o BINGO!
Cartela 8: Faltam 10 números para o BINGO!
Cartela 9: Faltam 8 números para o BINGO!
Cartela 10: Faltam 6 números para o BINGO!
Cartela 11: Faltam 7 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 6 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 7 números para o BINGO!
Cartela 16: Faltam 9 números para o BINGO!
Cartela 17: Faltam 7 números para o BINGO!
Cartela 18: Faltam 8 números para o BINGO!
Cartela 19: Faltam 8 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 52: Número sorteado: G-55
Cartela 1: Faltam 6 números para o BINGO!
Cartela 2: Faltam 6 números para o BINGO!
Cartela 3: Faltam 4 números para o BINGO!
Cartela 4: Faltam 8 números para o BINGO!
Cartela 5: Faltam 10 números para o BINGO!
Cartela 6: Faltam 7 números para o BINGO!
Cartela 7: Faltam 8 números para o BINGO!
Cartela 8: Faltam 10 números para o BINGO!
Cartela 9: Faltam 7 números para o BINGO!
Cartela 10: Faltam 5 números para o BINGO!
Cartela 11: Faltam 6 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 5 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 7 números para o BINGO!
Cartela 16: Faltam 9 números para o BINGO!
Cartela 17: Faltam 6 números para o BINGO!
Cartela 18: Faltam 8 números para o BINGO!
Cartela 19: Faltam 7 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 53: Número sorteado: B-5
Cartela 1: Faltam 6 números para o BINGO!
Cartela 2: Faltam 5 números para o BINGO!
Cartela 3: Faltam 3 números para o BINGO!
Cartela 4: Faltam 7 números para o BINGO!
Cartela 5: Faltam 9 números para o BINGO!
Cartela 6: Faltam 6 números para o BINGO!
Cartela 7: Faltam 8 números para o BINGO!
Cartela 8: Faltam 9 números para o BINGO!
Cartela 9: Faltam 7 números para o BINGO!
Cartela 10: Faltam 5 números para o BINGO!
Cartela 11: Faltam 5 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 5 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 6 números para o BINGO!
Cartela 16: Faltam 9 números para o BINGO!
Cartela 17: Faltam 5 números para o BINGO!
Cartela 18: Faltam 8 números para o BINGO!
Cartela 19: Faltam 6 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 54: Número sorteado: O-71
Cartela 1: Faltam 5 números para o BINGO!
Cartela 2: Faltam 5 números para o BINGO!
Cartela 3: Faltam 3 números para o BINGO!
Cartela 4: Faltam 7 números para o BINGO!
Cartela 5: Faltam 8 números para o BINGO!
Cartela 6: Faltam 6 números para o BINGO!
Cartela 7: Faltam 8 números para o BINGO!
Cartela 8: Faltam 8 números para o BINGO!
Cartela 9: Faltam 6 números para o BINGO!
Cartela 10: Faltam 4 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 7 números para o BINGO!
Cartela 13: Faltam 4 números para o BINGO!
Cartela 14: Faltam 6 números para o BINGO!
Cartela 15: Faltam 5 números para o BINGO!
Cartela 16: Faltam 8 números para o BINGO!
Cartela 17: Faltam 5 números para o BINGO!
Cartela 18: Faltam 8 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 55: Número sorteado: N-34
Cartela 1: Faltam 4 números para o BINGO!
Cartela 2: Faltam 4 números para o BINGO!
Cartela 3: Faltam 3 números para o BINGO!
Cartela 4: Faltam 7 números para o BINGO!
Cartela 5: Faltam 8 números para o BINGO!
Cartela 6: Faltam 6 números para o BINGO!
Cartela 7: Faltam 7 números para o BINGO!
Cartela 8: Faltam 7 números para o BINGO!
Cartela 9: Faltam 6 números para o BINGO!
Cartela 10: Faltam 4 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 6 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 5 números para o BINGO!
Cartela 15: Faltam 5 números para o BINGO!
Cartela 16: Faltam 7 números para o BINGO!
Cartela 17: Faltam 5 números para o BINGO!
Cartela 18: Faltam 8 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 56: Número sorteado: N-33
Cartela 1: Faltam 4 números para o BINGO!
Cartela 2: Faltam 4 números para o BINGO!
Cartela 3: Faltam 3 números para o BINGO!
Cartela 4: Faltam 7 números para o BINGO!
Cartela 5: Faltam 8 números para o BINGO!
Cartela 6: Faltam 6 números para o BINGO!
Cartela 7: Faltam 7 números para o BINGO!
Cartela 8: Faltam 7 números para o BINGO!
Cartela 9: Faltam 6 números para o BINGO!
Cartela 10: Faltam 4 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 6 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 5 números para o BINGO!
Cartela 15: Faltam 5 números para o BINGO!
Cartela 16: Faltam 7 números para o BINGO!
Cartela 17: Faltam 5 números para o BINGO!
Cartela 18: Faltam 7 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 57: Número sorteado: O-74
Cartela 1: Faltam 4 números para o BINGO!
Cartela 2: Faltam 4 números para o BINGO!
Cartela 3: Faltam 3 números para o BINGO!
Cartela 4: Faltam 7 números para o BINGO!
Cartela 5: Faltam 8 números para o BINGO!
Cartela 6: Faltam 6 números para o BINGO!
Cartela 7: Faltam 7 números para o BINGO!
Cartela 8: Faltam 7 números para o BINGO!
Cartela 9: Faltam 6 números para o BINGO!
Cartela 10: Faltam 4 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 6 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 5 números para o BINGO!
Cartela 15: Faltam 5 números para o BINGO!
Cartela 16: Faltam 7 números para o BINGO!
Cartela 17: Faltam 5 números para o BINGO!
Cartela 18: Faltam 6 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 6 números para o BINGO!


Rodada 58: Número sorteado: I-26
Cartela 1: Faltam 4 números para o BINGO!
Cartela 2: Faltam 3 números para o BINGO!
Cartela 3: Faltam 3 números para o BINGO!
Cartela 4: Faltam 7 números para o BINGO!
Cartela 5: Faltam 8 números para o BINGO!
Cartela 6: Faltam 5 números para o BINGO!
Cartela 7: Faltam 7 números para o BINGO!
Cartela 8: Faltam 6 números para o BINGO!
Cartela 9: Faltam 6 números para o BINGO!
Cartela 10: Faltam 4 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 5 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 6 números para o BINGO!
Cartela 17: Faltam 4 números para o BINGO!
Cartela 18: Faltam 6 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 5 números para o BINGO!


Rodada 59: Número sorteado: O-72
Cartela 1: Faltam 4 números para o BINGO!
Cartela 2: Faltam 3 números para o BINGO!
Cartela 3: Faltam 3 números para o BINGO!
Cartela 4: Faltam 7 números para o BINGO!
Cartela 5: Faltam 8 números para o BINGO!
Cartela 6: Faltam 5 números para o BINGO!
Cartela 7: Faltam 7 números para o BINGO!
Cartela 8: Faltam 6 números para o BINGO!
Cartela 9: Faltam 6 números para o BINGO!
Cartela 10: Faltam 4 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 5 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 6 números para o BINGO!
Cartela 17: Faltam 4 números para o BINGO!
Cartela 18: Faltam 5 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 5 números para o BINGO!


Rodada 60: Número sorteado: O-68
Cartela 1: Faltam 3 números para o BINGO!
Cartela 2: Faltam 3 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 6 números para o BINGO!
Cartela 5: Faltam 8 números para o BINGO!
Cartela 6: Faltam 4 números para o BINGO!
Cartela 7: Faltam 6 números para o BINGO!
Cartela 8: Faltam 6 números para o BINGO!
Cartela 9: Faltam 5 números para o BINGO!
Cartela 10: Faltam 3 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 4 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 6 números para o BINGO!
Cartela 17: Faltam 4 números para o BINGO!
Cartela 18: Faltam 5 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 5 números para o BINGO!


Rodada 61: Número sorteado: G-49
Cartela 1: Faltam 3 números para o BINGO!
Cartela 2: Faltam 3 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 5 números para o BINGO!
Cartela 5: Faltam 7 números para o BINGO!
Cartela 6: Faltam 3 números para o BINGO!
Cartela 7: Faltam 5 números para o BINGO!
Cartela 8: Faltam 6 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 3 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 4 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 5 números para o BINGO!
Cartela 17: Faltam 4 números para o BINGO!
Cartela 18: Faltam 5 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 5 números para o BINGO!


Rodada 62: Número sorteado: O-70
Cartela 1: Faltam 3 números para o BINGO!
Cartela 2: Faltam 3 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 5 números para o BINGO!
Cartela 5: Faltam 6 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 5 números para o BINGO!
Cartela 8: Faltam 6 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 2 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 4 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 5 números para o BINGO!
Cartela 17: Faltam 3 números para o BINGO!
Cartela 18: Faltam 5 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 5 números para o BINGO!


Rodada 63: Número sorteado: I-22
Cartela 1: Faltam 3 números para o BINGO!
Cartela 2: Faltam 3 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 5 números para o BINGO!
Cartela 5: Faltam 6 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 5 números para o BINGO!
Cartela 8: Faltam 6 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 2 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 4 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 5 números para o BINGO!
Cartela 17: Faltam 3 números para o BINGO!
Cartela 18: Faltam 4 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 5 números para o BINGO!


Rodada 64: Número sorteado: B-10
Cartela 1: Faltam 3 números para o BINGO!
Cartela 2: Faltam 3 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 5 números para o BINGO!
Cartela 5: Faltam 6 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 5 números para o BINGO!
Cartela 8: Faltam 6 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 2 números para o BINGO!
Cartela 11: Faltam 4 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 3 números para o BINGO!
Cartela 14: Faltam 4 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 5 números para o BINGO!
Cartela 17: Faltam 3 números para o BINGO!
Cartela 18: Faltam 3 números para o BINGO!
Cartela 19: Faltam 5 números para o BINGO!
Cartela 20: Faltam 5 números para o BINGO!


Rodada 65: Número sorteado: B-14
Cartela 1: Faltam 2 números para o BINGO!
Cartela 2: Faltam 2 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 4 números para o BINGO!
Cartela 5: Faltam 5 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 4 números para o BINGO!
Cartela 8: Faltam 5 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 1 números para o BINGO!
Cartela 11: Faltam 3 números para o BINGO!
Cartela 12: Faltam 5 números para o BINGO!
Cartela 13: Faltam 2 números para o BINGO!
Cartela 14: Faltam 3 números para o BINGO!
Cartela 15: Faltam 4 números para o BINGO!
Cartela 16: Faltam 4 números para o BINGO!
Cartela 17: Faltam 2 números para o BINGO!
Cartela 18: Faltam 3 números para o BINGO!
Cartela 19: Faltam 4 números para o BINGO!
Cartela 20: Faltam 4 números para o BINGO!


Rodada 66: Número sorteado: I-16
Cartela 1: Faltam 2 números para o BINGO!
Cartela 2: Faltam 2 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 3 números para o BINGO!
Cartela 5: Faltam 4 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 4 números para o BINGO!
Cartela 8: Faltam 5 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 1 números para o BINGO!
Cartela 11: Faltam 3 números para o BINGO!
Cartela 12: Faltam 4 números para o BINGO!
Cartela 13: Faltam 2 números para o BINGO!
Cartela 14: Faltam 2 números para o BINGO!
Cartela 15: Faltam 3 números para o BINGO!
Cartela 16: Faltam 3 números para o BINGO!
Cartela 17: Faltam 2 números para o BINGO!
Cartela 18: Faltam 3 números para o BINGO!
Cartela 19: Faltam 3 números para o BINGO!
Cartela 20: Faltam 4 números para o BINGO!


Rodada 67: Número sorteado: N-42
Cartela 1: Faltam 2 números para o BINGO!
Cartela 2: Faltam 2 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 3 números para o BINGO!
Cartela 5: Faltam 4 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 4 números para o BINGO!
Cartela 8: Faltam 5 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 1 números para o BINGO!
Cartela 11: Faltam 3 números para o BINGO!
Cartela 12: Faltam 4 números para o BINGO!
Cartela 13: Faltam 2 números para o BINGO!
Cartela 14: Faltam 2 números para o BINGO!
Cartela 15: Faltam 3 números para o BINGO!
Cartela 16: Faltam 3 números para o BINGO!
Cartela 17: Faltam 2 números para o BINGO!
Cartela 18: Faltam 2 números para o BINGO!
Cartela 19: Faltam 3 números para o BINGO!
Cartela 20: Faltam 4 números para o BINGO!


Rodada 68: Número sorteado: I-25
Cartela 1: Faltam 2 números para o BINGO!
Cartela 2: Faltam 2 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 3 números para o BINGO!
Cartela 5: Faltam 4 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 4 números para o BINGO!
Cartela 8: Faltam 5 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 1 números para o BINGO!
Cartela 11: Faltam 3 números para o BINGO!
Cartela 12: Faltam 4 números para o BINGO!
Cartela 13: Faltam 2 números para o BINGO!
Cartela 14: Faltam 2 números para o BINGO!
Cartela 15: Faltam 3 números para o BINGO!
Cartela 16: Faltam 3 números para o BINGO!
Cartela 17: Faltam 2 números para o BINGO!
Cartela 18: Faltam 1 números para o BINGO!
Cartela 19: Faltam 3 números para o BINGO!
Cartela 20: Faltam 4 números para o BINGO!


Rodada 69: Número sorteado: O-63
Cartela 1: Faltam 2 números para o BINGO!
Cartela 2: Faltam 2 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 2 números para o BINGO!
Cartela 5: Faltam 4 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 3 números para o BINGO!
Cartela 8: Faltam 4 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 1 números para o BINGO!
Cartela 11: Faltam 3 números para o BINGO!
Cartela 12: Faltam 3 números para o BINGO!
Cartela 13: Faltam 2 números para o BINGO!
Cartela 14: Faltam 2 números para o BINGO!
Cartela 15: Faltam 3 números para o BINGO!
Cartela 16: Faltam 3 números para o BINGO!
Cartela 17: Faltam 2 números para o BINGO!
Cartela 18: Faltam 1 números para o BINGO!
Cartela 19: Faltam 3 números para o BINGO!
Cartela 20: Faltam 3 números para o BINGO!


Rodada 70: Número sorteado: G-59
Cartela 1: Faltam 2 números para o BINGO!
Cartela 2: Faltam 2 números para o BINGO!
Cartela 3: Faltam 2 números para o BINGO!
Cartela 4: Faltam 2 números para o BINGO!
Cartela 5: Faltam 4 números para o BINGO!
Cartela 6: Faltam 2 números para o BINGO!
Cartela 7: Faltam 3 números para o BINGO!
Cartela 8: Faltam 4 números para o BINGO!
Cartela 9: Faltam 4 números para o BINGO!
Cartela 10: Faltam 1 números para o BINGO!
Cartela 11: Faltam 3 números para o BINGO!
Cartela 12: Faltam 3 números para o BINGO!
Cartela 13: Faltam 2 números para o BINGO!
Cartela 14: Faltam 2 números para o BINGO!
Cartela 15: Faltam 3 números para o BINGO!
Cartela 16: Faltam 3 números para o BINGO!
Cartela 17: Faltam 2 números para o BINGO!
Cartela 18: Faltam 0 números para o BINGO!
BINGO! Cartela 18 (SUA ESCOLHA) venceu na Rodada 70!
Cartela 19: Faltam 3 números para o BINGO!
Cartela 20: Faltam 3 números para o BINGO!

FIM DO JOGO!
BUILD SUCCESSFUL (total time: 45 seconds)

------------------------------------------------------------------------
BINGO! Cartela 18 (SUA ESCOLHA) venceu na Rodada 70!
------------------------------------------------------------------------
