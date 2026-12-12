package me.truec0der.trueportals.portal;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.instruction.InstructionContext;
import me.truec0der.trueportals.instruction.InstructionExecutor;
import me.truec0der.trueportals.portal.preset.PortalPreset;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public final class PortalTicker {
    private final Plugin plugin;
    private final InstructionExecutor executor;
    private final Map<String, Timer> timers = new HashMap<>();

    public void reload(List<PortalPreset> presets) {
        timers.values().forEach(Timer::cancel);
        timers.clear();
        presets.forEach(this::update);
    }

    public void update(PortalPreset preset) {
        var chain = preset.instructions(PortalTrigger.TICK, false, false);
        Timer timer = timers.get(preset.id());
        int interval = preset.tickInterval();
        boolean disabled = interval == 0 || chain.isEmpty();
        if (timer != null && (disabled || timer.interval != interval)) {
            timer.cancel();
            timers.remove(preset.id());
            timer = null;
        }
        if (disabled) return;

        var context = new InstructionContext(null, preset, PortalTrigger.TICK, () -> {});
        Runnable actions = () -> executor.execute(chain, context, Runnable::run);
        if (timer != null) {
            timer.actions = actions;
            return;
        }

        timer = new Timer(interval, actions);
        timer.runTaskTimer(plugin, interval, interval);
        timers.put(preset.id(), timer);
    }

    @AllArgsConstructor
    private static final class Timer extends BukkitRunnable {
        private final int interval;
        private Runnable actions;

        @Override
        public void run() {
            actions.run();
        }
    }
}
