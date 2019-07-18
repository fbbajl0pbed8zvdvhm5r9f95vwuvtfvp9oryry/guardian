package net.minecraft.entity.living.mob.passive;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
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
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0209968;
import net.minecraft.unmapped.C_0999955;
import net.minecraft.unmapped.C_1098427;
import net.minecraft.unmapped.C_1227692;
import net.minecraft.unmapped.C_1478403;
import net.minecraft.unmapped.C_2686800;
import net.minecraft.unmapped.C_2900586;
import net.minecraft.unmapped.C_2992739;
import net.minecraft.unmapped.C_3178861;
import net.minecraft.unmapped.C_3982444;
import net.minecraft.unmapped.C_4402181;
import net.minecraft.unmapped.C_5523643;
import net.minecraft.unmapped.C_5665176;
import net.minecraft.unmapped.C_6360047;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.unmapped.C_6595028;
import net.minecraft.unmapped.C_6863048;
import net.minecraft.unmapped.C_6869777;
import net.minecraft.unmapped.C_7594746;
import net.minecraft.unmapped.C_8673367;
import net.minecraft.unmapped.C_9000156;
import net.minecraft.unmapped.C_9009409;
import net.minecraft.unmapped.C_9463392;
import net.minecraft.unmapped.C_9566064;
import net.minecraft.unmapped.C_9625670;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

public class VillagerEntity extends C_3178861 implements C_6360047, C_5665176 {
    private static final DataAttribute<C_8673367> VILLAGER_DATA = SyncedData.registerSerializer(VillagerEntity.class, DataSerializers.f_9230179);
    public static final Map<Item, Integer> f_7184195 = ImmutableMap.of(Items.BREAD, 4, Items.POTATO, 1, Items.CARROT, 1, Items.BEETROOT, 1);
    private static final Set<Item> f_3341293 = ImmutableSet.of(
        Items.BREAD, Items.POTATO, Items.CARROT, Items.WHEAT, Items.WHEAT_SEEDS, Items.BEETROOT, Items.BEETROOT_SEEDS
    );
    private int f_9925050;
    private boolean f_0329776;
    @Nullable
    private PlayerEntity f_2426465;
    private byte f_4498778;
    private final C_6595028 f_9811297 = new C_6595028();
    private long f_0249612;
    private long f_2657497;
    private int f_5691135;
    private long f_2179112;
    private int f_8078774;
    private long f_1111176;
    private static final ImmutableList<C_9625670<?>> f_4269743 = ImmutableList.of(
        C_9625670.f_7187062,
        C_9625670.f_0201124,
        C_9625670.f_0223361,
        C_9625670.f_4905796,
        C_9625670.f_7030087,
        C_9625670.f_2495080,
        C_9625670.f_0372329,
        C_9625670.f_1632940,
        C_9625670.f_4659237,
        C_9625670.f_9913996,
        C_9625670.f_6235287,
        C_9625670.f_8181158,
        C_9625670.f_7398453,
        C_9625670.f_5100423,
        C_9625670.f_1738153,
        C_9625670.f_5681584,
        C_9625670.f_0077127,
        C_9625670.f_4674264,
        C_9625670.f_8129931,
        C_9625670.f_1679933,
        C_9625670.f_8702981,
        C_9625670.f_6517305,
        C_9625670.f_2674530,
        C_9625670.f_5186858,
        C_9625670.f_5773798,
        C_9625670.f_2786363
    );
    private static final ImmutableList<C_5523643<? extends C_0209968<? super VillagerEntity>>> f_8613746 = ImmutableList.of(
        C_5523643.f_4395468,
        C_5523643.f_7379820,
        C_5523643.f_7090542,
        C_5523643.f_9948707,
        C_5523643.f_5663082,
        C_5523643.f_8015079,
        C_5523643.f_5857451,
        C_5523643.f_1081183,
        C_5523643.f_4995554
    );
    public static final Map<C_9625670<C_9000156>, BiPredicate<VillagerEntity, C_4402181>> f_2333469 = ImmutableMap.of(
        C_9625670.f_7187062,
        (villagerEntity, c_4402181) -> c_4402181 == C_4402181.f_5473632,
        C_9625670.f_0201124,
        (villagerEntity, c_4402181) -> villagerEntity.m_4252004().m_9965113().m_6946054() == c_4402181,
        C_9625670.f_0223361,
        (villagerEntity, c_4402181) -> c_4402181 == C_4402181.f_3899472
    );

    public VillagerEntity(EntityType<? extends VillagerEntity> entityType, World world) {
        this(entityType, world, C_7594746.f_6284939);
    }

    public VillagerEntity(EntityType<? extends VillagerEntity> entityType, World world, C_7594746 c_7594746) {
        super(entityType, world);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.getNavigation().setCanFloat(true);
        this.setCanPickupLoot(true);
        this.setProfession(this.m_4252004().m_1177841(c_7594746).m_7252422(C_2686800.f_1799754));
        this.f_0165905 = this.m_3816438(new Dynamic<>(NbtOps.INSTANCE, new NbtCompound()));
    }

    @Override
    public C_9009409<VillagerEntity> m_2916169() {
        return (C_9009409<VillagerEntity>)super.m_2916169();
    }

    @Override
    protected C_9009409<?> m_3816438(Dynamic<?> dynamic) {
        C_9009409<VillagerEntity> c_9009409 = new C_9009409<>(f_4269743, f_8613746, dynamic);
        this.m_2550255(c_9009409);
        return c_9009409;
    }

    public void m_6054394(ServerWorld serverWorld) {
        C_9009409<VillagerEntity> c_9009409 = this.m_2916169();
        c_9009409.m_2088611(serverWorld, this);
        this.f_0165905 = c_9009409.m_1093229();
        this.m_2550255(this.m_2916169());
    }

    private void m_2550255(C_9009409<VillagerEntity> c_9009409) {
        C_2686800 c_2686800 = this.m_4252004().m_9965113();
        float f = (float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
        if (this.isBaby()) {
            c_9009409.m_3544496(C_9566064.f_4061228);
            c_9009409.m_1288424(C_2900586.f_7763630, C_1478403.m_9859426(f));
        } else {
            c_9009409.m_3544496(C_9566064.f_9954194);
            c_9009409.m_5551967(C_2900586.f_7235195, C_1478403.m_0326416(c_2686800, f), ImmutableSet.of(Pair.of(C_9625670.f_0201124, C_6869777.f_0436064)));
        }

        c_9009409.m_1288424(C_2900586.f_7588719, C_1478403.m_8944088(c_2686800, f));
        c_9009409.m_5551967(C_2900586.f_2920290, C_1478403.m_4881908(c_2686800, f), ImmutableSet.of(Pair.of(C_9625670.f_0223361, C_6869777.f_0436064)));
        c_9009409.m_1288424(C_2900586.f_1089227, C_1478403.m_9776372(c_2686800, f));
        c_9009409.m_1288424(C_2900586.f_9760839, C_1478403.m_1617855(c_2686800, f));
        c_9009409.m_1288424(C_2900586.f_5347650, C_1478403.m_0245769(c_2686800, f));
        c_9009409.m_1288424(C_2900586.f_3907432, C_1478403.m_4686340(c_2686800, f));
        c_9009409.m_1288424(C_2900586.f_1879907, C_1478403.m_5570386(c_2686800, f));
        c_9009409.m_1288424(C_2900586.f_7977071, C_1478403.m_3970372(c_2686800, f));
        c_9009409.m_8537946(ImmutableSet.of(C_2900586.f_7588719));
        c_9009409.m_3814462(C_2900586.f_9760839);
        c_9009409.m_1050966(C_2900586.f_9760839);
        c_9009409.m_6065326(this.world.getTimeOfDay(), this.world.getTime());
    }

    @Override
    protected void onGrowUp() {
        super.onGrowUp();
        if (this.world instanceof ServerWorld) {
            this.m_6054394((ServerWorld)this.world);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(48.0);
    }

    @Override
    protected void mobAiTick() {
        this.world.m_6826177().push("brain");
        this.m_2916169().m_6177595((ServerWorld)this.world, this);
        this.world.m_6826177().pop();
        if (!this.m_5865958() && this.f_9925050 > 0) {
            this.f_9925050--;
            if (this.f_9925050 <= 0) {
                if (this.f_0329776) {
                    this.m_8823794();
                    this.f_0329776 = false;
                }

                this.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 0));
            }
        }

        if (this.f_2426465 != null && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).m_5683213(C_0999955.f_1656473, this.f_2426465, this);
            this.world.doEntityEvent(this, (byte)14);
            this.f_2426465 = null;
        }

        if (!this.isNoAi() && this.random.nextInt(100) == 0) {
            C_1227692 c_1227692 = ((ServerWorld)this.world).m_9692470(new BlockPos(this));
            if (c_1227692 != null && c_1227692.m_4055726() && !c_1227692.m_2915035()) {
                this.world.doEntityEvent(this, (byte)42);
            }
        }

        if (this.m_4252004().m_9965113() == C_2686800.f_1799754 && this.m_5865958()) {
            this.m_8465635();
        }

        super.mobAiTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.m_9097907() > 0) {
            this.m_8842365(this.m_9097907() - 1);
        }

        this.m_4154546();
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = itemStack.getItem() == Items.NAME_TAG;
        if (bl) {
            itemStack.interact(playerEntity, this, interactionHand);
            return true;
        }

        if (itemStack.getItem() == Items.VILLAGER_SPAWN_EGG || !this.isAlive() || this.m_5865958() || this.isSleeping()) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (this.isBaby()) {
            this.m_5835317();
            return super.interactMob(playerEntity, interactionHand);
        }

        boolean bl2 = this.getOffers().isEmpty();
        if (interactionHand == InteractionHand.MAIN_HAND) {
            if (bl2 && !this.world.isClient) {
                this.m_5835317();
            }

            playerEntity.incrementStat(Stats.TALKED_TO_VILLAGER);
        }

        if (bl2) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (!this.world.isClient && !this.f_3190629.isEmpty()) {
            this.m_9071118(playerEntity);
        }

        return true;
    }

    private void m_5835317() {
        this.m_8842365(40);
        if (!this.world.isClient()) {
            this.playSound(SoundEvents.ENTITY_VILLAGER_NO, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    private void m_9071118(PlayerEntity playerEntity) {
        this.m_2513949(playerEntity);
        this.setCustomer(playerEntity);
        this.m_2251918(playerEntity, this.getDisplayName(), this.m_4252004().m_2418892());
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity playerEntity) {
        boolean bl = this.getCustomer() != null && playerEntity == null;
        super.setCustomer(playerEntity);
        if (bl) {
            this.m_8465635();
        }
    }

    @Override
    protected void m_8465635() {
        super.m_8465635();
        this.m_1960236();
    }

    private void m_1960236() {
        for (TradeOffer tradeOffer : this.getOffers()) {
            tradeOffer.m_6511860();
        }
    }

    @Override
    public boolean m_9986568() {
        return true;
    }

    public void m_6377127() {
        this.m_8888878();

        for (TradeOffer tradeOffer : this.getOffers()) {
            tradeOffer.m_2240940();
        }

        if (this.m_4252004().m_9965113() == C_2686800.f_8752463) {
            this.m_1391650();
        }

        this.f_2179112 = this.world.getTime();
        this.f_8078774++;
    }

    private boolean m_1752445() {
        for (TradeOffer tradeOffer : this.getOffers()) {
            if (tradeOffer.isDisabled()) {
                return true;
            }
        }

        return false;
    }

    private boolean m_7114195() {
        return this.f_8078774 < 2 && this.world.getTime() > this.f_2179112 + 2400L;
    }

    public boolean m_7087546() {
        long l = this.f_2179112 + 12000L;
        boolean bl = this.world.getTime() > l;
        long m = this.world.getTimeOfDay();
        if (this.f_1111176 > 0L) {
            long n = this.f_1111176 / 24000L;
            long o = m / 24000L;
            bl |= o > n;
        }

        this.f_1111176 = m;
        if (bl) {
            this.m_0774498();
        }

        return this.m_7114195() && this.m_1752445();
    }

    private void m_4159227() {
        int i = 2 - this.f_8078774;
        if (i > 0) {
            for (TradeOffer tradeOffer : this.getOffers()) {
                tradeOffer.m_2240940();
            }
        }

        for (int j = 0; j < i; j++) {
            this.m_8888878();
        }
    }

    private void m_8888878() {
        for (TradeOffer tradeOffer : this.getOffers()) {
            tradeOffer.m_0791875();
        }
    }

    private void m_2513949(PlayerEntity playerEntity) {
        int i = this.m_0580909(playerEntity);
        if (i != 0) {
            for (TradeOffer tradeOffer : this.getOffers()) {
                tradeOffer.increaseMaxUses(-MathHelper.floor(i * tradeOffer.m_1473539()));
            }
        }

        if (playerEntity.hasStatusEffect(StatusEffects.f_2952921)) {
            StatusEffectInstance statusEffectInstance = playerEntity.getEffectInstance(StatusEffects.f_2952921);
            int j = statusEffectInstance.getAmplifier();

            for (TradeOffer tradeOffer2 : this.getOffers()) {
                double d = 0.3 + 0.0625 * j;
                int k = (int)Math.floor(d * tradeOffer2.getPrimaryPayment().getSize());
                tradeOffer2.increaseMaxUses(-Math.max(k, 1));
            }
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(VILLAGER_DATA, new C_8673367(C_7594746.f_6284939, C_2686800.f_1799754, 1));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.put("VillagerData", this.m_4252004().m_6809710(NbtOps.INSTANCE));
        nbtCompound.putByte("FoodLevel", this.f_4498778);
        nbtCompound.put("Gossips", this.f_9811297.m_8128284(NbtOps.INSTANCE).getValue());
        nbtCompound.putInt("Xp", this.f_5691135);
        nbtCompound.putLong("LastRestock", this.f_2179112);
        nbtCompound.putLong("LastGossipDecay", this.f_2657497);
        nbtCompound.putInt("RestocksToday", this.f_8078774);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("VillagerData", 10)) {
            this.setProfession(new C_8673367(new Dynamic<>(NbtOps.INSTANCE, nbtCompound.get("VillagerData"))));
        }

        if (nbtCompound.contains("Offers", 10)) {
            this.f_3190629 = new TradeOffers(nbtCompound.getCompound("Offers"));
        }

        if (nbtCompound.contains("FoodLevel", 1)) {
            this.f_4498778 = nbtCompound.getByte("FoodLevel");
        }

        NbtList nbtList = nbtCompound.getList("Gossips", 10);
        this.f_9811297.m_7944082(new Dynamic<>(NbtOps.INSTANCE, nbtList));
        if (nbtCompound.contains("Xp", 3)) {
            this.f_5691135 = nbtCompound.getInt("Xp");
        }

        this.f_2179112 = nbtCompound.getLong("LastRestock");
        this.f_2657497 = nbtCompound.getLong("LastGossipDecay");
        this.setCanPickupLoot(true);
        this.m_6054394((ServerWorld)this.world);
        this.f_8078774 = nbtCompound.getInt("RestocksToday");
    }

    @Override
    public boolean canDespawn(double d) {
        return false;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) {
            return null;
        } else {
            return this.m_5865958() ? SoundEvents.ENTITY_VILLAGER_TRADING : SoundEvents.ENTITY_VILLAGER_AMBIENT;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_VILLAGER_DEATH;
    }

    public void m_1514908() {
        SoundEvent soundEvent = this.m_4252004().m_9965113().m_6946054().m_7831171();
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    public void setProfession(C_8673367 c_8673367) {
        C_8673367 c_86733672 = this.m_4252004();
        if (c_86733672.m_9965113() != c_8673367.m_9965113()) {
            this.f_3190629 = null;
        }

        this.syncedData.set(VILLAGER_DATA, c_8673367);
    }

    @Override
    public C_8673367 m_4252004() {
        return this.syncedData.get(VILLAGER_DATA);
    }

    @Override
    protected void m_5390423(TradeOffer tradeOffer) {
        int i = 3 + this.random.nextInt(4);
        this.f_5691135 = this.f_5691135 + tradeOffer.m_6154218();
        this.f_2426465 = this.getCustomer();
        if (this.m_2310805()) {
            this.f_9925050 = 40;
            this.f_0329776 = true;
            i += 5;
        }

        if (tradeOffer.rewardXp()) {
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, i));
        }
    }

    @Override
    public void setAttacker(@Nullable LivingEntity livingEntity) {
        if (livingEntity != null && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).m_5683213(C_0999955.f_9335866, livingEntity, this);
            if (this.isAlive() && livingEntity instanceof PlayerEntity) {
                this.world.doEntityEvent(this, (byte)13);
            }
        }

        super.setAttacker(livingEntity);
    }

    @Override
    public void die(DamageSource damageSource) {
        Entity entity = damageSource.getAttacker();
        if (entity != null) {
            this.m_9955450(entity);
        }

        this.m_6232024(C_9625670.f_7187062);
        this.m_6232024(C_9625670.f_0201124);
        this.m_6232024(C_9625670.f_0223361);
        super.die(damageSource);
    }

    private void m_9955450(Entity entity) {
        if (this.world instanceof ServerWorld) {
            Optional<List<LivingEntity>> optional = this.f_0165905.m_4635818(C_9625670.f_7030087);
            if (optional.isPresent()) {
                ServerWorld serverWorld = (ServerWorld)this.world;
                optional.get()
                    .stream()
                    .filter(livingEntity -> livingEntity instanceof C_6360047)
                    .forEach(livingEntity -> serverWorld.m_5683213(C_0999955.f_6707180, entity, (C_6360047)livingEntity));
            }
        }
    }

    public void m_6232024(C_9625670<C_9000156> c_9625670) {
        if (this.world instanceof ServerWorld) {
            MinecraftServer minecraftServer = ((ServerWorld)this.world).getServer();
            this.f_0165905.m_4635818(c_9625670).ifPresent(c_9000156 -> {
                ServerWorld serverWorld = minecraftServer.getWorld(c_9000156.m_2762688());
                C_6863048 c_6863048 = serverWorld.m_4612032();
                Optional<C_4402181> optional = c_6863048.m_3584198(c_9000156.m_3536034());
                BiPredicate<VillagerEntity, C_4402181> biPredicate = f_2333469.get(c_9625670);
                if (optional.isPresent() && biPredicate.test(this, optional.get())) {
                    c_6863048.m_4606701(c_9000156.m_3536034());
                    C_2992739.m_7828356(serverWorld, c_9000156.m_3536034());
                }
            });
        }
    }

    public boolean m_5227295() {
        return this.f_4498778 + this.m_0636235() >= 12 && this.getBreedingAge() == 0;
    }

    private boolean m_8301671() {
        return this.f_4498778 < 12;
    }

    private void m_9203707() {
        if (this.m_8301671() && this.m_0636235() != 0) {
            for (int i = 0; i < this.m_7778622().getSize(); i++) {
                ItemStack itemStack = this.m_7778622().getItem(i);
                if (!itemStack.isEmpty()) {
                    Integer integer = f_7184195.get(itemStack.getItem());
                    if (integer != null) {
                        int j = itemStack.getSize();

                        for (int k = j; k > 0; k--) {
                            this.f_4498778 = (byte)(this.f_4498778 + integer);
                            this.m_7778622().removeItem(i, 1);
                            if (!this.m_8301671()) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    public int m_0580909(PlayerEntity playerEntity) {
        return this.f_9811297.m_1620421(playerEntity.getUuid(), c_1098427 -> true);
    }

    private void m_6737320(int i) {
        this.f_4498778 = (byte)(this.f_4498778 - i);
    }

    public void m_5946931() {
        this.m_9203707();
        this.m_6737320(12);
    }

    public void m_3484943(TradeOffers tradeOffers) {
        this.f_3190629 = tradeOffers;
    }

    private boolean m_2310805() {
        int i = this.m_4252004().m_2418892();
        return C_8673367.m_3986103(i) && this.f_5691135 >= C_8673367.m_1284589(i);
    }

    private void m_8823794() {
        this.setProfession(this.m_4252004().m_2962569(this.m_4252004().m_2418892() + 1));
        this.levelUp();
    }

    @Override
    public Text getDisplayName() {
        AbstractTeam abstractTeam = this.getTeam();
        Text text = this.getCustomName();
        if (text != null) {
            return Team.getMemberDisplayName(abstractTeam, text)
                .withStyle(style -> style.setHoverEvent(this.getHoverEvent()).setInsertion(this.getUuidString()));
        }

        C_2686800 c_2686800 = this.m_4252004().m_9965113();
        Text text2 = new TranslatableText(this.getType().getTranslationKey() + '.' + Registry.f_6709405.getKey(c_2686800).getPath())
            .withStyle(style -> style.setHoverEvent(this.getHoverEvent()).setInsertion(this.getUuidString()));
        if (abstractTeam != null) {
            text2.setFormatting(abstractTeam.getColor());
        }

        return text2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 12) {
            this.m_3282040(ParticleTypes.HEART);
        } else if (b == 13) {
            this.m_3282040(ParticleTypes.ANGRY_VILLAGER);
        } else if (b == 14) {
            this.m_3282040(ParticleTypes.HAPPY_VILLAGER);
        } else if (b == 42) {
            this.m_3282040(ParticleTypes.SPLASH);
        } else {
            super.doEvent(b);
        }
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (c_6558498 == C_6558498.f_5980952) {
            this.setProfession(this.m_4252004().m_7252422(C_2686800.f_1799754));
        }

        if (c_6558498 == C_6558498.f_5005073 || c_6558498 == C_6558498.f_4580564 || c_6558498 == C_6558498.f_3372839) {
            this.setProfession(this.m_4252004().m_1177841(C_7594746.m_9411193(worldAccess.getBiome(new BlockPos(this)))));
        }

        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }

    public VillagerEntity makeChild(PassiveEntity passiveEntity) {
        double d = this.random.nextDouble();
        C_7594746 c_7594746;
        if (d < 0.5) {
            c_7594746 = C_7594746.m_9411193(this.world.getBiome(new BlockPos(this)));
        } else if (d < 0.75) {
            c_7594746 = this.m_4252004().m_8333445();
        } else {
            c_7594746 = ((VillagerEntity)passiveEntity).m_4252004().m_8333445();
        }

        VillagerEntity villagerEntity = new VillagerEntity(EntityType.VILLAGER, this.world, c_7594746);
        villagerEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(villagerEntity)), C_6558498.f_5980952, null, null);
        return villagerEntity;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        WitchEntity witchEntity = EntityType.WITCH.create(this.world);
        witchEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
        witchEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(witchEntity)), C_6558498.f_8644224, null, null);
        witchEntity.setNoAi(this.isNoAi());
        if (this.m_4298313()) {
            witchEntity.setCustomName(this.getCustomName());
            witchEntity.setCustomNameVisible(this.isCustomNameVisible());
        }

        this.world.addEntity(witchEntity);
        this.remove();
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        Item item = itemStack.getItem();
        if (this.m_8443290(item)) {
            SimpleInventory simpleInventory = this.m_7778622();
            boolean bl = false;

            for (int i = 0; i < simpleInventory.getSize(); i++) {
                ItemStack itemStack2 = simpleInventory.getItem(i);
                if (itemStack2.isEmpty() || itemStack2.getItem() == item && itemStack2.getSize() < itemStack2.getMaxSize()) {
                    bl = true;
                    break;
                }
            }

            if (!bl) {
                return;
            }

            int j = simpleInventory.m_4472701(item);
            if (j == 256) {
                return;
            }

            if (j > 256) {
                simpleInventory.m_5623488(item, j - 256);
                return;
            }

            this.sendPickup(itemEntity, itemStack.getSize());
            ItemStack itemStack3 = simpleInventory.addItem(itemStack);
            if (itemStack3.isEmpty()) {
                itemEntity.remove();
            } else {
                itemStack.setSize(itemStack3.getSize());
            }
        }
    }

    public boolean m_8443290(Item item) {
        return f_3341293.contains(item) || this.m_4252004().m_9965113().m_8968595().contains(item);
    }

    public boolean wantsMoreFood() {
        return this.m_0636235() >= 24;
    }

    public boolean hasRoomForHarvest() {
        return this.m_0636235() < 12;
    }

    private int m_0636235() {
        SimpleInventory simpleInventory = this.m_7778622();
        return f_7184195.entrySet().stream().mapToInt(entry -> simpleInventory.m_4472701(entry.getKey()) * entry.getValue()).sum();
    }

    private void m_1391650() {
        SimpleInventory simpleInventory = this.m_7778622();
        int i = simpleInventory.m_4472701(Items.WHEAT);
        int j = i / 3;
        if (j != 0) {
            int k = j * 3;
            simpleInventory.m_5623488(Items.WHEAT, k);
            ItemStack itemStack = simpleInventory.addItem(new ItemStack(Items.BREAD, j));
            if (!itemStack.isEmpty()) {
                this.dropItem(itemStack, 0.5F);
            }
        }
    }

    public boolean m_6099376() {
        SimpleInventory simpleInventory = this.m_7778622();
        return simpleInventory.m_9715716(ImmutableSet.of(Items.WHEAT_SEEDS, Items.POTATO, Items.CARROT, Items.BEETROOT_SEEDS));
    }

    @Override
    protected void levelUp() {
        C_8673367 c_8673367 = this.m_4252004();
        Int2ObjectMap<C_3982444.C_6431897[]> int2ObjectMap = C_3982444.f_5072398.get(c_8673367.m_9965113());
        if (int2ObjectMap != null && !int2ObjectMap.isEmpty()) {
            C_3982444.C_6431897[] c_6431897s = int2ObjectMap.get(c_8673367.m_2418892());
            if (c_6431897s != null) {
                TradeOffers tradeOffers = this.getOffers();
                this.m_8130842(tradeOffers, c_6431897s, 2);
            }
        }
    }

    public void m_4258222(VillagerEntity villagerEntity, long l) {
        if ((l < this.f_0249612 || l >= this.f_0249612 + 1200L) && (l < villagerEntity.f_0249612 || l >= villagerEntity.f_0249612 + 1200L)) {
            this.f_9811297.m_4502223(villagerEntity.f_9811297, this.random, 10);
            this.f_0249612 = l;
            villagerEntity.f_0249612 = l;
            this.m_6840446(l, 5);
        }
    }

    private void m_4154546() {
        long l = this.world.getTime();
        if (this.f_2657497 == 0L) {
            this.f_2657497 = l;
        } else if (l >= this.f_2657497 + 24000L) {
            this.f_9811297.m_7189136();
            this.f_2657497 = l;
        }
    }

    public void m_6840446(long l, int i) {
        if (this.m_9205753(l)) {
            Box box = this.getShape().grown(10.0, 10.0, 10.0);
            List<VillagerEntity> list = this.world.m_8025410(VillagerEntity.class, box);
            List<VillagerEntity> list2 = list.stream().filter(villagerEntity -> villagerEntity.m_9205753(l)).limit(5L).collect(Collectors.toList());
            if (list2.size() >= i) {
                IronGolemEntity ironGolemEntity = this.m_2825782();
                if (ironGolemEntity != null) {
                    list.forEach(villagerEntity -> villagerEntity.m_1674032(l));
                }
            }
        }
    }

    private void m_1674032(long l) {
        this.f_0165905.m_4814735(C_9625670.f_2786363, l);
    }

    private boolean m_1808415(long l) {
        Optional<Long> optional = this.f_0165905.m_4635818(C_9625670.f_2786363);
        if (!optional.isPresent()) {
            return false;
        }

        Long long_ = optional.get();
        return l - long_ <= 600L;
    }

    public boolean m_9205753(long l) {
        C_8673367 c_8673367 = this.m_4252004();
        if (c_8673367.m_9965113() == C_2686800.f_1799754 || c_8673367.m_9965113() == C_2686800.f_8773640) {
            return false;
        } else {
            return !this.m_5608082(this.world.getTime()) ? false : !this.m_1808415(l);
        }
    }

    @Nullable
    private IronGolemEntity m_2825782() {
        BlockPos blockPos = new BlockPos(this);

        for (int i = 0; i < 10; i++) {
            double d = this.world.random.nextInt(16) - 8;
            double e = this.world.random.nextInt(16) - 8;
            double f = 6.0;

            for (int j = 0; j >= -12; j--) {
                BlockPos blockPos2 = blockPos.add(d, f + j, e);
                if ((this.world.getBlockState(blockPos2).isAir() || this.world.getBlockState(blockPos2).getMaterial().isLiquid())
                    && this.world.getBlockState(blockPos2.down()).getMaterial().isSolidBlocking()) {
                    f += j;
                    break;
                }
            }

            BlockPos blockPos3 = blockPos.add(d, f, e);
            IronGolemEntity ironGolemEntity = EntityType.IRON_GOLEM.m_9068353(this.world, null, null, null, blockPos3, C_6558498.f_2828750, false, false);
            if (ironGolemEntity != null) {
                if (ironGolemEntity.canSpawn(this.world, C_6558498.f_2828750) && ironGolemEntity.isUnobstructed(this.world)) {
                    this.world.addEntity(ironGolemEntity);
                    return ironGolemEntity;
                }

                ironGolemEntity.remove();
            }
        }

        return null;
    }

    @Override
    public void m_8071875(C_0999955 c_0999955, Entity entity) {
        if (c_0999955 == C_0999955.f_1820506) {
            this.f_9811297.m_4385597(entity.getUuid(), C_1098427.f_4619249, 20);
            this.f_9811297.m_4385597(entity.getUuid(), C_1098427.f_2950877, 25);
        } else if (c_0999955 == C_0999955.f_1656473) {
            this.f_9811297.m_4385597(entity.getUuid(), C_1098427.f_3871531, 2);
        } else if (c_0999955 == C_0999955.f_9335866) {
            this.f_9811297.m_4385597(entity.getUuid(), C_1098427.f_5678645, 25);
        } else if (c_0999955 == C_0999955.f_6707180) {
            this.f_9811297.m_4385597(entity.getUuid(), C_1098427.f_5045218, 25);
        }
    }

    @Override
    public int m_3942395() {
        return this.f_5691135;
    }

    public void m_1304220(int i) {
        this.f_5691135 = i;
    }

    private void m_0774498() {
        this.m_4159227();
        this.f_8078774 = 0;
    }

    public C_6595028 m_4936106() {
        return this.f_9811297;
    }

    public void m_7856005(NbtElement nbtElement) {
        this.f_9811297.m_7944082(new Dynamic<>(NbtOps.INSTANCE, nbtElement));
    }

    @Override
    protected void m_8279466() {
        super.m_8279466();
        C_2992739.m_0821730(this);
    }

    @Override
    public void startSleeping(BlockPos blockPos) {
        super.startSleeping(blockPos);
        this.f_0165905.m_4814735(C_9625670.f_5186858, C_9463392.m_4013442(this.world.getTime()));
    }

    private boolean m_5608082(long l) {
        Optional<C_9463392> optional = this.f_0165905.m_4635818(C_9625670.f_5186858);
        Optional<C_9463392> optional2 = this.f_0165905.m_4635818(C_9625670.f_5773798);
        return optional.isPresent() && optional2.isPresent() ? l - optional.get().m_1237344() < 24000L && l - optional2.get().m_1237344() < 36000L : false;
    }
}

