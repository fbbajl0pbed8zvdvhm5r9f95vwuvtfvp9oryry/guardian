package net.minecraft.entity.player;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_2290;
import net.minecraft.class_2577;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LockableScreenHandlerFactory;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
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
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.NetworkSyncedItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.s2c.play.BedSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkMapS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.CombatEventS2CPacket;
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
import net.minecraft.network.packet.s2c.play.PlaySoundIdS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackSendS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SetCameraEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.SignEditorOpenS2CPacket;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.screen.HorseScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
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
import net.minecraft.text.TranslatableText;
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
    public final List loadedChunks = Lists.newLinkedList();
    private final List removedEntities = Lists.newLinkedList();
    private final ServerStatHandler statHandler;
    private float syncedHealth = Float.MIN_VALUE;
    private float lastHealth = -1.0E8F;
    private int lastHungerLevel = -99999999;
    private boolean wasHungry = true;
    private int lastXp = -99999999;
    private int spawnProtectionTicks = 60;
    private ChatVisibility field_8895;
    private boolean chatColors = true;
    private long lastActionTime = System.currentTimeMillis();
    private Entity spectatingEntity = null;
    private int screenHandlerSyncId;
    public boolean skipPacketSlotUpdates;
    public int ping;
    public boolean killedEnderdragon;

    public ServerPlayerEntity(MinecraftServer var1, ServerWorld var2, GameProfile var3, ServerPlayerInteractionManager var4) {
        super(var2, var3);
        var4.player = this;
        this.interactionManager = var4;
        BlockPos var5 = var2.getSpawnPos();
        if (!var2.dimension.hasNoSkylight() && var2.getLevelProperties().getGamemode() != GameMode.ADVENTURE) {
            int var6 = Math.max(5, var1.getSpawnProtectionRadius() - 6);
            int var7 = MathHelper.floor(var2.getWorldBorder().getDistanceInsideBorder(var5.getX(), var5.getZ()));
            if (var7 < var6) {
                var6 = var7;
            }

            if (var7 <= 1) {
                var6 = 1;
            }

            var5 = var2.getTopPosition(var5.add(this.random.nextInt(var6 * 2) - var6, 0, this.random.nextInt(var6 * 2) - var6));
        }

        this.server = var1;
        this.statHandler = var1.getPlayerManager().createStatHandler(this);
        this.stepHeight = 0.0F;
        this.refreshPositionAndAngles(var5, 0.0F, 0.0F);

        while (!var2.doesBoxCollide(this, this.getBoundingBox()).isEmpty() && this.y < 255.0) {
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

    @Override
    public void decrementXp(int var1) {
        super.decrementXp(var1);
        this.lastXp = -1;
    }

    public void listenToScreenHandler() {
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void enterCombat() {
        super.enterCombat();
        this.networkHandler.sendPacket(new CombatEventS2CPacket(this.getDamageTracker(), class_2577.ENTER_COMBAT));
    }

    @Override
    public void endCombat() {
        super.endCombat();
        this.networkHandler.sendPacket(new CombatEventS2CPacket(this.getDamageTracker(), class_2577.END_COMBAT));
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
            int var1 = Math.min(this.removedEntities.size(), Integer.MAX_VALUE);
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
            ArrayList var6 = Lists.newArrayList();
            Iterator var8 = this.loadedChunks.iterator();
            ArrayList var9 = Lists.newArrayList();

            while (var8.hasNext() && var6.size() < 10) {
                ChunkPos var10 = (ChunkPos)var8.next();
                if (var10 != null) {
                    if (this.world.blockExists(new BlockPos(var10.x << 4, 0, var10.z << 4))) {
                        Chunk var5 = this.world.getChunk(var10.x, var10.z);
                        if (var5.isPopulated()) {
                            var6.add(var5);
                            var9.addAll(((ServerWorld)this.world).method_2134(var10.x * 16, 0, var10.z * 16, var10.x * 16 + 16, 256, var10.z * 16 + 16));
                            var8.remove();
                        }
                    }
                } else {
                    var8.remove();
                }
            }

            if (!var6.isEmpty()) {
                if (var6.size() == 1) {
                    this.networkHandler.sendPacket(new ChunkDataS2CPacket((Chunk)var6.get(0), true, 65535));
                } else {
                    this.networkHandler.sendPacket(new ChunkMapS2CPacket(var6));
                }

                for (BlockEntity var13 : var9) {
                    this.updateBlockEntity(var13);
                }

                for (Chunk var14 : var6) {
                    this.getServerWorld().getEntityTracker().method_4410(this, var14);
                }
            }
        }

        Entity var7 = this.getSpectatingEntity();
        if (var7 != this) {
            if (!var7.isAlive()) {
                this.method_10763(this);
            } else {
                this.updatePositionAndAngles(var7.x, var7.y, var7.z, var7.yaw, var7.pitch);
                this.server.getPlayerManager().method_2003(this);
                if (this.isSneaking()) {
                    this.method_10763(this);
                }
            }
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
        Biome var1 = this.world.getBiome(new BlockPos(MathHelper.floor(this.x), 0, MathHelper.floor(this.z)));
        String var2 = var1.name;
        JsonSet var3 = (JsonSet)this.getStatHandler().getStat(AchievementsAndCriterions.EXPLORE_ALL_BIOMES);
        if (var3 == null) {
            var3 = (JsonSet)this.getStatHandler().setStat(AchievementsAndCriterions.EXPLORE_ALL_BIOMES, new JsonSet());
        }

        var3.add(var2);
        if (this.getStatHandler().hasParentAchievement(AchievementsAndCriterions.EXPLORE_ALL_BIOMES) && var3.size() >= Biome.BIOMESET.size()) {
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

    @Override
    public void onKilled(DamageSource var1) {
        if (this.world.getGameRules().getBoolean("showDeathMessages")) {
            AbstractTeam var2 = this.getScoreboardTeam();
            if (var2 == null || var2.method_9364() == class_2290.ALWAYS) {
                this.server.getPlayerManager().sendToAll(this.getDamageTracker().getDeathMessage());
            } else if (var2.method_9364() == class_2290.HIDE_FOR_OTHER_TEAMS) {
                this.server.getPlayerManager().sendMessageToTeam(this, this.getDamageTracker().getDeathMessage());
            } else if (var2.method_9364() == class_2290.HIDE_FOR_OWN_TEAM) {
                this.server.getPlayerManager().sendMessageToOtherTeams(this, this.getDamageTracker().getDeathMessage());
            }
        }

        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }

        for (ScoreboardObjective var4 : this.world.getScoreboard().getObjective(ScoreboardCriterion.DEATH_COUNT)) {
            ScoreboardPlayerScore var5 = this.getScoreboard().getPlayerScore(this.getTranslationKey(), var4);
            var5.incrementScore();
        }

        LivingEntity var7 = this.getOpponent();
        if (var7 != null) {
            class_868 var8 = (class_868)EntityType.SPAWN_EGGS.get(EntityType.getIdByEntity(var7));
            if (var8 != null) {
                this.incrementStat(var8.field_9083);
            }

            var7.updateKilledAdvancementCriterion(this, this.field_6777);
        }

        this.incrementStat(Stats.DEATHS);
        this.method_11238(Stats.TIME_SINCE_DEATH);
        this.getDamageTracker().update();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        boolean var3 = this.server.isDedicated() && this.isPvpEnabled() && "fall".equals(var1.name);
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
        return !this.isPvpEnabled() ? false : super.shouldDamagePlayer(var1);
    }

    private boolean isPvpEnabled() {
        return this.server.isPvpEnabled();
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
                BlockPos var2 = this.server.getWorld(var1).getForcedSpawnPoint();
                if (var2 != null) {
                    this.networkHandler.requestTeleport(var2.getX(), var2.getY(), var2.getZ(), 0.0F, 0.0F);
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

    @Override
    public boolean isSpectatedBy(ServerPlayerEntity var1) {
        if (var1.isSpectator()) {
            return this.getSpectatingEntity() == this;
        } else {
            return this.isSpectator() ? false : super.isSpectatedBy(var1);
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
    public CanSleepEnum method_11235(BlockPos var1) {
        CanSleepEnum var2 = super.method_11235(var1);
        if (var2 == CanSleepEnum.OK) {
            BedSleepS2CPacket var3 = new BedSleepS2CPacket(this, var1);
            this.getServerWorld().getEntityTracker().sendToOtherTrackingEntities(this, var3);
            this.networkHandler.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
            this.networkHandler.sendPacket(var3);
        }

        return var2;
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
        Entity var2 = this.vehicle;
        super.startRiding(var1);
        if (var1 != var2) {
            this.networkHandler.sendPacket(new EntityAttachS2CPacket(0, this, this.vehicle));
            this.networkHandler.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    protected void fall(double var1, boolean var3, Block var4, BlockPos var5) {
    }

    public void handleFall(double var1, boolean var3) {
        int var4 = MathHelper.floor(this.x);
        int var5 = MathHelper.floor(this.y - 0.2F);
        int var6 = MathHelper.floor(this.z);
        BlockPos var7 = new BlockPos(var4, var5, var6);
        Block var8 = this.world.getBlockState(var7).getBlock();
        if (var8.getMaterial() == Material.AIR) {
            Block var9 = this.world.getBlockState(var7.down()).getBlock();
            if (var9 instanceof FenceBlock || var9 instanceof WallBlock || var9 instanceof FenceGateBlock) {
                var7 = var7.down();
                var8 = this.world.getBlockState(var7).getBlock();
            }
        }

        super.fall(var1, var3, var8, var7);
    }

    @Override
    public void openEditSignScreen(SignBlockEntity var1) {
        var1.setEditor(this);
        this.networkHandler.sendPacket(new SignEditorOpenS2CPacket(var1.getPos()));
    }

    private void incrementSyncId() {
        this.screenHandlerSyncId = this.screenHandlerSyncId % 100 + 1;
    }

    @Override
    public void openHandledScreen(NamedScreenHandlerFactory var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, var1.getId(), var1.getName()));
        this.openScreenHandler = var1.createScreenHandler(this.inventory, this);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void openInventory(Inventory var1) {
        if (this.openScreenHandler != this.playerScreenHandler) {
            this.closeHandledScreen();
        }

        if (var1 instanceof LockableScreenHandlerFactory) {
            LockableScreenHandlerFactory var2 = (LockableScreenHandlerFactory)var1;
            if (var2.hasLock() && !this.isScreenLocked(var2.getLock()) && !this.isSpectator()) {
                this.networkHandler.sendPacket(new ChatMessageS2CPacket(new TranslatableText("container.isLocked", var1.getName()), (byte)2));
                this.networkHandler.sendPacket(new PlaySoundIdS2CPacket("random.door_close", this.x, this.y, this.z, 1.0F, 1.0F));
                return;
            }
        }

        this.incrementSyncId();
        if (var1 instanceof NamedScreenHandlerFactory) {
            this.networkHandler
                .sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, ((NamedScreenHandlerFactory)var1).getId(), var1.getName(), var1.getInvSize()));
            this.openScreenHandler = ((NamedScreenHandlerFactory)var1).createScreenHandler(this.inventory, this);
        } else {
            this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, "minecraft:container", var1.getName(), var1.getInvSize()));
            this.openScreenHandler = new ChestScreenHandler(this.inventory, var1, this);
        }

        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void openTradingScreen(Trader var1) {
        this.incrementSyncId();
        this.openScreenHandler = new VillagerScreenHandler(this.inventory, var1, this.world);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
        TraderInventory var2 = ((VillagerScreenHandler)this.openScreenHandler).getTraderInventory();
        Text var3 = var1.getName();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, "minecraft:villager", var3, var2.getInvSize()));
        TraderOfferList var4 = var1.getOffers(this);
        if (var4 != null) {
            PacketByteBuf var5 = new PacketByteBuf(Unpooled.buffer());
            var5.writeInt(this.screenHandlerSyncId);
            var4.toPacket(var5);
            this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|TrList", var5));
        }
    }

    @Override
    public void openHorseInventory(HorseBaseEntity var1, Inventory var2) {
        if (this.openScreenHandler != this.playerScreenHandler) {
            this.closeHandledScreen();
        }

        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, "EntityHorse", var2.getName(), var2.getInvSize(), var1.getEntityId()));
        this.openScreenHandler = new HorseScreenHandler(this.inventory, var2, var1, this);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void openBookEditScreen(ItemStack var1) {
        Item var2 = var1.getItem();
        if (var2 == Items.WRITTEN_BOOK) {
            this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|BOpen", new PacketByteBuf(Unpooled.buffer())));
        }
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
    public void onScreenHandlerInventoryUpdate(ScreenHandler var1, Inventory var2) {
        for (int var3 = 0; var3 < var2.getProperties(); var3++) {
            this.networkHandler.sendPacket(new ScreenHandlerPropertyUpdateS2CPacket(var1.syncId, var3, var2.getProperty(var3)));
        }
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
                this.getScoreboard().getPlayerScore(this.getTranslationKey(), var4).incrementScore(var2);
            }

            if (this.statHandler.method_8278()) {
                this.statHandler.method_8273(this);
            }
        }
    }

    @Override
    public void method_11238(Stat var1) {
        if (var1 != null) {
            this.statHandler.setStatLevel(this, var1, 0);

            for (ScoreboardObjective var3 : this.getScoreboard().getObjective(var1.getCriterion())) {
                this.getScoreboard().getPlayerScore(this.getTranslationKey(), var3).setScore(0);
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
    public void refreshPositionAfterTeleport(double var1, double var3, double var5) {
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
            this.updatePotionVisibility();
        }
    }

    public ServerWorld getServerWorld() {
        return (ServerWorld)this.world;
    }

    @Override
    public void method_3170(GameMode var1) {
        this.interactionManager.setGameMode(var1);
        this.networkHandler.sendPacket(new GameStateChangeS2CPacket(3, var1.getGameModeId()));
        if (var1 == GameMode.SPECTATOR) {
            this.startRiding(null);
        } else {
            this.method_10763(this);
        }

        this.sendAbilitiesUpdate();
        this.markEffectsDirty();
    }

    @Override
    public boolean isSpectator() {
        return this.interactionManager.getGameMode() == GameMode.SPECTATOR;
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

        if (!"tell".equals(var2) && !"help".equals(var2) && !"me".equals(var2) && !"trigger".equals(var2)) {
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
        this.field_8895 = var1.method_7961();
        this.chatColors = var1.hasChatColors();
        this.getDataTracker().setProperty(10, (byte)var1.getPlayerModelBitMask());
    }

    public ChatVisibility method_8137() {
        return this.field_8895;
    }

    public void sendResourcePackUrl(String var1, String var2) {
        this.networkHandler.sendPacket(new ResourcePackSendS2CPacket(var1, var2));
    }

    @Override
    public BlockPos getBlockPos() {
        return new BlockPos(this.x, this.y + 0.5, this.z);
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

    @Override
    protected void updatePotionVisibility() {
        if (this.isSpectator()) {
            this.method_10981();
            this.setInvisible(true);
        } else {
            super.updatePotionVisibility();
        }

        this.getServerWorld().getEntityTracker().method_10747(this);
    }

    public Entity getSpectatingEntity() {
        return this.spectatingEntity == null ? this : this.spectatingEntity;
    }

    public void method_10763(Entity var1) {
        Entity var2 = this.getSpectatingEntity();
        this.spectatingEntity = var1 == null ? this : var1;
        if (var2 != this.spectatingEntity) {
            this.networkHandler.sendPacket(new SetCameraEntityS2CPacket(this.spectatingEntity));
            this.refreshPositionAfterTeleport(this.spectatingEntity.x, this.spectatingEntity.y, this.spectatingEntity.z);
        }
    }

    @Override
    public void attack(Entity var1) {
        if (this.interactionManager.getGameMode() == GameMode.SPECTATOR) {
            this.method_10763(var1);
        } else {
            super.attack(var1);
        }
    }

    public long getLastActionTime() {
        return this.lastActionTime;
    }

    public Text getDisplayName() {
        return null;
    }
}

