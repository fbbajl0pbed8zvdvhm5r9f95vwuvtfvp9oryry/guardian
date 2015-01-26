package net.minecraft.server;

import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

public class ServerPlayerInteractionManager {
    public World world;
    public ServerPlayerEntity player;
    private WorldSettings.GameMode gameMode = WorldSettings.GameMode.NOT_SET;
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

    public void setGameMode(WorldSettings.GameMode gameMode) {
        this.gameMode = gameMode;
        gameMode.apply(this.player.abilities);
        this.player.syncAbilities();
        this.player.server.getPlayerManager().sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket.Action.UPDATE_GAME_MODE, this.player));
    }

    public WorldSettings.GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isSurvival() {
        return this.gameMode.isSurvival();
    }

    public boolean isCreative() {
        return this.gameMode.isCreative();
    }

    public void setGameModeIfNotSet(WorldSettings.GameMode gameMode) {
        if (this.gameMode == WorldSettings.GameMode.NOT_SET) {
            this.gameMode = gameMode;
        }

        this.setGameMode(this.gameMode);
    }

    public void tick() {
        this.ticks++;
        if (this.wasMiningBlock) {
            int i = this.ticks - this.prevMiningStartTime;
            Block block = this.world.getBlockState(this.prevTarget).getBlock();
            if (block.getMaterial() == Material.AIR) {
                this.wasMiningBlock = false;
            } else {
                float f = block.getMiningSpeed(this.player, this.player.world, this.prevTarget) * (i + 1);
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
            Block block2 = this.world.getBlockState(this.target).getBlock();
            if (block2.getMaterial() == Material.AIR) {
                this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.target, -1);
                this.prevMiningProgress = -1;
                this.isMiningBlock = false;
            } else {
                int k = this.ticks - this.miningStartTime;
                float g = block2.getMiningSpeed(this.player, this.player.world, this.prevTarget) * (k + 1);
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
            Block block = this.world.getBlockState(blockPos).getBlock();
            if (this.gameMode.restrictsWorldModification()) {
                if (this.gameMode == WorldSettings.GameMode.SPECTATOR) {
                    return;
                }

                if (!this.player.canModifyWorld()) {
                    ItemStack itemStack = this.player.getItemInHand();
                    if (itemStack == null) {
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
            if (block.getMaterial() != Material.AIR) {
                block.startMining(this.world, blockPos, this.player);
                f = block.getMiningSpeed(this.player, this.player.world, blockPos);
            }

            if (block.getMaterial() != Material.AIR && f >= 1.0F) {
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
            Block block = this.world.getBlockState(blockPos).getBlock();
            if (block.getMaterial() != Material.AIR) {
                float f = block.getMiningSpeed(this.player, this.player.world, blockPos) * (i + 1);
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
        if (this.gameMode.isCreative() && this.player.getDisplayItemInHand() != null && this.player.getDisplayItemInHand().getItem() instanceof SwordItem) {
            return false;
        }

        BlockState blockState = this.world.getBlockState(blockPos);
        BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
        if (this.gameMode.restrictsWorldModification()) {
            if (this.gameMode == WorldSettings.GameMode.SPECTATOR) {
                return false;
            }

            if (!this.player.canModifyWorld()) {
                ItemStack itemStack = this.player.getItemInHand();
                if (itemStack == null) {
                    return false;
                }

                if (!itemStack.hasMineBlockOverride(blockState.getBlock())) {
                    return false;
                }
            }
        }

        this.world.doEvent(this.player, 2001, blockPos, Block.serialize(blockState));
        boolean bl = this.mineBlock(blockPos);
        if (this.isCreative()) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(this.world, blockPos));
        } else {
            ItemStack itemStack2 = this.player.getItemInHand();
            boolean bl2 = this.player.canMineBlock(blockState.getBlock());
            if (itemStack2 != null) {
                itemStack2.mineBlock(this.world, blockState.getBlock(), blockPos, this.player);
                if (itemStack2.size == 0) {
                    this.player.clearItemInHand();
                }
            }

            if (bl && bl2) {
                blockState.getBlock().afterMinedByPlayer(this.world, this.player, blockPos, blockState, blockEntity);
            }
        }

        return bl;
    }

    public boolean useItem(PlayerEntity playerEntity, World world, ItemStack itemStack) {
        if (this.gameMode == WorldSettings.GameMode.SPECTATOR) {
            return false;
        }

        int i = itemStack.size;
        int j = itemStack.getMetadata();
        ItemStack itemStack2 = itemStack.startUsing(world, playerEntity);
        if (itemStack2 != itemStack || itemStack2 != null && (itemStack2.size != i || itemStack2.getUseDuration() > 0 || itemStack2.getMetadata() != j)) {
            playerEntity.inventory.items[playerEntity.inventory.selectedSlot] = itemStack2;
            if (this.isCreative()) {
                itemStack2.size = i;
                if (itemStack2.isDamageable()) {
                    itemStack2.setDamage(j);
                }
            }

            if (itemStack2.size == 0) {
                playerEntity.inventory.items[playerEntity.inventory.selectedSlot] = null;
            }

            if (!playerEntity.hasItemInUse()) {
                ((ServerPlayerEntity)playerEntity).setMenu(playerEntity.playerMenu);
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean useBlock(PlayerEntity playerEntity, World world, ItemStack itemStack, BlockPos blockPos, Direction direction, float f, float g, float h) {
        if (this.gameMode == WorldSettings.GameMode.SPECTATOR) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof LockableMenuProvider) {
                Block block = world.getBlockState(blockPos).getBlock();
                LockableMenuProvider lockableMenuProvider = (LockableMenuProvider)blockEntity;
                if (lockableMenuProvider instanceof ChestBlockEntity && block instanceof ChestBlock) {
                    lockableMenuProvider = ((ChestBlock)block).getInventory(world, blockPos);
                }

                if (lockableMenuProvider != null) {
                    playerEntity.openChestMenu(lockableMenuProvider);
                    return true;
                }
            } else if (blockEntity instanceof Inventory) {
                playerEntity.openChestMenu((Inventory)blockEntity);
                return true;
            }

            return false;
        } else {
            if (!playerEntity.isSneaking() || playerEntity.getDisplayItemInHand() == null) {
                BlockState blockState = world.getBlockState(blockPos);
                if (blockState.getBlock().use(world, blockPos, blockState, playerEntity, direction, f, g, h)) {
                    return true;
                }
            }

            if (itemStack == null) {
                return false;
            } else if (this.isCreative()) {
                int i = itemStack.getMetadata();
                int j = itemStack.size;
                boolean bl = itemStack.useOn(playerEntity, world, blockPos, direction, f, g, h);
                itemStack.setDamage(i);
                itemStack.size = j;
                return bl;
            } else {
                return itemStack.useOn(playerEntity, world, blockPos, direction, f, g, h);
            }
        }
    }

    public void setWorld(ServerWorld serverWorld) {
        this.world = serverWorld;
    }
}

