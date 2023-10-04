package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class SignBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED;
    protected static final float AABB_OFFSET = 4.0F;
    protected static final VoxelShape SHAPE;
    private final WoodType type;

    protected SignBlock(WoodType woodType, BlockBehaviour.Properties properties) {
        super(properties);
        this.type = woodType;
    }

    protected abstract MapCodec<? extends SignBlock> codec();

    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
        if ((Boolean)blockState.getValue(WATERLOGGED)) {
            levelAccessor.scheduleTick(blockPos, (Fluid)Fluids.WATER, Fluids.WATER.getTickDelay(levelAccessor));
        }

        return super.updateShape(blockState, direction, blockState2, levelAccessor, blockPos, blockPos2);
    }

    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPE;
    }

    public boolean isPossibleToRespawnInThis(BlockState blockState) {
        return true;
    }

    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new SignBlockEntity(blockPos, blockState);
    }

    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        Item item = itemStack.getItem();
        Item var11 = itemStack.getItem();
        SignApplicator var10000;
        if (var11 instanceof SignApplicator signApplicator) {
            var10000 = signApplicator;
        } else {
            var10000 = null;
        }

        SignApplicator signApplicator2 = var10000;
        boolean bl = signApplicator2 != null && player.mayBuild();
        BlockEntity var12 = level.getBlockEntity(blockPos);
        if (var12 instanceof SignBlockEntity signBlockEntity) {
            if (!level.isClientSide) {
                boolean bl2 = signBlockEntity.isFacingFrontText(player);
                SignText signText = signBlockEntity.getText(bl2);
                boolean bl3 = signBlockEntity.executeClickCommandsIfPresent(player, level, blockPos, bl2);
                if (signBlockEntity.isWaxed()) {
                    level.playSound((Player)null, signBlockEntity.getBlockPos(), SoundEvents.WAXED_SIGN_INTERACT_FAIL, SoundSource.BLOCKS);
                    return this.getInteractionResult(bl);
                } else if (bl && !this.otherPlayerIsEditingSign(player, signBlockEntity) && signApplicator2.canApplyToSign(signText, player) && signApplicator2.tryApplyToSign(level, signBlockEntity, bl2, player)) {
                    if (!player.isCreative()) {
                        itemStack.shrink(1);
                    }

                    level.gameEvent(GameEvent.BLOCK_CHANGE, signBlockEntity.getBlockPos(), GameEvent.Context.of(player, signBlockEntity.getBlockState()));
                    player.awardStat(Stats.ITEM_USED.get(item));
                    return InteractionResult.SUCCESS;
                } else if (bl3) {
                    return InteractionResult.SUCCESS;
                } else if (!this.otherPlayerIsEditingSign(player, signBlockEntity) && player.mayBuild() && this.hasEditableText(player, signBlockEntity, bl2)) {
                    this.openTextEdit(player, signBlockEntity, bl2);
                    return this.getInteractionResult(bl);
                } else {
                    return InteractionResult.PASS;
                }
            } else {
                return !bl && !signBlockEntity.isWaxed() ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
            }
        } else {
            return InteractionResult.PASS;
        }
    }

    private InteractionResult getInteractionResult(boolean bl) {
        return bl ? InteractionResult.PASS : InteractionResult.SUCCESS;
    }

    private boolean hasEditableText(Player player, SignBlockEntity signBlockEntity, boolean bl) {
        SignText signText = signBlockEntity.getText(bl);
        return Arrays.stream(signText.getMessages(player.isTextFilteringEnabled())).allMatch((component) -> {
            return component.equals(CommonComponents.EMPTY) || component.getContents() instanceof PlainTextContents;
        });
    }

    public abstract float getYRotationDegrees(BlockState var1);

    public Vec3 getSignHitboxCenterPosition(BlockState blockState) {
        return new Vec3(0.5, 0.5, 0.5);
    }

    public FluidState getFluidState(BlockState blockState) {
        return (Boolean)blockState.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(blockState);
    }

    public WoodType type() {
        return this.type;
    }

    public static WoodType getWoodType(Block block) {
        WoodType woodType2;
        if (block instanceof SignBlock) {
            woodType2 = ((SignBlock)block).type();
        } else {
            woodType2 = WoodType.OAK;
        }

        return woodType2;
    }

    public void openTextEdit(Player player, SignBlockEntity signBlockEntity, boolean bl) {
        signBlockEntity.setAllowedPlayerEditor(player.getUUID());
        player.openTextEdit(signBlockEntity, bl);
    }

    private boolean otherPlayerIsEditingSign(Player player, SignBlockEntity signBlockEntity) {
        UUID uUID = signBlockEntity.getPlayerWhoMayEdit();
        return uUID != null && !uUID.equals(player.getUUID());
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, BlockEntityType.SIGN, SignBlockEntity::tick);
    }

    static {
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
    }
}

