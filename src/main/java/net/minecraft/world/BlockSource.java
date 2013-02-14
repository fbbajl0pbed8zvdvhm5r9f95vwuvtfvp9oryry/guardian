package net.minecraft.world;

import net.minecraft.block.entity.BlockEntity;

public class BlockSource implements IBlockSource {
    private final World world;
    private final int x;
    private final int y;
    private final int z;

    public BlockSource(World var1, int var2, int var3, int var4) {
        this.world = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public double getX() {
        return this.x + 0.5;
    }

    @Override
    public double getY() {
        return this.y + 0.5;
    }

    @Override
    public double getZ() {
        return this.z + 0.5;
    }

    @Override
    public int getBlockX() {
        return this.x;
    }

    @Override
    public int getBlockY() {
        return this.y;
    }

    @Override
    public int getBlockZ() {
        return this.z;
    }

    @Override
    public int getBlockMetadata() {
        return this.world.getBlockMetadata(this.x, this.y, this.z);
    }

    @Override
    public <T extends BlockEntity> T getBlockEntity() {
        return (T)this.world.getBlockEntity(this.x, this.y, this.z);
    }
}

