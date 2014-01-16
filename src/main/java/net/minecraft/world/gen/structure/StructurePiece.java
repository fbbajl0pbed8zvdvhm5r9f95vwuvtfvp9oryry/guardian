package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.DoorItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class StructurePiece {
    protected StructureBox bounds;
    protected Direction facing;
    protected int generationDepth;

    public StructurePiece() {
    }

    protected StructurePiece(int var1) {
        this.generationDepth = var1;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("id", StructureRegistry.getId(this));
        var1.put("BB", this.bounds.toNbt());
        var1.putInt("O", this.facing == null ? -1 : this.facing.getIdHorizontal());
        var1.putInt("GD", this.generationDepth);
        this.writeNbt(var1);
        return var1;
    }

    protected abstract void writeNbt(NbtCompound nbtCompound);

    public void readNbt(World var1, NbtCompound var2) {
        if (var2.contains("BB")) {
            this.bounds = new StructureBox(var2.getIntArray("BB"));
        }

        int var3 = var2.getInt("O");
        this.facing = var3 == -1 ? null : Direction.byIdHorizontal(var3);
        this.generationDepth = var2.getInt("GD");
        this.readNbt(var2);
    }

    protected abstract void readNbt(NbtCompound nbtCompound);

    public void addChildren(StructurePiece var1, List var2, Random var3) {
    }

    public abstract boolean postProcess(World world, Random random, StructureBox structureBox);

    public StructureBox getBounds() {
        return this.bounds;
    }

    public int getGenerationDepth() {
        return this.generationDepth;
    }

    public static StructurePiece getIntersectingPiece(List var0, StructureBox var1) {
        for (StructurePiece var3 : var0) {
            if (var3.getBounds() != null && var3.getBounds().intersects(var1)) {
                return var3;
            }
        }

        return null;
    }

    public BlockPos getCenterPos() {
        return new BlockPos(this.bounds.getCenterX(), this.bounds.getCenterY(), this.bounds.getCenterZ());
    }

    protected boolean bordersOnLiquids(World var1, StructureBox var2) {
        int var3 = Math.max(this.bounds.minX - 1, var2.minX);
        int var4 = Math.max(this.bounds.minY - 1, var2.minY);
        int var5 = Math.max(this.bounds.minZ - 1, var2.minZ);
        int var6 = Math.min(this.bounds.maxX + 1, var2.maxX);
        int var7 = Math.min(this.bounds.maxY + 1, var2.maxY);
        int var8 = Math.min(this.bounds.maxZ + 1, var2.maxZ);

        for (int var9 = var3; var9 <= var6; var9++) {
            for (int var10 = var5; var10 <= var8; var10++) {
                if (var1.getBlock(new BlockPos(var9, var4, var10)).getMaterial().isLiquid()) {
                    return true;
                }

                if (var1.getBlock(new BlockPos(var9, var7, var10)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int var11 = var3; var11 <= var6; var11++) {
            for (int var13 = var4; var13 <= var7; var13++) {
                if (var1.getBlock(new BlockPos(var11, var13, var5)).getMaterial().isLiquid()) {
                    return true;
                }

                if (var1.getBlock(new BlockPos(var11, var13, var8)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        for (int var12 = var5; var12 <= var8; var12++) {
            for (int var14 = var4; var14 <= var7; var14++) {
                if (var1.getBlock(new BlockPos(var3, var14, var12)).getMaterial().isLiquid()) {
                    return true;
                }

                if (var1.getBlock(new BlockPos(var6, var14, var12)).getMaterial().isLiquid()) {
                    return true;
                }
            }
        }

        return false;
    }

    protected int transformX(int var1, int var2) {
        if (this.facing == null) {
            return var1;
        }

        switch (this.facing) {
            case NORTH:
            case SOUTH:
                return this.bounds.minX + var1;
            case WEST:
                return this.bounds.maxX - var2;
            case EAST:
                return this.bounds.minX + var2;
            default:
                return var1;
        }
    }

    protected int transformY(int var1) {
        return this.facing == null ? var1 : var1 + this.bounds.minY;
    }

    protected int transformZ(int var1, int var2) {
        if (this.facing == null) {
            return var2;
        }

        switch (this.facing) {
            case NORTH:
                return this.bounds.maxZ - var2;
            case SOUTH:
                return this.bounds.minZ + var2;
            case WEST:
            case EAST:
                return this.bounds.minZ + var1;
            default:
                return var2;
        }
    }

    protected int postProcessBlockMetadata(Block var1, int var2) {
        if (var1 == Blocks.RAIL) {
            if (this.facing == Direction.WEST || this.facing == Direction.EAST) {
                if (var2 == 1) {
                    return 0;
                }

                return 1;
            }
        } else if (var1 != Blocks.WOODEN_DOOR && var1 != Blocks.IRON_DOOR) {
            if (var1 != Blocks.STONE_STAIRS
                && var1 != Blocks.OAK_STAIRS
                && var1 != Blocks.NETHER_BRICK_STAIRS
                && var1 != Blocks.STONE_BRICK_STAIRS
                && var1 != Blocks.SANDSTONE_STAIRS) {
                if (var1 == Blocks.LADDER) {
                    if (this.facing == Direction.SOUTH) {
                        if (var2 == Direction.NORTH.getId()) {
                            return Direction.SOUTH.getId();
                        }

                        if (var2 == Direction.SOUTH.getId()) {
                            return Direction.NORTH.getId();
                        }
                    } else if (this.facing == Direction.WEST) {
                        if (var2 == Direction.NORTH.getId()) {
                            return Direction.WEST.getId();
                        }

                        if (var2 == Direction.SOUTH.getId()) {
                            return Direction.EAST.getId();
                        }

                        if (var2 == Direction.WEST.getId()) {
                            return Direction.NORTH.getId();
                        }

                        if (var2 == Direction.EAST.getId()) {
                            return Direction.SOUTH.getId();
                        }
                    } else if (this.facing == Direction.EAST) {
                        if (var2 == Direction.NORTH.getId()) {
                            return Direction.EAST.getId();
                        }

                        if (var2 == Direction.SOUTH.getId()) {
                            return Direction.WEST.getId();
                        }

                        if (var2 == Direction.WEST.getId()) {
                            return Direction.NORTH.getId();
                        }

                        if (var2 == Direction.EAST.getId()) {
                            return Direction.SOUTH.getId();
                        }
                    }
                } else if (var1 == Blocks.STONE_BUTTON) {
                    if (this.facing == Direction.SOUTH) {
                        if (var2 == 3) {
                            return 4;
                        }

                        if (var2 == 4) {
                            return 3;
                        }
                    } else if (this.facing == Direction.WEST) {
                        if (var2 == 3) {
                            return 1;
                        }

                        if (var2 == 4) {
                            return 2;
                        }

                        if (var2 == 2) {
                            return 3;
                        }

                        if (var2 == 1) {
                            return 4;
                        }
                    } else if (this.facing == Direction.EAST) {
                        if (var2 == 3) {
                            return 2;
                        }

                        if (var2 == 4) {
                            return 1;
                        }

                        if (var2 == 2) {
                            return 3;
                        }

                        if (var2 == 1) {
                            return 4;
                        }
                    }
                } else if (var1 == Blocks.TRIPWIRE_HOOK || var1 instanceof HorizontalFacingBlock) {
                    Direction var3 = Direction.byIdHorizontal(var2);
                    if (this.facing == Direction.SOUTH) {
                        if (var3 == Direction.SOUTH || var3 == Direction.NORTH) {
                            return var3.getOpposite().getIdHorizontal();
                        }
                    } else if (this.facing == Direction.WEST) {
                        if (var3 == Direction.NORTH) {
                            return Direction.WEST.getIdHorizontal();
                        }

                        if (var3 == Direction.SOUTH) {
                            return Direction.EAST.getIdHorizontal();
                        }

                        if (var3 == Direction.WEST) {
                            return Direction.NORTH.getIdHorizontal();
                        }

                        if (var3 == Direction.EAST) {
                            return Direction.SOUTH.getIdHorizontal();
                        }
                    } else if (this.facing == Direction.EAST) {
                        if (var3 == Direction.NORTH) {
                            return Direction.EAST.getIdHorizontal();
                        }

                        if (var3 == Direction.SOUTH) {
                            return Direction.WEST.getIdHorizontal();
                        }

                        if (var3 == Direction.WEST) {
                            return Direction.NORTH.getIdHorizontal();
                        }

                        if (var3 == Direction.EAST) {
                            return Direction.SOUTH.getIdHorizontal();
                        }
                    }
                } else if (var1 == Blocks.PISTON || var1 == Blocks.STICKY_PISTON || var1 == Blocks.LEVER || var1 == Blocks.DISPENSER) {
                    if (this.facing == Direction.SOUTH) {
                        if (var2 == Direction.NORTH.getId() || var2 == Direction.SOUTH.getId()) {
                            return Direction.byId(var2).getOpposite().getId();
                        }
                    } else if (this.facing == Direction.WEST) {
                        if (var2 == Direction.NORTH.getId()) {
                            return Direction.WEST.getId();
                        }

                        if (var2 == Direction.SOUTH.getId()) {
                            return Direction.EAST.getId();
                        }

                        if (var2 == Direction.WEST.getId()) {
                            return Direction.NORTH.getId();
                        }

                        if (var2 == Direction.EAST.getId()) {
                            return Direction.SOUTH.getId();
                        }
                    } else if (this.facing == Direction.EAST) {
                        if (var2 == Direction.NORTH.getId()) {
                            return Direction.EAST.getId();
                        }

                        if (var2 == Direction.SOUTH.getId()) {
                            return Direction.WEST.getId();
                        }

                        if (var2 == Direction.WEST.getId()) {
                            return Direction.NORTH.getId();
                        }

                        if (var2 == Direction.EAST.getId()) {
                            return Direction.SOUTH.getId();
                        }
                    }
                }
            } else if (this.facing == Direction.SOUTH) {
                if (var2 == 2) {
                    return 3;
                }

                if (var2 == 3) {
                    return 2;
                }
            } else if (this.facing == Direction.WEST) {
                if (var2 == 0) {
                    return 2;
                }

                if (var2 == 1) {
                    return 3;
                }

                if (var2 == 2) {
                    return 0;
                }

                if (var2 == 3) {
                    return 1;
                }
            } else if (this.facing == Direction.EAST) {
                if (var2 == 0) {
                    return 2;
                }

                if (var2 == 1) {
                    return 3;
                }

                if (var2 == 2) {
                    return 1;
                }

                if (var2 == 3) {
                    return 0;
                }
            }
        } else if (this.facing == Direction.SOUTH) {
            if (var2 == 0) {
                return 2;
            }

            if (var2 == 2) {
                return 0;
            }
        } else {
            if (this.facing == Direction.WEST) {
                return var2 + 1 & 3;
            }

            if (this.facing == Direction.EAST) {
                return var2 + 3 & 3;
            }
        }

        return var2;
    }

    protected void setBlockWithMetadata(World var1, Block var2, int var3, int var4, int var5, int var6, StructureBox var7) {
        int var8 = this.transformX(var4, var6);
        int var9 = this.transformY(var5);
        int var10 = this.transformZ(var4, var6);
        if (var7.contains(var8, var9, var10)) {
            var1.setBlockWithMetadata(new BlockPos(var8, var9, var10), var2, var3, 2);
        }
    }

    protected Block getBlock(World var1, int var2, int var3, int var4, StructureBox var5) {
        int var6 = this.transformX(var2, var4);
        int var7 = this.transformY(var3);
        int var8 = this.transformZ(var2, var4);
        return !var5.contains(var6, var7, var8) ? Blocks.AIR : var1.getBlock(new BlockPos(var6, var7, var8));
    }

    protected void fillAir(World var1, StructureBox var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        for (int var9 = var4; var9 <= var7; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
                for (int var11 = var5; var11 <= var8; var11++) {
                    this.setBlockWithMetadata(var1, Blocks.AIR, 0, var10, var9, var11, var2);
                }
            }
        }
    }

    protected void fillWithOutline(
        World var1, StructureBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, Block var10, boolean var11
    ) {
        for (int var12 = var4; var12 <= var7; var12++) {
            for (int var13 = var3; var13 <= var6; var13++) {
                for (int var14 = var5; var14 <= var8; var14++) {
                    if (!var11 || this.getBlock(var1, var13, var12, var14, var2).getMaterial() != Material.AIR) {
                        if (var12 != var4 && var12 != var7 && var13 != var3 && var13 != var6 && var14 != var5 && var14 != var8) {
                            this.setBlockWithMetadata(var1, var10, 0, var13, var12, var14, var2);
                        } else {
                            this.setBlockWithMetadata(var1, var9, 0, var13, var12, var14, var2);
                        }
                    }
                }
            }
        }
    }

    protected void fillWithOutline(
        World var1, StructureBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, int var10, Block var11, int var12, boolean var13
    ) {
        for (int var14 = var4; var14 <= var7; var14++) {
            for (int var15 = var3; var15 <= var6; var15++) {
                for (int var16 = var5; var16 <= var8; var16++) {
                    if (!var13 || this.getBlock(var1, var15, var14, var16, var2).getMaterial() != Material.AIR) {
                        if (var14 != var4 && var14 != var7 && var15 != var3 && var15 != var6 && var16 != var5 && var16 != var8) {
                            this.setBlockWithMetadata(var1, var11, var12, var15, var14, var16, var2);
                        } else {
                            this.setBlockWithMetadata(var1, var9, var10, var15, var14, var16, var2);
                        }
                    }
                }
            }
        }
    }

    protected void fill(
        World var1,
        StructureBox var2,
        int var3,
        int var4,
        int var5,
        int var6,
        int var7,
        int var8,
        boolean var9,
        Random var10,
        StructurePiece__BlockPicker var11
    ) {
        for (int var12 = var4; var12 <= var7; var12++) {
            for (int var13 = var3; var13 <= var6; var13++) {
                for (int var14 = var5; var14 <= var8; var14++) {
                    if (!var9 || this.getBlock(var1, var13, var12, var14, var2).getMaterial() != Material.AIR) {
                        var11.pick(
                            var10, var13, var12, var14, var12 == var4 || var12 == var7 || var13 == var3 || var13 == var6 || var14 == var5 || var14 == var8
                        );
                        this.setBlockWithMetadata(var1, var11.getBlock(), var11.getMetadata(), var13, var12, var14, var2);
                    }
                }
            }
        }
    }

    protected void fillRandomlyWithOutline(
        World var1,
        StructureBox var2,
        Random var3,
        float var4,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        int var10,
        Block var11,
        Block var12,
        boolean var13
    ) {
        for (int var14 = var6; var14 <= var9; var14++) {
            for (int var15 = var5; var15 <= var8; var15++) {
                for (int var16 = var7; var16 <= var10; var16++) {
                    if (!(var3.nextFloat() > var4) && (!var13 || this.getBlock(var1, var15, var14, var16, var2).getMaterial() != Material.AIR)) {
                        if (var14 != var6 && var14 != var9 && var15 != var5 && var15 != var8 && var16 != var7 && var16 != var10) {
                            this.setBlockWithMetadata(var1, var12, 0, var15, var14, var16, var2);
                        } else {
                            this.setBlockWithMetadata(var1, var11, 0, var15, var14, var16, var2);
                        }
                    }
                }
            }
        }
    }

    protected void setBlockWithThreshold(World var1, StructureBox var2, Random var3, float var4, int var5, int var6, int var7, Block var8, int var9) {
        if (var3.nextFloat() < var4) {
            this.setBlockWithMetadata(var1, var8, var9, var5, var6, var7, var2);
        }
    }

    protected void placeUpperHemisphere(World var1, StructureBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, boolean var10) {
        float var11 = var6 - var3 + 1;
        float var12 = var7 - var4 + 1;
        float var13 = var8 - var5 + 1;
        float var14 = var3 + var11 / 2.0F;
        float var15 = var5 + var13 / 2.0F;

        for (int var16 = var4; var16 <= var7; var16++) {
            float var17 = (var16 - var4) / var12;

            for (int var18 = var3; var18 <= var6; var18++) {
                float var19 = (var18 - var14) / (var11 * 0.5F);

                for (int var20 = var5; var20 <= var8; var20++) {
                    float var21 = (var20 - var15) / (var13 * 0.5F);
                    if (!var10 || this.getBlock(var1, var18, var16, var20, var2).getMaterial() != Material.AIR) {
                        float var22 = var19 * var19 + var17 * var17 + var21 * var21;
                        if (var22 <= 1.05F) {
                            this.setBlockWithMetadata(var1, var9, 0, var18, var16, var20, var2);
                        }
                    }
                }
            }
        }
    }

    protected void fillAirColumnUp(World var1, int var2, int var3, int var4, StructureBox var5) {
        int var6 = this.transformX(var2, var4);
        int var7 = this.transformY(var3);
        int var8 = this.transformZ(var2, var4);
        if (var5.contains(var6, var7, var8)) {
            while (!var1.isAir(new BlockPos(var6, var7, var8)) && var7 < 255) {
                var1.setBlockWithMetadata(new BlockPos(var6, var7, var8), Blocks.AIR, 0, 2);
                var7++;
            }
        }
    }

    protected void fillColumnDown(World var1, Block var2, int var3, int var4, int var5, int var6, StructureBox var7) {
        int var8 = this.transformX(var4, var6);
        int var9 = this.transformY(var5);
        int var10 = this.transformZ(var4, var6);
        if (var7.contains(var8, var9, var10)) {
            while ((var1.isAir(new BlockPos(var8, var9, var10)) || var1.getBlock(new BlockPos(var8, var9, var10)).getMaterial().isLiquid()) && var9 > 1) {
                var1.setBlockWithMetadata(new BlockPos(var8, var9, var10), var2, var3, 2);
                var9--;
            }
        }
    }

    protected boolean placeChestWithLoot(World var1, StructureBox var2, Random var3, int var4, int var5, int var6, LootEntry[] var7, int var8) {
        int var9 = this.transformX(var4, var6);
        int var10 = this.transformY(var5);
        int var11 = this.transformZ(var4, var6);
        if (var2.contains(var9, var10, var11) && var1.getBlock(new BlockPos(var9, var10, var11)) != Blocks.CHEST) {
            var1.setBlockWithMetadata(new BlockPos(var9, var10, var11), Blocks.CHEST, 0, 2);
            ChestBlockEntity var12 = (ChestBlockEntity)var1.getBlockEntity(new BlockPos(var9, var10, var11));
            if (var12 != null) {
                LootEntry.addLoot(var3, var7, var12, var8);
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean placeDispenserWithLoot(World var1, StructureBox var2, Random var3, int var4, int var5, int var6, int var7, LootEntry[] var8, int var9) {
        int var10 = this.transformX(var4, var6);
        int var11 = this.transformY(var5);
        int var12 = this.transformZ(var4, var6);
        if (var2.contains(var10, var11, var12) && var1.getBlock(new BlockPos(var10, var11, var12)) != Blocks.DISPENSER) {
            var1.setBlockWithMetadata(new BlockPos(var10, var11, var12), Blocks.DISPENSER, this.postProcessBlockMetadata(Blocks.DISPENSER, var7), 2);
            DispenserBlockEntity var13 = (DispenserBlockEntity)var1.getBlockEntity(new BlockPos(var10, var11, var12));
            if (var13 != null) {
                LootEntry.addLoot(var3, var8, var13, var9);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void placeWoodenDoor(World var1, StructureBox var2, Random var3, int var4, int var5, int var6, int var7) {
        int var8 = this.transformX(var4, var6);
        int var9 = this.transformY(var5);
        int var10 = this.transformZ(var4, var6);
        if (var2.contains(var8, var9, var10)) {
            DoorItem.place(var1, new BlockPos(var8, var9, var10), var7, Blocks.WOODEN_DOOR);
        }
    }
}

