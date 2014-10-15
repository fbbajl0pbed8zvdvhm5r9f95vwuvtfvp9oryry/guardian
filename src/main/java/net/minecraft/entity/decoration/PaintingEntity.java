package net.minecraft.entity.decoration;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PaintingEntity extends DecorationEntity {
    public PaintingEntity__Motive motive;

    public PaintingEntity(World var1) {
        super(var1);
    }

    public PaintingEntity(World var1, BlockPos var2, Direction var3) {
        super(var1, var2);
        ArrayList var4 = Lists.newArrayList();

        for (PaintingEntity__Motive var8 : PaintingEntity__Motive.values()) {
            this.motive = var8;
            this.setDirection(var3);
            if (this.canSurvive()) {
                var4.add(var8);
            }
        }

        if (!var4.isEmpty()) {
            this.motive = (PaintingEntity__Motive)var4.get(this.random.nextInt(var4.size()));
        }

        this.setDirection(var3);
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World var1, BlockPos var2, Direction var3, String var4) {
        this(var1, var2, var3);

        for (PaintingEntity__Motive var8 : PaintingEntity__Motive.values()) {
            if (var8.name.equals(var4)) {
                this.motive = var8;
                break;
            }
        }

        this.setDirection(var3);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putString("Motive", this.motive.name);
        super.writeCustomNbt(var1);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        String var2 = var1.getString("Motive");

        for (PaintingEntity__Motive var6 : PaintingEntity__Motive.values()) {
            if (var6.name.equals(var2)) {
                this.motive = var6;
            }
        }

        if (this.motive == null) {
            this.motive = PaintingEntity__Motive.KEBAB;
        }

        super.readCustomNbt(var1);
    }

    @Override
    public int getWidth() {
        return this.motive.width;
    }

    @Override
    public int getHeight() {
        return this.motive.height;
    }

    @Override
    public void onAttack(Entity var1) {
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
    public void setPositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        BlockPos var9 = new BlockPos(var1 - this.x, var3 - this.y, var5 - this.z);
        BlockPos var10 = this.pos.add(var9);
        this.setPosition(var10.getX(), var10.getY(), var10.getZ());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        BlockPos var11 = new BlockPos(var1 - this.x, var3 - this.y, var5 - this.z);
        BlockPos var12 = this.pos.add(var11);
        this.setPosition(var12.getX(), var12.getY(), var12.getZ());
    }
}

