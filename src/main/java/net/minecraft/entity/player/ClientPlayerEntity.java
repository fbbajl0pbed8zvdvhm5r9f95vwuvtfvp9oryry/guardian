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
import net.minecraft.client.Minecraft;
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
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.gui.screen.ingame.VillagerTradingScreen;
import net.minecraft.client.input.Input;
import net.minecraft.client.particle.DamageParticle;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.util.Session;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stat;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * Local client player entity
 */
@Environment(EnvType.CLIENT)
public class ClientPlayerEntity extends PlayerEntity {
    public Input input;
    protected Minecraft field_1759;
    protected int field_1763 = 0;
    public int ticksSinceSprintingChanged = 0;
    public float renderYaw;
    public float renderPitch;
    public float lastRenderYaw;
    public float lastRenderPitch;
    private SmoothUtil field_1760 = new SmoothUtil();
    private SmoothUtil field_1761 = new SmoothUtil();
    private SmoothUtil field_1762 = new SmoothUtil();
    public float timeInPortal;
    public float lastTimeInPortal;

    public ClientPlayerEntity(Minecraft var1, World var2, Session var3, int var4) {
        super(var2);
        this.field_1759 = var1;
        this.dimension = var4;
        if (var3 != null && var3.username != null && var3.username.length() > 0) {
            this.skinUrl = "http://skins.minecraft.net/MinecraftSkins/" + ChatUtil.stripTextFormat(var3.username) + ".png";
        }

        this.username = var3.username;
    }

    @Override
    public void move(double var1, double var3, double var5) {
        super.move(var1, var3, var5);
    }

    @Override
    public void method_2635() {
        super.method_2635();
        this.field_3347 = this.input.movementSideways;
        this.field_3348 = this.input.movementForward;
        this.field_3350 = this.input.jumping;
        this.lastRenderYaw = this.renderYaw;
        this.lastRenderPitch = this.renderPitch;
        this.renderPitch = (float)(this.renderPitch + (this.pitch - this.renderPitch) * 0.5);
        this.renderYaw = (float)(this.renderYaw + (this.yaw - this.renderYaw) * 0.5);
    }

    @Override
    protected boolean isRemote() {
        return true;
    }

    @Override
    public void method_2651() {
        if (this.ticksSinceSprintingChanged > 0) {
            this.ticksSinceSprintingChanged--;
            if (this.ticksSinceSprintingChanged == 0) {
                this.setSprinting(false);
            }
        }

        if (this.field_1763 > 0) {
            this.field_1763--;
        }

        if (this.field_1759.interactionManager.isSpectator()) {
            this.x = this.z = 0.5;
            this.x = 0.0;
            this.z = 0.0;
            this.yaw = this.ticksAlive / 12.0F;
            this.pitch = 10.0F;
            this.y = 68.5;
        } else {
            if (!this.field_1759.statHandler.method_1728(AchievementsAndCriterions.TAKING_INVENTORY)) {
                this.field_1759.notification.method_1094(AchievementsAndCriterions.TAKING_INVENTORY);
            }

            this.lastTimeInPortal = this.timeInPortal;
            if (this.changingDimension) {
                if (this.field_1759.currentScreen != null) {
                    this.field_1759.openScreen(null);
                }

                if (this.timeInPortal == 0.0F) {
                    this.field_1759.soundSystem.playSound("portal.trigger", 1.0F, this.random.nextFloat() * 0.4F + 0.8F);
                }

                this.timeInPortal += 0.0125F;
                if (this.timeInPortal >= 1.0F) {
                    this.timeInPortal = 1.0F;
                }

                this.changingDimension = false;
            } else if (this.hasStatusEffect(StatusEffect.NAUSEA) && this.getStatusEffect(StatusEffect.NAUSEA).getDuration() > 60) {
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
            if (this.isUsingItem()) {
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

            super.method_2651();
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

        var1 *= (this.field_3289 * this.getSpeed() / this.field_4005 + 1.0F) / 2.0F;
        if (this.isUsingItem() && this.getUsedItem().id == Item.BOW.id) {
            int var2 = this.getRemainingUseTime();
            float var3 = var2 / 20.0F;
            if (var3 > 1.0F) {
                var3 = 1.0F;
            } else {
                var3 *= var3;
            }

            var1 *= 1.0F - var3 * 0.15F;
        }

        return var1;
    }

    @Override
    public void method_2510() {
        this.field_3236 = "http://skins.minecraft.net/MinecraftCloaks/" + ChatUtil.stripTextFormat(this.username) + ".png";
    }

    @Override
    public void closeHandledScreen() {
        super.closeHandledScreen();
        this.field_1759.openScreen(null);
    }

    @Override
    public void method_4572(BlockEntity var1) {
        if (var1 instanceof SignBlockEntity) {
            this.field_1759.openScreen(new SignEditScreen((SignBlockEntity)var1));
        } else if (var1 instanceof CommandBlockBlockEntity) {
            this.field_1759.openScreen(new CommandBlockScreen((CommandBlockBlockEntity)var1));
        }
    }

    @Override
    public void openBookEditScreen(ItemStack var1) {
        Item var2 = var1.getItem();
        if (var2 == Item.WRITTEN_BOOK) {
            this.field_1759.openScreen(new BookEditScreen(this, var1, false));
        } else if (var2 == Item.WRITABLE_BOOK) {
            this.field_1759.openScreen(new BookEditScreen(this, var1, true));
        }
    }

    @Override
    public void openInventory(Inventory var1) {
        this.field_1759.openScreen(new ChestScreen(this.inventory, var1));
    }

    @Override
    public void method_5442(HopperBlockEntity var1) {
        this.field_1759.openScreen(new HopperScreen(this.inventory, var1));
    }

    @Override
    public void method_5443(HopperMinecartEntity var1) {
        this.field_1759.openScreen(new HopperScreen(this.inventory, var1));
    }

    @Override
    public void method_3173(int var1, int var2, int var3) {
        this.field_1759.openScreen(new CraftingTableScreen(this.inventory, this.world, var1, var2, var3));
    }

    @Override
    public void method_3198(int var1, int var2, int var3, String var4) {
        this.field_1759.openScreen(new EnchantingScreen(this.inventory, this.world, var1, var2, var3, var4));
    }

    @Override
    public void method_4578(int var1, int var2, int var3) {
        this.field_1759.openScreen(new AnvilScreen(this.inventory, this.world, var1, var2, var3));
    }

    @Override
    public void method_3156(FurnaceBlockEntity var1) {
        this.field_1759.openScreen(new FurnaceScreen(this.inventory, var1));
    }

    @Override
    public void method_3154(BrewingStandBlockEntity var1) {
        this.field_1759.openScreen(new BrewingStandScreen(this.inventory, var1));
    }

    @Override
    public void method_4571(BeaconBlockEntity var1) {
        this.field_1759.openScreen(new BeaconScreen(this.inventory, var1));
    }

    @Override
    public void method_3155(DispenserBlockEntity var1) {
        this.field_1759.openScreen(new DispenserScreen(this.inventory, var1));
    }

    @Override
    public void method_3168(Trader var1, String var2) {
        this.field_1759.openScreen(new VillagerTradingScreen(this.inventory, var1, this.world, var2));
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.field_1759.particleManager.addParticle(new DamageParticle(this.field_1759.world, var1));
    }

    @Override
    public void addEnchantedHitParticles(Entity var1) {
        DamageParticle var2 = new DamageParticle(this.field_1759.world, var1, "magicCrit");
        this.field_1759.particleManager.addParticle(var2);
    }

    @Override
    public void method_3162(Entity var1, int var2) {
        this.field_1759.particleManager.addParticle(new ItemPickupParticle(this.field_1759.world, var1, this, -0.5F));
    }

    @Override
    public boolean isSneaking() {
        return this.input.sneaking && !this.inBed;
    }

    public void method_1304(int var1) {
        int var2 = this.method_2600() - var1;
        if (var2 <= 0) {
            this.method_2668(var1);
            if (var2 < 0) {
                this.timeUntilRegen = this.field_3310 / 2;
            }
        } else {
            this.field_3345 = var2;
            this.method_2668(this.method_2600());
            this.timeUntilRegen = this.field_3310;
            this.method_2653(DamageSource.GENERIC, var2);
            this.hurtTime = this.field_3298 = 10;
        }
    }

    @Override
    public void method_3199(String var1) {
        this.field_1759.inGameHud.getChatHud().method_900(var1);
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (var1.isAchievement()) {
                Achievement var3 = (Achievement)var1;
                if (var3.parent == null || this.field_1759.statHandler.method_1728(var3.parent)) {
                    if (!this.field_1759.statHandler.method_1728(var3)) {
                        this.field_1759.notification.method_1092(var3);
                    }

                    this.field_1759.statHandler.method_1730(var1, var2);
                }
            } else {
                this.field_1759.statHandler.method_1730(var1, var2);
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
    public void method_3331(String var1) {
        this.field_1759.inGameHud.getChatHud().addMessage(var1);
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
    public ItemStack method_2640() {
        return this.inventory.getMainHandStack();
    }

    @Override
    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this.x, this.y - this.heightOffset, this.z, var1, var2, var3, false);
    }
}

