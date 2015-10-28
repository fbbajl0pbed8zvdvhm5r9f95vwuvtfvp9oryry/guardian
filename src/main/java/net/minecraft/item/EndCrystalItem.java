package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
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

