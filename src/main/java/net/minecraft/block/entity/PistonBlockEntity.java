package net.minecraft.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Box;

public class PistonBlockEntity extends BlockEntity {
    private Block field_7501;
    private int field_575;
    private int field_576;
    private boolean extending;
    private boolean source;
    private float progress;
    private float lastProgress;
    private List affectedEntities = new ArrayList();

    public PistonBlockEntity() {
    }

    public PistonBlockEntity(Block var1, int var2, int var3, boolean var4, boolean var5) {
        this.field_7501 = var1;
        this.field_575 = var2;
        this.field_576 = var3;
        this.extending = var4;
        this.source = var5;
    }

    public Block method_569() {
        return this.field_7501;
    }

    @Override
    public int getDataValue() {
        return this.field_575;
    }

    public boolean isExtending() {
        return this.extending;
    }

    public int method_574() {
        return this.field_576;
    }

    @Environment(EnvType.CLIENT)
    public boolean isSource() {
        return this.source;
    }

    public float getAmountExtended(float var1) {
        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        return this.lastProgress + (this.progress - this.lastProgress) * var1;
    }

    private void pushEntities(float var1, float var2) {
        if (this.extending) {
            var1 = 1.0F - var1;
        } else {
            var1--;
        }

        Box var3 = Blocks.PISTON_EXTENSION.method_567(this.world, this.x, this.y, this.z, this.field_7501, var1, this.field_576);
        if (var3 != null) {
            List var4 = this.world.getEntitiesIn(null, var3);
            if (!var4.isEmpty()) {
                this.affectedEntities.addAll(var4);

                for (Entity var6 : this.affectedEntities) {
                    var6.move(
                        var2 * class_830.field_3062[this.field_576], var2 * class_830.field_3063[this.field_576], var2 * class_830.field_3064[this.field_576]
                    );
                }

                this.affectedEntities.clear();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float method_573(float var1) {
        return this.extending
            ? (this.getAmountExtended(var1) - 1.0F) * class_830.field_3062[this.field_576]
            : (1.0F - this.getAmountExtended(var1)) * class_830.field_3062[this.field_576];
    }

    @Environment(EnvType.CLIENT)
    public float method_575(float var1) {
        return this.extending
            ? (this.getAmountExtended(var1) - 1.0F) * class_830.field_3063[this.field_576]
            : (1.0F - this.getAmountExtended(var1)) * class_830.field_3063[this.field_576];
    }

    @Environment(EnvType.CLIENT)
    public float method_576(float var1) {
        return this.extending
            ? (this.getAmountExtended(var1) - 1.0F) * class_830.field_3064[this.field_576]
            : (1.0F - this.getAmountExtended(var1)) * class_830.field_3064[this.field_576];
    }

    public void finish() {
        if (this.lastProgress < 1.0F && this.world != null) {
            this.lastProgress = this.progress = 1.0F;
            this.world.method_3725(this.x, this.y, this.z);
            this.markRemoved();
            if (this.world.getBlock(this.x, this.y, this.z) == Blocks.PISTON_EXTENSION) {
                this.world.setBlock(this.x, this.y, this.z, this.field_7501, this.field_575, 3);
                this.world.updateNeighbors(this.x, this.y, this.z, this.field_7501);
            }
        }
    }

    @Override
    public void method_545() {
        this.lastProgress = this.progress;
        if (this.lastProgress >= 1.0F) {
            this.pushEntities(1.0F, 0.25F);
            this.world.method_3725(this.x, this.y, this.z);
            this.markRemoved();
            if (this.world.getBlock(this.x, this.y, this.z) == Blocks.PISTON_EXTENSION) {
                this.world.setBlock(this.x, this.y, this.z, this.field_7501, this.field_575, 3);
                this.world.updateNeighbors(this.x, this.y, this.z, this.field_7501);
            }
        } else {
            this.progress += 0.5F;
            if (this.progress >= 1.0F) {
                this.progress = 1.0F;
            }

            if (this.extending) {
                this.pushEntities(this.progress, this.progress - this.lastProgress + 0.0625F);
            }
        }
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.field_7501 = Block.getById(var1.getInt("blockId"));
        this.field_575 = var1.getInt("blockData");
        this.field_576 = var1.getInt("facing");
        this.lastProgress = this.progress = var1.getFloat("progress");
        this.extending = var1.getBoolean("extending");
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putInt("blockId", Block.getIdByBlock(this.field_7501));
        var1.putInt("blockData", this.field_575);
        var1.putInt("facing", this.field_576);
        var1.putFloat("progress", this.lastProgress);
        var1.putBoolean("extending", this.extending);
    }
}

