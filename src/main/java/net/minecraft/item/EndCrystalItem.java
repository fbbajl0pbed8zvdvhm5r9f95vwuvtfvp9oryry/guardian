package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.end.DragonFight;

public class EndCrystalItem extends Item {
    public EndCrystalItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() != Blocks.OBSIDIAN && blockState.getBlock() != Blocks.BEDROCK) {
            return InteractionResult.FAIL;
        }

        BlockPos blockPos2 = blockPos.up();
        if (!world.isAir(blockPos2)) {
            return InteractionResult.FAIL;
        }

        double d = blockPos2.getX();
        double e = blockPos2.getY();
        double f = blockPos2.getZ();
        List<Entity> list = world.getEntities(null, new Box(d, e, f, d + 1.0, e + 2.0, f + 1.0));
        if (!list.isEmpty()) {
            return InteractionResult.FAIL;
        }

        if (!world.isClient) {
            EnderCrystalEntity enderCrystalEntity = new EnderCrystalEntity(world, d + 0.5, e, f + 0.5);
            enderCrystalEntity.setShowBottom(false);
            world.addEntity(enderCrystalEntity);
            if (world.dimension instanceof TheEndDimension) {
                DragonFight dragonFight = ((TheEndDimension)world.dimension).getDragonFight();
                dragonFight.respawnDragon();
            }
        }

        itemUseContext.getItem().decrease(1);
        return InteractionResult.SUCCESS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }
}

