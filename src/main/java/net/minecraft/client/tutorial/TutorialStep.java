package net.minecraft.client.tutorial;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Mouse;
import net.minecraft.client.entity.living.player.Input;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public interface TutorialStep {
    default void clear() {
    }

    default void tick() {
    }

    default void onPlayerInput(Input input) {
    }

    default void onMouseInput(Mouse mouse) {
    }

    default void onLookAt(ClientWorld clientWorld, HitResult hitResult) {
    }

    default void onMineBlock(ClientWorld clientWorld, BlockPos blockPos, BlockState blockState, float f) {
    }

    default void onOpenInventory() {
    }

    default void onPickUpItem(ItemStack itemStack) {
    }
}

