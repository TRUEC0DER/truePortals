package me.truec0der.trueportals.portal;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.instruction.InstructionChain;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.logging.Level;

@RequiredArgsConstructor
public final class PortalScheduler {
    private final Plugin plugin;
    private final Map<String, Timer> timers = new HashMap<>();
    private final Map<String, Set<Pending>> pending = new HashMap<>();
    private final Map<UUID, String> executing = new HashMap<>();

    public boolean isExecuting(Player player, PortalPreset preset) {
        return preset.id().equals(executing.get(player.getUniqueId()));
    }

    public void execute(InstructionChain chain, PortalContext context) {
        execute(chain, context, null);
    }

    private void execute(InstructionChain chain, PortalContext context, TickGroup group) {
        run(context, () -> chain.execute(context, (ticks, stage, next) -> {
            var task = new Pending(context, next, group);
            pending.computeIfAbsent(context.portal().id(), key -> new HashSet<>()).add(task);
            if (stage == null) task.runTaskLater(plugin, ticks);
            else task.await(stage);
            if (group != null) group.waiting = true;
        }));
    }

    private void run(PortalContext context, Runnable actions) {
        Player player = context.getPlayer();
        if (player == null || context.portal().type() != PortalType.REGION) {
            actions.run();
            return;
        }
        UUID id = player.getUniqueId();
        executing.put(id, context.portal().id());
        try {
            actions.run();
        } finally {
            executing.remove(id);
        }
    }

    @RequiredArgsConstructor
    private final class Pending extends BukkitRunnable {
        private final PortalContext context;
        private final Runnable next;
        private final TickGroup group;
        private CompletableFuture<Throwable> signal;
        private Throwable failure;

        void await(CompletionStage<?> stage) {
            var ready = new CompletableFuture<Throwable>();
            signal = ready;
            ready.thenAccept(error -> {
                if (!plugin.isEnabled()) return;
                failure = error;
                runTask(plugin);
            });
            stage.whenComplete((ignored, error) -> ready.complete(error));
        }

        void discard() {
            if (signal == null) cancel();
            else signal.cancel(false);
        }

        @Override
        public void run() {
            String id = context.portal().id();
            var tasks = pending.get(id);
            if (tasks == null || !tasks.remove(this)) return;
            if (tasks.isEmpty()) pending.remove(id);
            if (group != null) {
                group.waiting = false;
                group.resumedAt = Bukkit.getCurrentTick();
            }
            if (failure != null) {
                plugin.getLogger().log(Level.WARNING, "Stopping instruction chain for " + id, failure);
                return;
            }
            var entity = context.entity();
            if (entity instanceof Player player && !player.isOnline()) return;
            if (entity != null && !entity.isValid()) return;
            PortalScheduler.this.run(context, next);
        }
    }

    private void cancelPending(String id) {
        var tasks = pending.remove(id);
        if (tasks != null) tasks.forEach(Pending::discard);
    }

    public void clear() {
        pending.values().forEach(tasks -> tasks.forEach(Pending::discard));
        pending.clear();
        timers.values().forEach(Timer::cancel);
        timers.clear();
    }

    public void reload(List<PortalPreset> presets) {
        clear();
        presets.forEach(this::update);
    }

    public void remove(String id) {
        cancelPending(id);
        Timer timer = timers.remove(id);
        if (timer != null) timer.cancel();
    }

    public void update(PortalPreset preset) {
        cancelPending(preset.id());
        var context = new PortalContext(null, preset, PortalTrigger.TICK);
        var groups = PortalAccess.groups(context)
                .map(group -> InstructionChain.prepare(PortalAccess.instructions(context, group).toList()))
                .filter(chain -> !chain.instructions().isEmpty())
                .map(chain -> new TickGroup(context, chain))
                .toList();
        Timer timer = timers.get(preset.id());
        int interval = preset.tickInterval();
        boolean disabled = interval == 0 || groups.isEmpty();
        if (timer != null && (disabled || timer.interval != interval)) {
            remove(preset.id());
            timer = null;
        }
        if (disabled) return;

        if (timer != null) {
            timer.groups = groups;
            return;
        }

        timer = new Timer(interval, groups);
        timer.runTaskTimer(plugin, interval, interval);
        timers.put(preset.id(), timer);
    }

    @RequiredArgsConstructor
    private final class TickGroup {
        private final PortalContext context;
        private final InstructionChain chain;
        private boolean waiting;
        private int resumedAt = -1;

        void tick() {
            if (!waiting && resumedAt != Bukkit.getCurrentTick()) execute(chain, context, this);
        }
    }

    @AllArgsConstructor
    private static final class Timer extends BukkitRunnable {
        private final int interval;
        private List<TickGroup> groups;

        @Override
        public void run() {
            groups.forEach(TickGroup::tick);
        }
    }
}
