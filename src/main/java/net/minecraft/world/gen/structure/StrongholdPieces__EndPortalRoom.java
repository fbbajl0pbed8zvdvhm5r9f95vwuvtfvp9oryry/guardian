package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__EndPortalRoom extends StrongholdPieces__StrongholdPiece {
    private boolean hasSpawner;

    public StrongholdPieces__EndPortalRoom() {
    }

    public StrongholdPieces__EndPortalRoom(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Mob", this.hasSpawner);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.hasSpawner = var1.getBoolean("Mob");
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        if (var1 != null) {
            ((StrongholdPieces__Start)var1).endPortalRoom = this;
        }
    }

    public static StrongholdPieces__EndPortalRoom of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -4, -1, 0, 11, 8, 16, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__EndPortalRoom(var6, var1, var7, var5)
            : null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fill(var1, var3, 0, 0, 0, 10, 7, 15, false, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, StrongholdPieces__StrongholdPiece__EntranceType.GATES, 4, 1, 0);
        int var4 = 6;
        this.fill(var1, var3, 1, var4, 1, 1, var4, 14, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 9, var4, 1, 9, var4, 14, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 2, var4, 1, 8, var4, 2, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 2, var4, 14, 8, var4, 14, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 1, 1, 1, 2, 1, 4, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 8, 1, 1, 9, 1, 4, false, var2, StrongholdPieces.m_89238063());
        this.fillWithOutline(var1, var3, 1, 1, 1, 1, 1, 3, Blocks.FLOWING_LAVA.defaultState(), Blocks.FLOWING_LAVA.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 1, 1, 9, 1, 3, Blocks.FLOWING_LAVA.defaultState(), Blocks.FLOWING_LAVA.defaultState(), false);
        this.fill(var1, var3, 3, 1, 8, 7, 1, 12, false, var2, StrongholdPieces.m_89238063());
        this.fillWithOutline(var1, var3, 4, 1, 9, 6, 1, 11, Blocks.FLOWING_LAVA.defaultState(), Blocks.FLOWING_LAVA.defaultState(), false);

        for (byte var5 = 3; var5 < 14; var5 += 2) {
            this.fillWithOutline(var1, var3, 0, 3, var5, 0, 4, var5, Blocks.IRON_BARS.defaultState(), Blocks.IRON_BARS.defaultState(), false);
            this.fillWithOutline(var1, var3, 10, 3, var5, 10, 4, var5, Blocks.IRON_BARS.defaultState(), Blocks.IRON_BARS.defaultState(), false);
        }

        for (byte var13 = 2; var13 < 9; var13 += 2) {
            this.fillWithOutline(var1, var3, var13, 3, 15, var13, 4, 15, Blocks.IRON_BARS.defaultState(), Blocks.IRON_BARS.defaultState(), false);
        }

        int var14 = this.postProcessBlockMetadata(Blocks.STONE_BRICK_STAIRS, 3);
        this.fill(var1, var3, 4, 1, 5, 6, 1, 7, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 2, 6, 6, 2, 7, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 3, 7, 6, 3, 7, false, var2, StrongholdPieces.m_89238063());

        for (int var6 = 4; var6 <= 6; var6++) {
            this.setBlockState(var1, Blocks.STONE_BRICK_STAIRS.getStateFromMetadata(var14), var6, 1, 4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICK_STAIRS.getStateFromMetadata(var14), var6, 2, 5, var3);
            this.setBlockState(var1, Blocks.STONE_BRICK_STAIRS.getStateFromMetadata(var14), var6, 3, 6, var3);
        }

        int var15 = Direction.NORTH.getIdHorizontal();
        int var7 = Direction.SOUTH.getIdHorizontal();
        int var8 = Direction.EAST.getIdHorizontal();
        int var9 = Direction.WEST.getIdHorizontal();
        if (this.facing != null) {
            switch (this.facing) {
                case SOUTH:
                    var15 = Direction.SOUTH.getIdHorizontal();
                    var7 = Direction.NORTH.getIdHorizontal();
                    break;
                case WEST:
                    var15 = Direction.WEST.getIdHorizontal();
                    var7 = Direction.EAST.getIdHorizontal();
                    var8 = Direction.SOUTH.getIdHorizontal();
                    var9 = Direction.NORTH.getIdHorizontal();
                    break;
                case EAST:
                    var15 = Direction.EAST.getIdHorizontal();
                    var7 = Direction.WEST.getIdHorizontal();
                    var8 = Direction.SOUTH.getIdHorizontal();
                    var9 = Direction.NORTH.getIdHorizontal();
            }
        }

        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var15).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 4, 3, 8, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var15).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 5, 3, 8, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var15).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 6, 3, 8, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var7).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 4, 3, 12, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var7).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 5, 3, 12, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var7).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 6, 3, 12, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var8).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 3, 3, 9, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var8).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 3, 3, 10, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var8).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 3, 3, 11, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var9).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 7, 3, 9, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var9).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 7, 3, 10, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.getStateFromMetadata(var9).set(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 7, 3, 11, var3);
        if (!this.hasSpawner) {
            var4 = this.transformY(3);
            BlockPos var10 = new BlockPos(this.transformX(5, 6), var4, this.transformZ(5, 6));
            if (var3.contains(var10)) {
                this.hasSpawner = true;
                var1.setBlockState(var10, Blocks.MOB_SPAWNER.defaultState(), 2);
                BlockEntity var11 = var1.getBlockEntity(var10);
                if (var11 instanceof MobSpawnerBlockEntity) {
                    ((MobSpawnerBlockEntity)var11).getSpawner().setType("Silverfish");
                }
            }
        }

        return true;
    }
}

