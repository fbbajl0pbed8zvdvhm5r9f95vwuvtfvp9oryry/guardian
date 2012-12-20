package net.minecraft.world.chunk;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

public class ChunkSection {
    private int yOffset;
    private int containedBlockCount;
    private int tickableBlockCount;
    private byte[] blocks;
    private ChunkNibbleArray field_4748;
    private ChunkNibbleArray blockData;
    private ChunkNibbleArray blockLight;
    private ChunkNibbleArray skyLight;

    public ChunkSection(int var1, boolean var2) {
        this.yOffset = var1;
        this.blocks = new byte[4096];
        this.blockData = new ChunkNibbleArray(this.blocks.length, 4);
        this.blockLight = new ChunkNibbleArray(this.blocks.length, 4);
        if (var2) {
            this.skyLight = new ChunkNibbleArray(this.blocks.length, 4);
        }
    }

    public int getBlock(int var1, int var2, int var3) {
        int var4 = this.blocks[var2 << 8 | var3 << 4 | var1] & 255;
        return this.field_4748 != null ? this.field_4748.get(var1, var2, var3) << 8 | var4 : var4;
    }

    public void setBlock(int var1, int var2, int var3, int var4) {
        int var5 = this.blocks[var2 << 8 | var3 << 4 | var1] & 255;
        if (this.field_4748 != null) {
            var5 |= this.field_4748.get(var1, var2, var3) << 8;
        }

        if (var5 == 0 && var4 != 0) {
            this.containedBlockCount++;
            if (Block.BLOCKS[var4] != null && Block.BLOCKS[var4].ticksRandomly()) {
                this.tickableBlockCount++;
            }
        } else if (var5 != 0 && var4 == 0) {
            this.containedBlockCount--;
            if (Block.BLOCKS[var5] != null && Block.BLOCKS[var5].ticksRandomly()) {
                this.tickableBlockCount--;
            }
        } else if (Block.BLOCKS[var5] == null || !Block.BLOCKS[var5].ticksRandomly() || Block.BLOCKS[var4] != null && Block.BLOCKS[var4].ticksRandomly()) {
            if ((Block.BLOCKS[var5] == null || !Block.BLOCKS[var5].ticksRandomly()) && Block.BLOCKS[var4] != null && Block.BLOCKS[var4].ticksRandomly()) {
                this.tickableBlockCount++;
            }
        } else {
            this.tickableBlockCount--;
        }

        this.blocks[var2 << 8 | var3 << 4 | var1] = (byte)(var4 & 0xFF);
        if (var4 > 255) {
            if (this.field_4748 == null) {
                this.field_4748 = new ChunkNibbleArray(this.blocks.length, 4);
            }

            this.field_4748.set(var1, var2, var3, (var4 & 3840) >> 8);
        } else if (this.field_4748 != null) {
            this.field_4748.set(var1, var2, var3, 0);
        }
    }

    public int getBlockData(int var1, int var2, int var3) {
        return this.blockData.get(var1, var2, var3);
    }

    public void setBlockData(int var1, int var2, int var3, int var4) {
        this.blockData.set(var1, var2, var3, var4);
    }

    public boolean isEmpty() {
        return this.containedBlockCount == 0;
    }

    public boolean hasTickableBlocks() {
        return this.tickableBlockCount > 0;
    }

    public int getYOffset() {
        return this.yOffset;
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

    public void calculateCounts() {
        this.containedBlockCount = 0;
        this.tickableBlockCount = 0;

        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    int var4 = this.getBlock(var1, var2, var3);
                    if (var4 > 0) {
                        if (Block.BLOCKS[var4] == null) {
                            this.blocks[var2 << 8 | var3 << 4 | var1] = 0;
                            if (this.field_4748 != null) {
                                this.field_4748.set(var1, var2, var3, 0);
                            }
                        } else {
                            this.containedBlockCount++;
                            if (Block.BLOCKS[var4].ticksRandomly()) {
                                this.tickableBlockCount++;
                            }
                        }
                    }
                }
            }
        }
    }

    public byte[] getBlocks() {
        return this.blocks;
    }

    @Environment(EnvType.CLIENT)
    public void method_3943() {
        this.field_4748 = null;
    }

    public ChunkNibbleArray method_3944() {
        return this.field_4748;
    }

    public ChunkNibbleArray getBlockData() {
        return this.blockData;
    }

    public ChunkNibbleArray getBlockLight() {
        return this.blockLight;
    }

    public ChunkNibbleArray getSkyLight() {
        return this.skyLight;
    }

    public void setBlocks(byte[] var1) {
        this.blocks = var1;
    }

    public void method_3928(ChunkNibbleArray var1) {
        this.field_4748 = var1;
    }

    public void setBlockData(ChunkNibbleArray var1) {
        this.blockData = var1;
    }

    public void setBlockLight(ChunkNibbleArray var1) {
        this.blockLight = var1;
    }

    public void setSkyLight(ChunkNibbleArray var1) {
        this.skyLight = var1;
    }

    @Environment(EnvType.CLIENT)
    public ChunkNibbleArray method_3948() {
        this.field_4748 = new ChunkNibbleArray(this.blocks.length, 4);
        return this.field_4748;
    }
}

