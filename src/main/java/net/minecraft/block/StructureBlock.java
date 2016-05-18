package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class StructureBlock extends BlockWithBlockEntity {
    public static final EnumProperty<StructureBlockEntity.Mode> MODE = EnumProperty.of("mode", StructureBlockEntity.Mode.class);

    public StructureBlock() {
        super(Material.IRON, MapColor.LIGHT_GRAY);
        this.setDefaultState(this.stateDefinition.any());
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new StructureBlockEntity();
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        @Nullable ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof StructureBlockEntity ? ((StructureBlockEntity)blockEntity).use(playerEntity) : false;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof StructureBlockEntity) {
                StructureBlockEntity structureBlockEntity = (StructureBlockEntity)blockEntity;
                structureBlockEntity.setAuthor(livingEntity);
            }
        }
    }

    @Nullable
    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return super.getPickItem(world, blockPos, blockState);
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(MODE, StructureBlockEntity.Mode.DATA);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(MODE, StructureBlockEntity.Mode.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(MODE).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, MODE);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof StructureBlockEntity) {
                StructureBlockEntity structureBlockEntity = (StructureBlockEntity)blockEntity;
                boolean bl = world.hasNeighborSignal(blockPos);
                boolean bl2 = structureBlockEntity.isPowered();
                if (bl && !bl2) {
                    structureBlockEntity.setPowered(true);
                    this.activate(structureBlockEntity);
                } else if (!bl && bl2) {
                    structureBlockEntity.setPowered(false);
                }
            }
        }
    }

    private void activate(StructureBlockEntity structureBlockEntity) {
        switch (structureBlockEntity.getMode()) {
            case SAVE:
                structureBlockEntity.saveStructure(false);
                break;
            case LOAD:
                structureBlockEntity.loadStructure(false);
                break;
            case CORNER:
                structureBlockEntity.unloadStructure();
            case DATA:
        }
    }
}

