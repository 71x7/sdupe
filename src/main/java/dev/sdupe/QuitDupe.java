package dev.sdupe;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class QuitDupe {
    /** 30 ticks = 1,5 s. Menor que los 40 ticks de recogida de un drop. */
    private static final int WINDOW = 30;
    private record Drop(ServerPlayer player, ItemEntity entity, ItemStack stack, int tick) {}
    private static final List<Drop> DROPS = new ArrayList<>();

    public static void record(ServerPlayer p, ItemEntity e) {
        if (!SDupe.allowed(p.server) || e == null) return;
        int now = p.server.getTickCount();
        DROPS.removeIf(d -> now - d.tick() > WINDOW);
        DROPS.add(new Drop(p, e, e.getItem().copy(), now));
    }

    static void onStopping(MinecraftServer server) {
        if (SDupe.allowed(server)) {
            int now = server.getTickCount();
            for (Drop d : DROPS) {
                if (now - d.tick() <= WINDOW && d.entity().isAlive()) {
                    d.player().getInventory().add(d.stack().copy());
                }
            }
        }
        clear();
    }

    static void clear() { DROPS.clear(); }
}
