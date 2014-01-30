package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BarrierBlock extends Block {
    protected BarrierBlock() {
        super(Material.BARRIER);
        this.setUnbreakable();
        this.setBlastResistance(6000001.0F);
        this.disableStats();
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getItemSpriteName() {
        return "barrier";
    }
}

