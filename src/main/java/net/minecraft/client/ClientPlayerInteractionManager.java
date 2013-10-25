package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.MenuClickButtonC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket__Action;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.stat.PlayerStats;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class ClientPlayerInteractionManager {
    private final Minecraft minecraft;
    private final ClientPlayNetworkHandler networkHandler;
    private int targetBlockX = -1;
    private int targetBlockY = -1;
    private int targetBlockZ = -1;
    private ItemStack miningTool;
    private float miningProgress;
    private float miningSoundTimer;
    private int miningCooldown;
    private boolean isMiningBlock;
    private WorldSettings__GameMode gameMode = WorldSettings__GameMode.SURVIVAL;
    private int selectedHotbarSlot;

    public ClientPlayerInteractionManager(Minecraft var1, ClientPlayNetworkHandler var2) {
        this.minecraft = var1;
        this.networkHandler = var2;
    }

    public static void instaMineBlock(Minecraft var0, ClientPlayerInteractionManager var1, int var2, int var3, int var4, int var5) {
        if (!var0.world.extinguishFire(var0.player, var2, var3, var4, var5)) {
            var1.finishMiningBlock(var2, var3, var4, var5);
        }
    }

    public void adjustPlayer(PlayerEntity var1) {
        this.gameMode.apply(var1.abilities);
    }

    public boolean hidesGui() {
        return false;
    }

    public void setGameMode(WorldSettings__GameMode var1) {
        this.gameMode = var1;
        this.gameMode.apply(this.minecraft.player.abilities);
    }

    public void initPlayer(PlayerEntity var1) {
        var1.yaw = -180.0F;
    }

    public boolean hasStatusBars() {
        return this.gameMode.isSurvival();
    }

    public boolean finishMiningBlock(int var1, int var2, int var3, int var4) {
        if (this.gameMode.restrictsWorldModification() && !this.minecraft.player.canMineBlock(var1, var2, var3)) {
            return false;
        }

        if (this.gameMode.isCreative()
            && this.minecraft.player.getDisplayItemInHand() != null
            && this.minecraft.player.getDisplayItemInHand().getItem() instanceof SwordItem) {
            return false;
        }

        ClientWorld var5 = this.minecraft.world;
        Block var6 = var5.getBlock(var1, var2, var3);
        if (var6.getMaterial() == Material.AIR) {
            return false;
        }

        var5.doEvent(2001, var1, var2, var3, Block.getId(var6) + (var5.getBlockMetadata(var1, var2, var3) << 12));
        int var7 = var5.getBlockMetadata(var1, var2, var3);
        boolean var8 = var5.removeBlock(var1, var2, var3);
        if (var8) {
            var6.onBroken(var5, var1, var2, var3, var7);
        }

        this.targetBlockY = -1;
        if (!this.gameMode.isCreative()) {
            ItemStack var9 = this.minecraft.player.getItemInHand();
            if (var9 != null) {
                var9.mineBlock(var5, var6, var1, var2, var3, this.minecraft.player);
                if (var9.size == 0) {
                    this.minecraft.player.clearItemInHand();
                }
            }
        }

        return var8;
    }

    public void startMiningBlock(int var1, int var2, int var3, int var4) {
        if (!this.gameMode.restrictsWorldModification() || this.minecraft.player.canMineBlock(var1, var2, var3)) {
            if (this.gameMode.isCreative()) {
                this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(0, var1, var2, var3, var4));
                instaMineBlock(this.minecraft, this, var1, var2, var3, var4);
                this.miningCooldown = 5;
            } else if (!this.isMiningBlock || !this.isMiningBlock(var1, var2, var3)) {
                if (this.isMiningBlock) {
                    this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(1, this.targetBlockX, this.targetBlockY, this.targetBlockZ, var4));
                }

                this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(0, var1, var2, var3, var4));
                Block var5 = this.minecraft.world.getBlock(var1, var2, var3);
                boolean var6 = var5.getMaterial() != Material.AIR;
                if (var6 && this.miningProgress == 0.0F) {
                    var5.startMining(this.minecraft.world, var1, var2, var3, this.minecraft.player);
                }

                if (var6 && var5.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, var1, var2, var3) >= 1.0F) {
                    this.finishMiningBlock(var1, var2, var3, var4);
                } else {
                    this.isMiningBlock = true;
                    this.targetBlockX = var1;
                    this.targetBlockY = var2;
                    this.targetBlockZ = var3;
                    this.miningTool = this.minecraft.player.getDisplayItemInHand();
                    this.miningProgress = 0.0F;
                    this.miningSoundTimer = 0.0F;
                    this.minecraft
                        .world
                        .updateBlockMiningProgress(
                            this.minecraft.player.getNetworkId(),
                            this.targetBlockX,
                            this.targetBlockY,
                            this.targetBlockZ,
                            (int)(this.miningProgress * 10.0F) - 1
                        );
                }
            }
        }
    }

    public void stopMiningBlock() {
        if (this.isMiningBlock) {
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(1, this.targetBlockX, this.targetBlockY, this.targetBlockZ, -1));
        }

        this.isMiningBlock = false;
        this.miningProgress = 0.0F;
        this.minecraft.world.updateBlockMiningProgress(this.minecraft.player.getNetworkId(), this.targetBlockX, this.targetBlockY, this.targetBlockZ, -1);
    }

    public void tickBlockMining(int var1, int var2, int var3, int var4) {
        this.updateSelectedHotbarSlot();
        if (this.miningCooldown > 0) {
            this.miningCooldown--;
        } else if (this.gameMode.isCreative()) {
            this.miningCooldown = 5;
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(0, var1, var2, var3, var4));
            instaMineBlock(this.minecraft, this, var1, var2, var3, var4);
        } else {
            if (this.isMiningBlock(var1, var2, var3)) {
                Block var5 = this.minecraft.world.getBlock(var1, var2, var3);
                if (var5.getMaterial() == Material.AIR) {
                    this.isMiningBlock = false;
                    return;
                }

                this.miningProgress = this.miningProgress + var5.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, var1, var2, var3);
                if (this.miningSoundTimer % 4.0F == 0.0F) {
                    this.minecraft
                        .getSoundManager()
                        .play(
                            new SimpleSoundInstance(
                                new Identifier(var5.sounds.getStepping()),
                                (var5.sounds.getVolume() + 1.0F) / 8.0F,
                                var5.sounds.getPitch() * 0.5F,
                                var1 + 0.5F,
                                var2 + 0.5F,
                                var3 + 0.5F
                            )
                        );
                }

                this.miningSoundTimer++;
                if (this.miningProgress >= 1.0F) {
                    this.isMiningBlock = false;
                    this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(2, var1, var2, var3, var4));
                    this.finishMiningBlock(var1, var2, var3, var4);
                    this.miningProgress = 0.0F;
                    this.miningSoundTimer = 0.0F;
                    this.miningCooldown = 5;
                }

                this.minecraft
                    .world
                    .updateBlockMiningProgress(
                        this.minecraft.player.getNetworkId(), this.targetBlockX, this.targetBlockY, this.targetBlockZ, (int)(this.miningProgress * 10.0F) - 1
                    );
            } else {
                this.startMiningBlock(var1, var2, var3, var4);
            }
        }
    }

    public float getReach() {
        return this.gameMode.isCreative() ? 5.0F : 4.5F;
    }

    public void tick() {
        this.updateSelectedHotbarSlot();
        if (this.networkHandler.getConnection().isConnected()) {
            this.networkHandler.getConnection().tick();
        } else if (this.networkHandler.getConnection().getDisconnectReason() != null) {
            this.networkHandler.getConnection().getListener().onDisconnect(this.networkHandler.getConnection().getDisconnectReason());
        } else {
            this.networkHandler.getConnection().getListener().onDisconnect(new LiteralText("Disconnected from server"));
        }
    }

    private boolean isMiningBlock(int var1, int var2, int var3) {
        ItemStack var4 = this.minecraft.player.getDisplayItemInHand();
        boolean var5 = this.miningTool == null && var4 == null;
        if (this.miningTool != null && var4 != null) {
            var5 = var4.getItem() == this.miningTool.getItem()
                && ItemStack.matchesNbt(var4, this.miningTool)
                && (var4.isDamageable() || var4.getMetadata() == this.miningTool.getMetadata());
        }

        return var1 == this.targetBlockX && var2 == this.targetBlockY && var3 == this.targetBlockZ && var5;
    }

    private void updateSelectedHotbarSlot() {
        int var1 = this.minecraft.player.inventory.selectedSlot;
        if (var1 != this.selectedHotbarSlot) {
            this.selectedHotbarSlot = var1;
            this.networkHandler.sendPacket(new SelectSlotC2SPacket(this.selectedHotbarSlot));
        }
    }

    public boolean useBlock(PlayerEntity var1, World var2, ItemStack var3, int var4, int var5, int var6, int var7, Vec3d var8) {
        this.updateSelectedHotbarSlot();
        float var9 = (float)var8.x - var4;
        float var10 = (float)var8.y - var5;
        float var11 = (float)var8.z - var6;
        boolean var12 = false;
        if ((!var1.isSneaking() || var1.getDisplayItemInHand() == null)
            && var2.getBlock(var4, var5, var6).use(var2, var4, var5, var6, var1, var7, var9, var10, var11)) {
            var12 = true;
        }

        if (!var12 && var3 != null && var3.getItem() instanceof BlockItem) {
            BlockItem var13 = (BlockItem)var3.getItem();
            if (!var13.onPlace(var2, var4, var5, var6, var7, var1, var3)) {
                return false;
            }
        }

        this.networkHandler.sendPacket(new PlayerUseC2SPacket(var4, var5, var6, var7, var1.inventory.getSelectedItem(), var9, var10, var11));
        if (var12) {
            return true;
        } else if (var3 == null) {
            return false;
        } else if (this.gameMode.isCreative()) {
            int var16 = var3.getMetadata();
            int var14 = var3.size;
            boolean var15 = var3.useOn(var1, var2, var4, var5, var6, var7, var9, var10, var11);
            var3.setDamage(var16);
            var3.size = var14;
            return var15;
        } else {
            return var3.useOn(var1, var2, var4, var5, var6, var7, var9, var10, var11);
        }
    }

    public boolean useItem(PlayerEntity var1, World var2, ItemStack var3) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerUseC2SPacket(-1, -1, -1, 255, var1.inventory.getSelectedItem(), 0.0F, 0.0F, 0.0F));
        int var4 = var3.size;
        ItemStack var5 = var3.startUsing(var2, var1);
        if (var5 != var3 || var5 != null && var5.size != var4) {
            var1.inventory.items[var1.inventory.selectedSlot] = var5;
            if (var5.size == 0) {
                var1.inventory.items[var1.inventory.selectedSlot] = null;
            }

            return true;
        } else {
            return false;
        }
    }

    public LocalClientPlayerEntity createPlayer(World var1, PlayerStats var2) {
        return new LocalClientPlayerEntity(this.minecraft, var1, this.minecraft.getSession(), this.networkHandler, var2);
    }

    public void attackEntity(PlayerEntity var1, Entity var2) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, PlayerInteractEntityC2SPacket__Action.ATTACK));
        var1.attack(var2);
    }

    public boolean interactEntity(PlayerEntity var1, Entity var2) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, PlayerInteractEntityC2SPacket__Action.INTERACT));
        return var1.interact(var2);
    }

    public ItemStack clickSlot(int var1, int var2, int var3, int var4, PlayerEntity var5) {
        short var6 = var5.menu.nextInteractionId(var5.inventory);
        ItemStack var7 = var5.menu.onClickSlot(var2, var3, var4, var5);
        this.networkHandler.sendPacket(new InventoryMenuClickSlotC2SPacket(var1, var2, var3, var4, var7, var6));
        return var7;
    }

    public void clickMenuButton(int var1, int var2) {
        this.networkHandler.sendPacket(new MenuClickButtonC2SPacket(var1, var2));
    }

    public void addItemToCreativeMenu(ItemStack var1, int var2) {
        if (this.gameMode.isCreative()) {
            this.networkHandler.sendPacket(new CreativeMenuSlotC2SPacket(var2, var1));
        }
    }

    public void dropItemFromCreativeMenu(ItemStack var1) {
        if (this.gameMode.isCreative() && var1 != null) {
            this.networkHandler.sendPacket(new CreativeMenuSlotC2SPacket(-1, var1));
        }
    }

    public void stopUsingHand(PlayerEntity var1) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(5, 0, 0, 0, 255));
        var1.stopUsingItem();
    }

    public boolean hasXpBar() {
        return this.gameMode.isSurvival();
    }

    public boolean hasAttackCooldown() {
        return !this.gameMode.isCreative();
    }

    public boolean hasCreativeInventory() {
        return this.gameMode.isCreative();
    }

    public boolean hasExtendedReach() {
        return this.gameMode.isCreative();
    }

    public boolean hasRidingInventory() {
        return this.minecraft.player.isRiding() && this.minecraft.player.vehicle instanceof HorseBaseEntity;
    }
}

