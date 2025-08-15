package br.com.dio.hangman.model;

import br.com.dio.hangman.exception.GameIsFinishedExcpetion;
import br.com.dio.hangman.exception.LetterAlreadyInputtedException;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;

import static br.com.dio.hangman.model.HagmanGameStatus.*;

public class HangmanGame {

    private final static int HANGMAN_INITIAL_LINE_LENGTH_WITH_LINE_SEPARATOR = 10;

    private final int lineSize;
    private final int hangmanInitialSize;
    private final LinkedList<HangmanChar> hangmanPaths; // Alterado para LinkedList
    private final List<HangmanChar> characters;
    private final List<Character> failAttempts = new ArrayList<>();

    private String hangman;
    private HagmanGameStatus hangmanGameStatus;

    public HangmanGame(final List<HangmanChar> characters) {
        var whiteSpace = " ".repeat(characters.size());
        var charactersSpace = "-".repeat(characters.size());
        this.lineSize = HANGMAN_INITIAL_LINE_LENGTH_WITH_LINE_SEPARATOR + whiteSpace.length();
        this.hangmanGameStatus = PENDING;
        this.hangmanPaths = buildHangmanPathsPositions();
        buildHangmanDesign(whiteSpace, charactersSpace);
        this.characters = setCharacterSpacesPositionInGame(characters, whiteSpace.length());
        this.hangmanInitialSize = hangman.length();
    }

    public HagmanGameStatus getHangmanGameStatus() {
        return hangmanGameStatus;
    }

    public void inputCharacter(final char character) {
        if (this.hangmanGameStatus != PENDING) {
            var message = this.hangmanGameStatus == WIN ?
                    "Parabéns você ganhou" :
                    "Você Perdeu";
            throw new GameIsFinishedExcpetion(message);
        }

        var found = new LinkedList<>(this.characters.stream()
                .filter(c -> c.getCharacter() == character)
                .toList()); // Converte para LinkedList
        if(this.failAttempts.contains(character)){
            throw new LetterAlreadyInputtedException("A letra " + character + "já foi informada anteriomente");
        }

        if (found.isEmpty()) {
            failAttempts.add(character);
            if (failAttempts.size() >= 6) { // Corrigido: >= 6
                this.hangmanGameStatus = LOSE;
            }
            if (!hangmanPaths.isEmpty()) { // Verificação para evitar NoSuchElementException
                rebuildHangman(this.hangmanPaths.removeFirst());
                return;
            }
           if(found.getFirst().isVisible()){
              throw new LetterAlreadyInputtedException("A letra " + character + "já foi informada anteriomente");
           }
        }
        this.characters.forEach(c -> {
            if (!found.isEmpty() && c.getCharacter() == found.getFirst().getCharacter()) { // Verificação para evitar NoSuchElementException
                c.enableVisibility();
            }
        });
        if (this.characters.stream().noneMatch(HangmanChar::isInvisible)) {
            this.hangmanGameStatus = WIN;
        }
        rebuildHangman(found.toArray(HangmanChar[]::new));
    }

    @Override
    public String toString() {
        return this.hangman;
    }

    private LinkedList<HangmanChar> buildHangmanPathsPositions() { // Alterado para LinkedList
        final var HEAD_LINE = 3;
        final var BODY_LINE = 4;
        final var LEGS_LINE = 8;
        return new LinkedList<>(List.of(
                new HangmanChar('0', this.lineSize * HEAD_LINE + 6),
                new HangmanChar('|', this.lineSize * BODY_LINE + 6),
                new HangmanChar('/', this.lineSize * BODY_LINE + 5),
                new HangmanChar('\\', this.lineSize * BODY_LINE + 7),
                new HangmanChar('/', this.lineSize * LEGS_LINE + 5),
                new HangmanChar('\\', this.lineSize * LEGS_LINE + 7)));
    }

    private List<HangmanChar> setCharacterSpacesPositionInGame(final List<HangmanChar> characters, final int whiteSpaceAmount) {
        final var LINE_LETTER = 6;
        for (int i = 0; i < characters.size(); i++) {
            characters.get(i).setPosition(this.lineSize + LINE_LETTER + HANGMAN_INITIAL_LINE_LENGTH_WITH_LINE_SEPARATOR + i);
        }
        return characters;
    }

    private void rebuildHangman(final HangmanChar... hangmanChars) {
        var hangmanBuilder = new StringBuilder(this.hangman);
        Stream.of(hangmanChars).forEach(h -> hangmanBuilder.setCharAt(h.getPosition(), h.getCharacter()));
        var failMessage = this.failAttempts.isEmpty() ? "" : "tentativas" + this.failAttempts;
        this.hangman = hangmanBuilder.substring(0, hangmanInitialSize) + failMessage;
    }

    private void buildHangmanDesign(final String whiteSpaces, final String characterSpace) {
        this.hangman = "  -----  " + whiteSpaces + System.lineSeparator() +
                "  |  |  " + whiteSpaces + System.lineSeparator() +
                "  |  |  " + whiteSpaces + System.lineSeparator() +
                "  |     " + whiteSpaces + System.lineSeparator() +
                "  |     " + whiteSpaces + System.lineSeparator() +
                "  |     " + whiteSpaces + System.lineSeparator() +
                "  |     " + whiteSpaces + System.lineSeparator() +
                "  |     " + whiteSpaces + System.lineSeparator()+
                "========" + characterSpace + System.lineSeparator();
    }
}