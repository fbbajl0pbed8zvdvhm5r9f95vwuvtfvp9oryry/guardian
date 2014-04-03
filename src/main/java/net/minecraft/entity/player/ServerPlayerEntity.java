package net.minecraft.entity.player;

import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.hud.ChatVisibility;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.class_868;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.NetworkSyncedItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.s2c.play.BedSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkMapS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceBarUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SignEditorOpenS2CPacket;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.BrewingScreenHandler;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.EnchantingScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.Generic3x3ScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.HorseScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;
import net.minecraft.screen.VillagerScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.OperatorEntry;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.ServerStatHandler;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.CanSleepEnum;
import net.minecraft.util.JsonSet;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.UseAction;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TraderInventory;
import net.minecraft.village.TraderOfferList;
import net.minecraft.world.GameMode;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayerEntity extends PlayerEntity implements ScreenHandlerListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private String language = "en_US";
    public ServerPlayNetworkHandler networkHandler;
    public final MinecraftServer server;
    public final ServerPlayerInteractionManager interactionManager;
    public double serverPosX;
    public double serverPosZ;
    public final List loadedChunks = new LinkedList();
    private final List removedEntities = new LinkedList();
    private final ServerStatHandler statHandler;
    private float syncedHealth = Float.MIN_VALUE;
    private float lastHealth = -1.0E8F;
    private int lastHungerLevel = -99999999;
    private boolean wasHungry = true;
    private int lastXp = -99999999;
    private int spawnProtectionTicks = 60;
    private ChatVisibility field_8895;
    private boolean chatColors = true;
    private long lastActionTime = 0L;
    private int screenHandlerSyncId;
    public boolean skipPacketSlotUpdates;
    public int ping;
    public boolean killedEnderdragon;

    public ServerPlayerEntity(MinecraftServer var1, ServerWorld var2, GameProfile var3, ServerPlayerInteractionManager var4) {
        super(var2, var3);
        var4.player = this;
        this.interactionManager = var4;
        BlockPos var5 = var2.getWorldSpawnPos();
        int var6 = var5.x;
        int var7 = var5.z;
        int var8 = var5.y;
        if (!var2.dimension.hasNoSkylight && var2.getLevelProperties().getGamemode() != GameMode.ADVENTURE) {
            int var9 = Math.max(5, var1.getSpawnProtectionRadius() - 6);
            var6 += this.random.nextInt(var9 * 2) - var9;
            var7 += this.random.nextInt(var9 * 2) - var9;
            var8 = var2.method_3708(var6, var7);
        }

        this.server = var1;
        this.statHandler = var1.getPlayerManager().createStatHandler(this);
        this.stepHeight = 0.0F;
        this.heightOffset = 0.0F;
        this.refreshPositionAndAngles(var6 + 0.5, var8, var7 + 0.5, 0.0F, 0.0F);

        while (!var2.doesBoxCollide(this, this.boundingBox).isEmpty()) {
            this.updatePosition(this.x, this.y + 1.0, this.z);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("playerGameType", 99)) {
            if (MinecraftServer.getServer().shouldForceGameMode()) {
                this.interactionManager.setGameMode(MinecraftServer.getServer().method_3026());
            } else {
                this.interactionManager.setGameMode(GameMode.setGameModeWithId(var1.getInt("playerGameType")));
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("playerGameType", this.interactionManager.getGameMode().getGameModeId());
    }

    @Override
    public void incrementXp(int var1) {
        super.incrementXp(var1);
        this.lastXp = -1;
    }

    public void listenToScreenHandler() {
        this.openScreenHandler.addListener(this);
    }

    @Override
    protected void method_3203() {
        this.heightOffset = 0.0F;
    }

    @Override
    public float getEyeHeight() {
        return 1.62F;
    }

    @Override
    public void tick() {
        this.interactionManager.tick();
        this.spawnProtectionTicks--;
        if (this.timeUntilRegen > 0) {
            this.timeUntilRegen--;
        }

        this.openScreenHandler.sendContentUpdates();
        if (!this.world.isClient && !this.openScreenHandler.canUse(this)) {
            this.closeHandledScreen();
            this.openScreenHandler = this.playerScreenHandler;
        }

        while (!this.removedEntities.isEmpty()) {
            int var1 = Math.min(this.removedEntities.size(), 127);
            int[] var2 = new int[var1];
            Iterator var3 = this.removedEntities.iterator();
            int var4 = 0;

            while (var3.hasNext() && var4 < var1) {
                var2[var4++] = (Integer)var3.next();
                var3.remove();
            }

            this.networkHandler.sendPacket(new EntitiesDestroyS2CPacket(var2));
        }

        if (!this.loadedChunks.isEmpty()) {
            ArrayList var6 = new ArrayList();
            Iterator var7 = this.loadedChunks.iterator();
            ArrayList var8 = new ArrayList();

            while (var7.hasNext() && var6.size() < ChunkMapS2CPacket.method_7766()) {
                ChunkPos var9 = (ChunkPos)var7.next();
                if (var9 != null) {
                    if (this.world.isPosLoaded(var9.x << 4, 0, var9.z << 4)) {
                        Chunk var5 = this.world.getChunk(var9.x, var9.z);
                        if (var5.isPopulated()) {
                            var6.add(var5);
                            var8.addAll(((ServerWorld)this.world).method_2134(var9.x * 16, 0, var9.z * 16, var9.x * 16 + 16, 256, var9.z * 16 + 16));
                            var7.remove();
                        }
                    }
                } else {
                    var7.remove();
                }
            }

            if (!var6.isEmpty()) {
                this.networkHandler.sendPacket(new ChunkMapS2CPacket(var6));

                for (BlockEntity var12 : var8) {
                    this.updateBlockEntity(var12);
                }

                for (Chunk var13 : var6) {
                    this.getServerWorld().getEntityTracker().method_4410(this, var13);
                }
            }
        }

        if (this.lastActionTime > 0L
            && this.server.getPlayerIdleTimeout() > 0
            && MinecraftServer.getTimeMillis() - this.lastActionTime > this.server.getPlayerIdleTimeout() * 1000 * 60) {
            this.networkHandler.disconnect("You have been idle for too long!");
        }
    }

    public void tickPlayer() {
        try {
            super.tick();

            for (int var1 = 0; var1 < this.inventory.getInvSize(); var1++) {
                ItemStack var6 = this.inventory.getInvStack(var1);
                if (var6 != null && var6.getItem().isNetworkSynced()) {
                    Packet var8 = ((NetworkSyncedItem)var6.getItem()).createSyncPacket(var6, this.world, this);
                    if (var8 != null) {
                        this.networkHandler.sendPacket(var8);
                    }
                }
            }

            if (this.getHealth() != this.lastHealth
                || this.lastHungerLevel != this.hungerManager.getFoodLevel()
                || this.hungerManager.getSaturationLevel() == 0.0F != this.wasHungry) {
                this.networkHandler
                    .sendPacket(new HealthUpdateS2CPacket(this.getHealth(), this.hungerManager.getFoodLevel(), this.hungerManager.getSaturationLevel()));
                this.lastHealth = this.getHealth();
                this.lastHungerLevel = this.hungerManager.getFoodLevel();
                this.wasHungry = this.hungerManager.getSaturationLevel() == 0.0F;
            }

            if (this.getHealth() + this.getAbsorption() != this.syncedHealth) {
                this.syncedHealth = this.getHealth() + this.getAbsorption();

                for (ScoreboardObjective var9 : this.getScoreboard().getObjective(ScoreboardCriterion.HEALTH)) {
                    this.getScoreboard().getPlayerScore(this.getTranslationKey(), var9).method_4867(Arrays.asList(this));
                }
            }

            if (this.totalExperience != this.lastXp) {
                this.lastXp = this.totalExperience;
                this.networkHandler.sendPacket(new ExperienceBarUpdateS2CPacket(this.experienceProgress, this.totalExperience, this.experienceLevel));
            }

            if (this.ticksAlive % 20 * 5 == 0 && !this.getStatHandler().hasAchievement(AchievementsAndCriterions.EXPLORE_ALL_BIOMES)) {
                this.updateExploredBiomes();
            }
        } catch (Throwable var4) {
            CrashReport var2 = CrashReport.create(var4, "Ticking player");
            CrashReportSection var3 = var2.addElement("Player being ticked");
            this.populateCrashReport(var3);
            throw new CrashException(var2);
        }
    }

    protected void updateExploredBiomes() {
        Biome var1 = this.world.getBiome(MathHelper.floor(this.x), MathHelper.floor(this.z));
        if (var1 != null) {
            String var2 = var1.name;
            JsonSet var3 = (JsonSet)this.getStatHandler().getStat(AchievementsAndCriterions.EXPLORE_ALL_BIOMES);
            if (var3 == null) {
                var3 = (JsonSet)this.getStatHandler().setStat(AchievementsAndCriterions.EXPLORE_ALL_BIOMES, new JsonSet());
            }

            var3.add(var2);
            if (this.getStatHandler().hasParentAchievement(AchievementsAndCriterions.EXPLORE_ALL_BIOMES) && var3.size() == Biome.BIOMESET.size()) {
                HashSet var4 = Sets.newHashSet(Biome.BIOMESET);

                for (String var6 : var3) {
                    Iterator var7 = var4.iterator();

                    while (var7.hasNext()) {
                        Biome var8 = (Biome)var7.next();
                        if (var8.name.equals(var6)) {
                            var7.remove();
                        }
                    }

                    if (var4.isEmpty()) {
                        break;
                    }
                }

                if (var4.isEmpty()) {
                    this.incrementStat(AchievementsAndCriterions.EXPLORE_ALL_BIOMES);
                }
            }
        }
    }

    @Override
    public void onKilled(DamageSource var1) {
        this.server.getPlayerManager().sendToAll(this.getDamageTracker().getDeathMessage());
        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }

        for (ScoreboardObjective var4 : this.world.getScoreboard().getObjective(ScoreboardCriterion.DEATH_COUNT)) {
            ScoreboardPlayerScore var5 = this.getScoreboard().getPlayerScore(this.getTranslationKey(), var4);
            var5.incrementScore();
        }

        LivingEntity var6 = this.getOpponent();
        if (var6 != null) {
            int var7 = EntityType.getIdByEntity(var6);
            class_868 var8 = (class_868)EntityType.field_3267.get(var7);
            if (var8 != null) {
                this.incrementStat(var8.field_9083, 1);
            }

            var6.updateKilledAdvancementCriterion(this, this.field_6777);
        }

        this.incrementStat(Stats.DEATHS, 1);
        this.getDamageTracker().update();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        boolean var3 = this.server.isDedicated() && this.server.isPvpEnabled() && "fall".equals(var1.name);
        if (!var3 && this.spawnProtectionTicks > 0 && var1 != DamageSource.OUT_OF_WORLD) {
            return false;
        }

        if (var1 instanceof EntityDamageSource) {
            Entity var4 = var1.getAttacker();
            if (var4 instanceof PlayerEntity && !this.shouldDamagePlayer((PlayerEntity)var4)) {
                return false;
            }

            if (var4 instanceof AbstractArrowEntity) {
                AbstractArrowEntity var5 = (AbstractArrowEntity)var4;
                if (var5.owner instanceof PlayerEntity && !this.shouldDamagePlayer((PlayerEntity)var5.owner)) {
                    return false;
                }
            }
        }

        return super.damage(var1, var2);
    }

    @Override
    public boolean shouldDamagePlayer(PlayerEntity var1) {
        return !this.server.isPvpEnabled() ? false : super.shouldDamagePlayer(var1);
    }

    @Override
    public void teleportToDimension(int var1) {
        if (this.dimension == 1 && var1 == 1) {
            this.incrementStat(AchievementsAndCriterions.THE_END_2);
            this.world.removeEntity(this);
            this.killedEnderdragon = true;
            this.networkHandler.sendPacket(new GameStateChangeS2CPacket(4, 0.0F));
        } else {
            if (this.dimension == 0 && var1 == 1) {
                this.incrementStat(AchievementsAndCriterions.THE_END);
                BlockPos var2 = this.server.getWorld(var1).getWorldSpawn();
                if (var2 != null) {
                    this.networkHandler.requestTeleport(var2.x, var2.y, var2.z, 0.0F, 0.0F);
                }

                var1 = 1;
            } else {
                this.incrementStat(AchievementsAndCriterions.PORTAL);
            }

            this.server.getPlayerManager().teleportToDimension(this, var1);
            this.lastXp = -1;
            this.lastHealth = -1.0F;
            this.lastHungerLevel = -1;
        }
    }

    private void updateBlockEntity(BlockEntity var1) {
        if (var1 != null) {
            Packet var2 = var1.getPacket();
            if (var2 != null) {
                this.networkHandler.sendPacket(var2);
            }
        }
    }

    @Override
    public void sendPickup(Entity var1, int var2) {
        super.sendPickup(var1, var2);
        this.openScreenHandler.sendContentUpdates();
    }

    @Override
    public CanSleepEnum method_3152(int var1, int var2, int var3) {
        CanSleepEnum var4 = super.method_3152(var1, var2, var3);
        if (var4 == CanSleepEnum.OK) {
            BedSleepS2CPacket var5 = new BedSleepS2CPacket(this, var1, var2, var3);
            this.getServerWorld().getEntityTracker().sendToOtherTrackingEntities(this, var5);
            this.networkHandler.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
            this.networkHandler.sendPacket(var5);
        }

        return var4;
    }

    @Override
    public void awaken(boolean var1, boolean var2, boolean var3) {
        if (this.isSleeping()) {
            this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new EntityAnimationS2CPacket(this, 2));
        }

        super.awaken(var1, var2, var3);
        if (this.networkHandler != null) {
            this.networkHandler.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    public void startRiding(Entity var1) {
        super.startRiding(var1);
        this.networkHandler.sendPacket(new EntityAttachS2CPacket(0, this, this.vehicle));
        this.networkHandler.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
    }

    @Override
    protected void method_2489(double var1, boolean var3) {
    }

    public void handleFall(double var1, boolean var3) {
        super.method_2489(var1, var3);
    }

    @Override
    public void method_4572(BlockEntity var1) {
        if (var1 instanceof SignBlockEntity) {
            ((SignBlockEntity)var1).setEditor(this);
            this.networkHandler.sendPacket(new SignEditorOpenS2CPacket(var1.x, var1.y, var1.z));
        }
    }

    private void incrementSyncId() {
        this.screenHandlerSyncId = this.screenHandlerSyncId % 100 + 1;
    }

    @Override
    public void method_3173(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 1, "Crafting", 9, true));
        this.openScreenHandler = new CraftingScreenHandler(this.inventory, this.world, var1, var2, var3);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3198(int var1, int var2, int var3, String var4) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 4, var4 == null ? "" : var4, 9, var4 != null));
        this.openScreenHandler = new EnchantingScreenHandler(this.inventory, this.world, var1, var2, var3);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_4578(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 8, "Repairing", 9, true));
        this.openScreenHandler = new AnvilScreenHandler(this.inventory, this.world, var1, var2, var3, this);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void openInventory(Inventory var1) {
        if (this.openScreenHandler != this.playerScreenHandler) {
            this.closeHandledScreen();
        }

        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 0, var1.getInvName(), var1.getInvSize(), var1.hasCustomName()));
        this.openScreenHandler = new ChestScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_5442(HopperBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 9, var1.getInvName(), var1.getInvSize(), var1.hasCustomName()));
        this.openScreenHandler = new HopperScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_5443(HopperMinecartEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 9, var1.getInvName(), var1.getInvSize(), var1.hasCustomName()));
        this.openScreenHandler = new HopperScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3156(FurnaceBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 2, var1.getInvName(), var1.getInvSize(), var1.hasCustomName()));
        this.openScreenHandler = new FurnaceScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3155(DispenserBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler
            .sendPacket(
                new OpenScreenS2CPacket(
                    this.screenHandlerSyncId, var1 instanceof DropperBlockEntity ? 10 : 3, var1.getInvName(), var1.getInvSize(), var1.hasCustomName()
                )
            );
        this.openScreenHandler = new Generic3x3ScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3154(BrewingStandBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 5, var1.getInvName(), var1.getInvSize(), var1.hasCustomName()));
        this.openScreenHandler = new BrewingScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_4571(BeaconBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 7, var1.getInvName(), var1.getInvSize(), var1.hasCustomName()));
        this.openScreenHandler = new BeaconScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3168(Trader var1, String var2) {
        this.incrementSyncId();
        this.openScreenHandler = new VillagerScreenHandler(this.inventory, var1, this.world);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
        TraderInventory var3 = ((VillagerScreenHandler)this.openScreenHandler).getTraderInventory();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 6, var2 == null ? "" : var2, var3.getInvSize(), var2 != null));
        TraderOfferList var4 = var1.getOffers(this);
        if (var4 != null) {
            PacketByteBuf var5 = new PacketByteBuf(Unpooled.buffer());

            try {
                var5.writeInt(this.screenHandlerSyncId);
                var4.toPacket(var5);
                this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|TrList", var5));
            } catch (IOException var10) {
                LOGGER.error("Couldn't send trade list", var10);
            } finally {
                var5.release();
            }
        }
    }

    @Override
    public void openHorseInventory(HorseBaseEntity var1, Inventory var2) {
        if (this.openScreenHandler != this.playerScreenHandler) {
            this.closeHandledScreen();
        }

        this.incrementSyncId();
        this.networkHandler
            .sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 11, var2.getInvName(), var2.getInvSize(), var2.hasCustomName(), var1.getEntityId()));
        this.openScreenHandler = new HorseScreenHandler(this.inventory, var2, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandler var1, int var2, ItemStack var3) {
        if (!(var1.getSlot(var2) instanceof CraftingResultSlot)) {
            if (!this.skipPacketSlotUpdates) {
                this.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(var1.syncId, var2, var3));
            }
        }
    }

    public void refreshScreenHandler(ScreenHandler var1) {
        this.updateScreenHandler(var1, var1.getStacks());
    }

    @Override
    public void updateScreenHandler(ScreenHandler var1, List var2) {
        this.networkHandler.sendPacket(new InventoryS2CPacket(var1.syncId, var2));
        this.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(-1, -1, this.inventory.getCursorStack()));
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandler var1, int var2, int var3) {
        this.networkHandler.sendPacket(new ScreenHandlerPropertyUpdateS2CPacket(var1.syncId, var2, var3));
    }

    @Override
    public void closeHandledScreen() {
        this.networkHandler.sendPacket(new CloseScreenS2CPacket(this.openScreenHandler.syncId));
        this.closeOpenedScreenHandler();
    }

    public void method_2158() {
        if (!this.skipPacketSlotUpdates) {
            this.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(-1, -1, this.inventory.getCursorStack()));
        }
    }

    public void closeOpenedScreenHandler() {
        this.openScreenHandler.close(this);
        this.openScreenHandler = this.playerScreenHandler;
    }

    public void setVehicleInput(float var1, float var2, boolean var3, boolean var4) {
        if (this.vehicle != null) {
            if (var1 >= -1.0F && var1 <= 1.0F) {
                this.sidewaysSpeed = var1;
            }

            if (var2 >= -1.0F && var2 <= 1.0F) {
                this.forwardSpeed = var2;
            }

            this.jumping = var3;
            this.setSneaking(var4);
        }
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            this.statHandler.addStatLevel(this, var1, var2);

            for (ScoreboardObjective var4 : this.getScoreboard().getObjective(var1.getCriterion())) {
                this.getScoreboard().getPlayerScore(this.getTranslationKey(), var4).incrementScore();
            }

            if (this.statHandler.method_8278()) {
                this.statHandler.method_8273(this);
            }
        }
    }

    public void method_2160() {
        if (this.rider != null) {
            this.rider.startRiding(this);
        }

        if (this.inBed) {
            this.awaken(true, false, false);
        }
    }

    public void markHealthDirty() {
        this.lastHealth = -1.0E8F;
    }

    @Override
    public void addMessage(Text var1) {
        this.networkHandler.sendPacket(new ChatMessageS2CPacket(var1));
    }

    @Override
    protected void useItem() {
        this.networkHandler.sendPacket(new EntityStatusS2CPacket(this, (byte)9));
        super.useItem();
    }

    @Override
    public void setUseItem(ItemStack var1, int var2) {
        super.setUseItem(var1, var2);
        if (var1 != null && var1.getItem() != null && var1.getItem().getUseAction(var1) == UseAction.EAT) {
            this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new EntityAnimationS2CPacket(this, 3));
        }
    }

    @Override
    public void copyFrom(PlayerEntity var1, boolean var2) {
        super.copyFrom(var1, var2);
        this.lastXp = -1;
        this.lastHealth = -1.0F;
        this.lastHungerLevel = -1;
        this.removedEntities.addAll(((ServerPlayerEntity)var1).removedEntities);
    }

    @Override
    protected void method_2582(StatusEffectInstance var1) {
        super.method_2582(var1);
        this.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.getEntityId(), var1));
    }

    @Override
    protected void method_6108(StatusEffectInstance var1, boolean var2) {
        super.method_6108(var1, var2);
        this.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.getEntityId(), var1));
    }

    @Override
    protected void method_2649(StatusEffectInstance var1) {
        super.method_2649(var1);
        this.networkHandler.sendPacket(new RemoveEntityStatusEffectS2CPacket(this.getEntityId(), var1));
    }

    @Override
    public void method_2577(double var1, double var3, double var5) {
        this.networkHandler.requestTeleport(var1, var3, var5, this.yaw, this.pitch);
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new EntityAnimationS2CPacket(var1, 4));
    }

    @Override
    public void addEnchantedHitParticles(Entity var1) {
        this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new EntityAnimationS2CPacket(var1, 5));
    }

    @Override
    public void sendAbilitiesUpdate() {
        if (this.networkHandler != null) {
            this.networkHandler.sendPacket(new PlayerAbilitiesS2CPacket(this.abilities));
        }
    }

    public ServerWorld getServerWorld() {
        return (ServerWorld)this.world;
    }

    @Override
    public void method_3170(GameMode var1) {
        this.interactionManager.setGameMode(var1);
        this.networkHandler.sendPacket(new GameStateChangeS2CPacket(3, var1.getGameModeId()));
    }

    @Override
    public void sendMessage(Text var1) {
        this.networkHandler.sendPacket(new ChatMessageS2CPacket(var1));
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        if ("seed".equals(var2) && !this.server.isDedicated()) {
            return true;
        }

        if (!"tell".equals(var2) && !"help".equals(var2) && !"me".equals(var2)) {
            if (this.server.getPlayerManager().isOperator(this.getGameProfile())) {
                OperatorEntry var3 = (OperatorEntry)this.server.getPlayerManager().getOpList().get(this.getGameProfile());
                return var3 != null ? var3.getPermissionLevel() >= var1 : this.server.getOpPermissionLevel() >= var1;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    public String getIp() {
        String var1 = this.networkHandler.connection.getAddress().toString();
        var1 = var1.substring(var1.indexOf("/") + 1);
        return var1.substring(0, var1.indexOf(":"));
    }

    public void method_2150(ClientSettingsC2SPacket var1) {
        this.language = var1.getLanguage();
        int var2 = 256 >> var1.getPlayerModelBitMask();
        if (var2 > 3 && var2 < 20) {
        }

        this.field_8895 = var1.method_7961();
        this.chatColors = var1.hasChatColors();
        if (this.server.isSinglePlayer() && this.server.getUserName().equals(this.getTranslationKey())) {
            this.server.setDifficulty(var1.method_7963());
        }

        this.method_4574(1, !var1.method_7964());
    }

    public ChatVisibility method_8137() {
        return this.field_8895;
    }

    public void method_8134(String var1) {
        this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|RPack", var1.getBytes(Charsets.UTF_8)));
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.y + 0.5), MathHelper.floor(this.z));
    }

    public void updateLastActionTime() {
        this.lastActionTime = MinecraftServer.getTimeMillis();
    }

    public ServerStatHandler getStatHandler() {
        return this.statHandler;
    }

    public void stopTracking(Entity var1) {
        if (var1 instanceof PlayerEntity) {
            this.networkHandler.sendPacket(new EntitiesDestroyS2CPacket(var1.getEntityId()));
        } else {
            this.removedEntities.add(var1.getEntityId());
        }
    }
}

