package net.minecraft.entity.decoration.painting;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PaintingEntity extends AbstractDecorationEntity {
    public Painting field_3380;

    public PaintingEntity(World var1) {
        super(var1);
    }

    public PaintingEntity(World var1, BlockPos var2, Direction var3) {
        super(var1, var2);
        ArrayList var4 = Lists.newArrayList();

        for (Painting var8 : Painting.values()) {
            this.field_3380 = var8;
            this.setDirection(var3);
            if (this.isPosValid()) {
                var4.add(var8);
            }
        }

        if (!var4.isEmpty()) {
            this.field_3380 = (Painting)var4.get(this.random.nextInt(var4.size()));
        }

        this.setDirection(var3);
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World var1, BlockPos var2, Direction var3, String var4) {
        this(var1, var2, var3);

        for (Painting var8 : Painting.values()) {
            if (var8.motive.equals(var4)) {
                this.field_3380 = var8;
                break;
            }
        }

        this.setDirection(var3);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putString("Motive", this.field_3380.motive);
        super.writeCustomDataToNbt(var1);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        String var2 = var1.getString("Motive");

        for (Painting var6 : Painting.values()) {
            if (var6.motive.equals(var2)) {
                this.field_3380 = var6;
            }
        }

        if (this.field_3380 == null) {
            this.field_3380 = Painting.KEBAB;
        }

        super.readCustomDataFromNbt(var1);
    }

    @Override
    public int getWidth() {
        return this.field_3380.offsetX;
    }

    @Override
    public int getHeight() {
        return this.field_3380.offsetY;
    }

    @Override
    public void onBreak(Entity var1) {
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            if (var1 instanceof PlayerEntity) {
                PlayerEntity var2 = (PlayerEntity)var1;
                if (var2.abilities.creativeMode) {
                    return;
                }
            }

            this.dropItem(new ItemStack(Items.PAINTING), 0.0F);
        }
    }

    @Override
    public void refreshPositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        BlockPos var9 = new BlockPos(var1 - this.x, var3 - this.y, var5 - this.z);
        BlockPos var10 = this.pos.add(var9);
        this.updatePosition(var10.getX(), var10.getY(), var10.getZ());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void updateTrackedPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        BlockPos var11 = new BlockPos(var1 - this.x, var3 - this.y, var5 - this.z);
        BlockPos var12 = this.pos.add(var11);
        this.updatePosition(var12.getX(), var12.getY(), var12.getZ());
    }
}

