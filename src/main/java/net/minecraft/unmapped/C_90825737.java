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
public class C_90825737 implements AmbientSoundHandler {
    private final LocalClientPlayerEntity f_03589951;
    private boolean f_32777484;
    private boolean f_45673882 = true;

    public C_90825737(LocalClientPlayerEntity localClientPlayerEntity) {
        this.f_03589951 = localClientPlayerEntity;
    }

    @Override
    public void tick() {
        World world = this.f_03589951.world;
        BlockState blockState = world.containsBlock(this.f_03589951.getShape().grown(0.0, -0.4F, 0.0).contract(0.001), Blocks.BUBBLE_COLUMN);
        if (blockState != null) {
            if (!this.f_32777484 && !this.f_45673882 && blockState.getBlock() == Blocks.BUBBLE_COLUMN && !this.f_03589951.isSpectator()) {
                boolean bl = blockState.get(BubbleColumnBlock.DRAG);
                if (bl) {
                    this.f_03589951.playSound(SoundEvents.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.0F, 1.0F);
                } else {
                    this.f_03589951.playSound(SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0F, 1.0F);
                }
            }

            this.f_32777484 = true;
        } else {
            this.f_32777484 = false;
        }

        this.f_45673882 = false;
    }
}

