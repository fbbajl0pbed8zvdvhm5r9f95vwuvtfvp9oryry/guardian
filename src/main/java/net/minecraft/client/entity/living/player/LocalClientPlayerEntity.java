package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.entity.particle.EmitterParticle;
import net.minecraft.client.entity.particle.EntityPickupParticle;
import net.minecraft.client.gui.screen.CommandBlockScreen;
import net.minecraft.client.gui.screen.inventory.BookEditScreen;
import net.minecraft.client.gui.screen.inventory.menu.AnvilScreen;
import net.minecraft.client.gui.screen.inventory.menu.BeaconScreen;
import net.minecraft.client.gui.screen.inventory.menu.BrewingStandScreen;
import net.minecraft.client.gui.screen.inventory.menu.ChestScreen;
import net.minecraft.client.gui.screen.inventory.menu.CraftingTableScreen;
import net.minecraft.client.gui.screen.inventory.menu.DispenserScreen;
import net.minecraft.client.gui.screen.inventory.menu.EnchantingTableScreen;
import net.minecraft.client.gui.screen.inventory.menu.FurnaceScreen;
import net.minecraft.client.gui.screen.inventory.menu.HopperScreen;
import net.minecraft.client.gui.screen.inventory.menu.HorseScreen;
import net.minecraft.client.gui.screen.inventory.menu.SignEditScreen;
import net.minecraft.client.gui.screen.inventory.menu.VillagerScreen;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.sound.instance.MinecartWithPlayerSoundInstance;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket__Status;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket__Action;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket__Angles;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket__Position;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket__PositionAndAngles;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket__Action;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.Trader;

@Environment(EnvType.CLIENT)
public class LocalClientPlayerEntity extends ClientPlayerEntity {
    public final ClientPlayNetworkHandler networkHandler;
    private final PlayerStats stats;
    private double sentX;
    private double sentY;
    private double sentZ;
    private float sentYaw;
    private float sentPitch;
    private boolean sentSneaking;
    private boolean sentSprinting;
    private int ticksSinceSentPosition;
    private boolean healthInitialized;
    private String serverBrand;
    public Input input;
    protected Minecraft minecraft;
    protected int doubleTapSprintTime;
    public int sprintTimer;
    public float easedYaw;
    public float easedPitch;
    public float lastEasedYaw;
    public float lastEasedPitch;
    private int horseJumpTimer;
    private float horseJumpSize;
    public float portalTime;
    public float lastPortalTime;

    public LocalClientPlayerEntity(Minecraft var1, World var2, Session var3, ClientPlayNetworkHandler var4, PlayerStats var5) {
        super(var2, var3.getProfile());
        this.networkHandler = var4;
        this.stats = var5;
        this.minecraft = var1;
        this.dimension = 0;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        return false;
    }

    @Override
    public void heal(float var1) {
    }

    @Override
    public void startRiding(Entity var1) {
        super.startRiding(var1);
        if (var1 instanceof MinecartEntity) {
            this.minecraft.getSoundManager().play(new MinecartWithPlayerSoundInstance(this, (MinecartEntity)var1));
        }
    }

    @Override
    public void tick() {
        if (this.world.isChunkLoaded(new BlockPos(this.x, 0.0, this.z))) {
            super.tick();
            if (this.isRiding()) {
                this.networkHandler.sendPacket(new PlayerMoveC2SPacket__Angles(this.yaw, this.pitch, this.onGround));
                this.networkHandler.sendPacket(new PlayerInputC2SPacket(this.sidewaysSpeed, this.forwardSpeed, this.input.jumping, this.input.sneaking));
            } else {
                this.sendMovementToServer();
            }
        }
    }

    public void sendMovementToServer() {
        boolean var1 = this.isSprinting();
        if (var1 != this.sentSprinting) {
            if (var1) {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket__Action.START_SPRINTING));
            } else {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket__Action.STOP_SPRINTING));
            }

            this.sentSprinting = var1;
        }

        boolean var2 = this.isSneaking();
        if (var2 != this.sentSneaking) {
            if (var2) {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket__Action.START_SNEAKING));
            } else {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket__Action.STOP_SNEAKING));
            }

            this.sentSneaking = var2;
        }

        double var3 = this.x - this.sentX;
        double var5 = this.shape.minY - this.sentY;
        double var7 = this.z - this.sentZ;
        double var9 = this.yaw - this.sentYaw;
        double var11 = this.pitch - this.sentPitch;
        boolean var13 = var3 * var3 + var5 * var5 + var7 * var7 > 9.0E-4 || this.ticksSinceSentPosition >= 20;
        boolean var14 = var9 != 0.0 || var11 != 0.0;
        if (this.vehicle != null) {
            this.networkHandler
                .sendPacket(new PlayerMoveC2SPacket__PositionAndAngles(this.velocityX, -999.0, -999.0, this.velocityZ, this.yaw, this.pitch, this.onGround));
            var13 = false;
        } else if (var13 && var14) {
            this.networkHandler
                .sendPacket(new PlayerMoveC2SPacket__PositionAndAngles(this.x, this.shape.minY, this.y, this.z, this.yaw, this.pitch, this.onGround));
        } else if (var13) {
            this.networkHandler.sendPacket(new PlayerMoveC2SPacket__Position(this.x, this.shape.minY, this.y, this.z, this.onGround));
        } else if (var14) {
            this.networkHandler.sendPacket(new PlayerMoveC2SPacket__Angles(this.yaw, this.pitch, this.onGround));
        } else {
            this.networkHandler.sendPacket(new PlayerMoveC2SPacket(this.onGround));
        }

        this.ticksSinceSentPosition++;
        if (var13) {
            this.sentX = this.x;
            this.sentY = this.shape.minY;
            this.sentZ = this.z;
            this.ticksSinceSentPosition = 0;
        }

        if (var14) {
            this.sentYaw = this.yaw;
            this.sentPitch = this.pitch;
        }
    }

    @Override
    public ItemEntity dropItem(boolean var1) {
        PlayerHandActionC2SPacket__Action var2 = var1 ? PlayerHandActionC2SPacket__Action.DROP_ALL_ITEMS : PlayerHandActionC2SPacket__Action.DROP_ITEM;
        this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(var2, BlockPos.ORIGIN, Direction.DOWN));
        return null;
    }

    @Override
    protected void spawnItem(ItemEntity var1) {
    }

    public void sendChat(String var1) {
        this.networkHandler.sendPacket(new ChatMessageC2SPacket(var1));
    }

    @Override
    public void swingArm() {
        super.swingArm();
        this.networkHandler.sendPacket(new ArmSwingC2SPacket());
    }

    @Override
    public void respawn() {
        this.networkHandler.sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket__Status.PERFORM_RESPAWN));
    }

    @Override
    protected void applyDamage(DamageSource var1, float var2) {
        if (!this.isInvulnerable(var1)) {
            this.setHealth(this.getHealth() - var2);
        }
    }

    @Override
    public void closeMenu() {
        this.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(this.menu.networkId));
        this.doCloseMenu();
    }

    public void doCloseMenu() {
        this.inventory.setCursorItem(null);
        super.closeMenu();
        this.minecraft.openScreen(null);
    }

    public void damageTo(float var1) {
        if (this.healthInitialized) {
            float var2 = this.getHealth() - var1;
            if (var2 <= 0.0F) {
                this.setHealth(var1);
                if (var2 < 0.0F) {
                    this.invulnerableTimer = this.invulnerableTicks / 2;
                }
            } else {
                this.lastDamageTaken = var2;
                this.setHealth(this.getHealth());
                this.invulnerableTimer = this.invulnerableTicks;
                this.applyDamage(DamageSource.GENERIC, var2);
                this.damagedTimer = this.damagedTime = 10;
            }
        } else {
            this.setHealth(var1);
            this.healthInitialized = true;
        }
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (var1.local) {
                super.incrementStat(var1, var2);
            }
        }
    }

    @Override
    public void syncAbilities() {
        this.networkHandler.sendPacket(new PlayerAbilitiesC2SPacket(this.abilities));
    }

    protected void startRidingJump() {
        this.networkHandler
            .sendPacket(
                new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket__Action.RIDING_JUMP, (int)(this.getRidingJumpProgress() * 100.0F))
            );
    }

    public void openRidingInventory() {
        this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket__Action.OPEN_HORSE_INVENTORY));
    }

    public void setServerBrand(String var1) {
        this.serverBrand = var1;
    }

    public String getServerBrand() {
        return this.serverBrand;
    }

    public PlayerStats getStats() {
        return this.stats;
    }

    @Override
    public void addMessage(Text var1) {
        this.minecraft.gui.getChat().addMessage(var1);
    }

    @Override
    protected boolean pushAwayFrom(double var1, double var3, double var5) {
        BlockPos var7 = new BlockPos(var1, var3, var5);
        double var8 = var1 - var7.getX();
        double var10 = var5 - var7.getZ();
        if (!this.canSurvive(var7)) {
            byte var12 = -1;
            double var13 = 9999.0;
            if (this.canSurvive(var7.west()) && var8 < var13) {
                var13 = var8;
                var12 = 0;
            }

            if (this.canSurvive(var7.east()) && 1.0 - var8 < var13) {
                var13 = 1.0 - var8;
                var12 = 1;
            }

            if (this.canSurvive(var7.north()) && var10 < var13) {
                var13 = var10;
                var12 = 4;
            }

            if (this.canSurvive(var7.south()) && 1.0 - var10 < var13) {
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

    private boolean canSurvive(BlockPos var1) {
        return !this.world.getBlock(var1).isSolid() && !this.world.getBlock(var1.up()).isSolid();
    }

    @Override
    public void setSprinting(boolean var1) {
        super.setSprinting(var1);
        this.sprintTimer = var1 ? 600 : 0;
    }

    public void setXp(float var1, int var2, int var3) {
        this.xpProgress = var1;
        this.xp = var2;
        this.xpLevel = var3;
    }

    @Override
    public void sendMessage(Text var1) {
        this.minecraft.gui.getChat().addMessage(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 0;
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return new BlockPos(this.x + 0.5, this.y + 0.5, this.z + 0.5);
    }

    @Override
    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this.x, this.y - this.eyeHeight, this.z, var1, var2, var3, false);
    }

    @Override
    public boolean isLocallyControlled() {
        return true;
    }

    public boolean isRidingRideableMob() {
        return this.vehicle != null && this.vehicle instanceof HorseBaseEntity;
    }

    public float getRidingJumpProgress() {
        return this.horseJumpSize;
    }

    @Override
    public void openSignEditor(BlockEntity var1) {
        if (var1 instanceof SignBlockEntity) {
            this.minecraft.openScreen(new SignEditScreen((SignBlockEntity)var1));
        } else if (var1 instanceof CommandBlockBlockEntity) {
            this.minecraft.openScreen(new CommandBlockScreen(((CommandBlockBlockEntity)var1).getCommandExecutor()));
        }
    }

    @Override
    public void openCommandBlockMenu(CommandExecutor var1) {
        this.minecraft.openScreen(new CommandBlockScreen(var1));
    }

    @Override
    public void openEditBookScreen(ItemStack var1) {
        Item var2 = var1.getItem();
        if (var2 == Items.WRITTEN_BOOK) {
            this.minecraft.openScreen(new BookEditScreen(this, var1, false));
        } else if (var2 == Items.WRITABLE_BOOK) {
            this.minecraft.openScreen(new BookEditScreen(this, var1, true));
        }
    }

    @Override
    public void openChestMenu(Inventory var1) {
        this.minecraft.openScreen(new ChestScreen(this.inventory, var1));
    }

    @Override
    public void openLockableMenu(LockableMenuProvider var1) {
        String var2 = var1.getMenuType();
        if ("minecraft:chest".equals(var2)) {
            this.minecraft.openScreen(new ChestScreen(this.inventory, var1));
        } else if ("minecraft:hopper".equals(var2)) {
            this.minecraft.openScreen(new HopperScreen(this.inventory, var1));
        } else if ("minecraft:furnace".equals(var2)) {
            this.minecraft.openScreen(new FurnaceScreen(this.inventory, var1));
        } else if ("minecraft:brewing_stand".equals(var2)) {
            this.minecraft.openScreen(new BrewingStandScreen(this.inventory, var1));
        } else if ("minecraft:beacon".equals(var2)) {
            this.minecraft.openScreen(new BeaconScreen(this.inventory, var1));
        } else if ("minecraft:dispenser".equals(var2) || "minecraft:dropper".equals(var2)) {
            this.minecraft.openScreen(new DispenserScreen(this.inventory, var1));
        }
    }

    @Override
    public void openHorseMenu(HorseBaseEntity var1, Inventory var2) {
        this.minecraft.openScreen(new HorseScreen(this.inventory, var2, var1));
    }

    @Override
    public void openMenu(MenuProvider var1) {
        String var2 = var1.getMenuType();
        if ("minecraft:crafting_table".equals(var2)) {
            this.minecraft.openScreen(new CraftingTableScreen(this.inventory, this.world));
        } else if ("minecraft:enchanting_table".equals(var2)) {
            this.minecraft.openScreen(new EnchantingTableScreen(this.inventory, this.world, var1));
        } else if ("minecraft:anvil".equals(var2)) {
            this.minecraft.openScreen(new AnvilScreen(this.inventory, this.world));
        }
    }

    @Override
    public void openTraderMenu(Trader var1) {
        this.minecraft.openScreen(new VillagerScreen(this.inventory, var1, this.world));
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.minecraft.particleManager.add(new EmitterParticle(this.minecraft.world, var1));
    }

    @Override
    public void addEnchantedCritParticles(Entity var1) {
        EmitterParticle var2 = new EmitterParticle(this.minecraft.world, var1, "magicCrit");
        this.minecraft.particleManager.add(var2);
    }

    @Override
    public void sendPickup(Entity var1, int var2) {
        this.minecraft.particleManager.add(new EntityPickupParticle(this.minecraft.world, var1, this, -0.5F));
    }

    @Override
    public boolean isSneaking() {
        return this.input.sneaking && !this.sleeping;
    }

    @Override
    public void aiTick() {
        super.aiTick();
        this.sidewaysSpeed = this.input.movementSideways;
        this.forwardSpeed = this.input.movementForward;
        this.jumping = this.input.jumping;
        this.lastEasedYaw = this.easedYaw;
        this.lastEasedPitch = this.easedPitch;
        this.easedPitch = (float)(this.easedPitch + (this.pitch - this.easedPitch) * 0.5);
        this.easedYaw = (float)(this.easedYaw + (this.yaw - this.easedYaw) * 0.5);
    }

    @Override
    public void mobTick() {
        if (this.sprintTimer > 0) {
            this.sprintTimer--;
            if (this.sprintTimer == 0) {
                this.setSprinting(false);
            }
        }

        if (this.doubleTapSprintTime > 0) {
            this.doubleTapSprintTime--;
        }

        if (this.minecraft.interactionManager.hidesGui()) {
            this.x = this.z = 0.5;
            this.x = 0.0;
            this.z = 0.0;
            this.yaw = this.ticks / 12.0F;
            this.pitch = 10.0F;
            this.y = 68.5;
        } else {
            this.lastPortalTime = this.portalTime;
            if (this.inPortal) {
                if (this.minecraft.screen != null) {
                    this.minecraft.openScreen(null);
                }

                if (this.portalTime == 0.0F) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.of(new Identifier("portal.trigger"), this.random.nextFloat() * 0.4F + 0.8F));
                }

                this.portalTime += 0.0125F;
                if (this.portalTime >= 1.0F) {
                    this.portalTime = 1.0F;
                }

                this.inPortal = false;
            } else if (this.hasStatusEffect(StatusEffect.NAUSEA) && this.getEffectInstance(StatusEffect.NAUSEA).getDuration() > 60) {
                this.portalTime += 0.006666667F;
                if (this.portalTime > 1.0F) {
                    this.portalTime = 1.0F;
                }
            } else {
                if (this.portalTime > 0.0F) {
                    this.portalTime -= 0.05F;
                }

                if (this.portalTime < 0.0F) {
                    this.portalTime = 0.0F;
                }
            }

            if (this.portalCooldown > 0) {
                this.portalCooldown--;
            }

            boolean var1 = this.input.jumping;
            boolean var2 = this.input.sneaking;
            float var3 = 0.8F;
            boolean var4 = this.input.movementForward >= var3;
            this.input.tick();
            if (this.hasItemInUse() && !this.isRiding()) {
                this.input.movementSideways *= 0.2F;
                this.input.movementForward *= 0.2F;
                this.doubleTapSprintTime = 0;
            }

            if (this.input.sneaking && this.eyeHeightSneakOffset < 0.2F) {
                this.eyeHeightSneakOffset = 0.2F;
            }

            this.pushAwayFrom(this.x - this.width * 0.35, this.shape.minY + 0.5, this.z + this.width * 0.35);
            this.pushAwayFrom(this.x - this.width * 0.35, this.shape.minY + 0.5, this.z - this.width * 0.35);
            this.pushAwayFrom(this.x + this.width * 0.35, this.shape.minY + 0.5, this.z - this.width * 0.35);
            this.pushAwayFrom(this.x + this.width * 0.35, this.shape.minY + 0.5, this.z + this.width * 0.35);
            boolean var5 = this.getHungerManager().getFoodLevel() > 6.0F || this.abilities.canFly;
            if (this.onGround
                && !var2
                && !var4
                && this.input.movementForward >= var3
                && !this.isSprinting()
                && var5
                && !this.hasItemInUse()
                && !this.hasStatusEffect(StatusEffect.BLINDNESS)) {
                if (this.doubleTapSprintTime <= 0 && !this.minecraft.options.sprintKey.isPressed()) {
                    this.doubleTapSprintTime = 7;
                } else {
                    this.setSprinting(true);
                }
            }

            if (!this.isSprinting()
                && this.input.movementForward >= var3
                && var5
                && !this.hasItemInUse()
                && !this.hasStatusEffect(StatusEffect.BLINDNESS)
                && this.minecraft.options.sprintKey.isPressed()) {
                this.setSprinting(true);
            }

            if (this.isSprinting() && (this.input.movementForward < var3 || this.collidingHorizontally || !var5)) {
                this.setSprinting(false);
            }

            if (this.abilities.canFly && !var1 && this.input.jumping) {
                if (this.pressedJumpTwiceTimer == 0) {
                    this.pressedJumpTwiceTimer = 7;
                } else {
                    this.abilities.flying = !this.abilities.flying;
                    this.syncAbilities();
                    this.pressedJumpTwiceTimer = 0;
                }
            }

            if (this.abilities.flying) {
                if (this.input.sneaking) {
                    this.velocityY -= 0.15;
                }

                if (this.input.jumping) {
                    this.velocityY += 0.15;
                }
            }

            if (this.isRidingRideableMob()) {
                if (this.horseJumpTimer < 0) {
                    this.horseJumpTimer++;
                    if (this.horseJumpTimer == 0) {
                        this.horseJumpSize = 0.0F;
                    }
                }

                if (var1 && !this.input.jumping) {
                    this.horseJumpTimer = -10;
                    this.startRidingJump();
                } else if (!var1 && this.input.jumping) {
                    this.horseJumpTimer = 0;
                    this.horseJumpSize = 0.0F;
                } else if (var1) {
                    this.horseJumpTimer++;
                    if (this.horseJumpTimer < 10) {
                        this.horseJumpSize = this.horseJumpTimer * 0.1F;
                    } else {
                        this.horseJumpSize = 0.8F + 2.0F / (this.horseJumpTimer - 9) * 0.1F;
                    }
                }
            } else {
                this.horseJumpSize = 0.0F;
            }

            super.mobTick();
            if (this.onGround && this.abilities.flying) {
                this.abilities.flying = false;
                this.syncAbilities();
            }
        }
    }

    public float getAdjustedMovementSpeed() {
        float var1 = 1.0F;
        if (this.abilities.flying) {
            var1 *= 1.1F;
        }

        EntityAttributeInstance var2 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        var1 = (float)(var1 * ((var2.get() / this.abilities.getWalkSpeed() + 1.0) / 2.0));
        if (this.abilities.getWalkSpeed() == 0.0F || Float.isNaN(var1) || Float.isInfinite(var1)) {
            var1 = 1.0F;
        }

        if (this.hasItemInUse() && this.getItemInUse().getItem() == Items.BOW) {
            int var3 = this.getRemainingItemUseDuration();
            float var4 = var3 / 20.0F;
            if (var4 > 1.0F) {
                var4 = 1.0F;
            } else {
                var4 *= var4;
            }

            var1 *= 1.0F - var4 * 0.15F;
        }

        return var1;
    }
}

