package net.minecraft.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BrewingStandBlock extends BlockWithBlockEntity {
    public static final BooleanProperty[] HAS_BOTTLE = new BooleanProperty[]{
        BooleanProperty.of("has_bottle_0"), BooleanProperty.of("has_bottle_1"), BooleanProperty.of("has_bottle_2")
    };
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    protected static final Box COLLISION_SHAPE = new Box(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);

    public BrewingStandBlock() {
        super(Material.IRON);
        this.setDefaultState(this.stateDefinition.any().set(HAS_BOTTLE[0], false).set(HAS_BOTTLE[1], false).set(HAS_BOTTLE[2], false));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getName() {
        return I18n.translate("item.brewingStand.name");
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new BrewingStandBlockEntity();
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        addCollision(blockPos, box, list, COLLISION_SHAPE);
        addCollision(blockPos, box, list, SHAPE);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BrewingStandBlockEntity) {
            playerEntity.openChestMenu((BrewingStandBlockEntity)blockEntity);
            playerEntity.incrementStat(Stats.BREWING_STAND_INTERACTIONS);
        }

        return true;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof BrewingStandBlockEntity) {
                ((BrewingStandBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        double d = blockPos.getX() + 0.4F + random.nextFloat() * 0.2F;
        double e = blockPos.getY() + 0.7F + random.nextFloat() * 0.3F;
        double f = blockPos.getZ() + 0.4F + random.nextFloat() * 0.2F;
        world.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BrewingStandBlockEntity) {
            InventoryUtils.dropItems(world, blockPos, (BrewingStandBlockEntity)blockEntity);
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.BREWING_STAND;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.BREWING_STAND);
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal(world.getBlockEntity(blockPos));
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState();

        for (int j = 0; j < 3; j++) {
            blockState = blockState.set(HAS_BOTTLE[j], (i & 1 << j) > 0);
        }

        return blockState;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;

        for (int j = 0; j < 3; j++) {
            if (blockState.get(HAS_BOTTLE[j])) {
                i |= 1 << j;
            }
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HAS_BOTTLE[0], HAS_BOTTLE[1], HAS_BOTTLE[2]);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

