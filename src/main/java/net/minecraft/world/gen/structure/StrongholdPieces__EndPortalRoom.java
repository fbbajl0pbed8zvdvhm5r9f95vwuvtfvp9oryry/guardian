package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.world.World;

public class StrongholdPieces__EndPortalRoom extends StrongholdPieces__StrongholdPiece {
    private boolean hasSpawner;

    public StrongholdPieces__EndPortalRoom(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List<StructurePiece> var2, Random var3) {
        if (var1 != null) {
            ((StrongholdPieces__Start)var1).endPortalRoom = this;
        }
    }

    public static StrongholdPieces__EndPortalRoom of(List<StructurePiece> var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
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
        this.fillWithOutline(var1, var3, 1, 1, 1, 1, 1, 3, Block.FLOWING_LAVA.id, Block.FLOWING_LAVA.id, false);
        this.fillWithOutline(var1, var3, 9, 1, 1, 9, 1, 3, Block.FLOWING_LAVA.id, Block.FLOWING_LAVA.id, false);
        this.fill(var1, var3, 3, 1, 8, 7, 1, 12, false, var2, StrongholdPieces.m_89238063());
        this.fillWithOutline(var1, var3, 4, 1, 9, 6, 1, 11, Block.FLOWING_LAVA.id, Block.FLOWING_LAVA.id, false);

        for (byte var5 = 3; var5 < 14; var5 += 2) {
            this.fillWithOutline(var1, var3, 0, 3, var5, 0, 4, var5, Block.IRON_BARS.id, Block.IRON_BARS.id, false);
            this.fillWithOutline(var1, var3, 10, 3, var5, 10, 4, var5, Block.IRON_BARS.id, Block.IRON_BARS.id, false);
        }

        for (byte var14 = 2; var14 < 9; var14 += 2) {
            this.fillWithOutline(var1, var3, var14, 3, 15, var14, 4, 15, Block.IRON_BARS.id, Block.IRON_BARS.id, false);
        }

        int var15 = this.postProcessBlockMetadata(Block.STONE_BRICK_STAIRS.id, 3);
        this.fill(var1, var3, 4, 1, 5, 6, 1, 7, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 2, 6, 6, 2, 7, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 3, 7, 6, 3, 7, false, var2, StrongholdPieces.m_89238063());

        for (int var6 = 4; var6 <= 6; var6++) {
            this.setBlockWithMetadata(var1, Block.STONE_BRICK_STAIRS.id, var15, var6, 1, 4, var3);
            this.setBlockWithMetadata(var1, Block.STONE_BRICK_STAIRS.id, var15, var6, 2, 5, var3);
            this.setBlockWithMetadata(var1, Block.STONE_BRICK_STAIRS.id, var15, var6, 3, 6, var3);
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

        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var16 + (var2.nextFloat() > 0.9F ? 4 : 0), 4, 3, 8, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var16 + (var2.nextFloat() > 0.9F ? 4 : 0), 5, 3, 8, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var16 + (var2.nextFloat() > 0.9F ? 4 : 0), 6, 3, 8, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 4, 3, 12, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 5, 3, 12, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 6, 3, 12, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 9, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 10, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 11, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 9, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 10, var3);
        this.setBlockWithMetadata(var1, Block.END_PORTAL_FRAME.id, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 11, var3);
        if (!this.hasSpawner) {
            var4 = this.transformY(3);
            int var10 = this.transformX(5, 6);
            int var11 = this.transformZ(5, 6);
            if (var3.contains(var10, var4, var11)) {
                this.hasSpawner = true;
                var1.setBlockWithMetadata(var10, var4, var11, Block.MOB_SPAWNER.id, 0, 2);
                MobSpawnerBlockEntity var12 = (MobSpawnerBlockEntity)var1.getBlockEntity(var10, var4, var11);
                if (var12 != null) {
                    var12.getSpawner().setType("Silverfish");
                }
            }
        }

        return true;
    }
}

