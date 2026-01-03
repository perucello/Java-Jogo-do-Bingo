package java_jogobingo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Java_JogoBingo {

    public static void main(String[] args) {
        Java_JogoBingo jogo = new Java_JogoBingo();
        jogo.iniciarJogo();
    }

    private final List<Integer> numerosSorteados;
    private final List<Integer> todosNumeros;
    private boolean jogoAtivo;

    public Java_JogoBingo() {
        numerosSorteados = new ArrayList<>();
        todosNumeros = new ArrayList<>();
        jogoAtivo = true;

        // Preenche a lista com números de 1 a 75 (padrão americano)
        for (int i = 1; i <= 75; i++) {
            todosNumeros.add(i);
        }

        // Embaralha os números
        Collections.shuffle(todosNumeros);
    }

    public void iniciarJogo() {
        System.out.println("BEM-VINDO AO JOGO DE BINGO!");
        System.out.println("Pressione ENTER para sortear um número ou 'S' para sair.");

        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        while (jogoAtivo && !todosNumeros.isEmpty()) {
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("S")) {
                jogoAtivo = false;
                System.out.println("Jogo encerrado.");
                break;
            }

            // Sorteia um número
            int numeroSorteado = todosNumeros.remove(0);
            numerosSorteados.add(numeroSorteado);

            // Determina a letra (B-I-N-G-O)
            char letra;
            if (numeroSorteado <= 15) {
                letra = 'B';
            } else if (numeroSorteado <= 30) {
                letra = 'I';
            } else if (numeroSorteado <= 45) {
                letra = 'N';
            } else if (numeroSorteado <= 60) {
                letra = 'G';
            } else {
                letra = 'O';
            }

            System.out.println("Número sorteado: " + letra + "-" + numeroSorteado);
            System.out.println("Números sorteados até agora: " + numerosSorteados);

            // Verifica se alguém ganhou (implementação básica)
            if (numerosSorteados.size() >= 5) {
                System.out.println("Verificando cartelas...");
                // Aqui você implementaria a verificação das cartelas
            }
        }

        if (todosNumeros.isEmpty()) {
            System.out.println("Todos os números foram sorteados!");
        }

        scanner.close();
    }

}


------------------------------------------------------------------------
------------------------------------------------------------------------
------------------------------------------------------------------------
neste caso , vou sortear ate o fim , pois nao tem cartela vencedora
------------------------------------------------------------------------
------------------------------------------------------------------------
------------------------------------------------------------------------
------------------------------------------------------------------------
OUTPUT
run:
BEM-VINDO AO JOGO DE BINGO!
Pressione ENTER para sortear um número ou 'S' para sair.

Número sorteado: G-48
Números sorteados até agora: [48]

Número sorteado: N-33
Números sorteados até agora: [48, 33]

Número sorteado: O-66
Números sorteados até agora: [48, 33, 66]

Número sorteado: B-7
Números sorteados até agora: [48, 33, 66, 7]

Número sorteado: N-45
Números sorteados até agora: [48, 33, 66, 7, 45]
Verificando cartelas...

Número sorteado: O-73
Números sorteados até agora: [48, 33, 66, 7, 45, 73]
Verificando cartelas...

Número sorteado: O-75
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75]
Verificando cartelas...

Número sorteado: I-28
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28]
Verificando cartelas...

Número sorteado: B-3
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3]
Verificando cartelas...

Número sorteado: O-65
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65]
Verificando cartelas...

Número sorteado: O-74
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74]
Verificando cartelas...

Número sorteado: O-61
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61]
Verificando cartelas...

Número sorteado: I-21
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21]
Verificando cartelas...

Número sorteado: I-29
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29]
Verificando cartelas...

Número sorteado: B-11
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11]
Verificando cartelas...

Número sorteado: O-69
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69]
Verificando cartelas...

Número sorteado: B-1
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1]
Verificando cartelas...

Número sorteado: N-31
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31]
Verificando cartelas...

Número sorteado: B-4
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4]
Verificando cartelas...

Número sorteado: N-38
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38]
Verificando cartelas...

Número sorteado: I-19
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19]
Verificando cartelas...

Número sorteado: O-67
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67]
Verificando cartelas...

Número sorteado: O-71
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71]
Verificando cartelas...

Número sorteado: G-52
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52]
Verificando cartelas...

Número sorteado: N-42
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42]
Verificando cartelas...

Número sorteado: N-37
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37]
Verificando cartelas...

Número sorteado: I-25
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25]
Verificando cartelas...

Número sorteado: B-12
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12]
Verificando cartelas...

Número sorteado: G-56
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56]
Verificando cartelas...

Número sorteado: I-26
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26]
Verificando cartelas...

Número sorteado: N-39
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39]
Verificando cartelas...

Número sorteado: I-27
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27]
Verificando cartelas...

Número sorteado: N-40
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40]
Verificando cartelas...

Número sorteado: G-60
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60]
Verificando cartelas...

Número sorteado: O-62
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62]
Verificando cartelas...

Número sorteado: O-63
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63]
Verificando cartelas...

Número sorteado: N-35
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35]
Verificando cartelas...

Número sorteado: O-70
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70]
Verificando cartelas...

Número sorteado: G-51
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51]
Verificando cartelas...

Número sorteado: N-43
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43]
Verificando cartelas...

Número sorteado: B-8
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8]
Verificando cartelas...

Número sorteado: I-24
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24]
Verificando cartelas...

Número sorteado: I-20
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20]
Verificando cartelas...

Número sorteado: O-72
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72]
Verificando cartelas...

Número sorteado: N-32
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32]
Verificando cartelas...

Número sorteado: G-57
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57]
Verificando cartelas...

Número sorteado: N-36
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36]
Verificando cartelas...

Número sorteado: G-53
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53]
Verificando cartelas...

Número sorteado: O-64
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64]
Verificando cartelas...

Número sorteado: G-54
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54]
Verificando cartelas...

Número sorteado: N-34
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34]
Verificando cartelas...

Número sorteado: G-50
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50]
Verificando cartelas...

Número sorteado: N-44
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44]
Verificando cartelas...

Número sorteado: B-13
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13]
Verificando cartelas...

Número sorteado: I-30
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30]
Verificando cartelas...

Número sorteado: G-47
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47]
Verificando cartelas...

Número sorteado: I-17
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17]
Verificando cartelas...

Número sorteado: I-16
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16]
Verificando cartelas...

Número sorteado: B-14
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14]
Verificando cartelas...

Número sorteado: N-41
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41]
Verificando cartelas...

Número sorteado: I-23
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23]
Verificando cartelas...

Número sorteado: I-22
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22]
Verificando cartelas...

Número sorteado: G-55
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55]
Verificando cartelas...

Número sorteado: G-59
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59]
Verificando cartelas...

Número sorteado: G-46
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46]
Verificando cartelas...

Número sorteado: B-9
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9]
Verificando cartelas...

Número sorteado: B-15
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15]
Verificando cartelas...

Número sorteado: B-6
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6]
Verificando cartelas...

Número sorteado: B-10
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6, 10]
Verificando cartelas...

Número sorteado: G-49
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6, 10, 49]
Verificando cartelas...

Número sorteado: G-58
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6, 10, 49, 58]
Verificando cartelas...

Número sorteado: B-5
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6, 10, 49, 58, 5]
Verificando cartelas...

Número sorteado: B-2
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6, 10, 49, 58, 5, 2]
Verificando cartelas...

Número sorteado: O-68
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6, 10, 49, 58, 5, 2, 68]
Verificando cartelas...

Número sorteado: I-18
Números sorteados até agora: [48, 33, 66, 7, 45, 73, 75, 28, 3, 65, 74, 61, 21, 29, 11, 69, 1, 31, 4, 38, 19, 67, 71, 52, 42, 37, 25, 12, 56, 26, 39, 27, 40, 60, 62, 63, 35, 70, 51, 43, 8, 24, 20, 72, 32, 57, 36, 53, 64, 54, 34, 50, 44, 13, 30, 47, 17, 16, 14, 41, 23, 22, 55, 59, 46, 9, 15, 6, 10, 49, 58, 5, 2, 68, 18]
Verificando cartelas...
Todos os números foram sorteados!
BUILD SUCCESSFUL (total time: 10 seconds)

