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
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Action;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

public class ServerPlayerInteractionManager {
    public World world;
    public ServerPlayerEntity player;
    private WorldSettings__GameMode gameMode = WorldSettings__GameMode.NOT_SET;
    private boolean isMiningBlock;
    private int miningStartTime;
    private BlockPos target = BlockPos.ORIGIN;
    private int ticks;
    private boolean wasMiningBlock;
    private BlockPos prevTarget = BlockPos.ORIGIN;
    private int prevMiningStartTime;
    private int prevMiningProgress = -1;

    public ServerPlayerInteractionManager(World var1) {
        this.world = var1;
    }

    public void setGameMode(WorldSettings__GameMode var1) {
        this.gameMode = var1;
        var1.apply(this.player.abilities);
        this.player.syncAbilities();
        this.player.server.getPlayerManager().sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action.UPDATE_GAME_MODE, this.player));
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isSurvival() {
        return this.gameMode.isSurvival();
    }

    public boolean isCreative() {
        return this.gameMode.isCreative();
    }

    public void setGameModeIfNotSet(WorldSettings__GameMode var1) {
        if (this.gameMode == WorldSettings__GameMode.NOT_SET) {
            this.gameMode = var1;
        }

        this.setGameMode(this.gameMode);
    }

    public void tick() {
        this.ticks++;
        if (this.wasMiningBlock) {
            int var1 = this.ticks - this.prevMiningStartTime;
            Block var2 = this.world.getBlockState(this.prevTarget).getBlock();
            if (var2.getMaterial() == Material.AIR) {
                this.wasMiningBlock = false;
            } else {
                float var3 = var2.getMiningSpeed(this.player, this.player.world, this.prevTarget) * (var1 + 1);
                int var4 = (int)(var3 * 10.0F);
                if (var4 != this.prevMiningProgress) {
                    this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.prevTarget, var4);
                    this.prevMiningProgress = var4;
                }

                if (var3 >= 1.0F) {
                    this.wasMiningBlock = false;
                    this.tryMineBlock(this.prevTarget);
                }
            }
        } else if (this.isMiningBlock) {
            Block var5 = this.world.getBlockState(this.target).getBlock();
            if (var5.getMaterial() == Material.AIR) {
                this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.target, -1);
                this.prevMiningProgress = -1;
                this.isMiningBlock = false;
            } else {
                int var6 = this.ticks - this.miningStartTime;
                float var7 = var5.getMiningSpeed(this.player, this.player.world, this.prevTarget) * (var6 + 1);
                int var8 = (int)(var7 * 10.0F);
                if (var8 != this.prevMiningProgress) {
                    this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.target, var8);
                    this.prevMiningProgress = var8;
                }
            }
        }
    }

    public void startMiningBlock(BlockPos var1, Direction var2) {
        if (this.isCreative()) {
            if (!this.world.extinguishFire(null, var1, var2)) {
                this.tryMineBlock(var1);
            }
        } else {
            Block var3 = this.world.getBlockState(var1).getBlock();
            int var4 = this.world.getBlockMetadata(var1);
            if (this.gameMode.restrictsWorldModification()) {
                if (this.gameMode == WorldSettings__GameMode.SPECTATOR) {
                    return;
                }

                if (!this.player.canModifyWorld()) {
                    ItemStack var5 = this.player.getItemInHand();
                    if (var5 == null) {
                        return;
                    }

                    if (!var5.hasMineBlockOverride(var3)) {
                        return;
                    }
                }
            }

            this.world.extinguishFire(null, var1, var2);
            this.miningStartTime = this.ticks;
            float var7 = 1.0F;
            if (var3.getMaterial() != Material.AIR) {
                var3.startMining(this.world, var1, this.player);
                var7 = var3.getMiningSpeed(this.player, this.player.world, var1);
            }

            if (var3.getMaterial() != Material.AIR && var7 >= 1.0F) {
                this.tryMineBlock(var1);
            } else {
                this.isMiningBlock = true;
                this.target = var1;
                int var6 = (int)(var7 * 10.0F);
                this.world.updateBlockMiningProgress(this.player.getNetworkId(), var1, var6);
                this.prevMiningProgress = var6;
            }
        }
    }

    public void finishMiningBlock(BlockPos var1) {
        if (var1.equals(this.target)) {
            int var2 = this.ticks - this.miningStartTime;
            Block var3 = this.world.getBlockState(var1).getBlock();
            if (var3.getMaterial() != Material.AIR) {
                float var4 = var3.getMiningSpeed(this.player, this.player.world, var1) * (var2 + 1);
                if (var4 >= 0.7F) {
                    this.isMiningBlock = false;
                    this.world.updateBlockMiningProgress(this.player.getNetworkId(), var1, -1);
                    this.tryMineBlock(var1);
                } else if (!this.wasMiningBlock) {
                    this.isMiningBlock = false;
                    this.wasMiningBlock = true;
                    this.prevTarget = var1;
                    this.prevMiningStartTime = this.miningStartTime;
                }
            }
        }
    }

    public void stopMiningBlock() {
        this.isMiningBlock = false;
        this.world.updateBlockMiningProgress(this.player.getNetworkId(), this.target, -1);
    }

    private boolean mineBlock(BlockPos var1) {
        BlockState var2 = this.world.getBlockState(var1);
        var2.getBlock().beforeMinedByPlayer(this.world, var1, var2, this.player);
        boolean var3 = this.world.removeBlock(var1);
        if (var3) {
            var2.getBlock().onBroken(this.world, var1, var2);
        }

        return var3;
    }

    public boolean tryMineBlock(BlockPos var1) {
        if (this.gameMode.isCreative() && this.player.getDisplayItemInHand() != null && this.player.getDisplayItemInHand().getItem() instanceof SwordItem) {
            return false;
        }

        BlockState var2 = this.world.getBlockState(var1);
        if (this.gameMode.restrictsWorldModification()) {
            if (this.gameMode == WorldSettings__GameMode.SPECTATOR) {
                return false;
            }

            if (!this.player.canModifyWorld()) {
                ItemStack var3 = this.player.getItemInHand();
                if (var3 == null) {
                    return false;
                }

                if (!var3.hasMineBlockOverride(var2.getBlock())) {
                    return false;
                }
            }
        }

        this.world.doEvent(this.player, 2001, var1, Block.getId(var2.getBlock()) + (this.world.getBlockMetadata(var1) << 12));
        boolean var6 = this.mineBlock(var1);
        if (this.isCreative()) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(this.world, var1));
        } else {
            ItemStack var4 = this.player.getItemInHand();
            boolean var5 = this.player.canMineBlock(var2.getBlock());
            if (var4 != null) {
                var4.mineBlock(this.world, var2.getBlock(), var1, this.player);
                if (var4.size == 0) {
                    this.player.clearItemInHand();
                }
            }

            if (var6 && var5) {
                var2.getBlock().afterMinedByPlayer(this.world, this.player, var1, var2);
            }
        }

        return var6;
    }

    public boolean useItem(PlayerEntity var1, World var2, ItemStack var3) {
        if (this.gameMode == WorldSettings__GameMode.SPECTATOR) {
            return false;
        }

        int var4 = var3.size;
        int var5 = var3.getMetadata();
        ItemStack var6 = var3.startUsing(var2, var1);
        if (var6 != var3 || var6 != null && (var6.size != var4 || var6.getUseDuration() > 0 || var6.getMetadata() != var5)) {
            var1.inventory.items[var1.inventory.selectedSlot] = var6;
            if (this.isCreative()) {
                var6.size = var4;
                if (var6.isDamageable()) {
                    var6.setDamage(var5);
                }
            }

            if (var6.size == 0) {
                var1.inventory.items[var1.inventory.selectedSlot] = null;
            }

            if (!var1.hasItemInUse()) {
                ((ServerPlayerEntity)var1).setMenu(var1.playerMenu);
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean useBlock(PlayerEntity var1, World var2, ItemStack var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (this.gameMode == WorldSettings__GameMode.SPECTATOR) {
            BlockEntity var13 = var2.getBlockEntity(var4);
            if (var13 instanceof LockableMenuProvider) {
                Block var14 = var2.getBlockState(var4).getBlock();
                LockableMenuProvider var15 = (LockableMenuProvider)var13;
                if (var15 instanceof ChestBlockEntity && var14 instanceof ChestBlock) {
                    var15 = ((ChestBlock)var14).getInventory(var2, var4);
                }

                if (var15 != null) {
                    var1.openChestMenu(var15);
                    return true;
                }
            } else if (var13 instanceof Inventory) {
                var1.openChestMenu((Inventory)var13);
                return true;
            }

            return false;
        } else {
            if (!var1.isSneaking() || var1.getDisplayItemInHand() == null) {
                BlockState var9 = var2.getBlockState(var4);
                if (var9.getBlock().use(var2, var4, var9, var1, var5, var6, var7, var8)) {
                    return true;
                }
            }

            if (var3 == null) {
                return false;
            } else if (this.isCreative()) {
                int var12 = var3.getMetadata();
                int var10 = var3.size;
                boolean var11 = var3.useOn(var1, var2, var4, var5, var6, var7, var8);
                var3.setDamage(var12);
                var3.size = var10;
                return var11;
            } else {
                return var3.useOn(var1, var2, var4, var5, var6, var7, var8);
            }
        }
    }

    public void setWorld(ServerWorld var1) {
        this.world = var1;
    }
}

