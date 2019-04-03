package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.BubbleColumnBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.sound.AmbientSoundHandler;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class C_1412058 implements AmbientSoundHandler {
    private final LocalClientPlayerEntity f_9566991;
    private boolean f_6913159;
    private boolean f_8733834 = true;

    public C_1412058(LocalClientPlayerEntity localClientPlayerEntity) {
        this.f_9566991 = localClientPlayerEntity;
    }

    @Override
    public void tick() {
        World world = this.f_9566991.world;
        BlockState blockState = world.containsBlock(this.f_9566991.getShape().grown(0.0, -0.4F, 0.0).contract(0.001), Blocks.BUBBLE_COLUMN);
        if (blockState != null) {
            if (!this.f_6913159 && !this.f_8733834 && blockState.getBlock() == Blocks.BUBBLE_COLUMN && !this.f_9566991.isSpectator()) {
                boolean bl = blockState.get(BubbleColumnBlock.DRAG);
                if (bl) {
                    this.f_9566991.playSound(SoundEvents.f_4091034, 1.0F, 1.0F);
                } else {
                    this.f_9566991.playSound(SoundEvents.f_4090901, 1.0F, 1.0F);
                }
            }

            this.f_6913159 = true;
        } else {
            this.f_6913159 = false;
        }

        this.f_8733834 = false;
    }
}

