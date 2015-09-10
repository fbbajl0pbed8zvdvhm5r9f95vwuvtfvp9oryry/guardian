package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.base.Optional;
import com.google.common.base.Predicate;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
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
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.effect.StatusEffects;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class HorseBaseEntity extends AnimalEntity implements InventoryListener {
    private static final Predicate<Entity> BREED_FILTER = new Predicate<Entity>() {
        public boolean apply(Entity entity) {
            return entity instanceof HorseBaseEntity && ((HorseBaseEntity)entity).isBred();
        }
    };
    private static final EntityAttribute JUMP_STRENGTH_ATTRIBUTE = new RangedEntityAttribute(null, "horse.jumpStrength", 0.7, 0.0, 2.0)
        .setDisplayName("Jump Strength")
        .setTrackable(true);
    private static final UUID HORSE_ARMOR_BONUS_MODIFIER_ID = UUID.fromString("556E1665-8B10-40C8-8F9D-CF9B1667F295");
    private static final DataAttribute<Byte> HORSE_FLAGS = SyncedData.registerSerializer(HorseBaseEntity.class, DataSerializers.BYTE);
    private static final DataAttribute<Integer> TYPE = SyncedData.registerSerializer(HorseBaseEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> VARIANT = SyncedData.registerSerializer(HorseBaseEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Optional<UUID>> OWNER = SyncedData.registerSerializer(HorseBaseEntity.class, DataSerializers.UUID);
    private static final DataAttribute<Integer> ARMOR_TIER = SyncedData.registerSerializer(HorseBaseEntity.class, DataSerializers.INTEGER);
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

    public HorseBaseEntity(World world) {
        super(world);
        this.setSize(1.4F, 1.6F);
        this.immuneToFire = false;
        this.setHasChest(false);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.updateInventory();
    }

    @Override
    protected void initGoals() {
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
        this.syncedData.register(HORSE_FLAGS, (byte)0);
        this.syncedData.register(TYPE, 0);
        this.syncedData.register(VARIANT, 0);
        this.syncedData.register(OWNER, Optional.absent());
        this.syncedData.register(ARMOR_TIER, 0);
    }

    public void setType(int i) {
        this.syncedData.set(TYPE, i);
        this.deleteName();
    }

    public int getType() {
        return this.syncedData.get(TYPE);
    }

    public void setVariant(int i) {
        this.syncedData.set(VARIANT, i);
        this.deleteName();
    }

    public int getVariant() {
        return this.syncedData.get(VARIANT);
    }

    @Override
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        }

        int i = this.getType();
        switch (i) {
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

    private boolean getHorseFlag(int i) {
        return (this.syncedData.get(HORSE_FLAGS) & i) != 0;
    }

    private void setHorseFlag(int i, boolean bl) {
        byte b = this.syncedData.get(HORSE_FLAGS);
        if (bl) {
            this.syncedData.set(HORSE_FLAGS, (byte)(b | i));
        } else {
            this.syncedData.set(HORSE_FLAGS, (byte)(b & ~i));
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

    public UUID getOwnerUuid() {
        return this.syncedData.get(OWNER).orNull();
    }

    public void setOwnerName(UUID uUID) {
        this.syncedData.set(OWNER, Optional.fromNullable(uUID));
    }

    public float getSize() {
        return 0.5F;
    }

    @Override
    public void setAgeSize(boolean bl) {
        if (bl) {
            this.resizeBounds(this.getSize());
        } else {
            this.resizeBounds(1.0F);
        }
    }

    public boolean isInAir() {
        return this.inAir;
    }

    public void setTame(boolean bl) {
        this.setHorseFlag(2, bl);
    }

    public void setInAir(boolean bl) {
        this.inAir = bl;
    }

    @Override
    public boolean isTameable() {
        return !this.isAngryHorse() && super.isTameable();
    }

    @Override
    protected void updateForLeashLength(float f) {
        if (f > 6.0F && this.isEatingHay()) {
            this.setEatingHay(false);
        }
    }

    public boolean hasChest() {
        return this.getHorseFlag(8);
    }

    public int getArmorTier() {
        return this.syncedData.get(ARMOR_TIER);
    }

    private int getArmorTier(ItemStack itemStack) {
        if (itemStack == null) {
            return 0;
        } else {
            Item item = itemStack.getItem();
            if (item == Items.IRON_HORSE_ARMOR) {
                return 1;
            } else if (item == Items.GOLDEN_HORSE_ARMOR) {
                return 2;
            } else {
                return item == Items.DIAMOND_HORSE_ARMOR ? 3 : 0;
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

    public void setArmor(ItemStack itemStack) {
        int i = this.getArmorTier(itemStack);
        this.syncedData.set(ARMOR_TIER, i);
        this.deleteName();
        if (!this.world.isClient) {
            this.getAttribute(EntityAttributes.ARMOR).removeModifier(HORSE_ARMOR_BONUS_MODIFIER_ID);
            int j = HORSE_ARMOR_PROTECTION[i];
            if (j != 0) {
                this.getAttribute(EntityAttributes.ARMOR)
                    .addModifier(new AttributeModifier(HORSE_ARMOR_BONUS_MODIFIER_ID, "Horse armor bonus", j, 0).setSerialized(false));
            }
        }
    }

    public void setBred(boolean bl) {
        this.setHorseFlag(16, bl);
    }

    public void setHasChest(boolean bl) {
        this.setHorseFlag(8, bl);
    }

    public void setHasBred(boolean bl) {
        this.hasBred = bl;
    }

    public void setSaddled(boolean bl) {
        this.setHorseFlag(4, bl);
    }

    public int getTemper() {
        return this.temper;
    }

    public void setTemper(int i) {
        this.temper = i;
    }

    public int addTemper(int i) {
        int j = MathHelper.clamp(this.getTemper() + i, 0, this.getMaxTemper());
        this.setTemper(j);
        return j;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        Entity entity = damageSource.getAttacker();
        return this.rider != null && this.rider.equals(entity) ? false : super.takeDamage(damageSource, f);
    }

    @Override
    public boolean isPushable() {
        return this.rider == null;
    }

    public boolean getSpawnBiome() {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.z);
        this.world.getBiome(new BlockPos(i, 0, j));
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
    public void takeFallDamage(float f, float g) {
        if (f > 1.0F) {
            this.playSound("mob.horse.land", 0.4F, 1.0F);
        }

        int i = MathHelper.ceil((f * 0.5F - 3.0F) * g);
        if (i > 0) {
            this.takeDamage(DamageSource.FALL, i);
            if (this.rider != null) {
                this.rider.takeDamage(DamageSource.FALL, i);
            }

            BlockState blockState = this.world.getBlockState(new BlockPos(this.x, this.y - 0.2 - this.lastYaw, this.z));
            Block block = blockState.getBlock();
            if (blockState.getMaterial() != Material.AIR && !this.isSilent()) {
                Block.Sounds sounds = block.sounds;
                this.world.playSound(this, sounds.getStepping(), sounds.getVolume() * 0.5F, sounds.getPitch() * 0.75F);
            }
        }
    }

    private int getInventorySize() {
        int i = this.getType();
        return !this.hasChest() || i != 1 && i != 2 ? 2 : 17;
    }

    private void updateInventory() {
        AnimalInventory animalInventory = this.inventory;
        this.inventory = new AnimalInventory("HorseChest", this.getInventorySize());
        this.inventory.setCustomName(this.getName());
        if (animalInventory != null) {
            animalInventory.removeListener(this);
            int i = Math.min(animalInventory.getSize(), this.inventory.getSize());

            for (int j = 0; j < i; j++) {
                ItemStack itemStack = animalInventory.getItem(j);
                if (itemStack != null) {
                    this.inventory.setItem(j, itemStack.copy());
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
    public void onInventoryChanged(SimpleInventory simpleInventory) {
        int i = this.getArmorTier();
        boolean bl = this.isSaddled();
        this.updateSaddle();
        if (this.ticks > 20) {
            if (i == 0 && i != this.getArmorTier()) {
                this.playSound("mob.horse.armor", 0.5F, 1.0F);
            } else if (i != this.getArmorTier()) {
                this.playSound("mob.horse.armor", 0.5F, 1.0F);
            }

            if (!bl && this.isSaddled()) {
                this.playSound("mob.horse.leather", 0.5F, 1.0F);
            }
        }
    }

    @Override
    public boolean canSpawn() {
        this.getSpawnBiome();
        return super.canSpawn();
    }

    protected HorseBaseEntity findNearestEntity(Entity entity, double d) {
        double e = Double.MAX_VALUE;
        Entity entity2 = null;

        for (Entity entity3 : this.world.getEntities(entity, entity.getShape().expanded(d, d, d), BREED_FILTER)) {
            double f = entity3.squaredDistanceTo(entity.x, entity.y, entity.z);
            if (f < e) {
                entity2 = entity3;
                e = f;
            }
        }

        return (HorseBaseEntity)entity2;
    }

    public double getCustomJumpStrength() {
        return this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).get();
    }

    @Override
    protected String getDeathSound() {
        this.setEating();
        int i = this.getType();
        if (i == 3) {
            return "mob.horse.zombie.death";
        } else if (i == 4) {
            return "mob.horse.skeleton.death";
        } else {
            return i != 1 && i != 2 ? "mob.horse.death" : "mob.horse.donkey.death";
        }
    }

    @Override
    protected Item getDropItem() {
        boolean bl = this.random.nextInt(4) == 0;
        int i = this.getType();
        if (i == 4) {
            return Items.BONE;
        } else if (i == 3) {
            return bl ? null : Items.ROTTEN_FLESH;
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

        int i = this.getType();
        if (i == 3) {
            return "mob.horse.zombie.hit";
        } else if (i == 4) {
            return "mob.horse.skeleton.hit";
        } else {
            return i != 1 && i != 2 ? "mob.horse.hit" : "mob.horse.donkey.hit";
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

        int i = this.getType();
        if (i == 3) {
            return "mob.horse.zombie.idle";
        } else if (i == 4) {
            return "mob.horse.skeleton.idle";
        } else {
            return i != 1 && i != 2 ? "mob.horse.idle" : "mob.horse.donkey.idle";
        }
    }

    protected String getAngreType() {
        this.setEating();
        this.updateAnger();
        int i = this.getType();
        if (i == 3 || i == 4) {
            return null;
        } else {
            return i != 1 && i != 2 ? "mob.horse.angry" : "mob.horse.donkey.angry";
        }
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        Block.Sounds sounds = block.sounds;
        if (this.world.getBlockState(blockPos.up()).getBlock() == Blocks.SNOW_LAYER) {
            sounds = Blocks.SNOW_LAYER.sounds;
        }

        if (!block.defaultState().getMaterial().isLiquid()) {
            int i = this.getType();
            if (this.rider != null && i != 1 && i != 2) {
                this.soundTicks++;
                if (this.soundTicks > 5 && this.soundTicks % 3 == 0) {
                    this.playSound("mob.horse.gallop", sounds.getVolume() * 0.15F, sounds.getPitch());
                    if (i == 0 && this.random.nextInt(10) == 0) {
                        this.playSound("mob.horse.breathe", sounds.getVolume() * 0.6F, sounds.getPitch());
                    }
                } else if (this.soundTicks <= 5) {
                    this.playSound("mob.horse.wood", sounds.getVolume() * 0.15F, sounds.getPitch());
                }
            } else if (sounds == Block.WOOD_SOUNDS) {
                this.playSound("mob.horse.wood", sounds.getVolume() * 0.15F, sounds.getPitch());
            } else {
                this.playSound("mob.horse.soft", sounds.getVolume() * 0.15F, sounds.getPitch());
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

    public void openInventory(PlayerEntity playerEntity) {
        if (!this.world.isClient && (this.rider == null || this.rider == playerEntity) && this.isTame()) {
            this.inventory.setCustomName(this.getName());
            playerEntity.openHorseMenu(this, this.inventory);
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
        int i = this.getType();
        int j = this.getVariant();
        if (i == 0) {
            int k = j & 0xFF;
            int l = (j & 0xFF00) >> 8;
            if (k >= HORSE_VARIANT_TEXTURE_PATHS.length) {
                this.hasArmoredTexture = false;
                return;
            }

            this.armoredTexturePaths[0] = HORSE_VARIANT_TEXTURE_PATHS[k];
            this.baseTexturePath = this.baseTexturePath + HORSE_VARIANT_HASHES[k];
            if (l >= HORSE_MARKINGS_TEXTURE_PATHS.length) {
                this.hasArmoredTexture = false;
                return;
            }

            this.armoredTexturePaths[1] = HORSE_MARKINGS_TEXTURE_PATHS[l];
            this.baseTexturePath = this.baseTexturePath + HORSE_MARKINGS_HASHES[l];
        } else {
            this.armoredTexturePaths[0] = "";
            this.baseTexturePath = this.baseTexturePath + "_" + i + "_";
        }

        int m = this.getArmorTier();
        if (m >= HORSE_ARMOR_TEXTURE_PATHS.length) {
            this.hasArmoredTexture = false;
        } else {
            this.armoredTexturePaths[2] = HORSE_ARMOR_TEXTURE_PATHS[m];
            this.baseTexturePath = this.baseTexturePath + HORSE_ARMOR_HASHES[m];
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
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand, ItemStack itemStack) {
        if (itemStack != null && itemStack.getItem() == Items.SPAWN_EGG) {
            return super.interactMob(playerEntity, interactionHand, itemStack);
        }

        if (!this.isTame() && this.isAngryHorse()) {
            return false;
        }

        if (this.isTame() && this.isOldEnoughForBreeding() && playerEntity.isSneaking()) {
            this.openInventory(playerEntity);
            return true;
        }

        if (this.acceptsFoodFromPassenger() && this.rider != null) {
            return super.interactMob(playerEntity, interactionHand, itemStack);
        }

        if (itemStack != null) {
            if (this.canHaveArmor()) {
                int i = -1;
                if (itemStack.getItem() == Items.IRON_HORSE_ARMOR) {
                    i = 1;
                } else if (itemStack.getItem() == Items.GOLDEN_HORSE_ARMOR) {
                    i = 2;
                } else if (itemStack.getItem() == Items.DIAMOND_HORSE_ARMOR) {
                    i = 3;
                }

                if (i >= 0) {
                    if (!this.isTame()) {
                        this.playAngrySound();
                        return true;
                    }

                    this.openInventory(playerEntity);
                    return true;
                }
            }

            boolean bl = false;
            if (!this.isAngryHorse()) {
                float f = 0.0F;
                int j = 0;
                int k = 0;
                if (itemStack.getItem() == Items.WHEAT) {
                    f = 2.0F;
                    j = 20;
                    k = 3;
                } else if (itemStack.getItem() == Items.SUGAR) {
                    f = 1.0F;
                    j = 30;
                    k = 3;
                } else if (Block.byItem(itemStack.getItem()) == Blocks.HAY) {
                    f = 20.0F;
                    j = 180;
                } else if (itemStack.getItem() == Items.APPLE) {
                    f = 3.0F;
                    j = 60;
                    k = 3;
                } else if (itemStack.getItem() == Items.GOLDEN_CARROT) {
                    f = 4.0F;
                    j = 60;
                    k = 5;
                    if (this.isTame() && this.getBreedingAge() == 0) {
                        bl = true;
                        this.lovePlayer(playerEntity);
                    }
                } else if (itemStack.getItem() == Items.GOLDEN_APPLE) {
                    f = 10.0F;
                    j = 240;
                    k = 10;
                    if (this.isTame() && this.getBreedingAge() == 0) {
                        bl = true;
                        this.lovePlayer(playerEntity);
                    }
                }

                if (this.getHealth() < this.getMaxHealth() && f > 0.0F) {
                    this.heal(f);
                    bl = true;
                }

                if (!this.isOldEnoughForBreeding() && j > 0) {
                    this.growUp(j);
                    bl = true;
                }

                if (k > 0 && (bl || !this.isTame()) && k < this.getMaxTemper()) {
                    bl = true;
                    this.addTemper(k);
                }

                if (bl) {
                    this.playEatingAnimation();
                }
            }

            if (!this.isTame() && !bl) {
                if (itemStack.interact(playerEntity, this, interactionHand)) {
                    return true;
                }

                this.playAngrySound();
                return true;
            }

            if (!bl && this.canHaveChest() && !this.hasChest() && itemStack.getItem() == Item.byBlock(Blocks.CHEST)) {
                this.setHasChest(true);
                this.playSound("mob.chickenplop", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                bl = true;
                this.updateInventory();
            }

            if (!bl && this.acceptsFoodFromPassenger() && !this.isSaddled() && itemStack.getItem() == Items.SADDLE) {
                this.openInventory(playerEntity);
                return true;
            }

            if (bl) {
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.size--;
                }

                return true;
            }
        }

        if (!this.acceptsFoodFromPassenger() || this.rider != null) {
            return super.interactMob(playerEntity, interactionHand, itemStack);
        }

        if (itemStack != null && itemStack.interact(playerEntity, this, interactionHand)) {
            return true;
        }

        this.putPlayerOnBack(playerEntity);
        return true;
    }

    private void putPlayerOnBack(PlayerEntity playerEntity) {
        playerEntity.yaw = this.yaw;
        playerEntity.pitch = this.pitch;
        this.setEatingHay(false);
        this.setAngry(false);
        if (!this.world.isClient) {
            playerEntity.startRiding(this);
        }
    }

    public boolean canHaveArmor() {
        return this.getType() == 0;
    }

    public boolean canHaveChest() {
        int i = this.getType();
        return i == 2 || i == 1;
    }

    @Override
    protected boolean isDead() {
        return this.rider != null && this.isSaddled() ? true : this.isEatingHay() || this.isAngry();
    }

    public boolean isAngryHorse() {
        int i = this.getType();
        return i == 3 || i == 4;
    }

    public boolean noLove() {
        return this.isAngryHorse() || this.getType() == 2;
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return false;
    }

    private void setType() {
        this.type = 1;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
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
                HorseBaseEntity horseBaseEntity = this.findNearestEntity(this, 16.0);
                if (horseBaseEntity != null && this.squaredDistanceTo(horseBaseEntity) > 4.0) {
                    this.entityNavigation.findPath(horseBaseEntity);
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

    public void setEatingHay(boolean bl) {
        this.setHorseFlag(32, bl);
    }

    public void setAngry(boolean bl) {
        if (bl) {
            this.setEatingHay(false);
        }

        this.setHorseFlag(64, bl);
    }

    private void updateAnger() {
        if (!this.world.isClient) {
            this.angryTicks = 1;
            this.setAngry(true);
        }
    }

    public void playAngrySound() {
        this.updateAnger();
        String string = this.getAngreType();
        if (string != null) {
            this.playSound(string, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    public void dropInventoryAndChest() {
        this.dropInventory(this, this.inventory);
        this.dropChest();
    }

    private void dropInventory(Entity entity, AnimalInventory animalInventory) {
        if (animalInventory != null && !this.world.isClient) {
            for (int i = 0; i < animalInventory.getSize(); i++) {
                ItemStack itemStack = animalInventory.getItem(i);
                if (itemStack != null) {
                    this.dropItem(itemStack, 0.0F);
                }
            }
        }
    }

    public boolean bondWithPlayer(PlayerEntity playerEntity) {
        this.setOwnerName(playerEntity.getUuid());
        this.setTame(true);
        return true;
    }

    @Override
    public void moveRelative(float f, float g) {
        if (this.rider != null && this.rider instanceof LivingEntity && this.isSaddled()) {
            this.lastYaw = this.yaw = this.rider.yaw;
            this.pitch = this.rider.pitch * 0.5F;
            this.setRotation(this.yaw, this.pitch);
            this.headYaw = this.bodyYaw = this.yaw;
            f = ((LivingEntity)this.rider).sidewaysSpeed * 0.5F;
            g = ((LivingEntity)this.rider).forwardSpeed;
            if (g <= 0.0F) {
                g *= 0.25F;
                this.soundTicks = 0;
            }

            if (this.onGround && this.jumpStrength == 0.0F && this.isAngry() && !this.jumping) {
                f = 0.0F;
                g = 0.0F;
            }

            if (this.jumpStrength > 0.0F && !this.isInAir() && this.onGround) {
                this.velocityY = this.getCustomJumpStrength() * this.jumpStrength;
                if (this.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
                    this.velocityY = this.velocityY + (this.getEffectInstance(StatusEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
                }

                this.setInAir(true);
                this.velocityDirty = true;
                if (g > 0.0F) {
                    float h = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F);
                    float i = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F);
                    this.velocityX = this.velocityX + -0.4F * h * this.jumpStrength;
                    this.velocityZ = this.velocityZ + 0.4F * i * this.jumpStrength;
                    this.playSound("mob.horse.jump", 0.4F, 1.0F);
                }

                this.jumpStrength = 0.0F;
            }

            this.stepHeight = 1.0F;
            this.flyingSpeed = this.getSpeed() * 0.1F;
            if (!this.world.isClient) {
                this.setSpeed((float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                super.moveRelative(f, g);
            }

            if (this.onGround) {
                this.jumpStrength = 0.0F;
                this.setInAir(false);
            }

            this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
            double d = this.x - this.lastX;
            double e = this.z - this.lastZ;
            float j = MathHelper.sqrt(d * d + e * e) * 4.0F;
            if (j > 1.0F) {
                j = 1.0F;
            }

            this.walkAnimationSpeed = this.walkAnimationSpeed + (j - this.walkAnimationSpeed) * 0.4F;
            this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
        } else {
            this.stepHeight = 0.5F;
            this.flyingSpeed = 0.02F;
            super.moveRelative(f, g);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("EatingHaystack", this.isEatingHay());
        nbtCompound.putBoolean("ChestedHorse", this.hasChest());
        nbtCompound.putBoolean("HasReproduced", this.hasBred());
        nbtCompound.putBoolean("Bred", this.isBred());
        nbtCompound.putInt("Type", this.getType());
        nbtCompound.putInt("Variant", this.getVariant());
        nbtCompound.putInt("Temper", this.getTemper());
        nbtCompound.putBoolean("Tame", this.isTame());
        if (this.getOwnerUuid() != null) {
            nbtCompound.putString("OwnerUUID", this.getOwnerUuid().toString());
        }

        if (this.hasChest()) {
            NbtList nbtList = new NbtList();

            for (int i = 2; i < this.inventory.getSize(); i++) {
                ItemStack itemStack = this.inventory.getItem(i);
                if (itemStack != null) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    itemStack.writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }

        if (this.inventory.getItem(1) != null) {
            nbtCompound.put("ArmorItem", this.inventory.getItem(1).writeNbt(new NbtCompound()));
        }

        if (this.inventory.getItem(0) != null) {
            nbtCompound.put("SaddleItem", this.inventory.getItem(0).writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setEatingHay(nbtCompound.getBoolean("EatingHaystack"));
        this.setBred(nbtCompound.getBoolean("Bred"));
        this.setHasChest(nbtCompound.getBoolean("ChestedHorse"));
        this.setHasBred(nbtCompound.getBoolean("HasReproduced"));
        this.setType(nbtCompound.getInt("Type"));
        this.setVariant(nbtCompound.getInt("Variant"));
        this.setTemper(nbtCompound.getInt("Temper"));
        this.setTame(nbtCompound.getBoolean("Tame"));
        String string = "";
        if (nbtCompound.contains("OwnerUUID", 8)) {
            string = nbtCompound.getString("OwnerUUID");
        } else {
            String string2 = nbtCompound.getString("Owner");
            string = UserConverter.convertMobOwner(this.getServer(), string2);
        }

        if (!string.isEmpty()) {
            this.setOwnerName(UUID.fromString(string));
        }

        EntityAttributeInstance entityAttributeInstance = this.getAttributes().get("Speed");
        if (entityAttributeInstance != null) {
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(entityAttributeInstance.getBase() * 0.25);
        }

        if (this.hasChest()) {
            NbtList nbtList = nbtCompound.getList("Items", 10);
            this.updateInventory();

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot") & 255;
                if (j >= 2 && j < this.inventory.getSize()) {
                    this.inventory.setItem(j, ItemStack.fromNbt(nbtCompound2));
                }
            }
        }

        if (nbtCompound.contains("ArmorItem", 10)) {
            ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("ArmorItem"));
            if (itemStack != null && isHorseArmor(itemStack.getItem())) {
                this.inventory.setItem(1, itemStack);
            }
        }

        if (nbtCompound.contains("SaddleItem", 10)) {
            ItemStack itemStack2 = ItemStack.fromNbt(nbtCompound.getCompound("SaddleItem"));
            if (itemStack2 != null && itemStack2.getItem() == Items.SADDLE) {
                this.inventory.setItem(0, itemStack2);
            }
        }

        this.updateSaddle();
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        if (animalEntity == this) {
            return false;
        } else if (animalEntity.getClass() != this.getClass()) {
            return false;
        } else {
            HorseBaseEntity horseBaseEntity = (HorseBaseEntity)animalEntity;
            if (this.canBreed() && horseBaseEntity.canBreed()) {
                int i = this.getType();
                int j = horseBaseEntity.getType();
                return i == j || i == 0 && j == 1 || i == 1 && j == 0;
            } else {
                return false;
            }
        }
    }

    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        HorseBaseEntity horseBaseEntity = (HorseBaseEntity)passiveEntity;
        HorseBaseEntity horseBaseEntity2 = new HorseBaseEntity(this.world);
        int i = this.getType();
        int j = horseBaseEntity.getType();
        int k = 0;
        if (i == j) {
            k = i;
        } else if (i == 0 && j == 1 || i == 1 && j == 0) {
            k = 2;
        }

        if (k == 0) {
            int l = this.random.nextInt(9);
            int m;
            if (l < 4) {
                m = this.getVariant() & 0xFF;
            } else if (l < 8) {
                m = horseBaseEntity.getVariant() & 0xFF;
            } else {
                m = this.random.nextInt(7);
            }

            int p = this.random.nextInt(5);
            if (p < 2) {
                m |= this.getVariant() & 0xFF00;
            } else if (p < 4) {
                m |= horseBaseEntity.getVariant() & 0xFF00;
            } else {
                m |= this.random.nextInt(5) << 8 & 0xFF00;
            }

            horseBaseEntity2.setVariant(m);
        }

        horseBaseEntity2.setType(k);
        double d = this.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + passiveEntity.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + this.getChildHealthBonus();
        horseBaseEntity2.getAttribute(EntityAttributes.MAX_HEALTH).setBase(d / 3.0);
        double e = this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + passiveEntity.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + this.getChildJumpStrengthBonus();
        horseBaseEntity2.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(e / 3.0);
        double f = this.getAttribute(EntityAttributes.MOVEMENT_SPEED).getBase()
            + passiveEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).getBase()
            + this.getMovementSpeedBonus();
        horseBaseEntity2.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(f / 3.0);
        return horseBaseEntity2;
    }

    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, EntityData entityData) {
        entityData = super.initialize(localDifficulty, entityData);
        int i = 0;
        int j = 0;
        if (entityData instanceof HorseBaseEntity.Data) {
            i = ((HorseBaseEntity.Data)entityData).type;
            j = ((HorseBaseEntity.Data)entityData).variant & 0xFF | this.random.nextInt(5) << 8;
        } else {
            if (this.random.nextInt(10) == 0) {
                i = 1;
            } else {
                int k = this.random.nextInt(7);
                int l = this.random.nextInt(5);
                i = 0;
                j = k | l << 8;
            }

            entityData = new HorseBaseEntity.Data(i, j);
        }

        this.setType(i);
        this.setVariant(j);
        if (this.random.nextInt(5) == 0) {
            this.setBreedingAge(-24000);
        }

        if (i != 4 && i != 3) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(this.getChildHealthBonus());
            if (i == 0) {
                this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(this.getMovementSpeedBonus());
            } else {
                this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.175F);
            }
        } else {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(15.0);
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
        }

        if (i != 2 && i != 1) {
            this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(this.getChildJumpStrengthBonus());
        } else {
            this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(0.5);
        }

        this.setHealth(this.getMaxHealth());
        return entityData;
    }

    public void setJumpStrength(int i) {
        if (this.isSaddled()) {
            if (i < 0) {
                i = 0;
            } else {
                this.jumping = true;
                this.updateAnger();
            }

            if (i >= 90) {
                this.jumpStrength = 1.0F;
            } else {
                this.jumpStrength = 0.4F + 0.4F * i / 90.0F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getGrassAnimationProgress(float f) {
        return this.lastEatingGrassAnimationProgress + (this.eatingGrassAnimationProgress - this.lastEatingGrassAnimationProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    public float getAngryAnimationProgress(float f) {
        return this.lastAngryAnimationProgress + (this.angryAnimationProgress - this.lastAngryAnimationProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    public float getEatingAnimationProgress(float f) {
        return this.lastEatingAnimationProgress + (this.eatingAnimationProgress - this.lastEatingAnimationProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    protected void addTamingParticles(boolean bl) {
        ParticleType particleType = bl ? ParticleType.HEART : ParticleType.SMOKE_NORMAL;

        for (int i = 0; i < 7; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleType,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.5 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    d,
                    e,
                    f
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 7) {
            this.addTamingParticles(true);
        } else if (b == 6) {
            this.addTamingParticles(false);
        } else {
            super.doEvent(b);
        }
    }

    @Override
    public void updateRiderPositon() {
        super.updateRiderPositon();
        if (this.lastAngryAnimationProgress > 0.0F) {
            float f = MathHelper.sin(this.bodyYaw * (float) Math.PI / 180.0F);
            float g = MathHelper.cos(this.bodyYaw * (float) Math.PI / 180.0F);
            float h = 0.7F * this.lastAngryAnimationProgress;
            float i = 0.15F * this.lastAngryAnimationProgress;
            this.rider.setPosition(this.x + h * f, this.y + this.getMountHeight() + this.rider.getRideHeight() + i, this.z - h * g);
            if (this.rider instanceof LivingEntity) {
                ((LivingEntity)this.rider).bodyYaw = this.bodyYaw;
            }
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

    public static boolean isHorseArmor(Item item) {
        return item == Items.IRON_HORSE_ARMOR || item == Items.GOLDEN_HORSE_ARMOR || item == Items.DIAMOND_HORSE_ARMOR;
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
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (i == 499 && this.canHaveChest()) {
            if (itemStack == null && this.hasChest()) {
                this.setHasChest(false);
                this.updateInventory();
                return true;
            }

            if (itemStack != null && itemStack.getItem() == Item.byBlock(Blocks.CHEST) && !this.hasChest()) {
                this.setHasChest(true);
                this.updateInventory();
                return true;
            }
        }

        int j = i - 400;
        if (j >= 0 && j < 2 && j < this.inventory.getSize()) {
            if (j == 0 && itemStack != null && itemStack.getItem() != Items.SADDLE) {
                return false;
            } else if (j != 1 || (itemStack == null || isHorseArmor(itemStack.getItem())) && this.canHaveArmor()) {
                this.inventory.setItem(j, itemStack);
                this.updateSaddle();
                return true;
            } else {
                return false;
            }
        } else {
            int k = i - 500 + 2;
            if (k >= 2 && k < this.inventory.getSize()) {
                this.inventory.setItem(k, itemStack);
                return true;
            } else {
                return false;
            }
        }
    }

    public static class Data implements EntityData {
        public int type;
        public int variant;

        public Data(int i, int j) {
            this.type = i;
            this.variant = j;
        }
    }
}

