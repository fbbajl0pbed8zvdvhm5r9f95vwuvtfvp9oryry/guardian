package net.minecraft.world.level.block.entity;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class EnchantmentTableBlockEntity extends BlockEntity implements Nameable {
    public int time;
    public float flip;
    public float oFlip;
    public float flipT;
    public float flipA;
    public float open;
    public float oOpen;
    public float rot;
    public float oRot;
    public float tRot;
    private static final Random RANDOM = new Random();
    private Component name;

    public EnchantmentTableBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(BlockEntityType.ENCHANTING_TABLE, worldPosition, blockState);
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        if (this.hasCustomName()) {
            compound.putString("CustomName", Component.Serializer.toJson(this.name));
        }

        return compound;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("CustomName", 8)) {
            this.name = Component.Serializer.fromJson(tag.getString("CustomName"));
        }
    }

    public static void bookAnimationTick(Level level, BlockPos pos, BlockState state, EnchantmentTableBlockEntity blockEntity) {
        blockEntity.oOpen = blockEntity.open;
        blockEntity.oRot = blockEntity.rot;
        Player player = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3.0, false);
        if (player != null) {
            double d = player.getX() - (pos.getX() + 0.5);
            double e = player.getZ() - (pos.getZ() + 0.5);
            blockEntity.tRot = (float)Mth.atan2(e, d);
            blockEntity.open += 0.1F;
            if (blockEntity.open < 0.5F || RANDOM.nextInt(40) == 0) {
                float f = blockEntity.flipT;

                do {
                    blockEntity.flipT = blockEntity.flipT + (RANDOM.nextInt(4) - RANDOM.nextInt(4));
                } while (f == blockEntity.flipT);
            }
        } else {
            blockEntity.tRot += 0.02F;
            blockEntity.open -= 0.1F;
        }

        while (blockEntity.rot >= (float) Math.PI) {
            blockEntity.rot -= (float) (Math.PI * 2);
        }

        while (blockEntity.rot < (float) -Math.PI) {
            blockEntity.rot += (float) (Math.PI * 2);
        }

        while (blockEntity.tRot >= (float) Math.PI) {
            blockEntity.tRot -= (float) (Math.PI * 2);
        }

        while (blockEntity.tRot < (float) -Math.PI) {
            blockEntity.tRot += (float) (Math.PI * 2);
        }

        float g = blockEntity.tRot - blockEntity.rot;

        while (g >= (float) Math.PI) {
            g -= (float) (Math.PI * 2);
        }

        while (g < (float) -Math.PI) {
            g += (float) (Math.PI * 2);
        }

        blockEntity.rot += g * 0.4F;
        blockEntity.open = Mth.clamp(blockEntity.open, 0.0F, 1.0F);
        blockEntity.time++;
        blockEntity.oFlip = blockEntity.flip;
        float h = (blockEntity.flipT - blockEntity.flip) * 0.4F;
        float i = 0.2F;
        h = Mth.clamp(h, -0.2F, 0.2F);
        blockEntity.flipA = blockEntity.flipA + (h - blockEntity.flipA) * 0.9F;
        blockEntity.flip = blockEntity.flip + blockEntity.flipA;
    }

    @Override
    public Component getName() {
        return this.name != null ? this.name : new TranslatableComponent("container.enchant");
    }

    public void setCustomName(@Nullable Component name) {
        this.name = name;
    }

    @Nullable
    @Override
    public Component getCustomName() {
        return this.name;
    }
}

