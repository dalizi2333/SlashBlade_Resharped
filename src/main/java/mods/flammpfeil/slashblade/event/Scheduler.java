package mods.flammpfeil.slashblade.event;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.world.entity.LivingEntity;

/** Per-entity input callbacks. These transient actions capture a press and must not survive a restart. */
public final class Scheduler {
    private final TreeMap<Long, Map<String, Callback>> pending = new TreeMap<>();

    @FunctionalInterface
    public interface Callback {
        void run(LivingEntity entity, Scheduler scheduler, long now);
    }

    public void onTick(LivingEntity entity) {
        long now = entity.level().getGameTime();
        while (!pending.isEmpty() && pending.firstKey() <= now) {
            var ready = pending.pollFirstEntry().getValue();
            for (var callback : ready.values()) callback.run(entity, this, now);
        }
    }

    public void schedule(String key, long time, Callback callback) {
        pending.computeIfAbsent(time, ignored -> new LinkedHashMap<>()).putIfAbsent(key, callback);
    }
}
