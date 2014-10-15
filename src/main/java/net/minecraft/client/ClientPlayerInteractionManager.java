package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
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
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket__Action;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket__Action;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.PlayerStats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class ClientPlayerInteractionManager {
    private final Minecraft minecraft;
    private final ClientPlayNetworkHandler networkHandler;
    private BlockPos target = new BlockPos(-1, -1, -1);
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

    public static void instaMineBlock(Minecraft var0, ClientPlayerInteractionManager var1, BlockPos var2, Direction var3) {
        if (!var0.world.extinguishFire(var0.player, var2, var3)) {
            var1.finishMiningBlock(var2, var3);
        }
    }

    public void adjustPlayer(PlayerEntity var1) {
        this.gameMode.apply(var1.abilities);
    }

    public boolean hidesGui() {
        return this.gameMode == WorldSettings__GameMode.SPECTATOR;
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

    public boolean finishMiningBlock(BlockPos var1, Direction var2) {
        if (this.gameMode.restrictsWorldModification()) {
            if (this.gameMode == WorldSettings__GameMode.SPECTATOR) {
                return false;
            }

            if (!this.minecraft.player.canModifyWorld()) {
                Block var3 = this.minecraft.world.getBlockState(var1).getBlock();
                ItemStack var4 = this.minecraft.player.getItemInHand();
                if (var4 == null) {
                    return false;
                }

                if (!var4.hasMineBlockOverride(var3)) {
                    return false;
                }
            }
        }

        if (this.gameMode.isCreative()
            && this.minecraft.player.getDisplayItemInHand() != null
            && this.minecraft.player.getDisplayItemInHand().getItem() instanceof SwordItem) {
            return false;
        }

        ClientWorld var8 = this.minecraft.world;
        BlockState var9 = var8.getBlockState(var1);
        Block var5 = var9.getBlock();
        if (var5.getMaterial() == Material.AIR) {
            return false;
        }

        var8.doEvent(2001, var1, Block.serialize(var9));
        boolean var6 = var8.removeBlock(var1);
        if (var6) {
            var5.onBroken(var8, var1, var9);
        }

        this.target = new BlockPos(this.target.getX(), -1, this.target.getZ());
        if (!this.gameMode.isCreative()) {
            ItemStack var7 = this.minecraft.player.getItemInHand();
            if (var7 != null) {
                var7.mineBlock(var8, var5, var1, this.minecraft.player);
                if (var7.size == 0) {
                    this.minecraft.player.clearItemInHand();
                }
            }
        }

        return var6;
    }

    public boolean startMiningBlock(BlockPos var1, Direction var2) {
        if (this.gameMode.restrictsWorldModification()) {
            if (this.gameMode == WorldSettings__GameMode.SPECTATOR) {
                return false;
            }

            if (!this.minecraft.player.canModifyWorld()) {
                Block var3 = this.minecraft.world.getBlockState(var1).getBlock();
                ItemStack var4 = this.minecraft.player.getItemInHand();
                if (var4 == null) {
                    return false;
                }

                if (!var4.hasMineBlockOverride(var3)) {
                    return false;
                }
            }
        }

        if (!this.minecraft.world.getWorldBorder().contains(var1)) {
            return false;
        }

        if (this.gameMode.isCreative()) {
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action.START_DESTROY_BLOCK, var1, var2));
            instaMineBlock(this.minecraft, this, var1, var2);
            this.miningCooldown = 5;
        } else if (!this.isMiningBlock || !this.isMiningBlock(var1)) {
            if (this.isMiningBlock) {
                this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action.ABORT_DESTROY_BLOCK, this.target, var2));
            }

            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action.START_DESTROY_BLOCK, var1, var2));
            Block var5 = this.minecraft.world.getBlockState(var1).getBlock();
            boolean var6 = var5.getMaterial() != Material.AIR;
            if (var6 && this.miningProgress == 0.0F) {
                var5.startMining(this.minecraft.world, var1, this.minecraft.player);
            }

            if (var6 && var5.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, var1) >= 1.0F) {
                this.finishMiningBlock(var1, var2);
            } else {
                this.isMiningBlock = true;
                this.target = var1;
                this.miningTool = this.minecraft.player.getDisplayItemInHand();
                this.miningProgress = 0.0F;
                this.miningSoundTimer = 0.0F;
                this.minecraft.world.updateBlockMiningProgress(this.minecraft.player.getNetworkId(), this.target, (int)(this.miningProgress * 10.0F) - 1);
            }
        }

        return true;
    }

    public void stopMiningBlock() {
        if (this.isMiningBlock) {
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action.ABORT_DESTROY_BLOCK, this.target, Direction.DOWN));
            this.isMiningBlock = false;
            this.miningProgress = 0.0F;
            this.minecraft.world.updateBlockMiningProgress(this.minecraft.player.getNetworkId(), this.target, -1);
        }
    }

    public boolean tickBlockMining(BlockPos var1, Direction var2) {
        this.updateSelectedHotbarSlot();
        if (this.miningCooldown > 0) {
            this.miningCooldown--;
            return true;
        }

        if (this.gameMode.isCreative() && this.minecraft.world.getWorldBorder().contains(var1)) {
            this.miningCooldown = 5;
            this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action.START_DESTROY_BLOCK, var1, var2));
            instaMineBlock(this.minecraft, this, var1, var2);
            return true;
        }

        if (this.isMiningBlock(var1)) {
            Block var3 = this.minecraft.world.getBlockState(var1).getBlock();
            if (var3.getMaterial() == Material.AIR) {
                this.isMiningBlock = false;
                return false;
            }

            this.miningProgress = this.miningProgress + var3.getMiningSpeed(this.minecraft.player, this.minecraft.player.world, var1);
            if (this.miningSoundTimer % 4.0F == 0.0F) {
                this.minecraft
                    .getSoundManager()
                    .play(
                        new SimpleSoundInstance(
                            new Identifier(var3.sounds.getStepping()),
                            (var3.sounds.getVolume() + 1.0F) / 8.0F,
                            var3.sounds.getPitch() * 0.5F,
                            var1.getX() + 0.5F,
                            var1.getY() + 0.5F,
                            var1.getZ() + 0.5F
                        )
                    );
            }

            this.miningSoundTimer++;
            if (this.miningProgress >= 1.0F) {
                this.isMiningBlock = false;
                this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action.STOP_DESTROY_BLOCK, var1, var2));
                this.finishMiningBlock(var1, var2);
                this.miningProgress = 0.0F;
                this.miningSoundTimer = 0.0F;
                this.miningCooldown = 5;
            }

            this.minecraft.world.updateBlockMiningProgress(this.minecraft.player.getNetworkId(), this.target, (int)(this.miningProgress * 10.0F) - 1);
            return true;
        } else {
            return this.startMiningBlock(var1, var2);
        }
    }

    public float getReach() {
        return this.gameMode.isCreative() ? 5.0F : 4.5F;
    }

    public void tick() {
        this.updateSelectedHotbarSlot();
        if (this.networkHandler.getConnection().isConnected()) {
            this.networkHandler.getConnection().tick();
        } else {
            this.networkHandler.getConnection().handleDisconnection();
        }
    }

    private boolean isMiningBlock(BlockPos var1) {
        ItemStack var2 = this.minecraft.player.getDisplayItemInHand();
        boolean var3 = this.miningTool == null && var2 == null;
        if (this.miningTool != null && var2 != null) {
            var3 = var2.getItem() == this.miningTool.getItem()
                && ItemStack.matchesNbt(var2, this.miningTool)
                && (var2.isDamageable() || var2.getMetadata() == this.miningTool.getMetadata());
        }

        return var1.equals(this.target) && var3;
    }

    private void updateSelectedHotbarSlot() {
        int var1 = this.minecraft.player.inventory.selectedSlot;
        if (var1 != this.selectedHotbarSlot) {
            this.selectedHotbarSlot = var1;
            this.networkHandler.sendPacket(new SelectSlotC2SPacket(this.selectedHotbarSlot));
        }
    }

    public boolean useBlock(LocalClientPlayerEntity var1, ClientWorld var2, ItemStack var3, BlockPos var4, Direction var5, Vec3d var6) {
        this.updateSelectedHotbarSlot();
        float var7 = (float)(var6.x - var4.getX());
        float var8 = (float)(var6.y - var4.getY());
        float var9 = (float)(var6.z - var4.getZ());
        boolean var10 = false;
        if (!this.minecraft.world.getWorldBorder().contains(var4)) {
            return false;
        }

        if (this.gameMode != WorldSettings__GameMode.SPECTATOR) {
            BlockState var11 = var2.getBlockState(var4);
            if ((!var1.isSneaking() || var1.getDisplayItemInHand() == null) && var11.getBlock().use(var2, var4, var11, var1, var5, var7, var8, var9)) {
                var10 = true;
            }

            if (!var10 && var3 != null && var3.getItem() instanceof BlockItem) {
                BlockItem var12 = (BlockItem)var3.getItem();
                if (!var12.onPlace(var2, var4, var5, var1, var3)) {
                    return false;
                }
            }
        }

        this.networkHandler.sendPacket(new PlayerUseC2SPacket(var4, var5.getId(), var1.inventory.getSelectedItem(), var7, var8, var9));
        if (var10 || this.gameMode == WorldSettings__GameMode.SPECTATOR) {
            return true;
        } else if (var3 == null) {
            return false;
        } else if (this.gameMode.isCreative()) {
            int var14 = var3.getMetadata();
            int var15 = var3.size;
            boolean var13 = var3.useOn(var1, var2, var4, var5, var7, var8, var9);
            var3.setDamage(var14);
            var3.size = var15;
            return var13;
        } else {
            return var3.useOn(var1, var2, var4, var5, var7, var8, var9);
        }
    }

    public boolean useItem(PlayerEntity var1, World var2, ItemStack var3) {
        if (this.gameMode == WorldSettings__GameMode.SPECTATOR) {
            return false;
        }

        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerUseC2SPacket(var1.inventory.getSelectedItem()));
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
        return new LocalClientPlayerEntity(this.minecraft, var1, this.networkHandler, var2);
    }

    public void attackEntity(PlayerEntity var1, Entity var2) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, PlayerInteractEntityC2SPacket__Action.ATTACK));
        if (this.gameMode != WorldSettings__GameMode.SPECTATOR) {
            var1.attack(var2);
        }
    }

    public boolean interactEntity(PlayerEntity var1, Entity var2) {
        this.updateSelectedHotbarSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, PlayerInteractEntityC2SPacket__Action.INTERACT));
        return this.gameMode != WorldSettings__GameMode.SPECTATOR && var1.interact(var2);
    }

    public boolean interactEntityAt(PlayerEntity var1, Entity var2, HitResult var3) {
        this.updateSelectedHotbarSlot();
        Vec3d var4 = new Vec3d(var3.facePos.x - var2.x, var3.facePos.y - var2.y, var3.facePos.z - var2.z);
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, var4));
        return this.gameMode != WorldSettings__GameMode.SPECTATOR && var2.interactAt(var1, var4);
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
        this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket__Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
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

    public boolean isSpectator() {
        return this.gameMode == WorldSettings__GameMode.SPECTATOR;
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isMiningBlock() {
        return this.isMiningBlock;
    }
}

