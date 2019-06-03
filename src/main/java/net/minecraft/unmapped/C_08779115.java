package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerBossEvent;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.chunk.HeightMap;

public class C_08779115 {
    private static final TranslatableText f_67463092 = new TranslatableText("event.minecraft.raid");
    private static final TranslatableText f_12679364 = new TranslatableText("event.minecraft.raid.victory");
    private static final TranslatableText f_69321139 = new TranslatableText("event.minecraft.raid.defeat");
    private static final Text f_82927069 = f_67463092.copy().append(" - ").append(f_12679364);
    private static final Text f_60970256 = f_67463092.copy().append(" - ").append(f_69321139);
    private final Map<Integer, C_53420757> f_09094019 = Maps.newHashMap();
    private final Map<Integer, Set<C_53420757>> f_15285097 = Maps.newHashMap();
    private final Set<UUID> f_78023893 = Sets.newHashSet();
    private long f_37669057;
    private BlockPos f_44470756;
    private final ServerWorld f_13838785;
    private boolean f_07678103;
    private final int f_21042518;
    private float f_46739245;
    private int f_61407524;
    private boolean f_09426665;
    private int f_91173977;
    private final ServerBossEvent f_77558025 = new ServerBossEvent(f_67463092, BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private int f_73429244;
    private int f_70421038;
    private final Random f_33650077 = new Random();
    private final int f_89686948;
    private C_08779115.C_67506433 f_17663562;
    private int f_23545829;
    private Optional<BlockPos> f_47259181 = Optional.empty();

    public C_08779115(int i, ServerWorld serverWorld, BlockPos blockPos) {
        this.f_21042518 = i;
        this.f_13838785 = serverWorld;
        this.f_09426665 = true;
        this.f_70421038 = 300;
        this.f_77558025.setProgress(0.0F);
        this.f_44470756 = blockPos;
        this.f_89686948 = this.m_15843373(serverWorld.getDifficulty());
        this.f_17663562 = C_08779115.C_67506433.ONGOING;
    }

    public C_08779115(ServerWorld serverWorld, NbtCompound nbtCompound) {
        this.f_13838785 = serverWorld;
        this.f_21042518 = nbtCompound.getInt("Id");
        this.f_07678103 = nbtCompound.getBoolean("Started");
        this.f_09426665 = nbtCompound.getBoolean("Active");
        this.f_37669057 = nbtCompound.getLong("TicksActive");
        this.f_61407524 = nbtCompound.getInt("BadOmenLevel");
        this.f_91173977 = nbtCompound.getInt("GroupsSpawned");
        this.f_70421038 = nbtCompound.getInt("PreRaidTicks");
        this.f_73429244 = nbtCompound.getInt("PostRaidTicks");
        this.f_46739245 = nbtCompound.getFloat("TotalHealth");
        this.f_44470756 = new BlockPos(nbtCompound.getInt("CX"), nbtCompound.getInt("CY"), nbtCompound.getInt("CZ"));
        this.f_89686948 = nbtCompound.getInt("NumGroups");
        this.f_17663562 = C_08779115.C_67506433.m_32783724(nbtCompound.getString("Status"));
        this.f_78023893.clear();
        if (nbtCompound.contains("HeroesOfTheVillage", 9)) {
            NbtList nbtList = nbtCompound.getList("HeroesOfTheVillage", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                UUID uUID = nbtCompound2.getUuid("UUID");
                this.f_78023893.add(uUID);
            }
        }
    }

    public boolean m_28392676() {
        return this.m_96431520() || this.m_57992708();
    }

    public boolean m_41165452() {
        return this.m_28425560() && this.m_71187949() == 0 && this.f_70421038 > 0;
    }

    public boolean m_28425560() {
        return this.f_91173977 > 0;
    }

    public boolean m_30854598() {
        return this.f_17663562 == C_08779115.C_67506433.STOPPED;
    }

    public boolean m_96431520() {
        return this.f_17663562 == C_08779115.C_67506433.VICTORY;
    }

    public boolean m_57992708() {
        return this.f_17663562 == C_08779115.C_67506433.LOSS;
    }

    public World m_69684036() {
        return this.f_13838785;
    }

    public boolean m_61269073() {
        return this.f_07678103;
    }

    public int m_75460739() {
        return this.f_91173977;
    }

    private Predicate<ServerPlayerEntity> m_51109064() {
        return serverPlayerEntity -> {
            BlockPos blockPos = new BlockPos(serverPlayerEntity);
            return serverPlayerEntity.isAlive() && this.f_13838785.m_94621343(blockPos) == this;
        };
    }

    private void m_69762735() {
        Collection<ServerPlayerEntity> collection = this.f_77558025.getPlayers();
        Set<ServerPlayerEntity> set = Sets.newHashSet(collection);

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            BlockPos blockPos = new BlockPos(serverPlayerEntity);
            if (this.f_13838785.m_94621343(blockPos) != this) {
                set.remove(serverPlayerEntity);
                this.f_77558025.removePlayer(serverPlayerEntity);
            }
        }

        Set<ServerPlayerEntity> set2 = Sets.newHashSet();

        for (ServerPlayerEntity serverPlayerEntity2 : this.f_13838785.m_18156285(this.m_51109064())) {
            this.f_77558025.addPlayer(serverPlayerEntity2);
            set2.add(serverPlayerEntity2);
        }

        set.removeAll(set2);

        for (ServerPlayerEntity serverPlayerEntity3 : set) {
            this.f_77558025.removePlayer(serverPlayerEntity3);
        }
    }

    public int m_48920030() {
        return 5;
    }

    public int m_47381953() {
        return this.f_61407524;
    }

    public void m_75834386(PlayerEntity playerEntity) {
        if (playerEntity.hasStatusEffect(StatusEffects.BAD_OMEN)) {
            this.f_61407524 = this.f_61407524 + playerEntity.getEffectInstance(StatusEffects.BAD_OMEN).getAmplifier() + 1;
            this.f_61407524 = MathHelper.clamp(this.f_61407524, 0, this.m_48920030());
        }

        playerEntity.removeStatusEffect(StatusEffects.BAD_OMEN);
    }

    public void m_88767153() {
        this.f_09426665 = false;
        this.f_77558025.clearPlayers();
        this.f_17663562 = C_08779115.C_67506433.STOPPED;
    }

    public void m_40143570() {
        if (!this.m_30854598()) {
            if (this.f_17663562 == C_08779115.C_67506433.ONGOING) {
                boolean bl = this.f_09426665;
                this.f_09426665 = this.f_13838785.isChunkLoaded(this.f_44470756);
                if (this.f_13838785.getDifficulty() == Difficulty.PEACEFUL) {
                    this.m_88767153();
                    return;
                }

                if (bl != this.f_09426665) {
                    this.f_77558025.setVisible(this.f_09426665);
                }

                if (!this.f_09426665) {
                    return;
                }

                if (!this.f_13838785.m_26091050(this.f_44470756)) {
                    this.m_15822331();
                }

                if (!this.f_13838785.m_26091050(this.f_44470756)) {
                    if (this.f_91173977 > 0) {
                        this.f_17663562 = C_08779115.C_67506433.LOSS;
                    } else {
                        this.m_88767153();
                    }
                }

                this.f_37669057++;
                if (this.f_37669057 >= 48000L) {
                    this.m_88767153();
                    return;
                }

                int i = this.m_71187949();
                if (i == 0 && this.m_80207887()) {
                    if (this.f_70421038 <= 0) {
                        if (this.f_70421038 == 0 && this.f_91173977 > 0) {
                            this.f_70421038 = 300;
                            this.f_77558025.setName(f_67463092);
                            return;
                        }
                    } else {
                        boolean bl2 = this.f_47259181.isPresent();
                        boolean bl3 = !bl2 && this.f_70421038 % 5 == 0;
                        if (bl2 && !this.f_13838785.getChunkSource().m_15297547(new ChunkPos(this.f_47259181.get()))) {
                            bl3 = true;
                        }

                        if (bl3) {
                            int j = 0;
                            if (this.f_70421038 < 100) {
                                j = 1;
                            } else if (this.f_70421038 < 40) {
                                j = 2;
                            }

                            this.f_47259181 = this.m_87889367(j);
                        }

                        if (this.f_70421038 == 300 || this.f_70421038 % 20 == 0) {
                            this.m_69762735();
                        }

                        this.f_70421038--;
                        this.f_77558025.setProgress(MathHelper.clamp((300 - this.f_70421038) / 300.0F, 0.0F, 1.0F));
                    }
                }

                if (this.f_37669057 % 20L == 0L) {
                    this.m_69762735();
                    this.m_24043138();
                    if (i > 0) {
                        if (i <= 2) {
                            this.f_77558025.setName(f_67463092.copy().append(" - ").append(new TranslatableText("event.minecraft.raid.raiders_remaining", i)));
                        } else {
                            this.f_77558025.setName(f_67463092);
                        }
                    } else {
                        this.f_77558025.setName(f_67463092);
                    }
                }

                boolean bl4 = false;
                int k = 0;

                while (this.m_00194432()) {
                    BlockPos blockPos = this.f_47259181.isPresent() ? this.f_47259181.get() : this.m_22539826(k, 20);
                    if (blockPos != null) {
                        this.f_07678103 = true;
                        this.m_02174628(blockPos);
                        if (!bl4) {
                            this.m_92079792(blockPos);
                            bl4 = true;
                        }
                    } else {
                        k++;
                    }

                    if (k > 3) {
                        this.m_88767153();
                        break;
                    }
                }

                if (this.m_61269073() && !this.m_80207887() && i == 0) {
                    if (this.f_73429244 < 40) {
                        this.f_73429244++;
                    } else {
                        this.f_17663562 = C_08779115.C_67506433.VICTORY;

                        for (UUID uUID : this.f_78023893) {
                            Entity entity = this.f_13838785.getEntity(uUID);
                            if (entity instanceof LivingEntity && !entity.isSpectator()) {
                                LivingEntity livingEntity = (LivingEntity)entity;
                                livingEntity.addStatusEffect(
                                    new StatusEffectInstance(StatusEffects.HERO_OF_THE_VILLAGE, 48000, this.f_61407524 - 1, false, false, true)
                                );
                                if (livingEntity instanceof ServerPlayerEntity) {
                                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)livingEntity;
                                    serverPlayerEntity.incrementStat(Stats.RAID_WIN);
                                    CriterionTriggers.f_26524028.run(serverPlayerEntity);
                                }
                            }
                        }
                    }
                }

                this.m_22698243();
            } else if (this.m_28392676()) {
                this.f_23545829++;
                if (this.f_23545829 >= 600) {
                    this.m_88767153();
                    return;
                }

                if (this.f_23545829 % 20 == 0) {
                    this.m_69762735();
                    this.f_77558025.setVisible(true);
                    if (this.m_96431520()) {
                        this.f_77558025.setProgress(0.0F);
                        this.f_77558025.setName(f_82927069);
                    } else {
                        this.f_77558025.setName(f_60970256);
                    }
                }
            }
        }
    }

    private void m_15822331() {
        Stream<SectionPos> stream = SectionPos.m_62068264(SectionPos.of(this.f_44470756), 2);
        stream.filter(this.f_13838785::m_53569817)
            .map(SectionPos::center)
            .min(Comparator.comparingDouble(blockPos -> blockPos.squaredDistanceTo(this.f_44470756)))
            .ifPresent(this::m_62910422);
    }

    private Optional<BlockPos> m_87889367(int i) {
        for (int j = 0; j < 3; j++) {
            BlockPos blockPos = this.m_22539826(i, 1);
            if (blockPos != null) {
                return Optional.of(blockPos);
            }
        }

        return Optional.empty();
    }

    private boolean m_80207887() {
        return this.m_30624825() ? !this.m_98717502() : !this.m_84534863();
    }

    private boolean m_84534863() {
        return this.m_75460739() == this.f_89686948;
    }

    private boolean m_30624825() {
        return this.f_61407524 > 1;
    }

    private boolean m_98717502() {
        return this.m_75460739() > this.f_89686948;
    }

    private boolean m_89132414() {
        return this.m_84534863() && this.m_71187949() == 0 && this.m_30624825();
    }

    private void m_24043138() {
        Iterator<Set<C_53420757>> iterator = this.f_15285097.values().iterator();
        Set<C_53420757> set = Sets.newHashSet();

        while (iterator.hasNext()) {
            Set<C_53420757> set2 = iterator.next();

            for (C_53420757 c_53420757 : set2) {
                BlockPos blockPos = new BlockPos(c_53420757);
                if (c_53420757.removed
                    || c_53420757.dimension != this.f_13838785.getDimension().getType()
                    || this.f_44470756.squaredDistanceTo(blockPos) >= 12544.0) {
                    set.add(c_53420757);
                } else if (c_53420757.ticks > 600) {
                    if (this.f_13838785.getEntity(c_53420757.getUuid()) == null) {
                        set.add(c_53420757);
                    }

                    if (!this.f_13838785.m_26091050(blockPos) && c_53420757.getDespawnTimer() > 2400) {
                        c_53420757.m_66663730(c_53420757.m_01928800() + 1);
                    }

                    if (c_53420757.m_01928800() >= 30) {
                        set.add(c_53420757);
                    }
                }
            }
        }

        for (C_53420757 c_534207572 : set) {
            this.m_53871735(c_534207572, true);
        }
    }

    private void m_92079792(BlockPos blockPos) {
        float f = 13.0F;
        int i = 64;

        for (PlayerEntity playerEntity : this.f_13838785.m_82008136()) {
            Vec3d vec3d = new Vec3d(playerEntity.x, playerEntity.y, playerEntity.z);
            Vec3d vec3d2 = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            float g = MathHelper.sqrt((vec3d2.x - vec3d.x) * (vec3d2.x - vec3d.x) + (vec3d2.z - vec3d.z) * (vec3d2.z - vec3d.z));
            double d = vec3d.x + 13.0F / g * (vec3d2.x - vec3d.x);
            double e = vec3d.z + 13.0F / g * (vec3d2.z - vec3d.z);
            if (g <= 64.0F || this.f_13838785.m_26091050(new BlockPos(playerEntity))) {
                ((ServerPlayerEntity)playerEntity)
                    .networkHandler
                    .sendPacket(new SoundEventS2CPacket(SoundEvents.EVENT_RAID_HORN, SoundCategory.ANIMALS, d, playerEntity.y, e, 64.0F, 1.0F));
            }
        }
    }

    private void m_02174628(BlockPos blockPos) {
        boolean bl = false;
        int i = this.f_91173977 + 1;
        this.f_46739245 = 0.0F;
        LocalDifficulty localDifficulty = this.f_13838785.getLocalDifficulty(blockPos);
        boolean bl2 = this.m_89132414();

        for (C_08779115.C_55819438 c_55819438 : C_08779115.C_55819438.f_19583992) {
            int j = this.m_49530312(c_55819438, i, bl2) + this.m_72609069(c_55819438, this.f_33650077, i, localDifficulty, bl2);
            int k = 0;

            for (int l = 0; l < j; l++) {
                C_53420757 c_53420757 = c_55819438.f_14505093.create(this.f_13838785);
                if (!bl && c_53420757.m_86542243()) {
                    c_53420757.m_03458285(true);
                    this.m_63955572(i, c_53420757);
                    bl = true;
                }

                this.m_87564583(i, c_53420757, blockPos, false);
                if (c_55819438.f_14505093 == EntityType.RAVAGER) {
                    C_53420757 c_534207572 = null;
                    if (i == this.m_15843373(Difficulty.NORMAL)) {
                        c_534207572 = EntityType.PILLAGER.create(this.f_13838785);
                    } else if (i >= this.m_15843373(Difficulty.HARD)) {
                        if (k == 0) {
                            c_534207572 = EntityType.EVOCATION_ILLAGER.create(this.f_13838785);
                        } else {
                            c_534207572 = EntityType.VINDICATION_ILLAGER.create(this.f_13838785);
                        }
                    }

                    k++;
                    if (c_534207572 != null) {
                        this.m_87564583(i, c_534207572, blockPos, false);
                        c_534207572.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                        c_534207572.startRiding(c_53420757);
                    }
                }
            }
        }

        this.f_47259181 = Optional.empty();
        this.f_91173977++;
        this.m_96948062();
        this.m_22698243();
    }

    public void m_87564583(int i, C_53420757 c_53420757, @Nullable BlockPos blockPos, boolean bl) {
        boolean bl2 = this.m_41892822(i, c_53420757);
        if (bl2) {
            c_53420757.m_48574897(this);
            c_53420757.m_59856846(i);
            c_53420757.m_46732560(true);
            c_53420757.m_66663730(0);
            if (!bl && blockPos != null) {
                c_53420757.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5);
                c_53420757.initialize(this.f_13838785, this.f_13838785.getLocalDifficulty(blockPos), C_31453009.EVENT, null, null);
                c_53420757.m_26849191(i, false);
                c_53420757.onGround = true;
                this.f_13838785.addEntity(c_53420757);
            }
        }
    }

    public void m_96948062() {
        this.f_77558025.setProgress(MathHelper.clamp(this.m_35174343() / this.f_46739245, 0.0F, 1.0F));
    }

    public float m_35174343() {
        float f = 0.0F;

        for (Set<C_53420757> set : this.f_15285097.values()) {
            for (C_53420757 c_53420757 : set) {
                f += c_53420757.getHealth();
            }
        }

        return f;
    }

    private boolean m_00194432() {
        return this.f_70421038 == 0 && (this.f_91173977 < this.f_89686948 || this.m_89132414()) && this.m_71187949() == 0;
    }

    public int m_71187949() {
        return this.f_15285097.values().stream().mapToInt(Set::size).sum();
    }

    public void m_53871735(@Nonnull C_53420757 c_53420757, boolean bl) {
        Set<C_53420757> set = this.f_15285097.get(c_53420757.m_41289701());
        if (set != null) {
            boolean bl2 = set.remove(c_53420757);
            if (bl2) {
                if (bl) {
                    this.f_46739245 = this.f_46739245 - c_53420757.getHealth();
                }

                c_53420757.m_48574897(null);
                this.m_96948062();
                this.m_22698243();
            }
        }
    }

    private void m_22698243() {
        this.f_13838785.m_19812646().markDirty();
    }

    public static ItemStack m_78536799() {
        ItemStack itemStack = new ItemStack(Items.WHITE_BANNER);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
        NbtList nbtList = new BannerPattern.C_20358413()
            .m_29589006(BannerPattern.RHOMBUS_MIDDLE, DyeColor.CYAN)
            .m_29589006(BannerPattern.STRIP_BOTTOM, DyeColor.SILVER)
            .m_29589006(BannerPattern.STRIPE_CENTER, DyeColor.GRAY)
            .m_29589006(BannerPattern.BORDER, DyeColor.SILVER)
            .m_29589006(BannerPattern.STRIPE_MIDDLE, DyeColor.BLACK)
            .m_29589006(BannerPattern.HALF_HORIZONTAL, DyeColor.SILVER)
            .m_29589006(BannerPattern.CIRCLE_MIDDLE, DyeColor.SILVER)
            .m_29589006(BannerPattern.BORDER, DyeColor.BLACK)
            .m_85416984();
        nbtCompound.put("Patterns", nbtList);
        itemStack.setHoverName(new TranslatableText("block.minecraft.ominous_banner").setFormatting(Formatting.GOLD));
        return itemStack;
    }

    @Nullable
    public C_53420757 m_71231646(int i) {
        return this.f_09094019.get(i);
    }

    @Nullable
    private BlockPos m_22539826(int i, int j) {
        int k = i == 0 ? 2 : 2 - i;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = 0; l < j; l++) {
            float f = this.f_13838785.random.nextFloat() * (float) (Math.PI * 2);
            int m = this.f_44470756.getX() + MathHelper.floor(MathHelper.cos(f) * 32.0F * k) + this.f_13838785.random.nextInt(5);
            int n = this.f_44470756.getZ() + MathHelper.floor(MathHelper.sin(f) * 32.0F * k) + this.f_13838785.random.nextInt(5);
            int o = this.f_13838785.getHeight(HeightMap.Type.WORLD_SURFACE, m, n);
            mutable.set(m, o, n);
            if ((!this.f_13838785.m_26091050(mutable) || i >= 2)
                && this.f_13838785
                    .isAreaLoaded(mutable.getX() - 10, mutable.getY() - 10, mutable.getZ() - 10, mutable.getX() + 10, mutable.getY() + 10, mutable.getZ() + 10)
                && this.f_13838785.getChunkSource().m_15297547(new ChunkPos(mutable))
                && (
                    NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, this.f_13838785, mutable, EntityType.RAVAGER)
                        || this.f_13838785.getBlockState(mutable.down()).getBlock() == Blocks.SNOW_LAYER && this.f_13838785.getBlockState(mutable).isAir()
                )) {
                return mutable;
            }
        }

        return null;
    }

    private boolean m_41892822(int i, C_53420757 c_53420757) {
        return this.m_99647473(i, c_53420757, true);
    }

    public boolean m_99647473(int i, C_53420757 c_53420757, boolean bl) {
        this.f_15285097.computeIfAbsent(i, integer -> Sets.newHashSet());
        Set<C_53420757> set = this.f_15285097.get(i);
        C_53420757 c_534207572 = null;

        for (C_53420757 c_534207573 : set) {
            if (c_534207573.getUuid().equals(c_53420757.getUuid())) {
                c_534207572 = c_534207573;
                break;
            }
        }

        if (c_534207572 != null) {
            set.remove(c_534207572);
            set.add(c_53420757);
        }

        set.add(c_53420757);
        if (bl) {
            this.f_46739245 = this.f_46739245 + c_53420757.getHealth();
        }

        this.m_96948062();
        this.m_22698243();
        return true;
    }

    public void m_63955572(int i, C_53420757 c_53420757) {
        this.f_09094019.put(i, c_53420757);
        c_53420757.setEquipment(EquipmentSlot.HEAD, m_78536799());
        c_53420757.setInventoryDropChances(EquipmentSlot.HEAD, 2.0F);
    }

    public void m_04660367(int i) {
        this.f_09094019.remove(i);
    }

    public BlockPos m_31539408() {
        return this.f_44470756;
    }

    private void m_62910422(BlockPos blockPos) {
        this.f_44470756 = blockPos;
    }

    public int m_69427832() {
        return this.f_21042518;
    }

    private int m_49530312(C_08779115.C_55819438 c_55819438, int i, boolean bl) {
        return bl ? c_55819438.f_45276173[this.f_89686948] : c_55819438.f_45276173[i];
    }

    private int m_72609069(C_08779115.C_55819438 c_55819438, Random random, int i, LocalDifficulty localDifficulty, boolean bl) {
        Difficulty difficulty = localDifficulty.getBase();
        boolean bl2 = difficulty == Difficulty.EASY;
        boolean bl3 = difficulty == Difficulty.NORMAL;
        int k;
        switch (c_55819438) {
            case WITCH:
                if (bl2 || i <= 2 || i == 4) {
                    return 0;
                }

                k = 1;
                break;
            case PILLAGER:
            case VINDICATOR:
                if (bl2) {
                    k = random.nextInt(2);
                } else if (bl3) {
                    k = 1;
                } else {
                    k = 2;
                }
                break;
            case RAVAGER:
                k = !bl2 && bl ? 1 : 0;
                break;
            default:
                return 0;
        }

        return k > 0 ? random.nextInt(k + 1) : 0;
    }

    public boolean m_91540410() {
        return this.f_09426665;
    }

    public NbtCompound m_56843926(NbtCompound nbtCompound) {
        nbtCompound.putInt("Id", this.f_21042518);
        nbtCompound.putBoolean("Started", this.f_07678103);
        nbtCompound.putBoolean("Active", this.f_09426665);
        nbtCompound.putLong("TicksActive", this.f_37669057);
        nbtCompound.putInt("BadOmenLevel", this.f_61407524);
        nbtCompound.putInt("GroupsSpawned", this.f_91173977);
        nbtCompound.putInt("PreRaidTicks", this.f_70421038);
        nbtCompound.putInt("PostRaidTicks", this.f_73429244);
        nbtCompound.putFloat("TotalHealth", this.f_46739245);
        nbtCompound.putInt("NumGroups", this.f_89686948);
        nbtCompound.putString("Status", this.f_17663562.m_02153712());
        nbtCompound.putInt("CX", this.f_44470756.getX());
        nbtCompound.putInt("CY", this.f_44470756.getY());
        nbtCompound.putInt("CZ", this.f_44470756.getZ());
        NbtList nbtList = new NbtList();

        for (UUID uUID : this.f_78023893) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putUuid("UUID", uUID);
            nbtList.add(nbtCompound2);
        }

        nbtCompound.put("HeroesOfTheVillage", nbtList);
        return nbtCompound;
    }

    public int m_15843373(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return 3;
            case NORMAL:
                return 5;
            case HARD:
                return 7;
            default:
                return 0;
        }
    }

    public float m_02037160() {
        int i = this.m_47381953();
        if (i == 2) {
            return 0.1F;
        } else if (i == 3) {
            return 0.25F;
        } else if (i == 4) {
            return 0.5F;
        } else {
            return i == 5 ? 0.75F : 0.0F;
        }
    }

    public void m_37390178(Entity entity) {
        this.f_78023893.add(entity.getUuid());
    }

    enum C_55819438 {
        VINDICATOR(EntityType.VINDICATION_ILLAGER, new int[]{0, 0, 2, 0, 1, 4, 2, 5}),
        EVOKER(EntityType.EVOCATION_ILLAGER, new int[]{0, 0, 0, 0, 0, 1, 1, 2}),
        PILLAGER(EntityType.PILLAGER, new int[]{0, 4, 3, 3, 4, 4, 4, 2}),
        WITCH(EntityType.WITCH, new int[]{0, 0, 0, 0, 3, 0, 0, 1}),
        RAVAGER(EntityType.RAVAGER, new int[]{0, 0, 0, 1, 0, 1, 0, 2});

        private static final C_08779115.C_55819438[] f_19583992 = values();
        private final EntityType<? extends C_53420757> f_14505093;
        private final int[] f_45276173;

        C_55819438(EntityType<? extends C_53420757> entityType, int[] is) {
            this.f_14505093 = entityType;
            this.f_45276173 = is;
        }
    }

    enum C_67506433 {
        ONGOING,
        VICTORY,
        LOSS,
        STOPPED;

        private static final C_08779115.C_67506433[] f_90002323 = values();

        private static C_08779115.C_67506433 m_32783724(String string) {
            for (C_08779115.C_67506433 c_67506433 : f_90002323) {
                if (string.equalsIgnoreCase(c_67506433.name())) {
                    return c_67506433;
                }
            }

            return ONGOING;
        }

        public String m_02153712() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}

