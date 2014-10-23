package net.minecraft.entity.living.mob.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowGolemGoal;
import net.minecraft.entity.ai.goal.FormCaravanGoal;
import net.minecraft.entity.ai.goal.GoToEntityGoal;
import net.minecraft.entity.ai.goal.LongDoorInteractGoal;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RestrictOpenDoorGoal;
import net.minecraft.entity.ai.goal.StayIndoorsGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TradeWithVillagerGoal;
import net.minecraft.entity.ai.goal.VillagerFarmGoal;
import net.minecraft.entity.ai.goal.VillagerMatingGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;

public class VillagerEntity extends PassiveEntity implements Npc, Trader {
    private int profession;
    private boolean mating;
    private boolean inCaravan;
    Village village;
    private PlayerEntity customer;
    private TradeOffers traderOffers;
    private int levelUpCountdown;
    private boolean levelUp;
    private boolean willing;
    private int riches;
    private String lastSuccessfulTradeCustomer;
    private int career;
    private int careerLevel;
    private boolean convertedZombie;
    private boolean hasAgeDependentGoals;
    private SimpleInventory inventory = new SimpleInventory("Items", false, 8);
    private static final VillagerEntity__TradeSource[][][][] TRADE_SOURCES = new VillagerEntity__TradeSource[][][][]{
        {
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.WHEAT, new VillagerEntity__RandomAmount(18, 22)),
                                new VillagerEntity__EmeraldForItems(Items.POTATO, new VillagerEntity__RandomAmount(15, 19)),
                                new VillagerEntity__EmeraldForItems(Items.CARROT, new VillagerEntity__RandomAmount(15, 19)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.BREAD, new VillagerEntity__RandomAmount(-4, -2))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Item.byBlock(Blocks.PUMPKIN), new VillagerEntity__RandomAmount(8, 13)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.PUMPKIN_PIE, new VillagerEntity__RandomAmount(-3, -2))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Item.byBlock(Blocks.MELON_BLOCK), new VillagerEntity__RandomAmount(7, 12)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.APPLE, new VillagerEntity__RandomAmount(-5, -7))
                        },
                        {
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.COOKIE, new VillagerEntity__RandomAmount(-6, -10)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.CAKE, new VillagerEntity__RandomAmount(1, 1))
                        }
                },
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.STRING, new VillagerEntity__RandomAmount(15, 20)),
                                new VillagerEntity__EmeraldForItems(Items.COAL, new VillagerEntity__RandomAmount(16, 24)),
                                new VillagerEntity__ItemsForItemsAndEmeralds(
                                    Items.FISH, new VillagerEntity__RandomAmount(6, 6), Items.COOKED_FISH, new VillagerEntity__RandomAmount(6, 6)
                                )
                        },
                        {new VillagerEntity__ItemsForEmeralds(Items.FISHING_ROD, new VillagerEntity__RandomAmount(7, 8))}
                },
                {
                        {
                                new VillagerEntity__EmeraldForItems(Item.byBlock(Blocks.WOOL), new VillagerEntity__RandomAmount(16, 22)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.SHEARS, new VillagerEntity__RandomAmount(3, 4))
                        },
                        {
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 0), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 1), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 2), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 3), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 4), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 5), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 6), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 7), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 8), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 9), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 10), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 11), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 12), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 13), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 14), new VillagerEntity__RandomAmount(1, 2)
                                ),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 15), new VillagerEntity__RandomAmount(1, 2)
                                )
                        }
                },
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.STRING, new VillagerEntity__RandomAmount(15, 20)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.ARROW, new VillagerEntity__RandomAmount(-12, -8))
                        },
                        {
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.BOW, new VillagerEntity__RandomAmount(2, 3)),
                                new VillagerEntity__ItemsForItemsAndEmeralds(
                                    Item.byBlock(Blocks.GRAVEL), new VillagerEntity__RandomAmount(10, 10), Items.FLINT, new VillagerEntity__RandomAmount(6, 10)
                                )
                        }
                }
        },
        {
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.PAPER, new VillagerEntity__RandomAmount(24, 36)),
                                new VillagerEntity__EnchantedItemForEmeralds()
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.BOOK, new VillagerEntity__RandomAmount(8, 10)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.COMPASS, new VillagerEntity__RandomAmount(10, 12)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Item.byBlock(Blocks.BOOKSHELF), new VillagerEntity__RandomAmount(3, 4))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.WRITTEN_BOOK, new VillagerEntity__RandomAmount(2, 2)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.CLOCK, new VillagerEntity__RandomAmount(10, 12)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Item.byBlock(Blocks.GLASS), new VillagerEntity__RandomAmount(-5, -3))
                        },
                        {new VillagerEntity__EnchantedItemForEmeralds()},
                        {new VillagerEntity__EnchantedItemForEmeralds()},
                        {new VillagerEntity__EmeraldsForVillagerTypeItem(Items.NAME_TAG, new VillagerEntity__RandomAmount(20, 22))}
                }
        },
        {
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.ROTTEN_FLESH, new VillagerEntity__RandomAmount(36, 40)),
                                new VillagerEntity__EmeraldForItems(Items.GOLD_INGOT, new VillagerEntity__RandomAmount(8, 10))
                        },
                        {
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.REDSTONE, new VillagerEntity__RandomAmount(-4, -1)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(
                                    new ItemStack(Items.DYE, 1, DyeColor.BLUE.getMetadata()), new VillagerEntity__RandomAmount(-2, -1)
                                )
                        },
                        {
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.ENDER_EYE, new VillagerEntity__RandomAmount(7, 11)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Item.byBlock(Blocks.GLOWSTONE), new VillagerEntity__RandomAmount(-3, -1))
                        },
                        {new VillagerEntity__EmeraldsForVillagerTypeItem(Items.EXPERIENCE_BOTTLE, new VillagerEntity__RandomAmount(3, 11))}
                }
        },
        {
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.COAL, new VillagerEntity__RandomAmount(16, 24)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.IRON_HELMET, new VillagerEntity__RandomAmount(4, 6))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.IRON_INGOT, new VillagerEntity__RandomAmount(7, 9)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.IRON_CHESTPLATE, new VillagerEntity__RandomAmount(10, 14))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.DIAMOND, new VillagerEntity__RandomAmount(3, 4)),
                                new VillagerEntity__ItemsForEmeralds(Items.DIAMOND_CHESTPLATE, new VillagerEntity__RandomAmount(16, 19))
                        },
                        {
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.CHAINMAIL_BOOTS, new VillagerEntity__RandomAmount(5, 7)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.CHAINMAIL_LEGGINGS, new VillagerEntity__RandomAmount(9, 11)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.CHAINMAIL_HELMET, new VillagerEntity__RandomAmount(5, 7)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.CHAINMAIL_CHESTPLATE, new VillagerEntity__RandomAmount(11, 15))
                        }
                },
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.COAL, new VillagerEntity__RandomAmount(16, 24)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.IRON_AXE, new VillagerEntity__RandomAmount(6, 8))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.IRON_INGOT, new VillagerEntity__RandomAmount(7, 9)),
                                new VillagerEntity__ItemsForEmeralds(Items.IRON_SWORD, new VillagerEntity__RandomAmount(9, 10))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.DIAMOND, new VillagerEntity__RandomAmount(3, 4)),
                                new VillagerEntity__ItemsForEmeralds(Items.DIAMOND_SWORD, new VillagerEntity__RandomAmount(12, 15)),
                                new VillagerEntity__ItemsForEmeralds(Items.DIAMOND_AXE, new VillagerEntity__RandomAmount(9, 12))
                        }
                },
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.COAL, new VillagerEntity__RandomAmount(16, 24)),
                                new VillagerEntity__ItemsForEmeralds(Items.IRON_SHOVEL, new VillagerEntity__RandomAmount(5, 7))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.IRON_INGOT, new VillagerEntity__RandomAmount(7, 9)),
                                new VillagerEntity__ItemsForEmeralds(Items.IRON_PICKAXE, new VillagerEntity__RandomAmount(9, 11))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.DIAMOND, new VillagerEntity__RandomAmount(3, 4)),
                                new VillagerEntity__ItemsForEmeralds(Items.DIAMOND_PICKAXE, new VillagerEntity__RandomAmount(12, 15))
                        }
                }
        },
        {
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.PORKCHOP, new VillagerEntity__RandomAmount(14, 18)),
                                new VillagerEntity__EmeraldForItems(Items.CHICKEN, new VillagerEntity__RandomAmount(14, 18))
                        },
                        {
                                new VillagerEntity__EmeraldForItems(Items.COAL, new VillagerEntity__RandomAmount(16, 24)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.COOKED_PORKCHOP, new VillagerEntity__RandomAmount(-7, -5)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.COOKED_CHICKEN, new VillagerEntity__RandomAmount(-8, -6))
                        }
                },
                {
                        {
                                new VillagerEntity__EmeraldForItems(Items.LEATHER, new VillagerEntity__RandomAmount(9, 12)),
                                new VillagerEntity__EmeraldsForVillagerTypeItem(Items.LEATHER_LEGGINGS, new VillagerEntity__RandomAmount(2, 4))
                        },
                        {new VillagerEntity__ItemsForEmeralds(Items.LEATHER_CHESTPLATE, new VillagerEntity__RandomAmount(7, 12))},
                        {new VillagerEntity__EmeraldsForVillagerTypeItem(Items.SADDLE, new VillagerEntity__RandomAmount(8, 10))}
                }
        }
    };

    public VillagerEntity(World var1) {
        this(var1, 0);
    }

    public VillagerEntity(World var1, int var2) {
        super(var1);
        this.setProfession(var2);
        this.setSize(0.6F, 1.8F);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new FleeEntityGoal(this, ZombieEntity.class, 8.0F, 0.6, 0.6));
        this.goalSelector.addGoal(1, new StopFollowingCustomerGoal(this));
        this.goalSelector.addGoal(1, new LookAtCustomerGoal(this));
        this.goalSelector.addGoal(2, new StayIndoorsGoal(this));
        this.goalSelector.addGoal(3, new RestrictOpenDoorGoal(this));
        this.goalSelector.addGoal(4, new LongDoorInteractGoal(this, true));
        this.goalSelector.addGoal(5, new WanderThroughVillageGoal(this, 0.6));
        this.goalSelector.addGoal(6, new VillagerMatingGoal(this));
        this.goalSelector.addGoal(7, new FollowGolemGoal(this));
        this.goalSelector.addGoal(9, new GoToEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(9, new TradeWithVillagerGoal(this));
        this.goalSelector.addGoal(9, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.setCanPickupLoot(true);
    }

    private void registerAgeDependentGoals() {
        if (!this.hasAgeDependentGoals) {
            this.hasAgeDependentGoals = true;
            if (this.isBaby()) {
                this.goalSelector.addGoal(8, new FormCaravanGoal(this, 0.32));
            } else if (this.getProfession() == 0) {
                this.goalSelector.addGoal(6, new VillagerFarmGoal(this, 0.6));
            }
        }
    }

    @Override
    protected void onGrowUp() {
        if (this.getProfession() == 0) {
            this.goalSelector.addGoal(8, new VillagerFarmGoal(this, 0.6));
        }

        super.onGrowUp();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
    }

    @Override
    protected void mobAiTick() {
        if (--this.profession <= 0) {
            BlockPos var1 = new BlockPos(this);
            this.world.getVillages().markForUpdate(var1);
            this.profession = 70 + this.random.nextInt(50);
            this.village = this.world.getVillages().getNearestVillage(var1, 32);
            if (this.village == null) {
                this.resetVillageRadius();
            } else {
                BlockPos var2 = this.village.getCenter();
                this.setVillagePosAndRadius(var2, (int)(this.village.getRadius() * 1.0F));
                if (this.convertedZombie) {
                    this.convertedZombie = false;
                    this.village.updateAllReputations(5);
                }
            }
        }

        if (!this.hasCustomer() && this.levelUpCountdown > 0) {
            this.levelUpCountdown--;
            if (this.levelUpCountdown <= 0) {
                if (this.levelUp) {
                    for (TradeOffer var4 : this.traderOffers) {
                        if (var4.isDisabled()) {
                            var4.increaseMaxUses(this.random.nextInt(6) + this.random.nextInt(6) + 2);
                        }
                    }

                    this.levelUp();
                    this.levelUp = false;
                    if (this.village != null && this.lastSuccessfulTradeCustomer != null) {
                        this.world.doEntityEvent(this, (byte)14);
                        this.village.updateReputation(this.lastSuccessfulTradeCustomer, 1);
                    }
                }

                this.addStatusEffect(new StatusEffectInstance(StatusEffect.REGENERATION.id, 200, 0));
            }
        }

        super.mobAiTick();
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        boolean var3 = var2 != null && var2.getItem() == Items.SPAWN_EGG;
        if (!var3 && this.isAlive() && !this.hasCustomer() && !this.isBaby()) {
            if (!this.world.isClient && (this.traderOffers == null || this.traderOffers.size() > 0)) {
                this.setCustomer(var1);
                var1.openTraderMenu(this);
            }

            var1.incrementStat(Stats.TALKED_TO_VILLAGER);
            return true;
        } else {
            return super.interactMob(var1);
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, 0);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("Profession", this.getProfession());
        var1.putInt("Riches", this.riches);
        var1.putInt("Career", this.career);
        var1.putInt("CareerLevel", this.careerLevel);
        var1.putBoolean("Willing", this.willing);
        if (this.traderOffers != null) {
            var1.put("Offers", this.traderOffers.toNbt());
        }

        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventory.getSize(); var3++) {
            ItemStack var4 = this.inventory.getItem(var3);
            if (var4 != null) {
                var2.addElement(var4.writeNbt(new NbtCompound()));
            }
        }

        var1.put("Inventory", var2);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setProfession(var1.getInt("Profession"));
        this.riches = var1.getInt("Riches");
        this.career = var1.getInt("Career");
        this.careerLevel = var1.getInt("CareerLevel");
        this.willing = var1.getBoolean("Willing");
        if (var1.contains("Offers", 10)) {
            NbtCompound var2 = var1.getCompound("Offers");
            this.traderOffers = new TradeOffers(var2);
        }

        NbtList var5 = var1.getList("Inventory", 10);

        for (int var3 = 0; var3 < var5.size(); var3++) {
            ItemStack var4 = ItemStack.fromNbt(var5.getCompound(var3));
            if (var4 != null) {
                this.inventory.addItem(var4);
            }
        }

        this.setCanPickupLoot(true);
        this.registerAgeDependentGoals();
    }

    @Override
    protected boolean canDespawn() {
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
        this.syncedData.update(16, var1);
    }

    public int getProfession() {
        return Math.max(this.syncedData.getInt(16) % 5, 0);
    }

    public boolean getMating() {
        return this.mating;
    }

    public void setMating(boolean var1) {
        this.mating = var1;
    }

    public void setInCaravan(boolean var1) {
        this.inCaravan = var1;
    }

    public boolean getInCaravan() {
        return this.inCaravan;
    }

    @Override
    public void setAttacker(LivingEntity var1) {
        super.setAttacker(var1);
        if (this.village != null && var1 != null) {
            this.village.addOrUpdateAttacker(var1);
            if (var1 instanceof PlayerEntity) {
                byte var2 = -1;
                if (this.isBaby()) {
                    var2 = -3;
                }

                this.village.updateReputation(var1.getName(), var2);
                if (this.isAlive()) {
                    this.world.doEntityEvent(this, (byte)13);
                }
            }
        }
    }

    @Override
    public void die(DamageSource var1) {
        if (this.village != null) {
            Entity var2 = var1.getAttacker();
            if (var2 != null) {
                if (var2 instanceof PlayerEntity) {
                    this.village.updateReputation(var2.getName(), -2);
                } else if (var2 instanceof Monster) {
                    this.village.stopMating();
                }
            } else {
                PlayerEntity var3 = this.world.getNearestPlayer(this, 16.0);
                if (var3 != null) {
                    this.village.stopMating();
                }
            }
        }

        super.die(var1);
    }

    @Override
    public void setCustomer(PlayerEntity var1) {
        this.customer = var1;
    }

    @Override
    public PlayerEntity getCustomer() {
        return this.customer;
    }

    public boolean hasCustomer() {
        return this.customer != null;
    }

    public boolean consumeAvailableFood(boolean var1) {
        if (!this.willing && var1 && this.hasExcessFood()) {
            boolean var2 = false;

            for (int var3 = 0; var3 < this.inventory.getSize(); var3++) {
                ItemStack var4 = this.inventory.getItem(var3);
                if (var4 != null) {
                    if (var4.getItem() == Items.BREAD && var4.size >= 3) {
                        var2 = true;
                        this.inventory.removeItem(var3, 3);
                    } else if ((var4.getItem() == Items.POTATO || var4.getItem() == Items.CARROT) && var4.size >= 12) {
                        var2 = true;
                        this.inventory.removeItem(var3, 12);
                    }
                }

                if (var2) {
                    this.world.doEntityEvent(this, (byte)18);
                    this.willing = true;
                    break;
                }
            }
        }

        return this.willing;
    }

    public void setWilling(boolean var1) {
        this.willing = var1;
    }

    @Override
    public void trade(TradeOffer var1) {
        var1.use();
        this.ambientSoundDelay = -this.getAmbientSoundInterval();
        this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
        int var2 = 3 + this.random.nextInt(4);
        if (var1.getUses() == 1 || this.random.nextInt(5) == 0) {
            this.levelUpCountdown = 40;
            this.levelUp = true;
            this.willing = true;
            if (this.customer != null) {
                this.lastSuccessfulTradeCustomer = this.customer.getName();
            } else {
                this.lastSuccessfulTradeCustomer = null;
            }

            var2 += 5;
        }

        if (var1.getPrimaryPayment().getItem() == Items.EMERALD) {
            this.riches = this.riches + var1.getPrimaryPayment().size;
        }

        if (var1.rewardXp()) {
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, var2));
        }
    }

    @Override
    public void updateOffer(ItemStack var1) {
        if (!this.world.isClient && this.ambientSoundDelay > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundDelay = -this.getAmbientSoundInterval();
            if (var1 != null) {
                this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
            } else {
                this.playSound("mob.villager.no", this.getSoundVolume(), this.getSoundPitch());
            }
        }
    }

    @Override
    public TradeOffers getOffers(PlayerEntity var1) {
        if (this.traderOffers == null) {
            this.levelUp();
        }

        return this.traderOffers;
    }

    private void levelUp() {
        VillagerEntity__TradeSource[][][] var1 = TRADE_SOURCES[this.getProfession()];
        if (this.career != 0 && this.careerLevel != 0) {
            this.careerLevel++;
        } else {
            this.career = this.random.nextInt(var1.length) + 1;
            this.careerLevel = 1;
        }

        if (this.traderOffers == null) {
            this.traderOffers = new TradeOffers();
        }

        int var2 = this.career - 1;
        int var3 = this.careerLevel - 1;
        VillagerEntity__TradeSource[][] var4 = var1[var2];
        if (var3 < var4.length) {
            VillagerEntity__TradeSource[] var5 = var4[var3];

            for (VillagerEntity__TradeSource var9 : var5) {
                var9.provide(this.traderOffers, this.random);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setOffers(TradeOffers var1) {
    }

    @Override
    public Text getDisplayName() {
        String var1 = this.getCustomName();
        if (var1 != null && var1.length() > 0) {
            LiteralText var4 = new LiteralText(var1);
            var4.getStyle().setHoverEvent(this.getHoverEvent());
            var4.getStyle().setInsertion(this.getUuid().toString());
            return var4;
        }

        if (this.traderOffers == null) {
            this.levelUp();
        }

        String var2 = null;
        switch (this.getProfession()) {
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
            return super.getDisplayName();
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
    public void doEvent(byte var1) {
        if (var1 == 12) {
            this.addParticles(ParticleType.HEART);
        } else if (var1 == 13) {
            this.addParticles(ParticleType.VILLAGER_ANGRY);
        } else if (var1 == 14) {
            this.addParticles(ParticleType.VILLAGER_HAPPY);
        } else {
            super.doEvent(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private void addParticles(ParticleType var1) {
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
        this.registerAgeDependentGoals();
        return var2;
    }

    public void setConvertedZombie() {
        this.convertedZombie = true;
    }

    public VillagerEntity makeChild(PassiveEntity var1) {
        VillagerEntity var2 = new VillagerEntity(this.world);
        var2.initialize(this.world.getLocalDifficulty(new BlockPos(var2)), null);
        return var2;
    }

    @Override
    public boolean isTameable() {
        return false;
    }

    @Override
    public void struckByLightning(LightningBoltEntity var1) {
        if (!this.world.isClient && !this.removed) {
            WitchEntity var2 = new WitchEntity(this.world);
            var2.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            var2.initialize(this.world.getLocalDifficulty(new BlockPos(var2)), null);
            var2.setNoAi(this.isNoAi());
            if (this.hasCustomName()) {
                var2.setCustomName(this.getCustomName());
                var2.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.addEntity(var2);
            this.remove();
        }
    }

    public SimpleInventory getVillagerInventory() {
        return this.inventory;
    }

    @Override
    protected void updateInventory(ItemEntity var1) {
        ItemStack var2 = var1.getItem();
        Item var3 = var2.getItem();
        if (this.isFood(var3)) {
            ItemStack var4 = this.inventory.addItem(var2);
            if (var4 == null) {
                var1.remove();
            } else {
                var2.size = var4.size;
            }
        }
    }

    private boolean isFood(Item var1) {
        return var1 == Items.BREAD || var1 == Items.POTATO || var1 == Items.CARROT || var1 == Items.WHEAT || var1 == Items.WHEAT_SEEDS;
    }

    public boolean hasExcessFood() {
        return this.hasFoodPoints(1);
    }

    public boolean wantsMoreFood() {
        return this.hasFoodPoints(2);
    }

    public boolean hasRoomForHarvest() {
        boolean var1 = this.getProfession() == 0;
        return var1 ? !this.hasFoodPoints(5) : !this.hasFoodPoints(1);
    }

    private boolean hasFoodPoints(int var1) {
        boolean var2 = this.getProfession() == 0;

        for (int var3 = 0; var3 < this.inventory.getSize(); var3++) {
            ItemStack var4 = this.inventory.getItem(var3);
            if (var4 != null) {
                if (var4.getItem() == Items.BREAD && var4.size >= 3 * var1
                    || var4.getItem() == Items.POTATO && var4.size >= 12 * var1
                    || var4.getItem() == Items.CARROT && var4.size >= 12 * var1) {
                    return true;
                }

                if (var2 && var4.getItem() == Items.WHEAT && var4.size >= 9 * var1) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean hasPlantableItems() {
        for (int var1 = 0; var1 < this.inventory.getSize(); var1++) {
            ItemStack var2 = this.inventory.getItem(var1);
            if (var2 != null && (var2.getItem() == Items.WHEAT_SEEDS || var2.getItem() == Items.POTATO || var2.getItem() == Items.CARROT)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean replaceItem(int var1, ItemStack var2) {
        if (super.replaceItem(var1, var2)) {
            return true;
        } else {
            int var3 = var1 - 300;
            if (var3 >= 0 && var3 < this.inventory.getSize()) {
                this.inventory.setItem(var3, var2);
                return true;
            } else {
                return false;
            }
        }
    }
}

