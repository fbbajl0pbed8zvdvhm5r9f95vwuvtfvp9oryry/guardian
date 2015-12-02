package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.end.DragonFight;

public class EndCrystalItem extends Item {
    public EndCrystalItem() {
        this.setKey("end_crystal");
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() != Blocks.OBSIDIAN && blockState.getBlock() != Blocks.BEDROCK) {
            return InteractionResult.FAIL;
        }

        BlockPos blockPos2 = blockPos.up();
        if (!playerEntity.canUseItemOn(blockPos2, direction, itemStack)) {
            return InteractionResult.FAIL;
        }

        BlockPos blockPos3 = blockPos2.up();
        boolean bl = !world.isAir(blockPos2) && !world.getBlockState(blockPos2).getBlock().canBeReplaced(world, blockPos2);
        bl |= !world.isAir(blockPos3) && !world.getBlockState(blockPos3).getBlock().canBeReplaced(world, blockPos3);
        if (bl) {
            return InteractionResult.FAIL;
        }

        double d = blockPos2.getX();
        double e = blockPos2.getY();
        double i = blockPos2.getZ();
        List<Entity> list = world.getEntities(null, new Box(d, e, i, d + 1.0, e + 2.0, i + 1.0));
        if (!list.isEmpty()) {
            return InteractionResult.FAIL;
        }

        if (!world.isClient) {
            EnderCrystalEntity enderCrystalEntity = new EnderCrystalEntity(world, blockPos.getX() + 0.5F, blockPos.getY() + 1, blockPos.getZ() + 0.5F);
            enderCrystalEntity.setShowBottom(false);
            world.addEntity(enderCrystalEntity);
            if (world.dimension instanceof TheEndDimension) {
                DragonFight dragonFight = ((TheEndDimension)world.dimension).getDragonFight();
                dragonFight.respawnDragon();
            }
        }

        itemStack.size--;
        return InteractionResult.SUCCESS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }
}

