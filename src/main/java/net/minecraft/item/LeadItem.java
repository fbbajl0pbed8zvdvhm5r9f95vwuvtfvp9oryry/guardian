package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class LeadItem extends Item {
    public LeadItem() {
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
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
        Block block = world.getBlockState(blockPos).getBlock();
        if (!(block instanceof FenceBlock)) {
            return InteractionResult.PASS;
        }

        if (!world.isClient) {
            attachLead(playerEntity, world, blockPos);
        }

        return InteractionResult.SUCCESS;
    }

    public static boolean attachLead(PlayerEntity playerEntity, World world, BlockPos blockPos) {
        LeadKnotEntity leadKnotEntity = LeadKnotEntity.getOrCreate(world, blockPos);
        boolean bl = false;
        double d = 7.0;
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();

        for (MobEntity mobEntity : world.getEntitiesOfType(MobEntity.class, new Box(i - 7.0, j - 7.0, k - 7.0, i + 7.0, j + 7.0, k + 7.0))) {
            if (mobEntity.isLeashed() && mobEntity.getLeashHolder() == playerEntity) {
                if (leadKnotEntity == null) {
                    leadKnotEntity = LeadKnotEntity.attatch(world, blockPos);
                }

                mobEntity.attachLeash(leadKnotEntity, true);
                bl = true;
            }
        }

        return bl;
    }
}

