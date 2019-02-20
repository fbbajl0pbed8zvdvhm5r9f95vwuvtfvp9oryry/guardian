package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.predicate.MaterialPredicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class WitherFloorSkullBlock extends FloorSkullBlock {
    private static BlockPattern pattern;
    private static BlockPattern basePattern;

    protected WitherFloorSkullBlock(Block.Properties properties) {
        super(FloorSkullBlock.Types.WITHER_SKELETON, properties);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        super.onPlaced(world, blockPos, blockState, livingEntity, itemStack);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof SkullBlockEntity) {
            trySpawn(world, blockPos, (SkullBlockEntity)blockEntity);
        }
    }

    public static void trySpawn(World world, BlockPos blockPos, SkullBlockEntity skullBlockEntity) {
        if (!world.isClient) {
            Block block = skullBlockEntity.getBlockState().getBlock();
            boolean bl = block == Blocks.WITHER_SKELETON_SKULL || block == Blocks.WITHER_SKELETON_WALL_SKULL;
            if (bl && blockPos.getY() >= 2 && world.getDifficulty() != Difficulty.PEACEFUL) {
                BlockPattern blockPattern = getPattern();
                BlockPattern.Match match = blockPattern.find(world, blockPos);
                if (match != null) {
                    for (int i = 0; i < blockPattern.getHeight(); i++) {
                        for (int j = 0; j < blockPattern.getWidth(); j++) {
                            world.setBlockState(match.getBlock(i, j, 0).getPos(), Blocks.AIR.defaultState(), 2);
                        }
                    }

                    BlockPos blockPos2 = match.getBlock(1, 0, 0).getPos();
                    WitherEntity witherEntity = EntityType.WITCHER.create(world);
                    BlockPos blockPos3 = match.getBlock(1, 2, 0).getPos();
                    witherEntity.setPositionAndAngles(
                        blockPos3.getX() + 0.5,
                        blockPos3.getY() + 0.55,
                        blockPos3.getZ() + 0.5,
                        match.getForward().getAxis() == Direction.Axis.X ? 0.0F : 90.0F,
                        0.0F
                    );
                    witherEntity.bodyYaw = match.getForward().getAxis() == Direction.Axis.X ? 0.0F : 90.0F;
                    witherEntity.onSummoned();

                    for (ServerPlayerEntity serverPlayerEntity : world.m_64906942(ServerPlayerEntity.class, witherEntity.getShape().expand(50.0))) {
                        CriterionTriggers.SUMMONED_ENTITY.run(serverPlayerEntity, witherEntity);
                    }

                    world.addEntity(witherEntity);

                    for (int k = 0; k < 120; k++) {
                        world.addParticle(
                            ParticleTypes.ITEM_SNOWBALL,
                            blockPos2.getX() + world.random.nextDouble(),
                            blockPos2.getY() - 2 + world.random.nextDouble() * 3.9,
                            blockPos2.getZ() + world.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    for (int l = 0; l < blockPattern.getHeight(); l++) {
                        for (int m = 0; m < blockPattern.getWidth(); m++) {
                            world.onBlockChanged(match.getBlock(l, m, 0).getPos(), Blocks.AIR);
                        }
                    }
                }
            }
        }
    }

    public static boolean canSpawn(World world, BlockPos blockPos, ItemStack itemStack) {
        return itemStack.getItem() == Items.WITHER_SKELETON_SKULL && blockPos.getY() >= 2 && world.getDifficulty() != Difficulty.PEACEFUL && !world.isClient
            ? getBasePattern().find(world, blockPos) != null
            : false;
    }

    protected static BlockPattern getPattern() {
        if (pattern == null) {
            pattern = BlockPatternBuilder.start()
                .aisle("^^^", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SOUL_SAND)))
                .with(
                    '^',
                    BlockPointer.hasState(BlockStatePredicate.of(Blocks.WITHER_SKELETON_SKULL).or(BlockStatePredicate.of(Blocks.WITHER_SKELETON_WALL_SKULL)))
                )
                .with('~', BlockPointer.hasState(MaterialPredicate.of(Material.AIR)))
                .build();
        }

        return pattern;
    }

    protected static BlockPattern getBasePattern() {
        if (basePattern == null) {
            basePattern = BlockPatternBuilder.start()
                .aisle("   ", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SOUL_SAND)))
                .with('~', BlockPointer.hasState(MaterialPredicate.of(Material.AIR)))
                .build();
        }

        return basePattern;
    }
}

