package net.minecraft.server;

import net.minecraft.block.Block;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.JigsawBlock;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_36919255;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.GameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayerInteractionManager {
    private static final Logger f_31313393 = LogManager.getLogger();
    public ServerWorld world;
    public ServerPlayerEntity player;
    private GameMode gameMode = GameMode.NOT_SET;
    private boolean isMiningBlock;
    private int f_99704957;
    private BlockPos f_75934369 = BlockPos.ORIGIN;
    private int ticks;
    private boolean f_68406456;
    private BlockPos f_77828350 = BlockPos.ORIGIN;
    private int f_69885724;
    private int f_54666226 = -1;

    public ServerPlayerInteractionManager(ServerWorld serverWorld) {
        this.world = serverWorld;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        gameMode.apply(this.player.abilities);
        this.player.syncAbilities();
        this.player.server.getPlayerManager().sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action.UPDATE_GAME_MODE, this.player));
        this.world.m_82212843();
    }

    public GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isSurvival() {
        return this.gameMode.isSurvival();
    }

    public boolean isCreative() {
        return this.gameMode.isCreative();
    }

    public void setGameModeIfNotSet(GameMode gameMode) {
        if (this.gameMode == GameMode.NOT_SET) {
            this.gameMode = gameMode;
        }

        this.setGameMode(this.gameMode);
    }

    public void tick() {
        this.ticks++;
        if (this.f_68406456) {
            BlockState blockState = this.world.getBlockState(this.f_77828350);
            if (blockState.isAir()) {
                this.f_68406456 = false;
            } else {
                float f = this.m_89969984(blockState, this.f_77828350);
                if (f >= 1.0F) {
                    this.f_68406456 = false;
                    this.tryMineBlock(this.f_77828350);
                }
            }
        } else if (this.isMiningBlock) {
            BlockState blockState2 = this.world.getBlockState(this.f_75934369);
            if (blockState2.isAir()) {
                this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.f_75934369, -1);
                this.f_54666226 = -1;
                this.isMiningBlock = false;
            } else {
                this.m_89969984(blockState2, this.f_75934369);
            }
        }
    }

    private float m_89969984(BlockState blockState, BlockPos blockPos) {
        int i = this.ticks - this.f_69885724;
        float f = blockState.getMiningSpeed(this.player, this.player.world, blockPos) * (i + 1);
        int j = (int)(f * 10.0F);
        if (j != this.f_54666226) {
            this.world.updateBlockMiningProgress(this.player.getNetworkId(), blockPos, j);
            this.f_54666226 = j;
        }

        return f;
    }

    public void startMiningBlock(BlockPos blockPos, PlayerHandActionC2SPacket.Action action, Direction direction, int i) {
        double d = this.player.x - (blockPos.getX() + 0.5);
        double e = this.player.y - (blockPos.getY() + 0.5) + 1.5;
        double f = this.player.z - (blockPos.getZ() + 0.5);
        double g = d * d + e * e + f * f;
        if (g > 36.0) {
            this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, false));
        } else if (blockPos.getY() >= i) {
            this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, false));
        } else {
            if (action == PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK) {
                if (!this.world.canModify(this.player, blockPos)) {
                    this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, false));
                    return;
                }

                if (this.isCreative()) {
                    if (!this.world.extinguishFire(null, blockPos, direction)) {
                        this.m_71904187(blockPos, action);
                    } else {
                        this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, true));
                    }

                    return;
                }

                if (this.player.m_05915060(this.world, blockPos, this.gameMode)) {
                    this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, false));
                    return;
                }

                this.world.extinguishFire(null, blockPos, direction);
                this.f_99704957 = this.ticks;
                float h = 1.0F;
                BlockState blockState = this.world.getBlockState(blockPos);
                if (!blockState.isAir()) {
                    blockState.startMining(this.world, blockPos, this.player);
                    h = blockState.getMiningSpeed(this.player, this.player.world, blockPos);
                }

                if (!blockState.isAir() && h >= 1.0F) {
                    this.m_71904187(blockPos, action);
                } else {
                    this.isMiningBlock = true;
                    this.f_75934369 = blockPos;
                    int j = (int)(h * 10.0F);
                    this.world.updateBlockMiningProgress(this.player.getNetworkId(), blockPos, j);
                    this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, true));
                    this.f_54666226 = j;
                }
            } else if (action == PlayerHandActionC2SPacket.Action.STOP_DESTROY_BLOCK) {
                if (blockPos.equals(this.f_75934369)) {
                    int k = this.ticks - this.f_99704957;
                    BlockState blockState2 = this.world.getBlockState(blockPos);
                    if (!blockState2.isAir()) {
                        float l = blockState2.getMiningSpeed(this.player, this.player.world, blockPos) * (k + 1);
                        if (l >= 0.7F) {
                            this.isMiningBlock = false;
                            this.world.updateBlockMiningProgress(this.player.getNetworkId(), blockPos, -1);
                            this.m_71904187(blockPos, action);
                            return;
                        }

                        if (!this.f_68406456) {
                            this.isMiningBlock = false;
                            this.f_68406456 = true;
                            this.f_77828350 = blockPos;
                            this.f_69885724 = this.f_99704957;
                        }
                    }
                }

                this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, true));
            } else if (action == PlayerHandActionC2SPacket.Action.ABORT_DESTROY_BLOCK) {
                this.isMiningBlock = false;
                this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.f_75934369, -1);
                this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, true));
            }
        }
    }

    public void m_71904187(BlockPos blockPos, PlayerHandActionC2SPacket.Action action) {
        if (this.tryMineBlock(blockPos)) {
            this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, true));
        } else {
            this.player.networkHandler.sendPacket(new C_36919255(blockPos, this.world.getBlockState(blockPos), action, false));
        }
    }

    public boolean tryMineBlock(BlockPos blockPos) {
        BlockState blockState = this.world.getBlockState(blockPos);
        if (!this.player.getItemInMainHand().getItem().canMineBlock(blockState, this.world, blockPos, this.player)) {
            return false;
        }

        BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
        Block block = blockState.getBlock();
        if ((block instanceof CommandBlock || block instanceof StructureBlock || block instanceof JigsawBlock) && !this.player.canUseMasterBlocks()) {
            this.world.notifyBlockChanged(blockPos, blockState, blockState, 3);
            return false;
        }

        if (this.player.m_05915060(this.world, blockPos, this.gameMode)) {
            return false;
        }

        block.beforeMinedByPlayer(this.world, blockPos, blockState, this.player);
        boolean bl = this.world.removeBlock(blockPos, false);
        if (bl) {
            block.onBroken(this.world, blockPos, blockState);
        }

        if (this.isCreative()) {
            return true;
        }

        ItemStack itemStack = this.player.getItemInMainHand();
        boolean bl2 = this.player.canMineBlock(blockState);
        itemStack.mineBlock(this.world, blockState, blockPos, this.player);
        if (bl && bl2) {
            ItemStack itemStack2 = itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copy();
            block.afterMinedByPlayer(this.world, this.player, blockPos, blockState, blockEntity, itemStack2);
        }

        return true;
    }

    public InteractionResult useItem(PlayerEntity playerEntity, World world, ItemStack itemStack, InteractionHand interactionHand) {
        if (this.gameMode == GameMode.SPECTATOR) {
            return InteractionResult.PASS;
        }

        if (playerEntity.getItemCooldownManager().isCoolingDown(itemStack.getItem())) {
            return InteractionResult.PASS;
        }

        int i = itemStack.getSize();
        int j = itemStack.getDamage();
        InteractionResultHolder<ItemStack> interactionResultHolder = itemStack.startUsing(world, playerEntity, interactionHand);
        ItemStack itemStack2 = interactionResultHolder.getObject();
        if (itemStack2 == itemStack && itemStack2.getSize() == i && itemStack2.getUseDuration() <= 0 && itemStack2.getDamage() == j) {
            return interactionResultHolder.getResult();
        }

        if (interactionResultHolder.getResult() == InteractionResult.FAIL && itemStack2.getUseDuration() > 0 && !playerEntity.isUsingItem()) {
            return interactionResultHolder.getResult();
        }

        playerEntity.setItemInHand(interactionHand, itemStack2);
        if (this.isCreative()) {
            itemStack2.setSize(i);
            if (itemStack2.isDamageable()) {
                itemStack2.setDamage(j);
            }
        }

        if (itemStack2.isEmpty()) {
            playerEntity.setItemInHand(interactionHand, ItemStack.EMPTY);
        }

        if (!playerEntity.isUsingItem()) {
            ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
        }

        return interactionResultHolder.getResult();
    }

    public InteractionResult useBlock(
        PlayerEntity playerEntity, World world, ItemStack itemStack, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        BlockPos blockPos = blockHitResult.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (this.gameMode == GameMode.SPECTATOR) {
            NamedMenuProvider namedMenuProvider = blockState.m_35083504(world, blockPos);
            if (namedMenuProvider != null) {
                playerEntity.m_82890790(namedMenuProvider);
                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.PASS;
            }
        } else {
            boolean bl = !playerEntity.getItemInMainHand().isEmpty() || !playerEntity.getItemInOffHand().isEmpty();
            boolean bl2 = playerEntity.isSneaking() && bl;
            if (!bl2 && blockState.use(world, playerEntity, interactionHand, blockHitResult)) {
                return InteractionResult.SUCCESS;
            }

            if (!itemStack.isEmpty() && !playerEntity.getItemCooldownManager().isCoolingDown(itemStack.getItem())) {
                ItemUseContext itemUseContext = new ItemUseContext(playerEntity, interactionHand, blockHitResult);
                if (this.isCreative()) {
                    int i = itemStack.getSize();
                    InteractionResult interactionResult = itemStack.useOn(itemUseContext);
                    itemStack.setSize(i);
                    return interactionResult;
                } else {
                    return itemStack.useOn(itemUseContext);
                }
            } else {
                return InteractionResult.PASS;
            }
        }
    }

    public void setWorld(ServerWorld serverWorld) {
        this.world = serverWorld;
    }
}

