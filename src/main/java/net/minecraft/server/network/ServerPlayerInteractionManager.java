package net.minecraft.server.network;

import net.minecraft.class_2578;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.LockableScreenHandlerFactory;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class ServerPlayerInteractionManager {
    public World world;
    public ServerPlayerEntity player;
    private GameMode gameMode = GameMode.NOT_SET;
    private boolean mining;
    private int field_2848;
    private BlockPos field_11764 = BlockPos.ORIGIN;
    private int tickCounter;
    private boolean failedToMine;
    private BlockPos miningPos = BlockPos.ORIGIN;
    private int field_2857;
    private int field_2858 = -1;

    public ServerPlayerInteractionManager(World var1) {
        this.world = var1;
    }

    public void setGameMode(GameMode var1) {
        this.gameMode = var1;
        var1.gameModeAbilities(this.player.abilities);
        this.player.sendAbilitiesUpdate();
        this.player.server.getPlayerManager().sendToAll(new PlayerListS2CPacket(class_2578.UPDATE_GAME_MODE, this.player));
    }

    public GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isSurvival() {
        return this.gameMode.canBeDamaged();
    }

    public boolean isCreative() {
        return this.gameMode.isCreative();
    }

    public void method_2174(GameMode var1) {
        if (this.gameMode == GameMode.NOT_SET) {
            this.gameMode = var1;
        }

        this.setGameMode(this.gameMode);
    }

    public void tick() {
        this.tickCounter++;
        if (this.failedToMine) {
            int var1 = this.tickCounter - this.field_2857;
            Block var2 = this.world.getBlockState(this.miningPos).getBlock();
            if (var2.getMaterial() == Material.AIR) {
                this.failedToMine = false;
            } else {
                float var3 = var2.calcBlockBreakingData(this.player, this.player.world, this.miningPos) * (var1 + 1);
                int var4 = (int)(var3 * 10.0F);
                if (var4 != this.field_2858) {
                    this.world.setBlockBreakingInfo(this.player.getEntityId(), this.miningPos, var4);
                    this.field_2858 = var4;
                }

                if (var3 >= 1.0F) {
                    this.failedToMine = false;
                    this.method_10766(this.miningPos);
                }
            }
        } else if (this.mining) {
            Block var5 = this.world.getBlockState(this.field_11764).getBlock();
            if (var5.getMaterial() == Material.AIR) {
                this.world.setBlockBreakingInfo(this.player.getEntityId(), this.field_11764, -1);
                this.field_2858 = -1;
                this.mining = false;
            } else {
                int var6 = this.tickCounter - this.field_2848;
                float var7 = var5.calcBlockBreakingData(this.player, this.player.world, this.miningPos) * (var6 + 1);
                int var8 = (int)(var7 * 10.0F);
                if (var8 != this.field_2858) {
                    this.world.setBlockBreakingInfo(this.player.getEntityId(), this.field_11764, var8);
                    this.field_2858 = var8;
                }
            }
        }
    }

    public void processBlockBreakingAction(BlockPos var1, Direction var2) {
        if (this.isCreative()) {
            if (!this.world.extinguishFire(null, var1, var2)) {
                this.method_10766(var1);
            }
        } else {
            Block var3 = this.world.getBlockState(var1).getBlock();
            if (this.gameMode.isAdventure()) {
                if (this.gameMode == GameMode.SPECTATOR) {
                    return;
                }

                if (!this.player.canModifyWorld()) {
                    ItemStack var4 = this.player.getMainHandStack();
                    if (var4 == null) {
                        return;
                    }

                    if (!var4.canDestroy(var3)) {
                        return;
                    }
                }
            }

            this.world.extinguishFire(null, var1, var2);
            this.field_2848 = this.tickCounter;
            float var6 = 1.0F;
            if (var3.getMaterial() != Material.AIR) {
                var3.onBlockBreakStart(this.world, var1, this.player);
                var6 = var3.calcBlockBreakingData(this.player, this.player.world, var1);
            }

            if (var3.getMaterial() != Material.AIR && var6 >= 1.0F) {
                this.method_10766(var1);
            } else {
                this.mining = true;
                this.field_11764 = var1;
                int var5 = (int)(var6 * 10.0F);
                this.world.setBlockBreakingInfo(this.player.getEntityId(), var1, var5);
                this.field_2858 = var5;
            }
        }
    }

    public void method_10764(BlockPos var1) {
        if (var1.equals(this.field_11764)) {
            int var2 = this.tickCounter - this.field_2848;
            Block var3 = this.world.getBlockState(var1).getBlock();
            if (var3.getMaterial() != Material.AIR) {
                float var4 = var3.calcBlockBreakingData(this.player, this.player.world, var1) * (var2 + 1);
                if (var4 >= 0.7F) {
                    this.mining = false;
                    this.world.setBlockBreakingInfo(this.player.getEntityId(), var1, -1);
                    this.method_10766(var1);
                } else if (!this.failedToMine) {
                    this.mining = false;
                    this.failedToMine = true;
                    this.miningPos = var1;
                    this.field_2857 = this.field_2848;
                }
            }
        }
    }

    public void method_10769() {
        this.mining = false;
        this.world.setBlockBreakingInfo(this.player.getEntityId(), this.field_11764, -1);
    }

    private boolean tryBreakBlock(BlockPos var1) {
        BlockState var2 = this.world.getBlockState(var1);
        var2.getBlock().onBreakByPlayer(this.world, var1, var2, this.player);
        boolean var3 = this.world.setAir(var1);
        if (var3) {
            var2.getBlock().onBreakByPlayer(this.world, var1, var2);
        }

        return var3;
    }

    public boolean method_10766(BlockPos var1) {
        if (this.gameMode.isCreative() && this.player.getStackInHand() != null && this.player.getStackInHand().getItem() instanceof SwordItem) {
            return false;
        }

        BlockState var2 = this.world.getBlockState(var1);
        BlockEntity var3 = this.world.getBlockEntity(var1);
        if (this.gameMode.isAdventure()) {
            if (this.gameMode == GameMode.SPECTATOR) {
                return false;
            }

            if (!this.player.canModifyWorld()) {
                ItemStack var4 = this.player.getMainHandStack();
                if (var4 == null) {
                    return false;
                }

                if (!var4.canDestroy(var2.getBlock())) {
                    return false;
                }
            }
        }

        this.world.syncWorldEvent(this.player, 2001, var1, Block.getByBlockState(var2));
        boolean var7 = this.tryBreakBlock(var1);
        if (this.isCreative()) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(this.world, var1));
        } else {
            ItemStack var5 = this.player.getMainHandStack();
            boolean var6 = this.player.isUsingEffectiveTool(var2.getBlock());
            if (var5 != null) {
                var5.onBlockBroken(this.world, var2.getBlock(), var1, this.player);
                if (var5.count == 0) {
                    this.player.removeSelectedSlotItem();
                }
            }

            if (var7 && var6) {
                var2.getBlock().harvest(this.world, this.player, var1, var2, var3);
            }
        }

        return var7;
    }

    public boolean interactItem(PlayerEntity var1, World var2, ItemStack var3) {
        if (this.gameMode == GameMode.SPECTATOR) {
            return false;
        }

        int var4 = var3.count;
        int var5 = var3.getData();
        ItemStack var6 = var3.onStartUse(var2, var1);
        if (var6 != var3 || var6 != null && (var6.count != var4 || var6.getMaxUseTime() > 0 || var6.getData() != var5)) {
            var1.inventory.main[var1.inventory.selectedSlot] = var6;
            if (this.isCreative()) {
                var6.count = var4;
                if (var6.isDamageable()) {
                    var6.setDamage(var5);
                }
            }

            if (var6.count == 0) {
                var1.inventory.main[var1.inventory.selectedSlot] = null;
            }

            if (!var1.isUsingItem()) {
                ((ServerPlayerEntity)var1).refreshScreenHandler(var1.playerScreenHandler);
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean interactBlock(PlayerEntity var1, World var2, ItemStack var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (this.gameMode == GameMode.SPECTATOR) {
            BlockEntity var13 = var2.getBlockEntity(var4);
            if (var13 instanceof LockableScreenHandlerFactory) {
                Block var14 = var2.getBlockState(var4).getBlock();
                LockableScreenHandlerFactory var15 = (LockableScreenHandlerFactory)var13;
                if (var15 instanceof ChestBlockEntity && var14 instanceof ChestBlock) {
                    var15 = ((ChestBlock)var14).createScreenHandlerFactory(var2, var4);
                }

                if (var15 != null) {
                    var1.openInventory(var15);
                    return true;
                }
            } else if (var13 instanceof Inventory) {
                var1.openInventory((Inventory)var13);
                return true;
            }

            return false;
        } else {
            if (!var1.isSneaking() || var1.getStackInHand() == null) {
                BlockState var9 = var2.getBlockState(var4);
                if (var9.getBlock().onUse(var2, var4, var9, var1, var5, var6, var7, var8)) {
                    return true;
                }
            }

            if (var3 == null) {
                return false;
            } else if (this.isCreative()) {
                int var12 = var3.getData();
                int var10 = var3.count;
                boolean var11 = var3.use(var1, var2, var4, var5, var6, var7, var8);
                var3.setDamage(var12);
                var3.count = var10;
                return var11;
            } else {
                return var3.use(var1, var2, var4, var5, var6, var7, var8);
            }
        }
    }

    public void setWorld(ServerWorld var1) {
        this.world = var1;
    }
}

