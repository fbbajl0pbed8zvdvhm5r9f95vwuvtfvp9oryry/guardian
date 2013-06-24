package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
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
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stat;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.Trader;

@Environment(EnvType.CLIENT)
public class InputClientPlayerEntity extends ClientPlayerEntity {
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
    private SmoothUtil f_31246017 = new SmoothUtil();
    private SmoothUtil f_98635152 = new SmoothUtil();
    private SmoothUtil f_30126893 = new SmoothUtil();
    public float portalTime;
    public float lastPortalTime;

    public InputClientPlayerEntity(Minecraft var1, World var2, Session var3, int var4) {
        super(var2, var3.getUsername());
        this.minecraft = var1;
        this.dimension = var4;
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
            if (!this.minecraft.stats.hasAchievement(Achievements.OPEN_INVENTORY)) {
                this.minecraft.toast.setTutorial(Achievements.OPEN_INVENTORY);
            }

            this.lastPortalTime = this.portalTime;
            if (this.inPortal) {
                if (this.minecraft.screen != null) {
                    this.minecraft.openScreen(null);
                }

                if (this.portalTime == 0.0F) {
                    this.minecraft.soundEngine.play("portal.trigger", 1.0F, this.random.nextFloat() * 0.4F + 0.8F);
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
            float var2 = 0.8F;
            boolean var3 = this.input.movementForward >= var2;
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
            boolean var4 = this.getHungerManager().getFoodLevel() > 6.0F || this.abilities.canFly;
            if (this.onGround
                && !var3
                && this.input.movementForward >= var2
                && !this.isSprinting()
                && var4
                && !this.hasItemInUse()
                && !this.hasStatusEffect(StatusEffect.BLINDNESS)) {
                if (this.doubleTapSprintTime == 0) {
                    this.doubleTapSprintTime = 7;
                } else {
                    this.setSprinting(true);
                    this.doubleTapSprintTime = 0;
                }
            }

            if (this.isSneaking()) {
                this.doubleTapSprintTime = 0;
            }

            if (this.isSprinting() && (this.input.movementForward < var2 || this.collidingHorizontally || !var4)) {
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
        if (this.hasItemInUse() && this.getItemInUse().id == Item.BOW.id) {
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

    @Override
    public void closeMenu() {
        super.closeMenu();
        this.minecraft.openScreen(null);
    }

    @Override
    public void openSignEditor(BlockEntity var1) {
        if (var1 instanceof SignBlockEntity) {
            this.minecraft.openScreen(new SignEditScreen((SignBlockEntity)var1));
        } else if (var1 instanceof CommandBlockBlockEntity) {
            this.minecraft.openScreen(new CommandBlockScreen((CommandBlockBlockEntity)var1));
        }
    }

    @Override
    public void openEditBookScreen(ItemStack var1) {
        Item var2 = var1.getItem();
        if (var2 == Item.WRITTEN_BOOK) {
            this.minecraft.openScreen(new BookEditScreen(this, var1, false));
        } else if (var2 == Item.BOOK_AND_QUILL) {
            this.minecraft.openScreen(new BookEditScreen(this, var1, true));
        }
    }

    @Override
    public void openChestMenu(Inventory var1) {
        this.minecraft.openScreen(new ChestScreen(this.inventory, var1));
    }

    @Override
    public void openHopperMenu(HopperBlockEntity var1) {
        this.minecraft.openScreen(new HopperScreen(this.inventory, var1));
    }

    @Override
    public void openHopperMinecartMenu(HopperMinecartEntity var1) {
        this.minecraft.openScreen(new HopperScreen(this.inventory, var1));
    }

    @Override
    public void openHorseMenu(HorseBaseEntity var1, Inventory var2) {
        this.minecraft.openScreen(new HorseScreen(this.inventory, var2, var1));
    }

    @Override
    public void openCraftingTableMenu(int var1, int var2, int var3) {
        this.minecraft.openScreen(new CraftingTableScreen(this.inventory, this.world, var1, var2, var3));
    }

    @Override
    public void openEnchantingTableMenu(int var1, int var2, int var3, String var4) {
        this.minecraft.openScreen(new EnchantingTableScreen(this.inventory, this.world, var1, var2, var3, var4));
    }

    @Override
    public void openAnvilMenu(int var1, int var2, int var3) {
        this.minecraft.openScreen(new AnvilScreen(this.inventory, this.world, var1, var2, var3));
    }

    @Override
    public void openFurnaceMenu(FurnaceBlockEntity var1) {
        this.minecraft.openScreen(new FurnaceScreen(this.inventory, var1));
    }

    @Override
    public void openBrewingStandMenu(BrewingStandBlockEntity var1) {
        this.minecraft.openScreen(new BrewingStandScreen(this.inventory, var1));
    }

    @Override
    public void openBeaconMenu(BeaconBlockEntity var1) {
        this.minecraft.openScreen(new BeaconScreen(this.inventory, var1));
    }

    @Override
    public void openDispenserMenu(DispenserBlockEntity var1) {
        this.minecraft.openScreen(new DispenserScreen(this.inventory, var1));
    }

    @Override
    public void openTraderMenu(Trader var1, String var2) {
        this.minecraft.openScreen(new VillagerScreen(this.inventory, var1, this.world, var2));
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

    public void damageTo(float var1) {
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
    }

    @Override
    public void addMessage(String var1) {
        this.minecraft.gui.getChat().addTranslatableMessage(var1);
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (var1.isAchievement()) {
                AchievementStat var3 = (AchievementStat)var1;
                if (var3.parent == null || this.minecraft.stats.hasAchievement(var3.parent)) {
                    if (!this.minecraft.stats.hasAchievement(var3)) {
                        this.minecraft.toast.set(var3);
                    }

                    this.minecraft.stats.increment(var1, var2);
                }
            } else {
                this.minecraft.stats.increment(var1, var2);
            }
        }
    }

    private boolean isSolidBlock(int var1, int var2, int var3) {
        return this.world.isSolidBlock(var1, var2, var3);
    }

    @Override
    protected boolean pushAwayFrom(double var1, double var3, double var5) {
        int var7 = MathHelper.floor(var1);
        int var8 = MathHelper.floor(var3);
        int var9 = MathHelper.floor(var5);
        double var10 = var1 - var7;
        double var12 = var5 - var9;
        if (this.isSolidBlock(var7, var8, var9) || this.isSolidBlock(var7, var8 + 1, var9)) {
            boolean var14 = !this.isSolidBlock(var7 - 1, var8, var9) && !this.isSolidBlock(var7 - 1, var8 + 1, var9);
            boolean var15 = !this.isSolidBlock(var7 + 1, var8, var9) && !this.isSolidBlock(var7 + 1, var8 + 1, var9);
            boolean var16 = !this.isSolidBlock(var7, var8, var9 - 1) && !this.isSolidBlock(var7, var8 + 1, var9 - 1);
            boolean var17 = !this.isSolidBlock(var7, var8, var9 + 1) && !this.isSolidBlock(var7, var8 + 1, var9 + 1);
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
        this.sprintTimer = var1 ? 600 : 0;
    }

    public void setXp(float var1, int var2, int var3) {
        this.xpProgress = var1;
        this.xp = var2;
        this.xpLevel = var3;
    }

    @Override
    public void sendMessage(Text var1) {
        this.minecraft.gui.getChat().addMessage(var1.buildString(true));
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 0;
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(MathHelper.floor(this.x + 0.5), MathHelper.floor(this.y + 0.5), MathHelper.floor(this.z + 0.5));
    }

    @Override
    public ItemStack getDisplayItemInHand() {
        return this.inventory.getSelectedItem();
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

    protected void startRidingJump() {
    }
}

