package net.minecraft.client.entity.living.player;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.JigsawBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.gui.screen.CommandBlockScreen;
import net.minecraft.client.gui.screen.MinecartCommandBlockScreen;
import net.minecraft.client.gui.screen.StructureBlockScreen;
import net.minecraft.client.gui.screen.inventory.BookEditScreen;
import net.minecraft.client.gui.screen.inventory.menu.AnvilScreen;
import net.minecraft.client.gui.screen.inventory.menu.BeaconScreen;
import net.minecraft.client.gui.screen.inventory.menu.BrewingStandScreen;
import net.minecraft.client.gui.screen.inventory.menu.ChestScreen;
import net.minecraft.client.gui.screen.inventory.menu.CraftingTableScreen;
import net.minecraft.client.gui.screen.inventory.menu.DispenserScreen;
import net.minecraft.client.gui.screen.inventory.menu.EnchantingTableScreen;
import net.minecraft.client.gui.screen.inventory.menu.HopperScreen;
import net.minecraft.client.gui.screen.inventory.menu.HorseScreen;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.client.gui.screen.inventory.menu.ShulkerInventoryScreen;
import net.minecraft.client.gui.screen.inventory.menu.SignEditScreen;
import net.minecraft.client.gui.screen.inventory.menu.VillagerScreen;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.sound.AmbientSoundHandler;
import net.minecraft.client.sound.AmbientSoundLoops;
import net.minecraft.client.sound.AmbientUnderwaterSoundHandler;
import net.minecraft.client.sound.instance.ElytraOnPlayerSoundInstance;
import net.minecraft.client.sound.instance.MinecartWithPlayerSoundInstance;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.JumpingMount;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.RecipeBookUpdateC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.PlayerStats;
import net.minecraft.tag.FluidTags;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_00947821;
import net.minecraft.unmapped.C_54775609;
import net.minecraft.unmapped.C_67613473;
import net.minecraft.unmapped.C_73406004;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_80044961;
import net.minecraft.unmapped.C_85226616;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.village.trade.Trader;

@Environment(EnvType.CLIENT)
public class LocalClientPlayerEntity extends ClientPlayerEntity {
    public final ClientPlayNetworkHandler networkHandler;
    private final PlayerStats stats;
    private final ClientRecipeBook recipeBook;
    private final List<AmbientSoundHandler> ambientSoundHandlers = Lists.newArrayList();
    private int clientPermissionLevel = 0;
    private double sentX;
    private double sentY;
    private double sentZ;
    private float sentYaw;
    private float sentPitch;
    private boolean sentOnGround;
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
    private boolean usingItem;
    private InteractionHand activeHand;
    private boolean rowing;
    private boolean autoJumpEnabled = true;
    private int ticksToNextAutojump;
    private boolean falling;
    private int underwaterVisibilityTicks;

    public LocalClientPlayerEntity(
        Minecraft minecraft, World world, ClientPlayNetworkHandler clientPlayNetworkHandler, PlayerStats playerStats, ClientRecipeBook clientRecipeBook
    ) {
        super(world, clientPlayNetworkHandler.getProfile());
        this.networkHandler = clientPlayNetworkHandler;
        this.stats = playerStats;
        this.recipeBook = clientRecipeBook;
        this.minecraft = minecraft;
        this.dimension = DimensionType.OVERWORLD;
        this.ambientSoundHandlers.add(new AmbientUnderwaterSoundHandler(this, minecraft.getSoundManager()));
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return false;
    }

    @Override
    public void heal(float f) {
    }

    @Override
    public boolean startRiding(Entity entity, boolean bl) {
        if (!super.startRiding(entity, bl)) {
            return false;
        }

        if (entity instanceof MinecartEntity) {
            this.minecraft.getSoundManager().play(new MinecartWithPlayerSoundInstance(this, (MinecartEntity)entity));
        }

        if (entity instanceof BoatEntity) {
            this.lastYaw = entity.yaw;
            this.yaw = entity.yaw;
            this.setHeadYaw(entity.yaw);
        }

        return true;
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
        this.rowing = false;
    }

    @Override
    public float getPitch(float f) {
        return this.pitch;
    }

    @Override
    public float getYaw(float f) {
        return this.isRiding() ? super.getYaw(f) : this.yaw;
    }

    @Override
    public void tick() {
        if (this.world.isChunkLoaded(new BlockPos(this.x, 0.0, this.z))) {
            super.tick();
            if (this.isRiding()) {
                this.networkHandler.sendPacket(new PlayerMoveC2SPacket.Angles(this.yaw, this.pitch, this.onGround));
                this.networkHandler.sendPacket(new PlayerInputC2SPacket(this.sidewaysSpeed, this.forwardSpeed, this.input.jumping, this.input.sneaking));
                Entity entity = this.getVehicle();
                if (entity != this && entity.isLogicalSideForUpdatingMovement()) {
                    this.networkHandler.sendPacket(new VehicleMoveC2SPacket(entity));
                }
            } else {
                this.sendMovementToServer();
            }

            for (AmbientSoundHandler ambientSoundHandler : this.ambientSoundHandlers) {
                ambientSoundHandler.tick();
            }
        }
    }

    private void sendMovementToServer() {
        boolean bl = this.isSprinting();
        if (bl != this.sentSprinting) {
            if (bl) {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket.Action.START_SPRINTING));
            } else {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket.Action.STOP_SPRINTING));
            }

            this.sentSprinting = bl;
        }

        boolean bl2 = this.isSneaking();
        if (bl2 != this.sentSneaking) {
            if (bl2) {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket.Action.START_SNEAKING));
            } else {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket.Action.STOP_SNEAKING));
            }

            this.sentSneaking = bl2;
        }

        if (this.isCamera()) {
            Box box = this.getShape();
            double d = this.x - this.sentX;
            double e = box.minY - this.sentY;
            double f = this.z - this.sentZ;
            double g = this.yaw - this.sentYaw;
            double h = this.pitch - this.sentPitch;
            this.ticksSinceSentPosition++;
            boolean bl3 = d * d + e * e + f * f > 9.0E-4 || this.ticksSinceSentPosition >= 20;
            boolean bl4 = g != 0.0 || h != 0.0;
            if (this.isRiding()) {
                this.networkHandler
                    .sendPacket(new PlayerMoveC2SPacket.PositionAndAngles(this.velocityX, -999.0, this.velocityZ, this.yaw, this.pitch, this.onGround));
                bl3 = false;
            } else if (bl3 && bl4) {
                this.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndAngles(this.x, box.minY, this.z, this.yaw, this.pitch, this.onGround));
            } else if (bl3) {
                this.networkHandler.sendPacket(new PlayerMoveC2SPacket.Position(this.x, box.minY, this.z, this.onGround));
            } else if (bl4) {
                this.networkHandler.sendPacket(new PlayerMoveC2SPacket.Angles(this.yaw, this.pitch, this.onGround));
            } else if (this.sentOnGround != this.onGround) {
                this.networkHandler.sendPacket(new PlayerMoveC2SPacket(this.onGround));
            }

            if (bl3) {
                this.sentX = this.x;
                this.sentY = box.minY;
                this.sentZ = this.z;
                this.ticksSinceSentPosition = 0;
            }

            if (bl4) {
                this.sentYaw = this.yaw;
                this.sentPitch = this.pitch;
            }

            this.sentOnGround = this.onGround;
            this.autoJumpEnabled = this.minecraft.options.autoJump;
        }
    }

    @Nullable
    @Override
    public ItemEntity dropItem(boolean bl) {
        PlayerHandActionC2SPacket.Action action = bl ? PlayerHandActionC2SPacket.Action.DROP_ALL_ITEMS : PlayerHandActionC2SPacket.Action.DROP_ITEM;
        this.networkHandler.sendPacket(new PlayerHandActionC2SPacket(action, BlockPos.ORIGIN, Direction.DOWN));
        this.inventory
            .removeItem(this.inventory.selectedSlot, bl && !this.inventory.getSelectedItem().isEmpty() ? this.inventory.getSelectedItem().getSize() : 1);
        return null;
    }

    @Override
    protected ItemStack spawnItem(ItemEntity itemEntity) {
        return ItemStack.EMPTY;
    }

    public void sendChat(String string) {
        this.networkHandler.sendPacket(new ChatMessageC2SPacket(string));
    }

    @Override
    public void swingArm(InteractionHand interactionHand) {
        super.swingArm(interactionHand);
        this.networkHandler.sendPacket(new ArmSwingC2SPacket(interactionHand));
    }

    @Override
    public void respawn() {
        this.networkHandler.sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.PERFORM_RESPAWN));
    }

    @Override
    protected void applyDamage(DamageSource damageSource, float f) {
        if (!this.isInvulnerable(damageSource)) {
            this.setHealth(this.getHealth() - f);
        }
    }

    @Override
    public void closeMenu() {
        this.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(this.menu.networkId));
        this.doCloseMenu();
    }

    public void doCloseMenu() {
        this.inventory.setCursorItem(ItemStack.EMPTY);
        super.closeMenu();
        this.minecraft.openScreen(null);
    }

    public void damageTo(float f) {
        if (this.healthInitialized) {
            float g = this.getHealth() - f;
            if (g <= 0.0F) {
                this.setHealth(f);
                if (g < 0.0F) {
                    this.invulnerableTimer = this.invulnerableTicks / 2;
                }
            } else {
                this.lastDamageTaken = g;
                this.setHealth(this.getHealth());
                this.invulnerableTimer = this.invulnerableTicks;
                this.applyDamage(DamageSource.GENERIC, g);
                this.damagedTime = 10;
                this.damagedTimer = this.damagedTime;
            }
        } else {
            this.setHealth(f);
            this.healthInitialized = true;
        }
    }

    @Override
    public void syncAbilities() {
        this.networkHandler.sendPacket(new PlayerAbilitiesC2SPacket(this.abilities));
    }

    @Override
    public boolean isLocal() {
        return true;
    }

    protected void startRidingJump() {
        this.networkHandler
            .sendPacket(
                new PlayerMovementActionC2SPacket(
                    this, PlayerMovementActionC2SPacket.Action.START_RIDING_JUMP, MathHelper.floor(this.getRidingJumpProgress() * 100.0F)
                )
            );
    }

    public void openRidingInventory() {
        this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket.Action.OPEN_HORSE_INVENTORY));
    }

    public void setServerBrand(String string) {
        this.serverBrand = string;
    }

    public String getServerBrand() {
        return this.serverBrand;
    }

    public PlayerStats getStats() {
        return this.stats;
    }

    public ClientRecipeBook getRecipeBook() {
        return this.recipeBook;
    }

    public void onRecipeDisplayed(Recipe recipe) {
        if (this.recipeBook.willHighlight(recipe)) {
            this.recipeBook.removeHighlight(recipe);
            this.networkHandler.sendPacket(new RecipeBookUpdateC2SPacket(recipe));
        }
    }

    @Override
    protected int getPermissions() {
        return this.clientPermissionLevel;
    }

    public void setClientPermissionLevel(int i) {
        this.clientPermissionLevel = i;
    }

    @Override
    public void addMessage(Text text, boolean bl) {
        if (bl) {
            this.minecraft.gui.setOverlayMessage(text, false);
        } else {
            this.minecraft.gui.getChat().addMessage(text);
        }
    }

    @Override
    protected boolean pushAwayFrom(double d, double e, double f) {
        if (this.noClip) {
            return false;
        }

        BlockPos blockPos = new BlockPos(d, e, f);
        double g = d - blockPos.getX();
        double h = f - blockPos.getZ();
        if (this.wouldCollideAt(blockPos)) {
            int i = -1;
            double j = 9999.0;
            if (this.doesNotSuffocate(blockPos.west()) && g < j) {
                j = g;
                i = 0;
            }

            if (this.doesNotSuffocate(blockPos.east()) && 1.0 - g < j) {
                j = 1.0 - g;
                i = 1;
            }

            if (this.doesNotSuffocate(blockPos.north()) && h < j) {
                j = h;
                i = 4;
            }

            if (this.doesNotSuffocate(blockPos.south()) && 1.0 - h < j) {
                j = 1.0 - h;
                i = 5;
            }

            float k = 0.1F;
            if (i == 0) {
                this.velocityX = -0.1F;
            }

            if (i == 1) {
                this.velocityX = 0.1F;
            }

            if (i == 4) {
                this.velocityZ = -0.1F;
            }

            if (i == 5) {
                this.velocityZ = 0.1F;
            }
        }

        return false;
    }

    private boolean wouldCollideAt(BlockPos blockPos) {
        return this.isSwimming() ? !this.shouldSuffocate(blockPos) : !this.doesNotSuffocate(blockPos);
    }

    @Override
    public void setSprinting(boolean bl) {
        super.setSprinting(bl);
        this.sprintTimer = 0;
    }

    public void setXp(float f, int i, int j) {
        this.xpProgress = f;
        this.xp = i;
        this.xpLevel = j;
    }

    @Override
    public void sendMessage(Text text) {
        this.minecraft.gui.getChat().addMessage(text);
    }

    @Override
    public void doEvent(byte b) {
        if (b >= 24 && b <= 28) {
            this.setClientPermissionLevel(b - 24);
        } else {
            super.doEvent(b);
        }
    }

    @Override
    public void playSound(SoundEvent soundEvent, float f, float g) {
        this.world.playSound(this.x, this.y, this.z, soundEvent, this.getSoundCategory(), f, g, false);
    }

    @Override
    public boolean isLocallyControlled() {
        return true;
    }

    @Override
    public void setHandInUse(InteractionHand interactionHand) {
        ItemStack itemStack = this.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && !this.isUsingItem()) {
            super.setHandInUse(interactionHand);
            this.usingItem = true;
            this.activeHand = interactionHand;
        }
    }

    @Override
    public boolean isUsingItem() {
        return this.usingItem;
    }

    @Override
    public void clearItemInUse() {
        super.clearItemInUse();
        this.usingItem = false;
    }

    @Override
    public InteractionHand getHandInUse() {
        return this.activeHand;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        super.onDataValueChanged(dataAttribute);
        if (SHARED_FLAGS.equals(dataAttribute)) {
            boolean bl = (this.syncedData.get(SHARED_FLAGS) & 1) > 0;
            InteractionHand interactionHand = (this.syncedData.get(SHARED_FLAGS) & 2) > 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (bl && !this.usingItem) {
                this.setHandInUse(interactionHand);
            } else if (!bl && this.usingItem) {
                this.clearItemInUse();
            }
        }

        if (SHARED_FLAGS.equals(dataAttribute) && this.isFallFlying() && !this.falling) {
            this.minecraft.getSoundManager().play(new ElytraOnPlayerSoundInstance(this));
        }
    }

    public boolean isRidingRideableMob() {
        Entity entity = this.getMount();
        return this.isRiding() && entity instanceof JumpingMount && ((JumpingMount)entity).canJump();
    }

    public float getRidingJumpProgress() {
        return this.horseJumpSize;
    }

    @Override
    public void openSignEditor(SignBlockEntity signBlockEntity) {
        this.minecraft.openScreen(new SignEditScreen(signBlockEntity));
    }

    @Override
    public void openCommandBlockMinecartMenu(CommandExecutor commandExecutor) {
        this.minecraft.openScreen(new MinecartCommandBlockScreen(commandExecutor));
    }

    @Override
    public void openCommandBlockMenu(CommandBlockBlockEntity commandBlockBlockEntity) {
        this.minecraft.openScreen(new CommandBlockScreen(commandBlockBlockEntity));
    }

    @Override
    public void openStructureBlockMenu(StructureBlockEntity structureBlockEntity) {
        this.minecraft.openScreen(new StructureBlockScreen(structureBlockEntity));
    }

    @Override
    public void m_94915624(JigsawBlockEntity jigsawBlockEntity) {
        this.minecraft.openScreen(new C_54775609(jigsawBlockEntity));
    }

    @Override
    public void openEditBookScreen(ItemStack itemStack, InteractionHand interactionHand) {
        Item item = itemStack.getItem();
        if (item == Items.WRITABLE_BOOK) {
            this.minecraft.openScreen(new BookEditScreen(this, itemStack, interactionHand));
        }
    }

    @Override
    public void openChestMenu(Inventory inventory) {
        String string = inventory instanceof MenuProvider ? ((MenuProvider)inventory).getMenuType() : "minecraft:container";
        if ("minecraft:chest".equals(string)) {
            this.minecraft.openScreen(new ChestScreen(this.inventory, inventory));
        } else if ("minecraft:hopper".equals(string)) {
            this.minecraft.openScreen(new HopperScreen(this.inventory, inventory));
        } else if ("minecraft:furnace".equals(string)) {
            this.minecraft.openScreen(new C_67613473(this.inventory, inventory));
        } else if ("minecraft:brewing_stand".equals(string)) {
            this.minecraft.openScreen(new BrewingStandScreen(this.inventory, inventory));
        } else if ("minecraft:beacon".equals(string)) {
            this.minecraft.openScreen(new BeaconScreen(this.inventory, inventory));
        } else if ("minecraft:dispenser".equals(string) || "minecraft:dropper".equals(string)) {
            this.minecraft.openScreen(new DispenserScreen(this.inventory, inventory));
        } else if ("minecraft:shulker_box".equals(string)) {
            this.minecraft.openScreen(new ShulkerInventoryScreen(this.inventory, inventory));
        } else if ("minecraft:blast_furnace".equals(string)) {
            this.minecraft.openScreen(new C_85226616(this.inventory, inventory));
        } else if ("minecraft:smoker".equals(string)) {
            this.minecraft.openScreen(new C_80044961(this.inventory, inventory));
        } else {
            this.minecraft.openScreen(new ChestScreen(this.inventory, inventory));
        }
    }

    @Override
    public void openHorseMenu(HorseBaseEntity horseBaseEntity, Inventory inventory) {
        this.minecraft.openScreen(new HorseScreen(this.inventory, inventory, horseBaseEntity));
    }

    @Override
    public void openMenu(MenuProvider menuProvider) {
        String string = menuProvider.getMenuType();
        if ("minecraft:crafting_table".equals(string)) {
            this.minecraft.openScreen(new CraftingTableScreen(this.inventory, this.world));
        } else if ("minecraft:enchanting_table".equals(string)) {
            this.minecraft.openScreen(new EnchantingTableScreen(this.inventory, this.world, menuProvider));
        } else if ("minecraft:anvil".equals(string)) {
            this.minecraft.openScreen(new AnvilScreen(this.inventory, this.world));
        } else if ("minecraft:loom".equals(string)) {
            this.minecraft.openScreen(new C_00947821(this.inventory));
        } else if ("minecraft:grindstone".equals(string)) {
            this.minecraft.openScreen(new C_73406004(this.inventory, this.world));
        }
    }

    @Override
    public void openTraderMenu(Trader trader) {
        this.minecraft.openScreen(new VillagerScreen(this.inventory, trader, this.world));
    }

    @Override
    public void addCritParticles(Entity entity) {
        this.minecraft.particleManager.addEmitter(entity, ParticleTypes.CRIT);
    }

    @Override
    public void addEnchantedCritParticles(Entity entity) {
        this.minecraft.particleManager.addEmitter(entity, ParticleTypes.ENCHANTED_HIT);
    }

    @Override
    public boolean isSneaking() {
        boolean bl = this.input != null && this.input.sneaking;
        return bl && !this.sleeping;
    }

    @Override
    public void serverTickAi() {
        super.serverTickAi();
        if (this.isCamera()) {
            this.sidewaysSpeed = this.input.movementSideways;
            this.forwardSpeed = this.input.movementForward;
            this.jumping = this.input.jumping;
            this.lastEasedYaw = this.easedYaw;
            this.lastEasedPitch = this.easedPitch;
            this.easedPitch = (float)(this.easedPitch + (this.pitch - this.easedPitch) * 0.5);
            this.easedYaw = (float)(this.easedYaw + (this.yaw - this.easedYaw) * 0.5);
        }
    }

    protected boolean isCamera() {
        return this.minecraft.getCamera() == this;
    }

    @Override
    public void mobTick() {
        this.sprintTimer++;
        if (this.doubleTapSprintTime > 0) {
            this.doubleTapSprintTime--;
        }

        this.lastPortalTime = this.portalTime;
        if (this.inPortal) {
            if (this.minecraft.screen != null && !this.minecraft.screen.shouldPauseGame()) {
                if (this.minecraft.screen instanceof InventoryMenuScreen) {
                    this.closeMenu();
                }

                this.minecraft.openScreen(null);
            }

            if (this.portalTime == 0.0F) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.BLOCK_PORTAL_TRIGGER, this.random.nextFloat() * 0.4F + 0.8F));
            }

            this.portalTime += 0.0125F;
            if (this.portalTime >= 1.0F) {
                this.portalTime = 1.0F;
            }

            this.inPortal = false;
        } else if (this.hasStatusEffect(StatusEffects.NAUSEA) && this.getEffectInstance(StatusEffects.NAUSEA).getDuration() > 60) {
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

        boolean bl = this.input.jumping;
        boolean bl2 = this.input.sneaking;
        float f = 0.8F;
        boolean bl3 = this.input.movementForward >= 0.8F;
        this.input.tick();
        this.minecraft.getTutorial().onPlayerInput(this.input);
        if (this.isUsingItem() && !this.isRiding()) {
            this.input.movementSideways *= 0.2F;
            this.input.movementForward *= 0.2F;
            this.doubleTapSprintTime = 0;
        }

        boolean bl4 = false;
        if (this.ticksToNextAutojump > 0) {
            this.ticksToNextAutojump--;
            bl4 = true;
            this.input.jumping = true;
        }

        Box box = this.getShape();
        this.pushAwayFrom(this.x - this.width * 0.35, box.minY + 0.5, this.z + this.width * 0.35);
        this.pushAwayFrom(this.x - this.width * 0.35, box.minY + 0.5, this.z - this.width * 0.35);
        this.pushAwayFrom(this.x + this.width * 0.35, box.minY + 0.5, this.z - this.width * 0.35);
        this.pushAwayFrom(this.x + this.width * 0.35, box.minY + 0.5, this.z + this.width * 0.35);
        boolean bl5 = this.getHungerManager().getFoodLevel() > 6.0F || this.abilities.canFly;
        if ((this.onGround || this.isSubmergedInWater())
            && !bl2
            && !bl3
            && this.input.movementForward >= 0.8F
            && !this.isSprinting()
            && bl5
            && !this.isUsingItem()
            && !this.hasStatusEffect(StatusEffects.BLINDNESS)) {
            if (this.doubleTapSprintTime <= 0 && !this.minecraft.options.sprintKey.isPressed()) {
                this.doubleTapSprintTime = 7;
            } else {
                this.setSprinting(true);
            }
        }

        if (!this.isSprinting()
            && (!this.isInWater() || this.isSubmergedInWater())
            && this.input.movementForward >= 0.8F
            && bl5
            && !this.isUsingItem()
            && !this.hasStatusEffect(StatusEffects.BLINDNESS)
            && this.minecraft.options.sprintKey.isPressed()) {
            this.setSprinting(true);
        }

        if (this.isSprinting()) {
            boolean bl6 = this.input.movementForward < 0.8F || !bl5;
            boolean bl7 = bl6 || this.collidingHorizontally || this.isInWater() && !this.isSubmergedInWater();
            if (this.isSwimming()) {
                if (!this.onGround && !this.input.sneaking && bl6 || !this.isInWater()) {
                    this.setSprinting(false);
                }
            } else if (bl7) {
                this.setSprinting(false);
            }
        }

        if (this.abilities.canFly) {
            if (this.minecraft.interactionManager.isSpectator()) {
                if (!this.abilities.flying) {
                    this.abilities.flying = true;
                    this.syncAbilities();
                }
            } else if (!bl && this.input.jumping && !bl4) {
                if (this.pressedJumpTwiceTimer == 0) {
                    this.pressedJumpTwiceTimer = 7;
                } else if (!this.isSwimming()) {
                    this.abilities.flying = !this.abilities.flying;
                    this.syncAbilities();
                    this.pressedJumpTwiceTimer = 0;
                }
            }
        }

        if (this.input.jumping && !bl && !this.onGround && this.velocityY < 0.0 && !this.isFallFlying() && !this.abilities.flying) {
            ItemStack itemStack = this.getEquipment(EquipmentSlot.CHEST);
            if (itemStack.getItem() == Items.ELYTRA && ElytraItem.canFly(itemStack)) {
                this.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(this, PlayerMovementActionC2SPacket.Action.START_FALL_FLYING));
            }
        }

        this.falling = this.isFallFlying();
        if (this.isInWater() && this.input.sneaking) {
            this.knockDownwards();
        }

        if (this.isSubmergedIn(FluidTags.WATER)) {
            int i = this.isSpectator() ? 10 : 1;
            this.underwaterVisibilityTicks = MathHelper.clamp(this.underwaterVisibilityTicks + i, 0, 600);
        } else if (this.underwaterVisibilityTicks > 0) {
            this.isSubmergedIn(FluidTags.WATER);
            this.underwaterVisibilityTicks = MathHelper.clamp(this.underwaterVisibilityTicks - 10, 0, 600);
        }

        if (this.abilities.flying && this.isCamera()) {
            if (this.input.sneaking) {
                this.input.movementSideways = (float)(this.input.movementSideways / 0.3);
                this.input.movementForward = (float)(this.input.movementForward / 0.3);
                this.velocityY = this.velocityY - this.abilities.getFlySpeed() * 3.0F;
            }

            if (this.input.jumping) {
                this.velocityY = this.velocityY + this.abilities.getFlySpeed() * 3.0F;
            }
        }

        if (this.isRidingRideableMob()) {
            JumpingMount jumpingMount = (JumpingMount)this.getMount();
            if (this.horseJumpTimer < 0) {
                this.horseJumpTimer++;
                if (this.horseJumpTimer == 0) {
                    this.horseJumpSize = 0.0F;
                }
            }

            if (bl && !this.input.jumping) {
                this.horseJumpTimer = -10;
                jumpingMount.setJumpStrength(MathHelper.floor(this.getRidingJumpProgress() * 100.0F));
                this.startRidingJump();
            } else if (!bl && this.input.jumping) {
                this.horseJumpTimer = 0;
                this.horseJumpSize = 0.0F;
            } else if (bl) {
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
        if (this.onGround && this.abilities.flying && !this.minecraft.interactionManager.isSpectator()) {
            this.abilities.flying = false;
            this.syncAbilities();
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        this.rowing = false;
        if (this.getMount() instanceof BoatEntity) {
            BoatEntity boatEntity = (BoatEntity)this.getMount();
            boatEntity.setInput(this.input.left, this.input.right, this.input.forward, this.input.backward);
            this.rowing = this.rowing | (this.input.left || this.input.right || this.input.forward || this.input.backward);
        }
    }

    public boolean isRowing() {
        return this.rowing;
    }

    @Nullable
    @Override
    public StatusEffectInstance removeEffect(@Nullable StatusEffect statusEffect) {
        if (statusEffect == StatusEffects.NAUSEA) {
            this.lastPortalTime = 0.0F;
            this.portalTime = 0.0F;
        }

        return super.removeEffect(statusEffect);
    }

    @Override
    public void move(MoverType moverType, double d, double e, double f) {
        double g = this.x;
        double h = this.z;
        super.move(moverType, d, e, f);
        this.autoJump((float)(this.x - g), (float)(this.z - h));
    }

    public boolean isAutoJumpEnabled() {
        return this.autoJumpEnabled;
    }

    protected void autoJump(float f, float g) {
        if (this.isAutoJumpEnabled()) {
            if (this.ticksToNextAutojump <= 0 && this.onGround && !this.isSneaking() && !this.isRiding()) {
                Vec2f vec2f = this.input.getMovement();
                if (vec2f.x != 0.0F || vec2f.y != 0.0F) {
                    Vec3d vec3d = new Vec3d(this.x, this.getShape().minY, this.z);
                    Vec3d vec3d2 = new Vec3d(this.x + f, this.getShape().minY, this.z + g);
                    Vec3d vec3d3 = new Vec3d(f, 0.0, g);
                    float h = this.getSpeed();
                    float i = (float)vec3d3.squaredDistanceToOrigin();
                    if (i <= 0.001F) {
                        float j = h * vec2f.x;
                        float k = h * vec2f.y;
                        float l = MathHelper.sin(this.yaw * (float) (Math.PI / 180.0));
                        float m = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0));
                        vec3d3 = new Vec3d(j * m - k * l, vec3d3.y, k * m + j * l);
                        i = (float)vec3d3.squaredDistanceToOrigin();
                        if (i <= 0.001F) {
                            return;
                        }
                    }

                    float n = (float)MathHelper.fastInvSqrt(i);
                    Vec3d vec3d4 = vec3d3.scale(n);
                    Vec3d vec3d5 = this.getRotation3d();
                    float o = (float)(vec3d5.x * vec3d4.x + vec3d5.z * vec3d4.z);
                    if (!(o < -0.15F)) {
                        C_76113457 c_76113457 = C_76113457.m_90894710(this);
                        BlockPos blockPos = new BlockPos(this.x, this.getShape().maxY, this.z);
                        BlockState blockState = this.world.getBlockState(blockPos);
                        if (blockState.m_97764628(this.world, blockPos, c_76113457).isEmpty()) {
                            blockPos = blockPos.up();
                            BlockState blockState2 = this.world.getBlockState(blockPos);
                            if (blockState2.m_97764628(this.world, blockPos, c_76113457).isEmpty()) {
                                float p = 7.0F;
                                float q = 1.2F;
                                if (this.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
                                    q += (this.getEffectInstance(StatusEffects.JUMP_BOOST).getAmplifier() + 1) * 0.75F;
                                }

                                float r = Math.max(h * 7.0F, 1.0F / n);
                                Vec3d vec3d6 = vec3d;
                                Vec3d vec3d7 = vec3d2.add(vec3d4.scale(r));
                                float s = this.width;
                                float t = this.height;
                                Box box = new Box(vec3d6, vec3d7.add(0.0, t, 0.0)).grown(s, 0.0, s);
                                vec3d6 = vec3d6.add(0.0, 0.51F, 0.0);
                                vec3d7 = vec3d7.add(0.0, 0.51F, 0.0);
                                Vec3d vec3d8 = vec3d4.cross(new Vec3d(0.0, 1.0, 0.0));
                                Vec3d vec3d9 = vec3d8.scale(s * 0.5F);
                                Vec3d vec3d10 = vec3d6.subtract(vec3d9);
                                Vec3d vec3d11 = vec3d7.subtract(vec3d9);
                                Vec3d vec3d12 = vec3d6.add(vec3d9);
                                Vec3d vec3d13 = vec3d7.add(vec3d9);
                                Iterator<Box> iterator = this.world
                                    .getCollisions(this, box)
                                    .flatMap(voxelShapex -> voxelShapex.getBoundingBoxes().stream())
                                    .iterator();
                                float u = Float.MIN_VALUE;

                                while (iterator.hasNext()) {
                                    Box box2 = iterator.next();
                                    if (box2.insersects(vec3d10, vec3d11) || box2.insersects(vec3d12, vec3d13)) {
                                        u = (float)box2.maxY;
                                        Vec3d vec3d14 = box2.center();
                                        BlockPos blockPos2 = new BlockPos(vec3d14);

                                        for (int v = 1; v < q; v++) {
                                            BlockPos blockPos3 = blockPos2.up(v);
                                            BlockState blockState3 = this.world.getBlockState(blockPos3);
                                            VoxelShape voxelShape;
                                            if (!(voxelShape = blockState3.m_97764628(this.world, blockPos3, c_76113457)).isEmpty()) {
                                                u = (float)voxelShape.max(Direction.Axis.Y) + blockPos3.getY();
                                                if (u - this.getShape().minY > q) {
                                                    return;
                                                }
                                            }

                                            if (v > 1) {
                                                blockPos = blockPos.up();
                                                BlockState blockState4 = this.world.getBlockState(blockPos);
                                                if (!blockState4.m_97764628(this.world, blockPos, c_76113457).isEmpty()) {
                                                    return;
                                                }
                                            }
                                        }
                                        break;
                                    }
                                }

                                if (u != Float.MIN_VALUE) {
                                    float w = (float)(u - this.getShape().minY);
                                    if (!(w <= 0.5F) && !(w > q)) {
                                        this.ticksToNextAutojump = 1;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public float getUnderwaterVisibility() {
        if (!this.isSubmergedIn(FluidTags.WATER)) {
            return 0.0F;
        }

        float f = 600.0F;
        float g = 100.0F;
        if (this.underwaterVisibilityTicks >= 600.0F) {
            return 1.0F;
        }

        float h = MathHelper.clamp(this.underwaterVisibilityTicks / 100.0F, 0.0F, 1.0F);
        float i = this.underwaterVisibilityTicks < 100.0F ? 0.0F : MathHelper.clamp((this.underwaterVisibilityTicks - 100.0F) / 500.0F, 0.0F, 1.0F);
        return h * 0.6F + i * 0.39999998F;
    }

    @Override
    public boolean isSubmergedInWater() {
        return this.isSubmergedInWater;
    }

    @Override
    protected boolean updateWaterSubmersion() {
        boolean bl = this.isSubmergedInWater;
        boolean bl2 = super.updateWaterSubmersion();
        if (this.isSpectator()) {
            return this.isSubmergedInWater;
        }

        if (!bl && bl2) {
            this.world.playSound(this.x, this.y, this.z, SoundEvents.AMBIANT_UNDERWATER_ENTER, SoundCategory.AMBIENT, 1.0F, 1.0F, false);
            this.minecraft.getSoundManager().play(new AmbientSoundLoops.Underwater(this));
        }

        if (bl && !bl2) {
            this.world.playSound(this.x, this.y, this.z, SoundEvents.AMBIANT_UNDERWATER_EXIT, SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }

        return this.isSubmergedInWater;
    }
}

