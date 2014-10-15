package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2062;
import net.minecraft.class_2589;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.ClientPlayerEntity;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ClientPlayerInteractionManager {
    private final MinecraftClient client;
    private final ClientPlayNetworkHandler networkHandler;
    private BlockPos currentBreakingPos = new BlockPos(-1, -1, -1);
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

    public static void breakBlockOrFire(MinecraftClient var0, ClientPlayerInteractionManager var1, BlockPos var2, Direction var3) {
        if (!var0.world.extinguishFire(var0.player, var2, var3)) {
            var1.breakBlock(var2, var3);
        }
    }

    public void copyAbilities(PlayerEntity var1) {
        this.gameMode.gameModeAbilities(var1.abilities);
    }

    public boolean isSpectator() {
        return this.gameMode == GameMode.SPECTATOR;
    }

    public void setGameMode(GameMode var1) {
        this.gameMode = var1;
        this.gameMode.gameModeAbilities(this.client.player.abilities);
    }

    public void flipPlayer(PlayerEntity var1) {
        var1.yaw = -180.0F;
    }

    public boolean hasStatusBars() {
        return this.gameMode.canBeDamaged();
    }

    public boolean breakBlock(BlockPos var1, Direction var2) {
        if (this.gameMode.isAdventure()) {
            if (this.gameMode == GameMode.SPECTATOR) {
                return false;
            }

            if (!this.client.player.canModifyWorld()) {
                Block var3 = this.client.world.getBlockState(var1).getBlock();
                ItemStack var4 = this.client.player.getMainHandStack();
                if (var4 == null) {
                    return false;
                }

                if (!var4.canDestroy(var3)) {
                    return false;
                }
            }
        }

        if (this.gameMode.isCreative() && this.client.player.getStackInHand() != null && this.client.player.getStackInHand().getItem() instanceof SwordItem) {
            return false;
        }

        ClientWorld var8 = this.client.world;
        BlockState var9 = var8.getBlockState(var1);
        Block var5 = var9.getBlock();
        if (var5.getMaterial() == Material.AIR) {
            return false;
        }

        var8.syncGlobalEvent(2001, var1, Block.getByBlockState(var9));
        boolean var6 = var8.setAir(var1);
        if (var6) {
            var5.onBreakByPlayer(var8, var1, var9);
        }

        this.currentBreakingPos = new BlockPos(this.currentBreakingPos.getX(), -1, this.currentBreakingPos.getZ());
        if (!this.gameMode.isCreative()) {
            ItemStack var7 = this.client.player.getMainHandStack();
            if (var7 != null) {
                var7.onBlockBroken(var8, var5, var1, this.client.player);
                if (var7.count == 0) {
                    this.client.player.removeSelectedSlotItem();
                }
            }
        }

        return var6;
    }

    public boolean attackBlock(BlockPos var1, Direction var2) {
        if (this.gameMode.isAdventure()) {
            if (this.gameMode == GameMode.SPECTATOR) {
                return false;
            }

            if (!this.client.player.canModifyWorld()) {
                Block var3 = this.client.world.getBlockState(var1).getBlock();
                ItemStack var4 = this.client.player.getMainHandStack();
                if (var4 == null) {
                    return false;
                }

                if (!var4.canDestroy(var3)) {
                    return false;
                }
            }
        }

        if (!this.client.world.getWorldBorder().contains(var1)) {
            return false;
        }

        if (this.gameMode.isCreative()) {
            this.networkHandler.sendPacket(new PlayerActionC2SPacket(class_2589.START_DESTROY_BLOCK, var1, var2));
            breakBlockOrFire(this.client, this, var1, var2);
            this.blockBreakingCooldown = 5;
        } else if (!this.breakingBlock || !this.isCurrentlyBreaking(var1)) {
            if (this.breakingBlock) {
                this.networkHandler.sendPacket(new PlayerActionC2SPacket(class_2589.ABORT_DESTROY_BLOCK, this.currentBreakingPos, var2));
            }

            this.networkHandler.sendPacket(new PlayerActionC2SPacket(class_2589.START_DESTROY_BLOCK, var1, var2));
            Block var5 = this.client.world.getBlockState(var1).getBlock();
            boolean var6 = var5.getMaterial() != Material.AIR;
            if (var6 && this.currentBreakingProgress == 0.0F) {
                var5.onBlockBreakStart(this.client.world, var1, this.client.player);
            }

            if (var6 && var5.calcBlockBreakingData(this.client.player, this.client.player.world, var1) >= 1.0F) {
                this.breakBlock(var1, var2);
            } else {
                this.breakingBlock = true;
                this.currentBreakingPos = var1;
                this.selectedStack = this.client.player.getStackInHand();
                this.currentBreakingProgress = 0.0F;
                this.blockBreakingSoundCooldown = 0.0F;
                this.client
                    .world
                    .setBlockBreakingInfo(this.client.player.getEntityId(), this.currentBreakingPos, (int)(this.currentBreakingProgress * 10.0F) - 1);
            }
        }

        return true;
    }

    public void cancelBlockBreaking() {
        if (this.breakingBlock) {
            this.networkHandler.sendPacket(new PlayerActionC2SPacket(class_2589.ABORT_DESTROY_BLOCK, this.currentBreakingPos, Direction.DOWN));
            this.breakingBlock = false;
            this.currentBreakingProgress = 0.0F;
            this.client.world.setBlockBreakingInfo(this.client.player.getEntityId(), this.currentBreakingPos, -1);
        }
    }

    public boolean updateBlockBreakingProgress(BlockPos var1, Direction var2) {
        this.syncSelectedSlot();
        if (this.blockBreakingCooldown > 0) {
            this.blockBreakingCooldown--;
            return true;
        }

        if (this.gameMode.isCreative() && this.client.world.getWorldBorder().contains(var1)) {
            this.blockBreakingCooldown = 5;
            this.networkHandler.sendPacket(new PlayerActionC2SPacket(class_2589.START_DESTROY_BLOCK, var1, var2));
            breakBlockOrFire(this.client, this, var1, var2);
            return true;
        }

        if (this.isCurrentlyBreaking(var1)) {
            Block var3 = this.client.world.getBlockState(var1).getBlock();
            if (var3.getMaterial() == Material.AIR) {
                this.breakingBlock = false;
                return false;
            }

            this.currentBreakingProgress = this.currentBreakingProgress + var3.calcBlockBreakingData(this.client.player, this.client.player.world, var1);
            if (this.blockBreakingSoundCooldown % 4.0F == 0.0F) {
                this.client
                    .getSoundManager()
                    .play(
                        new PositionedSoundInstance(
                            new Identifier(var3.soundGroup.getStepId()),
                            (var3.soundGroup.getVolume() + 1.0F) / 8.0F,
                            var3.soundGroup.getPitch() * 0.5F,
                            var1.getX() + 0.5F,
                            var1.getY() + 0.5F,
                            var1.getZ() + 0.5F
                        )
                    );
            }

            this.blockBreakingSoundCooldown++;
            if (this.currentBreakingProgress >= 1.0F) {
                this.breakingBlock = false;
                this.networkHandler.sendPacket(new PlayerActionC2SPacket(class_2589.STOP_DESTROY_BLOCK, var1, var2));
                this.breakBlock(var1, var2);
                this.currentBreakingProgress = 0.0F;
                this.blockBreakingSoundCooldown = 0.0F;
                this.blockBreakingCooldown = 5;
            }

            this.client.world.setBlockBreakingInfo(this.client.player.getEntityId(), this.currentBreakingPos, (int)(this.currentBreakingProgress * 10.0F) - 1);
            return true;
        } else {
            return this.attackBlock(var1, var2);
        }
    }

    public float getReachDistance() {
        return this.gameMode.isCreative() ? 5.0F : 4.5F;
    }

    public void tick() {
        this.syncSelectedSlot();
        if (this.networkHandler.getClientConnection().isOpen()) {
            this.networkHandler.getClientConnection().tick();
        } else {
            this.networkHandler.getClientConnection().handleDisconnection();
        }
    }

    private boolean isCurrentlyBreaking(BlockPos var1) {
        ItemStack var2 = this.client.player.getStackInHand();
        boolean var3 = this.selectedStack == null && var2 == null;
        if (this.selectedStack != null && var2 != null) {
            var3 = var2.getItem() == this.selectedStack.getItem()
                && ItemStack.equalsIgnoreDamage(var2, this.selectedStack)
                && (var2.isDamageable() || var2.getData() == this.selectedStack.getData());
        }

        return var1.equals(this.currentBreakingPos) && var3;
    }

    private void syncSelectedSlot() {
        int var1 = this.client.player.inventory.selectedSlot;
        if (var1 != this.lastSelectedSlot) {
            this.lastSelectedSlot = var1;
            this.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.lastSelectedSlot));
        }
    }

    public boolean onRightClick(ClientPlayerEntity var1, ClientWorld var2, ItemStack var3, BlockPos var4, Direction var5, Vec3d var6) {
        this.syncSelectedSlot();
        float var7 = (float)(var6.x - var4.getX());
        float var8 = (float)(var6.y - var4.getY());
        float var9 = (float)(var6.z - var4.getZ());
        boolean var10 = false;
        if (!this.client.world.getWorldBorder().contains(var4)) {
            return false;
        }

        if (this.gameMode != GameMode.SPECTATOR) {
            BlockState var11 = var2.getBlockState(var4);
            if ((!var1.isSneaking() || var1.getStackInHand() == null) && var11.getBlock().onUse(var2, var4, var11, var1, var5, var7, var8, var9)) {
                var10 = true;
            }

            if (!var10 && var3 != null && var3.getItem() instanceof BlockItem) {
                BlockItem var12 = (BlockItem)var3.getItem();
                if (!var12.canPlaceItemBlock(var2, var4, var5, var1, var3)) {
                    return false;
                }
            }
        }

        this.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(var4, var5.getId(), var1.inventory.getMainHandStack(), var7, var8, var9));
        if (var10 || this.gameMode == GameMode.SPECTATOR) {
            return true;
        } else if (var3 == null) {
            return false;
        } else if (this.gameMode.isCreative()) {
            int var14 = var3.getData();
            int var15 = var3.count;
            boolean var13 = var3.use(var1, var2, var4, var5, var7, var8, var9);
            var3.setDamage(var14);
            var3.count = var15;
            return var13;
        } else {
            return var3.use(var1, var2, var4, var5, var7, var8, var9);
        }
    }

    public boolean interactItem(PlayerEntity var1, World var2, ItemStack var3) {
        if (this.gameMode == GameMode.SPECTATOR) {
            return false;
        }

        this.syncSelectedSlot();
        this.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(var1.inventory.getMainHandStack()));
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

    public ClientPlayerEntity createPlayer(World var1, StatHandler var2) {
        return new ClientPlayerEntity(this.client, var1, this.networkHandler, var2);
    }

    public void attackEntity(PlayerEntity var1, Entity var2) {
        this.syncSelectedSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, class_2062.ATTACK));
        if (this.gameMode != GameMode.SPECTATOR) {
            var1.attack(var2);
        }
    }

    public boolean interactEntity(PlayerEntity var1, Entity var2) {
        this.syncSelectedSlot();
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, class_2062.INTERACT));
        return this.gameMode != GameMode.SPECTATOR && var1.method_3215(var2);
    }

    public boolean interactEntityAtLocation(PlayerEntity var1, Entity var2, BlockHitResult var3) {
        this.syncSelectedSlot();
        Vec3d var4 = new Vec3d(var3.pos.x - var2.x, var3.pos.y - var2.y, var3.pos.z - var2.z);
        this.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(var2, var4));
        return this.gameMode != GameMode.SPECTATOR && var2.interactAt(var1, var4);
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
        this.networkHandler.sendPacket(new PlayerActionC2SPacket(class_2589.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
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
        return this.client.player.hasVehicle() && this.client.player.vehicle instanceof HorseBaseEntity;
    }

    public boolean isFlyingLocked() {
        return this.gameMode == GameMode.SPECTATOR;
    }

    public GameMode method_9667() {
        return this.gameMode;
    }

    public boolean isBreakingBlock() {
        return this.breakingBlock;
    }
}

