package net.minecraft.server;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.BlockUpdatePacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

public class ServerPlayerInteractionManager {
    public World world;
    public ServerPlayerEntity player;
    private WorldSettings__GameMode gameMode = WorldSettings__GameMode.NOT_SET;
    private boolean isMiningBlock;
    private int miningStartTime;
    private int targetX;
    private int targetY;
    private int targetZ;
    private int ticks;
    private boolean wasMiningBlock;
    private int prevTargetX;
    private int prevTargetY;
    private int prevTargetZ;
    private int prevMiningStartTime;
    private int prevMiningProgress = -1;

    public ServerPlayerInteractionManager(World var1) {
        this.world = var1;
    }

    public void setGameMode(WorldSettings__GameMode var1) {
        this.gameMode = var1;
        var1.apply(this.player.abilities);
        this.player.syncAbilities();
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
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
            int var2 = this.world.getBlock(this.prevTargetX, this.prevTargetY, this.prevTargetZ);
            if (var2 == 0) {
                this.wasMiningBlock = false;
            } else {
                Block var3 = Block.BY_ID[var2];
                float var4 = var3.getMiningSpeed(this.player, this.player.world, this.prevTargetX, this.prevTargetY, this.prevTargetZ) * (var1 + 1);
                int var5 = (int)(var4 * 10.0F);
                if (var5 != this.prevMiningProgress) {
                    this.world.updateBlockMiningProgress(this.player.networkId, this.prevTargetX, this.prevTargetY, this.prevTargetZ, var5);
                    this.prevMiningProgress = var5;
                }

                if (var4 >= 1.0F) {
                    this.wasMiningBlock = false;
                    this.tryMineBlock(this.prevTargetX, this.prevTargetY, this.prevTargetZ);
                }
            }
        } else if (this.isMiningBlock) {
            int var6 = this.world.getBlock(this.targetX, this.targetY, this.targetZ);
            Block var7 = Block.BY_ID[var6];
            if (var7 == null) {
                this.world.updateBlockMiningProgress(this.player.networkId, this.targetX, this.targetY, this.targetZ, -1);
                this.prevMiningProgress = -1;
                this.isMiningBlock = false;
            } else {
                int var8 = this.ticks - this.miningStartTime;
                float var9 = var7.getMiningSpeed(this.player, this.player.world, this.targetX, this.targetY, this.targetZ) * (var8 + 1);
                int var10 = (int)(var9 * 10.0F);
                if (var10 != this.prevMiningProgress) {
                    this.world.updateBlockMiningProgress(this.player.networkId, this.targetX, this.targetY, this.targetZ, var10);
                    this.prevMiningProgress = var10;
                }
            }
        }
    }

    public void startMiningBlock(int var1, int var2, int var3, int var4) {
        if (!this.gameMode.restrictsWorldModification() || this.player.canMineBlock(var1, var2, var3)) {
            if (this.isCreative()) {
                if (!this.world.extinguishFire(null, var1, var2, var3, var4)) {
                    this.tryMineBlock(var1, var2, var3);
                }
            } else {
                this.world.extinguishFire(null, var1, var2, var3, var4);
                this.miningStartTime = this.ticks;
                float var5 = 1.0F;
                int var6 = this.world.getBlock(var1, var2, var3);
                if (var6 > 0) {
                    Block.BY_ID[var6].startMining(this.world, var1, var2, var3, this.player);
                    var5 = Block.BY_ID[var6].getMiningSpeed(this.player, this.player.world, var1, var2, var3);
                }

                if (var6 > 0 && var5 >= 1.0F) {
                    this.tryMineBlock(var1, var2, var3);
                } else {
                    this.isMiningBlock = true;
                    this.targetX = var1;
                    this.targetY = var2;
                    this.targetZ = var3;
                    int var7 = (int)(var5 * 10.0F);
                    this.world.updateBlockMiningProgress(this.player.networkId, var1, var2, var3, var7);
                    this.prevMiningProgress = var7;
                }
            }
        }
    }

    public void finishMiningBlock(int var1, int var2, int var3) {
        if (var1 == this.targetX && var2 == this.targetY && var3 == this.targetZ) {
            int var4 = this.ticks - this.miningStartTime;
            int var5 = this.world.getBlock(var1, var2, var3);
            if (var5 != 0) {
                Block var6 = Block.BY_ID[var5];
                float var7 = var6.getMiningSpeed(this.player, this.player.world, var1, var2, var3) * (var4 + 1);
                if (var7 >= 0.7F) {
                    this.isMiningBlock = false;
                    this.world.updateBlockMiningProgress(this.player.networkId, var1, var2, var3, -1);
                    this.tryMineBlock(var1, var2, var3);
                } else if (!this.wasMiningBlock) {
                    this.isMiningBlock = false;
                    this.wasMiningBlock = true;
                    this.prevTargetX = var1;
                    this.prevTargetY = var2;
                    this.prevTargetZ = var3;
                    this.prevMiningStartTime = this.miningStartTime;
                }
            }
        }
    }

    public void stopMiningBlock(int var1, int var2, int var3) {
        this.isMiningBlock = false;
        this.world.updateBlockMiningProgress(this.player.networkId, this.targetX, this.targetY, this.targetZ, -1);
    }

    private boolean mineBlock(int var1, int var2, int var3) {
        Block var4 = Block.BY_ID[this.world.getBlock(var1, var2, var3)];
        int var5 = this.world.getBlockMetadata(var1, var2, var3);
        if (var4 != null) {
            var4.beforeMinedByPlayer(this.world, var1, var2, var3, var5, this.player);
        }

        boolean var6 = this.world.removeBlock(var1, var2, var3);
        if (var4 != null && var6) {
            var4.onBroken(this.world, var1, var2, var3, var5);
        }

        return var6;
    }

    public boolean tryMineBlock(int var1, int var2, int var3) {
        if (this.gameMode.restrictsWorldModification() && !this.player.canMineBlock(var1, var2, var3)) {
            return false;
        }

        if (this.gameMode.isCreative() && this.player.getDisplayItemInHand() != null && this.player.getDisplayItemInHand().getItem() instanceof SwordItem) {
            return false;
        }

        int var4 = this.world.getBlock(var1, var2, var3);
        int var5 = this.world.getBlockMetadata(var1, var2, var3);
        this.world.doEvent(this.player, 2001, var1, var2, var3, var4 + (this.world.getBlockMetadata(var1, var2, var3) << 12));
        boolean var6 = this.mineBlock(var1, var2, var3);
        if (this.isCreative()) {
            this.player.networkHandler.sendPacket(new BlockUpdatePacket(var1, var2, var3, this.world));
        } else {
            ItemStack var7 = this.player.getItemInHand();
            boolean var8 = this.player.canMineBlock(Block.BY_ID[var4]);
            if (var7 != null) {
                var7.mineBlock(this.world, var4, var1, var2, var3, this.player);
                if (var7.size == 0) {
                    this.player.clearItemInHand();
                }
            }

            if (var6 && var8) {
                Block.BY_ID[var4].afterMinedByPlayer(this.world, this.player, var1, var2, var3, var5);
            }
        }

        return var6;
    }

    public boolean useItem(PlayerEntity var1, World var2, ItemStack var3) {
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

    public boolean useBlock(PlayerEntity var1, World var2, ItemStack var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var1.isSneaking() || var1.getDisplayItemInHand() == null) {
            int var11 = var2.getBlock(var4, var5, var6);
            if (var11 > 0 && Block.BY_ID[var11].use(var2, var4, var5, var6, var1, var7, var8, var9, var10)) {
                return true;
            }
        }

        if (var3 == null) {
            return false;
        } else if (this.isCreative()) {
            int var14 = var3.getMetadata();
            int var12 = var3.size;
            boolean var13 = var3.useOn(var1, var2, var4, var5, var6, var7, var8, var9, var10);
            var3.setDamage(var14);
            var3.size = var12;
            return var13;
        } else {
            return var3.useOn(var1, var2, var4, var5, var6, var7, var8, var9, var10);
        }
    }

    public void setWorld(ServerWorld var1) {
        this.world = var1;
    }
}

