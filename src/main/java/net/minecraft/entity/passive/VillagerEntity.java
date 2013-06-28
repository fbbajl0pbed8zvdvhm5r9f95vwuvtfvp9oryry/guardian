package net.minecraft.entity.passive;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tradable;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowGolemGoal;
import net.minecraft.entity.ai.goal.FormCaravanGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.LongDoorInteractGoal;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RestrictOpenDoorGoal;
import net.minecraft.entity.ai.goal.StayIndoorsGoal;
import net.minecraft.entity.ai.goal.StopAndLookAtEntityGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.VillagerMatingGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public class VillagerEntity extends PassiveEntity implements Trader, Tradable {
    private int field_3951;
    private boolean field_3952;
    private boolean field_3953;
    Village field_3950;
    private PlayerEntity customer;
    private TraderOfferList offers;
    private int field_3956;
    private boolean field_3948;
    private int riches;
    private String field_5395;
    private boolean field_5396;
    private float field_5397;
    private static final Map field_3946 = new HashMap();
    private static final Map field_3947 = new HashMap();

    public VillagerEntity(World var1) {
        this(var1, 0);
    }

    public VillagerEntity(World var1, int var2) {
        super(var1);
        this.setProfession(var2);
        this.setBounds(0.6F, 1.8F);
        this.getNavigation().method_2782(true);
        this.getNavigation().method_2780(true);
        this.goals.add(0, new SwimGoal(this));
        this.goals.add(1, new FleeEntityGoal(this, ZombieEntity.class, 8.0F, 0.6, 0.6));
        this.goals.add(1, new StopFollowingCustomerGoal(this));
        this.goals.add(1, new LookAtCustomerGoal(this));
        this.goals.add(2, new StayIndoorsGoal(this));
        this.goals.add(3, new RestrictOpenDoorGoal(this));
        this.goals.add(4, new LongDoorInteractGoal(this, true));
        this.goals.add(5, new GoToWalkTargetGoal(this, 0.6));
        this.goals.add(6, new VillagerMatingGoal(this));
        this.goals.add(7, new FollowGolemGoal(this));
        this.goals.add(8, new FormCaravanGoal(this, 0.32));
        this.goals.add(9, new StopAndLookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goals.add(9, new StopAndLookAtEntityGoal(this, VillagerEntity.class, 5.0F, 0.02F));
        this.goals.add(9, new WanderAroundGoal(this, 0.6));
        this.goals.add(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.5);
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    protected void method_2634() {
        if (--this.field_3951 <= 0) {
            this.world.villageState.method_2840(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
            this.field_3951 = 70 + this.random.nextInt(50);
            this.field_3950 = this.world.villageState.method_2841(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z), 32);
            if (this.field_3950 == null) {
                this.method_6173();
            } else {
                BlockPos var1 = this.field_3950.method_2812();
                this.method_6169(var1.x, var1.y, var1.z, (int)(this.field_3950.getRadius() * 0.6F));
                if (this.field_5396) {
                    this.field_5396 = false;
                    this.field_3950.method_4507(5);
                }
            }
        }

        if (!this.hasCustomer() && this.field_3956 > 0) {
            this.field_3956--;
            if (this.field_3956 <= 0) {
                if (this.field_3948) {
                    if (this.offers.size() > 1) {
                        for (TradeOffer var2 : this.offers) {
                            if (var2.isDisabled()) {
                                var2.increaseSpecialPrice(this.random.nextInt(6) + this.random.nextInt(6) + 2);
                            }
                        }
                    }

                    this.method_3111(1);
                    this.field_3948 = false;
                    if (this.field_3950 != null && this.field_5395 != null) {
                        this.world.sendEntityStatus(this, (byte)14);
                        this.field_3950.method_4505(this.field_5395, 1);
                    }
                }

                this.addStatusEffect(new StatusEffectInstance(StatusEffect.REGENERATION.id, 200, 0));
            }
        }

        super.method_2634();
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        boolean var3 = var2 != null && var2.id == Item.SPAWN_EGG.id;
        if (!var3 && this.isAlive() && !this.hasCustomer() && !this.isBaby()) {
            if (!this.world.isClient) {
                this.setCurrentCustomer(var1);
                var1.method_3168(this, this.method_5391());
            }

            return true;
        } else {
            return super.method_2537(var1);
        }
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, 0);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("Profession", this.profession());
        var1.putInt("Riches", this.riches);
        if (this.offers != null) {
            var1.put("Offers", this.offers.toNbt());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setProfession(var1.getInt("Profession"));
        this.riches = var1.getInt("Riches");
        if (var1.contains("Offers")) {
            NbtCompound var2 = var1.getCompound("Offers");
            this.offers = new TraderOfferList(var2);
        }
    }

    @Override
    protected boolean canImmediatelyDespawn() {
        return false;
    }

    @Override
    protected String getAmbientSound() {
        return this.hasCustomer() ? "mob.villager.haggle" : "mob.villager.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.villager.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.villager.death";
    }

    public void setProfession(int var1) {
        this.dataTracker.setProperty(16, var1);
    }

    public int profession() {
        return this.dataTracker.getInt(16);
    }

    public boolean method_3116() {
        return this.field_3952;
    }

    public void method_3113(boolean var1) {
        this.field_3952 = var1;
    }

    public void method_3114(boolean var1) {
        this.field_3953 = var1;
    }

    public boolean method_3117() {
        return this.field_3953;
    }

    @Override
    public void setAttacker(LivingEntity var1) {
        super.setAttacker(var1);
        if (this.field_3950 != null && var1 != null) {
            this.field_3950.addAttacker(var1);
            if (var1 instanceof PlayerEntity) {
                byte var2 = -1;
                if (this.isBaby()) {
                    var2 = -3;
                }

                this.field_3950.method_4505(((PlayerEntity)var1).getUsername(), var2);
                if (this.isAlive()) {
                    this.world.sendEntityStatus(this, (byte)13);
                }
            }
        }
    }

    @Override
    public void onKilled(DamageSource var1) {
        if (this.field_3950 != null) {
            Entity var2 = var1.getAttacker();
            if (var2 != null) {
                if (var2 instanceof PlayerEntity) {
                    this.field_3950.method_4505(((PlayerEntity)var2).getUsername(), -2);
                } else if (var2 instanceof Monster) {
                    this.field_3950.method_4511();
                }
            } else if (var2 == null) {
                PlayerEntity var3 = this.world.getClosestPlayer(this, 16.0);
                if (var3 != null) {
                    this.field_3950.method_4511();
                }
            }
        }

        super.onKilled(var1);
    }

    @Override
    public void setCurrentCustomer(PlayerEntity var1) {
        this.customer = var1;
    }

    @Override
    public PlayerEntity getCurrentCustomer() {
        return this.customer;
    }

    public boolean hasCustomer() {
        return this.customer != null;
    }

    @Override
    public void trade(TradeOffer var1) {
        var1.use();
        this.ambientSoundChance = -this.getMinAmbientSoundDelay();
        this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
        if (var1.method_3549((TradeOffer)this.offers.get(this.offers.size() - 1))) {
            this.field_3956 = 40;
            this.field_3948 = true;
            if (this.customer != null) {
                this.field_5395 = this.customer.getUsername();
            } else {
                this.field_5395 = null;
            }
        }

        if (var1.getFirstStack().id == Item.EMERALD.id) {
            this.riches = this.riches + var1.getFirstStack().count;
        }
    }

    @Override
    public void method_5501(ItemStack var1) {
        if (!this.world.isClient && this.ambientSoundChance > -this.getMinAmbientSoundDelay() + 20) {
            this.ambientSoundChance = -this.getMinAmbientSoundDelay();
            if (var1 != null) {
                this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
            } else {
                this.playSound("mob.villager.no", this.getSoundVolume(), this.getSoundPitch());
            }
        }
    }

    @Override
    public TraderOfferList getOffers(PlayerEntity var1) {
        if (this.offers == null) {
            this.method_3111(1);
        }

        return this.offers;
    }

    private float method_4566(float var1) {
        float var2 = var1 + this.field_5397;
        return var2 > 0.9F ? 0.9F - (var2 - 0.9F) : var2;
    }

    private void method_3111(int var1) {
        if (this.offers != null) {
            this.field_5397 = MathHelper.sqrt(this.offers.size()) * 0.2F;
        } else {
            this.field_5397 = 0.0F;
        }

        TraderOfferList var2 = new TraderOfferList();
        switch (this.profession()) {
            case 0:
                method_3107(var2, Item.WHEAT.id, this.random, this.method_4566(0.9F));
                method_3107(var2, Block.WOOL.id, this.random, this.method_4566(0.5F));
                method_3107(var2, Item.CHICKEN.id, this.random, this.method_4566(0.5F));
                method_3107(var2, Item.FISH_COOKED.id, this.random, this.method_4566(0.4F));
                method_3110(var2, Item.BREAD.id, this.random, this.method_4566(0.9F));
                method_3110(var2, Item.MELON.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.APPLE.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.COOKIE.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.SHEARS.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.FLINT_AND_STEEL.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.CHICKEN_COOKED.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.ARROW.id, this.random, this.method_4566(0.5F));
                if (this.random.nextFloat() < this.method_4566(0.5F)) {
                    var2.add(
                        new TradeOffer(
                            new ItemStack(Block.GRAVEL_BLOCK, 10), new ItemStack(Item.EMERALD), new ItemStack(Item.FLINT.id, 4 + this.random.nextInt(2), 0)
                        )
                    );
                }
                break;
            case 1:
                method_3107(var2, Item.PAPER.id, this.random, this.method_4566(0.8F));
                method_3107(var2, Item.BOOK.id, this.random, this.method_4566(0.8F));
                method_3107(var2, Item.WRITTEN_BOOK.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Block.BOOKSHELF.id, this.random, this.method_4566(0.8F));
                method_3110(var2, Block.GLASS_BLOCK.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.COMPASS.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.CLOCK.id, this.random, this.method_4566(0.2F));
                if (this.random.nextFloat() < this.method_4566(0.07F)) {
                    Enchantment var8 = Enchantment.field_5457[this.random.nextInt(Enchantment.field_5457.length)];
                    int var10 = MathHelper.nextInt(this.random, var8.getMinimumLevel(), var8.getMaximumLevel());
                    ItemStack var11 = Item.ENCHANTED_BOOK.getAsItemStack(new EnchantmentLevelEntry(var8, var10));
                    int var12 = 2 + this.random.nextInt(5 + var10 * 10) + 3 * var10;
                    var2.add(new TradeOffer(new ItemStack(Item.BOOK), new ItemStack(Item.EMERALD, var12), var11));
                }
                break;
            case 2:
                method_3110(var2, Item.EYE_OF_ENDER.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.XP_BOTTLE.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.REDSTONE.id, this.random, this.method_4566(0.4F));
                method_3110(var2, Block.GLOWSTONE.id, this.random, this.method_4566(0.3F));
                int[] var3 = new int[]{
                    Item.IRON_SWORD.id,
                    Item.DIAMOND_SWORD.id,
                    Item.IRON_CHESTPLATE.id,
                    Item.DIAMOND_CHESTPLATE.id,
                    Item.IRON_AXE.id,
                    Item.DIAMOND_AXE.id,
                    Item.IRON_PICKAXE.id,
                    Item.DIAMOND_PICKAXE.id
                };

                for (int var7 : var3) {
                    if (this.random.nextFloat() < this.method_4566(0.05F)) {
                        var2.add(
                            new TradeOffer(
                                new ItemStack(var7, 1, 0),
                                new ItemStack(Item.EMERALD, 2 + this.random.nextInt(3), 0),
                                EnchantmentHelper.method_3522(this.random, new ItemStack(var7, 1, 0), 5 + this.random.nextInt(15))
                            )
                        );
                    }
                }
                break;
            case 3:
                method_3107(var2, Item.COAL.id, this.random, this.method_4566(0.7F));
                method_3107(var2, Item.IRON_INGOT.id, this.random, this.method_4566(0.5F));
                method_3107(var2, Item.GOLD_INGOT.id, this.random, this.method_4566(0.5F));
                method_3107(var2, Item.DIAMOND.id, this.random, this.method_4566(0.5F));
                method_3110(var2, Item.IRON_SWORD.id, this.random, this.method_4566(0.5F));
                method_3110(var2, Item.DIAMOND_SWORD.id, this.random, this.method_4566(0.5F));
                method_3110(var2, Item.IRON_AXE.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.DIAMOND_AXE.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.IRON_PICKAXE.id, this.random, this.method_4566(0.5F));
                method_3110(var2, Item.DIAMOND_PICKAXE.id, this.random, this.method_4566(0.5F));
                method_3110(var2, Item.IRON_SHOVEL.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.DIAMOND_SHOVEL.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.IRON_HOE.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.DIAMOND_HOE.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.IRON_BOOTS.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.DIAMOND_BOOTS.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.IRON_HELMET.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.DIAMOND_HELMET.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.IRON_CHESTPLATE.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.DIAMOND_CHESTPLATE.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.IRON_LEGGINGS.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.DIAMOND_LEGGINGS.id, this.random, this.method_4566(0.2F));
                method_3110(var2, Item.CHAIN_BOOTS.id, this.random, this.method_4566(0.1F));
                method_3110(var2, Item.CHAIN_HELMET.id, this.random, this.method_4566(0.1F));
                method_3110(var2, Item.CHAIN_CHESTPLATE.id, this.random, this.method_4566(0.1F));
                method_3110(var2, Item.CHAIN_LEGGINGS.id, this.random, this.method_4566(0.1F));
                break;
            case 4:
                method_3107(var2, Item.COAL.id, this.random, this.method_4566(0.7F));
                method_3107(var2, Item.PORKCHOP.id, this.random, this.method_4566(0.5F));
                method_3107(var2, Item.MEAT.id, this.random, this.method_4566(0.5F));
                method_3110(var2, Item.SADDLE.id, this.random, this.method_4566(0.1F));
                method_3110(var2, Item.LEATHER_CHESTPLATE.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.LEATHER_BOOTS.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.LEATHER_HELMET.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.LEATHER_LEGGINGS.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.COOKED_PORKCHOP.id, this.random, this.method_4566(0.3F));
                method_3110(var2, Item.STEAK.id, this.random, this.method_4566(0.3F));
        }

        if (var2.isEmpty()) {
            method_3107(var2, Item.GOLD_INGOT.id, this.random, 1.0F);
        }

        Collections.shuffle(var2);
        if (this.offers == null) {
            this.offers = new TraderOfferList();
        }

        for (int var9 = 0; var9 < var1 && var9 < var2.size(); var9++) {
            this.offers.method_3562((TradeOffer)var2.get(var9));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setTraderOfferList(TraderOfferList var1) {
    }

    private static void method_3107(TraderOfferList var0, int var1, Random var2, float var3) {
        if (var2.nextFloat() < var3) {
            var0.add(new TradeOffer(method_3105(var1, var2), Item.EMERALD));
        }
    }

    private static ItemStack method_3105(int var0, Random var1) {
        return new ItemStack(var0, method_3109(var0, var1), 0);
    }

    private static int method_3109(int var0, Random var1) {
        Pair var2 = (Pair)field_3946.get(var0);
        if (var2 == null) {
            return 1;
        } else {
            return var2.getLeft() >= var2.getRight()
                ? (Integer)var2.getLeft()
                : (Integer)var2.getLeft() + var1.nextInt((Integer)var2.getRight() - (Integer)var2.getLeft());
        }
    }

    private static void method_3110(TraderOfferList var0, int var1, Random var2, float var3) {
        if (var2.nextFloat() < var3) {
            int var4 = method_3112(var1, var2);
            ItemStack var5;
            ItemStack var6;
            if (var4 < 0) {
                var5 = new ItemStack(Item.EMERALD.id, 1, 0);
                var6 = new ItemStack(var1, -var4, 0);
            } else {
                var5 = new ItemStack(Item.EMERALD.id, var4, 0);
                var6 = new ItemStack(var1, 1, 0);
            }

            var0.add(new TradeOffer(var5, var6));
        }
    }

    private static int method_3112(int var0, Random var1) {
        Pair var2 = (Pair)field_3947.get(var0);
        if (var2 == null) {
            return 1;
        } else {
            return var2.getLeft() >= var2.getRight()
                ? (Integer)var2.getLeft()
                : (Integer)var2.getLeft() + var1.nextInt((Integer)var2.getRight() - (Integer)var2.getLeft());
        }
    }

    @Override
    public EntityData method_6156(EntityData var1) {
        var1 = super.method_6156(var1);
        this.setProfession(this.world.random.nextInt(5));
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 12) {
            this.method_3106("heart");
        } else if (var1 == 13) {
            this.method_3106("angryVillager");
        } else if (var1 == 14) {
            this.method_3106("happyVillager");
        } else {
            super.handleStatus(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private void method_3106(String var1) {
        for (int var2 = 0; var2 < 5; var2++) {
            double var3 = this.random.nextGaussian() * 0.02;
            double var5 = this.random.nextGaussian() * 0.02;
            double var7 = this.random.nextGaussian() * 0.02;
            this.world
                .spawnParticle(
                    var1,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 1.0 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    var3,
                    var5,
                    var7
                );
        }
    }

    public void method_4567() {
        this.field_5396 = true;
    }

    public VillagerEntity breed(PassiveEntity var1) {
        VillagerEntity var2 = new VillagerEntity(this.world);
        var2.method_6156(null);
        return var2;
    }

    @Override
    public boolean isTameable() {
        return false;
    }

    static {
        field_3946.put(Item.COAL.id, new Pair(16, 24));
        field_3946.put(Item.IRON_INGOT.id, new Pair(8, 10));
        field_3946.put(Item.GOLD_INGOT.id, new Pair(8, 10));
        field_3946.put(Item.DIAMOND.id, new Pair(4, 6));
        field_3946.put(Item.PAPER.id, new Pair(24, 36));
        field_3946.put(Item.BOOK.id, new Pair(11, 13));
        field_3946.put(Item.WRITTEN_BOOK.id, new Pair(1, 1));
        field_3946.put(Item.ENDER_PEARL.id, new Pair(3, 4));
        field_3946.put(Item.EYE_OF_ENDER.id, new Pair(2, 3));
        field_3946.put(Item.PORKCHOP.id, new Pair(14, 18));
        field_3946.put(Item.MEAT.id, new Pair(14, 18));
        field_3946.put(Item.CHICKEN.id, new Pair(14, 18));
        field_3946.put(Item.FISH_COOKED.id, new Pair(9, 13));
        field_3946.put(Item.WHEAT_SEEDS.id, new Pair(34, 48));
        field_3946.put(Item.MELON_SEEDS.id, new Pair(30, 38));
        field_3946.put(Item.PUMPKIN_SEEDS.id, new Pair(30, 38));
        field_3946.put(Item.WHEAT.id, new Pair(18, 22));
        field_3946.put(Block.WOOL.id, new Pair(14, 22));
        field_3946.put(Item.ROTTEN_FLESH.id, new Pair(36, 64));
        field_3947.put(Item.FLINT_AND_STEEL.id, new Pair(3, 4));
        field_3947.put(Item.SHEARS.id, new Pair(3, 4));
        field_3947.put(Item.IRON_SWORD.id, new Pair(7, 11));
        field_3947.put(Item.DIAMOND_SWORD.id, new Pair(12, 14));
        field_3947.put(Item.IRON_AXE.id, new Pair(6, 8));
        field_3947.put(Item.DIAMOND_AXE.id, new Pair(9, 12));
        field_3947.put(Item.IRON_PICKAXE.id, new Pair(7, 9));
        field_3947.put(Item.DIAMOND_PICKAXE.id, new Pair(10, 12));
        field_3947.put(Item.IRON_SHOVEL.id, new Pair(4, 6));
        field_3947.put(Item.DIAMOND_SHOVEL.id, new Pair(7, 8));
        field_3947.put(Item.IRON_HOE.id, new Pair(4, 6));
        field_3947.put(Item.DIAMOND_HOE.id, new Pair(7, 8));
        field_3947.put(Item.IRON_BOOTS.id, new Pair(4, 6));
        field_3947.put(Item.DIAMOND_BOOTS.id, new Pair(7, 8));
        field_3947.put(Item.IRON_HELMET.id, new Pair(4, 6));
        field_3947.put(Item.DIAMOND_HELMET.id, new Pair(7, 8));
        field_3947.put(Item.IRON_CHESTPLATE.id, new Pair(10, 14));
        field_3947.put(Item.DIAMOND_CHESTPLATE.id, new Pair(16, 19));
        field_3947.put(Item.IRON_LEGGINGS.id, new Pair(8, 10));
        field_3947.put(Item.DIAMOND_LEGGINGS.id, new Pair(11, 14));
        field_3947.put(Item.CHAIN_BOOTS.id, new Pair(5, 7));
        field_3947.put(Item.CHAIN_HELMET.id, new Pair(5, 7));
        field_3947.put(Item.CHAIN_CHESTPLATE.id, new Pair(11, 15));
        field_3947.put(Item.CHAIN_LEGGINGS.id, new Pair(9, 11));
        field_3947.put(Item.BREAD.id, new Pair(-4, -2));
        field_3947.put(Item.MELON.id, new Pair(-8, -4));
        field_3947.put(Item.APPLE.id, new Pair(-8, -4));
        field_3947.put(Item.COOKIE.id, new Pair(-10, -7));
        field_3947.put(Block.GLASS_BLOCK.id, new Pair(-5, -3));
        field_3947.put(Block.BOOKSHELF.id, new Pair(3, 4));
        field_3947.put(Item.LEATHER_CHESTPLATE.id, new Pair(4, 5));
        field_3947.put(Item.LEATHER_BOOTS.id, new Pair(2, 4));
        field_3947.put(Item.LEATHER_HELMET.id, new Pair(2, 4));
        field_3947.put(Item.LEATHER_LEGGINGS.id, new Pair(2, 4));
        field_3947.put(Item.SADDLE.id, new Pair(6, 8));
        field_3947.put(Item.XP_BOTTLE.id, new Pair(-4, -1));
        field_3947.put(Item.REDSTONE.id, new Pair(-4, -1));
        field_3947.put(Item.COMPASS.id, new Pair(10, 12));
        field_3947.put(Item.CLOCK.id, new Pair(10, 12));
        field_3947.put(Block.GLOWSTONE.id, new Pair(-3, -1));
        field_3947.put(Item.COOKED_PORKCHOP.id, new Pair(-7, -5));
        field_3947.put(Item.STEAK.id, new Pair(-7, -5));
        field_3947.put(Item.CHICKEN_COOKED.id, new Pair(-8, -6));
        field_3947.put(Item.EYE_OF_ENDER.id, new Pair(7, 11));
        field_3947.put(Item.ARROW.id, new Pair(-12, -8));
    }
}

