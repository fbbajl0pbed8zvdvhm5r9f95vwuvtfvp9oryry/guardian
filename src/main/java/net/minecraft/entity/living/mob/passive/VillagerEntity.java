package net.minecraft.entity.living.mob.passive;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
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
import net.minecraft.entity.ai.goal.VillagerMatingGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Pair;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;

public class VillagerEntity extends PassiveEntity implements Trader, Npc {
    private int profession = 0;
    private boolean mating = false;
    private boolean inCaravan = false;
    Village village = null;
    private PlayerEntity customer;
    private TradeOffers traderOffers;
    private int levelUpCountdown;
    private boolean levelUp;
    private int riches;
    private String lastSuccessfulTradeCustomer;
    private boolean convertedZombie;
    private float tradeOfferSize;
    private static final Map BUY_OFFERS = new HashMap();
    private static final Map SELL_OFFERS = new HashMap();

    public VillagerEntity(World var1) {
        this(var1, 0);
    }

    public VillagerEntity(World var1, int var2) {
        super(var1);
        this.setProfession(var2);
        this.texture = "mob/villager/villager.png";
        this.setSize(0.6F, 1.8F);
        this.getNavigation().setCanOpenDoors(true);
        this.getNavigation().setCanFloat(true);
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
        this.goalSelector.addGoal(8, new FormCaravanGoal(this, 0.32));
        this.goalSelector.addGoal(9, new GoToEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(9, new GoToEntityGoal(this, VillagerEntity.class, 5.0F, 0.02F));
        this.goalSelector.addGoal(9, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
    }

    @Override
    public boolean aiEnabled() {
        return true;
    }

    @Override
    protected void mobAiTick() {
        if (--this.profession <= 0) {
            this.world.villages.markForUpdate(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
            this.profession = 70 + this.random.nextInt(50);
            this.village = this.world.villages.getNearestVillage(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z), 32);
            if (this.village == null) {
                this.resetVillageRadius();
            } else {
                Vec3i var1 = this.village.getCenter();
                this.setVillagePosAndRadius(var1.x, var1.y, var1.z, (int)(this.village.getRadius() * 0.6F));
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
                    if (this.traderOffers.size() > 1) {
                        for (TradeOffer var2 : this.traderOffers) {
                            if (var2.isDisabled()) {
                                var2.increaseMaxUses(this.random.nextInt(6) + this.random.nextInt(6) + 2);
                            }
                        }
                    }

                    this.addTradeOffers(1);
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
        boolean var3 = var2 != null && var2.id == Item.SPAWN_EGG.id;
        if (!var3 && this.isAlive() && !this.hasCustomer() && !this.isBaby()) {
            if (!this.world.isMultiplayer) {
                this.setCustomer(var1);
                var1.openTraderMenu(this, this.getCustomName());
            }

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
        if (this.traderOffers != null) {
            var1.putCompound("Offers", this.traderOffers.toNbt());
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setProfession(var1.getInt("Profession"));
        this.riches = var1.getInt("Riches");
        if (var1.contains("Offers")) {
            NbtCompound var2 = var1.getCompound("Offers");
            this.traderOffers = new TradeOffers(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        switch (this.getProfession()) {
            case 0:
                return "mob/villager/farmer.png";
            case 1:
                return "mob/villager/librarian.png";
            case 2:
                return "mob/villager/priest.png";
            case 3:
                return "mob/villager/smith.png";
            case 4:
                return "mob/villager/butcher.png";
            default:
                return super.getTexture();
        }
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
        return this.syncedData.getInt(16);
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

                this.village.updateReputation(((PlayerEntity)var1).getCommandSourceName(), var2);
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
                    this.village.updateReputation(((PlayerEntity)var2).getCommandSourceName(), -2);
                } else if (var2 instanceof Monster) {
                    this.village.stopMating();
                }
            } else if (var2 == null) {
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

    @Override
    public void trade(TradeOffer var1) {
        var1.use();
        this.ambientSoundDelay = -this.getAmbientSoundInterval();
        this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
        if (var1.matchesPaymentItems((TradeOffer)this.traderOffers.get(this.traderOffers.size() - 1))) {
            this.levelUpCountdown = 40;
            this.levelUp = true;
            if (this.customer != null) {
                this.lastSuccessfulTradeCustomer = this.customer.getCommandSourceName();
            } else {
                this.lastSuccessfulTradeCustomer = null;
            }
        }

        if (var1.getPrimaryPayment().id == Item.EMERALD.id) {
            this.riches = this.riches + var1.getPrimaryPayment().size;
        }
    }

    @Override
    public void updateOffer(ItemStack var1) {
        if (!this.world.isMultiplayer && this.ambientSoundDelay > -this.getAmbientSoundInterval() + 20) {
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
            this.addTradeOffers(1);
        }

        return this.traderOffers;
    }

    private float getChanceToCreateTrade(float var1) {
        float var2 = var1 + this.tradeOfferSize;
        return var2 > 0.9F ? 0.9F - (var2 - 0.9F) : var2;
    }

    private void addTradeOffers(int var1) {
        if (this.traderOffers != null) {
            this.tradeOfferSize = MathHelper.sqrt(this.traderOffers.size()) * 0.2F;
        } else {
            this.tradeOfferSize = 0.0F;
        }

        TradeOffers var2 = new TradeOffers();
        switch (this.getProfession()) {
            case 0:
                addBuyTradeOffer(var2, Item.WHEAT.id, this.random, this.getChanceToCreateTrade(0.9F));
                addBuyTradeOffer(var2, Block.WOOL.id, this.random, this.getChanceToCreateTrade(0.5F));
                addBuyTradeOffer(var2, Item.CHICKEN.id, this.random, this.getChanceToCreateTrade(0.5F));
                addBuyTradeOffer(var2, Item.COOKED_FISH.id, this.random, this.getChanceToCreateTrade(0.4F));
                addSellTradeOffer(var2, Item.BREAD.id, this.random, this.getChanceToCreateTrade(0.9F));
                addSellTradeOffer(var2, Item.MELON.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.APPLE.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.COOKIE.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.SHEARS.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.FLINT_AND_STEEL.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.COOKED_CHICKEN.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.ARROW.id, this.random, this.getChanceToCreateTrade(0.5F));
                if (this.random.nextFloat() < this.getChanceToCreateTrade(0.5F)) {
                    var2.add(
                        new TradeOffer(
                            new ItemStack(Block.GRAVEL, 10), new ItemStack(Item.EMERALD), new ItemStack(Item.FLINT.id, 4 + this.random.nextInt(2), 0)
                        )
                    );
                }
                break;
            case 1:
                addBuyTradeOffer(var2, Item.PAPER.id, this.random, this.getChanceToCreateTrade(0.8F));
                addBuyTradeOffer(var2, Item.BOOK.id, this.random, this.getChanceToCreateTrade(0.8F));
                addBuyTradeOffer(var2, Item.WRITTEN_BOOK.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Block.BOOKSHELF.id, this.random, this.getChanceToCreateTrade(0.8F));
                addSellTradeOffer(var2, Block.GLASS.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.COMPASS.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.CLOCK.id, this.random, this.getChanceToCreateTrade(0.2F));
                if (this.random.nextFloat() < this.getChanceToCreateTrade(0.07F)) {
                    Enchantment var8 = Enchantment.ALL[this.random.nextInt(Enchantment.ALL.length)];
                    int var10 = MathHelper.nextInt(this.random, var8.getMinLevel(), var8.getMaxLevel());
                    ItemStack var11 = Item.ENCHANTED_BOOK.withEnchantment(new EnchantmentEntry(var8, var10));
                    int var12 = 2 + this.random.nextInt(5 + var10 * 10) + 3 * var10;
                    var2.add(new TradeOffer(new ItemStack(Item.BOOK), new ItemStack(Item.EMERALD, var12), var11));
                }
                break;
            case 2:
                addSellTradeOffer(var2, Item.EYE_OF_ENDER.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.EXPERIENCE_BOTTLE.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.REDSTONE.id, this.random, this.getChanceToCreateTrade(0.4F));
                addSellTradeOffer(var2, Block.GLOWSTONE.id, this.random, this.getChanceToCreateTrade(0.3F));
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
                    if (this.random.nextFloat() < this.getChanceToCreateTrade(0.05F)) {
                        var2.add(
                            new TradeOffer(
                                new ItemStack(var7, 1, 0),
                                new ItemStack(Item.EMERALD, 2 + this.random.nextInt(3), 0),
                                EnchantmentHelper.addRandomEnchantment(this.random, new ItemStack(var7, 1, 0), 5 + this.random.nextInt(15))
                            )
                        );
                    }
                }
                break;
            case 3:
                addBuyTradeOffer(var2, Item.COAL.id, this.random, this.getChanceToCreateTrade(0.7F));
                addBuyTradeOffer(var2, Item.IRON_INGOT.id, this.random, this.getChanceToCreateTrade(0.5F));
                addBuyTradeOffer(var2, Item.GOLD_INGOT.id, this.random, this.getChanceToCreateTrade(0.5F));
                addBuyTradeOffer(var2, Item.DIAMOND.id, this.random, this.getChanceToCreateTrade(0.5F));
                addSellTradeOffer(var2, Item.IRON_SWORD.id, this.random, this.getChanceToCreateTrade(0.5F));
                addSellTradeOffer(var2, Item.DIAMOND_SWORD.id, this.random, this.getChanceToCreateTrade(0.5F));
                addSellTradeOffer(var2, Item.IRON_AXE.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.DIAMOND_AXE.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.IRON_PICKAXE.id, this.random, this.getChanceToCreateTrade(0.5F));
                addSellTradeOffer(var2, Item.DIAMOND_PICKAXE.id, this.random, this.getChanceToCreateTrade(0.5F));
                addSellTradeOffer(var2, Item.IRON_SHOVEL.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.DIAMOND_SHOVEL.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.IRON_HOE.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.DIAMOND_HOE.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.IRON_BOOTS.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.DIAMOND_BOOTS.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.IRON_HELMET.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.DIAMOND_HELMET.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.IRON_CHESTPLATE.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.DIAMOND_CHESTPLATE.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.IRON_LEGGINGS.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.DIAMOND_LEGGINGS.id, this.random, this.getChanceToCreateTrade(0.2F));
                addSellTradeOffer(var2, Item.CHAINMAIL_BOOTS.id, this.random, this.getChanceToCreateTrade(0.1F));
                addSellTradeOffer(var2, Item.CHAINMAIL_HELMET.id, this.random, this.getChanceToCreateTrade(0.1F));
                addSellTradeOffer(var2, Item.CHAINMAIL_CHESTPLATE.id, this.random, this.getChanceToCreateTrade(0.1F));
                addSellTradeOffer(var2, Item.CHAINMAIL_LEGGINGS.id, this.random, this.getChanceToCreateTrade(0.1F));
                break;
            case 4:
                addBuyTradeOffer(var2, Item.COAL.id, this.random, this.getChanceToCreateTrade(0.7F));
                addBuyTradeOffer(var2, Item.PORKCHOP.id, this.random, this.getChanceToCreateTrade(0.5F));
                addBuyTradeOffer(var2, Item.BEEF.id, this.random, this.getChanceToCreateTrade(0.5F));
                addSellTradeOffer(var2, Item.SADDLE.id, this.random, this.getChanceToCreateTrade(0.1F));
                addSellTradeOffer(var2, Item.LEATHER_CHESTPLATE.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.LEATHER_BOOTS.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.LEATHER_HELMET.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.LEATHER_LEGGINGS.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.COOKED_PORKCHOP.id, this.random, this.getChanceToCreateTrade(0.3F));
                addSellTradeOffer(var2, Item.COOKED_BEEF.id, this.random, this.getChanceToCreateTrade(0.3F));
        }

        if (var2.isEmpty()) {
            addBuyTradeOffer(var2, Item.GOLD_INGOT.id, this.random, 1.0F);
        }

        Collections.shuffle(var2);
        if (this.traderOffers == null) {
            this.traderOffers = new TradeOffers();
        }

        for (int var9 = 0; var9 < var1 && var9 < var2.size(); var9++) {
            this.traderOffers.improve((TradeOffer)var2.get(var9));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setOffers(TradeOffers var1) {
    }

    private static void addBuyTradeOffer(TradeOffers var0, int var1, Random var2, float var3) {
        if (var2.nextFloat() < var3) {
            var0.add(new TradeOffer(makeTradeItem(var1, var2), Item.EMERALD));
        }
    }

    private static ItemStack makeTradeItem(int var0, Random var1) {
        return new ItemStack(var0, pickBuyTradeItemAmount(var0, var1), 0);
    }

    private static int pickBuyTradeItemAmount(int var0, Random var1) {
        Pair var2 = (Pair)BUY_OFFERS.get(var0);
        if (var2 == null) {
            return 1;
        } else {
            return var2.getLeft() >= var2.getRight()
                ? (Integer)var2.getLeft()
                : (Integer)var2.getLeft() + var1.nextInt((Integer)var2.getRight() - (Integer)var2.getLeft());
        }
    }

    private static void addSellTradeOffer(TradeOffers var0, int var1, Random var2, float var3) {
        if (var2.nextFloat() < var3) {
            int var4 = pickSellTradeItemAmount(var1, var2);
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

    private static int pickSellTradeItemAmount(int var0, Random var1) {
        Pair var2 = (Pair)SELL_OFFERS.get(var0);
        if (var2 == null) {
            return 1;
        } else {
            return var2.getLeft() >= var2.getRight()
                ? (Integer)var2.getLeft()
                : (Integer)var2.getLeft() + var1.nextInt((Integer)var2.getRight() - (Integer)var2.getLeft());
        }
    }

    @Override
    public EntityData initialize(EntityData var1) {
        super.initialize(var1);
        this.setProfession(this.world.random.nextInt(5));
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 12) {
            this.addParticles("heart");
        } else if (var1 == 13) {
            this.addParticles("angryVillager");
        } else if (var1 == 14) {
            this.addParticles("happyVillager");
        } else {
            super.doEvent(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private void addParticles(String var1) {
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

    public void setConvertedZombie() {
        this.convertedZombie = true;
    }

    public VillagerEntity makeChild(PassiveEntity var1) {
        VillagerEntity var2 = new VillagerEntity(this.world);
        var2.initialize(null);
        return var2;
    }

    @Override
    public boolean isTameable() {
        return false;
    }

    static {
        BUY_OFFERS.put(Item.COAL.id, new Pair(16, 24));
        BUY_OFFERS.put(Item.IRON_INGOT.id, new Pair(8, 10));
        BUY_OFFERS.put(Item.GOLD_INGOT.id, new Pair(8, 10));
        BUY_OFFERS.put(Item.DIAMOND.id, new Pair(4, 6));
        BUY_OFFERS.put(Item.PAPER.id, new Pair(24, 36));
        BUY_OFFERS.put(Item.BOOK.id, new Pair(11, 13));
        BUY_OFFERS.put(Item.WRITTEN_BOOK.id, new Pair(1, 1));
        BUY_OFFERS.put(Item.ENDER_PEARL.id, new Pair(3, 4));
        BUY_OFFERS.put(Item.EYE_OF_ENDER.id, new Pair(2, 3));
        BUY_OFFERS.put(Item.PORKCHOP.id, new Pair(14, 18));
        BUY_OFFERS.put(Item.BEEF.id, new Pair(14, 18));
        BUY_OFFERS.put(Item.CHICKEN.id, new Pair(14, 18));
        BUY_OFFERS.put(Item.COOKED_FISH.id, new Pair(9, 13));
        BUY_OFFERS.put(Item.WHEAT_SEEDS.id, new Pair(34, 48));
        BUY_OFFERS.put(Item.MELON_SEEDS.id, new Pair(30, 38));
        BUY_OFFERS.put(Item.PUMPKIN_SEEDS.id, new Pair(30, 38));
        BUY_OFFERS.put(Item.WHEAT.id, new Pair(18, 22));
        BUY_OFFERS.put(Block.WOOL.id, new Pair(14, 22));
        BUY_OFFERS.put(Item.ROTTEN_FLESH.id, new Pair(36, 64));
        SELL_OFFERS.put(Item.FLINT_AND_STEEL.id, new Pair(3, 4));
        SELL_OFFERS.put(Item.SHEARS.id, new Pair(3, 4));
        SELL_OFFERS.put(Item.IRON_SWORD.id, new Pair(7, 11));
        SELL_OFFERS.put(Item.DIAMOND_SWORD.id, new Pair(12, 14));
        SELL_OFFERS.put(Item.IRON_AXE.id, new Pair(6, 8));
        SELL_OFFERS.put(Item.DIAMOND_AXE.id, new Pair(9, 12));
        SELL_OFFERS.put(Item.IRON_PICKAXE.id, new Pair(7, 9));
        SELL_OFFERS.put(Item.DIAMOND_PICKAXE.id, new Pair(10, 12));
        SELL_OFFERS.put(Item.IRON_SHOVEL.id, new Pair(4, 6));
        SELL_OFFERS.put(Item.DIAMOND_SHOVEL.id, new Pair(7, 8));
        SELL_OFFERS.put(Item.IRON_HOE.id, new Pair(4, 6));
        SELL_OFFERS.put(Item.DIAMOND_HOE.id, new Pair(7, 8));
        SELL_OFFERS.put(Item.IRON_BOOTS.id, new Pair(4, 6));
        SELL_OFFERS.put(Item.DIAMOND_BOOTS.id, new Pair(7, 8));
        SELL_OFFERS.put(Item.IRON_HELMET.id, new Pair(4, 6));
        SELL_OFFERS.put(Item.DIAMOND_HELMET.id, new Pair(7, 8));
        SELL_OFFERS.put(Item.IRON_CHESTPLATE.id, new Pair(10, 14));
        SELL_OFFERS.put(Item.DIAMOND_CHESTPLATE.id, new Pair(16, 19));
        SELL_OFFERS.put(Item.IRON_LEGGINGS.id, new Pair(8, 10));
        SELL_OFFERS.put(Item.DIAMOND_LEGGINGS.id, new Pair(11, 14));
        SELL_OFFERS.put(Item.CHAINMAIL_BOOTS.id, new Pair(5, 7));
        SELL_OFFERS.put(Item.CHAINMAIL_HELMET.id, new Pair(5, 7));
        SELL_OFFERS.put(Item.CHAINMAIL_CHESTPLATE.id, new Pair(11, 15));
        SELL_OFFERS.put(Item.CHAINMAIL_LEGGINGS.id, new Pair(9, 11));
        SELL_OFFERS.put(Item.BREAD.id, new Pair(-4, -2));
        SELL_OFFERS.put(Item.MELON.id, new Pair(-8, -4));
        SELL_OFFERS.put(Item.APPLE.id, new Pair(-8, -4));
        SELL_OFFERS.put(Item.COOKIE.id, new Pair(-10, -7));
        SELL_OFFERS.put(Block.GLASS.id, new Pair(-5, -3));
        SELL_OFFERS.put(Block.BOOKSHELF.id, new Pair(3, 4));
        SELL_OFFERS.put(Item.LEATHER_CHESTPLATE.id, new Pair(4, 5));
        SELL_OFFERS.put(Item.LEATHER_BOOTS.id, new Pair(2, 4));
        SELL_OFFERS.put(Item.LEATHER_HELMET.id, new Pair(2, 4));
        SELL_OFFERS.put(Item.LEATHER_LEGGINGS.id, new Pair(2, 4));
        SELL_OFFERS.put(Item.SADDLE.id, new Pair(6, 8));
        SELL_OFFERS.put(Item.EXPERIENCE_BOTTLE.id, new Pair(-4, -1));
        SELL_OFFERS.put(Item.REDSTONE.id, new Pair(-4, -1));
        SELL_OFFERS.put(Item.COMPASS.id, new Pair(10, 12));
        SELL_OFFERS.put(Item.CLOCK.id, new Pair(10, 12));
        SELL_OFFERS.put(Block.GLOWSTONE.id, new Pair(-3, -1));
        SELL_OFFERS.put(Item.COOKED_PORKCHOP.id, new Pair(-7, -5));
        SELL_OFFERS.put(Item.COOKED_BEEF.id, new Pair(-7, -5));
        SELL_OFFERS.put(Item.COOKED_CHICKEN.id, new Pair(-8, -6));
        SELL_OFFERS.put(Item.EYE_OF_ENDER.id, new Pair(7, 11));
        SELL_OFFERS.put(Item.ARROW.id, new Pair(-12, -8));
    }
}

