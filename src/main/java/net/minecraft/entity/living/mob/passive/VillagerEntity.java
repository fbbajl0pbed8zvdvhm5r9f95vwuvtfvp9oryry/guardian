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
import net.minecraft.unmapped.C_03262695;
import net.minecraft.unmapped.C_08779115;
import net.minecraft.unmapped.C_09561300;
import net.minecraft.unmapped.C_10635490;
import net.minecraft.unmapped.C_12106340;
import net.minecraft.unmapped.C_15205734;
import net.minecraft.unmapped.C_21963375;
import net.minecraft.unmapped.C_29700699;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_34806117;
import net.minecraft.unmapped.C_35862624;
import net.minecraft.unmapped.C_39532271;
import net.minecraft.unmapped.C_42064137;
import net.minecraft.unmapped.C_48784713;
import net.minecraft.unmapped.C_49935367;
import net.minecraft.unmapped.C_51222497;
import net.minecraft.unmapped.C_56505508;
import net.minecraft.unmapped.C_56668520;
import net.minecraft.unmapped.C_58640458;
import net.minecraft.unmapped.C_63389796;
import net.minecraft.unmapped.C_64984079;
import net.minecraft.unmapped.C_72847347;
import net.minecraft.unmapped.C_79834421;
import net.minecraft.unmapped.C_94545702;
import net.minecraft.unmapped.C_99937716;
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

public class VillagerEntity extends C_35862624 implements C_34806117, C_79834421 {
    private static final DataAttribute<C_56505508> VILLAGER_DATA = SyncedData.registerSerializer(VillagerEntity.class, DataSerializers.f_86631518);
    public static final Map<Item, Integer> f_58917746 = ImmutableMap.of(Items.BREAD, 4, Items.POTATO, 1, Items.CARROT, 1, Items.BEETROOT, 1);
    private static final Set<Item> f_78490414 = ImmutableSet.of(
        Items.BREAD, Items.POTATO, Items.CARROT, Items.WHEAT, Items.WHEAT_SEEDS, Items.BEETROOT, Items.BEETROOT_SEEDS
    );
    private int f_16266972;
    private boolean f_71006018;
    @Nullable
    private PlayerEntity f_48590416;
    private byte f_34547155;
    private final C_09561300 f_26686061 = new C_09561300();
    private long f_00488915;
    private long f_05488420;
    private int f_89028152;
    private long f_58765511;
    private int f_06359014;
    private long f_26574933;
    private static final ImmutableList<C_72847347<?>> f_46581640 = ImmutableList.of(
        C_72847347.HOME,
        C_72847347.JOB_SITE,
        C_72847347.MEETING_POINT,
        C_72847347.MOBS,
        C_72847347.VISIBLE_MOBS,
        C_72847347.VISIBLE_VILLAGER_BABIES,
        C_72847347.NEAREST_PLAYERS,
        C_72847347.NEAREST_VISIBLE_PLAYER,
        C_72847347.WALK_TARGET,
        C_72847347.LOOK_TARGET,
        C_72847347.INTERACTION_TARGET,
        C_72847347.BREED_TARGET,
        C_72847347.PATH,
        C_72847347.INTERACTABLE_DOORS,
        C_72847347.OPENED_DOORS,
        C_72847347.NEAREST_BED,
        C_72847347.HURT_BY,
        C_72847347.HURT_BY_ENTITY,
        C_72847347.NEAREST_HOSTILE,
        C_72847347.SECONDARY_JOB_SITE,
        C_72847347.HIDING_PLACE,
        C_72847347.HEARD_BELL_TIME,
        C_72847347.CANT_REACH_WALK_TARGET_SINCE,
        C_72847347.LAST_SLEPT,
        C_72847347.LAST_WORKED_AT_POI,
        C_72847347.GOLEM_LAST_SEEN_TIME
    );
    private static final ImmutableList<C_42064137<? extends C_49935367<? super VillagerEntity>>> f_40805822 = ImmutableList.of(
        C_42064137.f_38861799,
        C_42064137.f_87509394,
        C_42064137.f_65892089,
        C_42064137.f_09208798,
        C_42064137.f_71440091,
        C_42064137.f_26556988,
        C_42064137.f_24591280,
        C_42064137.f_08952267,
        C_42064137.f_57914089
    );
    public static final Map<C_72847347<C_64984079>, BiPredicate<VillagerEntity, C_99937716>> f_05482033 = ImmutableMap.of(
        C_72847347.HOME,
        (villagerEntity, c_99937716) -> c_99937716 == C_99937716.HOME,
        C_72847347.JOB_SITE,
        (villagerEntity, c_99937716) -> villagerEntity.m_18826860().m_90064816().m_64651906() == c_99937716,
        C_72847347.MEETING_POINT,
        (villagerEntity, c_99937716) -> c_99937716 == C_99937716.MEETING
    );

    public VillagerEntity(EntityType<? extends VillagerEntity> entityType, World world) {
        this(entityType, world, C_21963375.PLAINS);
    }

    public VillagerEntity(EntityType<? extends VillagerEntity> entityType, World world, C_21963375 c_21963375) {
        super(entityType, world);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        this.getNavigation().setCanFloat(true);
        this.setCanPickupLoot(true);
        this.setProfession(this.m_18826860().m_58774715(c_21963375).m_68879866(C_12106340.NONE));
        this.f_97351903 = this.m_00351985(new Dynamic<>(NbtOps.INSTANCE, new NbtCompound()));
    }

    @Override
    public C_51222497<VillagerEntity> m_14073201() {
        return (C_51222497<VillagerEntity>)super.m_14073201();
    }

    @Override
    protected C_51222497<?> m_00351985(Dynamic<?> dynamic) {
        C_51222497<VillagerEntity> c_51222497 = new C_51222497<>(f_46581640, f_40805822, dynamic);
        this.m_61163917(c_51222497);
        return c_51222497;
    }

    public void m_81978877(ServerWorld serverWorld) {
        C_51222497<VillagerEntity> c_51222497 = this.m_14073201();
        c_51222497.m_95104532(serverWorld, this);
        this.f_97351903 = c_51222497.m_34566159();
        this.m_61163917(this.m_14073201());
    }

    private void m_61163917(C_51222497<VillagerEntity> c_51222497) {
        C_12106340 c_12106340 = this.m_18826860().m_90064816();
        float f = (float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
        if (this.isBaby()) {
            c_51222497.m_18222571(C_03262695.f_98201099);
            c_51222497.m_10747250(C_39532271.PLAY, C_48784713.m_69536976(f));
        } else {
            c_51222497.m_18222571(C_03262695.f_29284085);
            c_51222497.m_98448079(
                C_39532271.WORK, C_48784713.m_81037304(c_12106340, f), ImmutableSet.of(Pair.of(C_72847347.JOB_SITE, C_10635490.VALUE_PRESENT))
            );
        }

        c_51222497.m_10747250(C_39532271.CORE, C_48784713.m_56970261(c_12106340, f));
        c_51222497.m_98448079(
            C_39532271.MEET, C_48784713.m_32727224(c_12106340, f), ImmutableSet.of(Pair.of(C_72847347.MEETING_POINT, C_10635490.VALUE_PRESENT))
        );
        c_51222497.m_10747250(C_39532271.REST, C_48784713.m_26060570(c_12106340, f));
        c_51222497.m_10747250(C_39532271.IDLE, C_48784713.m_66036259(c_12106340, f));
        c_51222497.m_10747250(C_39532271.PANIC, C_48784713.m_73287206(c_12106340, f));
        c_51222497.m_10747250(C_39532271.PRE_RAID, C_48784713.m_03832502(c_12106340, f));
        c_51222497.m_10747250(C_39532271.RAID, C_48784713.m_51688403(c_12106340, f));
        c_51222497.m_10747250(C_39532271.HIDE, C_48784713.m_75798501(c_12106340, f));
        c_51222497.m_47439859(ImmutableSet.of(C_39532271.CORE));
        c_51222497.m_49923402(C_39532271.IDLE);
        c_51222497.m_21673066(C_39532271.IDLE);
        c_51222497.m_06915433(this.world.getTimeOfDay(), this.world.getTime());
    }

    @Override
    protected void onGrowUp() {
        super.onGrowUp();
        if (this.world instanceof ServerWorld) {
            this.m_81978877((ServerWorld)this.world);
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
        this.world.m_29372137().push("brain");
        this.m_14073201().m_11396959((ServerWorld)this.world, this);
        this.world.m_29372137().pop();
        if (!this.m_19893999() && this.f_16266972 > 0) {
            this.f_16266972--;
            if (this.f_16266972 <= 0) {
                if (this.f_71006018) {
                    this.m_94559253();
                    this.f_71006018 = false;
                }

                this.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 0));
            }
        }

        if (this.f_48590416 != null && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).m_13262732(C_29700699.TRADE, this.f_48590416, this);
            this.world.doEntityEvent(this, (byte)14);
            this.f_48590416 = null;
        }

        if (!this.isNoAi() && this.random.nextInt(100) == 0) {
            C_08779115 c_08779115 = ((ServerWorld)this.world).m_94621343(new BlockPos(this));
            if (c_08779115 != null && c_08779115.m_91540410() && !c_08779115.m_28392676()) {
                this.world.doEntityEvent(this, (byte)42);
            }
        }

        if (this.m_18826860().m_90064816() == C_12106340.NONE && this.m_19893999()) {
            this.m_29193269();
        }

        super.mobAiTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.m_14931057() > 0) {
            this.m_82100406(this.m_14931057() - 1);
        }

        this.m_57610113();
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = itemStack.getItem() == Items.NAME_TAG;
        if (bl) {
            itemStack.interact(playerEntity, this, interactionHand);
            return true;
        }

        if (itemStack.getItem() == Items.VILLAGER_SPAWN_EGG || !this.isAlive() || this.m_19893999() || this.isSleeping()) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (this.isBaby()) {
            this.m_66934348();
            return super.interactMob(playerEntity, interactionHand);
        }

        boolean bl2 = this.getOffers().isEmpty();
        if (interactionHand == InteractionHand.MAIN_HAND) {
            if (bl2 && !this.world.isClient) {
                this.m_66934348();
            }

            playerEntity.incrementStat(Stats.TALKED_TO_VILLAGER);
        }

        if (bl2) {
            return super.interactMob(playerEntity, interactionHand);
        }

        if (!this.world.isClient && !this.f_05653971.isEmpty()) {
            this.m_06603437(playerEntity);
        }

        return true;
    }

    private void m_66934348() {
        this.m_82100406(40);
        if (!this.world.isClient()) {
            this.playSound(SoundEvents.ENTITY_VILLAGER_NO, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    private void m_06603437(PlayerEntity playerEntity) {
        this.m_04263066(playerEntity);
        this.setCustomer(playerEntity);
        this.m_52922416(playerEntity, this.getDisplayName(), this.m_18826860().m_10860073());
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity playerEntity) {
        boolean bl = this.getCustomer() != null && playerEntity == null;
        super.setCustomer(playerEntity);
        if (bl) {
            this.m_29193269();
        }
    }

    @Override
    protected void m_29193269() {
        super.m_29193269();
        this.m_86349085();
    }

    private void m_86349085() {
        for (TradeOffer tradeOffer : this.getOffers()) {
            tradeOffer.m_15782594();
        }
    }

    @Override
    public boolean m_31302445() {
        return true;
    }

    public void m_24026368() {
        this.m_78926533();

        for (TradeOffer tradeOffer : this.getOffers()) {
            tradeOffer.m_93071611();
        }

        if (this.m_18826860().m_90064816() == C_12106340.FARMER) {
            this.m_30035884();
        }

        this.f_58765511 = this.world.getTime();
        this.f_06359014++;
    }

    private boolean m_25233793() {
        for (TradeOffer tradeOffer : this.getOffers()) {
            if (tradeOffer.isDisabled()) {
                return true;
            }
        }

        return false;
    }

    private boolean m_39428524() {
        return this.f_06359014 < 2 && this.world.getTime() > this.f_58765511 + 2400L;
    }

    public boolean m_88931703() {
        long l = this.f_58765511 + 12000L;
        boolean bl = this.world.getTime() > l;
        long m = this.world.getTimeOfDay();
        if (this.f_26574933 > 0L) {
            long n = this.f_26574933 / 24000L;
            long o = m / 24000L;
            bl |= o > n;
        }

        this.f_26574933 = m;
        if (bl) {
            this.m_49783355();
        }

        return this.m_39428524() && this.m_25233793();
    }

    private void m_04370943() {
        int i = 2 - this.f_06359014;
        if (i > 0) {
            for (TradeOffer tradeOffer : this.getOffers()) {
                tradeOffer.m_93071611();
            }
        }

        for (int j = 0; j < i; j++) {
            this.m_78926533();
        }
    }

    private void m_78926533() {
        for (TradeOffer tradeOffer : this.getOffers()) {
            tradeOffer.m_64086097();
        }
    }

    private void m_04263066(PlayerEntity playerEntity) {
        int i = this.m_65722585(playerEntity);
        if (i != 0) {
            for (TradeOffer tradeOffer : this.getOffers()) {
                tradeOffer.increaseMaxUses(-MathHelper.floor(i * tradeOffer.m_95281353()));
            }
        }

        if (playerEntity.hasStatusEffect(StatusEffects.HERO_OF_THE_VILLAGE)) {
            StatusEffectInstance statusEffectInstance = playerEntity.getEffectInstance(StatusEffects.HERO_OF_THE_VILLAGE);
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
        this.syncedData.register(VILLAGER_DATA, new C_56505508(C_21963375.PLAINS, C_12106340.NONE, 1));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.put("VillagerData", this.m_18826860().m_87239259(NbtOps.INSTANCE));
        nbtCompound.putByte("FoodLevel", this.f_34547155);
        nbtCompound.put("Gossips", this.f_26686061.m_21699756(NbtOps.INSTANCE).getValue());
        nbtCompound.putInt("Xp", this.f_89028152);
        nbtCompound.putLong("LastRestock", this.f_58765511);
        nbtCompound.putLong("LastGossipDecay", this.f_05488420);
        nbtCompound.putInt("RestocksToday", this.f_06359014);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("VillagerData", 10)) {
            this.setProfession(new C_56505508(new Dynamic<>(NbtOps.INSTANCE, nbtCompound.get("VillagerData"))));
        }

        if (nbtCompound.contains("Offers", 10)) {
            this.f_05653971 = new TradeOffers(nbtCompound.getCompound("Offers"));
        }

        if (nbtCompound.contains("FoodLevel", 1)) {
            this.f_34547155 = nbtCompound.getByte("FoodLevel");
        }

        NbtList nbtList = nbtCompound.getList("Gossips", 10);
        this.f_26686061.m_11710197(new Dynamic<>(NbtOps.INSTANCE, nbtList));
        if (nbtCompound.contains("Xp", 3)) {
            this.f_89028152 = nbtCompound.getInt("Xp");
        }

        this.f_58765511 = nbtCompound.getLong("LastRestock");
        this.f_05488420 = nbtCompound.getLong("LastGossipDecay");
        this.setCanPickupLoot(true);
        this.m_81978877((ServerWorld)this.world);
        this.f_06359014 = nbtCompound.getInt("RestocksToday");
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
            return this.m_19893999() ? SoundEvents.ENTITY_VILLAGER_TRADING : SoundEvents.ENTITY_VILLAGER_AMBIENT;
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

    public void m_02230648() {
        SoundEvent soundEvent = this.m_18826860().m_90064816().m_64651906().m_59838534();
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    public void setProfession(C_56505508 c_56505508) {
        C_56505508 c_565055082 = this.m_18826860();
        if (c_565055082.m_90064816() != c_56505508.m_90064816()) {
            this.f_05653971 = null;
        }

        this.syncedData.set(VILLAGER_DATA, c_56505508);
    }

    @Override
    public C_56505508 m_18826860() {
        return this.syncedData.get(VILLAGER_DATA);
    }

    @Override
    protected void m_62013224(TradeOffer tradeOffer) {
        int i = 3 + this.random.nextInt(4);
        this.f_89028152 = this.f_89028152 + tradeOffer.m_38277586();
        this.f_48590416 = this.getCustomer();
        if (this.m_34060463()) {
            this.f_16266972 = 40;
            this.f_71006018 = true;
            i += 5;
        }

        if (tradeOffer.rewardXp()) {
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, i));
        }
    }

    @Override
    public void setAttacker(@Nullable LivingEntity livingEntity) {
        if (livingEntity != null && this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).m_13262732(C_29700699.VILLAGER_HURT, livingEntity, this);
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
            this.m_62314282(entity);
        }

        this.m_68296443(C_72847347.HOME);
        this.m_68296443(C_72847347.JOB_SITE);
        this.m_68296443(C_72847347.MEETING_POINT);
        super.die(damageSource);
    }

    private void m_62314282(Entity entity) {
        if (this.world instanceof ServerWorld) {
            Optional<List<LivingEntity>> optional = this.f_97351903.m_82945195(C_72847347.VISIBLE_MOBS);
            if (optional.isPresent()) {
                ServerWorld serverWorld = (ServerWorld)this.world;
                optional.get()
                    .stream()
                    .filter(livingEntity -> livingEntity instanceof C_34806117)
                    .forEach(livingEntity -> serverWorld.m_13262732(C_29700699.VILLAGER_KILLED, entity, (C_34806117)livingEntity));
            }
        }
    }

    public void m_68296443(C_72847347<C_64984079> c_72847347) {
        if (this.world instanceof ServerWorld) {
            MinecraftServer minecraftServer = ((ServerWorld)this.world).getServer();
            this.f_97351903.m_82945195(c_72847347).ifPresent(c_64984079 -> {
                ServerWorld serverWorld = minecraftServer.getWorld(c_64984079.m_23827134());
                C_94545702 c_94545702 = serverWorld.m_57890485();
                Optional<C_99937716> optional = c_94545702.m_45447779(c_64984079.m_98408279());
                BiPredicate<VillagerEntity, C_99937716> biPredicate = f_05482033.get(c_72847347);
                if (optional.isPresent() && biPredicate.test(this, optional.get())) {
                    c_94545702.m_06617955(c_64984079.m_98408279());
                    C_58640458.m_13188001(serverWorld, c_64984079.m_98408279());
                }
            });
        }
    }

    public boolean m_88209898() {
        return this.f_34547155 + this.m_45590905() >= 12 && this.getBreedingAge() == 0;
    }

    private boolean m_21123968() {
        return this.f_34547155 < 12;
    }

    private void m_37421382() {
        if (this.m_21123968() && this.m_45590905() != 0) {
            for (int i = 0; i < this.m_64947042().getSize(); i++) {
                ItemStack itemStack = this.m_64947042().getItem(i);
                if (!itemStack.isEmpty()) {
                    Integer integer = f_58917746.get(itemStack.getItem());
                    if (integer != null) {
                        int j = itemStack.getSize();

                        for (int k = j; k > 0; k--) {
                            this.f_34547155 = (byte)(this.f_34547155 + integer);
                            this.m_64947042().removeItem(i, 1);
                            if (!this.m_21123968()) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    public int m_65722585(PlayerEntity playerEntity) {
        return this.f_26686061.m_81941611(playerEntity.getUuid(), c_63389796 -> true);
    }

    private void m_13271937(int i) {
        this.f_34547155 = (byte)(this.f_34547155 - i);
    }

    public void m_24933337() {
        this.m_37421382();
        this.m_13271937(12);
    }

    public void m_12349712(TradeOffers tradeOffers) {
        this.f_05653971 = tradeOffers;
    }

    private boolean m_34060463() {
        int i = this.m_18826860().m_10860073();
        return C_56505508.m_47168661(i) && this.f_89028152 >= C_56505508.m_24207026(i);
    }

    private void m_94559253() {
        this.setProfession(this.m_18826860().m_78068933(this.m_18826860().m_10860073() + 1));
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

        C_12106340 c_12106340 = this.m_18826860().m_90064816();
        Text text2 = new TranslatableText(this.getType().getTranslationKey() + '.' + Registry.VILLAGER_PROFESSION.getKey(c_12106340).getPath())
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
            this.m_91487542(ParticleTypes.HEART);
        } else if (b == 13) {
            this.m_91487542(ParticleTypes.ANGRY_VILLAGER);
        } else if (b == 14) {
            this.m_91487542(ParticleTypes.HAPPY_VILLAGER);
        } else if (b == 42) {
            this.m_91487542(ParticleTypes.SPLASH);
        } else {
            super.doEvent(b);
        }
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (c_31453009 == C_31453009.BREEDING) {
            this.setProfession(this.m_18826860().m_68879866(C_12106340.NONE));
        }

        if (c_31453009 == C_31453009.COMMAND || c_31453009 == C_31453009.SPAWN_EGG || c_31453009 == C_31453009.SPAWNER) {
            this.setProfession(this.m_18826860().m_58774715(C_21963375.m_63439179(worldAccess.getBiome(new BlockPos(this)))));
        }

        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    public VillagerEntity makeChild(PassiveEntity passiveEntity) {
        double d = this.random.nextDouble();
        C_21963375 c_21963375;
        if (d < 0.5) {
            c_21963375 = C_21963375.m_63439179(this.world.getBiome(new BlockPos(this)));
        } else if (d < 0.75) {
            c_21963375 = this.m_18826860().m_46248067();
        } else {
            c_21963375 = ((VillagerEntity)passiveEntity).m_18826860().m_46248067();
        }

        VillagerEntity villagerEntity = new VillagerEntity(EntityType.VILLAGER, this.world, c_21963375);
        villagerEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(villagerEntity)), C_31453009.BREEDING, null, null);
        return villagerEntity;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        WitchEntity witchEntity = EntityType.WITCH.create(this.world);
        witchEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, this.pitch);
        witchEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(witchEntity)), C_31453009.CONVERSION, null, null);
        witchEntity.setNoAi(this.isNoAi());
        if (this.m_60429993()) {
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
        if (this.m_69471694(item)) {
            SimpleInventory simpleInventory = this.m_64947042();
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

            int j = simpleInventory.m_71554186(item);
            if (j == 256) {
                return;
            }

            if (j > 256) {
                simpleInventory.m_23664284(item, j - 256);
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

    public boolean m_69471694(Item item) {
        return f_78490414.contains(item) || this.m_18826860().m_90064816().m_74806685().contains(item);
    }

    public boolean wantsMoreFood() {
        return this.m_45590905() >= 24;
    }

    public boolean hasRoomForHarvest() {
        return this.m_45590905() < 12;
    }

    private int m_45590905() {
        SimpleInventory simpleInventory = this.m_64947042();
        return f_58917746.entrySet().stream().mapToInt(entry -> simpleInventory.m_71554186(entry.getKey()) * entry.getValue()).sum();
    }

    private void m_30035884() {
        SimpleInventory simpleInventory = this.m_64947042();
        int i = simpleInventory.m_71554186(Items.WHEAT);
        int j = i / 3;
        if (j != 0) {
            int k = j * 3;
            simpleInventory.m_23664284(Items.WHEAT, k);
            ItemStack itemStack = simpleInventory.addItem(new ItemStack(Items.BREAD, j));
            if (!itemStack.isEmpty()) {
                this.dropItem(itemStack, 0.5F);
            }
        }
    }

    public boolean m_48383655() {
        SimpleInventory simpleInventory = this.m_64947042();
        return simpleInventory.m_87163524(ImmutableSet.of(Items.WHEAT_SEEDS, Items.POTATO, Items.CARROT, Items.BEETROOT_SEEDS));
    }

    @Override
    protected void levelUp() {
        C_56505508 c_56505508 = this.m_18826860();
        Int2ObjectMap<C_15205734.C_45502249[]> int2ObjectMap = C_15205734.f_63549160.get(c_56505508.m_90064816());
        if (int2ObjectMap != null && !int2ObjectMap.isEmpty()) {
            C_15205734.C_45502249[] c_45502249s = int2ObjectMap.get(c_56505508.m_10860073());
            if (c_45502249s != null) {
                TradeOffers tradeOffers = this.getOffers();
                this.m_83547624(tradeOffers, c_45502249s, 2);
            }
        }
    }

    public void m_67795120(VillagerEntity villagerEntity, long l) {
        if ((l < this.f_00488915 || l >= this.f_00488915 + 1200L) && (l < villagerEntity.f_00488915 || l >= villagerEntity.f_00488915 + 1200L)) {
            this.f_26686061.m_21250944(villagerEntity.f_26686061, this.random, 10);
            this.f_00488915 = l;
            villagerEntity.f_00488915 = l;
            this.m_94529002(l, 5);
        }
    }

    private void m_57610113() {
        long l = this.world.getTime();
        if (this.f_05488420 == 0L) {
            this.f_05488420 = l;
        } else if (l >= this.f_05488420 + 24000L) {
            this.f_26686061.m_86584727();
            this.f_05488420 = l;
        }
    }

    public void m_94529002(long l, int i) {
        if (this.m_57876953(l)) {
            Box box = this.getShape().grown(10.0, 10.0, 10.0);
            List<VillagerEntity> list = this.world.m_64906942(VillagerEntity.class, box);
            List<VillagerEntity> list2 = list.stream().filter(villagerEntity -> villagerEntity.m_57876953(l)).limit(5L).collect(Collectors.toList());
            if (list2.size() >= i) {
                IronGolemEntity ironGolemEntity = this.m_85143109();
                if (ironGolemEntity != null) {
                    list.forEach(villagerEntity -> villagerEntity.m_68064932(l));
                }
            }
        }
    }

    private void m_68064932(long l) {
        this.f_97351903.m_67864849(C_72847347.GOLEM_LAST_SEEN_TIME, l);
    }

    private boolean m_58766463(long l) {
        Optional<Long> optional = this.f_97351903.m_82945195(C_72847347.GOLEM_LAST_SEEN_TIME);
        if (!optional.isPresent()) {
            return false;
        }

        Long long_ = optional.get();
        return l - long_ <= 600L;
    }

    public boolean m_57876953(long l) {
        C_56505508 c_56505508 = this.m_18826860();
        if (c_56505508.m_90064816() == C_12106340.NONE || c_56505508.m_90064816() == C_12106340.NITWIT) {
            return false;
        } else {
            return !this.m_27869853(this.world.getTime()) ? false : !this.m_58766463(l);
        }
    }

    @Nullable
    private IronGolemEntity m_85143109() {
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
            IronGolemEntity ironGolemEntity = EntityType.IRON_GOLEM.m_17763122(this.world, null, null, null, blockPos3, C_31453009.MOB_SUMMONED, false, false);
            if (ironGolemEntity != null) {
                if (ironGolemEntity.canSpawn(this.world, C_31453009.MOB_SUMMONED) && ironGolemEntity.isUnobstructed(this.world)) {
                    this.world.addEntity(ironGolemEntity);
                    return ironGolemEntity;
                }

                ironGolemEntity.remove();
            }
        }

        return null;
    }

    @Override
    public void m_65364233(C_29700699 c_29700699, Entity entity) {
        if (c_29700699 == C_29700699.ZOMBIE_VILLAGER_CURED) {
            this.f_26686061.m_03191078(entity.getUuid(), C_63389796.MAJOR_POSITIVE, 20);
            this.f_26686061.m_03191078(entity.getUuid(), C_63389796.MINOR_POSITIVE, 25);
        } else if (c_29700699 == C_29700699.TRADE) {
            this.f_26686061.m_03191078(entity.getUuid(), C_63389796.TRADING, 2);
        } else if (c_29700699 == C_29700699.VILLAGER_HURT) {
            this.f_26686061.m_03191078(entity.getUuid(), C_63389796.MINOR_NEGATIVE, 25);
        } else if (c_29700699 == C_29700699.VILLAGER_KILLED) {
            this.f_26686061.m_03191078(entity.getUuid(), C_63389796.MAJOR_NEGATIVE, 25);
        }
    }

    @Override
    public int m_34899738() {
        return this.f_89028152;
    }

    public void m_10473145(int i) {
        this.f_89028152 = i;
    }

    private void m_49783355() {
        this.m_04370943();
        this.f_06359014 = 0;
    }

    public C_09561300 m_74397982() {
        return this.f_26686061;
    }

    public void m_09473800(NbtElement nbtElement) {
        this.f_26686061.m_11710197(new Dynamic<>(NbtOps.INSTANCE, nbtElement));
    }

    @Override
    protected void m_31807008() {
        super.m_31807008();
        C_58640458.m_53471009(this);
    }

    @Override
    public void startSleeping(BlockPos blockPos) {
        super.startSleeping(blockPos);
        this.f_97351903.m_67864849(C_72847347.LAST_SLEPT, C_56668520.m_03540289(this.world.getTime()));
    }

    private boolean m_27869853(long l) {
        Optional<C_56668520> optional = this.f_97351903.m_82945195(C_72847347.LAST_SLEPT);
        Optional<C_56668520> optional2 = this.f_97351903.m_82945195(C_72847347.LAST_WORKED_AT_POI);
        return optional.isPresent() && optional2.isPresent() ? l - optional.get().m_45096073() < 24000L && l - optional2.get().m_45096073() < 36000L : false;
    }
}

