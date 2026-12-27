package dev.sdupe.mixin;

import dev.sdupe.SDupe;
import dev.sdupe.Suppression;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateMixin {
    @Inject(method = "handleNeighborChanged", at = @At("HEAD"))
    private void sdupe$suppress(Level level, BlockPos pos, Block block, BlockPos from,
                                boolean moving, CallbackInfo ci) {
        if (Suppression.armed()
                && ((BlockBehaviour.BlockStateBase) (Object) this).is(Blocks.LODESTONE)
                && SDupe.allowed(level.getServer())
                && level.hasNeighborSignal(pos)) {
            throw new Suppression.Signal();
        }
    }
}
