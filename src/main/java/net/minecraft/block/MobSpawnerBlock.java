package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class MobSpawnerBlock extends BlockWithBlockEntity {
    protected MobSpawnerBlock() {
        super(Material.STONE);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new MobSpawnerBlockEntity();
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.dropItems(var1, var2, var3, var4, var5, var6, var7);
        int var8 = 15 + var1.random.nextInt(15) + var1.random.nextInt(15);
        this.dropXp(var1, var2, var3, var4, var8);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Item.byId(0);
    }
}

