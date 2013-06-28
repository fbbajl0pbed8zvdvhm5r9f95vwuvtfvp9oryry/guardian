package net.minecraft.entity.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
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
import net.minecraft.client.particle.DamageParticle;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.util.Session;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stat;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * Local client player entity
 */
@Environment(EnvType.CLIENT)
public class ClientPlayerEntity extends AbstractClientPlayerEntity {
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
    private SmoothUtil field_1760 = new SmoothUtil();
    private SmoothUtil field_1761 = new SmoothUtil();
    private SmoothUtil field_1762 = new SmoothUtil();
    public float timeInPortal;
    public float lastTimeInPortal;

    public ClientPlayerEntity(MinecraftClient var1, World var2, Session var3, int var4) {
        super(var2, var3.getUsername());
        this.client = var1;
        this.dimension = var4;
    }

    @Override
    public void tickNewAi() {
        super.tickNewAi();
        this.sidewaysSpeed = this.input.movementSideways;
        this.forwardSpeed = this.input.movementForward;
        this.jumping = this.input.jumping;
        this.lastRenderYaw = this.renderYaw;
        this.lastRenderPitch = this.renderPitch;
        this.renderPitch = (float)(this.renderPitch + (this.pitch - this.renderPitch) * 0.5);
        this.renderYaw = (float)(this.renderYaw + (this.yaw - this.renderYaw) * 0.5);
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

        if (this.client.interactionManager.isSpectator()) {
            this.x = this.z = 0.5;
            this.x = 0.0;
            this.z = 0.0;
            this.yaw = this.ticksAlive / 12.0F;
            this.pitch = 10.0F;
            this.y = 68.5;
        } else {
            if (!this.client.field_3763.method_1728(AchievementsAndCriterions.TAKING_INVENTORY)) {
                this.client.notification.method_1094(AchievementsAndCriterions.TAKING_INVENTORY);
            }

            this.lastTimeInPortal = this.timeInPortal;
            if (this.changingDimension) {
                if (this.client.currentScreen != null) {
                    this.client.setScreen(null);
                }

                if (this.timeInPortal == 0.0F) {
                    this.client.field_3759.playSound("portal.trigger", 1.0F, this.random.nextFloat() * 0.4F + 0.8F);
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
            float var2 = 0.8F;
            boolean var3 = this.input.movementForward >= var2;
            this.input.tick();
            if (this.isUsingItem() && !this.hasVehicle()) {
                this.input.movementSideways *= 0.2F;
                this.input.movementForward *= 0.2F;
                this.field_1763 = 0;
            }

            if (this.input.sneaking && this.field_3214 < 0.2F) {
                this.field_3214 = 0.2F;
            }

            this.pushOutOfBlocks(this.x - this.width * 0.35, this.boundingBox.minY + 0.5, this.z + this.width * 0.35);
            this.pushOutOfBlocks(this.x - this.width * 0.35, this.boundingBox.minY + 0.5, this.z - this.width * 0.35);
            this.pushOutOfBlocks(this.x + this.width * 0.35, this.boundingBox.minY + 0.5, this.z - this.width * 0.35);
            this.pushOutOfBlocks(this.x + this.width * 0.35, this.boundingBox.minY + 0.5, this.z + this.width * 0.35);
            boolean var4 = this.getHungerManager().getFoodLevel() > 6.0F || this.abilities.allowFlying;
            if (this.onGround
                && !var3
                && this.input.movementForward >= var2
                && !this.isSprinting()
                && var4
                && !this.isUsingItem()
                && !this.hasStatusEffect(StatusEffect.BLINDNESS)) {
                if (this.field_1763 == 0) {
                    this.field_1763 = 7;
                } else {
                    this.setSprinting(true);
                    this.field_1763 = 0;
                }
            }

            if (this.isSneaking()) {
                this.field_1763 = 0;
            }

            if (this.isSprinting() && (this.input.movementForward < var2 || this.horizontalCollision || !var4)) {
                this.setSprinting(false);
            }

            if (this.abilities.allowFlying && !var1 && this.input.jumping) {
                if (this.abilityResyncCountdown == 0) {
                    this.abilityResyncCountdown = 7;
                } else {
                    this.abilities.flying = !this.abilities.flying;
                    this.sendAbilitiesUpdate();
                    this.abilityResyncCountdown = 0;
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
            if (this.onGround && this.abilities.flying) {
                this.abilities.flying = false;
                this.sendAbilitiesUpdate();
            }
        }
    }

    public float method_1305() {
        float var1 = 1.0F;
        if (this.abilities.flying) {
            var1 *= 1.1F;
        }

        EntityAttributeInstance var2 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        var1 = (float)(var1 * ((var2.getValue() / this.abilities.getWalkSpeed() + 1.0) / 2.0));
        if (this.isUsingItem() && this.getUsedItem().id == Item.BOW.id) {
            int var3 = this.getRemainingUseTime();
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

    @Override
    public void closeHandledScreen() {
        super.closeHandledScreen();
        this.client.setScreen(null);
    }

    @Override
    public void method_4572(BlockEntity var1) {
        if (var1 instanceof SignBlockEntity) {
            this.client.setScreen(new SignEditScreen((SignBlockEntity)var1));
        } else if (var1 instanceof CommandBlockBlockEntity) {
            this.client.setScreen(new CommandBlockScreen((CommandBlockBlockEntity)var1));
        }
    }

    @Override
    public void openBookEditScreen(ItemStack var1) {
        Item var2 = var1.getItem();
        if (var2 == Item.WRITTEN_BOOK) {
            this.client.setScreen(new BookEditScreen(this, var1, false));
        } else if (var2 == Item.WRITABLE_BOOK) {
            this.client.setScreen(new BookEditScreen(this, var1, true));
        }
    }

    @Override
    public void openInventory(Inventory var1) {
        this.client.setScreen(new ChestScreen(this.inventory, var1));
    }

    @Override
    public void method_5442(HopperBlockEntity var1) {
        this.client.setScreen(new HopperScreen(this.inventory, var1));
    }

    @Override
    public void method_5443(HopperMinecartEntity var1) {
        this.client.setScreen(new HopperScreen(this.inventory, var1));
    }

    @Override
    public void openHorseInventory(HorseBaseEntity var1, Inventory var2) {
        this.client.setScreen(new HorseScreen(this.inventory, var2, var1));
    }

    @Override
    public void method_3173(int var1, int var2, int var3) {
        this.client.setScreen(new CraftingTableScreen(this.inventory, this.world, var1, var2, var3));
    }

    @Override
    public void method_3198(int var1, int var2, int var3, String var4) {
        this.client.setScreen(new EnchantingScreen(this.inventory, this.world, var1, var2, var3, var4));
    }

    @Override
    public void method_4578(int var1, int var2, int var3) {
        this.client.setScreen(new AnvilScreen(this.inventory, this.world, var1, var2, var3));
    }

    @Override
    public void method_3156(FurnaceBlockEntity var1) {
        this.client.setScreen(new FurnaceScreen(this.inventory, var1));
    }

    @Override
    public void method_3154(BrewingStandBlockEntity var1) {
        this.client.setScreen(new BrewingStandScreen(this.inventory, var1));
    }

    @Override
    public void method_4571(BeaconBlockEntity var1) {
        this.client.setScreen(new BeaconScreen(this.inventory, var1));
    }

    @Override
    public void method_3155(DispenserBlockEntity var1) {
        this.client.setScreen(new DispenserScreen(this.inventory, var1));
    }

    @Override
    public void method_3168(Trader var1, String var2) {
        this.client.setScreen(new VillagerTradingScreen(this.inventory, var1, this.world, var2));
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.client.particleManager.addParticle(new DamageParticle(this.client.world, var1));
    }

    @Override
    public void addEnchantedHitParticles(Entity var1) {
        DamageParticle var2 = new DamageParticle(this.client.world, var1, "magicCrit");
        this.client.particleManager.addParticle(var2);
    }

    @Override
    public void sendPickup(Entity var1, int var2) {
        this.client.particleManager.addParticle(new ItemPickupParticle(this.client.world, var1, this, -0.5F));
    }

    @Override
    public boolean isSneaking() {
        return this.input.sneaking && !this.inBed;
    }

    public void updateHealth(float var1) {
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
    }

    @Override
    public void method_3199(String var1) {
        this.client.inGameHud.getChatHud().method_900(var1);
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (var1.isAchievement()) {
                Achievement var3 = (Achievement)var1;
                if (var3.parent == null || this.client.field_3763.method_1728(var3.parent)) {
                    if (!this.client.field_3763.method_1728(var3)) {
                        this.client.notification.method_1092(var3);
                    }

                    this.client.field_3763.method_1730(var1, var2);
                }
            } else {
                this.client.field_3763.method_1730(var1, var2);
            }
        }
    }

    private boolean method_1306(int var1, int var2, int var3) {
        return this.world.isBlockSolid(var1, var2, var3);
    }

    @Override
    protected boolean pushOutOfBlocks(double var1, double var3, double var5) {
        int var7 = MathHelper.floor(var1);
        int var8 = MathHelper.floor(var3);
        int var9 = MathHelper.floor(var5);
        double var10 = var1 - var7;
        double var12 = var5 - var9;
        if (this.method_1306(var7, var8, var9) || this.method_1306(var7, var8 + 1, var9)) {
            boolean var14 = !this.method_1306(var7 - 1, var8, var9) && !this.method_1306(var7 - 1, var8 + 1, var9);
            boolean var15 = !this.method_1306(var7 + 1, var8, var9) && !this.method_1306(var7 + 1, var8 + 1, var9);
            boolean var16 = !this.method_1306(var7, var8, var9 - 1) && !this.method_1306(var7, var8 + 1, var9 - 1);
            boolean var17 = !this.method_1306(var7, var8, var9 + 1) && !this.method_1306(var7, var8 + 1, var9 + 1);
            byte var18 = -1;
            double var19 = 9999.0;
            if (var14 && var10 < var19) {
                var19 = var10;
                var18 = 0;
            }

            if (var15 && 1.0 - var10 < var19) {
                var19 = 1.0 - var10;
                var18 = 1;
            }

            if (var16 && var12 < var19) {
                var19 = var12;
                var18 = 4;
            }

            if (var17 && 1.0 - var12 < var19) {
                var19 = 1.0 - var12;
                var18 = 5;
            }

            float var21 = 0.1F;
            if (var18 == 0) {
                this.velocityX = -var21;
            }

            if (var18 == 1) {
                this.velocityX = var21;
            }

            if (var18 == 4) {
                this.velocityZ = -var21;
            }

            if (var18 == 5) {
                this.velocityZ = var21;
            }
        }

        return false;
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
    public void method_5505(ChatMessage var1) {
        this.client.inGameHud.getChatHud().addMessage(var1.toString(true));
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 0;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(MathHelper.floor(this.x + 0.5), MathHelper.floor(this.y + 0.5), MathHelper.floor(this.z + 0.5));
    }

    @Override
    public ItemStack getStackInHand() {
        return this.inventory.getMainHandStack();
    }

    @Override
    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this.x, this.y - this.heightOffset, this.z, var1, var2, var3, false);
    }

    @Override
    public boolean canMoveVoluntarily() {
        return true;
    }

    public boolean isRidingHorse() {
        return this.vehicle != null && this.vehicle instanceof HorseBaseEntity;
    }

    public float getMountJumpStrength() {
        return this.field_6450;
    }

    protected void startRidingJump() {
    }
}

