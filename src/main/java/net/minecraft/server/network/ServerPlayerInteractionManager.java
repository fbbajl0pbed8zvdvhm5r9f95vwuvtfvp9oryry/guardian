package net.minecraft.server.network;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class ServerPlayerInteractionManager {
    public World world;
    public ServerPlayerEntity player;
    private GameMode gameMode = GameMode.NOT_SET;
    private boolean mining;
    private int field_2848;
    private int field_2849;
    private int field_2850;
    private int field_2851;
    private int tickCounter;
    private boolean failedToMine;
    private int field_2854;
    private int field_2855;
    private int field_2856;
    private int field_2857;
    private int field_2858 = -1;

    public ServerPlayerInteractionManager(World var1) {
        this.world = var1;
    }

    public void setGameMode(GameMode var1) {
        this.gameMode = var1;
        var1.gameModeAbilities(this.player.abilities);
        this.player.sendAbilitiesUpdate();
    }

    public GameMode getGameMode() {
        return this.gameMode;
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
            int var2 = this.world.getBlock(this.field_2854, this.field_2855, this.field_2856);
            if (var2 == 0) {
                this.failedToMine = false;
            } else {
                Block var3 = Block.BLOCKS[var2];
                float var4 = var3.method_405(this.player, this.player.world, this.field_2854, this.field_2855, this.field_2856) * (var1 + 1);
                int var5 = (int)(var4 * 10.0F);
                if (var5 != this.field_2858) {
                    this.world.method_3698(this.player.id, this.field_2854, this.field_2855, this.field_2856, var5);
                    this.field_2858 = var5;
                }

                if (var4 >= 1.0F) {
                    this.failedToMine = false;
                    this.method_2173(this.field_2854, this.field_2855, this.field_2856);
                }
            }
        } else if (this.mining) {
            int var6 = this.world.getBlock(this.field_2849, this.field_2850, this.field_2851);
            Block var7 = Block.BLOCKS[var6];
            if (var7 == null) {
                this.world.method_3698(this.player.id, this.field_2849, this.field_2850, this.field_2851, -1);
                this.field_2858 = -1;
                this.mining = false;
            } else {
                int var8 = this.tickCounter - this.field_2848;
                float var9 = var7.method_405(this.player, this.player.world, this.field_2849, this.field_2850, this.field_2851) * (var8 + 1);
                int var10 = (int)(var9 * 10.0F);
                if (var10 != this.field_2858) {
                    this.world.method_3698(this.player.id, this.field_2849, this.field_2850, this.field_2851, var10);
                    this.field_2858 = var10;
                }
            }
        }
    }

    public void method_2167(int var1, int var2, int var3, int var4) {
        if (!this.gameMode.isAdventure() || this.player.method_4579(var1, var2, var3)) {
            if (this.isCreative()) {
                if (!this.world.method_3638(null, var1, var2, var3, var4)) {
                    this.method_2173(var1, var2, var3);
                }
            } else {
                this.world.method_3638(null, var1, var2, var3, var4);
                this.field_2848 = this.tickCounter;
                float var5 = 1.0F;
                int var6 = this.world.getBlock(var1, var2, var3);
                if (var6 > 0) {
                    Block.BLOCKS[var6].onBlockBreakStart(this.world, var1, var2, var3, this.player);
                    var5 = Block.BLOCKS[var6].method_405(this.player, this.player.world, var1, var2, var3);
                }

                if (var6 > 0 && var5 >= 1.0F) {
                    this.method_2173(var1, var2, var3);
                } else {
                    this.mining = true;
                    this.field_2849 = var1;
                    this.field_2850 = var2;
                    this.field_2851 = var3;
                    int var7 = (int)(var5 * 10.0F);
                    this.world.method_3698(this.player.id, var1, var2, var3, var7);
                    this.field_2858 = var7;
                }
            }
        }
    }

    public void method_2166(int var1, int var2, int var3) {
        if (var1 == this.field_2849 && var2 == this.field_2850 && var3 == this.field_2851) {
            int var4 = this.tickCounter - this.field_2848;
            int var5 = this.world.getBlock(var1, var2, var3);
            if (var5 != 0) {
                Block var6 = Block.BLOCKS[var5];
                float var7 = var6.method_405(this.player, this.player.world, var1, var2, var3) * (var4 + 1);
                if (var7 >= 0.7F) {
                    this.mining = false;
                    this.world.method_3698(this.player.id, var1, var2, var3, -1);
                    this.method_2173(var1, var2, var3);
                } else if (!this.failedToMine) {
                    this.mining = false;
                    this.failedToMine = true;
                    this.field_2854 = var1;
                    this.field_2855 = var2;
                    this.field_2856 = var3;
                    this.field_2857 = this.field_2848;
                }
            }
        }
    }

    public void method_2175(int var1, int var2, int var3) {
        this.mining = false;
        this.world.method_3698(this.player.id, this.field_2849, this.field_2850, this.field_2851, -1);
    }

    private boolean method_2177(int var1, int var2, int var3) {
        Block var4 = Block.BLOCKS[this.world.getBlock(var1, var2, var3)];
        int var5 = this.world.getBlockData(var1, var2, var3);
        if (var4 != null) {
            var4.method_412(this.world, var1, var2, var3, var5, this.player);
        }

        boolean var6 = this.world.method_4722(var1, var2, var3);
        if (var4 != null && var6) {
            var4.onDestroyed(this.world, var1, var2, var3, var5);
        }

        return var6;
    }

    public boolean method_2173(int var1, int var2, int var3) {
        if (this.gameMode.isAdventure() && !this.player.method_4579(var1, var2, var3)) {
            return false;
        }

        if (this.gameMode.isCreative() && this.player.getStackInHand() != null && this.player.getStackInHand().getItem() instanceof SwordItem) {
            return false;
        }

        int var4 = this.world.getBlock(var1, var2, var3);
        int var5 = this.world.getBlockData(var1, var2, var3);
        this.world.dispatchEvent(this.player, 2001, var1, var2, var3, var4 + (this.world.getBlockData(var1, var2, var3) << 12));
        boolean var6 = this.method_2177(var1, var2, var3);
        if (this.isCreative()) {
            this.player.field_2823.sendPacket(new BlockUpdateS2CPacket(var1, var2, var3, this.world));
        } else {
            ItemStack var7 = this.player.getMainHandStack();
            boolean var8 = this.player.isUsingEffectiveTool(Block.BLOCKS[var4]);
            if (var7 != null) {
                var7.method_3417(this.world, var4, var1, var2, var3, this.player);
                if (var7.count == 0) {
                    this.player.removeSelectedSlotItem();
                }
            }

            if (var6 && var8) {
                Block.BLOCKS[var4].method_424(this.world, this.player, var1, var2, var3, var5);
            }
        }

        return var6;
    }

    public boolean interactItem(PlayerEntity var1, World var2, ItemStack var3) {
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

    public boolean method_2170(PlayerEntity var1, World var2, ItemStack var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var1.isSneaking() || var1.getStackInHand() == null) {
            int var11 = var2.getBlock(var4, var5, var6);
            if (var11 > 0 && Block.BLOCKS[var11].onActivated(var2, var4, var5, var6, var1, var7, var8, var9, var10)) {
                return true;
            }
        }

        if (var3 == null) {
            return false;
        } else if (this.isCreative()) {
            int var14 = var3.getData();
            int var12 = var3.count;
            boolean var13 = var3.method_3413(var1, var2, var4, var5, var6, var7, var8, var9, var10);
            var3.setDamage(var14);
            var3.count = var12;
            return var13;
        } else {
            return var3.method_3413(var1, var2, var4, var5, var6, var7, var8, var9, var10);
        }
    }

    public void setWorld(ServerWorld var1) {
        this.world = var1;
    }
}

