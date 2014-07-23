package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Block__Sounds;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.HorseBondWithPlayerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.inventory.InventoryListener;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.UserConverter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class HorseBaseEntity extends AnimalEntity implements InventoryListener {
    private static final Predicate BREED_FILTER = new HorseBaseEntity__46342266();
    private static final EntityAttribute JUMP_STRENGTH_ATTRIBUTE = new RangedEntityAttribute(null, "horse.jumpStrength", 0.7, 0.0, 2.0)
        .setDisplayName("Jump Strength")
        .setTrackable(true);
    private static final String[] HORSE_ARMOR_TEXTURE_PATHS = new String[]{
        null,
        "textures/entity/horse/armor/horse_armor_iron.png",
        "textures/entity/horse/armor/horse_armor_gold.png",
        "textures/entity/horse/armor/horse_armor_diamond.png"
    };
    private static final String[] HORSE_ARMOR_HASHES = new String[]{"", "meo", "goo", "dio"};
    private static final int[] HORSE_ARMOR_PROTECTION = new int[]{0, 5, 7, 11};
    private static final String[] HORSE_VARIANT_TEXTURE_PATHS = new String[]{
        "textures/entity/horse/horse_white.png",
        "textures/entity/horse/horse_creamy.png",
        "textures/entity/horse/horse_chestnut.png",
        "textures/entity/horse/horse_brown.png",
        "textures/entity/horse/horse_black.png",
        "textures/entity/horse/horse_gray.png",
        "textures/entity/horse/horse_darkbrown.png"
    };
    private static final String[] HORSE_VARIANT_HASHES = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
    private static final String[] HORSE_MARKINGS_TEXTURE_PATHS = new String[]{
        null,
        "textures/entity/horse/horse_markings_white.png",
        "textures/entity/horse/horse_markings_whitefield.png",
        "textures/entity/horse/horse_markings_whitedots.png",
        "textures/entity/horse/horse_markings_blackdots.png"
    };
    private static final String[] HORSE_MARKINGS_HASHES = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
    private int eatingGrassTicks;
    private int eatingTicks;
    private int angryTicks;
    public int type;
    public int cooldown;
    protected boolean inAir;
    private AnimalInventory inventory;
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
    private int soundTicks;
    private String baseTexturePath;
    private String[] armoredTexturePaths = new String[3];
    private boolean hasArmoredTexture = false;

    public HorseBaseEntity(World var1) {
        super(var1);
        this.setSize(1.4F, 1.6F);
        this.immuneToFire = false;
        this.setHasChest(false);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.2));
        this.goalSelector.addGoal(1, new HorseBondWithPlayerGoal(this, 1.2));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0));
        this.goalSelector.addGoal(6, new WanderAroundGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.updateInventory();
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

    public String getOwnerUuid() {
        return this.syncedData.getString(21);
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
    public boolean isTameable() {
        return !this.isAngryHorse() && super.isTameable();
    }

    @Override
    protected void updateForLeashLength(float var1) {
        if (var1 > 6.0F && this.isEatingHay()) {
            this.setEatingHay(false);
        }
    }

    public boolean hasChest() {
        return this.getHorseFlag(8);
    }

    public int getArmorTier() {
        return this.syncedData.getInt(22);
    }

    private int getArmorTier(ItemStack var1) {
        if (var1 == null) {
            return 0;
        } else {
            Item var2 = var1.getItem();
            if (var2 == Items.IRON_HORSE_ARMOR) {
                return 1;
            } else if (var2 == Items.GOLDEN_HORSE_ARMOR) {
                return 2;
            } else {
                return var2 == Items.DIAMOND_HORSE_ARMOR ? 3 : 0;
            }
        }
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

    public void setArmor(ItemStack var1) {
        this.syncedData.update(22, this.getArmorTier(var1));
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
        int var2 = MathHelper.clamp(this.getTemper() + var1, 0, this.getMaxTemper());
        this.setTemper(var2);
        return var2;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        Entity var3 = var1.getAttacker();
        return this.rider != null && this.rider.equals(var3) ? false : super.takeDamage(var1, var2);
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
        this.world.getBiome(new BlockPos(var1, 0, var2));
        return true;
    }

    public void dropChest() {
        if (!this.world.isClient && this.hasChest()) {
            this.dropItem(Item.byBlock(Blocks.CHEST), 1);
            this.setHasChest(false);
        }
    }

    private void playEatingAnimation() {
        this.setEating();
        if (!this.isSilent()) {
            this.world.playSound(this, "eating", 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
        }
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
        if (var1 > 1.0F) {
            this.playSound("mob.horse.land", 0.4F, 1.0F);
        }

        int var3 = MathHelper.ceil((var1 * 0.5F - 3.0F) * var2);
        if (var3 > 0) {
            this.takeDamage(DamageSource.FALL, var3);
            if (this.rider != null) {
                this.rider.takeDamage(DamageSource.FALL, var3);
            }

            Block var4 = this.world.getBlockState(new BlockPos(this.x, this.y - 0.2 - this.lastYaw, this.z)).getBlock();
            if (var4.getMaterial() != Material.AIR && !this.isSilent()) {
                Block__Sounds var5 = var4.sounds;
                this.world.playSound(this, var5.getStepping(), var5.getVolume() * 0.5F, var5.getPitch() * 0.75F);
            }
        }
    }

    private int getInventorySize() {
        int var1 = this.getType();
        return !this.hasChest() || var1 != 1 && var1 != 2 ? 2 : 17;
    }

    private void updateInventory() {
        AnimalInventory var1 = this.inventory;
        this.inventory = new AnimalInventory("HorseChest", this.getInventorySize());
        this.inventory.setCustomName(this.getName());
        if (var1 != null) {
            var1.removeListener(this);
            int var2 = Math.min(var1.getSize(), this.inventory.getSize());

            for (int var3 = 0; var3 < var2; var3++) {
                ItemStack var4 = var1.getItem(var3);
                if (var4 != null) {
                    this.inventory.setItem(var3, var4.copy());
                }
            }
        }

        this.inventory.addListener(this);
        this.updateSaddle();
    }

    private void updateSaddle() {
        if (!this.world.isClient) {
            this.setSaddled(this.inventory.getItem(0) != null);
            if (this.canHaveArmor()) {
                this.setArmor(this.inventory.getItem(1));
            }
        }
    }

    @Override
    public void onInventoryChanged(SimpleInventory var1) {
        int var2 = this.getArmorTier();
        boolean var3 = this.isSaddled();
        this.updateSaddle();
        if (this.ticks > 20) {
            if (var2 == 0 && var2 != this.getArmorTier()) {
                this.playSound("mob.horse.armor", 0.5F, 1.0F);
            } else if (var2 != this.getArmorTier()) {
                this.playSound("mob.horse.armor", 0.5F, 1.0F);
            }

            if (!var3 && this.isSaddled()) {
                this.playSound("mob.horse.leather", 0.5F, 1.0F);
            }
        }
    }

    @Override
    public boolean canSpawn() {
        this.getSpawnBiome();
        return super.canSpawn();
    }

    protected HorseBaseEntity findNearestEntity(Entity var1, double var2) {
        double var4 = Double.MAX_VALUE;
        Entity var6 = null;

        for (Entity var9 : this.world.getEntities(var1, var1.getShape().expanded(var2, var2, var2), BREED_FILTER)) {
            double var10 = var9.squaredDistanceTo(var1.x, var1.y, var1.z);
            if (var10 < var4) {
                var6 = var9;
                var4 = var10;
            }
        }

        return (HorseBaseEntity)var6;
    }

    public double getCustomJumpStrength() {
        return this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).get();
    }

    @Override
    protected String getDeathSound() {
        this.setEating();
        int var1 = this.getType();
        if (var1 == 3) {
            return "mob.horse.zombie.death";
        } else if (var1 == 4) {
            return "mob.horse.skeleton.death";
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.death" : "mob.horse.donkey.death";
        }
    }

    @Override
    protected Item getDropItem() {
        boolean var1 = this.random.nextInt(4) == 0;
        int var2 = this.getType();
        if (var2 == 4) {
            return Items.BONE;
        } else if (var2 == 3) {
            return var1 ? Item.byId(0) : Items.ROTTEN_FLESH;
        } else {
            return Items.LEATHER;
        }
    }

    @Override
    protected String getHurtSound() {
        this.setEating();
        if (this.random.nextInt(3) == 0) {
            this.updateAnger();
        }

        int var1 = this.getType();
        if (var1 == 3) {
            return "mob.horse.zombie.hit";
        } else if (var1 == 4) {
            return "mob.horse.skeleton.hit";
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.hit" : "mob.horse.donkey.hit";
        }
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

        int var1 = this.getType();
        if (var1 == 3) {
            return "mob.horse.zombie.idle";
        } else if (var1 == 4) {
            return "mob.horse.skeleton.idle";
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.idle" : "mob.horse.donkey.idle";
        }
    }

    protected String getAngreType() {
        this.setEating();
        this.updateAnger();
        int var1 = this.getType();
        if (var1 == 3 || var1 == 4) {
            return null;
        } else {
            return var1 != 1 && var1 != 2 ? "mob.horse.angry" : "mob.horse.donkey.angry";
        }
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        Block__Sounds var3 = var2.sounds;
        if (this.world.getBlockState(var1.up()).getBlock() == Blocks.SNOW_LAYER) {
            var3 = Blocks.SNOW_LAYER.sounds;
        }

        if (!var2.getMaterial().isLiquid()) {
            int var4 = this.getType();
            if (this.rider != null && var4 != 1 && var4 != 2) {
                this.soundTicks++;
                if (this.soundTicks > 5 && this.soundTicks % 3 == 0) {
                    this.playSound("mob.horse.gallop", var3.getVolume() * 0.15F, var3.getPitch());
                    if (var4 == 0 && this.random.nextInt(10) == 0) {
                        this.playSound("mob.horse.breathe", var3.getVolume() * 0.6F, var3.getPitch());
                    }
                } else if (this.soundTicks <= 5) {
                    this.playSound("mob.horse.wood", var3.getVolume() * 0.15F, var3.getPitch());
                }
            } else if (var3 == Block.WOOD_SOUNDS) {
                this.playSound("mob.horse.wood", var3.getVolume() * 0.15F, var3.getPitch());
            } else {
                this.playSound("mob.horse.soft", var3.getVolume() * 0.15F, var3.getPitch());
            }
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(JUMP_STRENGTH_ATTRIBUTE);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(53.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.225F);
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

    public void openInventory(PlayerEntity var1) {
        if (!this.world.isClient && (this.rider == null || this.rider == var1) && this.isTame()) {
            this.inventory.setCustomName(this.getName());
            var1.openHorseMenu(this, this.inventory);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean hasArmoredTexture() {
        return this.hasArmoredTexture;
    }

    @Environment(EnvType.CLIENT)
    private void updateTexturePaths() {
        this.baseTexturePath = "horse/";
        this.armoredTexturePaths[0] = null;
        this.armoredTexturePaths[1] = null;
        this.armoredTexturePaths[2] = null;
        int var1 = this.getType();
        int var2 = this.getVariant();
        if (var1 == 0) {
            int var3 = var2 & 0xFF;
            int var4 = (var2 & 0xFF00) >> 8;
            if (var3 >= HORSE_VARIANT_TEXTURE_PATHS.length) {
                this.hasArmoredTexture = false;
                return;
            }

            this.armoredTexturePaths[0] = HORSE_VARIANT_TEXTURE_PATHS[var3];
            this.baseTexturePath = this.baseTexturePath + HORSE_VARIANT_HASHES[var3];
            if (var4 >= HORSE_MARKINGS_TEXTURE_PATHS.length) {
                this.hasArmoredTexture = false;
                return;
            }

            this.armoredTexturePaths[1] = HORSE_MARKINGS_TEXTURE_PATHS[var4];
            this.baseTexturePath = this.baseTexturePath + HORSE_MARKINGS_HASHES[var4];
        } else {
            this.armoredTexturePaths[0] = "";
            this.baseTexturePath = this.baseTexturePath + "_" + var1 + "_";
        }

        int var5 = this.getArmorTier();
        if (var5 >= HORSE_ARMOR_TEXTURE_PATHS.length) {
            this.hasArmoredTexture = false;
        } else {
            this.armoredTexturePaths[2] = HORSE_ARMOR_TEXTURE_PATHS[var5];
            this.baseTexturePath = this.baseTexturePath + HORSE_ARMOR_HASHES[var5];
            this.hasArmoredTexture = true;
        }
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

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() == Items.SPAWN_EGG) {
            return super.interactMob(var1);
        }

        if (!this.isTame() && this.isAngryHorse()) {
            return false;
        }

        if (this.isTame() && this.isOldEnoughForBreeding() && var1.isSneaking()) {
            this.openInventory(var1);
            return true;
        }

        if (this.acceptsFoodFromPassenger() && this.rider != null) {
            return super.interactMob(var1);
        }

        if (var2 != null) {
            boolean var3 = false;
            if (this.canHaveArmor()) {
                byte var4 = -1;
                if (var2.getItem() == Items.IRON_HORSE_ARMOR) {
                    var4 = 1;
                } else if (var2.getItem() == Items.GOLDEN_HORSE_ARMOR) {
                    var4 = 2;
                } else if (var2.getItem() == Items.DIAMOND_HORSE_ARMOR) {
                    var4 = 3;
                }

                if (var4 >= 0) {
                    if (!this.isTame()) {
                        this.playAngrySound();
                        return true;
                    }

                    this.openInventory(var1);
                    return true;
                }
            }

            if (!var3 && !this.isAngryHorse()) {
                float var7 = 0.0F;
                short var5 = 0;
                byte var6 = 0;
                if (var2.getItem() == Items.WHEAT) {
                    var7 = 2.0F;
                    var5 = 20;
                    var6 = 3;
                } else if (var2.getItem() == Items.SUGAR) {
                    var7 = 1.0F;
                    var5 = 30;
                    var6 = 3;
                } else if (Block.byItem(var2.getItem()) == Blocks.HAY) {
                    var7 = 20.0F;
                    var5 = 180;
                } else if (var2.getItem() == Items.APPLE) {
                    var7 = 3.0F;
                    var5 = 60;
                    var6 = 3;
                } else if (var2.getItem() == Items.GOLDEN_CARROT) {
                    var7 = 4.0F;
                    var5 = 60;
                    var6 = 5;
                    if (this.isTame() && this.getBreedingAge() == 0) {
                        var3 = true;
                        this.lovePlayer(var1);
                    }
                } else if (var2.getItem() == Items.GOLDEN_APPLE) {
                    var7 = 10.0F;
                    var5 = 240;
                    var6 = 10;
                    if (this.isTame() && this.getBreedingAge() == 0) {
                        var3 = true;
                        this.lovePlayer(var1);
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

                if (var6 > 0 && (var3 || !this.isTame()) && var6 < this.getMaxTemper()) {
                    var3 = true;
                    this.addTemper(var6);
                }

                if (var3) {
                    this.playEatingAnimation();
                }
            }

            if (!this.isTame() && !var3) {
                if (var2 != null && var2.interact(var1, this)) {
                    return true;
                }

                this.playAngrySound();
                return true;
            }

            if (!var3 && this.canHaveChest() && !this.hasChest() && var2.getItem() == Item.byBlock(Blocks.CHEST)) {
                this.setHasChest(true);
                this.playSound("mob.chickenplop", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                var3 = true;
                this.updateInventory();
            }

            if (!var3 && this.acceptsFoodFromPassenger() && !this.isSaddled() && var2.getItem() == Items.SADDLE) {
                this.openInventory(var1);
                return true;
            }

            if (var3) {
                if (!var1.abilities.creativeMode && --var2.size == 0) {
                    var1.inventory.setItem(var1.inventory.selectedSlot, null);
                }

                return true;
            }
        }

        if (!this.acceptsFoodFromPassenger() || this.rider != null) {
            return super.interactMob(var1);
        }

        if (var2 != null && var2.interact(var1, this)) {
            return true;
        }

        this.putPlayerOnBack(var1);
        return true;
    }

    private void putPlayerOnBack(PlayerEntity var1) {
        var1.yaw = this.yaw;
        var1.pitch = this.pitch;
        this.setEatingHay(false);
        this.setAngry(false);
        if (!this.world.isClient) {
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

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return false;
    }

    private void setType() {
        this.type = 1;
    }

    @Override
    public void die(DamageSource var1) {
        super.die(var1);
        if (!this.world.isClient) {
            this.dropInventoryAndChest();
        }
    }

    @Override
    public void mobTick() {
        if (this.random.nextInt(200) == 0) {
            this.setType();
        }

        super.mobTick();
        if (!this.world.isClient) {
            if (this.random.nextInt(900) == 0 && this.deathTicks == 0) {
                this.heal(1.0F);
            }

            if (!this.isEatingHay()
                && this.rider == null
                && this.random.nextInt(300) == 0
                && this.world.getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.y) - 1, MathHelper.floor(this.z))).getBlock()
                    == Blocks.GRASS) {
                this.setEatingHay(true);
            }

            if (this.isEatingHay() && ++this.eatingGrassTicks > 50) {
                this.eatingGrassTicks = 0;
                this.setEatingHay(false);
            }

            if (this.isBred() && !this.isOldEnoughForBreeding() && !this.isEatingHay()) {
                HorseBaseEntity var1 = this.findNearestEntity(this, 16.0);
                if (var1 != null && this.squaredDistanceTo(var1) > 4.0) {
                    this.entityNavigation.findPath(var1);
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient && this.syncedData.isDirty()) {
            this.syncedData.markClean();
            this.deleteName();
        }

        if (this.eatingTicks > 0 && ++this.eatingTicks > 30) {
            this.eatingTicks = 0;
            this.setHorseFlag(128, false);
        }

        if (!this.world.isClient && this.angryTicks > 0 && ++this.angryTicks > 20) {
            this.angryTicks = 0;
            this.setAngry(false);
        }

        if (this.type > 0 && ++this.type > 8) {
            this.type = 0;
        }

        if (this.cooldown > 0) {
            this.cooldown++;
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
        if (!this.world.isClient) {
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
            && this.getHealth() >= this.getMaxHealth()
            && this.isInLove();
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
        if (!this.world.isClient) {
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
        this.dropInventory(this, this.inventory);
        this.dropChest();
    }

    private void dropInventory(Entity var1, AnimalInventory var2) {
        if (var2 != null && !this.world.isClient) {
            for (int var3 = 0; var3 < var2.getSize(); var3++) {
                ItemStack var4 = var2.getItem(var3);
                if (var4 != null) {
                    this.dropItem(var4, 0.0F);
                }
            }
        }
    }

    public boolean bondWithPlayer(PlayerEntity var1) {
        this.setOwnerName(var1.getUuid().toString());
        this.setTame(true);
        return true;
    }

    @Override
    public void moveRelative(float var1, float var2) {
        if (this.rider != null && this.rider instanceof LivingEntity && this.isSaddled()) {
            this.lastYaw = this.yaw = this.rider.yaw;
            this.pitch = this.rider.pitch * 0.5F;
            this.setRotation(this.yaw, this.pitch);
            this.headYaw = this.bodyYaw = this.yaw;
            var1 = ((LivingEntity)this.rider).sidewaysSpeed * 0.5F;
            var2 = ((LivingEntity)this.rider).forwardSpeed;
            if (var2 <= 0.0F) {
                var2 *= 0.25F;
                this.soundTicks = 0;
            }

            if (this.onGround && this.jumpStrength == 0.0F && this.isAngry() && !this.jumping) {
                var1 = 0.0F;
                var2 = 0.0F;
            }

            if (this.jumpStrength > 0.0F && !this.isInAir() && this.onGround) {
                this.velocityY = this.getCustomJumpStrength() * this.jumpStrength;
                if (this.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
                    this.velocityY = this.velocityY + (this.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
                }

                this.setInAir(true);
                this.velocityDirty = true;
                if (var2 > 0.0F) {
                    float var3 = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F);
                    float var4 = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F);
                    this.velocityX = this.velocityX + -0.4F * var3 * this.jumpStrength;
                    this.velocityZ = this.velocityZ + 0.4F * var4 * this.jumpStrength;
                    this.playSound("mob.horse.jump", 0.4F, 1.0F);
                }

                this.jumpStrength = 0.0F;
            }

            this.stepHeight = 1.0F;
            this.flyingSpeed = this.getSpeed() * 0.1F;
            if (!this.world.isClient) {
                this.setSpeed((float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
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
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("EatingHaystack", this.isEatingHay());
        var1.putBoolean("ChestedHorse", this.hasChest());
        var1.putBoolean("HasReproduced", this.hasBred());
        var1.putBoolean("Bred", this.isBred());
        var1.putInt("Type", this.getType());
        var1.putInt("Variant", this.getVariant());
        var1.putInt("Temper", this.getTemper());
        var1.putBoolean("Tame", this.isTame());
        var1.putString("OwnerUUID", this.getOwnerUuid());
        if (this.hasChest()) {
            NbtList var2 = new NbtList();

            for (int var3 = 2; var3 < this.inventory.getSize(); var3++) {
                ItemStack var4 = this.inventory.getItem(var3);
                if (var4 != null) {
                    NbtCompound var5 = new NbtCompound();
                    var5.putByte("Slot", (byte)var3);
                    var4.writeNbt(var5);
                    var2.addElement(var5);
                }
            }

            var1.put("Items", var2);
        }

        if (this.inventory.getItem(1) != null) {
            var1.put("ArmorItem", this.inventory.getItem(1).writeNbt(new NbtCompound()));
        }

        if (this.inventory.getItem(0) != null) {
            var1.put("SaddleItem", this.inventory.getItem(0).writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setEatingHay(var1.getBoolean("EatingHaystack"));
        this.setBred(var1.getBoolean("Bred"));
        this.setHasChest(var1.getBoolean("ChestedHorse"));
        this.setHasBred(var1.getBoolean("HasReproduced"));
        this.setType(var1.getInt("Type"));
        this.setVariant(var1.getInt("Variant"));
        this.setTemper(var1.getInt("Temper"));
        this.setTame(var1.getBoolean("Tame"));
        String var2 = "";
        if (var1.contains("OwnerUUID", 8)) {
            var2 = var1.getString("OwnerUUID");
        } else {
            String var3 = var1.getString("Owner");
            var2 = UserConverter.convertMobOwner(var3);
        }

        if (var2.length() > 0) {
            this.setOwnerName(var2);
        }

        EntityAttributeInstance var9 = this.getAttributes().get("Speed");
        if (var9 != null) {
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(var9.getBase() * 0.25);
        }

        if (this.hasChest()) {
            NbtList var4 = var1.getList("Items", 10);
            this.updateInventory();

            for (int var5 = 0; var5 < var4.size(); var5++) {
                NbtCompound var6 = var4.getCompound(var5);
                int var7 = var6.getByte("Slot") & 255;
                if (var7 >= 2 && var7 < this.inventory.getSize()) {
                    this.inventory.setItem(var7, ItemStack.fromNbt(var6));
                }
            }
        }

        if (var1.contains("ArmorItem", 10)) {
            ItemStack var10 = ItemStack.fromNbt(var1.getCompound("ArmorItem"));
            if (var10 != null && isHorseArmor(var10.getItem())) {
                this.inventory.setItem(1, var10);
            }
        }

        if (var1.contains("SaddleItem", 10)) {
            ItemStack var11 = ItemStack.fromNbt(var1.getCompound("SaddleItem"));
            if (var11 != null && var11.getItem() == Items.SADDLE) {
                this.inventory.setItem(0, var11);
            }
        } else if (var1.getBoolean("Saddle")) {
            this.inventory.setItem(0, new ItemStack(Items.SADDLE));
        }

        this.updateSaddle();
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
            int var8 = this.random.nextInt(9);
            int var7;
            if (var8 < 4) {
                var7 = this.getVariant() & 0xFF;
            } else if (var8 < 8) {
                var7 = var2.getVariant() & 0xFF;
            } else {
                var7 = this.random.nextInt(7);
            }

            int var9 = this.random.nextInt(5);
            if (var9 < 2) {
                var7 |= this.getVariant() & 0xFF00;
            } else if (var9 < 4) {
                var7 |= var2.getVariant() & 0xFF00;
            } else {
                var7 |= this.random.nextInt(5) << 8 & 0xFF00;
            }

            var3.setVariant(var7);
        }

        var3.setType(var6);
        double var14 = this.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + var1.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + this.getChildHealthBonus();
        var3.getAttribute(EntityAttributes.MAX_HEALTH).setBase(var14 / 3.0);
        double var15 = this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + var1.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + this.getChildJumpStrengthBonus();
        var3.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(var15 / 3.0);
        double var11 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED).getBase()
            + var1.getAttribute(EntityAttributes.MOVEMENT_SPEED).getBase()
            + this.getMovementSpeedBonus();
        var3.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(var11 / 3.0);
        return var3;
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        int var3 = 0;
        int var4 = 0;
        if (var2 instanceof HorseBaseEntity__Data) {
            var3 = ((HorseBaseEntity__Data)var2).type;
            var4 = ((HorseBaseEntity__Data)var2).variant & 0xFF | this.random.nextInt(5) << 8;
        } else {
            if (this.random.nextInt(10) == 0) {
                var3 = 1;
            } else {
                int var5 = this.random.nextInt(7);
                int var6 = this.random.nextInt(5);
                var3 = 0;
                var4 = var5 | var6 << 8;
            }

            var2 = new HorseBaseEntity__Data(var3, var4);
        }

        this.setType(var3);
        this.setVariant(var4);
        if (this.random.nextInt(5) == 0) {
            this.setBreedingAge(-24000);
        }

        if (var3 != 4 && var3 != 3) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(this.getChildHealthBonus());
            if (var3 == 0) {
                this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(this.getMovementSpeedBonus());
            } else {
                this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.175F);
            }
        } else {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(15.0);
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
        }

        if (var3 != 2 && var3 != 1) {
            this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(this.getChildJumpStrengthBonus());
        } else {
            this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(0.5);
        }

        this.setHealth(this.getMaxHealth());
        return var2;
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

    public void setJumpStrength(int var1) {
        if (this.isSaddled()) {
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
    }

    @Override
    public void updateRiderPositon() {
        super.updateRiderPositon();
        if (this.lastAngryAnimationProgress > 0.0F) {
            float var1 = MathHelper.sin(this.bodyYaw * (float) Math.PI / 180.0F);
            float var2 = MathHelper.cos(this.bodyYaw * (float) Math.PI / 180.0F);
            float var3 = 0.7F * this.lastAngryAnimationProgress;
            float var4 = 0.15F * this.lastAngryAnimationProgress;
            this.rider.setPosition(this.x + var3 * var1, this.y + this.getMountHeight() + this.rider.getRideHeight() + var4, this.z - var3 * var2);
            if (this.rider instanceof LivingEntity) {
                ((LivingEntity)this.rider).bodyYaw = this.bodyYaw;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected void addTamingParticles(boolean var1) {
        ParticleType var2 = var1 ? ParticleType.HEART : ParticleType.SMOKE_NORMAL;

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

    private float getChildHealthBonus() {
        return 15.0F + this.random.nextInt(8) + this.random.nextInt(9);
    }

    private double getChildJumpStrengthBonus() {
        return 0.4F + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2;
    }

    private double getMovementSpeedBonus() {
        return (0.45F + this.random.nextDouble() * 0.3 + this.random.nextDouble() * 0.3 + this.random.nextDouble() * 0.3) * 0.25;
    }

    public static boolean isHorseArmor(Item var0) {
        return var0 == Items.IRON_HORSE_ARMOR || var0 == Items.GOLDEN_HORSE_ARMOR || var0 == Items.DIAMOND_HORSE_ARMOR;
    }

    @Override
    public boolean isClimbing() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return this.height;
    }

    @Override
    public boolean replaceItem(int var1, ItemStack var2) {
        if (var1 == 499 && this.canHaveChest()) {
            if (var2 == null && this.hasChest()) {
                this.setHasChest(false);
                this.updateInventory();
                return true;
            }

            if (var2 != null && var2.getItem() == Item.byBlock(Blocks.CHEST) && !this.hasChest()) {
                this.setHasChest(true);
                this.updateInventory();
                return true;
            }
        }

        int var3 = var1 - 400;
        if (var3 >= 0 && var3 < 2 && var3 < this.inventory.getSize()) {
            if (var3 == 0 && var2 != null && var2.getItem() != Items.SADDLE) {
                return false;
            } else if (var3 != 1 || (var2 == null || isHorseArmor(var2.getItem())) && this.canHaveArmor()) {
                this.inventory.setItem(var3, var2);
                this.updateSaddle();
                return true;
            } else {
                return false;
            }
        } else {
            int var4 = var1 - 500 + 2;
            if (var4 >= 2 && var4 < this.inventory.getSize()) {
                this.inventory.setItem(var4, var2);
                return true;
            } else {
                return false;
            }
        }
    }
}

