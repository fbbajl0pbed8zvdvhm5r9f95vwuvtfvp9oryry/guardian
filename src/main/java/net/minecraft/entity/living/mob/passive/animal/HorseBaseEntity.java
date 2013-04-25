package net.minecraft.entity.living.mob.passive.animal;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Block__Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.HorseBondWithPlayerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class HorseBaseEntity extends AnimalEntity {
    public static final EntityAttribute JUMP_STRENGTH_ATTRIBUTE = new RangedEntityAttribute("Jump Strength", 0.7, 0.0, 2.0);
    public static final EntityAttribute SPEED_ATTRIBUTE = new RangedEntityAttribute("Speed", 0.9, 0.1, 2.0);
    private static final String[] HORSE_ARMOR_TEXTURE_PATHS = new String[]{
        null, "/mob/horse/armor_metal.png", "/mob/horse/armor_gold.png", "/mob/horse/armor_diamond.png", "/mob/horse/armor_chrystal.png"
    };
    private static final String[] HORSE_ARMOR_HASHES = new String[]{"", "meo", "goo", "dio", "cho"};
    private static final int[] HORSE_ARMOR_PROTECTION = new int[]{0, 5, 7, 11, 13};
    private static final String[] HORSE_VARIANT_TEXTURE_PATHS = new String[]{
        "/mob/horse/horse_white.png",
        "/mob/horse/horse_creamy.png",
        "/mob/horse/horse_chestnut.png",
        "/mob/horse/horse_brown.png",
        "/mob/horse/horse_black.png",
        "/mob/horse/horse_gray.png",
        "/mob/horse/horse_darkbrown.png"
    };
    private static final String[] HORSE_VARIANT_HASHES = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
    private static final String[] HORSE_MARKINGS_TEXTURE_PATHS = new String[]{
        null, "/mob/horse/mark_white.png", "/mob/horse/mark_whitefield.png", "/mob/horse/mark_whitedots.png", "/mob/horse/mark_blackdots.png"
    };
    private static final String[] HORSE_MARKINGS_HASHES = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
    private int eatingGrassTicks;
    private int eatingTicks;
    private int angryTicks;
    public int type;
    public int cooldown;
    protected boolean inAir;
    public LivingEntity f_56472155;
    public AnimalInventory inventory;
    public ItemStack f_35836295;
    private boolean hasBred;
    protected int temper;
    protected float jumpStrength;
    private boolean jumping;
    private float eatingGrassAnimationProgress;
    private float lastEatingGrassAnimationProgress;
    private float angryAnimationProgress;
    private float lastAngryAnimationProgress;
    private float eatingAnimationProgress;
    private float lastEatingAnimationProgress;
    private String baseTexturePath;
    private String[] armoredTexturePaths = new String[3];

    public HorseBaseEntity(World var1) {
        super(var1);
        this.setSize(1.4F, 1.6F);
        this.immuneToFire = false;
        this.setHasChest(false);
        this.f_56472155 = null;
        this.movementSpeed = 0.23F;
        this.getNavigation().setCanFloat(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.2));
        this.goalSelector.addGoal(1, new HorseBondWithPlayerGoal(this, 1.2));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0));
        this.goalSelector.addGoal(6, new WanderAroundGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, 0);
        this.syncedData.register(19, (byte)0);
        this.syncedData.register(20, 0);
        this.syncedData.register(21, String.valueOf(""));
        this.syncedData.register(22, 0);
    }

    public void setType(int var1) {
        this.syncedData.update(19, (byte)var1);
        this.deleteName();
    }

    public int getType() {
        return this.syncedData.getByte(19);
    }

    public void setVariant(int var1) {
        this.syncedData.update(20, var1);
        this.deleteName();
    }

    public int getVariant() {
        return this.syncedData.getInt(20);
    }

    @Override
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        }

        int var1 = this.getType();
        switch (var1) {
            case 0:
            default:
                return I18n.translate("entity.horse.name");
            case 1:
                return I18n.translate("entity.donkey.name");
            case 2:
                return I18n.translate("entity.mule.name");
            case 3:
                return I18n.translate("entity.zombiehorse.name");
            case 4:
                return I18n.translate("entity.skeletonhorse.name");
        }
    }

    private boolean getHorseFlag(int var1) {
        return (this.syncedData.getInt(16) & var1) != 0;
    }

    private void setHorseFlag(int var1, boolean var2) {
        int var3 = this.syncedData.getInt(16);
        if (var2) {
            this.syncedData.update(16, var3 | var1);
        } else {
            this.syncedData.update(16, var3 & ~var1);
        }
    }

    public boolean isOldEnoughForBreeding() {
        return !this.isBaby();
    }

    public boolean isTame() {
        return this.getHorseFlag(2);
    }

    public boolean acceptsFoodFromPassenger() {
        return this.isOldEnoughForBreeding();
    }

    public void setOwnerName(String var1) {
        this.syncedData.update(21, var1);
    }

    public float getSize() {
        int var1 = this.getBreedingAge();
        return var1 >= 0 ? 1.0F : 0.5F + (-24000 - var1) / -24000.0F * 0.5F;
    }

    @Override
    public void setAgeSize(boolean var1) {
        if (var1) {
            this.resizeBounds(this.getSize());
        } else {
            this.resizeBounds(1.0F);
        }
    }

    public boolean isInAir() {
        return this.inAir;
    }

    public void setTame(boolean var1) {
        this.setHorseFlag(2, var1);
    }

    public void setInAir(boolean var1) {
        this.inAir = var1;
    }

    @Override
    protected boolean canDespawn() {
        return !this.isTame();
    }

    @Override
    public boolean isTameable() {
        return this.isTame() && super.isTameable();
    }

    public boolean hasChest() {
        return this.getHorseFlag(8);
    }

    public int getArmorTier() {
        return this.syncedData.getInt(22);
    }

    public boolean isEatingHay() {
        return this.getHorseFlag(32);
    }

    public boolean isAngry() {
        return this.getHorseFlag(64);
    }

    public boolean isBred() {
        return this.getHorseFlag(16);
    }

    public boolean hasBred() {
        return this.hasBred;
    }

    public void setArmorTier(int var1) {
        this.syncedData.update(22, var1);
        this.deleteName();
    }

    public void setBred(boolean var1) {
        this.setHorseFlag(16, var1);
    }

    public void setHasChest(boolean var1) {
        this.setHorseFlag(8, var1);
    }

    public void setHasBred(boolean var1) {
        this.hasBred = var1;
    }

    public void setSaddled(boolean var1) {
        this.setHorseFlag(4, var1);
    }

    public int getTemper() {
        return this.temper;
    }

    public void setTemper(int var1) {
        this.temper = var1;
    }

    public int addTemper(int var1) {
        int var2 = this.getTemper() + var1;
        if (var2 < 0) {
            var2 = 0;
        } else if (var2 > this.getMaxTemper()) {
            var2 = this.getMaxTemper();
        }

        this.setTemper(var2);
        return var2;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        Entity var3 = var1.getAttacker();
        if (this.rider != null && var3 == this.rider) {
            return false;
        } else if (var3 instanceof WolfEntity) {
            PathFinderMobEntity var4 = (PathFinderMobEntity)var3;
            var4.setWalkTarget(null);
            return false;
        } else {
            return super.takeDamage(var1, var2);
        }
    }

    @Override
    public int getArmorProtection() {
        return HORSE_ARMOR_PROTECTION[this.getArmorTier()];
    }

    @Override
    public boolean isPushable() {
        return this.rider == null;
    }

    public boolean getSpawnBiome() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.z);
        Biome var3 = this.world.getBiome(var1, var2);
        return true;
    }

    public void dropArmor() {
        if (!this.world.isMultiplayer) {
            int var1 = this.getArmorTier();
            if (var1 != 0) {
                this.world.playSound(this, "armoroff", 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
            }

            if (var1 == 1) {
                ItemEntity var2 = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.IRON_HORSE_ARMOR, 1));
                var2.pickUpDelay = 10;
                this.world.addEntity(var2);
            }

            if (var1 == 2) {
                ItemEntity var3 = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.GOLDEN_HORSE_ARMOR, 1));
                var3.pickUpDelay = 10;
                this.world.addEntity(var3);
            }

            if (var1 == 3) {
                ItemEntity var4 = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.DIAMOND_HORSE_ARMOR, 1));
                var4.pickUpDelay = 10;
                this.world.addEntity(var4);
            }

            this.setArmorTier(0);
        }
    }

    public void dropChest() {
        if (this.canHaveChest() && this.hasChest() && !this.world.isMultiplayer) {
            ItemEntity var1 = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Block.CHEST, 1));
            float var2 = 0.05F;
            var1.velocityX = (float)this.world.random.nextGaussian() * var2;
            var1.velocityY = (float)this.world.random.nextGaussian() * var2 + 0.2F;
            var1.velocityZ = (float)this.world.random.nextGaussian() * var2;
            this.world.addEntity(var1);
            this.setHasChest(false);
        }
    }

    private void playEatingAnimation() {
        this.setEating();
        this.world.playSound(this, "eating", 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
    }

    @Override
    protected void takeFallDamage(float var1) {
        int var2 = (int)Math.ceil(var1 * 0.5F - 3.0F);
        if (var2 > 0) {
            this.takeDamage(DamageSource.FALL, var2);
            if (this.rider != null && var2 > 0) {
                this.rider.takeDamage(DamageSource.FALL, var2);
            }

            int var3 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.y - 0.2 - this.lastYaw), MathHelper.floor(this.z));
            if (var3 > 0) {
                Block__Sounds var4 = Block.BY_ID[var3].sounds;
                this.world.playSound(this, var4.getStepping(), var4.getVolume() * 0.5F, var4.getPitch() * 0.75F);
            }
        }
    }

    public int getInventorySize() {
        int var1 = this.getType();
        return var1 != 1 && var1 != 2 ? 9 : 27;
    }

    @Override
    public boolean canSpawn() {
        this.getSpawnBiome();
        return super.canSpawn();
    }

    protected HorseBaseEntity findNearestEntity(Entity var1, double var2) {
        double var4 = -1.0;
        HorseBaseEntity var6 = null;
        List var7 = this.world.getEntities(var1, var1.shape.expanded(var2, var2, var2));

        for (int var8 = 0; var8 < var7.size(); var8++) {
            Entity var9 = (Entity)var7.get(var8);
            if (var9 instanceof HorseBaseEntity && (!(var9 instanceof HorseBaseEntity) || ((HorseBaseEntity)var9).isBred())) {
                double var10 = var9.squaredDistanceTo(var1.x, var1.y, var1.z);
                if ((var2 < 0.0 || var10 < var2 * var2) && (var4 == -1.0 || var10 < var4)) {
                    var4 = var10;
                    var6 = (HorseBaseEntity)var9;
                }
            }
        }

        return var6;
    }

    public double getCustomJumpStrength() {
        return this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).get();
    }

    public double getCustomSpeed() {
        return this.getAttribute(SPEED_ATTRIBUTE).get();
    }

    @Override
    protected String getDeathSound() {
        this.setEating();
        if (this.isAngryHorse()) {
            return "horsedyingundead";
        }

        int var1 = this.getType();
        return var1 != 1 && var1 != 2 ? "horsedying" : "donkeydying";
    }

    @Override
    protected int getDropItem() {
        boolean var1 = this.random.nextInt(4) == 0;
        int var2 = this.getType();
        if (var2 == 4) {
            return Item.BONE.id;
        } else if (var2 == 3) {
            return var1 ? 0 : Item.ROTTEN_FLESH.id;
        } else {
            return Item.LEATHER.id;
        }
    }

    @Override
    protected String getHurtSound() {
        this.setEating();
        if (this.random.nextInt(3) == 0) {
            this.updateAnger();
        }

        if (this.isAngryHorse()) {
            return "horsehurtundead";
        }

        int var1 = this.getType();
        return var1 != 1 && var1 != 2 ? "horsehurt" : "donkeyhurt";
    }

    public boolean isSaddled() {
        return this.getHorseFlag(4);
    }

    @Override
    protected String getAmbientSound() {
        this.setEating();
        if (this.random.nextInt(10) == 0 && !this.isDead()) {
            this.updateAnger();
        }

        if (this.isAngryHorse()) {
            return "horsegruntundead";
        }

        int var1 = this.getType();
        return var1 != 1 && var1 != 2 ? "horsegrunt" : "donkeygrunt";
    }

    protected String getAngreType() {
        this.setEating();
        this.updateAnger();
        if (this.isAngryHorse()) {
            return "horsemadundead";
        }

        int var1 = this.getType();
        return var1 != 1 && var1 != 2 ? "horsemad" : "donkeyhurt";
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(JUMP_STRENGTH_ATTRIBUTE);
        this.getAttributes().register(SPEED_ATTRIBUTE);
        this.getAttributes().get(EntityAttributes.MAX_HEALTH).setBase(53.0);
    }

    @Override
    public int getLimitPerChunk() {
        return 6;
    }

    public int getMaxTemper() {
        return 100;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasArmor() {
        return this.getType() == 0 || this.getArmorTier() > 0;
    }

    private void deleteName() {
        this.baseTexturePath = null;
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (!this.isTame() && this.isAngryHorse()) {
            return false;
        }

        if (this.acceptsFoodFromPassenger() && this.rider != null) {
            return super.interactMob(var1);
        }

        if (var2 != null) {
            boolean var3 = false;
            if (this.canHaveArmor()) {
                byte var4 = -1;
                if (var2.id == Item.IRON_HORSE_ARMOR.id) {
                    var4 = 1;
                } else if (var2.id == Item.GOLDEN_HORSE_ARMOR.id) {
                    var4 = 2;
                } else if (var2.id == Item.DIAMOND_HORSE_ARMOR.id) {
                    var4 = 3;
                }

                if (var4 >= 0) {
                    if (!this.isTame()) {
                        this.playAngrySound();
                        return true;
                    }

                    if (this.getArmorTier() == 0) {
                        this.playSound("armorput", 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
                    }

                    this.dropArmor();
                    this.setArmorTier(var4);
                    var3 = true;
                }
            }

            if (!var3 && !this.isAngryHorse()) {
                float var7 = 0.0F;
                short var5 = 0;
                byte var6 = 0;
                if (var2.id == Item.WHEAT.id) {
                    var7 = 2.0F;
                    var5 = 60;
                    var6 = 3;
                } else if (var2.id == Item.SUGAR.id) {
                    var7 = 1.0F;
                    var5 = 30;
                    var6 = 3;
                } else if (var2.id == Item.BREAD.id) {
                    var7 = 7.0F;
                    var5 = 180;
                    var6 = 3;
                } else if (var2.id == Block.HAY.id) {
                    var7 = 20.0F;
                    var5 = 180;
                } else if (var2.id == Item.APPLE.id) {
                    var7 = 3.0F;
                    var5 = 60;
                    var6 = 3;
                } else if (var2.id == Item.GOLDEN_APPLE.id) {
                    var7 = 10.0F;
                    var5 = 240;
                    var6 = 10;
                    if (this.isTame() && this.getBreedingAge() == 0) {
                        var3 = true;
                        this.lovePlayer();
                    }
                }

                if (this.getHealth() < this.getMaxHealth() && var7 > 0.0F) {
                    this.heal(var7);
                    var3 = true;
                }

                if (!this.isOldEnoughForBreeding() && var5 > 0) {
                    this.growUp(var5);
                    var3 = true;
                }

                if (var6 > 0 && (var3 || !this.isTame())) {
                    var3 = true;
                    this.addTemper(var6);
                }

                if (var3) {
                    this.playEatingAnimation();
                }
            }

            if (!this.isTame() && !var3) {
                this.playAngrySound();
                return true;
            }

            if (!var3 && this.canHaveChest() && !this.hasChest() && var2.id == Block.CHEST.id) {
                this.setHasChest(true);
                this.playSound("mob.chickenplop", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                var3 = true;
            }

            if (!var3 && this.acceptsFoodFromPassenger() && !this.isSaddled() && var2.id == Item.HORSE_SADDLE.id) {
                this.setSaddled(true);
                var3 = true;
            }

            if (var3) {
                if (!var1.abilities.creativeMode && --var2.size == 0) {
                    var1.inventory.setItem(var1.inventory.selectedSlot, null);
                }

                return true;
            }
        }

        if (this.acceptsFoodFromPassenger() && this.rider == null) {
            this.putPlayerOnBack(var1);
            return true;
        } else {
            return super.interactMob(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private void updateTexturePaths() {
        this.baseTexturePath = "";
        this.armoredTexturePaths[0] = this.armoredTexturePaths[1] = this.armoredTexturePaths[2] = null;
        int var1 = this.getType();
        int var2 = this.getVariant();
        int var3 = this.getArmorTier();
        if (var1 == 0) {
            int var4 = var2 & 0xFF;
            int var5 = (var2 & 0xFF00) >> 8;
            this.armoredTexturePaths[0] = HORSE_VARIANT_TEXTURE_PATHS[var4];
            this.baseTexturePath = this.baseTexturePath + HORSE_VARIANT_HASHES[var4];
            this.armoredTexturePaths[1] = HORSE_MARKINGS_TEXTURE_PATHS[var5];
            this.baseTexturePath = this.baseTexturePath + HORSE_MARKINGS_HASHES[var5];
        } else {
            this.armoredTexturePaths[0] = this.getTexture();
            this.baseTexturePath = this.baseTexturePath + "_" + var1 + "_";
        }

        this.armoredTexturePaths[2] = HORSE_ARMOR_TEXTURE_PATHS[var3];
        this.baseTexturePath = this.baseTexturePath + HORSE_ARMOR_HASHES[var3];
    }

    @Environment(EnvType.CLIENT)
    public String getBaseTexturePath() {
        if (this.baseTexturePath == null) {
            this.updateTexturePaths();
        }

        return this.baseTexturePath;
    }

    @Environment(EnvType.CLIENT)
    public String[] getArmoredTexturePaths() {
        if (this.baseTexturePath == null) {
            this.updateTexturePaths();
        }

        return this.armoredTexturePaths;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        switch (this.getType()) {
            case 0:
            default:
                return "/mob/horse/horse_white.png";
            case 1:
                return "/mob/horse/donkey.png";
            case 2:
                return "/mob/horse/mule.png";
            case 3:
                return "/mob/horse/undead.png";
            case 4:
                return "/mob/horse/skeleton.png";
        }
    }

    private void putPlayerOnBack(PlayerEntity var1) {
        var1.yaw = this.yaw;
        var1.pitch = this.pitch;
        this.setEatingHay(false);
        this.setAngry(false);
        if (!this.world.isMultiplayer) {
            var1.startRiding(this);
        }
    }

    public boolean canHaveArmor() {
        return this.getType() == 0;
    }

    public boolean canHaveChest() {
        int var1 = this.getType();
        return var1 == 2 || var1 == 1;
    }

    @Override
    protected boolean isDead() {
        return this.rider != null && this.isSaddled() ? true : this.isEatingHay() || this.isAngry();
    }

    public boolean isAngryHorse() {
        int var1 = this.getType();
        return var1 == 3 || var1 == 4;
    }

    public boolean noLove() {
        return this.isAngryHorse() || this.getType() == 2;
    }

    private void setType() {
        this.type = 1;
    }

    @Override
    public void die(DamageSource var1) {
        super.die(var1);
        if (!this.world.isMultiplayer) {
            this.dropInventoryAndChest();
        }
    }

    @Override
    public void mobTick() {
        if (this.random.nextInt(200) == 0) {
            this.setType();
        }

        if (this.getType() == 3 && this.isOldEnoughForBreeding() && this.random.nextInt(20) == 0 && this.world.isMultiplayer) {
            this.m_68840294();
        }

        super.mobTick();
        if (!this.world.isMultiplayer) {
            if (this.random.nextInt(300) == 0 && this.deathTicks == 0) {
                this.heal(1.0F);
            }

            if (!this.isEatingHay() && this.rider == null && this.random.nextInt(300) == 0) {
                this.setEatingHay(true);
            }

            if (this.isEatingHay() && ++this.eatingGrassTicks > 50) {
                this.eatingGrassTicks = 0;
                this.setEatingHay(false);
            }

            if (this.isBred() && !this.isOldEnoughForBreeding() && this.f_56472155 == null && !this.isEatingHay()) {
                HorseBaseEntity var1 = this.findNearestEntity(this, 16.0);
                if (var1 != null && this.squaredDistanceTo(var1) > 4.0) {
                    Path var2 = this.world.findPath(this, var1, 16.0F, true, false, false, true);
                    this.setPath(var2);
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isMultiplayer && this.syncedData.isDirty()) {
            this.syncedData.markClean();
            this.deleteName();
        }

        if (this.eatingTicks > 0 && ++this.eatingTicks > 30) {
            this.eatingTicks = 0;
            this.setHorseFlag(128, false);
        }

        if (!this.world.isMultiplayer && this.angryTicks > 0 && ++this.angryTicks > 20) {
            this.angryTicks = 0;
            this.setAngry(false);
        }

        if (this.type > 0 && ++this.type > 8) {
            this.type = 0;
        }

        if (this.cooldown > 0) {
            this.cooldown++;
            if (this.cooldown < 150 && this.cooldown % 2 == 0 && this.world.isMultiplayer) {
                this.m_63153463();
            }

            if (this.cooldown > 300) {
                this.cooldown = 0;
            }
        }

        this.lastEatingGrassAnimationProgress = this.eatingGrassAnimationProgress;
        if (this.isEatingHay()) {
            this.eatingGrassAnimationProgress = this.eatingGrassAnimationProgress + ((1.0F - this.eatingGrassAnimationProgress) * 0.4F + 0.05F);
            if (this.eatingGrassAnimationProgress > 1.0F) {
                this.eatingGrassAnimationProgress = 1.0F;
            }
        } else {
            this.eatingGrassAnimationProgress = this.eatingGrassAnimationProgress + ((0.0F - this.eatingGrassAnimationProgress) * 0.4F - 0.05F);
            if (this.eatingGrassAnimationProgress < 0.0F) {
                this.eatingGrassAnimationProgress = 0.0F;
            }
        }

        this.lastAngryAnimationProgress = this.angryAnimationProgress;
        if (this.isAngry()) {
            this.lastEatingGrassAnimationProgress = this.eatingGrassAnimationProgress = 0.0F;
            this.angryAnimationProgress = this.angryAnimationProgress + ((1.0F - this.angryAnimationProgress) * 0.4F + 0.05F);
            if (this.angryAnimationProgress > 1.0F) {
                this.angryAnimationProgress = 1.0F;
            }
        } else {
            this.jumping = false;
            this.angryAnimationProgress = this.angryAnimationProgress
                + (
                    (0.8F * this.angryAnimationProgress * this.angryAnimationProgress * this.angryAnimationProgress - this.angryAnimationProgress) * 0.6F
                        - 0.05F
                );
            if (this.angryAnimationProgress < 0.0F) {
                this.angryAnimationProgress = 0.0F;
            }
        }

        this.lastEatingAnimationProgress = this.eatingAnimationProgress;
        if (this.getHorseFlag(128)) {
            this.eatingAnimationProgress = this.eatingAnimationProgress + ((1.0F - this.eatingAnimationProgress) * 0.7F + 0.05F);
            if (this.eatingAnimationProgress > 1.0F) {
                this.eatingAnimationProgress = 1.0F;
            }
        } else {
            this.eatingAnimationProgress = this.eatingAnimationProgress + ((0.0F - this.eatingAnimationProgress) * 0.7F - 0.05F);
            if (this.eatingAnimationProgress < 0.0F) {
                this.eatingAnimationProgress = 0.0F;
            }
        }
    }

    private void setEating() {
        if (!this.world.isMultiplayer) {
            this.eatingTicks = 1;
            this.setHorseFlag(128, true);
        }
    }

    private boolean canBreed() {
        return this.rider == null
            && this.vehicle == null
            && this.isTame()
            && this.isOldEnoughForBreeding()
            && !this.noLove()
            && this.getArmorTier() == 0
            && this.getHealth() >= this.getMaxHealth();
    }

    public boolean m_65401993() {
        return true;
    }

    @Override
    public void remove() {
        if (this.world.isMultiplayer || !this.isTame() && !this.isBred() || !(this.getHealth() > 0.0F)) {
            super.remove();
        }
    }

    @Override
    public void setUsingItem(boolean var1) {
        this.setHorseFlag(32, var1);
    }

    public void setEatingHay(boolean var1) {
        this.setUsingItem(var1);
    }

    public void setAngry(boolean var1) {
        if (var1) {
            this.setEatingHay(false);
        }

        this.setHorseFlag(64, var1);
    }

    private void updateAnger() {
        if (!this.world.isMultiplayer) {
            this.angryTicks = 1;
            this.setAngry(true);
        }
    }

    public void playAngrySound() {
        this.updateAnger();
        String var1 = this.getAngreType();
        if (var1 != null) {
            this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    public void dropInventoryAndChest() {
        this.dropArmor();
        this.dropSaddle(this, this.world);
        if (this.canHaveChest()) {
            this.dropInventory(this, this.inventory);
            this.dropChest();
        }
    }

    private void dropSaddle(HorseBaseEntity var1, World var2) {
        if (var1.isSaddled() && !var2.isMultiplayer) {
            ItemEntity var3 = new ItemEntity(var2, var1.x, var1.y, var1.z, new ItemStack(Item.HORSE_SADDLE, 1));
            float var4 = 0.05F;
            var3.velocityX = (float)var2.random.nextGaussian() * var4;
            var3.velocityY = (float)var2.random.nextGaussian() * var4 + 0.2F;
            var3.velocityZ = (float)var2.random.nextGaussian() * var4;
            var2.addEntity(var3);
            var1.setSaddled(false);
        }
    }

    private void dropInventory(Entity var1, AnimalInventory var2) {
        if (var2 != null && !this.world.isMultiplayer) {
            int var3 = MathHelper.floor(var1.x);
            int var4 = MathHelper.floor(var1.shape.minY);
            int var5 = MathHelper.floor(var1.z);

            for (int var6 = 0; var6 < var2.getSize(); var6++) {
                ItemStack var7 = var2.getItem(var6);
                if (var7 != null) {
                    float var8 = var1.world.random.nextFloat() * 0.8F + 0.1F;
                    float var9 = var1.world.random.nextFloat() * 0.8F + 0.1F;
                    float var10 = var1.world.random.nextFloat() * 0.8F + 0.1F;
                    float var11 = 0.05F;

                    while (var7.size > 0) {
                        int var12 = var1.world.random.nextInt(21) + 10;
                        if (var12 > var7.size) {
                            var12 = var7.size;
                        }

                        var7.size -= var12;
                        ItemEntity var13 = new ItemEntity(var1.world, var3 + var8, var4 + var9, var5 + var10, new ItemStack(var7.id, var12, var7.getMetadata()));
                        var13.velocityX = (float)var1.world.random.nextGaussian() * var11;
                        var13.velocityY = (float)var1.world.random.nextGaussian() * var11 + 0.2F;
                        var13.velocityZ = (float)var1.world.random.nextGaussian() * var11;
                        var1.world.addEntity(var13);
                    }
                }
            }
        }
    }

    public boolean bondWithPlayer(PlayerEntity var1) {
        this.setOwnerName(var1.name);
        this.setTame(true);
        return true;
    }

    @Override
    public void moveRelative(float var1, float var2) {
        if (this.m_65401993() && this.rider != null && this.isSaddled()) {
            this.lastYaw = this.yaw = this.rider.yaw;
            this.pitch = this.rider.pitch * 0.5F;
            this.setRotation(this.yaw, this.pitch);
            this.headYaw = this.bodyYaw = this.yaw;
            var1 = ((LivingEntity)this.rider).sidewaysSpeed * 0.5F;
            var2 = ((LivingEntity)this.rider).forwardSpeed;
            if (var2 < 0.0F) {
                var2 *= 0.25F;
            }

            if (this.onGround && this.jumpStrength == 0.0F && this.isAngry() && !this.jumping) {
                var1 = 0.0F;
                var2 = 0.0F;
            }

            if (this.jumpStrength > 0.0F && !this.isInAir()) {
                this.velocityY = this.getCustomJumpStrength() * this.jumpStrength;
                this.setInAir(true);
                this.velocityDirty = true;
                if (var2 > 0.0F) {
                    float var3 = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F);
                    float var4 = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F);
                    this.velocityX = this.velocityX + -0.4F * var3 * this.jumpStrength;
                    this.velocityZ = this.velocityZ + 0.4F * var4 * this.jumpStrength;
                }

                this.jumpStrength = 0.0F;
            }

            this.stepHeight = 1.0F;
            this.flyingSpeed = this.getSpeed() * 0.1F;
            if (!this.world.isMultiplayer) {
                super.moveRelative(var1, var2);
            }

            if (this.onGround) {
                this.jumpStrength = 0.0F;
                this.setInAir(false);
            }

            this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
            double var10 = this.x - this.lastX;
            double var5 = this.z - this.lastZ;
            float var7 = MathHelper.sqrt(var10 * var10 + var5 * var5) * 4.0F;
            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            this.walkAnimationSpeed = this.walkAnimationSpeed + (var7 - this.walkAnimationSpeed) * 0.4F;
            this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
        } else {
            this.stepHeight = 0.5F;
            this.flyingSpeed = 0.02F;
            super.moveRelative(var1, var2);
        }
    }

    @Override
    public float getSpeed() {
        return (float)this.getCustomSpeed() * 0.25F * this.getSpeedModifier();
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("Saddle", this.isSaddled());
        var1.putBoolean("EatingHaystack", this.isEatingHay());
        var1.putBoolean("ChestedHorse", this.hasChest());
        var1.putBoolean("HasReproduced", this.hasBred());
        var1.putBoolean("Bred", this.isBred());
        var1.putInt("ArmorType", this.getArmorTier());
        var1.putInt("Type", this.getType());
        var1.putInt("Variant", this.getVariant());
        var1.putInt("Temper", this.getTemper());
        var1.putBoolean("Tame", this.isTame());
        if (this.hasChest() && this.inventory != null) {
            NbtList var2 = new NbtList();

            for (int var3 = 0; var3 < this.inventory.getSize(); var3++) {
                this.f_35836295 = this.inventory.getItem(var3);
                if (this.f_35836295 != null) {
                    NbtCompound var4 = new NbtCompound();
                    var4.putByte("Slot", (byte)var3);
                    this.f_35836295.writeNbt(var4);
                    var2.addElement(var4);
                }
            }

            var1.put("Items", var2);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setSaddled(var1.getBoolean("Saddle"));
        this.setEatingHay(var1.getBoolean("EatingHaystack"));
        this.setBred(var1.getBoolean("Bred"));
        this.setHasChest(var1.getBoolean("ChestedHorse"));
        this.setHasBred(var1.getBoolean("HasReproduced"));
        this.setArmorTier(var1.getInt("ArmorType"));
        this.setType(var1.getInt("Type"));
        this.setVariant(var1.getInt("Variant"));
        this.setTemper(var1.getInt("Temper"));
        this.setTame(var1.getBoolean("Tame"));
        if (this.hasChest()) {
            NbtList var2 = var1.getList("Items");
            this.inventory = new AnimalInventory("HorseChest", this.getInventorySize());

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = (NbtCompound)var2.get(var3);
                int var5 = var4.getByte("Slot") & 255;
                if (var5 >= 0 && var5 < this.inventory.getSize()) {
                    this.inventory.setItem(var5, ItemStack.fromNbt(var4));
                }
            }
        }
    }

    @Override
    public boolean canBreedWith(AnimalEntity var1) {
        if (var1 == this) {
            return false;
        } else if (var1.getClass() != this.getClass()) {
            return false;
        } else {
            HorseBaseEntity var2 = (HorseBaseEntity)var1;
            if (this.canBreed() && var2.canBreed()) {
                int var3 = this.getType();
                int var4 = var2.getType();
                return var3 == var4 || var3 == 0 && var4 == 1 || var3 == 1 && var4 == 0;
            } else {
                return false;
            }
        }
    }

    @Override
    public PassiveEntity makeChild(PassiveEntity var1) {
        HorseBaseEntity var2 = (HorseBaseEntity)var1;
        HorseBaseEntity var3 = new HorseBaseEntity(this.world);
        int var4 = this.getType();
        int var5 = var2.getType();
        int var6 = 0;
        if (var4 == var5) {
            var6 = var4;
        } else if (var4 == 0 && var5 == 1 || var4 == 1 && var5 == 0) {
            var6 = 2;
        }

        if (var6 == 0) {
            int var7 = 0;
            int var8 = this.random.nextInt(9);
            if (var8 < 4) {
                var7 = this.getVariant() & 0xFF;
            } else if (var8 < 8) {
                var7 = var2.getVariant() & 0xFF;
            } else {
                var7 = this.random.nextInt(7);
            }

            int var9 = this.random.nextInt(5);
            if (var9 < 4) {
                var7 |= this.getVariant() & 0xFF00;
            } else if (var9 < 8) {
                var7 |= var2.getVariant() & 0xFF00;
            } else {
                var7 |= this.random.nextInt(5) << 8 & 0xFF00;
            }

            var3.setVariant(var7);
        }

        var3.setType(var6);
        double var15 = this.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + var1.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + this.getChildHealthBonus();
        var3.getAttribute(EntityAttributes.MAX_HEALTH).setBase(var15 * 0.3333);
        double var16 = this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + var1.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + this.getChildJumpStrengthBonus();
        var3.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(var16 * 0.3333);
        double var11 = this.getAttribute(SPEED_ATTRIBUTE).getBase() + var1.getAttribute(SPEED_ATTRIBUTE).getBase() + this.getMovementSpeedBonus();
        var3.getAttribute(SPEED_ATTRIBUTE).setBase(var11 * 0.3333);
        System.out
            .println(
                "mh: "
                    + this.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
                    + ", js: "
                    + this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
                    + ", sp: "
                    + this.getAttribute(SPEED_ATTRIBUTE).getBase()
            );
        return var3;
    }

    public void m_63153463() {
    }

    public void m_68840294() {
    }

    @Override
    public void initialize() {
        super.initialize();
        int var1 = this.random.nextInt(10);
        if (var1 == 0) {
            this.setType(1);
        } else {
            this.setType(0);
            int var2 = this.random.nextInt(7);
            int var3 = this.random.nextInt(5);
            this.setVariant(var2 | var3 << 8);
        }

        if (this.random.nextInt(5) == 0) {
            this.setBreedingAge(-24000);
        }

        int var4 = this.getType();
        if (var4 != 4 && var4 != 3) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(this.getChildHealthBonus());
            if (var4 == 0) {
                this.getAttribute(SPEED_ATTRIBUTE).setBase(this.getMovementSpeedBonus());
            } else {
                this.getAttribute(SPEED_ATTRIBUTE).setBase(0.7);
            }
        } else {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(15.0);
            this.getAttribute(SPEED_ATTRIBUTE).setBase(0.8);
        }

        this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(this.getChildJumpStrengthBonus());
        this.setHealth(this.getMaxHealth());
        this.setMountHealth(this.getMaxHealth());
    }

    @Environment(EnvType.CLIENT)
    public float getGrassAnimationProgress(float var1) {
        return this.lastEatingGrassAnimationProgress + (this.eatingGrassAnimationProgress - this.lastEatingGrassAnimationProgress) * var1;
    }

    @Environment(EnvType.CLIENT)
    public float getAngryAnimationProgress(float var1) {
        return this.lastAngryAnimationProgress + (this.angryAnimationProgress - this.lastAngryAnimationProgress) * var1;
    }

    @Environment(EnvType.CLIENT)
    public float getEatingAnimationProgress(float var1) {
        return this.lastEatingAnimationProgress + (this.eatingAnimationProgress - this.lastEatingAnimationProgress) * var1;
    }

    @Override
    protected boolean aiEnabled() {
        return true;
    }

    public void setJumpStrength(int var1) {
        if (var1 < 0) {
            var1 = 0;
        } else {
            this.jumping = true;
            this.updateAnger();
        }

        if (var1 >= 90) {
            this.jumpStrength = 1.0F;
        } else {
            this.jumpStrength = 0.4F + 0.4F * var1 / 90.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    protected void addTamingParticles(boolean var1) {
        String var2 = "heart";
        if (!var1) {
            var2 = "smoke";
        }

        for (int var3 = 0; var3 < 7; var3++) {
            double var4 = this.random.nextGaussian() * 0.02;
            double var6 = this.random.nextGaussian() * 0.02;
            double var8 = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    var2,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.5 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    var4,
                    var6,
                    var8
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 7) {
            this.addTamingParticles(true);
        } else if (var1 == 6) {
            this.addTamingParticles(false);
        } else {
            super.doEvent(var1);
        }
    }

    @Override
    public void updateRiderPositon() {
        super.updateRiderPositon();
        if (this.lastAngryAnimationProgress > 0.0F) {
            float var1 = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F);
            float var2 = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F);
            float var3 = 0.7F * this.lastAngryAnimationProgress;
            float var4 = 0.15F * this.lastAngryAnimationProgress;
            this.rider.setPosition(this.x + var3 * var1, this.y + this.getMountHeight() + this.rider.getRideHeight() + var4, this.z - var3 * var2);
            if (this.rider instanceof LivingEntity) {
                ((LivingEntity)this.rider).bodyYaw = this.bodyYaw;
            }
        }
    }

    private float getChildHealthBonus() {
        return 15.0F + (this.random.nextInt(8) + this.random.nextInt(9));
    }

    private double getChildJumpStrengthBonus() {
        return 0.4F + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2;
    }

    private double getMovementSpeedBonus() {
        return 0.45F + this.random.nextDouble() * 0.3 + this.random.nextDouble() * 0.3 + this.random.nextDouble() * 0.3;
    }
}

