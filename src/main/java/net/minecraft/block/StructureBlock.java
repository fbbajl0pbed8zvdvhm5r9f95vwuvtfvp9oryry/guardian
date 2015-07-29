package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.StructureManager;

public class StructureBlock extends BlockWithBlockEntity {
    public static final EnumProperty<StructureBlockEntity.Mode> MODE = EnumProperty.of("mode", StructureBlockEntity.Mode.class);
    private final StructureManager f_05986340 = new StructureManager();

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
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return false;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(MODE, StructureBlockEntity.Mode.DATA);
    }

    public StructureManager m_90660075() {
        return this.f_05986340;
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
}

