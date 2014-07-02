package net.minecraft.world.gen.structure;

import net.minecraft.block.Blocks;
import net.minecraft.block.PrismarineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class OceanMonumentPieces__OceanMonumentPiece extends StructurePiece {
    protected static final BlockState BASE = Blocks.PRISMARINE.getStateFromMetadata(PrismarineBlock.ROUGH_VARIANT);
    protected static final BlockState BASE_LIGHT = Blocks.PRISMARINE.getStateFromMetadata(PrismarineBlock.BRICKS_VARIANT);
    protected static final BlockState BASE_DARK = Blocks.PRISMARINE.getStateFromMetadata(PrismarineBlock.DARK_VARIANT);
    protected static final BlockState BASE_DECO = BASE_LIGHT;
    protected static final BlockState LIGHT_SOURCE = Blocks.SEA_LANTERN.defaultState();
    protected static final BlockState FILLER = Blocks.WATER.defaultState();
    protected static final int SOURCE_INDEX = getPieceIndex(2, 0, 0);
    protected static final int TOP_CONNECT_INDEX = getPieceIndex(2, 2, 0);
    protected static final int LEFT_CONNECT_INDEX = getPieceIndex(0, 1, 0);
    protected static final int RIGHT_CONNECT_INDEX = getPieceIndex(4, 1, 0);
    protected OceanMonumentPieces__PieceDefinition pieceDefinition;

    protected static final int getPieceIndex(int var0, int var1, int var2) {
        return var1 * 25 + var2 * 5 + var0;
    }

    public OceanMonumentPieces__OceanMonumentPiece() {
        super(0);
    }

    public OceanMonumentPieces__OceanMonumentPiece(int var1) {
        super(var1);
    }

    public OceanMonumentPieces__OceanMonumentPiece(Direction var1, StructureBox var2) {
        super(1);
        this.facing = var1;
        this.bounds = var2;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected OceanMonumentPieces__OceanMonumentPiece(int var1, Direction var2, OceanMonumentPieces__PieceDefinition var3, int var4, int var5, int var6) {
        super(var1);
        this.facing = var2;
        this.pieceDefinition = var3;
        int var7 = var3.index;
        int var8 = var7 % 5;
        int var9 = var7 / 5 % 5;
        int var10 = var7 / 25;
        if (var2 != Direction.NORTH && var2 != Direction.SOUTH) {
            this.bounds = new StructureBox(0, 0, 0, var6 * 8 - 1, var5 * 4 - 1, var4 * 8 - 1);
        } else {
            this.bounds = new StructureBox(0, 0, 0, var4 * 8 - 1, var5 * 4 - 1, var6 * 8 - 1);
        }

        switch (var2) {
            case NORTH:
                this.bounds.move(var8 * 8, var10 * 4, -(var9 + var6) * 8 + 1);
                break;
            case SOUTH:
                this.bounds.move(var8 * 8, var10 * 4, var9 * 8);
                break;
            case WEST:
                this.bounds.move(-(var9 + var6) * 8 + 1, var10 * 4, var8 * 8);
                break;
            default:
                this.bounds.move(var9 * 8, var10 * 4, var8 * 8);
        }
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
    }

    @Override
    protected void readNbt(NbtCompound var1) {
    }

    protected void generateFloor(World var1, StructureBox var2, int var3, int var4, boolean var5) {
        if (var5) {
            this.fillWithOutline(var1, var2, var3 + 0, 0, var4 + 0, var3 + 2, 0, var4 + 8 - 1, BASE, BASE, false);
            this.fillWithOutline(var1, var2, var3 + 5, 0, var4 + 0, var3 + 8 - 1, 0, var4 + 8 - 1, BASE, BASE, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 0, var3 + 4, 0, var4 + 2, BASE, BASE, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 5, var3 + 4, 0, var4 + 8 - 1, BASE, BASE, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 2, var3 + 4, 0, var4 + 2, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var2, var3 + 3, 0, var4 + 5, var3 + 4, 0, var4 + 5, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var2, var3 + 2, 0, var4 + 3, var3 + 2, 0, var4 + 4, BASE_LIGHT, BASE_LIGHT, false);
            this.fillWithOutline(var1, var2, var3 + 5, 0, var4 + 3, var3 + 5, 0, var4 + 4, BASE_LIGHT, BASE_LIGHT, false);
        } else {
            this.fillWithOutline(var1, var2, var3 + 0, 0, var4 + 0, var3 + 8 - 1, 0, var4 + 8 - 1, BASE, BASE, false);
        }
    }

    protected void replaceFiller(World var1, StructureBox var2, int var3, int var4, int var5, int var6, int var7, int var8, BlockState var9) {
        for (int var10 = var4; var10 <= var7; var10++) {
            for (int var11 = var3; var11 <= var6; var11++) {
                for (int var12 = var5; var12 <= var8; var12++) {
                    if (this.getBlockState(var1, var11, var10, var12, var2) == FILLER) {
                        this.setBlockState(var1, var9, var11, var10, var12, var2);
                    }
                }
            }
        }
    }

    protected boolean intersects(StructureBox var1, int var2, int var3, int var4, int var5) {
        int var6 = this.transformX(var2, var3);
        int var7 = this.transformZ(var2, var3);
        int var8 = this.transformX(var4, var5);
        int var9 = this.transformZ(var4, var5);
        return var1.intersects(Math.min(var6, var8), Math.min(var7, var9), Math.max(var6, var8), Math.max(var7, var9));
    }

    protected boolean spawnElderGuardian(World var1, StructureBox var2, int var3, int var4, int var5) {
        int var6 = this.transformX(var3, var5);
        int var7 = this.transformY(var4);
        int var8 = this.transformZ(var3, var5);
        if (var2.contains(new BlockPos(var6, var7, var8))) {
            GuardianEntity var9 = new GuardianEntity(var1);
            var9.setElder(true);
            var9.heal(var9.getMaxHealth());
            var9.setPositionAndAngles(var6 + 0.5, var7, var8 + 0.5, 0.0F, 0.0F);
            var9.initialize(var1.getLocalDifficulty(new BlockPos(var9)), null);
            var1.addEntity(var9);
            return true;
        } else {
            return false;
        }
    }
}

