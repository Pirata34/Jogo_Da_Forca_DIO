package br.com.dio.hangman;

import br.com.dio.hangman.exception.GameIsFinishedExcpetion;
import br.com.dio.hangman.exception.LetterAlreadyInputtedException;
import br.com.dio.hangman.model.HangmanChar;
import br.com.dio.hangman.model.HangmanGame;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String... args) {
        // Usa uma palavra padrão se nenhum argumento for fornecido
        String word = args.length > 0 ? args[0] : "teste";
        List<HangmanChar> characters = Stream.of(word.toLowerCase().split(""))
                .map(s -> s.charAt(0))
                .map(HangmanChar::new)
                .toList();
        System.out.println("Caracteres: " + characters);
        var hangmanGame = new HangmanGame(characters);
        System.out.println("Bem vindo ao jogo da forca, tente adivinha  a palavra, boa sorte");
        System.out.println(hangmanGame);
        var option = -1;
        while (true) {
            System.out.println("Selecione uma das opções: ");
            System.out.println("1 - Informe uma letra: ");
            System.out.println("2 - Verificar status do jogo: ");
            System.out.println("3 Sair do jogo!");
            option = scanner.nextInt();
            switch (option){
                case 1:
                    inputCharacter(hangmanGame);
                case 2:
                    showGameStatus(hangmanGame);
                case 3:
                    System.out.println(0);
                default:
                    System.out.println("Opção invalida");
            }
        }
    }

    private static void showGameStatus(HangmanGame hangmanGame) {
        System.out.println(hangmanGame.getHangmanGameStatus());
        System.out.println(hangmanGame);
    }

    private static void inputCharacter(HangmanGame hangmanGame) {
        System.out.println("Informe uma Letra: ");
        var character = scanner.next().charAt(0);
        try {
            hangmanGame.inputCharacter(character);
        }catch (LetterAlreadyInputtedException exception){
            System.out.println(exception.getMessage());
        }catch (GameIsFinishedExcpetion excpetion){
            System.out.println(excpetion.getMessage());
            System.out.println(0);
        }
        System.out.println(hangmanGame);
    }
}