package br.com.dio.hangman.exception;

public class GameIsFinishedExcpetion extends RuntimeException {
    public GameIsFinishedExcpetion(String message) {
        super(message);
    }
}
