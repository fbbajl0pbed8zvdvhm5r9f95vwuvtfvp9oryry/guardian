package net.minecraft.server;

import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class ServerPlayerInteractionManager {
    public World world;
    public ServerPlayerEntity player;
    private GameMode gameMode = GameMode.NOT_SET;
    private boolean isMiningBlock;
    private int miningStartTime;
    private BlockPos target = BlockPos.ORIGIN;
    private int ticks;
    private boolean wasMiningBlock;
    private BlockPos prevTarget = BlockPos.ORIGIN;
    private int prevMiningStartTime;
    private int prevMiningProgress = -1;

    public ServerPlayerInteractionManager(World world) {
        this.world = world;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        gameMode.apply(this.player.abilities);
        if (gameMode == GameMode.ADVENTURE) {
            this.player.getRecipeBook().m_04948169(this.player);
        }

        this.player.syncAbilities();
        this.player.server.getPlayerManager().sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action.UPDATE_GAME_MODE, this.player));
        this.world.updatePlayersSleepingStatus();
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
        if (this.wasMiningBlock) {
            int i = this.ticks - this.prevMiningStartTime;
            BlockState blockState = this.world.getBlockState(this.prevTarget);
            Block block = blockState.getBlock();
            if (blockState.getMaterial() == Material.AIR) {
                this.wasMiningBlock = false;
            } else {
                float f = blockState.getMiningSpeed(this.player, this.player.world, this.prevTarget) * (i + 1);
                int j = (int)(f * 10.0F);
                if (j != this.prevMiningProgress) {
                    this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.prevTarget, j);
                    this.prevMiningProgress = j;
                }

                if (f >= 1.0F) {
                    this.wasMiningBlock = false;
                    this.tryMineBlock(this.prevTarget);
                }
            }
        } else if (this.isMiningBlock) {
            BlockState blockState2 = this.world.getBlockState(this.target);
            Block block2 = blockState2.getBlock();
            if (blockState2.getMaterial() == Material.AIR) {
                this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.target, -1);
                this.prevMiningProgress = -1;
                this.isMiningBlock = false;
            } else {
                int k = this.ticks - this.miningStartTime;
                float g = blockState2.getMiningSpeed(this.player, this.player.world, this.prevTarget) * (k + 1);
                int l = (int)(g * 10.0F);
                if (l != this.prevMiningProgress) {
                    this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.target, l);
                    this.prevMiningProgress = l;
                }
            }
        }
    }

    public void startMiningBlock(BlockPos blockPos, Direction direction) {
        if (this.isCreative()) {
            if (!this.world.extinguishFire(null, blockPos, direction)) {
                this.tryMineBlock(blockPos);
            }
        } else {
            BlockState blockState = this.world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (this.gameMode.restrictsWorldModification()) {
                if (this.gameMode == GameMode.SPECTATOR) {
                    return;
                }

                if (!this.player.canModifyWorld()) {
                    ItemStack itemStack = this.player.getItemInMainHand();
                    if (itemStack.isEmpty()) {
                        return;
                    }

                    if (!itemStack.hasMineBlockOverride(block)) {
                        return;
                    }
                }
            }

            this.world.extinguishFire(null, blockPos, direction);
            this.miningStartTime = this.ticks;
            float f = 1.0F;
            if (blockState.getMaterial() != Material.AIR) {
                block.startMining(this.world, blockPos, this.player);
                f = blockState.getMiningSpeed(this.player, this.player.world, blockPos);
            }

            if (blockState.getMaterial() != Material.AIR && f >= 1.0F) {
                this.tryMineBlock(blockPos);
            } else {
                this.isMiningBlock = true;
                this.target = blockPos;
                int i = (int)(f * 10.0F);
                this.world.updateBlockMiningProgress(this.player.getNetworkId(), blockPos, i);
                this.prevMiningProgress = i;
            }
        }
    }

    public void finishMiningBlock(BlockPos blockPos) {
        if (blockPos.equals(this.target)) {
            int i = this.ticks - this.miningStartTime;
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getMaterial() != Material.AIR) {
                float f = blockState.getMiningSpeed(this.player, this.player.world, blockPos) * (i + 1);
                if (f >= 0.7F) {
                    this.isMiningBlock = false;
                    this.world.updateBlockMiningProgress(this.player.getNetworkId(), blockPos, -1);
                    this.tryMineBlock(blockPos);
                } else if (!this.wasMiningBlock) {
                    this.isMiningBlock = false;
                    this.wasMiningBlock = true;
                    this.prevTarget = blockPos;
                    this.prevMiningStartTime = this.miningStartTime;
                }
            }
        }
    }

    public void stopMiningBlock() {
        this.isMiningBlock = false;
        this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.target, -1);
    }

    private boolean mineBlock(BlockPos blockPos) {
        BlockState blockState = this.world.getBlockState(blockPos);
        blockState.getBlock().beforeMinedByPlayer(this.world, blockPos, blockState, this.player);
        boolean bl = this.world.removeBlock(blockPos);
        if (bl) {
            blockState.getBlock().onBroken(this.world, blockPos, blockState);
        }

        return bl;
    }

    public boolean tryMineBlock(BlockPos blockPos) {
        if (this.gameMode.isCreative() && !this.player.getItemInMainHand().isEmpty() && this.player.getItemInMainHand().getItem() instanceof SwordItem) {
            return false;
        }

        BlockState blockState = this.world.getBlockState(blockPos);
        BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
        Block block = blockState.getBlock();
        if ((block instanceof CommandBlock || block instanceof StructureBlock) && !this.player.canUseMasterBlocks()) {
            this.world.notifyBlockChanged(blockPos, blockState, blockState, 3);
            return false;
        }

        if (this.gameMode.restrictsWorldModification()) {
            if (this.gameMode == GameMode.SPECTATOR) {
                return false;
            }

            if (!this.player.canModifyWorld()) {
                ItemStack itemStack = this.player.getItemInMainHand();
                if (itemStack.isEmpty()) {
                    return false;
                }

                if (!itemStack.hasMineBlockOverride(block)) {
                    return false;
                }
            }
        }

        this.world.doEvent(this.player, 2001, blockPos, Block.serialize(blockState));
        boolean bl = this.mineBlock(blockPos);
        if (this.isCreative()) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(this.world, blockPos));
        } else {
            ItemStack itemStack2 = this.player.getItemInMainHand();
            ItemStack itemStack3 = itemStack2.isEmpty() ? ItemStack.EMPTY : itemStack2.copy();
            boolean bl2 = this.player.canMineBlock(blockState);
            if (!itemStack2.isEmpty()) {
                itemStack2.mineBlock(this.world, blockState, blockPos, this.player);
            }

            if (bl && bl2) {
                blockState.getBlock().afterMinedByPlayer(this.world, this.player, blockPos, blockState, blockEntity, itemStack3);
            }
        }

        return bl;
    }

    public InteractionResult useItem(PlayerEntity playerEntity, World world, ItemStack itemStack, InteractionHand interactionHand) {
        if (this.gameMode == GameMode.SPECTATOR) {
            return InteractionResult.PASS;
        }

        if (playerEntity.getItemCooldownManager().isCoolingDown(itemStack.getItem())) {
            return InteractionResult.PASS;
        }

        int i = itemStack.getSize();
        int j = itemStack.getMetadata();
        InteractionResultHolder<ItemStack> interactionResultHolder = itemStack.startUsing(world, playerEntity, interactionHand);
        ItemStack itemStack2 = interactionResultHolder.getObject();
        if (itemStack2 == itemStack && itemStack2.getSize() == i && itemStack2.getUseDuration() <= 0 && itemStack2.getMetadata() == j) {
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
        PlayerEntity playerEntity,
        World world,
        ItemStack itemStack,
        InteractionHand interactionHand,
        BlockPos blockPos,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (this.gameMode == GameMode.SPECTATOR) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof LockableMenuProvider) {
                Block block = world.getBlockState(blockPos).getBlock();
                LockableMenuProvider lockableMenuProvider = (LockableMenuProvider)blockEntity;
                if (lockableMenuProvider instanceof ChestBlockEntity && block instanceof ChestBlock) {
                    lockableMenuProvider = ((ChestBlock)block).getMenuProvider(world, blockPos);
                }

                if (lockableMenuProvider != null) {
                    playerEntity.openChestMenu(lockableMenuProvider);
                    return InteractionResult.SUCCESS;
                }
            } else if (blockEntity instanceof Inventory) {
                playerEntity.openChestMenu((Inventory)blockEntity);
                return InteractionResult.SUCCESS;
            }

            return InteractionResult.PASS;
        } else {
            if (!playerEntity.isSneaking() || playerEntity.getItemInMainHand().isEmpty() && playerEntity.getItemInOffHand().isEmpty()) {
                BlockState blockState = world.getBlockState(blockPos);
                if (blockState.getBlock().use(world, blockPos, blockState, playerEntity, interactionHand, direction, f, g, h)) {
                    return InteractionResult.SUCCESS;
                }
            }

            if (itemStack.isEmpty()) {
                return InteractionResult.PASS;
            }

            if (playerEntity.getItemCooldownManager().isCoolingDown(itemStack.getItem())) {
                return InteractionResult.PASS;
            }

            if (itemStack.getItem() instanceof BlockItem && !playerEntity.canUseMasterBlocks()) {
                Block block2 = ((BlockItem)itemStack.getItem()).getBlock();
                if (block2 instanceof CommandBlock || block2 instanceof StructureBlock) {
                    return InteractionResult.FAIL;
                }
            }

            if (this.isCreative()) {
                int i = itemStack.getMetadata();
                int j = itemStack.getSize();
                InteractionResult interactionResult = itemStack.useOn(playerEntity, world, blockPos, interactionHand, direction, f, g, h);
                itemStack.setDamage(i);
                itemStack.setSize(j);
                return interactionResult;
            } else {
                return itemStack.useOn(playerEntity, world, blockPos, interactionHand, direction, f, g, h);
            }
        }
    }

    public void setWorld(ServerWorld serverWorld) {
        this.world = serverWorld;
    }
}

