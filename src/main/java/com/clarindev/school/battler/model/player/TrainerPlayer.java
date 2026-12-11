package com.clarindev.school.battler.model.player;

import com.clarindev.school.battler.model.Pokemon;
import com.clarindev.school.battler.model.Trainer;
import com.clarindev.school.battler.model.action.BattleAction;

import java.util.List;

import static com.clarindev.school.battler.service.Pause.pause;
import static com.clarindev.school.battler.ui.TerminalPrinter.println;
import static com.clarindev.school.battler.ui.TerminalReader.readInt;
import static com.clarindev.school.battler.ui.TerminalReader.readWhitespaceRemovedString;

/**
 * Represents a Trainer that is involved in a battle.
 */
public non-sealed class TrainerPlayer extends Player {
    private final Trainer trainer;

    /**
     * @param trainer the trainer that handles the Pokémon
     * @param pokemon the Pokémon handled by the treiner
     */
    public TrainerPlayer(Trainer trainer, Pokemon pokemon) {
        super(pokemon);
        this.trainer = trainer;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    @Override
    public String getName() {
        return trainer.name();
    }

    @Override
    public boolean selectAndPerformAction(List<BattleAction> actions, Player opponent) {
        int selected = readInt(getName() + MAKE_YOUR_CHOICE + PROMPT, 1, actions.size()) - 1;
        println();
        pause();
        BattleAction action = actions.get(selected);
        action.performAction(this, opponent);
        return action.consumesTurn();
    }

    @Override
    public String enterDigits(String digits) {
        return readWhitespaceRemovedString("");
    }
}
