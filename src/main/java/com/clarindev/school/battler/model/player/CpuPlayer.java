package com.clarindev.school.battler.model.player;

import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.action.BattleAction;
import com.clarindev.school.battler.ui.TerminalReader;

import java.util.List;
import java.util.Random;

import static com.clarindev.school.battler.service.Pause.Duration.BRIEF;
import static com.clarindev.school.battler.service.Pause.Duration.EXTENDED;
import static com.clarindev.school.battler.service.Pause.Duration.MEDIUM;
import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.print;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;

/**
 * Represents a "CPU player".
 */
public non-sealed class CpuPlayer extends Player {
    private final String name;

    public CpuPlayer(String name, Pokemon pokemon) {
        super(pokemon);
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean selectAndPerformAction(List<BattleAction> actions, Player opponent) {
        print(name + MAKE_YOUR_CHOICE + PROMPT);
        pause(EXTENDED, EXTENDED);
        int selected = new Random().nextInt(actions.size());  //TODO: improve
        println(selected + 1);
        println();
        pause();
        BattleAction action = actions.get(selected);
        action.performAction(this, opponent);
        return action.consumesTurn();
    }

    @Override
    public String enterDigits(String digits) {
        print(TerminalReader.getPrompt());
        for (int i = 0; i < digits.length(); i++) {
            pause(BRIEF, MEDIUM);
            print(digits.charAt(i));
        }
        println();
        return digits;
    }
}
