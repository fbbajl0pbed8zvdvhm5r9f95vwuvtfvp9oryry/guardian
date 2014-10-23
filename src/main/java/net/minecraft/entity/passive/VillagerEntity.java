package net.minecraft.entity.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2663;
import net.minecraft.class_2664;
import net.minecraft.class_2665;
import net.minecraft.class_2666;
import net.minecraft.class_2667;
import net.minecraft.class_2668;
import net.minecraft.class_2669;
import net.minecraft.block.Blocks;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tradable;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowGolemGoal;
import net.minecraft.entity.ai.goal.FormCaravanGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.HarvestCropsGoal;
import net.minecraft.entity.ai.goal.LongDoorInteractGoal;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RestrictOpenDoorGoal;
import net.minecraft.entity.ai.goal.StayIndoorsGoal;
import net.minecraft.entity.ai.goal.StopAndLookAtEntityGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.VillagerInteractGoal;
import net.minecraft.entity.ai.goal.VillagerMatingGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;
import net.minecraft.village.Village;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class VillagerEntity extends PassiveEntity implements Tradable, Trader {
    private int field_3951;
    private boolean field_3952;
    private boolean field_3953;
    Village field_3950;
    private PlayerEntity customer;
    private TraderOfferList offers;
    private int field_3956;
    private boolean field_3948;
    private boolean willingToMate;
    private int riches;
    private String field_5395;
    private int career;
    private int careerLevel;
    private boolean field_5396;
    private boolean field_12106;
    private SimpleInventory villagerInventory = new SimpleInventory("Items", false, 8);
    private static final class_2668[][][][] field_12108 = new class_2668[][][][]{
        {
                {
                        {
                                new class_2663(Items.WHEAT, new class_2669(18, 22)),
                                new class_2663(Items.POTATO, new class_2669(15, 19)),
                                new class_2663(Items.CARROT, new class_2669(15, 19)),
                                new class_2667(Items.BREAD, new class_2669(-4, -2))
                        },
                        {new class_2663(Item.fromBlock(Blocks.PUMPKIN), new class_2669(8, 13)), new class_2667(Items.PUMPKIN_PIE, new class_2669(-3, -2))},
                        {new class_2663(Item.fromBlock(Blocks.MELON_BLOCK), new class_2669(7, 12)), new class_2667(Items.APPLE, new class_2669(-5, -7))},
                        {new class_2667(Items.COOKIE, new class_2669(-6, -10)), new class_2667(Items.CAKE, new class_2669(1, 1))}
                },
                {
                        {
                                new class_2663(Items.STRING, new class_2669(15, 20)),
                                new class_2663(Items.COAL, new class_2669(16, 24)),
                                new class_2666(Items.RAW_FISH, new class_2669(6, 6), Items.COOKED_FISH, new class_2669(6, 6))
                        },
                        {new class_2665(Items.FISHING_ROD, new class_2669(7, 8))}
                },
                {
                        {new class_2663(Item.fromBlock(Blocks.WOOL), new class_2669(16, 22)), new class_2667(Items.SHEARS, new class_2669(3, 4))},
                        {
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 0), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 1), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 2), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 3), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 4), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 5), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 6), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 7), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 8), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 9), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 10), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 11), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 12), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 13), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 14), new class_2669(1, 2)),
                                new class_2667(new ItemStack(Item.fromBlock(Blocks.WOOL), 1, 15), new class_2669(1, 2))
                        }
                },
                {
                        {new class_2663(Items.STRING, new class_2669(15, 20)), new class_2667(Items.ARROW, new class_2669(-12, -8))},
                        {
                                new class_2667(Items.BOW, new class_2669(2, 3)),
                                new class_2666(Item.fromBlock(Blocks.GRAVEL), new class_2669(10, 10), Items.FLINT, new class_2669(6, 10))
                        }
                }
        },
        {
                {
                        {new class_2663(Items.PAPER, new class_2669(24, 36)), new class_2664()},
                        {
                                new class_2663(Items.BOOK, new class_2669(8, 10)),
                                new class_2667(Items.COMPASS, new class_2669(10, 12)),
                                new class_2667(Item.fromBlock(Blocks.BOOKSHELF), new class_2669(3, 4))
                        },
                        {
                                new class_2663(Items.WRITTEN_BOOK, new class_2669(2, 2)),
                                new class_2667(Items.CLOCK, new class_2669(10, 12)),
                                new class_2667(Item.fromBlock(Blocks.GLASS), new class_2669(-5, -3))
                        },
                        {new class_2664()},
                        {new class_2664()},
                        {new class_2667(Items.NAME_TAG, new class_2669(20, 22))}
                }
        },
        {
                {
                        {new class_2663(Items.ROTTEN_FLESH, new class_2669(36, 40)), new class_2663(Items.GOLD_INGOT, new class_2669(8, 10))},
                        {
                                new class_2667(Items.REDSTONE, new class_2669(-4, -1)),
                                new class_2667(new ItemStack(Items.DYE, 1, DyeColor.BLUE.getSwappedId()), new class_2669(-2, -1))
                        },
                        {new class_2667(Items.EYE_OF_ENDER, new class_2669(7, 11)), new class_2667(Item.fromBlock(Blocks.GLOWSTONE), new class_2669(-3, -1))},
                        {new class_2667(Items.EXPERIENCE_BOTTLE, new class_2669(3, 11))}
                }
        },
        {
                {
                        {new class_2663(Items.COAL, new class_2669(16, 24)), new class_2667(Items.IRON_HELMET, new class_2669(4, 6))},
                        {new class_2663(Items.IRON_INGOT, new class_2669(7, 9)), new class_2667(Items.IRON_CHESTPLATE, new class_2669(10, 14))},
                        {new class_2663(Items.DIAMOND, new class_2669(3, 4)), new class_2665(Items.DIAMOND_CHESTPLATE, new class_2669(16, 19))},
                        {
                                new class_2667(Items.CHAINMAIL_BOOTS, new class_2669(5, 7)),
                                new class_2667(Items.CHAINMAIL_LEGGINGS, new class_2669(9, 11)),
                                new class_2667(Items.CHAINMAIL_HELMET, new class_2669(5, 7)),
                                new class_2667(Items.CHAINMAIL_CHESTPLATE, new class_2669(11, 15))
                        }
                },
                {
                        {new class_2663(Items.COAL, new class_2669(16, 24)), new class_2667(Items.IRON_AXE, new class_2669(6, 8))},
                        {new class_2663(Items.IRON_INGOT, new class_2669(7, 9)), new class_2665(Items.IRON_SWORD, new class_2669(9, 10))},
                        {
                                new class_2663(Items.DIAMOND, new class_2669(3, 4)),
                                new class_2665(Items.DIAMOND_SWORD, new class_2669(12, 15)),
                                new class_2665(Items.DIAMOND_AXE, new class_2669(9, 12))
                        }
                },
                {
                        {new class_2663(Items.COAL, new class_2669(16, 24)), new class_2665(Items.IRON_SHOVEL, new class_2669(5, 7))},
                        {new class_2663(Items.IRON_INGOT, new class_2669(7, 9)), new class_2665(Items.IRON_PICKAXE, new class_2669(9, 11))},
                        {new class_2663(Items.DIAMOND, new class_2669(3, 4)), new class_2665(Items.DIAMOND_PICKAXE, new class_2669(12, 15))}
                }
        },
        {
                {
                        {new class_2663(Items.RAW_PORKCHOP, new class_2669(14, 18)), new class_2663(Items.CHICKEN, new class_2669(14, 18))},
                        {
                                new class_2663(Items.COAL, new class_2669(16, 24)),
                                new class_2667(Items.COOKED_PORKCHOP, new class_2669(-7, -5)),
                                new class_2667(Items.COOKED_CHICKEN, new class_2669(-8, -6))
                        }
                },
                {
                        {new class_2663(Items.LEATHER, new class_2669(9, 12)), new class_2667(Items.LEATHER_LEGGINGS, new class_2669(2, 4))},
                        {new class_2665(Items.LEATHER_CHESTPLATE, new class_2669(7, 12))},
                        {new class_2667(Items.SADDLE, new class_2669(8, 10))}
                }
        }
    };

    public VillagerEntity(World var1) {
        this(var1, 0);
    }

    public VillagerEntity(World var1, int var2) {
        super(var1);
        this.setProfession(var2);
        this.setBounds(0.6F, 1.8F);
        ((MobNavigation)this.getNavigation()).setCanPathThroughDoors(true);
        ((MobNavigation)this.getNavigation()).method_11027(true);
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
        this.goals.add(9, new StopAndLookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goals.add(9, new VillagerInteractGoal(this));
        this.goals.add(9, new WanderAroundGoal(this, 0.6));
        this.goals.add(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.setCanPickUpLoot(true);
    }

    private void method_11225() {
        if (!this.field_12106) {
            this.field_12106 = true;
            if (this.isBaby()) {
                this.goals.add(8, new FormCaravanGoal(this, 0.32));
            } else if (this.profession() == 0) {
                this.goals.add(6, new HarvestCropsGoal(this, 0.6));
            }
        }
    }

    @Override
    protected void method_10926() {
        if (this.profession() == 0) {
            this.goals.add(8, new HarvestCropsGoal(this, 0.6));
        }

        super.method_10926();
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.5);
    }

    @Override
    protected void creatureTick() {
        if (--this.field_3951 <= 0) {
            BlockPos var1 = new BlockPos(this);
            this.world.getVillageState().method_11061(var1);
            this.field_3951 = 70 + this.random.nextInt(50);
            this.field_3950 = this.world.getVillageState().method_11062(var1, 32);
            if (this.field_3950 == null) {
                this.method_6173();
            } else {
                BlockPos var2 = this.field_3950.getMinPos();
                this.setPositionTarget(var2, (int)(this.field_3950.getRadius() * 1.0F));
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
                    for (TradeOffer var4 : this.offers) {
                        if (var4.isDisabled()) {
                            var4.increaseSpecialPrice(this.random.nextInt(6) + this.random.nextInt(6) + 2);
                        }
                    }

                    this.getOffers();
                    this.field_3948 = false;
                    if (this.field_3950 != null && this.field_5395 != null) {
                        this.world.sendEntityStatus(this, (byte)14);
                        this.field_3950.method_4505(this.field_5395, 1);
                    }
                }

                this.addStatusEffect(new StatusEffectInstance(StatusEffect.REGENERATION.id, 200, 0));
            }
        }

        super.creatureTick();
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        boolean var3 = var2 != null && var2.getItem() == Items.SPAWN_EGG;
        if (!var3 && this.isAlive() && !this.hasCustomer() && !this.isBaby()) {
            if (!this.world.isClient && (this.offers == null || this.offers.size() > 0)) {
                this.setCurrentCustomer(var1);
                var1.openTradingScreen(this);
            }

            var1.incrementStat(Stats.TIMES_TALKED_TO_VILLAGER);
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
        var1.putInt("Career", this.career);
        var1.putInt("CareerLevel", this.careerLevel);
        var1.putBoolean("Willing", this.willingToMate);
        if (this.offers != null) {
            var1.put("Offers", this.offers.toNbt());
        }

        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.villagerInventory.getInvSize(); var3++) {
            ItemStack var4 = this.villagerInventory.getInvStack(var3);
            if (var4 != null) {
                var2.add(var4.toNbt(new NbtCompound()));
            }
        }

        var1.put("Inventory", var2);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setProfession(var1.getInt("Profession"));
        this.riches = var1.getInt("Riches");
        this.career = var1.getInt("Career");
        this.careerLevel = var1.getInt("CareerLevel");
        this.willingToMate = var1.getBoolean("Willing");
        if (var1.contains("Offers", 10)) {
            NbtCompound var2 = var1.getCompound("Offers");
            this.offers = new TraderOfferList(var2);
        }

        NbtList var5 = var1.getList("Inventory", 10);

        for (int var3 = 0; var3 < var5.size(); var3++) {
            ItemStack var4 = ItemStack.fromNbt(var5.getCompound(var3));
            if (var4 != null) {
                this.villagerInventory.fillInventoryWith(var4);
            }
        }

        this.setCanPickUpLoot(true);
        this.method_11225();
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
        return Math.max(this.dataTracker.getInt(16) % 5, 0);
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

                this.field_3950.method_4505(var1.getTranslationKey(), var2);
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
                    this.field_3950.method_4505(var2.getTranslationKey(), -2);
                } else if (var2 instanceof Monster) {
                    this.field_3950.method_4511();
                }
            } else {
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

    public boolean method_11227(boolean var1) {
        if (!this.willingToMate && var1 && this.method_11221()) {
            boolean var2 = false;

            for (int var3 = 0; var3 < this.villagerInventory.getInvSize(); var3++) {
                ItemStack var4 = this.villagerInventory.getInvStack(var3);
                if (var4 != null) {
                    if (var4.getItem() == Items.BREAD && var4.count >= 3) {
                        var2 = true;
                        this.villagerInventory.takeInvStack(var3, 3);
                    } else if ((var4.getItem() == Items.POTATO || var4.getItem() == Items.CARROT) && var4.count >= 12) {
                        var2 = true;
                        this.villagerInventory.takeInvStack(var3, 12);
                    }
                }

                if (var2) {
                    this.world.sendEntityStatus(this, (byte)18);
                    this.willingToMate = true;
                    break;
                }
            }
        }

        return this.willingToMate;
    }

    public void method_11228(boolean var1) {
        this.willingToMate = var1;
    }

    @Override
    public void trade(TradeOffer var1) {
        var1.use();
        this.ambientSoundChance = -this.getMinAmbientSoundDelay();
        this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
        int var2 = 3 + this.random.nextInt(4);
        if (var1.getUses() == 1 || this.random.nextInt(5) == 0) {
            this.field_3956 = 40;
            this.field_3948 = true;
            this.willingToMate = true;
            if (this.customer != null) {
                this.field_5395 = this.customer.getTranslationKey();
            } else {
                this.field_5395 = null;
            }

            var2 += 5;
        }

        if (var1.getFirstStack().getItem() == Items.EMERALD) {
            this.riches = this.riches + var1.getFirstStack().count;
        }

        if (var1.shouldRewardPlayerExperience()) {
            this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, var2));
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
            this.getOffers();
        }

        return this.offers;
    }

    private void getOffers() {
        class_2668[][][] var1 = field_12108[this.profession()];
        if (this.career != 0 && this.careerLevel != 0) {
            this.careerLevel++;
        } else {
            this.career = this.random.nextInt(var1.length) + 1;
            this.careerLevel = 1;
        }

        if (this.offers == null) {
            this.offers = new TraderOfferList();
        }

        int var2 = this.career - 1;
        int var3 = this.careerLevel - 1;
        class_2668[][] var4 = var1[var2];
        if (var3 < var4.length) {
            class_2668[] var5 = var4[var3];

            for (class_2668 var9 : var5) {
                var9.method_11230(this.offers, this.random);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setTraderOfferList(TraderOfferList var1) {
    }

    @Override
    public Text getName() {
        String var1 = this.getCustomName();
        if (var1 != null && var1.length() > 0) {
            LiteralText var4 = new LiteralText(var1);
            var4.getStyle().setHoverEvent(this.getHoverEvent());
            var4.getStyle().setInsertion(this.getUuid().toString());
            return var4;
        }

        if (this.offers == null) {
            this.getOffers();
        }

        String var2 = null;
        switch (this.profession()) {
            case 0:
                if (this.career == 1) {
                    var2 = "farmer";
                } else if (this.career == 2) {
                    var2 = "fisherman";
                } else if (this.career == 3) {
                    var2 = "shepherd";
                } else if (this.career == 4) {
                    var2 = "fletcher";
                }
                break;
            case 1:
                var2 = "librarian";
                break;
            case 2:
                var2 = "cleric";
                break;
            case 3:
                if (this.career == 1) {
                    var2 = "armor";
                } else if (this.career == 2) {
                    var2 = "weapon";
                } else if (this.career == 3) {
                    var2 = "tool";
                }
                break;
            case 4:
                if (this.career == 1) {
                    var2 = "butcher";
                } else if (this.career == 2) {
                    var2 = "leather";
                }
        }

        if (var2 != null) {
            TranslatableText var3 = new TranslatableText("entity.Villager." + var2);
            var3.getStyle().setHoverEvent(this.getHoverEvent());
            var3.getStyle().setInsertion(this.getUuid().toString());
            return var3;
        } else {
            return super.getName();
        }
    }

    @Override
    public float getEyeHeight() {
        float var1 = 1.62F;
        if (this.isBaby()) {
            var1 = (float)(var1 - 0.81);
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 12) {
            this.addParticle(ParticleType.HEART);
        } else if (var1 == 13) {
            this.addParticle(ParticleType.ANGRY_VILLAGER);
        } else if (var1 == 14) {
            this.addParticle(ParticleType.HAPPY_VILLAGER);
        } else {
            super.handleStatus(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private void addParticle(ParticleType var1) {
        for (int var2 = 0; var2 < 5; var2++) {
            double var3 = this.random.nextGaussian() * 0.02;
            double var5 = this.random.nextGaussian() * 0.02;
            double var7 = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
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

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        this.setProfession(this.world.random.nextInt(5));
        this.method_11225();
        return var2;
    }

    public void method_4567() {
        this.field_5396 = true;
    }

    public VillagerEntity breed(PassiveEntity var1) {
        VillagerEntity var2 = new VillagerEntity(this.world);
        var2.initialize(this.world.getLocalDifficulty(new BlockPos(var2)), null);
        return var2;
    }

    @Override
    public boolean isTameable() {
        return false;
    }

    @Override
    public void onLightningStrike(LightningBoltEntity var1) {
        if (!this.world.isClient && !this.removed) {
            WitchEntity var2 = new WitchEntity(this.world);
            var2.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            var2.initialize(this.world.getLocalDifficulty(new BlockPos(var2)), null);
            var2.setAiDisabled(this.hasNoAi());
            if (this.hasCustomName()) {
                var2.setCustomName(this.getCustomName());
                var2.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.spawnEntity(var2);
            this.remove();
        }
    }

    public SimpleInventory method_11220() {
        return this.villagerInventory;
    }

    @Override
    protected void loot(ItemEntity var1) {
        ItemStack var2 = var1.getItemStack();
        Item var3 = var2.getItem();
        if (this.canPickUp(var3)) {
            ItemStack var4 = this.villagerInventory.fillInventoryWith(var2);
            if (var4 == null) {
                var1.remove();
            } else {
                var2.count = var4.count;
            }
        }
    }

    private boolean canPickUp(Item var1) {
        return var1 == Items.BREAD || var1 == Items.POTATO || var1 == Items.CARROT || var1 == Items.WHEAT || var1 == Items.WHEAT_SEEDS;
    }

    public boolean method_11221() {
        return this.method_11229(1);
    }

    public boolean method_11222() {
        return this.method_11229(2);
    }

    public boolean method_11223() {
        boolean var1 = this.profession() == 0;
        return var1 ? !this.method_11229(5) : !this.method_11229(1);
    }

    private boolean method_11229(int var1) {
        boolean var2 = this.profession() == 0;

        for (int var3 = 0; var3 < this.villagerInventory.getInvSize(); var3++) {
            ItemStack var4 = this.villagerInventory.getInvStack(var3);
            if (var4 != null) {
                if (var4.getItem() == Items.BREAD && var4.count >= 3 * var1
                    || var4.getItem() == Items.POTATO && var4.count >= 12 * var1
                    || var4.getItem() == Items.CARROT && var4.count >= 12 * var1) {
                    return true;
                }

                if (var2 && var4.getItem() == Items.WHEAT && var4.count >= 9 * var1) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean hasSeedToPlant() {
        for (int var1 = 0; var1 < this.villagerInventory.getInvSize(); var1++) {
            ItemStack var2 = this.villagerInventory.getInvStack(var1);
            if (var2 != null && (var2.getItem() == Items.WHEAT_SEEDS || var2.getItem() == Items.POTATO || var2.getItem() == Items.CARROT)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean equip(int var1, ItemStack var2) {
        if (super.equip(var1, var2)) {
            return true;
        } else {
            int var3 = var1 - 300;
            if (var3 >= 0 && var3 < this.villagerInventory.getInvSize()) {
                this.villagerInventory.setInvStack(var3, var2);
                return true;
            } else {
                return false;
            }
        }
    }
}

