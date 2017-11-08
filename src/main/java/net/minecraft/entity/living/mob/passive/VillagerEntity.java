package net.minecraft.entity.living.mob.passive;

import java.util.Locale;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entities;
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
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerEntity;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Pair;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class VillagerEntity extends PassiveEntity implements Npc, Trader {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DataAttribute<Integer> VILLAGER_DATA = SyncedData.registerSerializer(VillagerEntity.class, DataSerializers.INTEGER);
    private int profession;
    private boolean mating;
    private boolean inCaravan;
    Village village;
    @Nullable
    private PlayerEntity customer;
    @Nullable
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
    private final SimpleInventory inventory = new SimpleInventory("Items", false, 8);
    private static final VillagerEntity.TradeSource[][][][] TRADE_SOURCES = new VillagerEntity.TradeSource[][][][]{
        {
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.WHEAT, new VillagerEntity.RandomAmount(18, 22)),
                                new VillagerEntity.EmeraldForItems(Items.POTATO, new VillagerEntity.RandomAmount(15, 19)),
                                new VillagerEntity.EmeraldForItems(Items.CARROT, new VillagerEntity.RandomAmount(15, 19)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.BREAD, new VillagerEntity.RandomAmount(-4, -2))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Item.byBlock(Blocks.PUMPKIN), new VillagerEntity.RandomAmount(8, 13)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.PUMPKIN_PIE, new VillagerEntity.RandomAmount(-3, -2))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Item.byBlock(Blocks.MELON_BLOCK), new VillagerEntity.RandomAmount(7, 12)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.APPLE, new VillagerEntity.RandomAmount(-7, -5))
                        },
                        {
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.COOKIE, new VillagerEntity.RandomAmount(-10, -6)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.CAKE, new VillagerEntity.RandomAmount(1, 1))
                        }
                },
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.STRING, new VillagerEntity.RandomAmount(15, 20)),
                                new VillagerEntity.EmeraldForItems(Items.COAL, new VillagerEntity.RandomAmount(16, 24)),
                                new VillagerEntity.ItemsForItemsAndEmeralds(
                                    Items.FISH, new VillagerEntity.RandomAmount(6, 6), Items.COOKED_FISH, new VillagerEntity.RandomAmount(6, 6)
                                )
                        },
                        {new VillagerEntity.ItemsForEmeralds(Items.FISHING_ROD, new VillagerEntity.RandomAmount(7, 8))}
                },
                {
                        {
                                new VillagerEntity.EmeraldForItems(Item.byBlock(Blocks.WOOL), new VillagerEntity.RandomAmount(16, 22)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.SHEARS, new VillagerEntity.RandomAmount(3, 4))
                        },
                        {
                                new VillagerEntity.EmeraldsForVillagerTypeItem(new ItemStack(Item.byBlock(Blocks.WOOL)), new VillagerEntity.RandomAmount(1, 2)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 1), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 2), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 3), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 4), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 5), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 6), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 7), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 8), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 9), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 10), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 11), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 12), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 13), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 14), new VillagerEntity.RandomAmount(1, 2)
                                ),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Item.byBlock(Blocks.WOOL), 1, 15), new VillagerEntity.RandomAmount(1, 2)
                                )
                        }
                },
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.STRING, new VillagerEntity.RandomAmount(15, 20)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.ARROW, new VillagerEntity.RandomAmount(-12, -8))
                        },
                        {
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.BOW, new VillagerEntity.RandomAmount(2, 3)),
                                new VillagerEntity.ItemsForItemsAndEmeralds(
                                    Item.byBlock(Blocks.GRAVEL), new VillagerEntity.RandomAmount(10, 10), Items.FLINT, new VillagerEntity.RandomAmount(6, 10)
                                )
                        }
                }
        },
        {
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.PAPER, new VillagerEntity.RandomAmount(24, 36)),
                                new VillagerEntity.EnchantedItemForEmeralds()
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.BOOK, new VillagerEntity.RandomAmount(8, 10)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.COMPASS, new VillagerEntity.RandomAmount(10, 12)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Item.byBlock(Blocks.BOOKSHELF), new VillagerEntity.RandomAmount(3, 4))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.WRITTEN_BOOK, new VillagerEntity.RandomAmount(2, 2)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.CLOCK, new VillagerEntity.RandomAmount(10, 12)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Item.byBlock(Blocks.GLASS), new VillagerEntity.RandomAmount(-5, -3))
                        },
                        {new VillagerEntity.EnchantedItemForEmeralds()},
                        {new VillagerEntity.EnchantedItemForEmeralds()},
                        {new VillagerEntity.EmeraldsForVillagerTypeItem(Items.NAME_TAG, new VillagerEntity.RandomAmount(20, 22))}
                },
                {
                        {new VillagerEntity.EmeraldForItems(Items.PAPER, new VillagerEntity.RandomAmount(24, 36))},
                        {new VillagerEntity.EmeraldForItems(Items.COMPASS, new VillagerEntity.RandomAmount(1, 1))},
                        {new VillagerEntity.EmeraldsForVillagerTypeItem(Items.EMPTY_MAP, new VillagerEntity.RandomAmount(7, 11))},
                        {
                                new VillagerEntity.MapForEmeralds(new VillagerEntity.RandomAmount(12, 20), "Monument", MapDecoration.Type.MONUMENT),
                                new VillagerEntity.MapForEmeralds(new VillagerEntity.RandomAmount(16, 28), "Mansion", MapDecoration.Type.MANSION)
                        }
                }
        },
        {
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.ROTTEN_FLESH, new VillagerEntity.RandomAmount(36, 40)),
                                new VillagerEntity.EmeraldForItems(Items.GOLD_INGOT, new VillagerEntity.RandomAmount(8, 10))
                        },
                        {
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.REDSTONE, new VillagerEntity.RandomAmount(-4, -1)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(
                                    new ItemStack(Items.DYE, 1, DyeColor.BLUE.getMetadata()), new VillagerEntity.RandomAmount(-2, -1)
                                )
                        },
                        {
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.ENDER_PEARL, new VillagerEntity.RandomAmount(4, 7)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Item.byBlock(Blocks.GLOWSTONE), new VillagerEntity.RandomAmount(-3, -1))
                        },
                        {new VillagerEntity.EmeraldsForVillagerTypeItem(Items.EXPERIENCE_BOTTLE, new VillagerEntity.RandomAmount(3, 11))}
                }
        },
        {
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.COAL, new VillagerEntity.RandomAmount(16, 24)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.IRON_HELMET, new VillagerEntity.RandomAmount(4, 6))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.IRON_INGOT, new VillagerEntity.RandomAmount(7, 9)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.IRON_CHESTPLATE, new VillagerEntity.RandomAmount(10, 14))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.DIAMOND, new VillagerEntity.RandomAmount(3, 4)),
                                new VillagerEntity.ItemsForEmeralds(Items.DIAMOND_CHESTPLATE, new VillagerEntity.RandomAmount(16, 19))
                        },
                        {
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.CHAINMAIL_BOOTS, new VillagerEntity.RandomAmount(5, 7)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.CHAINMAIL_LEGGINGS, new VillagerEntity.RandomAmount(9, 11)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.CHAINMAIL_HELMET, new VillagerEntity.RandomAmount(5, 7)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.CHAINMAIL_CHESTPLATE, new VillagerEntity.RandomAmount(11, 15))
                        }
                },
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.COAL, new VillagerEntity.RandomAmount(16, 24)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.IRON_AXE, new VillagerEntity.RandomAmount(6, 8))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.IRON_INGOT, new VillagerEntity.RandomAmount(7, 9)),
                                new VillagerEntity.ItemsForEmeralds(Items.IRON_SWORD, new VillagerEntity.RandomAmount(9, 10))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.DIAMOND, new VillagerEntity.RandomAmount(3, 4)),
                                new VillagerEntity.ItemsForEmeralds(Items.DIAMOND_SWORD, new VillagerEntity.RandomAmount(12, 15)),
                                new VillagerEntity.ItemsForEmeralds(Items.DIAMOND_AXE, new VillagerEntity.RandomAmount(9, 12))
                        }
                },
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.COAL, new VillagerEntity.RandomAmount(16, 24)),
                                new VillagerEntity.ItemsForEmeralds(Items.IRON_SHOVEL, new VillagerEntity.RandomAmount(5, 7))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.IRON_INGOT, new VillagerEntity.RandomAmount(7, 9)),
                                new VillagerEntity.ItemsForEmeralds(Items.IRON_PICKAXE, new VillagerEntity.RandomAmount(9, 11))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.DIAMOND, new VillagerEntity.RandomAmount(3, 4)),
                                new VillagerEntity.ItemsForEmeralds(Items.DIAMOND_PICKAXE, new VillagerEntity.RandomAmount(12, 15))
                        }
                }
        },
        {
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.PORKCHOP, new VillagerEntity.RandomAmount(14, 18)),
                                new VillagerEntity.EmeraldForItems(Items.CHICKEN, new VillagerEntity.RandomAmount(14, 18))
                        },
                        {
                                new VillagerEntity.EmeraldForItems(Items.COAL, new VillagerEntity.RandomAmount(16, 24)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.COOKED_PORKCHOP, new VillagerEntity.RandomAmount(-7, -5)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.COOKED_CHICKEN, new VillagerEntity.RandomAmount(-8, -6))
                        }
                },
                {
                        {
                                new VillagerEntity.EmeraldForItems(Items.LEATHER, new VillagerEntity.RandomAmount(9, 12)),
                                new VillagerEntity.EmeraldsForVillagerTypeItem(Items.LEATHER_LEGGINGS, new VillagerEntity.RandomAmount(2, 4))
                        },
                        {new VillagerEntity.ItemsForEmeralds(Items.LEATHER_CHESTPLATE, new VillagerEntity.RandomAmount(7, 12))},
                        {new VillagerEntity.EmeraldsForVillagerTypeItem(Items.SADDLE, new VillagerEntity.RandomAmount(8, 10))}
                }
        },
        {new VillagerEntity.TradeSource[0][]}
    };

    public VillagerEntity(World world) {
        this(world, 0);
    }

    public VillagerEntity(World world, int i) {
        super(world);
        this.setProfession(i);
        this.setSize(0.6F, 1.95F);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.setCanPickupLoot(true);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, ZombieEntity.class, 8.0F, 0.6, 0.6));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, EvokerEntity.class, 12.0F, 0.8, 0.8));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, VindicatorEntity.class, 8.0F, 0.8, 0.8));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, VexEntity.class, 8.0F, 0.6, 0.6));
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
        this.goalSelector.addGoal(9, new WaterAvoidingWanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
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
            BlockPos blockPos = new BlockPos(this);
            this.world.getVillages().markForUpdate(blockPos);
            this.profession = 70 + this.random.nextInt(50);
            this.village = this.world.getVillages().getNearestVillage(blockPos, 32);
            if (this.village == null) {
                this.resetVillageRadius();
            } else {
                BlockPos blockPos2 = this.village.getCenter();
                this.setVillagePosAndRadius(blockPos2, this.village.getRadius());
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
                    for (TradeOffer tradeOffer : this.traderOffers) {
                        if (tradeOffer.isDisabled()) {
                            tradeOffer.increaseMaxUses(this.random.nextInt(6) + this.random.nextInt(6) + 2);
                        }
                    }

                    this.levelUp();
                    this.levelUp = false;
                    if (this.village != null && this.lastSuccessfulTradeCustomer != null) {
                        this.world.doEntityEvent(this, (byte)14);
                        this.village.updateReputation(this.lastSuccessfulTradeCustomer, 1);
                    }
                }

                this.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 0));
            }
        }

        super.mobAiTick();
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = itemStack.getItem() == Items.NAME_TAG;
        if (bl) {
            itemStack.interact(playerEntity, this, interactionHand);
            return true;
        }

        if (!this.isSpawnEggSameType(itemStack, (Class<? extends Entity>)this.getClass()) && this.isAlive() && !this.hasCustomer() && !this.isBaby()) {
            if (this.traderOffers == null) {
                this.levelUp();
            }

            if (interactionHand == InteractionHand.MAIN_HAND) {
                playerEntity.incrementStat(Stats.TALKED_TO_VILLAGER);
            }

            if (!this.world.isClient && !this.traderOffers.isEmpty()) {
                this.setCustomer(playerEntity);
                playerEntity.openTraderMenu(this);
            } else if (this.traderOffers.isEmpty()) {
                return super.interactMob(playerEntity, interactionHand);
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(VILLAGER_DATA, 0);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, VillagerEntity.class);
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix(VillagerEntity.class, "Inventory"));
        dataFixerUpper.register(References.ENTITY, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if (Entities.getId(VillagerEntity.class).equals(new Identifier(nbtCompound.getString("id"))) && nbtCompound.contains("Offers", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("Offers");
                    if (nbtCompound2.contains("Recipes", 9)) {
                        NbtList nbtList = nbtCompound2.getList("Recipes", 10);

                        for (int j = 0; j < nbtList.size(); j++) {
                            NbtCompound nbtCompound3 = nbtList.getCompound(j);
                            DataFixes.runCompound(dataFixer, nbtCompound3, i, "buy");
                            DataFixes.runCompound(dataFixer, nbtCompound3, i, "buyB");
                            DataFixes.runCompound(dataFixer, nbtCompound3, i, "sell");
                            nbtList.setElement(j, nbtCompound3);
                        }
                    }
                }

                return nbtCompound;
            }
        });
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Profession", this.getProfession());
        nbtCompound.putInt("Riches", this.riches);
        nbtCompound.putInt("Career", this.career);
        nbtCompound.putInt("CareerLevel", this.careerLevel);
        nbtCompound.putBoolean("Willing", this.willing);
        if (this.traderOffers != null) {
            nbtCompound.put("Offers", this.traderOffers.toNbt());
        }

        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.inventory.getSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                nbtList.addElement(itemStack.writeNbt(new NbtCompound()));
            }
        }

        nbtCompound.put("Inventory", nbtList);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setProfession(nbtCompound.getInt("Profession"));
        this.riches = nbtCompound.getInt("Riches");
        this.career = nbtCompound.getInt("Career");
        this.careerLevel = nbtCompound.getInt("CareerLevel");
        this.willing = nbtCompound.getBoolean("Willing");
        if (nbtCompound.contains("Offers", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Offers");
            this.traderOffers = new TradeOffers(nbtCompound2);
        }

        NbtList nbtList = nbtCompound.getList("Inventory", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack itemStack = new ItemStack(nbtList.getCompound(i));
            if (!itemStack.isEmpty()) {
                this.inventory.addItem(itemStack);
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
    protected SoundEvent getAmbientSound() {
        return this.hasCustomer() ? SoundEvents.ENTITY_VILLAGER_TRADING : SoundEvents.ENTITY_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_VILLAGER_DEATH;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.VILLAGER_ENTITIE;
    }

    public void setProfession(int i) {
        this.syncedData.set(VILLAGER_DATA, i);
    }

    public int getProfession() {
        return Math.max(this.syncedData.get(VILLAGER_DATA) % 6, 0);
    }

    public boolean getMating() {
        return this.mating;
    }

    public void setMating(boolean bl) {
        this.mating = bl;
    }

    public void setInCaravan(boolean bl) {
        this.inCaravan = bl;
    }

    public boolean getInCaravan() {
        return this.inCaravan;
    }

    @Override
    public void setAttacker(@Nullable LivingEntity livingEntity) {
        super.setAttacker(livingEntity);
        if (this.village != null && livingEntity != null) {
            this.village.addOrUpdateAttacker(livingEntity);
            if (livingEntity instanceof PlayerEntity) {
                int i = -1;
                if (this.isBaby()) {
                    i = -3;
                }

                this.village.updateReputation(livingEntity.getName(), i);
                if (this.isAlive()) {
                    this.world.doEntityEvent(this, (byte)13);
                }
            }
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.village != null) {
            Entity entity = damageSource.getAttacker();
            if (entity != null) {
                if (entity instanceof PlayerEntity) {
                    this.village.updateReputation(entity.getName(), -2);
                } else if (entity instanceof Monster) {
                    this.village.stopMating();
                }
            } else {
                PlayerEntity playerEntity = this.world.getNearestPlayer(this, 16.0);
                if (playerEntity != null) {
                    this.village.stopMating();
                }
            }
        }

        super.die(damageSource);
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity playerEntity) {
        this.customer = playerEntity;
    }

    @Nullable
    @Override
    public PlayerEntity getCustomer() {
        return this.customer;
    }

    public boolean hasCustomer() {
        return this.customer != null;
    }

    public boolean consumeAvailableFood(boolean bl) {
        if (!this.willing && bl && this.hasExcessFood()) {
            boolean bl2 = false;

            for (int i = 0; i < this.inventory.getSize(); i++) {
                ItemStack itemStack = this.inventory.getItem(i);
                if (!itemStack.isEmpty()) {
                    if (itemStack.getItem() == Items.BREAD && itemStack.getSize() >= 3) {
                        bl2 = true;
                        this.inventory.removeItem(i, 3);
                    } else if ((itemStack.getItem() == Items.POTATO || itemStack.getItem() == Items.CARROT) && itemStack.getSize() >= 12) {
                        bl2 = true;
                        this.inventory.removeItem(i, 12);
                    }
                }

                if (bl2) {
                    this.world.doEntityEvent(this, (byte)18);
                    this.willing = true;
                    break;
                }
            }
        }

        return this.willing;
    }

    public void setWilling(boolean bl) {
        this.willing = bl;
    }

    @Override
    public void trade(TradeOffer tradeOffer) {
        tradeOffer.use();
        this.ambientSoundDelay = -this.getAmbientSoundInterval();
        this.playSound(SoundEvents.ENTITY_VILLAGER_YES, this.getSoundVolume(), this.getSoundPitch());
        int i = 3 + this.random.nextInt(4);
        if (tradeOffer.getUses() == 1 || this.random.nextInt(5) == 0) {
            this.levelUpCountdown = 40;
            this.levelUp = true;
            this.willing = true;
            if (this.customer != null) {
                this.lastSuccessfulTradeCustomer = this.customer.getName();
            } else {
                this.lastSuccessfulTradeCustomer = null;
            }

            i += 5;
        }

        if (tradeOffer.getPrimaryPayment().getItem() == Items.EMERALD) {
            this.riches = this.riches + tradeOffer.getPrimaryPayment().getSize();
        }

        if (tradeOffer.rewardXp()) {
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, i));
        }

        if (this.customer instanceof ServerPlayerEntity) {
            CriterionTriggers.VILLAGER_TRADE.run((ServerPlayerEntity)this.customer, this, tradeOffer.getResult());
        }
    }

    @Override
    public void updateOffer(ItemStack itemStack) {
        if (!this.world.isClient && this.ambientSoundDelay > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundDelay = -this.getAmbientSoundInterval();
            this.playSound(itemStack.isEmpty() ? SoundEvents.ENTITY_VILLAGER_NO : SoundEvents.ENTITY_VILLAGER_YES, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    @Nullable
    @Override
    public TradeOffers getOffers(PlayerEntity playerEntity) {
        if (this.traderOffers == null) {
            this.levelUp();
        }

        return this.traderOffers;
    }

    private void levelUp() {
        VillagerEntity.TradeSource[][][] tradeSources = TRADE_SOURCES[this.getProfession()];
        if (this.career != 0 && this.careerLevel != 0) {
            this.careerLevel++;
        } else {
            this.career = this.random.nextInt(tradeSources.length) + 1;
            this.careerLevel = 1;
        }

        if (this.traderOffers == null) {
            this.traderOffers = new TradeOffers();
        }

        int i = this.career - 1;
        int j = this.careerLevel - 1;
        if (i >= 0 && i < tradeSources.length) {
            VillagerEntity.TradeSource[][] tradeSources2 = tradeSources[i];
            if (j >= 0 && j < tradeSources2.length) {
                VillagerEntity.TradeSource[] tradeSources3 = tradeSources2[j];

                for (VillagerEntity.TradeSource tradeSource : tradeSources3) {
                    tradeSource.provide(this, this.traderOffers, this.random);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setOffers(@Nullable TradeOffers tradeOffers) {
    }

    @Override
    public World getTradeWorld() {
        return this.world;
    }

    @Override
    public BlockPos getTradePos() {
        return new BlockPos(this);
    }

    @Override
    public Text getDisplayName() {
        AbstractTeam abstractTeam = this.getTeam();
        String string = this.getCustomName();
        if (string != null && !string.isEmpty()) {
            LiteralText literalText = new LiteralText(Team.getMemberDisplayName(abstractTeam, string));
            literalText.getStyle().setHoverEvent(this.getHoverEvent());
            literalText.getStyle().setInsertion(this.getUuidString());
            return literalText;
        }

        if (this.traderOffers == null) {
            this.levelUp();
        }

        String string2 = null;
        switch (this.getProfession()) {
            case 0:
                if (this.career == 1) {
                    string2 = "farmer";
                } else if (this.career == 2) {
                    string2 = "fisherman";
                } else if (this.career == 3) {
                    string2 = "shepherd";
                } else if (this.career == 4) {
                    string2 = "fletcher";
                }
                break;
            case 1:
                if (this.career == 1) {
                    string2 = "librarian";
                } else if (this.career == 2) {
                    string2 = "cartographer";
                }
                break;
            case 2:
                string2 = "cleric";
                break;
            case 3:
                if (this.career == 1) {
                    string2 = "armor";
                } else if (this.career == 2) {
                    string2 = "weapon";
                } else if (this.career == 3) {
                    string2 = "tool";
                }
                break;
            case 4:
                if (this.career == 1) {
                    string2 = "butcher";
                } else if (this.career == 2) {
                    string2 = "leather";
                }
                break;
            case 5:
                string2 = "nitwit";
        }

        if (string2 != null) {
            Text text = new TranslatableText("entity.Villager." + string2);
            text.getStyle().setHoverEvent(this.getHoverEvent());
            text.getStyle().setInsertion(this.getUuidString());
            if (abstractTeam != null) {
                text.getStyle().setColor(abstractTeam.getColor());
            }

            return text;
        } else {
            return super.getDisplayName();
        }
    }

    @Override
    public float getEyeHeight() {
        return this.isBaby() ? 0.81F : 1.62F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 12) {
            this.addParticles(ParticleTypes.HEART);
        } else if (b == 13) {
            this.addParticles(ParticleTypes.ANGRY_VILLAGER);
        } else if (b == 14) {
            this.addParticles(ParticleTypes.HAPPY_VILLAGER);
        } else {
            super.doEvent(b);
        }
    }

    @Environment(EnvType.CLIENT)
    private void addParticles(ParticleOptions particleOptions) {
        for (int i = 0; i < 5; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 1.0 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    d,
                    e,
                    f
                );
        }
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData) {
        return this.initialize(localDifficulty, entityData, true);
    }

    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, boolean bl) {
        entityData = super.initialize(localDifficulty, entityData);
        if (bl) {
            this.setProfession(this.world.random.nextInt(6));
        }

        this.registerAgeDependentGoals();
        this.levelUp();
        return entityData;
    }

    public void setConvertedZombie() {
        this.convertedZombie = true;
    }

    public VillagerEntity makeChild(PassiveEntity passiveEntity) {
        VillagerEntity villagerEntity = new VillagerEntity(this.world);
        villagerEntity.initialize(this.world.getLocalDifficulty(new BlockPos(villagerEntity)), null);
        return villagerEntity;
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        if (!this.world.isClient && !this.removed) {
            WitchEntity witchEntity = new WitchEntity(this.world);
            witchEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
            witchEntity.initialize(this.world.getLocalDifficulty(new BlockPos(witchEntity)), null);
            witchEntity.setNoAi(this.isNoAi());
            if (this.hasCustomName()) {
                witchEntity.setCustomName(this.getCustomName());
                witchEntity.setCustomNameVisible(this.isCustomNameVisible());
            }

            this.world.addEntity(witchEntity);
            this.remove();
        }
    }

    public SimpleInventory getVillagerInventory() {
        return this.inventory;
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        Item item = itemStack.getItem();
        if (this.isFood(item)) {
            ItemStack itemStack2 = this.inventory.addItem(itemStack);
            if (itemStack2.isEmpty()) {
                itemEntity.remove();
            } else {
                itemStack.setSize(itemStack2.getSize());
            }
        }
    }

    private boolean isFood(Item item) {
        return item == Items.BREAD
            || item == Items.POTATO
            || item == Items.CARROT
            || item == Items.WHEAT
            || item == Items.WHEAT_SEEDS
            || item == Items.BEETROOT
            || item == Items.BEETROOT_SEEDS;
    }

    public boolean hasExcessFood() {
        return this.hasFoodPoints(1);
    }

    public boolean wantsMoreFood() {
        return this.hasFoodPoints(2);
    }

    public boolean hasRoomForHarvest() {
        boolean bl = this.getProfession() == 0;
        return bl ? !this.hasFoodPoints(5) : !this.hasFoodPoints(1);
    }

    private boolean hasFoodPoints(int i) {
        boolean bl = this.getProfession() == 0;

        for (int j = 0; j < this.inventory.getSize(); j++) {
            ItemStack itemStack = this.inventory.getItem(j);
            if (!itemStack.isEmpty()) {
                if (itemStack.getItem() == Items.BREAD && itemStack.getSize() >= 3 * i
                    || itemStack.getItem() == Items.POTATO && itemStack.getSize() >= 12 * i
                    || itemStack.getItem() == Items.CARROT && itemStack.getSize() >= 12 * i
                    || itemStack.getItem() == Items.BEETROOT && itemStack.getSize() >= 12 * i) {
                    return true;
                }

                if (bl && itemStack.getItem() == Items.WHEAT && itemStack.getSize() >= 9 * i) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean hasPlantableItems() {
        for (int i = 0; i < this.inventory.getSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()
                && (
                    itemStack.getItem() == Items.WHEAT_SEEDS
                        || itemStack.getItem() == Items.POTATO
                        || itemStack.getItem() == Items.CARROT
                        || itemStack.getItem() == Items.BEETROOT_SEEDS
                )) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (super.replaceItem(i, itemStack)) {
            return true;
        } else {
            int j = i - 300;
            if (j >= 0 && j < this.inventory.getSize()) {
                this.inventory.setItem(j, itemStack);
                return true;
            } else {
                return false;
            }
        }
    }

    static class EmeraldForItems implements VillagerEntity.TradeSource {
        public Item item;
        public VillagerEntity.RandomAmount cost;

        public EmeraldForItems(Item item, VillagerEntity.RandomAmount randomAmount) {
            this.item = item;
            this.cost = randomAmount;
        }

        @Override
        public void provide(Trader trader, TradeOffers tradeOffers, Random random) {
            int i = 1;
            if (this.cost != null) {
                i = this.cost.pick(random);
            }

            tradeOffers.add(new TradeOffer(new ItemStack(this.item, i, 0), Items.EMERALD));
        }
    }

    static class EmeraldsForVillagerTypeItem implements VillagerEntity.TradeSource {
        public ItemStack item;
        public VillagerEntity.RandomAmount cost;

        public EmeraldsForVillagerTypeItem(Item item, VillagerEntity.RandomAmount randomAmount) {
            this.item = new ItemStack(item);
            this.cost = randomAmount;
        }

        public EmeraldsForVillagerTypeItem(ItemStack itemStack, VillagerEntity.RandomAmount randomAmount) {
            this.item = itemStack;
            this.cost = randomAmount;
        }

        @Override
        public void provide(Trader trader, TradeOffers tradeOffers, Random random) {
            int i = 1;
            if (this.cost != null) {
                i = this.cost.pick(random);
            }

            ItemStack itemStack;
            ItemStack itemStack2;
            if (i < 0) {
                itemStack = new ItemStack(Items.EMERALD);
                itemStack2 = new ItemStack(this.item.getItem(), -i, this.item.getMetadata());
            } else {
                itemStack = new ItemStack(Items.EMERALD, i, 0);
                itemStack2 = new ItemStack(this.item.getItem(), 1, this.item.getMetadata());
            }

            tradeOffers.add(new TradeOffer(itemStack, itemStack2));
        }
    }

    static class EnchantedItemForEmeralds implements VillagerEntity.TradeSource {
        public EnchantedItemForEmeralds() {
        }

        @Override
        public void provide(Trader trader, TradeOffers tradeOffers, Random random) {
            Enchantment enchantment = Enchantment.REGISTRY.getRandom(random);
            int i = MathHelper.nextInt(random, enchantment.getMinLevel(), enchantment.getMaxLevel());
            ItemStack itemStack = EnchantedBookItem.withEnchantment(new EnchantmentEntry(enchantment, i));
            int j = 2 + random.nextInt(5 + i * 10) + 3 * i;
            if (enchantment.isTreasure()) {
                j *= 2;
            }

            if (j > 64) {
                j = 64;
            }

            tradeOffers.add(new TradeOffer(new ItemStack(Items.BOOK), new ItemStack(Items.EMERALD, j), itemStack));
        }
    }

    static class ItemsForEmeralds implements VillagerEntity.TradeSource {
        public ItemStack item;
        public VillagerEntity.RandomAmount emeralds;

        public ItemsForEmeralds(Item item, VillagerEntity.RandomAmount randomAmount) {
            this.item = new ItemStack(item);
            this.emeralds = randomAmount;
        }

        @Override
        public void provide(Trader trader, TradeOffers tradeOffers, Random random) {
            int i = 1;
            if (this.emeralds != null) {
                i = this.emeralds.pick(random);
            }

            ItemStack itemStack = new ItemStack(Items.EMERALD, i, 0);
            ItemStack itemStack2 = EnchantmentHelper.addRandomEnchantment(
                random, new ItemStack(this.item.getItem(), 1, this.item.getMetadata()), 5 + random.nextInt(15), false
            );
            tradeOffers.add(new TradeOffer(itemStack, itemStack2));
        }
    }

    static class ItemsForItemsAndEmeralds implements VillagerEntity.TradeSource {
        public ItemStack item;
        public VillagerEntity.RandomAmount cost;
        public ItemStack result;
        public VillagerEntity.RandomAmount amount;

        public ItemsForItemsAndEmeralds(Item item, VillagerEntity.RandomAmount randomAmount, Item item2, VillagerEntity.RandomAmount randomAmount2) {
            this.item = new ItemStack(item);
            this.cost = randomAmount;
            this.result = new ItemStack(item2);
            this.amount = randomAmount2;
        }

        @Override
        public void provide(Trader trader, TradeOffers tradeOffers, Random random) {
            int i = this.cost.pick(random);
            int j = this.amount.pick(random);
            tradeOffers.add(
                new TradeOffer(
                    new ItemStack(this.item.getItem(), i, this.item.getMetadata()),
                    new ItemStack(Items.EMERALD),
                    new ItemStack(this.result.getItem(), j, this.result.getMetadata())
                )
            );
        }
    }

    static class MapForEmeralds implements VillagerEntity.TradeSource {
        public VillagerEntity.RandomAmount emeralds;
        public String structureName;
        public MapDecoration.Type structureType;

        public MapForEmeralds(VillagerEntity.RandomAmount randomAmount, String string, MapDecoration.Type type) {
            this.emeralds = randomAmount;
            this.structureName = string;
            this.structureType = type;
        }

        @Override
        public void provide(Trader trader, TradeOffers tradeOffers, Random random) {
            int i = this.emeralds.pick(random);
            World world = trader.getTradeWorld();
            BlockPos blockPos = world.findNearestStructure(this.structureName, trader.getTradePos(), true);
            if (blockPos != null) {
                ItemStack itemStack = FilledMapItem.of(world, blockPos.getX(), blockPos.getZ(), (byte)2, true, true);
                FilledMapItem.updateExplorationMap(world, itemStack);
                SavedMapData.addDecoration(itemStack, blockPos, "+", this.structureType);
                itemStack.setLocalizedName("filled_map." + this.structureName.toLowerCase(Locale.ROOT));
                tradeOffers.add(new TradeOffer(new ItemStack(Items.EMERALD, i), new ItemStack(Items.COMPASS), itemStack));
            }
        }
    }

    static class RandomAmount extends Pair<Integer, Integer> {
        public RandomAmount(int i, int j) {
            super(i, j);
            if (j < i) {
                VillagerEntity.LOGGER.warn("PriceRange({}, {}) invalid, {} smaller than {}", i, j, j, i);
            }
        }

        public int pick(Random random) {
            return this.getLeft() >= this.getRight() ? this.getLeft() : this.getLeft() + random.nextInt(this.getRight() - this.getLeft() + 1);
        }
    }

    interface TradeSource {
        void provide(Trader trader, TradeOffers tradeOffers, Random random);
    }
}

