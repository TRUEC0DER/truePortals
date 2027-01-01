package me.truec0der.trueportals.instruction;

import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionBehaviour;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.portal.Portal;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import org.bukkit.entity.Entity;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletionStage;
import java.util.logging.Logger;

public record InstructionChain(List<Instruction> instructions, boolean cancelEvent) {
    private static final Logger LOGGER = Logger.getLogger("truePortals");
    public static final InstructionChain EMPTY = new InstructionChain(List.of(), false);

    public InstructionChain {
        instructions = List.copyOf(instructions);
    }

    public static InstructionChain prepare(List<Instruction> instructions) {
        if (instructions.isEmpty()) return EMPTY;

        boolean cancelEvent = false;
        for (int i = 0; i < instructions.size(); i++) {
            InstructionAction action = instructions.get(i).getAction();
            if (action.hasBehaviour(InstructionBehaviour.CANCEL_EVENT)) cancelEvent = true;
            if (action.hasBehaviour(InstructionBehaviour.STOP_CHAIN)) {
                return new InstructionChain(instructions.subList(0, i), cancelEvent);
            }
        }
        return new InstructionChain(instructions, cancelEvent);
    }

    @FunctionalInterface
    public interface Scheduler {
        void schedule(int ticks, CompletionStage<?> stage, Runnable next);
    }

    public void execute(InstructionContext context, Scheduler scheduler) {
        if (!instructions.isEmpty()) new Execution(context, scheduler).run();
    }

    private final class Execution implements InstructionContext, Runnable {
        private final InstructionContext context;
        private final Scheduler scheduler;
        private int index;
        private int ticks;
        private CompletionStage<?> stage;
        private boolean stopped;
        private Thread handlerThread;

        Execution(InstructionContext context, Scheduler scheduler) {
            this.context = context;
            this.scheduler = scheduler;
        }

        @Override
        public void run() {
            while (index < instructions.size()) {
                Instruction instruction = instructions.get(index++);
                InstructionAction action = instruction.getAction();
                handlerThread = Thread.currentThread();
                try {
                    action.getHandler().accept(instruction, this);
                } catch (Instruction.ResolutionException e) {
                    LOGGER.warning(portal().id() + "." + trigger().key()
                            + ": Skipping '" + action.getKey() + "': " + e.getMessage());
                } finally {
                    handlerThread = null;
                }
                if (stopped) return;
                if (ticks > 0 || stage != null) {
                    if (index == instructions.size() && trigger() != PortalTrigger.TICK) return;
                    scheduler.schedule(ticks, stage, this);
                    ticks = 0;
                    stage = null;
                    return;
                }
            }
        }

        private void checkControl() {
            if (Thread.currentThread() != handlerThread) throw new IllegalStateException("No running instruction");
            if (ticks > 0 || stage != null || stopped) throw new IllegalStateException("Chain already paused or stopped");
        }

        @Override
        public void delay(int ticks) {
            checkControl();
            if (ticks < 0) throw new IllegalArgumentException("delay ticks cannot be negative");
            this.ticks = ticks;
        }

        @Override
        public void await(CompletionStage<?> stage) {
            checkControl();
            this.stage = Objects.requireNonNull(stage);
        }

        @Override
        public void stop() {
            checkControl();
            stopped = true;
        }

        @Override
        public Entity entity() {
            return context.entity();
        }

        @Override
        public Portal portal() {
            return context.portal();
        }

        @Override
        public PortalTrigger trigger() {
            return context.trigger();
        }

        @Override
        public String resolvePlaceholders(String text) {
            return context.resolvePlaceholders(text);
        }
    }
}
