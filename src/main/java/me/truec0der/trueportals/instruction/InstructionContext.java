package me.truec0der.trueportals.instruction;

import lombok.Getter;
import org.bukkit.entity.Player;

public class InstructionContext {
    @Getter
    private final Player player;
    private final Runnable cancelEvent;

    public InstructionContext(Player player, Runnable cancelEvent) {
        this.player = player;
        this.cancelEvent = cancelEvent;
    }

    void cancelOriginalEvent() {
        cancelEvent.run();
    }
}