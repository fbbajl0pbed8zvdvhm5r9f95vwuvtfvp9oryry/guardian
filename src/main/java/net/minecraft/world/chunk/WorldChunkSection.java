package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public class WorldChunkSection {
    private int offsetY;
    private int nonAirBlockCount;
    private int randomTickingBlockCount;
    private byte[] blockIdsLower;
    private ChunkNibbleStorage blockIdsUpper;
    private ChunkNibbleStorage blockMetadata;
    private ChunkNibbleStorage blockLight;
    private ChunkNibbleStorage skyLight;

    public WorldChunkSection(int var1, boolean var2) {
        this.offsetY = var1;
        this.blockIdsLower = new byte[4096];
        this.blockMetadata = new ChunkNibbleStorage(this.blockIdsLower.length, 4);
        this.blockLight = new ChunkNibbleStorage(this.blockIdsLower.length, 4);
        if (var2) {
            this.skyLight = new ChunkNibbleStorage(this.blockIdsLower.length, 4);
        }
    }

    public Block getBlock(int var1, int var2, int var3) {
        int var4 = this.blockIdsLower[var2 << 8 | var3 << 4 | var1] & 255;
        if (this.blockIdsUpper != null) {
            var4 |= this.blockIdsUpper.get(var1, var2, var3) << 8;
        }

        return Block.byId(var4);
    }

    public void setBlock(int var1, int var2, int var3, Block var4) {
        int var5 = this.blockIdsLower[var2 << 8 | var3 << 4 | var1] & 255;
        if (this.blockIdsUpper != null) {
            var5 |= this.blockIdsUpper.get(var1, var2, var3) << 8;
        }

        Block var6 = Block.byId(var5);
        if (var6 != Blocks.AIR) {
            this.nonAirBlockCount--;
            if (var6.ticksRandomly()) {
                this.randomTickingBlockCount--;
            }
        }

        if (var4 != Blocks.AIR) {
            this.nonAirBlockCount++;
            if (var4.ticksRandomly()) {
                this.randomTickingBlockCount++;
            }
        }

        int var7 = Block.getId(var4);
        this.blockIdsLower[var2 << 8 | var3 << 4 | var1] = (byte)(var7 & 0xFF);
        if (var7 > 255) {
            if (this.blockIdsUpper == null) {
                this.blockIdsUpper = new ChunkNibbleStorage(this.blockIdsLower.length, 4);
            }

            this.blockIdsUpper.set(var1, var2, var3, (var7 & 3840) >> 8);
        } else if (this.blockIdsUpper != null) {
            this.blockIdsUpper.set(var1, var2, var3, 0);
        }
    }

    public int getBlockMetadata(int var1, int var2, int var3) {
        return this.blockMetadata.get(var1, var2, var3);
    }

    public void setBlockMetadata(int var1, int var2, int var3, int var4) {
        this.blockMetadata.set(var1, var2, var3, var4);
    }

    public boolean isEmpty() {
        return this.nonAirBlockCount == 0;
    }

    public boolean hasRandomTickingBlocks() {
        return this.randomTickingBlockCount > 0;
    }

    public int getOffsetY() {
        return this.offsetY;
    }

    public void setSkyLight(int var1, int var2, int var3, int var4) {
        this.skyLight.set(var1, var2, var3, var4);
    }

    public int getSkyLight(int var1, int var2, int var3) {
        return this.skyLight.get(var1, var2, var3);
    }

    public void setBlockLight(int var1, int var2, int var3, int var4) {
        this.blockLight.set(var1, var2, var3, var4);
    }

    public int getBlockLight(int var1, int var2, int var3) {
        return this.blockLight.get(var1, var2, var3);
    }

    public void validateBlockCounters() {
        this.nonAirBlockCount = 0;
        this.randomTickingBlockCount = 0;

        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    Block var4 = this.getBlock(var1, var2, var3);
                    if (var4 != Blocks.AIR) {
                        this.nonAirBlockCount++;
                        if (var4.ticksRandomly()) {
                            this.randomTickingBlockCount++;
                        }
                    }
                }
            }
        }
    }

    public byte[] getBlockIdsLower() {
        return this.blockIdsLower;
    }

    @Environment(EnvType.CLIENT)
    public void removeBlockIdsUpper() {
        this.blockIdsUpper = null;
    }

    public ChunkNibbleStorage getBlockIdsUpperStorage() {
        return this.blockIdsUpper;
    }

    public ChunkNibbleStorage getBlockMetadataStorage() {
        return this.blockMetadata;
    }

    public ChunkNibbleStorage getBlockLightStorage() {
        return this.blockLight;
    }

    public ChunkNibbleStorage getSkyLightStorage() {
        return this.skyLight;
    }

    public void setBlockIdsLower(byte[] var1) {
        this.blockIdsLower = var1;
    }

    public void setBlockIdsUpperStorage(ChunkNibbleStorage var1) {
        this.blockIdsUpper = var1;
    }

    public void setBlockMetadataStorage(ChunkNibbleStorage var1) {
        this.blockMetadata = var1;
    }

    public void setBlockLightStorage(ChunkNibbleStorage var1) {
        this.blockLight = var1;
    }

    public void setSkyLightStorage(ChunkNibbleStorage var1) {
        this.skyLight = var1;
    }

    @Environment(EnvType.CLIENT)
    public ChunkNibbleStorage clearBlockIdsUpper() {
        this.blockIdsUpper = new ChunkNibbleStorage(this.blockIdsLower.length, 4);
        return this.blockIdsUpper;
    }
}

