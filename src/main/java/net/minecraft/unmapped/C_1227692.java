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

public class C_1227692 {
    private static final TranslatableText f_9794628 = new TranslatableText("event.minecraft.raid");
    private static final TranslatableText f_3039613 = new TranslatableText("event.minecraft.raid.victory");
    private static final TranslatableText f_5719922 = new TranslatableText("event.minecraft.raid.defeat");
    private static final Text f_3464299 = f_9794628.copy().append(" - ").append(f_3039613);
    private static final Text f_6956219 = f_9794628.copy().append(" - ").append(f_5719922);
    private final Map<Integer, C_3095931> f_2767598 = Maps.newHashMap();
    private final Map<Integer, Set<C_3095931>> f_5060835 = Maps.newHashMap();
    private final Set<UUID> f_6167339 = Sets.newHashSet();
    private long f_2452206;
    private BlockPos f_9301119;
    private final ServerWorld f_9827613;
    private boolean f_6487868;
    private final int f_6458465;
    private float f_7319614;
    private int f_2378791;
    private boolean f_6728524;
    private int f_2369822;
    private final ServerBossEvent f_5371194 = new ServerBossEvent(f_9794628, BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private int f_8396694;
    private int f_3661625;
    private final Random f_2849563 = new Random();
    private final int f_2854091;
    private C_1227692.C_1530811 f_3249678;
    private int f_5826152;
    private Optional<BlockPos> f_6685106 = Optional.empty();

    public C_1227692(int i, ServerWorld serverWorld, BlockPos blockPos) {
        this.f_6458465 = i;
        this.f_9827613 = serverWorld;
        this.f_6728524 = true;
        this.f_3661625 = 300;
        this.f_5371194.setProgress(0.0F);
        this.f_9301119 = blockPos;
        this.f_2854091 = this.m_5663454(serverWorld.getDifficulty());
        this.f_3249678 = C_1227692.C_1530811.f_9732623;
    }

    public C_1227692(ServerWorld serverWorld, NbtCompound nbtCompound) {
        this.f_9827613 = serverWorld;
        this.f_6458465 = nbtCompound.getInt("Id");
        this.f_6487868 = nbtCompound.getBoolean("Started");
        this.f_6728524 = nbtCompound.getBoolean("Active");
        this.f_2452206 = nbtCompound.getLong("TicksActive");
        this.f_2378791 = nbtCompound.getInt("BadOmenLevel");
        this.f_2369822 = nbtCompound.getInt("GroupsSpawned");
        this.f_3661625 = nbtCompound.getInt("PreRaidTicks");
        this.f_8396694 = nbtCompound.getInt("PostRaidTicks");
        this.f_7319614 = nbtCompound.getFloat("TotalHealth");
        this.f_9301119 = new BlockPos(nbtCompound.getInt("CX"), nbtCompound.getInt("CY"), nbtCompound.getInt("CZ"));
        this.f_2854091 = nbtCompound.getInt("NumGroups");
        this.f_3249678 = C_1227692.C_1530811.m_6353037(nbtCompound.getString("Status"));
        this.f_6167339.clear();
        if (nbtCompound.contains("HeroesOfTheVillage", 9)) {
            NbtList nbtList = nbtCompound.getList("HeroesOfTheVillage", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                UUID uUID = nbtCompound2.getUuid("UUID");
                this.f_6167339.add(uUID);
            }
        }
    }

    public boolean m_2915035() {
        return this.m_4752282() || this.m_4848000();
    }

    public boolean m_3343330() {
        return this.m_0494107() && this.m_3540717() == 0 && this.f_3661625 > 0;
    }

    public boolean m_0494107() {
        return this.f_2369822 > 0;
    }

    public boolean m_6489940() {
        return this.f_3249678 == C_1227692.C_1530811.f_5883697;
    }

    public boolean m_4752282() {
        return this.f_3249678 == C_1227692.C_1530811.f_6915865;
    }

    public boolean m_4848000() {
        return this.f_3249678 == C_1227692.C_1530811.f_6164222;
    }

    public World m_4278414() {
        return this.f_9827613;
    }

    public boolean m_1706018() {
        return this.f_6487868;
    }

    public int m_3194036() {
        return this.f_2369822;
    }

    private Predicate<ServerPlayerEntity> m_7003970() {
        return serverPlayerEntity -> {
            BlockPos blockPos = new BlockPos(serverPlayerEntity);
            return serverPlayerEntity.isAlive() && this.f_9827613.m_9692470(blockPos) == this;
        };
    }

    private void m_9090857() {
        Collection<ServerPlayerEntity> collection = this.f_5371194.getPlayers();
        Set<ServerPlayerEntity> set = Sets.newHashSet(collection);

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            BlockPos blockPos = new BlockPos(serverPlayerEntity);
            if (this.f_9827613.m_9692470(blockPos) != this) {
                set.remove(serverPlayerEntity);
                this.f_5371194.removePlayer(serverPlayerEntity);
            }
        }

        Set<ServerPlayerEntity> set2 = Sets.newHashSet();

        for (ServerPlayerEntity serverPlayerEntity2 : this.f_9827613.m_4312110(this.m_7003970())) {
            this.f_5371194.addPlayer(serverPlayerEntity2);
            set2.add(serverPlayerEntity2);
        }

        set.removeAll(set2);

        for (ServerPlayerEntity serverPlayerEntity3 : set) {
            this.f_5371194.removePlayer(serverPlayerEntity3);
        }
    }

    public int m_6393467() {
        return 5;
    }

    public int m_7092487() {
        return this.f_2378791;
    }

    public void m_7120020(PlayerEntity playerEntity) {
        if (playerEntity.hasStatusEffect(StatusEffects.f_3965771)) {
            this.f_2378791 = this.f_2378791 + playerEntity.getEffectInstance(StatusEffects.f_3965771).getAmplifier() + 1;
            this.f_2378791 = MathHelper.clamp(this.f_2378791, 0, this.m_6393467());
        }

        playerEntity.removeStatusEffect(StatusEffects.f_3965771);
    }

    public void m_4718313() {
        this.f_6728524 = false;
        this.f_5371194.clearPlayers();
        this.f_3249678 = C_1227692.C_1530811.f_5883697;
    }

    public void m_0322849() {
        if (!this.m_6489940()) {
            if (this.f_3249678 == C_1227692.C_1530811.f_9732623) {
                boolean bl = this.f_6728524;
                this.f_6728524 = this.f_9827613.isChunkLoaded(this.f_9301119);
                if (this.f_9827613.getDifficulty() == Difficulty.PEACEFUL) {
                    this.m_4718313();
                    return;
                }

                if (bl != this.f_6728524) {
                    this.f_5371194.setVisible(this.f_6728524);
                }

                if (!this.f_6728524) {
                    return;
                }

                if (!this.f_9827613.m_9130187(this.f_9301119)) {
                    this.m_2231739();
                }

                if (!this.f_9827613.m_9130187(this.f_9301119)) {
                    if (this.f_2369822 > 0) {
                        this.f_3249678 = C_1227692.C_1530811.f_6164222;
                    } else {
                        this.m_4718313();
                    }
                }

                this.f_2452206++;
                if (this.f_2452206 >= 48000L) {
                    this.m_4718313();
                    return;
                }

                int i = this.m_3540717();
                if (i == 0 && this.m_4570508()) {
                    if (this.f_3661625 <= 0) {
                        if (this.f_3661625 == 0 && this.f_2369822 > 0) {
                            this.f_3661625 = 300;
                            this.f_5371194.setName(f_9794628);
                            return;
                        }
                    } else {
                        boolean bl2 = this.f_6685106.isPresent();
                        boolean bl3 = !bl2 && this.f_3661625 % 5 == 0;
                        if (bl2 && !this.f_9827613.getChunkSource().m_2278037(new ChunkPos(this.f_6685106.get()))) {
                            bl3 = true;
                        }

                        if (bl3) {
                            int j = 0;
                            if (this.f_3661625 < 100) {
                                j = 1;
                            } else if (this.f_3661625 < 40) {
                                j = 2;
                            }

                            this.f_6685106 = this.m_7503649(j);
                        }

                        if (this.f_3661625 == 300 || this.f_3661625 % 20 == 0) {
                            this.m_9090857();
                        }

                        this.f_3661625--;
                        this.f_5371194.setProgress(MathHelper.clamp((300 - this.f_3661625) / 300.0F, 0.0F, 1.0F));
                    }
                }

                if (this.f_2452206 % 20L == 0L) {
                    this.m_9090857();
                    this.m_1065454();
                    if (i > 0) {
                        if (i <= 2) {
                            this.f_5371194.setName(f_9794628.copy().append(" - ").append(new TranslatableText("event.minecraft.raid.raiders_remaining", i)));
                        } else {
                            this.f_5371194.setName(f_9794628);
                        }
                    } else {
                        this.f_5371194.setName(f_9794628);
                    }
                }

                boolean bl4 = false;
                int k = 0;

                while (this.m_2900072()) {
                    BlockPos blockPos = this.f_6685106.isPresent() ? this.f_6685106.get() : this.m_0911180(k, 20);
                    if (blockPos != null) {
                        this.f_6487868 = true;
                        this.m_2541677(blockPos);
                        if (!bl4) {
                            this.m_5901076(blockPos);
                            bl4 = true;
                        }
                    } else {
                        k++;
                    }

                    if (k > 3) {
                        this.m_4718313();
                        break;
                    }
                }

                if (this.m_1706018() && !this.m_4570508() && i == 0) {
                    if (this.f_8396694 < 40) {
                        this.f_8396694++;
                    } else {
                        this.f_3249678 = C_1227692.C_1530811.f_6915865;

                        for (UUID uUID : this.f_6167339) {
                            Entity entity = this.f_9827613.getEntity(uUID);
                            if (entity instanceof LivingEntity && !entity.isSpectator()) {
                                LivingEntity livingEntity = (LivingEntity)entity;
                                livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.f_2952921, 48000, this.f_2378791 - 1, false, false, true));
                                if (livingEntity instanceof ServerPlayerEntity) {
                                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)livingEntity;
                                    serverPlayerEntity.incrementStat(Stats.f_8737335);
                                    CriterionTriggers.f_8733260.run(serverPlayerEntity);
                                }
                            }
                        }
                    }
                }

                this.m_4721438();
            } else if (this.m_2915035()) {
                this.f_5826152++;
                if (this.f_5826152 >= 600) {
                    this.m_4718313();
                    return;
                }

                if (this.f_5826152 % 20 == 0) {
                    this.m_9090857();
                    this.f_5371194.setVisible(true);
                    if (this.m_4752282()) {
                        this.f_5371194.setProgress(0.0F);
                        this.f_5371194.setName(f_3464299);
                    } else {
                        this.f_5371194.setName(f_6956219);
                    }
                }
            }
        }
    }

    private void m_2231739() {
        Stream<SectionPos> stream = SectionPos.m_9629277(SectionPos.of(this.f_9301119), 2);
        stream.filter(this.f_9827613::m_1818343)
            .map(SectionPos::center)
            .min(Comparator.comparingDouble(blockPos -> blockPos.squaredDistanceTo(this.f_9301119)))
            .ifPresent(this::m_4224439);
    }

    private Optional<BlockPos> m_7503649(int i) {
        for (int j = 0; j < 3; j++) {
            BlockPos blockPos = this.m_0911180(i, 1);
            if (blockPos != null) {
                return Optional.of(blockPos);
            }
        }

        return Optional.empty();
    }

    private boolean m_4570508() {
        return this.m_3645655() ? !this.m_1433704() : !this.m_5942009();
    }

    private boolean m_5942009() {
        return this.m_3194036() == this.f_2854091;
    }

    private boolean m_3645655() {
        return this.f_2378791 > 1;
    }

    private boolean m_1433704() {
        return this.m_3194036() > this.f_2854091;
    }

    private boolean m_6707162() {
        return this.m_5942009() && this.m_3540717() == 0 && this.m_3645655();
    }

    private void m_1065454() {
        Iterator<Set<C_3095931>> iterator = this.f_5060835.values().iterator();
        Set<C_3095931> set = Sets.newHashSet();

        while (iterator.hasNext()) {
            Set<C_3095931> set2 = iterator.next();

            for (C_3095931 c_3095931 : set2) {
                BlockPos blockPos = new BlockPos(c_3095931);
                if (c_3095931.removed
                    || c_3095931.dimension != this.f_9827613.getDimension().getType()
                    || this.f_9301119.squaredDistanceTo(blockPos) >= 12544.0) {
                    set.add(c_3095931);
                } else if (c_3095931.ticks > 600) {
                    if (this.f_9827613.getEntity(c_3095931.getUuid()) == null) {
                        set.add(c_3095931);
                    }

                    if (!this.f_9827613.m_9130187(blockPos) && c_3095931.getDespawnTimer() > 2400) {
                        c_3095931.m_4520098(c_3095931.m_7494501() + 1);
                    }

                    if (c_3095931.m_7494501() >= 30) {
                        set.add(c_3095931);
                    }
                }
            }
        }

        for (C_3095931 c_30959312 : set) {
            this.m_6157037(c_30959312, true);
        }
    }

    private void m_5901076(BlockPos blockPos) {
        float f = 13.0F;
        int i = 64;

        for (PlayerEntity playerEntity : this.f_9827613.m_2450655()) {
            Vec3d vec3d = new Vec3d(playerEntity.x, playerEntity.y, playerEntity.z);
            Vec3d vec3d2 = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            float g = MathHelper.sqrt((vec3d2.x - vec3d.x) * (vec3d2.x - vec3d.x) + (vec3d2.z - vec3d.z) * (vec3d2.z - vec3d.z));
            double d = vec3d.x + 13.0F / g * (vec3d2.x - vec3d.x);
            double e = vec3d.z + 13.0F / g * (vec3d2.z - vec3d.z);
            if (g <= 64.0F || this.f_9827613.m_9130187(new BlockPos(playerEntity))) {
                ((ServerPlayerEntity)playerEntity)
                    .networkHandler
                    .sendPacket(new SoundEventS2CPacket(SoundEvents.f_3886059, SoundCategory.ANIMALS, d, playerEntity.y, e, 64.0F, 1.0F));
            }
        }
    }

    private void m_2541677(BlockPos blockPos) {
        boolean bl = false;
        int i = this.f_2369822 + 1;
        this.f_7319614 = 0.0F;
        LocalDifficulty localDifficulty = this.f_9827613.getLocalDifficulty(blockPos);
        boolean bl2 = this.m_6707162();

        for (C_1227692.C_5976307 c_5976307 : C_1227692.C_5976307.f_0851977) {
            int j = this.m_5030430(c_5976307, i, bl2) + this.m_9327122(c_5976307, this.f_2849563, i, localDifficulty, bl2);
            int k = 0;

            for (int l = 0; l < j; l++) {
                C_3095931 c_3095931 = c_5976307.f_0691239.create(this.f_9827613);
                if (!bl && c_3095931.m_2709692()) {
                    c_3095931.m_4373755(true);
                    this.m_4119707(i, c_3095931);
                    bl = true;
                }

                this.m_1938151(i, c_3095931, blockPos, false);
                if (c_5976307.f_0691239 == EntityType.f_1709052) {
                    C_3095931 c_30959312 = null;
                    if (i == this.m_5663454(Difficulty.NORMAL)) {
                        c_30959312 = EntityType.f_8352723.create(this.f_9827613);
                    } else if (i >= this.m_5663454(Difficulty.HARD)) {
                        if (k == 0) {
                            c_30959312 = EntityType.EVOCATION_ILLAGER.create(this.f_9827613);
                        } else {
                            c_30959312 = EntityType.VINDICATION_ILLAGER.create(this.f_9827613);
                        }
                    }

                    k++;
                    if (c_30959312 != null) {
                        this.m_1938151(i, c_30959312, blockPos, false);
                        c_30959312.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                        c_30959312.startRiding(c_3095931);
                    }
                }
            }
        }

        this.f_6685106 = Optional.empty();
        this.f_2369822++;
        this.m_4332539();
        this.m_4721438();
    }

    public void m_1938151(int i, C_3095931 c_3095931, @Nullable BlockPos blockPos, boolean bl) {
        boolean bl2 = this.m_1392738(i, c_3095931);
        if (bl2) {
            c_3095931.m_6656620(this);
            c_3095931.m_7222949(i);
            c_3095931.m_7608998(true);
            c_3095931.m_4520098(0);
            if (!bl && blockPos != null) {
                c_3095931.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5);
                c_3095931.initialize(this.f_9827613, this.f_9827613.getLocalDifficulty(blockPos), C_6558498.f_4367401, null, null);
                c_3095931.m_9948230(i, false);
                c_3095931.onGround = true;
                this.f_9827613.addEntity(c_3095931);
            }
        }
    }

    public void m_4332539() {
        this.f_5371194.setProgress(MathHelper.clamp(this.m_4732547() / this.f_7319614, 0.0F, 1.0F));
    }

    public float m_4732547() {
        float f = 0.0F;

        for (Set<C_3095931> set : this.f_5060835.values()) {
            for (C_3095931 c_3095931 : set) {
                f += c_3095931.getHealth();
            }
        }

        return f;
    }

    private boolean m_2900072() {
        return this.f_3661625 == 0 && (this.f_2369822 < this.f_2854091 || this.m_6707162()) && this.m_3540717() == 0;
    }

    public int m_3540717() {
        return this.f_5060835.values().stream().mapToInt(Set::size).sum();
    }

    public void m_6157037(@Nonnull C_3095931 c_3095931, boolean bl) {
        Set<C_3095931> set = this.f_5060835.get(c_3095931.m_0438403());
        if (set != null) {
            boolean bl2 = set.remove(c_3095931);
            if (bl2) {
                if (bl) {
                    this.f_7319614 = this.f_7319614 - c_3095931.getHealth();
                }

                c_3095931.m_6656620(null);
                this.m_4332539();
                this.m_4721438();
            }
        }
    }

    private void m_4721438() {
        this.f_9827613.m_5655012().markDirty();
    }

    public static ItemStack m_6291517() {
        ItemStack itemStack = new ItemStack(Items.WHITE_BANNER);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
        NbtList nbtList = new BannerPattern.C_9891595()
            .m_7154110(BannerPattern.RHOMBUS_MIDDLE, DyeColor.CYAN)
            .m_7154110(BannerPattern.STRIP_BOTTOM, DyeColor.SILVER)
            .m_7154110(BannerPattern.STRIPE_CENTER, DyeColor.GRAY)
            .m_7154110(BannerPattern.BORDER, DyeColor.SILVER)
            .m_7154110(BannerPattern.STRIPE_MIDDLE, DyeColor.BLACK)
            .m_7154110(BannerPattern.HALF_HORIZONTAL, DyeColor.SILVER)
            .m_7154110(BannerPattern.CIRCLE_MIDDLE, DyeColor.SILVER)
            .m_7154110(BannerPattern.BORDER, DyeColor.BLACK)
            .m_3358210();
        nbtCompound.put("Patterns", nbtList);
        itemStack.setHoverName(new TranslatableText("block.minecraft.ominous_banner").setFormatting(Formatting.GOLD));
        return itemStack;
    }

    @Nullable
    public C_3095931 m_5038015(int i) {
        return this.f_2767598.get(i);
    }

    @Nullable
    private BlockPos m_0911180(int i, int j) {
        int k = i == 0 ? 2 : 2 - i;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = 0; l < j; l++) {
            float f = this.f_9827613.random.nextFloat() * (float) (Math.PI * 2);
            int m = this.f_9301119.getX() + MathHelper.floor(MathHelper.cos(f) * 32.0F * k) + this.f_9827613.random.nextInt(5);
            int n = this.f_9301119.getZ() + MathHelper.floor(MathHelper.sin(f) * 32.0F * k) + this.f_9827613.random.nextInt(5);
            int o = this.f_9827613.getHeight(HeightMap.Type.WORLD_SURFACE, m, n);
            mutable.set(m, o, n);
            if ((!this.f_9827613.m_9130187(mutable) || i >= 2)
                && this.f_9827613
                    .isAreaLoaded(mutable.getX() - 10, mutable.getY() - 10, mutable.getZ() - 10, mutable.getX() + 10, mutable.getY() + 10, mutable.getZ() + 10)
                && this.f_9827613.getChunkSource().m_2278037(new ChunkPos(mutable))
                && (
                    NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, this.f_9827613, mutable, EntityType.f_1709052)
                        || this.f_9827613.getBlockState(mutable.down()).getBlock() == Blocks.SNOW_LAYER && this.f_9827613.getBlockState(mutable).isAir()
                )) {
                return mutable;
            }
        }

        return null;
    }

    private boolean m_1392738(int i, C_3095931 c_3095931) {
        return this.m_3503330(i, c_3095931, true);
    }

    public boolean m_3503330(int i, C_3095931 c_3095931, boolean bl) {
        this.f_5060835.computeIfAbsent(i, integer -> Sets.newHashSet());
        Set<C_3095931> set = this.f_5060835.get(i);
        C_3095931 c_30959312 = null;

        for (C_3095931 c_30959313 : set) {
            if (c_30959313.getUuid().equals(c_3095931.getUuid())) {
                c_30959312 = c_30959313;
                break;
            }
        }

        if (c_30959312 != null) {
            set.remove(c_30959312);
            set.add(c_3095931);
        }

        set.add(c_3095931);
        if (bl) {
            this.f_7319614 = this.f_7319614 + c_3095931.getHealth();
        }

        this.m_4332539();
        this.m_4721438();
        return true;
    }

    public void m_4119707(int i, C_3095931 c_3095931) {
        this.f_2767598.put(i, c_3095931);
        c_3095931.setEquipment(EquipmentSlot.HEAD, m_6291517());
        c_3095931.setInventoryDropChances(EquipmentSlot.HEAD, 2.0F);
    }

    public void m_5604017(int i) {
        this.f_2767598.remove(i);
    }

    public BlockPos m_7023110() {
        return this.f_9301119;
    }

    private void m_4224439(BlockPos blockPos) {
        this.f_9301119 = blockPos;
    }

    public int m_5212719() {
        return this.f_6458465;
    }

    private int m_5030430(C_1227692.C_5976307 c_5976307, int i, boolean bl) {
        return bl ? c_5976307.f_5595139[this.f_2854091] : c_5976307.f_5595139[i];
    }

    private int m_9327122(C_1227692.C_5976307 c_5976307, Random random, int i, LocalDifficulty localDifficulty, boolean bl) {
        Difficulty difficulty = localDifficulty.getBase();
        boolean bl2 = difficulty == Difficulty.EASY;
        boolean bl3 = difficulty == Difficulty.NORMAL;
        int k;
        switch (c_5976307) {
            case f_1677367:
                if (bl2 || i <= 2 || i == 4) {
                    return 0;
                }

                k = 1;
                break;
            case f_6453660:
            case f_8440298:
                if (bl2) {
                    k = random.nextInt(2);
                } else if (bl3) {
                    k = 1;
                } else {
                    k = 2;
                }
                break;
            case f_3226903:
                k = !bl2 && bl ? 1 : 0;
                break;
            default:
                return 0;
        }

        return k > 0 ? random.nextInt(k + 1) : 0;
    }

    public boolean m_4055726() {
        return this.f_6728524;
    }

    public NbtCompound m_2673280(NbtCompound nbtCompound) {
        nbtCompound.putInt("Id", this.f_6458465);
        nbtCompound.putBoolean("Started", this.f_6487868);
        nbtCompound.putBoolean("Active", this.f_6728524);
        nbtCompound.putLong("TicksActive", this.f_2452206);
        nbtCompound.putInt("BadOmenLevel", this.f_2378791);
        nbtCompound.putInt("GroupsSpawned", this.f_2369822);
        nbtCompound.putInt("PreRaidTicks", this.f_3661625);
        nbtCompound.putInt("PostRaidTicks", this.f_8396694);
        nbtCompound.putFloat("TotalHealth", this.f_7319614);
        nbtCompound.putInt("NumGroups", this.f_2854091);
        nbtCompound.putString("Status", this.f_3249678.m_0189591());
        nbtCompound.putInt("CX", this.f_9301119.getX());
        nbtCompound.putInt("CY", this.f_9301119.getY());
        nbtCompound.putInt("CZ", this.f_9301119.getZ());
        NbtList nbtList = new NbtList();

        for (UUID uUID : this.f_6167339) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putUuid("UUID", uUID);
            nbtList.add(nbtCompound2);
        }

        nbtCompound.put("HeroesOfTheVillage", nbtList);
        return nbtCompound;
    }

    public int m_5663454(Difficulty difficulty) {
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

    public float m_8864744() {
        int i = this.m_7092487();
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

    public void m_5849706(Entity entity) {
        this.f_6167339.add(entity.getUuid());
    }

    enum C_1530811 {
        f_9732623,
        f_6915865,
        f_6164222,
        f_5883697;

        private static final C_1227692.C_1530811[] f_6501762 = values();

        private static C_1227692.C_1530811 m_6353037(String string) {
            for (C_1227692.C_1530811 c_1530811 : f_6501762) {
                if (string.equalsIgnoreCase(c_1530811.name())) {
                    return c_1530811;
                }
            }

            return f_9732623;
        }

        public String m_0189591() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    enum C_5976307 {
        f_8440298(EntityType.VINDICATION_ILLAGER, new int[]{0, 0, 2, 0, 1, 4, 2, 5}),
        f_6167806(EntityType.EVOCATION_ILLAGER, new int[]{0, 0, 0, 0, 0, 1, 1, 2}),
        f_6453660(EntityType.f_8352723, new int[]{0, 4, 3, 3, 4, 4, 4, 2}),
        f_1677367(EntityType.WITCH, new int[]{0, 0, 0, 0, 3, 0, 0, 1}),
        f_3226903(EntityType.f_1709052, new int[]{0, 0, 0, 1, 0, 1, 0, 2});

        private static final C_1227692.C_5976307[] f_0851977 = values();
        private final EntityType<? extends C_3095931> f_0691239;
        private final int[] f_5595139;

        C_5976307(EntityType<? extends C_3095931> entityType, int[] is) {
            this.f_0691239 = entityType;
            this.f_5595139 = is;
        }
    }
}

