package net.minecraft.entity.decoration;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.FenceBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class LeadKnotEntity extends DecorationEntity {
    public LeadKnotEntity(World world) {
        super(world);
    }

    public LeadKnotEntity(World world, BlockPos blockPos) {
        super(world, blockPos);
        this.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
        float f = 0.125F;
        float g = 0.1875F;
        float h = 0.25F;
        this.setShape(new Box(this.x - 0.1875, this.y - 0.25 + 0.125, this.z - 0.1875, this.x + 0.1875, this.y + 0.25 + 0.125, this.z + 0.1875));
    }

    @Override
    public void setPosition(double d, double e, double f) {
        super.setPosition(MathHelper.floor(d) + 0.5, MathHelper.floor(e) + 0.5, MathHelper.floor(f) + 0.5);
    }

    @Override
    protected void updateShape() {
        this.x = this.pos.getX() + 0.5;
        this.y = this.pos.getY() + 0.5;
        this.z = this.pos.getZ() + 0.5;
    }

    @Override
    public void setDirection(Direction direction) {
    }

    @Override
    public int getWidth() {
        return 9;
    }

    @Override
    public int getHeight() {
        return 9;
    }

    @Override
    public float getEyeHeight() {
        return -0.0625F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        return d < 1024.0;
    }

    @Override
    public void onAttack(@Nullable Entity entity) {
        this.playSound(SoundEvents.ENTITY_LEASHKNOT_BREAK, 1.0F, 1.0F);
    }

    @Override
    public boolean writeNbtIfNotMount(NbtCompound nbtCompound) {
        return false;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (this.world.isClient) {
            return true;
        }

        boolean bl = false;
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.LEAD) {
            double d = 7.0;

            for (MobEntity mobEntity : this.world
                .getEntitiesOfType(MobEntity.class, new Box(this.x - 7.0, this.y - 7.0, this.z - 7.0, this.x + 7.0, this.y + 7.0, this.z + 7.0))) {
                if (mobEntity.isLeashed() && mobEntity.getLeashHolder() == playerEntity) {
                    mobEntity.attachLeash(this, true);
                    bl = true;
                }
            }
        }

        if (!bl) {
            this.remove();
            if (playerEntity.abilities.creativeMode) {
                double e = 7.0;

                for (MobEntity mobEntity2 : this.world
                    .getEntitiesOfType(MobEntity.class, new Box(this.x - 7.0, this.y - 7.0, this.z - 7.0, this.x + 7.0, this.y + 7.0, this.z + 7.0))) {
                    if (mobEntity2.isLeashed() && mobEntity2.getLeashHolder() == this) {
                        mobEntity2.detachLeash(true, false);
                    }
                }
            }
        }

        return true;
    }

    @Override
    public boolean canSurvive() {
        return this.world.getBlockState(this.pos).getBlock() instanceof FenceBlock;
    }

    public static LeadKnotEntity attatch(World world, BlockPos blockPos) {
        LeadKnotEntity leadKnotEntity = new LeadKnotEntity(world, blockPos);
        leadKnotEntity.teleporting = true;
        world.addEntity(leadKnotEntity);
        leadKnotEntity.playPlacementSound();
        return leadKnotEntity;
    }

    @Nullable
    public static LeadKnotEntity getOrCreate(World world, BlockPos blockPos) {
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();

        for (LeadKnotEntity leadKnotEntity : world.getEntitiesOfType(LeadKnotEntity.class, new Box(i - 1.0, j - 1.0, k - 1.0, i + 1.0, j + 1.0, k + 1.0))) {
            if (leadKnotEntity.getBlockPos().equals(blockPos)) {
                return leadKnotEntity;
            }
        }

        return null;
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.ENTITY_LEASHKNOT_PLACE, 1.0F, 1.0F);
    }
}

