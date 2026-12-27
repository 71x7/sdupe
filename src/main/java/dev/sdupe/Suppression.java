package dev.sdupe;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public final class Suppression {
    /** Señal sin stacktrace que corta la cadena de actualizaciones. */
    public static final class Signal extends RuntimeException {
        public Signal() { super("update suppressed", null, false, false); }
    }

    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    /** Solo se suprime dentro de una acción del jugador: así no crashea el tick. */
    public static boolean armed() { return DEPTH.get() > 0; }

    public static <T> T run(Supplier<T> action, Supplier<T> onSuppressed) {
        DEPTH.set(DEPTH.get() + 1);
        try {
            return action.get();
        } catch (RuntimeException e) {
            // Vanilla puede envolver la señal en una ReportedException.
            for (Throwable t = e; t != null; t = t.getCause()) {
                if (t instanceof Signal) return onSuppressed.get();
            }
            throw e;
        } finally {
            DEPTH.set(DEPTH.get() - 1);
        }
    }

    public static boolean breakBlock(ServerLevel level, BlockPos pos, Supplier<Boolean> vanilla) {
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);
        boolean shulker = state.getBlock() instanceof ShulkerBoxBlock && be != null;
        CompoundTag data = shulker ? be.saveWithoutMetadata(level.registryAccess()) : null;

        return run(vanilla, () -> {
            // El bloque ya salió del mundo, pero el resto del proceso se cortó.
            if (shulker && level.getBlockState(pos).isAir()) {
                Block.dropResources(state, level, pos, be);
                level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                BlockEntity restored = level.getBlockEntity(pos);
                if (restored != null) {
                    restored.loadWithComponents(data, level.registryAccess());
                    restored.setChanged();
                }
            }
            return true;
        });
    }
}
