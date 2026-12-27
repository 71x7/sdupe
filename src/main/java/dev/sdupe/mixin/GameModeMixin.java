package dev.sdupe.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.sdupe.Suppression;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerPlayerGameMode.class)
public abstract class GameModeMixin {
    @Shadow protected ServerLevel level;
    @Shadow @Final protected ServerPlayer player;

    @WrapMethod(method = "destroyBlock")
    private boolean sdupe$break(BlockPos pos, Operation<Boolean> original) {
        return Suppression.breakBlock(level, pos, () -> original.call(pos));
    }

    @WrapMethod(method = "useItemOn")
    private InteractionResult sdupe$use(ServerPlayer p, Level world, ItemStack stack,
            InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> original) {
        if (net.minecraft.world.level.block.Block.byItem(stack.getItem()) instanceof net.minecraft.world.level.block.ShulkerBoxBlock) return original.call(p, world, stack, hand, hit);
        return Suppression.run(() -> original.call(p, world, stack, hand, hit),
                () -> InteractionResult.SUCCESS);
    }
}
