package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StrongholdPieces__EndPortalRoom extends StrongholdPieces__StrongholdPiece {
    private boolean hasSpawner;

    public StrongholdPieces__EndPortalRoom() {
    }

    public StrongholdPieces__EndPortalRoom(int var1, Random var2, StructureBox var3, int var4) {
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

    public static StrongholdPieces__EndPortalRoom of(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -4, -1, 0, 11, 8, 16, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__EndPortalRoom(var6, var1, var7, var5)
            : null;
    }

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
        this.fillWithOutline(var1, var3, 1, 1, 1, 1, 1, 3, Blocks.FLOWING_LAVA, Blocks.FLOWING_LAVA, false);
        this.fillWithOutline(var1, var3, 9, 1, 1, 9, 1, 3, Blocks.FLOWING_LAVA, Blocks.FLOWING_LAVA, false);
        this.fill(var1, var3, 3, 1, 8, 7, 1, 12, false, var2, StrongholdPieces.m_89238063());
        this.fillWithOutline(var1, var3, 4, 1, 9, 6, 1, 11, Blocks.FLOWING_LAVA, Blocks.FLOWING_LAVA, false);

        for (byte var5 = 3; var5 < 14; var5 += 2) {
            this.fillWithOutline(var1, var3, 0, 3, var5, 0, 4, var5, Blocks.IRON_BARS, Blocks.IRON_BARS, false);
            this.fillWithOutline(var1, var3, 10, 3, var5, 10, 4, var5, Blocks.IRON_BARS, Blocks.IRON_BARS, false);
        }

        for (byte var14 = 2; var14 < 9; var14 += 2) {
            this.fillWithOutline(var1, var3, var14, 3, 15, var14, 4, 15, Blocks.IRON_BARS, Blocks.IRON_BARS, false);
        }

        int var15 = this.postProcessBlockMetadata(Blocks.STONE_BRICK_STAIRS, 3);
        this.fill(var1, var3, 4, 1, 5, 6, 1, 7, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 2, 6, 6, 2, 7, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 3, 7, 6, 3, 7, false, var2, StrongholdPieces.m_89238063());

        for (int var6 = 4; var6 <= 6; var6++) {
            this.setBlockWithMetadata(var1, Blocks.STONE_BRICK_STAIRS, var15, var6, 1, 4, var3);
            this.setBlockWithMetadata(var1, Blocks.STONE_BRICK_STAIRS, var15, var6, 2, 5, var3);
            this.setBlockWithMetadata(var1, Blocks.STONE_BRICK_STAIRS, var15, var6, 3, 6, var3);
        }

        byte var16 = 2;
        byte var7 = 0;
        byte var8 = 3;
        byte var9 = 1;
        switch (this.facing) {
            case 0:
                var16 = 0;
                var7 = 2;
                break;
            case 1:
                var16 = 1;
                var7 = 3;
                var8 = 0;
                var9 = 2;
            case 2:
            default:
                break;
            case 3:
                var16 = 3;
                var7 = 1;
                var8 = 0;
                var9 = 2;
        }

        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var16 + (var2.nextFloat() > 0.9F ? 4 : 0), 4, 3, 8, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var16 + (var2.nextFloat() > 0.9F ? 4 : 0), 5, 3, 8, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var16 + (var2.nextFloat() > 0.9F ? 4 : 0), 6, 3, 8, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 4, 3, 12, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 5, 3, 12, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 6, 3, 12, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 9, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 10, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 11, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 9, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 10, var3);
        this.setBlockWithMetadata(var1, Blocks.END_PORTAL_FRAME, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 11, var3);
        if (!this.hasSpawner) {
            var4 = this.transformY(3);
            int var10 = this.transformX(5, 6);
            int var11 = this.transformZ(5, 6);
            if (var3.contains(var10, var4, var11)) {
                this.hasSpawner = true;
                var1.setBlockWithMetadata(new BlockPos(var10, var4, var11), Blocks.MOB_SPAWNER, 0, 2);
                MobSpawnerBlockEntity var12 = (MobSpawnerBlockEntity)var1.getBlockEntity(new BlockPos(var10, var4, var11));
                if (var12 != null) {
                    var12.getSpawner().setType("Silverfish");
                }
            }
        }

        return true;
    }
}

