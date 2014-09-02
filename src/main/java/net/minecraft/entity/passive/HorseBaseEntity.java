package net.minecraft.entity.passive;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4534;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.class_1714;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.HorseBondWithPlayerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.SimpleInventoryListener;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.ServerConfigHandler;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class HorseBaseEntity extends AnimalEntity implements SimpleInventoryListener {
    private static final Predicate EATING_GRASS_ENTITY_PREDICATE = new class_4534();
    private static final EntityAttribute JUMP_STRENGTH_ATTRIBUTE = new ClampedEntityAttribute(null, "horse.jumpStrength", 0.7, 0.0, 2.0)
        .setName("Jump Strength")
        .setTracked(true);
    private static final String[] HORSE_ARMOR_TEXTURES = new String[]{
        null,
        "textures/entity/horse/armor/horse_armor_iron.png",
        "textures/entity/horse/armor/horse_armor_gold.png",
        "textures/entity/horse/armor/horse_armor_diamond.png"
    };
    private static final String[] field_6905 = new String[]{"", "meo", "goo", "dio"};
    private static final int[] field_6906 = new int[]{0, 5, 7, 11};
    private static final String[] HORSE_TEXTURES = new String[]{
        "textures/entity/horse/horse_white.png",
        "textures/entity/horse/horse_creamy.png",
        "textures/entity/horse/horse_chestnut.png",
        "textures/entity/horse/horse_brown.png",
        "textures/entity/horse/horse_black.png",
        "textures/entity/horse/horse_gray.png",
        "textures/entity/horse/horse_darkbrown.png"
    };
    private static final String[] field_6879 = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
    private static final String[] HORSE_MARKINGS_TEXTURES = new String[]{
        null,
        "textures/entity/horse/horse_markings_white.png",
        "textures/entity/horse/horse_markings_whitefield.png",
        "textures/entity/horse/horse_markings_whitedots.png",
        "textures/entity/horse/horse_markings_blackdots.png"
    };
    private static final String[] field_6881 = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
    private int eatingGrassTicks;
    private int eatingTicks;
    private int angryTicks;
    public int field_6897;
    public int field_6898;
    protected boolean inAir;
    private AnimalInventory inventory;
    private boolean field_6886;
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
    private String field_6895;
    private String[] field_6896 = new String[3];
    private boolean field_11974 = false;

    public HorseBaseEntity(World var1) {
        super(var1);
        this.setBounds(1.4F, 1.6F);
        this.isFireImmune = false;
        this.setHasChest(false);
        ((MobNavigation)this.getNavigation()).method_11027(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new EscapeDangerGoal(this, 1.2));
        this.goals.add(1, new HorseBondWithPlayerGoal(this, 1.2));
        this.goals.add(2, new BreedGoal(this, 1.0));
        this.goals.add(4, new FollowParentGoal(this, 1.0));
        this.goals.add(6, new WanderAroundGoal(this, 0.7));
        this.goals.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(8, new LookAroundGoal(this));
        this.method_6243();
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, 0);
        this.dataTracker.track(19, (byte)0);
        this.dataTracker.track(20, 0);
        this.dataTracker.track(21, String.valueOf(""));
        this.dataTracker.track(22, 0);
    }

    public void setType(int var1) {
        this.dataTracker.setProperty(19, (byte)var1);
        this.method_6245();
    }

    public int getType() {
        return this.dataTracker.getByte(19);
    }

    public void setVariant(int var1) {
        this.dataTracker.setProperty(20, var1);
        this.method_6245();
    }

    public int getVariant() {
        return this.dataTracker.getInt(20);
    }

    @Override
    public String getTranslationKey() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        }

        int var1 = this.getType();
        switch (var1) {
            case 0:
            default:
                return CommonI18n.translate("entity.horse.name");
            case 1:
                return CommonI18n.translate("entity.donkey.name");
            case 2:
                return CommonI18n.translate("entity.mule.name");
            case 3:
                return CommonI18n.translate("entity.zombiehorse.name");
            case 4:
                return CommonI18n.translate("entity.skeletonhorse.name");
        }
    }

    private boolean getHorseFlag(int var1) {
        return (this.dataTracker.getInt(16) & var1) != 0;
    }

    private void setHorseFlag(int var1, boolean var2) {
        int var3 = this.dataTracker.getInt(16);
        if (var2) {
            this.dataTracker.setProperty(16, var3 | var1);
        } else {
            this.dataTracker.setProperty(16, var3 & ~var1);
        }
    }

    public boolean method_6237() {
        return !this.isBaby();
    }

    public boolean isTame() {
        return this.getHorseFlag(2);
    }

    public boolean method_6254() {
        return this.method_6237();
    }

    public String getOwnerUuid() {
        return this.dataTracker.getString(21);
    }

    public void method_6234(String var1) {
        this.dataTracker.setProperty(21, var1);
    }

    public float method_6256() {
        int var1 = this.age();
        return var1 >= 0 ? 1.0F : 0.5F + (-24000 - var1) / -24000.0F * 0.5F;
    }

    @Override
    public void method_5377(boolean var1) {
        if (var1) {
            this.method_5378(this.method_6256());
        } else {
            this.method_5378(1.0F);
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
        return !this.method_6276() && super.isTameable();
    }

    @Override
    protected void method_6175(float var1) {
        if (var1 > 6.0F && this.isEating()) {
            this.setEatingGrass(false);
        }
    }

    public boolean hasChest() {
        return this.getHorseFlag(8);
    }

    public int method_6259() {
        return this.dataTracker.getInt(22);
    }

    private int method_8391(ItemStack var1) {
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

    public boolean isEating() {
        return this.getHorseFlag(32);
    }

    public boolean isAngry() {
        return this.getHorseFlag(64);
    }

    public boolean isReadyToBreed() {
        return this.getHorseFlag(16);
    }

    public boolean hasBred() {
        return this.field_6886;
    }

    public void method_8390(ItemStack var1) {
        this.dataTracker.setProperty(22, this.method_8391(var1));
        this.method_6245();
    }

    public void setBred(boolean var1) {
        this.setHorseFlag(16, var1);
    }

    public void setHasChest(boolean var1) {
        this.setHorseFlag(8, var1);
    }

    public void setHasBred(boolean var1) {
        this.field_6886 = var1;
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
    public boolean damage(DamageSource var1, float var2) {
        Entity var3 = var1.getAttacker();
        return this.rider != null && this.rider.equals(var3) ? false : super.damage(var1, var2);
    }

    @Override
    public int getArmorProtectionValue() {
        return field_6906[this.method_6259()];
    }

    @Override
    public boolean isPushable() {
        return this.rider == null;
    }

    public boolean method_6265() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.z);
        this.world.getBiome(new BlockPos(var1, 0, var2));
        return true;
    }

    public void method_6266() {
        if (!this.world.isClient && this.hasChest()) {
            this.dropItem(Item.fromBlock(Blocks.CHEST), 1);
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
    public void handleFallDamage(float var1, float var2) {
        if (var1 > 1.0F) {
            this.playSound("mob.horse.land", 0.4F, 1.0F);
        }

        int var3 = MathHelper.ceil((var1 * 0.5F - 3.0F) * var2);
        if (var3 > 0) {
            this.damage(DamageSource.FALL, var3);
            if (this.rider != null) {
                this.rider.damage(DamageSource.FALL, var3);
            }

            Block var4 = this.world.getBlockState(new BlockPos(this.x, this.y - 0.2 - this.prevYaw, this.z)).getBlock();
            if (var4.getMaterial() != Material.AIR && !this.isSilent()) {
                BlockSoundGroup var5 = var4.soundGroup;
                this.world.playSound(this, var5.getStepId(), var5.getVolume() * 0.5F, var5.getPitch() * 0.75F);
            }
        }
    }

    private int method_6242() {
        int var1 = this.getType();
        return !this.hasChest() || var1 != 1 && var1 != 2 ? 2 : 17;
    }

    private void method_6243() {
        AnimalInventory var1 = this.inventory;
        this.inventory = new AnimalInventory("HorseChest", this.method_6242());
        this.inventory.setName(this.getTranslationKey());
        if (var1 != null) {
            var1.removeListener(this);
            int var2 = Math.min(var1.getInvSize(), this.inventory.getInvSize());

            for (int var3 = 0; var3 < var2; var3++) {
                ItemStack var4 = var1.getInvStack(var3);
                if (var4 != null) {
                    this.inventory.setInvStack(var3, var4.copy());
                }
            }
        }

        this.inventory.addListener(this);
        this.updateSaddle();
    }

    private void updateSaddle() {
        if (!this.world.isClient) {
            this.setSaddled(this.inventory.getInvStack(0) != null);
            if (this.drawHoverEffect()) {
                this.method_8390(this.inventory.getInvStack(1));
            }
        }
    }

    @Override
    public void onChanged(SimpleInventory var1) {
        int var2 = this.method_6259();
        boolean var3 = this.isSaddled();
        this.updateSaddle();
        if (this.ticksAlive > 20) {
            if (var2 == 0 && var2 != this.method_6259()) {
                this.playSound("mob.horse.armor", 0.5F, 1.0F);
            } else if (var2 != this.method_6259()) {
                this.playSound("mob.horse.armor", 0.5F, 1.0F);
            }

            if (!var3 && this.isSaddled()) {
                this.playSound("mob.horse.leather", 0.5F, 1.0F);
            }
        }
    }

    @Override
    public boolean canSpawn() {
        this.method_6265();
        return super.canSpawn();
    }

    protected HorseBaseEntity method_6231(Entity var1, double var2) {
        double var4 = Double.MAX_VALUE;
        Entity var6 = null;

        for (Entity var9 : this.world.getEntitiesIn(var1, var1.getBoundingBox().stretch(var2, var2, var2), EATING_GRASS_ENTITY_PREDICATE)) {
            double var10 = var9.squaredDistanceTo(var1.x, var1.y, var1.z);
            if (var10 < var4) {
                var6 = var9;
                var4 = var10;
            }
        }

        return (HorseBaseEntity)var6;
    }

    public double getJumpStrength() {
        return this.initializeAttribute(JUMP_STRENGTH_ATTRIBUTE).getValue();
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
    protected Item getDefaultDrop() {
        boolean var1 = this.random.nextInt(4) == 0;
        int var2 = this.getType();
        if (var2 == 4) {
            return Items.BONE;
        } else if (var2 == 3) {
            return var1 ? null : Items.ROTTEN_FLESH;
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
        if (this.random.nextInt(10) == 0 && !this.method_2610()) {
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

    protected String method_6269() {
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
        BlockSoundGroup var3 = var2.soundGroup;
        if (this.world.getBlockState(var1.up()).getBlock() == Blocks.SNOW_LAYER) {
            var3 = Blocks.SNOW_LAYER.soundGroup;
        }

        if (!var2.getMaterial().isFluid()) {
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
            } else if (var3 == Block.WOOD_SOUND_GROUP) {
                this.playSound("mob.horse.wood", var3.getVolume() * 0.15F, var3.getPitch());
            } else {
                this.playSound("mob.horse.soft", var3.getVolume() * 0.15F, var3.getPitch());
            }
        }
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.getAttributeContainer().register(JUMP_STRENGTH_ATTRIBUTE);
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(53.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.225F);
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
    public int getMinAmbientSoundDelay() {
        return 400;
    }

    @Environment(EnvType.CLIENT)
    public boolean method_6271() {
        return this.getType() == 0 || this.method_6259() > 0;
    }

    private void method_6245() {
        this.field_6895 = null;
    }

    public void openInventory(PlayerEntity var1) {
        if (!this.world.isClient && (this.rider == null || this.rider == var1) && this.isTame()) {
            this.inventory.setName(this.getTranslationKey());
            var1.openHorseInventory(this, this.inventory);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean method_11071() {
        return this.field_11974;
    }

    @Environment(EnvType.CLIENT)
    private void method_6246() {
        this.field_6895 = "horse/";
        this.field_6896[0] = null;
        this.field_6896[1] = null;
        this.field_6896[2] = null;
        int var1 = this.getType();
        int var2 = this.getVariant();
        if (var1 == 0) {
            int var3 = var2 & 0xFF;
            int var4 = (var2 & 0xFF00) >> 8;
            if (var3 >= HORSE_TEXTURES.length) {
                this.field_11974 = false;
                return;
            }

            this.field_6896[0] = HORSE_TEXTURES[var3];
            this.field_6895 = this.field_6895 + field_6879[var3];
            if (var4 >= HORSE_MARKINGS_TEXTURES.length) {
                this.field_11974 = false;
                return;
            }

            this.field_6896[1] = HORSE_MARKINGS_TEXTURES[var4];
            this.field_6895 = this.field_6895 + field_6881[var4];
        } else {
            this.field_6896[0] = "";
            this.field_6895 = this.field_6895 + "_" + var1 + "_";
        }

        int var5 = this.method_6259();
        if (var5 >= HORSE_ARMOR_TEXTURES.length) {
            this.field_11974 = false;
        } else {
            this.field_6896[2] = HORSE_ARMOR_TEXTURES[var5];
            this.field_6895 = this.field_6895 + field_6905[var5];
            this.field_11974 = true;
        }
    }

    @Environment(EnvType.CLIENT)
    public String method_6272() {
        if (this.field_6895 == null) {
            this.method_6246();
        }

        return this.field_6895;
    }

    @Environment(EnvType.CLIENT)
    public String[] method_6273() {
        if (this.field_6895 == null) {
            this.method_6246();
        }

        return this.field_6896;
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.SPAWN_EGG) {
            return super.method_2537(var1);
        }

        if (!this.isTame() && this.method_6276()) {
            return false;
        }

        if (this.isTame() && this.method_6237() && var1.isSneaking()) {
            this.openInventory(var1);
            return true;
        }

        if (this.method_6254() && this.rider != null) {
            return super.method_2537(var1);
        }

        if (var2 != null) {
            boolean var3 = false;
            if (this.drawHoverEffect()) {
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

            if (!var3 && !this.method_6276()) {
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
                } else if (Block.getBlockFromItem(var2.getItem()) == Blocks.HAY_BALE) {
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
                    if (this.isTame() && this.age() == 0) {
                        var3 = true;
                        this.lovePlayer(var1);
                    }
                } else if (var2.getItem() == Items.GOLDEN_APPLE) {
                    var7 = 10.0F;
                    var5 = 240;
                    var6 = 10;
                    if (this.isTame() && this.age() == 0) {
                        var3 = true;
                        this.lovePlayer(var1);
                    }
                }

                if (this.getHealth() < this.getMaxHealth() && var7 > 0.0F) {
                    this.heal(var7);
                    var3 = true;
                }

                if (!this.method_6237() && var5 > 0) {
                    this.method_6095(var5);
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
                if (var2 != null && var2.canUseOnEntity(var1, this)) {
                    return true;
                }

                this.playAngrySound();
                return true;
            }

            if (!var3 && this.method_6275() && !this.hasChest() && var2.getItem() == Item.fromBlock(Blocks.CHEST)) {
                this.setHasChest(true);
                this.playSound("mob.chickenplop", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                var3 = true;
                this.method_6243();
            }

            if (!var3 && this.method_6254() && !this.isSaddled() && var2.getItem() == Items.SADDLE) {
                this.openInventory(var1);
                return true;
            }

            if (var3) {
                if (!var1.abilities.creativeMode && --var2.count == 0) {
                    var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                }

                return true;
            }
        }

        if (!this.method_6254() || this.rider != null) {
            return super.method_2537(var1);
        }

        if (var2 != null && var2.canUseOnEntity(var1, this)) {
            return true;
        }

        this.putPlayerOnBack(var1);
        return true;
    }

    private void putPlayerOnBack(PlayerEntity var1) {
        var1.yaw = this.yaw;
        var1.pitch = this.pitch;
        this.setEatingGrass(false);
        this.setAngry(false);
        if (!this.world.isClient) {
            var1.startRiding(this);
        }
    }

    public boolean drawHoverEffect() {
        return this.getType() == 0;
    }

    public boolean method_6275() {
        int var1 = this.getType();
        return var1 == 2 || var1 == 1;
    }

    @Override
    protected boolean method_2610() {
        return this.rider != null && this.isSaddled() ? true : this.isEating() || this.isAngry();
    }

    public boolean method_6276() {
        int var1 = this.getType();
        return var1 == 3 || var1 == 4;
    }

    public boolean method_6277() {
        return this.method_6276() || this.getType() == 2;
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return false;
    }

    private void method_6247() {
        this.field_6897 = 1;
    }

    @Override
    public void onKilled(DamageSource var1) {
        super.onKilled(var1);
        if (!this.world.isClient) {
            this.method_6240();
        }
    }

    @Override
    public void tickMovement() {
        if (this.random.nextInt(200) == 0) {
            this.method_6247();
        }

        super.tickMovement();
        if (!this.world.isClient) {
            if (this.random.nextInt(900) == 0 && this.deathTime == 0) {
                this.heal(1.0F);
            }

            if (!this.isEating()
                && this.rider == null
                && this.random.nextInt(300) == 0
                && this.world.getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.y) - 1, MathHelper.floor(this.z))).getBlock()
                    == Blocks.GRASS) {
                this.setEatingGrass(true);
            }

            if (this.isEating() && ++this.eatingGrassTicks > 50) {
                this.eatingGrassTicks = 0;
                this.setEatingGrass(false);
            }

            if (this.isReadyToBreed() && !this.method_6237() && !this.isEating()) {
                HorseBaseEntity var1 = this.method_6231(this, 16.0);
                if (var1 != null && this.squaredDistanceTo(var1) > 4.0) {
                    this.navigation.findPathTo(var1);
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient && this.dataTracker.isDirty()) {
            this.dataTracker.clearDirty();
            this.method_6245();
        }

        if (this.eatingTicks > 0 && ++this.eatingTicks > 30) {
            this.eatingTicks = 0;
            this.setHorseFlag(128, false);
        }

        if (!this.world.isClient && this.angryTicks > 0 && ++this.angryTicks > 20) {
            this.angryTicks = 0;
            this.setAngry(false);
        }

        if (this.field_6897 > 0 && ++this.field_6897 > 8) {
            this.field_6897 = 0;
        }

        if (this.field_6898 > 0) {
            this.field_6898++;
            if (this.field_6898 > 300) {
                this.field_6898 = 0;
            }
        }

        this.lastEatingGrassAnimationProgress = this.eatingGrassAnimationProgress;
        if (this.isEating()) {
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
            && this.method_6237()
            && !this.method_6277()
            && this.getHealth() >= this.getMaxHealth()
            && this.isInLove();
    }

    @Override
    public void setSwimming(boolean var1) {
        this.setHorseFlag(32, var1);
    }

    public void setEatingGrass(boolean var1) {
        this.setSwimming(var1);
    }

    public void setAngry(boolean var1) {
        if (var1) {
            this.setEatingGrass(false);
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
        String var1 = this.method_6269();
        if (var1 != null) {
            this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    public void method_6240() {
        this.method_6232(this, this.inventory);
        this.method_6266();
    }

    private void method_6232(Entity var1, AnimalInventory var2) {
        if (var2 != null && !this.world.isClient) {
            for (int var3 = 0; var3 < var2.getInvSize(); var3++) {
                ItemStack var4 = var2.getInvStack(var3);
                if (var4 != null) {
                    this.dropItem(var4, 0.0F);
                }
            }
        }
    }

    public boolean bondWithPlayer(PlayerEntity var1) {
        this.method_6234(var1.getUuid().toString());
        this.setTame(true);
        return true;
    }

    @Override
    public void travel(float var1, float var2) {
        if (this.rider != null && this.rider instanceof LivingEntity && this.isSaddled()) {
            this.prevYaw = this.yaw = this.rider.yaw;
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
                this.velocityY = this.getJumpStrength() * this.jumpStrength;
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
            this.flyingSpeed = this.getMovementSpeed() * 0.1F;
            if (!this.world.isClient) {
                this.setMovementSpeed((float)this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getValue());
                super.travel(var1, var2);
            }

            if (this.onGround) {
                this.jumpStrength = 0.0F;
                this.setInAir(false);
            }

            this.field_6748 = this.field_6749;
            double var10 = this.x - this.prevX;
            double var5 = this.z - this.prevZ;
            float var7 = MathHelper.sqrt(var10 * var10 + var5 * var5) * 4.0F;
            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            this.field_6749 = this.field_6749 + (var7 - this.field_6749) * 0.4F;
            this.field_6750 = this.field_6750 + this.field_6749;
        } else {
            this.stepHeight = 0.5F;
            this.flyingSpeed = 0.02F;
            super.travel(var1, var2);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putBoolean("EatingHaystack", this.isEating());
        var1.putBoolean("ChestedHorse", this.hasChest());
        var1.putBoolean("HasReproduced", this.hasBred());
        var1.putBoolean("Bred", this.isReadyToBreed());
        var1.putInt("Type", this.getType());
        var1.putInt("Variant", this.getVariant());
        var1.putInt("Temper", this.getTemper());
        var1.putBoolean("Tame", this.isTame());
        var1.putString("OwnerUUID", this.getOwnerUuid());
        if (this.hasChest()) {
            NbtList var2 = new NbtList();

            for (int var3 = 2; var3 < this.inventory.getInvSize(); var3++) {
                ItemStack var4 = this.inventory.getInvStack(var3);
                if (var4 != null) {
                    NbtCompound var5 = new NbtCompound();
                    var5.putByte("Slot", (byte)var3);
                    var4.toNbt(var5);
                    var2.add(var5);
                }
            }

            var1.put("Items", var2);
        }

        if (this.inventory.getInvStack(1) != null) {
            var1.put("ArmorItem", this.inventory.getInvStack(1).toNbt(new NbtCompound()));
        }

        if (this.inventory.getInvStack(0) != null) {
            var1.put("SaddleItem", this.inventory.getInvStack(0).toNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setEatingGrass(var1.getBoolean("EatingHaystack"));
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
            var2 = ServerConfigHandler.getPlayerUuidByName(var3);
        }

        if (var2.length() > 0) {
            this.method_6234(var2);
        }

        EntityAttributeInstance var9 = this.getAttributeContainer().get("Speed");
        if (var9 != null) {
            this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(var9.getBaseValue() * 0.25);
        }

        if (this.hasChest()) {
            NbtList var4 = var1.getList("Items", 10);
            this.method_6243();

            for (int var5 = 0; var5 < var4.size(); var5++) {
                NbtCompound var6 = var4.getCompound(var5);
                int var7 = var6.getByte("Slot") & 255;
                if (var7 >= 2 && var7 < this.inventory.getInvSize()) {
                    this.inventory.setInvStack(var7, ItemStack.fromNbt(var6));
                }
            }
        }

        if (var1.contains("ArmorItem", 10)) {
            ItemStack var10 = ItemStack.fromNbt(var1.getCompound("ArmorItem"));
            if (var10 != null && isHorseArmor(var10.getItem())) {
                this.inventory.setInvStack(1, var10);
            }
        }

        if (var1.contains("SaddleItem", 10)) {
            ItemStack var11 = ItemStack.fromNbt(var1.getCompound("SaddleItem"));
            if (var11 != null && var11.getItem() == Items.SADDLE) {
                this.inventory.setInvStack(0, var11);
            }
        } else if (var1.getBoolean("Saddle")) {
            this.inventory.setInvStack(0, new ItemStack(Items.SADDLE));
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
    public PassiveEntity breed(PassiveEntity var1) {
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
        double var14 = this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).getBaseValue()
            + var1.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).getBaseValue()
            + this.getChildHealthBonus();
        var3.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(var14 / 3.0);
        double var15 = this.initializeAttribute(JUMP_STRENGTH_ATTRIBUTE).getBaseValue()
            + var1.initializeAttribute(JUMP_STRENGTH_ATTRIBUTE).getBaseValue()
            + this.getChildJumpStrengthBonus();
        var3.initializeAttribute(JUMP_STRENGTH_ATTRIBUTE).setBaseValue(var15 / 3.0);
        double var11 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getBaseValue()
            + var1.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getBaseValue()
            + this.method_6253();
        var3.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(var11 / 3.0);
        return var3;
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        int var3 = 0;
        int var4 = 0;
        if (var2 instanceof class_1714) {
            var3 = ((class_1714)var2).field_6908;
            var4 = ((class_1714)var2).field_6909 & 0xFF | this.random.nextInt(5) << 8;
        } else {
            if (this.random.nextInt(10) == 0) {
                var3 = 1;
            } else {
                int var5 = this.random.nextInt(7);
                int var6 = this.random.nextInt(5);
                var3 = 0;
                var4 = var5 | var6 << 8;
            }

            var2 = new class_1714(var3, var4);
        }

        this.setType(var3);
        this.setVariant(var4);
        if (this.random.nextInt(5) == 0) {
            this.setAge(-24000);
        }

        if (var3 != 4 && var3 != 3) {
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(this.getChildHealthBonus());
            if (var3 == 0) {
                this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(this.method_6253());
            } else {
                this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.175F);
            }
        } else {
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(15.0);
            this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.2F);
        }

        if (var3 != 2 && var3 != 1) {
            this.initializeAttribute(JUMP_STRENGTH_ATTRIBUTE).setBaseValue(this.getChildJumpStrengthBonus());
        } else {
            this.initializeAttribute(JUMP_STRENGTH_ATTRIBUTE).setBaseValue(0.5);
        }

        this.setHealth(this.getMaxHealth());
        return var2;
    }

    @Environment(EnvType.CLIENT)
    public float method_6289(float var1) {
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

    public void method_6299(int var1) {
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
    public void updatePassengerPosition() {
        super.updatePassengerPosition();
        if (this.lastAngryAnimationProgress > 0.0F) {
            float var1 = MathHelper.sin(this.bodyYaw * (float) Math.PI / 180.0F);
            float var2 = MathHelper.cos(this.bodyYaw * (float) Math.PI / 180.0F);
            float var3 = 0.7F * this.lastAngryAnimationProgress;
            float var4 = 0.15F * this.lastAngryAnimationProgress;
            this.rider.updatePosition(this.x + var3 * var1, this.y + this.getMountedHeightOffset() + this.rider.getHeightOffset() + var4, this.z - var3 * var2);
            if (this.rider instanceof LivingEntity) {
                ((LivingEntity)this.rider).bodyYaw = this.bodyYaw;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected void spawnPlayerReactionParticles(boolean var1) {
        ParticleType var2 = var1 ? ParticleType.HEART : ParticleType.SMOKE;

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
    public void handleStatus(byte var1) {
        if (var1 == 7) {
            this.spawnPlayerReactionParticles(true);
        } else if (var1 == 6) {
            this.spawnPlayerReactionParticles(false);
        } else {
            super.handleStatus(var1);
        }
    }

    private float getChildHealthBonus() {
        return 15.0F + this.random.nextInt(8) + this.random.nextInt(9);
    }

    private double getChildJumpStrengthBonus() {
        return 0.4F + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2;
    }

    private double method_6253() {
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
    public boolean equip(int var1, ItemStack var2) {
        if (var1 == 499 && this.method_6275()) {
            if (var2 == null && this.hasChest()) {
                this.setHasChest(false);
                this.method_6243();
                return true;
            }

            if (var2 != null && var2.getItem() == Item.fromBlock(Blocks.CHEST) && !this.hasChest()) {
                this.setHasChest(true);
                this.method_6243();
                return true;
            }
        }

        int var3 = var1 - 400;
        if (var3 >= 0 && var3 < 2 && var3 < this.inventory.getInvSize()) {
            if (var3 == 0 && var2 != null && var2.getItem() != Items.SADDLE) {
                return false;
            } else if (var3 != 1 || (var2 == null || isHorseArmor(var2.getItem())) && this.drawHoverEffect()) {
                this.inventory.setInvStack(var3, var2);
                this.updateSaddle();
                return true;
            } else {
                return false;
            }
        } else {
            int var4 = var1 - 500 + 2;
            if (var4 >= 2 && var4 < this.inventory.getInvSize()) {
                this.inventory.setInvStack(var4, var2);
                return true;
            } else {
                return false;
            }
        }
    }
}

