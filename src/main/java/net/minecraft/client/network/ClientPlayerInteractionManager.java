package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2062;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickWindowC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.stat.StatHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ClientPlayerInteractionManager {
    private final MinecraftClient client;
    private final ClientPlayNetworkHandler networkHandler;
    private int field_1648 = -1;
    private int field_1649 = -1;
    private int field_1650 = -1;
    private ItemStack selectedStack;
    private float currentBreakingProgress;
    private float blockBreakingSoundCooldown;
    private int blockBreakingCooldown;
    private boolean breakingBlock;
    private GameMode gameMode = GameMode.SURVIVAL;
    private int lastSelectedSlot;

    public ClientPlayerInteractionManager(MinecraftClient var1, ClientPlayNetworkHandler var2) {
        this.client = var1;
        this.networkHandler = var2;
    }

    public static void method_1225(MinecraftClient var0, ClientPlayerInteractionManager var1, int var2, int var3, int var4, int var5) {
        if (!var0.world.method_3638(var0.field_3805, var2, var3, var4, var5)) {
            var1.method_1223(var2, var3, var4, var5);
        }
    }

    public void copyAbilities(PlayerEntity var1) {
        this.gameMode.gameModeAbilities(var1.abilities);
    }

    public boolean isSpectator() {
        return false;
    }

    public void setGameMode(GameMode var1) {
        this.gameMode = var1;
        this.gameMode.gameModeAbilities(this.client.field_3805.abilities);
    }

    public void flipPlayer(PlayerEntity var1) {
        var1.yaw = -180.0F;
    }

    public boolean hasStatusBars() {
        return this.gameMode.canBeDamaged();
    }

    public boolean method_1223(int var1, int var2, int var3, int var4) {
        if (this.gameMode.isAdventure() && !this.client.field_3805.method_4579(var1, var2, var3)) {
            return false;
        }

        if (this.gameMode.isCreative()
            && this.client.field_3805.getStackInHand() != null
            && this.client.field_3805.getStackInHand().getItem() instanceof SwordItem) {
            return false;
        }

        ClientWorld var5 = this.client.world;
        Block var6 = var5.getBlock(var1, var2, var3);
        if (var6.getMaterial() == Material.AIR) {
            return false;
        }

        var5.dispatchEvent(2001, var1, var2, var3, Block.getIdByBlock(var6) + (var5.getBlockData(var1, var2, var3) << 12));
        int var7 = var5.getBlockData(var1, var2, var3);
        boolean var8 = var5.method_4722(var1, var2, var3);
        if (var8) {
            var6.onDestroyed(var5, var1, var2, var3, var7);
        }

        this.field_1649 = -1;
        if (!this.gameMode.isCreative()) {
            ItemStack var9 = this.client.field_3805.getMainHandStack();
            if (var9 != null) {
                var9.method_3417(var5, var6, var1, var2, var3, this.client.field_3805);
                if (var9.count == 0) {
                    this.client.field_3805.removeSelectedSlotItem();
                }
            }
        }

        return var8;
    }

    public void method_1235(int var1, int var2, int var3, int var4) {
        if (!this.gameMode.isAdventure() || this.client.field_3805.method_4579(var1, var2, var3)) {
            if (this.gameMode.isCreative()) {
                this.networkHandler.sendPacket(new PlayerActionC2SPacket(0, var1, var2, var3, var4));
                method_1225(this.client, this, var1, var2, var3, var4);
                this.blockBreakingCooldown = 5;
            } else if (!this.breakingBlock || !this.method_4278(var1, var2, var3)) {
                if (this.breakingBlock) {
                    this.networkHandler.sendPacket(new PlayerActionC2SPacket(1, this.field_1648, this.field_1649, this.field_1650, var4));
                }

                this.networkHandler.sendPacket(new PlayerActionC2SPacket(0, var1, var2, var3, var4));
                Block var5 = this.client.world.getBlock(var1, var2, var3);
                boolean var6 = var5.getMaterial() != Material.AIR;
                if (var6 && this.currentBreakingProgress == 0.0F) {
                    var5.onBlockBreakStart(this.client.world, var1, var2, var3, this.client.field_3805);
                }

                if (var6 && var5.method_405(this.client.field_3805, this.client.field_3805.world, var1, var2, var3) >= 1.0F) {
                    this.method_1223(var1, var2, var3, var4);
                } else {
                    this.breakingBlock = true;
                    this.field_1648 = var1;
                    this.field_1649 = var2;
                    this.field_1650 = var3;
                    this.selectedStack = this.client.field_3805.getStackInHand();
                    this.currentBreakingProgress = 0.0F;
                    this.blockBreakingSoundCooldown = 0.0F;
                    this.client
                        .world
                        .method_3698(
                            this.client.field_3805.getEntityId(),
                            this.field_1648,
                            this.field_1649,
                            this.field_1650,
                            (int)(this.currentBreakingProgress * 10.0F) - 1
                        );
                }
            }
        }
    }

    public void cancelBlockBreaking() {
        if (this.breakingBlock) {
            this.networkHandler.sendPacket(new PlayerActionC2SPacket(1, this.field_1648, this.field_1649, this.field_1650, -1));
        }

        this.breakingBlock = false;
        this.currentBreakingProgress = 0.0F;
        this.client.world.method_3698(this.client.field_3805.getEntityId(), this.field_1648, this.field_1649, this.field_1650, -1);
    }

    public void method_1239(int var1, int var2, int var3, int var4) {
        this.syncSelectedSlot();
        if (this.blockBreakingCooldown > 0) {
            this.blockBreakingCooldown--;
        } else if (this.gameMode.isCreative()) {
            this.blockBreakingCooldown = 5;
            this.networkHandler.sendPacket(new PlayerActionC2SPacket(0, var1, var2, var3, var4));
            method_1225(this.client, this, var1, var2, var3, var4);
        } else {
            if (this.method_4278(var1, var2, var3)) {
                Block var5 = this.client.world.getBlock(var1, var2, var3);
                if (var5.getMaterial() == Material.AIR) {
                    this.breakingBlock = false;
                    return;
                }

                this.currentBreakingProgress = this.currentBreakingProgress
                    + var5.method_405(this.client.field_3805, this.client.field_3805.world, var1, var2, var3);
                if (this.blockBreakingSoundCooldown % 4.0F == 0.0F) {
                    this.client
                        .getSoundManager()
                        .play(
                            new PositionedSoundInstance(
                                new Identifier(var5.soundGroup.getStepId()),
                                (var5.soundGroup.getVolume() + 1.0F) / 8.0F,
                                var5.soundGroup.getPitch() * 0.5F,
                                var1 + 0.5F,
                                var2 + 0.5F,
                                var3 + 0.5F
                            )
                        );
                }

                this.blockBreakingSoundCooldown++;
                if (this.currentBreakingProgress >= 1.0F) {
                    this.breakingBlock = false;
                    this.networkHandler.sendPacket(new PlayerActionC2SPacket(2, var1, var2, var3, var4));
                    this.method_1223(var1, var2, var3, var4);
                    this.currentBreakingProgress = 0.0F;
                    this.blockBreakingSoundCooldown = 0.0F;
                    this.blockBreakingCooldown = 5;
                }

                this.client
                    .world
                    .method_3698(
                        this.client.field_3805.getEntityId(),
                        this.field_1648,
                        this.field_1649,
                        this.field_1650,
                        (int)(this.currentBreakingProgress * 10.0F) - 1
                    );
            } else {
                this.method_1235(var1, var2, var3, var4);
            }
        }
    }

    public float getReachDistance() {
        return this.gameMode.isCreative() ? 5.0F : 4.5F;
    }

    public void tick() {
        this.syncSelectedSlot();
        if (this.networkHandler.getClientConnection().isOpen()) {
            this.networkHandler.getClientConnection().tick();
        } else if (this.networkHandler.getClientConnection().getDisconnectReason() != null) {
            this.networkHandler.getClientConnection().getPacketListener().onDisconnected(this.networkHandler.getClientConnection().getDisconnectReason());
        } else {
            this.networkHandler.getClientConnection().getPacketListener().onDisconnected(new LiteralText("Disconnected from server"));
        }
    }

    private boolean method_4278(int var1, int var2, int var3) {
        ItemStack var4 = this.client.field_3805.getStackInHand();
        boolean var5 = this.selectedStack == null && var4 == null;
        if (this.selectedStack != null && var4 != null) {
            var5 = var4.getItem() == this.selectedStack.getItem()
                && ItemStack.equalsIgnoreDamage(var4, this.selectedStack)
                && (var4.isDamageable() || var4.getData() == this.selectedStack.getData());
        }

        return var1 == this.field_1648 && var2 == this.field_1649 && var3 == this.field_1650 && var5;
    }

    private void syncSelectedSlot() {
        int var1 = this.client.field_3805.inventory.selectedSlot;
        if (var1 != this.lastSelectedSlot) {
            this.lastSelectedSlot = var1;
            this.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.lastSelectedSlot));
        }
    }

    public boolean method_1229(PlayerEntity var1, World var2, ItemStack var3, int var4, int var5, int var6, int var7, Vec3d var8) {
        this.syncSelectedSlot();
        float var9 = (float)var8.x - var4;
        float var10 = (float)var8.y - var5;
        float var11 = (float)var8.z - var6;
        boolean var12 = false;
        if ((!var1.isSneaking() || var1.getStackInHand() == null)
            && var2.getBlock(var4, var5, var6).onActivated(var2, var4, var5, var6, var1, var7, var9, var10, var11)) {
            var12 = true;
        }

        if (!var12 && var3 != null && var3.getItem() instanceof BlockItem) {
            BlockItem var13 = (BlockItem)var3.getItem();
            if (!var13.method_3463(var2, var4, var5, var6, var7, var1, var3)) {
                return false;
            }
        }

        this.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(var4, var5, var6, var7, var1.inventory.getMainHandStack(), var9, var10, var11));
        if (var12) {
            return true;
        } else if (var3 == null) {
            return false;
        } else if (this.gameMode.isCreative()) {
            int var16 = var3.getData();
            int var14 = var3.count;
            boolean var15 = var3.method_3413(var1, var2, var4, var5, var6, var7, var9, var10, var11);
            var3.setDamage(var16);
            var3.count = var14;
            return var15;
        } else {
            return var3.method_3413(var1, var2, var4, var5, var6, var7, var9, var10, var11);
        }
    }

    public boolean interactItem(PlayerEntity var1, World var2, ItemStack var3) {
        this.syncSelectedSlot();
        this.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(-1, -1, -1, 255, var1.inventory.getMainHandStack(), 0.0F, 0.0F, 0.0F));
        int var4 = var3.count;
        ItemStack var5 = var3.onStartUse(var2, var1);
        if (var5 != var3 || var5 != null && var5.count != var4) {
            var1.inventory.main[var1.inventory.selectedSlot] = var5;
            if (var5.count == 0) {
                var1.inventory.main[var1.inventory.selectedSlot] = null;
            }

            return true;
        } else {
            return false;
        }
    }

    public ControllablePlayerEntity method_1232(World var1, StatHandler var2) {
        return new ControllablePlayerEntity(this.client, var1, this.client.getSession(), this.networkHandler, var2);
    }

    public void attackEntity(PlayerEntity var1, Entity var2) {
        this.syncSelectedSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, class_2062.ATTACK));
        var1.attack(var2);
    }

    public boolean interactEntity(PlayerEntity var1, Entity var2) {
        this.syncSelectedSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, class_2062.INTERACT));
        return var1.method_3215(var2);
    }

    public ItemStack clickSlot(int var1, int var2, int var3, int var4, PlayerEntity var5) {
        short var6 = var5.openScreenHandler.getNextActionId(var5.inventory);
        ItemStack var7 = var5.openScreenHandler.onSlotClick(var2, var3, var4, var5);
        this.networkHandler.sendPacket(new ClickWindowC2SPacket(var1, var2, var3, var4, var7, var6));
        return var7;
    }

    public void clickButton(int var1, int var2) {
        this.networkHandler.sendPacket(new ButtonClickC2SPacket(var1, var2));
    }

    public void clickCreativeStack(ItemStack var1, int var2) {
        if (this.gameMode.isCreative()) {
            this.networkHandler.sendPacket(new CreativeInventoryActionC2SPacket(var2, var1));
        }
    }

    public void dropCreativeStack(ItemStack var1) {
        if (this.gameMode.isCreative() && var1 != null) {
            this.networkHandler.sendPacket(new CreativeInventoryActionC2SPacket(-1, var1));
        }
    }

    public void stopUsingItem(PlayerEntity var1) {
        this.syncSelectedSlot();
        this.networkHandler.sendPacket(new PlayerActionC2SPacket(5, 0, 0, 0, 255));
        var1.stopUsingItem();
    }

    public boolean hasExperienceBar() {
        return this.gameMode.canBeDamaged();
    }

    public boolean hasLimitedAttackSpeed() {
        return !this.gameMode.isCreative();
    }

    public boolean hasCreativeInventory() {
        return this.gameMode.isCreative();
    }

    public boolean hasExtendedReach() {
        return this.gameMode.isCreative();
    }

    public boolean hasRidingInventory() {
        return this.client.field_3805.hasVehicle() && this.client.field_3805.vehicle instanceof HorseBaseEntity;
    }
}

