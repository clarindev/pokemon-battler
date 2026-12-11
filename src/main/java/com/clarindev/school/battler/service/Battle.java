package com.clarindev.school.battler.service;

import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.action.BattleAction;
import com.clarindev.school.battler.model.action.Potion;
import com.clarindev.school.battler.model.player.CpuPlayer;
import com.clarindev.school.battler.model.player.Player;
import com.clarindev.school.battler.model.player.TrainerPlayer;

import java.util.List;
import java.util.Random;

import static com.clarindev.school.battler.model.Pokemon.printMessageFromPokemon;
import static com.clarindev.school.battler.model.action.Potion.Size.LARGE;
import static com.clarindev.school.battler.model.action.Potion.Size.MEDIUM;
import static com.clarindev.school.battler.model.action.Potion.Size.SMALL;
import static com.clarindev.school.battler.service.Pause.Duration.EXTENDED;
import static com.clarindev.school.battler.service.Pause.Duration.LONG;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.Color.GREEN;
import static com.clarindev.school.battler.ui.TerminalPrinter.Color.YELLOW;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalPrinter.printlnStyled;
import static com.clarindev.school.battler.ui.TerminalUiHelper.printListNumbered;

public class Battle {
    private static final Random RANDOM = new Random();

    private final Player player1;
    private final Player player2;
    private final Pokemon player1Pokemon;
    private final Pokemon player2Pokemon;
    private Player currentPlayer;
    private Player otherPlayer;

    public Battle() {
        Pokemon[] pokemon = RandomCpuPokemonProvider.getRandomPokemon();
        player1 = new CpuPlayer("CPU_1", pokemon[0]);
        player2 = new CpuPlayer("CPU_2", pokemon[1]);
        player1Pokemon = player1.getPokemon();
        player2Pokemon = player2.getPokemon();
        currentPlayer = player1;
        otherPlayer = player2;
    }

    public Battle(TrainerPlayer player) {
        player1 = player;
        player2 = new CpuPlayer("CPU", RandomCpuPokemonProvider.getRandomPokemon()[0]);
        player1Pokemon = player1.getPokemon();
        player2Pokemon = player2.getPokemon();
        currentPlayer = player1;
        otherPlayer = player2;
    }

    public void battle() {
        init();
        println();
        pause();
        println(player1.getName() + " spelar med " + player1Pokemon.getName());
        println(player2.getName() + " spelar med " + player2Pokemon.getName());
        pause(EXTENDED);
        pause(EXTENDED);
        while (true) {
            println();
            pause();
            println(player1Pokemon.getName() + " (" + player1Pokemon.getType() + ") " +
                "har "+ player1Pokemon.getCurrentHp() + " HP");
            println(player2Pokemon.getName() + " (" + player2Pokemon.getType() + ") " +
                " har " + player2Pokemon.getCurrentHp() + " HP");
            println();
            pause();
            List<BattleAction> actions = currentPlayer.getPokemon().getBattleActions();
            printListNumbered(actions, BattleAction::description, 0);
            boolean turnConsumed = currentPlayer.selectAndPerformAction(actions, otherPlayer);
            if (!otherPlayer.getPokemon().hasFainted()) {
                if (turnConsumed){
                    swapPlayers();
                }
            } else {
                println();
                pause();
                printlnStyled(" *** Grattis " + currentPlayer.getName() + ", du vann! ***\n", YELLOW, true, false);
                printMessageFromPokemon(currentPlayer.getPokemon(), PokemonResponseCreator.getBattleWonResponse(), GREEN);
                printMessageFromPokemon(otherPlayer.getPokemon(), PokemonResponseCreator.getBattleLostResponse(), GREEN);
                if (player1 instanceof TrainerPlayer trainerPlayer) {
                    trainerPlayer.getTrainer().stats().battleFinished(player1Pokemon, (currentPlayer == player1));
                    trainerPlayer.getTrainer().saveTrainerStats();
                }
                break;
            }
        }
    }

    private void swapPlayers() {
        Player tempPlayer = currentPlayer;
        currentPlayer = otherPlayer;
        otherPlayer = tempPlayer;
    }

    private void init() {
        for (Pokemon pokemon : new Pokemon[]{player1.getPokemon(), player2.getPokemon()}) {
            pokemon.addOrReplaceBattleAction(new Potion(SMALL));
            pokemon.addOrReplaceBattleAction(new Potion(MEDIUM));
            pokemon.addOrReplaceBattleAction(new Potion(LARGE));
        }
        if (RANDOM.nextInt(2) == 0) {
            swapPlayers();
        }
        println();
        pause();
        println("  --- Strid ---\n");
        pause();
        println("OK, nu kör vi!");
        setPlayerToStart(7);
    }

    private void setPlayerToStart(final int digitAmount) {
        println("Snabbast får starta striden, var beredda...");
        pause(LONG, LONG);
        String digits = getDigitsAsString(digitAmount);
        long start = System.nanoTime();
        String firstAnswer = askPlayerToEnterDigits(currentPlayer, digits);
        long firstTime = System.nanoTime() - start;
        if (firstAnswer.equals(digits)) {
            pause(LONG, LONG);
            digits = getDigitsAsString(digitAmount);
            start = System.nanoTime();
            String secondAnswer = askPlayerToEnterDigits(otherPlayer, digits);
            long secondTime = System.nanoTime() - start;
            if (!secondAnswer.equals(digits)) {
                println("Fel svar");
            } else if (secondTime < firstTime) {
                swapPlayers();
            }
        }
        else {
            println("Fel svar");
            swapPlayers();
        }
        println(currentPlayer.getName() + " får starta");
    }

    private String askPlayerToEnterDigits(Player player, String digits) {
        println(player.getName() + " mata in dessa siffror: " + String.join(" ", digits.split("")));
        return player.enterDigits(digits);
    }

    private String getDigitsAsString(int amount) {
        String digits = "";
        for (int i = 0; i < amount; i++) {
            digits += String.valueOf(RANDOM.nextInt(0, 10));
        }
        return digits;
    }
}
