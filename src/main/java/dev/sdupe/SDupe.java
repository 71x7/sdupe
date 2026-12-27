package dev.sdupe;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

public class SDupe implements ModInitializer {
    /** Solo un jugador real: servidor integrado y sin "Abrir en LAN". */
    public static boolean allowed(MinecraftServer s) {
        return s != null && s.isSingleplayer() && !s.isPublished();
    }

    @Override
    public void onInitialize() {
        // Se dispara antes de que el servidor guarde jugadores y chunks.
        ServerLifecycleEvents.SERVER_STOPPING.register(QuitDupe::onStopping);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> QuitDupe.clear());
    }
}
