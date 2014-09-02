package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class class_2279 extends StructurePiece {
    protected static final BlockState field_10198 = Blocks.PRISMARINE.stateFromData(PrismarineBlock.ROUGH_ID);
    protected static final BlockState field_10199 = Blocks.PRISMARINE.stateFromData(PrismarineBlock.BRICKS_ID);
    protected static final BlockState field_10200 = Blocks.PRISMARINE.stateFromData(PrismarineBlock.DARK_ID);
    protected static final BlockState field_10201 = field_10199;
    protected static final BlockState field_10202 = Blocks.SEA_LANTERN.getDefaultState();
    protected static final BlockState field_10203 = Blocks.WATER.getDefaultState();
    protected static final int field_10204 = method_9258(2, 0, 0);
    protected static final int field_10205 = method_9258(2, 2, 0);
    protected static final int field_10206 = method_9258(0, 1, 0);
    protected static final int field_10207 = method_9258(4, 1, 0);
    protected class_2283 field_10208;

    protected static final int method_9258(int var0, int var1, int var2) {
        return var1 * 25 + var2 * 5 + var0;
    }

    public class_2279() {
        super(0);
    }

    public class_2279(int var1) {
        super(var1);
    }

    public class_2279(Direction var1, BlockBox var2) {
        super(1);
        this.facing = var1;
        this.boundingBox = var2;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected class_2279(int var1, Direction var2, class_2283 var3, int var4, int var5, int var6) {
        super(var1);
        this.facing = var2;
        this.field_10208 = var3;
        int var7 = var3.field_10211;
        int var8 = var7 % 5;
        int var9 = var7 / 5 % 5;
        int var10 = var7 / 25;
        if (var2 != Direction.NORTH && var2 != Direction.SOUTH) {
            this.boundingBox = new BlockBox(0, 0, 0, var6 * 8 - 1, var5 * 4 - 1, var4 * 8 - 1);
        } else {
            this.boundingBox = new BlockBox(0, 0, 0, var4 * 8 - 1, var5 * 4 - 1, var6 * 8 - 1);
        }

        switch (var2) {
            case NORTH:
                this.boundingBox.move(var8 * 8, var10 * 4, -(var9 + var6) * 8 + 1);
                break;
            case SOUTH:
                this.boundingBox.move(var8 * 8, var10 * 4, var9 * 8);
                break;
            case WEST:
                this.boundingBox.move(-(var9 + var6) * 8 + 1, var10 * 4, var8 * 8);
                break;
            default:
                this.boundingBox.move(var9 * 8, var10 * 4, var8 * 8);
        }
    }

    @Override
    protected void serialize(NbtCompound var1) {
    }

    @Override
    protected void deserialize(NbtCompound var1) {
    }

    protected void method_9256(World var1, BlockBox var2, int var3, int var4, boolean var5) {
        if (var5) {
            this.fillWithOutline(var1, var2, var3 + 0, 0, var4 + 0, var3 + 2, 0, var4 + 8 - 1, field_10198, field_10198, false);
            this.fillWithOutline(var1, var2, var3 + 5, 0, var4 + 0, var3 + 8 - 1, 0, var4 + 8 - 1, field_10198, field_10198, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 0, var3 + 4, 0, var4 + 2, field_10198, field_10198, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 5, var3 + 4, 0, var4 + 8 - 1, field_10198, field_10198, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 2, var3 + 4, 0, var4 + 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 5, var3 + 4, 0, var4 + 5, field_10199, field_10199, false);
            this.fillWithOutline(var1, var2, var3 + 2, 0, var4 + 3, var3 + 2, 0, var4 + 4, field_10199, field_10199, false);
            this.fillWithOutline(var1, var2, var3 + 5, 0, var4 + 3, var3 + 5, 0, var4 + 4, field_10199, field_10199, false);
        } else {
            this.fillWithOutline(var1, var2, var3 + 0, 0, var4 + 0, var3 + 8 - 1, 0, var4 + 8 - 1, field_10198, field_10198, false);
        }
    }

    protected void method_9254(World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, BlockState var9) {
        for (int var10 = var4; var10 <= var7; var10++) {
            for (int var11 = var3; var11 <= var6; var11++) {
                for (int var12 = var5; var12 <= var8; var12++) {
                    if (this.getBlockAt(var1, var11, var10, var12, var2) == field_10203) {
                        this.setBlockState(var1, var9, var11, var10, var12, var2);
                    }
                }
            }
        }
    }

    protected boolean method_9257(BlockBox var1, int var2, int var3, int var4, int var5) {
        int var6 = this.applyXTransform(var2, var3);
        int var7 = this.applyZTransform(var2, var3);
        int var8 = this.applyXTransform(var4, var5);
        int var9 = this.applyZTransform(var4, var5);
        return var1.intersectsXZ(Math.min(var6, var8), Math.min(var7, var9), Math.max(var6, var8), Math.max(var7, var9));
    }

    protected boolean method_9253(World var1, BlockBox var2, int var3, int var4, int var5) {
        int var6 = this.applyXTransform(var3, var5);
        int var7 = this.applyYTransform(var4);
        int var8 = this.applyZTransform(var3, var5);
        if (var2.contains(new BlockPos(var6, var7, var8))) {
            GuardianEntity var9 = new GuardianEntity(var1);
            var9.setElder(true);
            var9.heal(var9.getMaxHealth());
            var9.refreshPositionAndAngles(var6 + 0.5, var7, var8 + 0.5, 0.0F, 0.0F);
            var9.initialize(var1.getLocalDifficulty(new BlockPos(var9)), null);
            var1.spawnEntity(var9);
            return true;
        } else {
            return false;
        }
    }
}

