package net.minecraft.entity.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2055;
import net.minecraft.class_2589;
import net.minecraft.class_2590;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.screen.ingame.ChestScreen;
import net.minecraft.client.gui.screen.ingame.CommandBlockScreen;
import net.minecraft.client.gui.screen.ingame.CraftingTableScreen;
import net.minecraft.client.gui.screen.ingame.DispenserScreen;
import net.minecraft.client.gui.screen.ingame.EnchantingScreen;
import net.minecraft.client.gui.screen.ingame.FurnaceScreen;
import net.minecraft.client.gui.screen.ingame.HopperScreen;
import net.minecraft.client.gui.screen.ingame.HorseScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.gui.screen.ingame.VillagerTradingScreen;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.sound.MinecartSoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.GuiCloseC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerLookC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionLookC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.World;

/**
 * Local client player entity
 */
@Environment(EnvType.CLIENT)
public class ClientPlayerEntity extends AbstractClientPlayerEntity {
    public final ClientPlayNetworkHandler networkHandler;
    private final StatHandler statHandler;
    private double lastX;
    private double lastBaseY;
    private double lastZ;
    private float lastYaw;
    private float lastPitch;
    private boolean lastIsHoldingSneakKey;
    private boolean lastSprinting;
    private int ticksSinceLastPositionPacketSent;
    private boolean field_10636;
    private String serverBrand;
    public Input input;
    protected MinecraftClient client;
    protected int field_1763;
    public int ticksSinceSprintingChanged;
    public float renderYaw;
    public float renderPitch;
    public float lastRenderYaw;
    public float lastRenderPitch;
    private int field_6449;
    private float field_6450;
    public float timeInPortal;
    public float lastTimeInPortal;

    public ClientPlayerEntity(MinecraftClient var1, World var2, ClientPlayNetworkHandler var3, StatHandler var4) {
        super(var2, var3.getProfile());
        this.networkHandler = var3;
        this.statHandler = var4;
        this.client = var1;
        this.dimension = 0;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        return false;
    }

    @Override
    public void heal(float var1) {
    }

    @Override
    public void startRiding(Entity var1) {
        super.startRiding(var1);
        if (var1 instanceof AbstractMinecartEntity) {
            this.client.getSoundManager().play(new MinecartSoundInstance(this, (AbstractMinecartEntity)var1));
        }
    }

    @Override
    public void tick() {
        if (this.world.blockExists(new BlockPos(this.x, 0.0, this.z))) {
            super.tick();
            if (this.hasVehicle()) {
                this.networkHandler.sendPacket(new PlayerLookC2SPacket(this.yaw, this.pitch, this.onGround));
                this.networkHandler.sendPacket(new PlayerInputC2SPacket(this.sidewaysSpeed, this.forwardSpeed, this.input.jumping, this.input.sneaking));
            } else {
                this.sendMovementPackets();
            }
        }
    }

    public void sendMovementPackets() {
        boolean var1 = this.isSprinting();
        if (var1 != this.lastSprinting) {
            if (var1) {
                this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, class_2590.START_SPRINTING));
            } else {
                this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, class_2590.STOP_SPRINTING));
            }

            this.lastSprinting = var1;
        }

        boolean var2 = this.isSneaking();
        if (var2 != this.lastIsHoldingSneakKey) {
            if (var2) {
                this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, class_2590.START_SNEAKING));
            } else {
                this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, class_2590.STOP_SNEAKING));
            }

            this.lastIsHoldingSneakKey = var2;
        }

        if (this.isCamera()) {
            double var3 = this.x - this.lastX;
            double var5 = this.getBoundingBox().minY - this.lastBaseY;
            double var7 = this.z - this.lastZ;
            double var9 = this.yaw - this.lastYaw;
            double var11 = this.pitch - this.lastPitch;
            boolean var13 = var3 * var3 + var5 * var5 + var7 * var7 > 9.0E-4 || this.ticksSinceLastPositionPacketSent >= 20;
            boolean var14 = var9 != 0.0 || var11 != 0.0;
            if (this.vehicle == null) {
                if (var13 && var14) {
                    this.networkHandler
                        .sendPacket(new PlayerPositionLookC2SPacket(this.x, this.getBoundingBox().minY, this.z, this.yaw, this.pitch, this.onGround));
                } else if (var13) {
                    this.networkHandler.sendPacket(new PlayerPositionC2SPacket(this.x, this.getBoundingBox().minY, this.z, this.onGround));
                } else if (var14) {
                    this.networkHandler.sendPacket(new PlayerLookC2SPacket(this.yaw, this.pitch, this.onGround));
                } else {
                    this.networkHandler.sendPacket(new PlayerMoveC2SPacket(this.onGround));
                }
            } else {
                this.networkHandler.sendPacket(new PlayerPositionLookC2SPacket(this.velocityX, -999.0, this.velocityZ, this.yaw, this.pitch, this.onGround));
                var13 = false;
            }

            this.ticksSinceLastPositionPacketSent++;
            if (var13) {
                this.lastX = this.x;
                this.lastBaseY = this.getBoundingBox().minY;
                this.lastZ = this.z;
                this.ticksSinceLastPositionPacketSent = 0;
            }

            if (var14) {
                this.lastYaw = this.yaw;
                this.lastPitch = this.pitch;
            }
        }
    }

    @Override
    public ItemEntity dropSelectedItem(boolean var1) {
        class_2589 var2 = var1 ? class_2589.DROP_ALL_ITEMS : class_2589.DROP_ITEM;
        this.networkHandler.sendPacket(new PlayerActionC2SPacket(var2, BlockPos.ORIGIN, Direction.DOWN));
        return null;
    }

    @Override
    protected void spawnItemEntity(ItemEntity var1) {
    }

    public void sendChatMessage(String var1) {
        this.networkHandler.sendPacket(new ChatMessageC2SPacket(var1));
    }

    @Override
    public void swingHand() {
        super.swingHand();
        this.networkHandler.sendPacket(new HandSwingC2SPacket());
    }

    @Override
    public void requestRespawn() {
        this.networkHandler.sendPacket(new ClientStatusC2SPacket(class_2055.PERFORM_RESPAWN));
    }

    @Override
    protected void applyDamage(DamageSource var1, float var2) {
        if (!this.isInvulnerableTo(var1)) {
            this.setHealth(this.getHealth() - var2);
        }
    }

    @Override
    public void closeHandledScreen() {
        this.networkHandler.sendPacket(new GuiCloseC2SPacket(this.openScreenHandler.syncId));
        this.closeScreen();
    }

    public void closeScreen() {
        this.inventory.setCursorStack(null);
        super.closeHandledScreen();
        this.client.setScreen(null);
    }

    public void updateHealth(float var1) {
        if (this.field_10636) {
            float var2 = this.getHealth() - var1;
            if (var2 <= 0.0F) {
                this.setHealth(var1);
                if (var2 < 0.0F) {
                    this.timeUntilRegen = this.defaultMaxHealth / 2;
                }
            } else {
                this.field_6778 = var2;
                this.setHealth(this.getHealth());
                this.timeUntilRegen = this.defaultMaxHealth;
                this.applyDamage(DamageSource.GENERIC, var2);
                this.hurtTime = this.maxHurtTime = 10;
            }
        } else {
            this.setHealth(var1);
            this.field_10636 = true;
        }
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (var1.localOnly) {
                super.incrementStat(var1, var2);
            }
        }
    }

    @Override
    public void sendAbilitiesUpdate() {
        this.networkHandler.sendPacket(new UpdatePlayerAbilitiesC2SPacket(this.abilities));
    }

    @Override
    public boolean isMainPlayer() {
        return true;
    }

    protected void startRidingJump() {
        this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, class_2590.RIDING_JUMP, (int)(this.getMountJumpStrength() * 100.0F)));
    }

    public void openRidingInventory() {
        this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, class_2590.OPEN_INVENTORY));
    }

    public void setServerBrand(String var1) {
        this.serverBrand = var1;
    }

    public String getServerBrand() {
        return this.serverBrand;
    }

    public StatHandler getStatHandler() {
        return this.statHandler;
    }

    @Override
    public void addMessage(Text var1) {
        this.client.inGameHud.getChatHud().addMessage(var1);
    }

    @Override
    protected boolean pushOutOfBlocks(double var1, double var3, double var5) {
        if (this.noClip) {
            return false;
        }

        BlockPos var7 = new BlockPos(var1, var3, var5);
        double var8 = var1 - var7.getX();
        double var10 = var5 - var7.getZ();
        if (!this.method_9719(var7)) {
            byte var12 = -1;
            double var13 = 9999.0;
            if (this.method_9719(var7.west()) && var8 < var13) {
                var13 = var8;
                var12 = 0;
            }

            if (this.method_9719(var7.east()) && 1.0 - var8 < var13) {
                var13 = 1.0 - var8;
                var12 = 1;
            }

            if (this.method_9719(var7.north()) && var10 < var13) {
                var13 = var10;
                var12 = 4;
            }

            if (this.method_9719(var7.south()) && 1.0 - var10 < var13) {
                var13 = 1.0 - var10;
                var12 = 5;
            }

            float var15 = 0.1F;
            if (var12 == 0) {
                this.velocityX = -var15;
            }

            if (var12 == 1) {
                this.velocityX = var15;
            }

            if (var12 == 4) {
                this.velocityZ = -var15;
            }

            if (var12 == 5) {
                this.velocityZ = var15;
            }
        }

        return false;
    }

    private boolean method_9719(BlockPos var1) {
        return !this.world.getBlockState(var1).getBlock().isFullCube() && !this.world.getBlockState(var1.up()).getBlock().isFullCube();
    }

    @Override
    public void setSprinting(boolean var1) {
        super.setSprinting(var1);
        this.ticksSinceSprintingChanged = var1 ? 600 : 0;
    }

    public void setExperience(float var1, int var2, int var3) {
        this.experienceProgress = var1;
        this.totalExperience = var2;
        this.experienceLevel = var3;
    }

    @Override
    public void sendMessage(Text var1) {
        this.client.inGameHud.getChatHud().addMessage(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 0;
    }

    @Override
    public BlockPos getBlockPos() {
        return new BlockPos(this.x + 0.5, this.y + 0.5, this.z + 0.5);
    }

    @Override
    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this.x, this.y, this.z, var1, var2, var3, false);
    }

    @Override
    public boolean canMoveVoluntarily() {
        return true;
    }

    public boolean isRidingHorse() {
        return this.vehicle != null && this.vehicle instanceof HorseBaseEntity && ((HorseBaseEntity)this.vehicle).isSaddled();
    }

    public float getMountJumpStrength() {
        return this.field_6450;
    }

    @Override
    public void openEditSignScreen(SignBlockEntity var1) {
        this.client.setScreen(new SignEditScreen(var1));
    }

    @Override
    public void openCommandBlockScreen(CommandBlockExecutor var1) {
        this.client.setScreen(new CommandBlockScreen(var1));
    }

    @Override
    public void openBookEditScreen(ItemStack var1) {
        Item var2 = var1.getItem();
        if (var2 == Items.WRITABLE_BOOK) {
            this.client.setScreen(new BookEditScreen(this, var1, true));
        }
    }

    @Override
    public void openInventory(Inventory var1) {
        String var2 = var1 instanceof NamedScreenHandlerFactory ? ((NamedScreenHandlerFactory)var1).getId() : "minecraft:container";
        if ("minecraft:chest".equals(var2)) {
            this.client.setScreen(new ChestScreen(this.inventory, var1));
        } else if ("minecraft:hopper".equals(var2)) {
            this.client.setScreen(new HopperScreen(this.inventory, var1));
        } else if ("minecraft:furnace".equals(var2)) {
            this.client.setScreen(new FurnaceScreen(this.inventory, var1));
        } else if ("minecraft:brewing_stand".equals(var2)) {
            this.client.setScreen(new BrewingStandScreen(this.inventory, var1));
        } else if ("minecraft:beacon".equals(var2)) {
            this.client.setScreen(new BeaconScreen(this.inventory, var1));
        } else if (!"minecraft:dispenser".equals(var2) && !"minecraft:dropper".equals(var2)) {
            this.client.setScreen(new ChestScreen(this.inventory, var1));
        } else {
            this.client.setScreen(new DispenserScreen(this.inventory, var1));
        }
    }

    @Override
    public void openHorseInventory(HorseBaseEntity var1, Inventory var2) {
        this.client.setScreen(new HorseScreen(this.inventory, var2, var1));
    }

    @Override
    public void openHandledScreen(NamedScreenHandlerFactory var1) {
        String var2 = var1.getId();
        if ("minecraft:crafting_table".equals(var2)) {
            this.client.setScreen(new CraftingTableScreen(this.inventory, this.world));
        } else if ("minecraft:enchanting_table".equals(var2)) {
            this.client.setScreen(new EnchantingScreen(this.inventory, this.world, var1));
        } else if ("minecraft:anvil".equals(var2)) {
            this.client.setScreen(new AnvilScreen(this.inventory, this.world));
        }
    }

    @Override
    public void openTradingScreen(Trader var1) {
        this.client.setScreen(new VillagerTradingScreen(this.inventory, var1, this.world));
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.client.particleManager.addEmitter(var1, ParticleType.CRIT);
    }

    @Override
    public void addEnchantedHitParticles(Entity var1) {
        this.client.particleManager.addEmitter(var1, ParticleType.CRIT_MAGIC);
    }

    @Override
    public boolean isSneaking() {
        boolean var1 = this.input != null ? this.input.sneaking : false;
        return var1 && !this.inBed;
    }

    @Override
    public void tickNewAi() {
        super.tickNewAi();
        if (this.isCamera()) {
            this.sidewaysSpeed = this.input.movementSideways;
            this.forwardSpeed = this.input.movementForward;
            this.jumping = this.input.jumping;
            this.lastRenderYaw = this.renderYaw;
            this.lastRenderPitch = this.renderPitch;
            this.renderPitch = (float)(this.renderPitch + (this.pitch - this.renderPitch) * 0.5);
            this.renderYaw = (float)(this.renderYaw + (this.yaw - this.renderYaw) * 0.5);
        }
    }

    protected boolean isCamera() {
        return this.client.getCameraEntity() == this;
    }

    @Override
    public void tickMovement() {
        if (this.ticksSinceSprintingChanged > 0) {
            this.ticksSinceSprintingChanged--;
            if (this.ticksSinceSprintingChanged == 0) {
                this.setSprinting(false);
            }
        }

        if (this.field_1763 > 0) {
            this.field_1763--;
        }

        this.lastTimeInPortal = this.timeInPortal;
        if (this.changingDimension) {
            if (this.client.currentScreen != null && !this.client.currentScreen.shouldPauseGame()) {
                this.client.setScreen(null);
            }

            if (this.timeInPortal == 0.0F) {
                this.client.getSoundManager().play(PositionedSoundInstance.master(new Identifier("portal.trigger"), this.random.nextFloat() * 0.4F + 0.8F));
            }

            this.timeInPortal += 0.0125F;
            if (this.timeInPortal >= 1.0F) {
                this.timeInPortal = 1.0F;
            }

            this.changingDimension = false;
        } else if (this.hasStatusEffect(StatusEffect.NAUSEA) && this.getEffectInstance(StatusEffect.NAUSEA).getDuration() > 60) {
            this.timeInPortal += 0.006666667F;
            if (this.timeInPortal > 1.0F) {
                this.timeInPortal = 1.0F;
            }
        } else {
            if (this.timeInPortal > 0.0F) {
                this.timeInPortal -= 0.05F;
            }

            if (this.timeInPortal < 0.0F) {
                this.timeInPortal = 0.0F;
            }
        }

        if (this.netherPortalCooldown > 0) {
            this.netherPortalCooldown--;
        }

        boolean var1 = this.input.jumping;
        boolean var2 = this.input.sneaking;
        float var3 = 0.8F;
        boolean var4 = this.input.movementForward >= var3;
        this.input.tick();
        if (this.isUsingItem() && !this.hasVehicle()) {
            this.input.movementSideways *= 0.2F;
            this.input.movementForward *= 0.2F;
            this.field_1763 = 0;
        }

        this.pushOutOfBlocks(this.x - this.width * 0.35, this.getBoundingBox().minY + 0.5, this.z + this.width * 0.35);
        this.pushOutOfBlocks(this.x - this.width * 0.35, this.getBoundingBox().minY + 0.5, this.z - this.width * 0.35);
        this.pushOutOfBlocks(this.x + this.width * 0.35, this.getBoundingBox().minY + 0.5, this.z - this.width * 0.35);
        this.pushOutOfBlocks(this.x + this.width * 0.35, this.getBoundingBox().minY + 0.5, this.z + this.width * 0.35);
        boolean var5 = this.getHungerManager().getFoodLevel() > 6.0F || this.abilities.allowFlying;
        if (this.onGround
            && !var2
            && !var4
            && this.input.movementForward >= var3
            && !this.isSprinting()
            && var5
            && !this.isUsingItem()
            && !this.hasStatusEffect(StatusEffect.BLINDNESS)) {
            if (this.field_1763 <= 0 && !this.client.options.sprintKey.isPressed()) {
                this.field_1763 = 7;
            } else {
                this.setSprinting(true);
            }
        }

        if (!this.isSprinting()
            && this.input.movementForward >= var3
            && var5
            && !this.isUsingItem()
            && !this.hasStatusEffect(StatusEffect.BLINDNESS)
            && this.client.options.sprintKey.isPressed()) {
            this.setSprinting(true);
        }

        if (this.isSprinting() && (this.input.movementForward < var3 || this.horizontalCollision || !var5)) {
            this.setSprinting(false);
        }

        if (this.abilities.allowFlying) {
            if (this.client.interactionManager.isFlyingLocked()) {
                if (!this.abilities.flying) {
                    this.abilities.flying = true;
                    this.sendAbilitiesUpdate();
                }
            } else if (!var1 && this.input.jumping) {
                if (this.abilityResyncCountdown == 0) {
                    this.abilityResyncCountdown = 7;
                } else {
                    this.abilities.flying = !this.abilities.flying;
                    this.sendAbilitiesUpdate();
                    this.abilityResyncCountdown = 0;
                }
            }
        }

        if (this.abilities.flying && this.isCamera()) {
            if (this.input.sneaking) {
                this.velocityY = this.velocityY - this.abilities.getFlySpeed() * 3.0F;
            }

            if (this.input.jumping) {
                this.velocityY = this.velocityY + this.abilities.getFlySpeed() * 3.0F;
            }
        }

        if (this.isRidingHorse()) {
            if (this.field_6449 < 0) {
                this.field_6449++;
                if (this.field_6449 == 0) {
                    this.field_6450 = 0.0F;
                }
            }

            if (var1 && !this.input.jumping) {
                this.field_6449 = -10;
                this.startRidingJump();
            } else if (!var1 && this.input.jumping) {
                this.field_6449 = 0;
                this.field_6450 = 0.0F;
            } else if (var1) {
                this.field_6449++;
                if (this.field_6449 < 10) {
                    this.field_6450 = this.field_6449 * 0.1F;
                } else {
                    this.field_6450 = 0.8F + 2.0F / (this.field_6449 - 9) * 0.1F;
                }
            }
        } else {
            this.field_6450 = 0.0F;
        }

        super.tickMovement();
        if (this.onGround && this.abilities.flying && !this.client.interactionManager.isFlyingLocked()) {
            this.abilities.flying = false;
            this.sendAbilitiesUpdate();
        }
    }
}

