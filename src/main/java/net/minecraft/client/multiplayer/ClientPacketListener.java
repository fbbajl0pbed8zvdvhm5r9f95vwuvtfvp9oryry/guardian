package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.DebugQueryHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DemoIntroScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.achievement.StatsUpdateListener;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.debug.BeeDebugRenderer;
import net.minecraft.client.renderer.debug.BrainDebugRenderer;
import net.minecraft.client.renderer.debug.GoalSelectorDebugRenderer;
import net.minecraft.client.renderer.debug.NeighborsUpdateRenderer;
import net.minecraft.client.renderer.debug.WorldGenAttemptRenderer;
import net.minecraft.client.resources.sounds.BeeAggressiveSoundInstance;
import net.minecraft.client.resources.sounds.BeeFlyingSoundInstance;
import net.minecraft.client.resources.sounds.GuardianAttackSoundInstance;
import net.minecraft.client.resources.sounds.MinecartSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.searchtree.MutableSearchTree;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.PositionImpl;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAddExperienceOrbPacket;
import net.minecraft.network.protocol.game.ClientboundAddMobPacket;
import net.minecraft.network.protocol.game.ClientboundAddPaintingPacket;
import net.minecraft.network.protocol.game.ClientboundAddPlayerPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.network.protocol.game.ClientboundBlockBreakAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundChatPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundContainerAckPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundCustomSoundPacket;
import net.minecraft.network.protocol.game.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundHorseScreenOpenPacket;
import net.minecraft.network.protocol.game.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRecipePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundResourcePackPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSelectAdvancementsTabPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.network.protocol.game.ClientboundTagQueryPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundContainerAckPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundResourcePackPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagManager;
import net.minecraft.util.Mth;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import net.minecraft.world.entity.vehicle.MinecartSpawner;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientPacketListener implements ClientGamePacketListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;
    private final GameProfile localGameProfile;
    private final Screen callbackScreen;
    private Minecraft minecraft;
    private ClientLevel level;
    private ClientLevel.ClientLevelData levelData;
    private boolean started;
    private final Map<UUID, PlayerInfo> playerInfoMap = Maps.newHashMap();
    private final ClientAdvancements advancements;
    private final ClientSuggestionProvider suggestionsProvider;
    private TagManager tags = new TagManager();
    private final DebugQueryHandler debugQueryHandler = new DebugQueryHandler(this);
    private int serverChunkRadius = 3;
    private final Random random = new Random();
    private CommandDispatcher<SharedSuggestionProvider> commands = new CommandDispatcher();
    private final RecipeManager recipeManager = new RecipeManager();
    private final UUID id = UUID.randomUUID();
    private Set<ResourceKey<Level>> levels;
    private RegistryAccess registryAccess = RegistryAccess.builtin();

    public ClientPacketListener(Minecraft minecraft, Screen screen, Connection connection, GameProfile gameProfile) {
        this.minecraft = minecraft;
        this.callbackScreen = screen;
        this.connection = connection;
        this.localGameProfile = gameProfile;
        this.advancements = new ClientAdvancements(minecraft);
        this.suggestionsProvider = new ClientSuggestionProvider(this, minecraft);
    }

    public ClientSuggestionProvider getSuggestionsProvider() {
        return this.suggestionsProvider;
    }

    public void cleanup() {
        this.level = null;
    }

    public RecipeManager getRecipeManager() {
        return this.recipeManager;
    }

    public void handleLogin(ClientboundLoginPacket clientboundLoginPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundLoginPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.gameMode = new MultiPlayerGameMode(this.minecraft, this);
        if (!this.connection.isMemoryConnection()) {
            BlockTags.resetToEmpty();
            ItemTags.resetToEmpty();
            FluidTags.resetToEmpty();
            EntityTypeTags.resetToEmpty();
        }

        ArrayList<ResourceKey<Level>> arrayList = Lists.newArrayList((Iterable)clientboundLoginPacket.levels());
        Collections.shuffle(arrayList);
        this.levels = Sets.newLinkedHashSet(arrayList);
        this.registryAccess = clientboundLoginPacket.registryAccess();
        ResourceKey<DimensionType> resourceKey = clientboundLoginPacket.getDimensionType();
        ResourceKey<Level> resourceKey2 = clientboundLoginPacket.getDimension();
        DimensionType dimensionType = (DimensionType)this.registryAccess.dimensionTypes().get(resourceKey);
        this.serverChunkRadius = clientboundLoginPacket.getChunkRadius();
        boolean bl = clientboundLoginPacket.isDebug();
        boolean bl2 = clientboundLoginPacket.isFlat();
        ClientLevel.ClientLevelData clientLevelData = new ClientLevel.ClientLevelData(Difficulty.NORMAL, clientboundLoginPacket.isHardcore(), bl2);
        this.levelData = clientLevelData;
        this.level = new ClientLevel(this, clientLevelData, resourceKey2, resourceKey, dimensionType, this.serverChunkRadius, this.minecraft::getProfiler, this.minecraft.levelRenderer, bl, clientboundLoginPacket.getSeed());
        this.minecraft.setLevel(this.level);
        if (this.minecraft.player == null) {
            this.minecraft.player = this.minecraft.gameMode.createPlayer(this.level, new StatsCounter(), new ClientRecipeBook(this.level.getRecipeManager()));
            this.minecraft.player.yRot = -180.0F;
            if (this.minecraft.getSingleplayerServer() != null) {
                this.minecraft.getSingleplayerServer().setUUID(this.minecraft.player.getUUID());
            }
        }

        this.minecraft.debugRenderer.clear();
        this.minecraft.player.resetPos();
        int i = clientboundLoginPacket.getPlayerId();
        this.level.addPlayer(i, this.minecraft.player);
        this.minecraft.player.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.gameMode.adjustPlayer(this.minecraft.player);
        this.minecraft.cameraEntity = this.minecraft.player;
        this.minecraft.setScreen(new ReceivingLevelScreen());
        this.minecraft.player.setId(i);
        this.minecraft.player.setReducedDebugInfo(clientboundLoginPacket.isReducedDebugInfo());
        this.minecraft.player.setShowDeathScreen(clientboundLoginPacket.shouldShowDeathScreen());
        this.minecraft.gameMode.setLocalMode(clientboundLoginPacket.getGameType());
        this.minecraft.gameMode.setPreviousLocalMode(clientboundLoginPacket.getPreviousGameType());
        this.minecraft.options.broadcastOptions();
        this.connection.send(new ServerboundCustomPayloadPacket(ServerboundCustomPayloadPacket.BRAND, (new FriendlyByteBuf(Unpooled.buffer())).writeUtf(ClientBrandRetriever.getClientModName())));
        this.minecraft.getGame().onStartGameSession();
    }

    public void handleAddEntity(ClientboundAddEntityPacket clientboundAddEntityPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundAddEntityPacket, this, (BlockableEventLoop)this.minecraft);
        double d = clientboundAddEntityPacket.getX();
        double e = clientboundAddEntityPacket.getY();
        double f = clientboundAddEntityPacket.getZ();
        EntityType<?> entityType = clientboundAddEntityPacket.getType();
        Object entity41;
        if (entityType == EntityType.CHEST_MINECART) {
            entity41 = new MinecartChest(this.level, d, e, f);
        } else if (entityType == EntityType.FURNACE_MINECART) {
            entity41 = new MinecartFurnace(this.level, d, e, f);
        } else if (entityType == EntityType.TNT_MINECART) {
            entity41 = new MinecartTNT(this.level, d, e, f);
        } else if (entityType == EntityType.SPAWNER_MINECART) {
            entity41 = new MinecartSpawner(this.level, d, e, f);
        } else if (entityType == EntityType.HOPPER_MINECART) {
            entity41 = new MinecartHopper(this.level, d, e, f);
        } else if (entityType == EntityType.COMMAND_BLOCK_MINECART) {
            entity41 = new MinecartCommandBlock(this.level, d, e, f);
        } else if (entityType == EntityType.MINECART) {
            entity41 = new Minecart(this.level, d, e, f);
        } else {
            Entity entity16;
            if (entityType == EntityType.FISHING_BOBBER) {
                entity16 = this.level.getEntity(clientboundAddEntityPacket.getData());
                if (entity16 instanceof Player) {
                    entity41 = new FishingHook(this.level, (Player)entity16, d, e, f);
                } else {
                    entity41 = null;
                }
            } else if (entityType == EntityType.ARROW) {
                entity41 = new Arrow(this.level, d, e, f);
                entity16 = this.level.getEntity(clientboundAddEntityPacket.getData());
                if (entity16 != null) {
                    ((AbstractArrow)entity41).setOwner(entity16);
                }
            } else if (entityType == EntityType.SPECTRAL_ARROW) {
                entity41 = new SpectralArrow(this.level, d, e, f);
                entity16 = this.level.getEntity(clientboundAddEntityPacket.getData());
                if (entity16 != null) {
                    ((AbstractArrow)entity41).setOwner(entity16);
                }
            } else if (entityType == EntityType.TRIDENT) {
                entity41 = new ThrownTrident(this.level, d, e, f);
                entity16 = this.level.getEntity(clientboundAddEntityPacket.getData());
                if (entity16 != null) {
                    ((AbstractArrow)entity41).setOwner(entity16);
                }
            } else if (entityType == EntityType.SNOWBALL) {
                entity41 = new Snowball(this.level, d, e, f);
            } else if (entityType == EntityType.LLAMA_SPIT) {
                entity41 = new LlamaSpit(this.level, d, e, f, clientboundAddEntityPacket.getXa(), clientboundAddEntityPacket.getYa(), clientboundAddEntityPacket.getZa());
            } else if (entityType == EntityType.ITEM_FRAME) {
                entity41 = new ItemFrame(this.level, new BlockPos(d, e, f), Direction.from3DDataValue(clientboundAddEntityPacket.getData()));
            } else if (entityType == EntityType.LEASH_KNOT) {
                entity41 = new LeashFenceKnotEntity(this.level, new BlockPos(d, e, f));
            } else if (entityType == EntityType.ENDER_PEARL) {
                entity41 = new ThrownEnderpearl(this.level, d, e, f);
            } else if (entityType == EntityType.EYE_OF_ENDER) {
                entity41 = new EyeOfEnder(this.level, d, e, f);
            } else if (entityType == EntityType.FIREWORK_ROCKET) {
                entity41 = new FireworkRocketEntity(this.level, d, e, f, ItemStack.EMPTY);
            } else if (entityType == EntityType.FIREBALL) {
                entity41 = new LargeFireball(this.level, d, e, f, clientboundAddEntityPacket.getXa(), clientboundAddEntityPacket.getYa(), clientboundAddEntityPacket.getZa());
            } else if (entityType == EntityType.DRAGON_FIREBALL) {
                entity41 = new DragonFireball(this.level, d, e, f, clientboundAddEntityPacket.getXa(), clientboundAddEntityPacket.getYa(), clientboundAddEntityPacket.getZa());
            } else if (entityType == EntityType.SMALL_FIREBALL) {
                entity41 = new SmallFireball(this.level, d, e, f, clientboundAddEntityPacket.getXa(), clientboundAddEntityPacket.getYa(), clientboundAddEntityPacket.getZa());
            } else if (entityType == EntityType.WITHER_SKULL) {
                entity41 = new WitherSkull(this.level, d, e, f, clientboundAddEntityPacket.getXa(), clientboundAddEntityPacket.getYa(), clientboundAddEntityPacket.getZa());
            } else if (entityType == EntityType.SHULKER_BULLET) {
                entity41 = new ShulkerBullet(this.level, d, e, f, clientboundAddEntityPacket.getXa(), clientboundAddEntityPacket.getYa(), clientboundAddEntityPacket.getZa());
            } else if (entityType == EntityType.EGG) {
                entity41 = new ThrownEgg(this.level, d, e, f);
            } else if (entityType == EntityType.EVOKER_FANGS) {
                entity41 = new EvokerFangs(this.level, d, e, f, 0.0F, 0, (LivingEntity)null);
            } else if (entityType == EntityType.POTION) {
                entity41 = new ThrownPotion(this.level, d, e, f);
            } else if (entityType == EntityType.EXPERIENCE_BOTTLE) {
                entity41 = new ThrownExperienceBottle(this.level, d, e, f);
            } else if (entityType == EntityType.BOAT) {
                entity41 = new Boat(this.level, d, e, f);
            } else if (entityType == EntityType.TNT) {
                entity41 = new PrimedTnt(this.level, d, e, f, (LivingEntity)null);
            } else if (entityType == EntityType.ARMOR_STAND) {
                entity41 = new ArmorStand(this.level, d, e, f);
            } else if (entityType == EntityType.END_CRYSTAL) {
                entity41 = new EndCrystal(this.level, d, e, f);
            } else if (entityType == EntityType.ITEM) {
                entity41 = new ItemEntity(this.level, d, e, f);
            } else if (entityType == EntityType.FALLING_BLOCK) {
                entity41 = new FallingBlockEntity(this.level, d, e, f, Block.stateById(clientboundAddEntityPacket.getData()));
            } else if (entityType == EntityType.AREA_EFFECT_CLOUD) {
                entity41 = new AreaEffectCloud(this.level, d, e, f);
            } else if (entityType == EntityType.LIGHTNING_BOLT) {
                entity41 = new LightningBolt(EntityType.LIGHTNING_BOLT, this.level);
            } else {
                entity41 = null;
            }
        }

        if (entity41 != null) {
            int i = clientboundAddEntityPacket.getId();
            ((Entity)entity41).setPacketCoordinates(d, e, f);
            ((Entity)entity41).moveTo(d, e, f);
            ((Entity)entity41).xRot = (float)(clientboundAddEntityPacket.getxRot() * 360) / 256.0F;
            ((Entity)entity41).yRot = (float)(clientboundAddEntityPacket.getyRot() * 360) / 256.0F;
            ((Entity)entity41).setId(i);
            ((Entity)entity41).setUUID(clientboundAddEntityPacket.getUUID());
            this.level.putNonPlayerEntity(i, (Entity)entity41);
            if (entity41 instanceof AbstractMinecart) {
                this.minecraft.getSoundManager().play(new MinecartSoundInstance((AbstractMinecart)entity41));
            }
        }

    }

    public void handleAddExperienceOrb(ClientboundAddExperienceOrbPacket clientboundAddExperienceOrbPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundAddExperienceOrbPacket, this, (BlockableEventLoop)this.minecraft);
        double d = clientboundAddExperienceOrbPacket.getX();
        double e = clientboundAddExperienceOrbPacket.getY();
        double f = clientboundAddExperienceOrbPacket.getZ();
        Entity entity = new ExperienceOrb(this.level, d, e, f, clientboundAddExperienceOrbPacket.getValue());
        entity.setPacketCoordinates(d, e, f);
        entity.yRot = 0.0F;
        entity.xRot = 0.0F;
        entity.setId(clientboundAddExperienceOrbPacket.getId());
        this.level.putNonPlayerEntity(clientboundAddExperienceOrbPacket.getId(), entity);
    }

    public void handleAddPainting(ClientboundAddPaintingPacket clientboundAddPaintingPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundAddPaintingPacket, this, (BlockableEventLoop)this.minecraft);
        Painting painting = new Painting(this.level, clientboundAddPaintingPacket.getPos(), clientboundAddPaintingPacket.getDirection(), clientboundAddPaintingPacket.getMotive());
        painting.setId(clientboundAddPaintingPacket.getId());
        painting.setUUID(clientboundAddPaintingPacket.getUUID());
        this.level.putNonPlayerEntity(clientboundAddPaintingPacket.getId(), painting);
    }

    public void handleSetEntityMotion(ClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetEntityMotionPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundSetEntityMotionPacket.getId());
        if (entity != null) {
            entity.lerpMotion((double)clientboundSetEntityMotionPacket.getXa() / 8000.0, (double)clientboundSetEntityMotionPacket.getYa() / 8000.0, (double)clientboundSetEntityMotionPacket.getZa() / 8000.0);
        }
    }

    public void handleSetEntityData(ClientboundSetEntityDataPacket clientboundSetEntityDataPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetEntityDataPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundSetEntityDataPacket.getId());
        if (entity != null && clientboundSetEntityDataPacket.getUnpackedData() != null) {
            entity.getEntityData().assignValues(clientboundSetEntityDataPacket.getUnpackedData());
        }

    }

    public void handleAddPlayer(ClientboundAddPlayerPacket clientboundAddPlayerPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundAddPlayerPacket, this, (BlockableEventLoop)this.minecraft);
        double d = clientboundAddPlayerPacket.getX();
        double e = clientboundAddPlayerPacket.getY();
        double f = clientboundAddPlayerPacket.getZ();
        float g = (float)(clientboundAddPlayerPacket.getyRot() * 360) / 256.0F;
        float h = (float)(clientboundAddPlayerPacket.getxRot() * 360) / 256.0F;
        int i = clientboundAddPlayerPacket.getEntityId();
        RemotePlayer remotePlayer = new RemotePlayer(this.minecraft.level, this.getPlayerInfo(clientboundAddPlayerPacket.getPlayerId()).getProfile());
        remotePlayer.setId(i);
        remotePlayer.setPosAndOldPos(d, e, f);
        remotePlayer.setPacketCoordinates(d, e, f);
        remotePlayer.absMoveTo(d, e, f, g, h);
        this.level.addPlayer(i, remotePlayer);
    }

    public void handleTeleportEntity(ClientboundTeleportEntityPacket clientboundTeleportEntityPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundTeleportEntityPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundTeleportEntityPacket.getId());
        if (entity != null) {
            double d = clientboundTeleportEntityPacket.getX();
            double e = clientboundTeleportEntityPacket.getY();
            double f = clientboundTeleportEntityPacket.getZ();
            entity.setPacketCoordinates(d, e, f);
            if (!entity.isControlledByLocalInstance()) {
                float g = (float)(clientboundTeleportEntityPacket.getyRot() * 360) / 256.0F;
                float h = (float)(clientboundTeleportEntityPacket.getxRot() * 360) / 256.0F;
                if (!(Math.abs(entity.getX() - d) >= 0.03125) && !(Math.abs(entity.getY() - e) >= 0.015625) && !(Math.abs(entity.getZ() - f) >= 0.03125)) {
                    entity.lerpTo(entity.getX(), entity.getY(), entity.getZ(), g, h, 3, true);
                } else {
                    entity.lerpTo(d, e, f, g, h, 3, true);
                }

                entity.setOnGround(clientboundTeleportEntityPacket.isOnGround());
            }

        }
    }

    public void handleSetCarriedItem(ClientboundSetCarriedItemPacket clientboundSetCarriedItemPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetCarriedItemPacket, this, (BlockableEventLoop)this.minecraft);
        if (Inventory.isHotbarSlot(clientboundSetCarriedItemPacket.getSlot())) {
            this.minecraft.player.inventory.selected = clientboundSetCarriedItemPacket.getSlot();
        }

    }

    public void handleMoveEntity(ClientboundMoveEntityPacket clientboundMoveEntityPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundMoveEntityPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = clientboundMoveEntityPacket.getEntity(this.level);
        if (entity != null) {
            if (!entity.isControlledByLocalInstance()) {
                float i;
                if (clientboundMoveEntityPacket.hasPosition()) {
                    entity.xp += (long)clientboundMoveEntityPacket.getXa();
                    entity.yp += (long)clientboundMoveEntityPacket.getYa();
                    entity.zp += (long)clientboundMoveEntityPacket.getZa();
                    Vec3 vec3 = ClientboundMoveEntityPacket.packetToEntity(entity.xp, entity.yp, entity.zp);
                    i = clientboundMoveEntityPacket.hasRotation() ? (float)(clientboundMoveEntityPacket.getyRot() * 360) / 256.0F : entity.yRot;
                    float g = clientboundMoveEntityPacket.hasRotation() ? (float)(clientboundMoveEntityPacket.getxRot() * 360) / 256.0F : entity.xRot;
                    entity.lerpTo(vec3.x, vec3.y, vec3.z, i, g, 3, false);
                } else if (clientboundMoveEntityPacket.hasRotation()) {
                    float h = (float)(clientboundMoveEntityPacket.getyRot() * 360) / 256.0F;
                    i = (float)(clientboundMoveEntityPacket.getxRot() * 360) / 256.0F;
                    entity.lerpTo(entity.getX(), entity.getY(), entity.getZ(), h, i, 3, false);
                }

                entity.setOnGround(clientboundMoveEntityPacket.isOnGround());
            }

        }
    }

    public void handleRotateMob(ClientboundRotateHeadPacket clientboundRotateHeadPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundRotateHeadPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = clientboundRotateHeadPacket.getEntity(this.level);
        if (entity != null) {
            float f = (float)(clientboundRotateHeadPacket.getYHeadRot() * 360) / 256.0F;
            entity.lerpHeadTo(f, 3);
        }
    }

    public void handleRemoveEntity(ClientboundRemoveEntitiesPacket clientboundRemoveEntitiesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundRemoveEntitiesPacket, this, (BlockableEventLoop)this.minecraft);

        for(int i = 0; i < clientboundRemoveEntitiesPacket.getEntityIds().length; ++i) {
            int j = clientboundRemoveEntitiesPacket.getEntityIds()[i];
            this.level.removeEntity(j);
        }

    }

    public void handleMovePlayer(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPlayerPositionPacket, this, (BlockableEventLoop)this.minecraft);
        Player player = this.minecraft.player;
        Vec3 vec3 = player.getDeltaMovement();
        boolean bl = clientboundPlayerPositionPacket.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.X);
        boolean bl2 = clientboundPlayerPositionPacket.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.Y);
        boolean bl3 = clientboundPlayerPositionPacket.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.Z);
        double f;
        double g;
        if (bl) {
            f = vec3.x();
            g = player.getX() + clientboundPlayerPositionPacket.getX();
            player.xOld += clientboundPlayerPositionPacket.getX();
        } else {
            f = 0.0;
            g = clientboundPlayerPositionPacket.getX();
            player.xOld = g;
        }

        double j;
        double k;
        if (bl2) {
            j = vec3.y();
            k = player.getY() + clientboundPlayerPositionPacket.getY();
            player.yOld += clientboundPlayerPositionPacket.getY();
        } else {
            j = 0.0;
            k = clientboundPlayerPositionPacket.getY();
            player.yOld = k;
        }

        double n;
        double o;
        if (bl3) {
            n = vec3.z();
            o = player.getZ() + clientboundPlayerPositionPacket.getZ();
            player.zOld += clientboundPlayerPositionPacket.getZ();
        } else {
            n = 0.0;
            o = clientboundPlayerPositionPacket.getZ();
            player.zOld = o;
        }

        if (player.tickCount > 0 && player.getVehicle() != null) {
            player.removeVehicle();
        }

        player.setPosRaw(g, k, o);
        player.xo = g;
        player.yo = k;
        player.zo = o;
        player.setDeltaMovement(f, j, n);
        float p = clientboundPlayerPositionPacket.getYRot();
        float q = clientboundPlayerPositionPacket.getXRot();
        if (clientboundPlayerPositionPacket.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.X_ROT)) {
            q += player.xRot;
        }

        if (clientboundPlayerPositionPacket.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.Y_ROT)) {
            p += player.yRot;
        }

        player.absMoveTo(g, k, o, p, q);
        this.connection.send(new ServerboundAcceptTeleportationPacket(clientboundPlayerPositionPacket.getId()));
        this.connection.send(new ServerboundMovePlayerPacket.PosRot(player.getX(), player.getY(), player.getZ(), player.yRot, player.xRot, false));
        if (!this.started) {
            this.started = true;
            this.minecraft.setScreen((Screen)null);
        }

    }

    public void handleChunkBlocksUpdate(ClientboundChunkBlocksUpdatePacket clientboundChunkBlocksUpdatePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundChunkBlocksUpdatePacket, this, (BlockableEventLoop)this.minecraft);
        ClientboundChunkBlocksUpdatePacket.BlockUpdate[] var2 = clientboundChunkBlocksUpdatePacket.getUpdates();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            ClientboundChunkBlocksUpdatePacket.BlockUpdate blockUpdate = var2[var4];
            this.level.setKnownState(blockUpdate.getPos(), blockUpdate.getBlock());
        }

    }

    public void handleLevelChunk(ClientboundLevelChunkPacket clientboundLevelChunkPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundLevelChunkPacket, this, (BlockableEventLoop)this.minecraft);
        int i = clientboundLevelChunkPacket.getX();
        int j = clientboundLevelChunkPacket.getZ();
        LevelChunk levelChunk = this.level.getChunkSource().replaceWithPacketData(i, j, clientboundLevelChunkPacket.getBiomes(), clientboundLevelChunkPacket.getReadBuffer(), clientboundLevelChunkPacket.getHeightmaps(), clientboundLevelChunkPacket.getAvailableSections(), clientboundLevelChunkPacket.isFullChunk());
        if (levelChunk != null && clientboundLevelChunkPacket.isFullChunk()) {
            this.level.reAddEntitiesToChunk(levelChunk);
        }

        int l;
        for(l = 0; l < 16; ++l) {
            this.level.setSectionDirtyWithNeighbors(i, l, j);
        }

        Iterator var9 = clientboundLevelChunkPacket.getBlockEntitiesTags().iterator();

        while(var9.hasNext()) {
            CompoundTag compoundTag = (CompoundTag)var9.next();
            BlockPos blockPos = new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z"));
            BlockEntity blockEntity = this.level.getBlockEntity(blockPos);
            if (blockEntity != null) {
                blockEntity.load(this.level.getBlockState(blockPos), compoundTag);
            }
        }

        if (!clientboundLevelChunkPacket.forgetOldData()) {
            this.level.getLightEngine().enableLightSources(levelChunk.getPos(), false);
            l = clientboundLevelChunkPacket.getAvailableSections();

            for(int m = 0; m < 16; ++m) {
                if ((l & 1 << m) != 0) {
                    this.level.getLightEngine().queueSectionData(LightLayer.BLOCK, SectionPos.of(levelChunk.getPos(), m), new DataLayer(), false);
                    this.level.getLightEngine().queueSectionData(LightLayer.SKY, SectionPos.of(levelChunk.getPos(), m), new DataLayer(), false);
                }
            }

            this.level.getLightEngine().runUpdates(Integer.MAX_VALUE, true, true);
            this.level.getLightEngine().enableLightSources(levelChunk.getPos(), true);
            levelChunk.getLights().forEach((blockPosx) -> {
                this.level.getLightEngine().onBlockEmissionIncrease(blockPosx, levelChunk.getLightEmission(blockPosx));
            });
        }

    }

    public void handleForgetLevelChunk(ClientboundForgetLevelChunkPacket clientboundForgetLevelChunkPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundForgetLevelChunkPacket, this, (BlockableEventLoop)this.minecraft);
        int i = clientboundForgetLevelChunkPacket.getX();
        int j = clientboundForgetLevelChunkPacket.getZ();
        ClientChunkCache clientChunkCache = this.level.getChunkSource();
        clientChunkCache.drop(i, j);
        LevelLightEngine levelLightEngine = clientChunkCache.getLightEngine();

        for(int k = 0; k < 16; ++k) {
            this.level.setSectionDirtyWithNeighbors(i, k, j);
            levelLightEngine.updateSectionStatus(SectionPos.of(i, k, j), true);
        }

        levelLightEngine.enableLightSources(new ChunkPos(i, j), false);
    }

    public void handleBlockUpdate(ClientboundBlockUpdatePacket clientboundBlockUpdatePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundBlockUpdatePacket, this, (BlockableEventLoop)this.minecraft);
        this.level.setKnownState(clientboundBlockUpdatePacket.getPos(), clientboundBlockUpdatePacket.getBlockState());
    }

    public void handleDisconnect(ClientboundDisconnectPacket clientboundDisconnectPacket) {
        this.connection.disconnect(clientboundDisconnectPacket.getReason());
    }

    public void onDisconnect(Component component) {
        this.minecraft.clearLevel();
        if (this.callbackScreen != null) {
            if (this.callbackScreen instanceof RealmsScreen) {
                this.minecraft.setScreen(new DisconnectedRealmsScreen(this.callbackScreen, "disconnect.lost", component));
            } else {
                this.minecraft.setScreen(new DisconnectedScreen(this.callbackScreen, "disconnect.lost", component));
            }
        } else {
            this.minecraft.setScreen(new DisconnectedScreen(new JoinMultiplayerScreen(new TitleScreen()), "disconnect.lost", component));
        }

    }

    public void send(Packet<?> packet) {
        this.connection.send(packet);
    }

    public void handleTakeItemEntity(ClientboundTakeItemEntityPacket clientboundTakeItemEntityPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundTakeItemEntityPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundTakeItemEntityPacket.getItemId());
        LivingEntity livingEntity = (LivingEntity)this.level.getEntity(clientboundTakeItemEntityPacket.getPlayerId());
        if (livingEntity == null) {
            livingEntity = this.minecraft.player;
        }

        if (entity != null) {
            if (entity instanceof ExperienceOrb) {
                this.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.1F, (this.random.nextFloat() - this.random.nextFloat()) * 0.35F + 0.9F, false);
            } else {
                this.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 1.4F + 2.0F, false);
            }

            this.minecraft.particleEngine.add(new ItemPickupParticle(this.minecraft.getEntityRenderDispatcher(), this.minecraft.renderBuffers(), this.level, entity, (Entity)livingEntity));
            if (entity instanceof ItemEntity) {
                ItemEntity itemEntity = (ItemEntity)entity;
                ItemStack itemStack = itemEntity.getItem();
                itemStack.shrink(clientboundTakeItemEntityPacket.getAmount());
                if (itemStack.isEmpty()) {
                    this.level.removeEntity(clientboundTakeItemEntityPacket.getItemId());
                }
            } else {
                this.level.removeEntity(clientboundTakeItemEntityPacket.getItemId());
            }
        }

    }

    public void handleChat(ClientboundChatPacket clientboundChatPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundChatPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.gui.handleChat(clientboundChatPacket.getType(), clientboundChatPacket.getMessage(), clientboundChatPacket.getSender());
    }

    public void handleAnimate(ClientboundAnimatePacket clientboundAnimatePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundAnimatePacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundAnimatePacket.getId());
        if (entity != null) {
            LivingEntity livingEntity2;
            if (clientboundAnimatePacket.getAction() == 0) {
                livingEntity2 = (LivingEntity)entity;
                livingEntity2.swing(InteractionHand.MAIN_HAND);
            } else if (clientboundAnimatePacket.getAction() == 3) {
                livingEntity2 = (LivingEntity)entity;
                livingEntity2.swing(InteractionHand.OFF_HAND);
            } else if (clientboundAnimatePacket.getAction() == 1) {
                entity.animateHurt();
            } else if (clientboundAnimatePacket.getAction() == 2) {
                Player player = (Player)entity;
                player.stopSleepInBed(false, false);
            } else if (clientboundAnimatePacket.getAction() == 4) {
                this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.CRIT);
            } else if (clientboundAnimatePacket.getAction() == 5) {
                this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.ENCHANTED_HIT);
            }

        }
    }

    public void handleAddMob(ClientboundAddMobPacket clientboundAddMobPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundAddMobPacket, this, (BlockableEventLoop)this.minecraft);
        double d = clientboundAddMobPacket.getX();
        double e = clientboundAddMobPacket.getY();
        double f = clientboundAddMobPacket.getZ();
        float g = (float)(clientboundAddMobPacket.getyRot() * 360) / 256.0F;
        float h = (float)(clientboundAddMobPacket.getxRot() * 360) / 256.0F;
        LivingEntity livingEntity = (LivingEntity)EntityType.create(clientboundAddMobPacket.getType(), this.minecraft.level);
        if (livingEntity != null) {
            livingEntity.setPacketCoordinates(d, e, f);
            livingEntity.yBodyRot = (float)(clientboundAddMobPacket.getyHeadRot() * 360) / 256.0F;
            livingEntity.yHeadRot = (float)(clientboundAddMobPacket.getyHeadRot() * 360) / 256.0F;
            if (livingEntity instanceof EnderDragon) {
                EnderDragonPart[] enderDragonParts = ((EnderDragon)livingEntity).getSubEntities();

                for(int i = 0; i < enderDragonParts.length; ++i) {
                    enderDragonParts[i].setId(i + clientboundAddMobPacket.getId());
                }
            }

            livingEntity.setId(clientboundAddMobPacket.getId());
            livingEntity.setUUID(clientboundAddMobPacket.getUUID());
            livingEntity.absMoveTo(d, e, f, g, h);
            livingEntity.setDeltaMovement((double)((float)clientboundAddMobPacket.getXd() / 8000.0F), (double)((float)clientboundAddMobPacket.getYd() / 8000.0F), (double)((float)clientboundAddMobPacket.getZd() / 8000.0F));
            this.level.putNonPlayerEntity(clientboundAddMobPacket.getId(), livingEntity);
            if (livingEntity instanceof Bee) {
                boolean bl = ((Bee)livingEntity).isAngry();
                Object beeSoundInstance2;
                if (bl) {
                    beeSoundInstance2 = new BeeAggressiveSoundInstance((Bee)livingEntity);
                } else {
                    beeSoundInstance2 = new BeeFlyingSoundInstance((Bee)livingEntity);
                }

                this.minecraft.getSoundManager().queueTickingSound((TickableSoundInstance)beeSoundInstance2);
            }
        } else {
            LOGGER.warn((String)"Skipping Entity with id {}", (Object)clientboundAddMobPacket.getType());
        }

    }

    public void handleSetTime(ClientboundSetTimePacket clientboundSetTimePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetTimePacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.level.setGameTime(clientboundSetTimePacket.getGameTime());
        this.minecraft.level.setDayTime(clientboundSetTimePacket.getDayTime());
    }

    public void handleSetSpawn(ClientboundSetDefaultSpawnPositionPacket clientboundSetDefaultSpawnPositionPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetDefaultSpawnPositionPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.level.setDefaultSpawnPos(clientboundSetDefaultSpawnPositionPacket.getPos());
    }

    public void handleSetEntityPassengersPacket(ClientboundSetPassengersPacket clientboundSetPassengersPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetPassengersPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundSetPassengersPacket.getVehicle());
        if (entity == null) {
            LOGGER.warn("Received passengers for unknown entity");
        } else {
            boolean bl = entity.hasIndirectPassenger(this.minecraft.player);
            entity.ejectPassengers();
            int[] var4 = clientboundSetPassengersPacket.getPassengers();
            int var5 = var4.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                int i = var4[var6];
                Entity entity2 = this.level.getEntity(i);
                if (entity2 != null) {
                    entity2.startRiding(entity, true);
                    if (entity2 == this.minecraft.player && !bl) {
                        this.minecraft.gui.setOverlayMessage(new TranslatableComponent("mount.onboard", new Object[]{this.minecraft.options.keyShift.getTranslatedKeyMessage()}), false);
                    }
                }
            }

        }
    }

    public void handleEntityLinkPacket(ClientboundSetEntityLinkPacket clientboundSetEntityLinkPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetEntityLinkPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundSetEntityLinkPacket.getSourceId());
        if (entity instanceof Mob) {
            ((Mob)entity).setDelayedLeashHolderId(clientboundSetEntityLinkPacket.getDestId());
        }

    }

    private static ItemStack findTotem(Player player) {
        InteractionHand[] var1 = InteractionHand.values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            InteractionHand interactionHand = var1[var3];
            ItemStack itemStack = player.getItemInHand(interactionHand);
            if (itemStack.getItem() == Items.TOTEM_OF_UNDYING) {
                return itemStack;
            }
        }

        return new ItemStack(Items.TOTEM_OF_UNDYING);
    }

    public void handleEntityEvent(ClientboundEntityEventPacket clientboundEntityEventPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundEntityEventPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = clientboundEntityEventPacket.getEntity(this.level);
        if (entity != null) {
            if (clientboundEntityEventPacket.getEventId() == 21) {
                this.minecraft.getSoundManager().play(new GuardianAttackSoundInstance((Guardian)entity));
            } else if (clientboundEntityEventPacket.getEventId() == 35) {
                int i = true;
                this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);
                this.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TOTEM_USE, entity.getSoundSource(), 1.0F, 1.0F, false);
                if (entity == this.minecraft.player) {
                    this.minecraft.gameRenderer.displayItemActivation(findTotem(this.minecraft.player));
                }
            } else {
                entity.handleEntityEvent(clientboundEntityEventPacket.getEventId());
            }
        }

    }

    public void handleSetHealth(ClientboundSetHealthPacket clientboundSetHealthPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetHealthPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.player.hurtTo(clientboundSetHealthPacket.getHealth());
        this.minecraft.player.getFoodData().setFoodLevel(clientboundSetHealthPacket.getFood());
        this.minecraft.player.getFoodData().setSaturation(clientboundSetHealthPacket.getSaturation());
    }

    public void handleSetExperience(ClientboundSetExperiencePacket clientboundSetExperiencePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetExperiencePacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.player.setExperienceValues(clientboundSetExperiencePacket.getExperienceProgress(), clientboundSetExperiencePacket.getTotalExperience(), clientboundSetExperiencePacket.getExperienceLevel());
    }

    public void handleRespawn(ClientboundRespawnPacket clientboundRespawnPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundRespawnPacket, this, (BlockableEventLoop)this.minecraft);
        ResourceKey<DimensionType> resourceKey = clientboundRespawnPacket.getDimensionType();
        ResourceKey<Level> resourceKey2 = clientboundRespawnPacket.getDimension();
        DimensionType dimensionType = (DimensionType)this.registryAccess.dimensionTypes().get(resourceKey);
        LocalPlayer localPlayer = this.minecraft.player;
        int i = localPlayer.getId();
        this.started = false;
        if (resourceKey2 != localPlayer.level.dimension()) {
            Scoreboard scoreboard = this.level.getScoreboard();
            boolean bl = clientboundRespawnPacket.isDebug();
            boolean bl2 = clientboundRespawnPacket.isFlat();
            ClientLevel.ClientLevelData clientLevelData = new ClientLevel.ClientLevelData(this.levelData.getDifficulty(), this.levelData.isHardcore(), bl2);
            this.levelData = clientLevelData;
            this.level = new ClientLevel(this, clientLevelData, resourceKey2, resourceKey, dimensionType, this.serverChunkRadius, this.minecraft::getProfiler, this.minecraft.levelRenderer, bl, clientboundRespawnPacket.getSeed());
            this.level.setScoreboard(scoreboard);
            this.minecraft.setLevel(this.level);
            this.minecraft.setScreen(new ReceivingLevelScreen());
        }

        this.level.removeAllPendingEntityRemovals();
        String string = localPlayer.getServerBrand();
        this.minecraft.cameraEntity = null;
        LocalPlayer localPlayer2 = this.minecraft.gameMode.createPlayer(this.level, localPlayer.getStats(), localPlayer.getRecipeBook(), localPlayer.isShiftKeyDown(), localPlayer.isSprinting());
        localPlayer2.setId(i);
        this.minecraft.player = localPlayer2;
        if (resourceKey2 != localPlayer.level.dimension()) {
            this.minecraft.getMusicManager().stopPlaying();
        }

        this.minecraft.cameraEntity = localPlayer2;
        localPlayer2.getEntityData().assignValues(localPlayer.getEntityData().getAll());
        if (clientboundRespawnPacket.shouldKeepAllPlayerData()) {
            localPlayer2.getAttributes().assignValues(localPlayer.getAttributes());
        }

        localPlayer2.resetPos();
        localPlayer2.setServerBrand(string);
        this.level.addPlayer(i, localPlayer2);
        localPlayer2.yRot = -180.0F;
        localPlayer2.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.gameMode.adjustPlayer(localPlayer2);
        localPlayer2.setReducedDebugInfo(localPlayer.isReducedDebugInfo());
        localPlayer2.setShowDeathScreen(localPlayer.shouldShowDeathScreen());
        if (this.minecraft.screen instanceof DeathScreen) {
            this.minecraft.setScreen((Screen)null);
        }

        this.minecraft.gameMode.setLocalMode(clientboundRespawnPacket.getPlayerGameType());
        this.minecraft.gameMode.setPreviousLocalMode(clientboundRespawnPacket.getPreviousPlayerGameType());
    }

    public void handleExplosion(ClientboundExplodePacket clientboundExplodePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundExplodePacket, this, (BlockableEventLoop)this.minecraft);
        Explosion explosion = new Explosion(this.minecraft.level, (Entity)null, clientboundExplodePacket.getX(), clientboundExplodePacket.getY(), clientboundExplodePacket.getZ(), clientboundExplodePacket.getPower(), clientboundExplodePacket.getToBlow());
        explosion.finalizeExplosion(true);
        this.minecraft.player.setDeltaMovement(this.minecraft.player.getDeltaMovement().add((double)clientboundExplodePacket.getKnockbackX(), (double)clientboundExplodePacket.getKnockbackY(), (double)clientboundExplodePacket.getKnockbackZ()));
    }

    public void handleHorseScreenOpen(ClientboundHorseScreenOpenPacket clientboundHorseScreenOpenPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundHorseScreenOpenPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundHorseScreenOpenPacket.getEntityId());
        if (entity instanceof AbstractHorse) {
            LocalPlayer localPlayer = this.minecraft.player;
            AbstractHorse abstractHorse = (AbstractHorse)entity;
            SimpleContainer simpleContainer = new SimpleContainer(clientboundHorseScreenOpenPacket.getSize());
            HorseInventoryMenu horseInventoryMenu = new HorseInventoryMenu(clientboundHorseScreenOpenPacket.getContainerId(), localPlayer.inventory, simpleContainer, abstractHorse);
            localPlayer.containerMenu = horseInventoryMenu;
            this.minecraft.setScreen(new HorseInventoryScreen(horseInventoryMenu, localPlayer.inventory, abstractHorse));
        }

    }

    public void handleOpenScreen(ClientboundOpenScreenPacket clientboundOpenScreenPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundOpenScreenPacket, this, (BlockableEventLoop)this.minecraft);
        MenuScreens.create(clientboundOpenScreenPacket.getType(), this.minecraft, clientboundOpenScreenPacket.getContainerId(), clientboundOpenScreenPacket.getTitle());
    }

    public void handleContainerSetSlot(ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundContainerSetSlotPacket, this, (BlockableEventLoop)this.minecraft);
        Player player = this.minecraft.player;
        ItemStack itemStack = clientboundContainerSetSlotPacket.getItem();
        int i = clientboundContainerSetSlotPacket.getSlot();
        this.minecraft.getTutorial().onGetItem(itemStack);
        if (clientboundContainerSetSlotPacket.getContainerId() == -1) {
            if (!(this.minecraft.screen instanceof CreativeModeInventoryScreen)) {
                player.inventory.setCarried(itemStack);
            }
        } else if (clientboundContainerSetSlotPacket.getContainerId() == -2) {
            player.inventory.setItem(i, itemStack);
        } else {
            boolean bl = false;
            if (this.minecraft.screen instanceof CreativeModeInventoryScreen) {
                CreativeModeInventoryScreen creativeModeInventoryScreen = (CreativeModeInventoryScreen)this.minecraft.screen;
                bl = creativeModeInventoryScreen.getSelectedTab() != CreativeModeTab.TAB_INVENTORY.getId();
            }

            if (clientboundContainerSetSlotPacket.getContainerId() == 0 && clientboundContainerSetSlotPacket.getSlot() >= 36 && i < 45) {
                if (!itemStack.isEmpty()) {
                    ItemStack itemStack2 = player.inventoryMenu.getSlot(i).getItem();
                    if (itemStack2.isEmpty() || itemStack2.getCount() < itemStack.getCount()) {
                        itemStack.setPopTime(5);
                    }
                }

                player.inventoryMenu.setItem(i, itemStack);
            } else if (clientboundContainerSetSlotPacket.getContainerId() == player.containerMenu.containerId && (clientboundContainerSetSlotPacket.getContainerId() != 0 || !bl)) {
                player.containerMenu.setItem(i, itemStack);
            }
        }

    }

    public void handleContainerAck(ClientboundContainerAckPacket clientboundContainerAckPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundContainerAckPacket, this, (BlockableEventLoop)this.minecraft);
        AbstractContainerMenu abstractContainerMenu = null;
        Player player = this.minecraft.player;
        if (clientboundContainerAckPacket.getContainerId() == 0) {
            abstractContainerMenu = player.inventoryMenu;
        } else if (clientboundContainerAckPacket.getContainerId() == player.containerMenu.containerId) {
            abstractContainerMenu = player.containerMenu;
        }

        if (abstractContainerMenu != null && !clientboundContainerAckPacket.isAccepted()) {
            this.send((Packet)(new ServerboundContainerAckPacket(clientboundContainerAckPacket.getContainerId(), clientboundContainerAckPacket.getUid(), true)));
        }

    }

    public void handleContainerContent(ClientboundContainerSetContentPacket clientboundContainerSetContentPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundContainerSetContentPacket, this, (BlockableEventLoop)this.minecraft);
        Player player = this.minecraft.player;
        if (clientboundContainerSetContentPacket.getContainerId() == 0) {
            player.inventoryMenu.setAll(clientboundContainerSetContentPacket.getItems());
        } else if (clientboundContainerSetContentPacket.getContainerId() == player.containerMenu.containerId) {
            player.containerMenu.setAll(clientboundContainerSetContentPacket.getItems());
        }

    }

    public void handleOpenSignEditor(ClientboundOpenSignEditorPacket clientboundOpenSignEditorPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundOpenSignEditorPacket, this, (BlockableEventLoop)this.minecraft);
        BlockEntity blockEntity = this.level.getBlockEntity(clientboundOpenSignEditorPacket.getPos());
        if (!(blockEntity instanceof SignBlockEntity)) {
            blockEntity = new SignBlockEntity();
            ((BlockEntity)blockEntity).setLevelAndPosition(this.level, clientboundOpenSignEditorPacket.getPos());
        }

        this.minecraft.player.openTextEdit((SignBlockEntity)blockEntity);
    }

    public void handleBlockEntityData(ClientboundBlockEntityDataPacket clientboundBlockEntityDataPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundBlockEntityDataPacket, this, (BlockableEventLoop)this.minecraft);
        BlockPos blockPos = clientboundBlockEntityDataPacket.getPos();
        BlockEntity blockEntity = this.minecraft.level.getBlockEntity(blockPos);
        int i = clientboundBlockEntityDataPacket.getType();
        boolean bl = i == 2 && blockEntity instanceof CommandBlockEntity;
        if (i == 1 && blockEntity instanceof SpawnerBlockEntity || bl || i == 3 && blockEntity instanceof BeaconBlockEntity || i == 4 && blockEntity instanceof SkullBlockEntity || i == 6 && blockEntity instanceof BannerBlockEntity || i == 7 && blockEntity instanceof StructureBlockEntity || i == 8 && blockEntity instanceof TheEndGatewayBlockEntity || i == 9 && blockEntity instanceof SignBlockEntity || i == 11 && blockEntity instanceof BedBlockEntity || i == 5 && blockEntity instanceof ConduitBlockEntity || i == 12 && blockEntity instanceof JigsawBlockEntity || i == 13 && blockEntity instanceof CampfireBlockEntity || i == 14 && blockEntity instanceof BeehiveBlockEntity) {
            blockEntity.load(this.minecraft.level.getBlockState(blockPos), clientboundBlockEntityDataPacket.getTag());
        }

        if (bl && this.minecraft.screen instanceof CommandBlockEditScreen) {
            ((CommandBlockEditScreen)this.minecraft.screen).updateGui();
        }

    }

    public void handleContainerSetData(ClientboundContainerSetDataPacket clientboundContainerSetDataPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundContainerSetDataPacket, this, (BlockableEventLoop)this.minecraft);
        Player player = this.minecraft.player;
        if (player.containerMenu != null && player.containerMenu.containerId == clientboundContainerSetDataPacket.getContainerId()) {
            player.containerMenu.setData(clientboundContainerSetDataPacket.getId(), clientboundContainerSetDataPacket.getValue());
        }

    }

    public void handleSetEquipment(ClientboundSetEquipmentPacket clientboundSetEquipmentPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetEquipmentPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundSetEquipmentPacket.getEntity());
        if (entity != null) {
            clientboundSetEquipmentPacket.getSlots().forEach((pair) -> {
                entity.setItemSlot((EquipmentSlot)pair.getFirst(), (ItemStack)pair.getSecond());
            });
        }

    }

    public void handleContainerClose(ClientboundContainerClosePacket clientboundContainerClosePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundContainerClosePacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.player.clientSideCloseContainer();
    }

    public void handleBlockEvent(ClientboundBlockEventPacket clientboundBlockEventPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundBlockEventPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.level.blockEvent(clientboundBlockEventPacket.getPos(), clientboundBlockEventPacket.getBlock(), clientboundBlockEventPacket.getB0(), clientboundBlockEventPacket.getB1());
    }

    public void handleBlockDestruction(ClientboundBlockDestructionPacket clientboundBlockDestructionPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundBlockDestructionPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.level.destroyBlockProgress(clientboundBlockDestructionPacket.getId(), clientboundBlockDestructionPacket.getPos(), clientboundBlockDestructionPacket.getProgress());
    }

    public void handleGameEvent(ClientboundGameEventPacket clientboundGameEventPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundGameEventPacket, this, (BlockableEventLoop)this.minecraft);
        Player player = this.minecraft.player;
        ClientboundGameEventPacket.Type type = clientboundGameEventPacket.getEvent();
        float f = clientboundGameEventPacket.getParam();
        int i = Mth.floor(f + 0.5F);
        if (type == ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE) {
            player.displayClientMessage(new TranslatableComponent("block.minecraft.spawn.not_valid"), false);
        } else if (type == ClientboundGameEventPacket.START_RAINING) {
            this.level.getLevelData().setRaining(true);
            this.level.setRainLevel(0.0F);
        } else if (type == ClientboundGameEventPacket.STOP_RAINING) {
            this.level.getLevelData().setRaining(false);
            this.level.setRainLevel(1.0F);
        } else if (type == ClientboundGameEventPacket.CHANGE_GAME_MODE) {
            this.minecraft.gameMode.setLocalMode(GameType.byId(i));
        } else if (type == ClientboundGameEventPacket.WIN_GAME) {
            if (i == 0) {
                this.minecraft.player.connection.send((Packet)(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN)));
                this.minecraft.setScreen(new ReceivingLevelScreen());
            } else if (i == 1) {
                this.minecraft.setScreen(new WinScreen(true, () -> {
                    this.minecraft.player.connection.send((Packet)(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN)));
                }));
            }
        } else if (type == ClientboundGameEventPacket.DEMO_EVENT) {
            Options options = this.minecraft.options;
            if (f == 0.0F) {
                this.minecraft.setScreen(new DemoIntroScreen());
            } else if (f == 101.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableComponent("demo.help.movement", new Object[]{options.keyUp.getTranslatedKeyMessage(), options.keyLeft.getTranslatedKeyMessage(), options.keyDown.getTranslatedKeyMessage(), options.keyRight.getTranslatedKeyMessage()}));
            } else if (f == 102.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableComponent("demo.help.jump", new Object[]{options.keyJump.getTranslatedKeyMessage()}));
            } else if (f == 103.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableComponent("demo.help.inventory", new Object[]{options.keyInventory.getTranslatedKeyMessage()}));
            } else if (f == 104.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableComponent("demo.day.6", new Object[]{options.keyScreenshot.getTranslatedKeyMessage()}));
            }
        } else if (type == ClientboundGameEventPacket.ARROW_HIT_PLAYER) {
            this.level.playSound(player, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.18F, 0.45F);
        } else if (type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE) {
            this.level.setRainLevel(f);
        } else if (type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE) {
            this.level.setThunderLevel(f);
        } else if (type == ClientboundGameEventPacket.PUFFER_FISH_STING) {
            this.level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.PUFFER_FISH_STING, SoundSource.NEUTRAL, 1.0F, 1.0F);
        } else if (type == ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT) {
            this.level.addParticle(ParticleTypes.ELDER_GUARDIAN, player.getX(), player.getY(), player.getZ(), 0.0, 0.0, 0.0);
            if (i == 1) {
                this.level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
        } else if (type == ClientboundGameEventPacket.IMMEDIATE_RESPAWN) {
            this.minecraft.player.setShowDeathScreen(f == 0.0F);
        }

    }

    public void handleMapItemData(ClientboundMapItemDataPacket clientboundMapItemDataPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundMapItemDataPacket, this, (BlockableEventLoop)this.minecraft);
        MapRenderer mapRenderer = this.minecraft.gameRenderer.getMapRenderer();
        String string = MapItem.makeKey(clientboundMapItemDataPacket.getMapId());
        MapItemSavedData mapItemSavedData = this.minecraft.level.getMapData(string);
        if (mapItemSavedData == null) {
            mapItemSavedData = new MapItemSavedData(string);
            if (mapRenderer.getMapInstanceIfExists(string) != null) {
                MapItemSavedData mapItemSavedData2 = mapRenderer.getData(mapRenderer.getMapInstanceIfExists(string));
                if (mapItemSavedData2 != null) {
                    mapItemSavedData = mapItemSavedData2;
                }
            }

            this.minecraft.level.setMapData(mapItemSavedData);
        }

        clientboundMapItemDataPacket.applyToMap(mapItemSavedData);
        mapRenderer.update(mapItemSavedData);
    }

    public void handleLevelEvent(ClientboundLevelEventPacket clientboundLevelEventPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundLevelEventPacket, this, (BlockableEventLoop)this.minecraft);
        if (clientboundLevelEventPacket.isGlobalEvent()) {
            this.minecraft.level.globalLevelEvent(clientboundLevelEventPacket.getType(), clientboundLevelEventPacket.getPos(), clientboundLevelEventPacket.getData());
        } else {
            this.minecraft.level.levelEvent(clientboundLevelEventPacket.getType(), clientboundLevelEventPacket.getPos(), clientboundLevelEventPacket.getData());
        }

    }

    public void handleUpdateAdvancementsPacket(ClientboundUpdateAdvancementsPacket clientboundUpdateAdvancementsPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundUpdateAdvancementsPacket, this, (BlockableEventLoop)this.minecraft);
        this.advancements.update(clientboundUpdateAdvancementsPacket);
    }

    public void handleSelectAdvancementsTab(ClientboundSelectAdvancementsTabPacket clientboundSelectAdvancementsTabPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSelectAdvancementsTabPacket, this, (BlockableEventLoop)this.minecraft);
        ResourceLocation resourceLocation = clientboundSelectAdvancementsTabPacket.getTab();
        if (resourceLocation == null) {
            this.advancements.setSelectedTab((Advancement)null, false);
        } else {
            Advancement advancement = this.advancements.getAdvancements().get(resourceLocation);
            this.advancements.setSelectedTab(advancement, false);
        }

    }

    public void handleCommands(ClientboundCommandsPacket clientboundCommandsPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundCommandsPacket, this, (BlockableEventLoop)this.minecraft);
        this.commands = new CommandDispatcher(clientboundCommandsPacket.getRoot());
    }

    public void handleStopSoundEvent(ClientboundStopSoundPacket clientboundStopSoundPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundStopSoundPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.getSoundManager().stop(clientboundStopSoundPacket.getName(), clientboundStopSoundPacket.getSource());
    }

    public void handleCommandSuggestions(ClientboundCommandSuggestionsPacket clientboundCommandSuggestionsPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundCommandSuggestionsPacket, this, (BlockableEventLoop)this.minecraft);
        this.suggestionsProvider.completeCustomSuggestions(clientboundCommandSuggestionsPacket.getId(), clientboundCommandSuggestionsPacket.getSuggestions());
    }

    public void handleUpdateRecipes(ClientboundUpdateRecipesPacket clientboundUpdateRecipesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundUpdateRecipesPacket, this, (BlockableEventLoop)this.minecraft);
        this.recipeManager.replaceRecipes(clientboundUpdateRecipesPacket.getRecipes());
        MutableSearchTree<RecipeCollection> mutableSearchTree = this.minecraft.getSearchTree(SearchRegistry.RECIPE_COLLECTIONS);
        mutableSearchTree.clear();
        ClientRecipeBook clientRecipeBook = this.minecraft.player.getRecipeBook();
        clientRecipeBook.setupCollections();
        clientRecipeBook.getCollections().forEach(mutableSearchTree::add);
        mutableSearchTree.refresh();
    }

    public void handleLookAt(ClientboundPlayerLookAtPacket clientboundPlayerLookAtPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPlayerLookAtPacket, this, (BlockableEventLoop)this.minecraft);
        Vec3 vec3 = clientboundPlayerLookAtPacket.getPosition(this.level);
        if (vec3 != null) {
            this.minecraft.player.lookAt(clientboundPlayerLookAtPacket.getFromAnchor(), vec3);
        }

    }

    public void handleTagQueryPacket(ClientboundTagQueryPacket clientboundTagQueryPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundTagQueryPacket, this, (BlockableEventLoop)this.minecraft);
        if (!this.debugQueryHandler.handleResponse(clientboundTagQueryPacket.getTransactionId(), clientboundTagQueryPacket.getTag())) {
            LOGGER.debug((String)"Got unhandled response to tag query {}", (Object)clientboundTagQueryPacket.getTransactionId());
        }

    }

    public void handleAwardStats(ClientboundAwardStatsPacket clientboundAwardStatsPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundAwardStatsPacket, this, (BlockableEventLoop)this.minecraft);
        Iterator var2 = clientboundAwardStatsPacket.getStats().entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<Stat<?>, Integer> entry = (Map.Entry)var2.next();
            Stat<?> stat = (Stat)entry.getKey();
            int i = (Integer)entry.getValue();
            this.minecraft.player.getStats().setValue(this.minecraft.player, stat, i);
        }

        if (this.minecraft.screen instanceof StatsUpdateListener) {
            ((StatsUpdateListener)this.minecraft.screen).onStatsUpdated();
        }

    }

    public void handleAddOrRemoveRecipes(ClientboundRecipePacket clientboundRecipePacket) {
        ClientRecipeBook clientRecipeBook;
        PacketUtils.ensureRunningOnSameThread(clientboundRecipePacket, this, (BlockableEventLoop)this.minecraft);
        clientRecipeBook = this.minecraft.player.getRecipeBook();
        clientRecipeBook.setGuiOpen(clientboundRecipePacket.isGuiOpen());
        clientRecipeBook.setFilteringCraftable(clientboundRecipePacket.isFilteringCraftable());
        clientRecipeBook.setFurnaceGuiOpen(clientboundRecipePacket.isFurnaceGuiOpen());
        clientRecipeBook.setFurnaceFilteringCraftable(clientboundRecipePacket.isFurnaceFilteringCraftable());
        ClientboundRecipePacket.State state = clientboundRecipePacket.getState();
        Iterator var4;
        ResourceLocation resourceLocation3;
        label45:
        switch (state) {
            case REMOVE:
                var4 = clientboundRecipePacket.getRecipes().iterator();

                while(true) {
                    if (!var4.hasNext()) {
                        break label45;
                    }

                    resourceLocation3 = (ResourceLocation)var4.next();
                    this.recipeManager.byKey(resourceLocation3).ifPresent(clientRecipeBook::remove);
                }
            case INIT:
                var4 = clientboundRecipePacket.getRecipes().iterator();

                while(var4.hasNext()) {
                    resourceLocation3 = (ResourceLocation)var4.next();
                    this.recipeManager.byKey(resourceLocation3).ifPresent(clientRecipeBook::add);
                }

                var4 = clientboundRecipePacket.getHighlights().iterator();

                while(true) {
                    if (!var4.hasNext()) {
                        break label45;
                    }

                    resourceLocation3 = (ResourceLocation)var4.next();
                    this.recipeManager.byKey(resourceLocation3).ifPresent(clientRecipeBook::addHighlight);
                }
            case ADD:
                var4 = clientboundRecipePacket.getRecipes().iterator();

                while(var4.hasNext()) {
                    resourceLocation3 = (ResourceLocation)var4.next();
                    this.recipeManager.byKey(resourceLocation3).ifPresent((recipe) -> {
                        clientRecipeBook.add(recipe);
                        clientRecipeBook.addHighlight(recipe);
                        RecipeToast.addOrUpdate(this.minecraft.getToasts(), recipe);
                    });
                }
        }

        clientRecipeBook.getCollections().forEach((recipeCollection) -> {
            recipeCollection.updateKnownRecipes(clientRecipeBook);
        });
        if (this.minecraft.screen instanceof RecipeUpdateListener) {
            ((RecipeUpdateListener)this.minecraft.screen).recipesUpdated();
        }

    }

    public void handleUpdateMobEffect(ClientboundUpdateMobEffectPacket clientboundUpdateMobEffectPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundUpdateMobEffectPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundUpdateMobEffectPacket.getEntityId());
        if (entity instanceof LivingEntity) {
            MobEffect mobEffect = MobEffect.byId(clientboundUpdateMobEffectPacket.getEffectId());
            if (mobEffect != null) {
                MobEffectInstance mobEffectInstance = new MobEffectInstance(mobEffect, clientboundUpdateMobEffectPacket.getEffectDurationTicks(), clientboundUpdateMobEffectPacket.getEffectAmplifier(), clientboundUpdateMobEffectPacket.isEffectAmbient(), clientboundUpdateMobEffectPacket.isEffectVisible(), clientboundUpdateMobEffectPacket.effectShowsIcon());
                mobEffectInstance.setNoCounter(clientboundUpdateMobEffectPacket.isSuperLongDuration());
                ((LivingEntity)entity).forceAddEffect(mobEffectInstance);
            }
        }
    }

    public void handleUpdateTags(ClientboundUpdateTagsPacket clientboundUpdateTagsPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundUpdateTagsPacket, this, (BlockableEventLoop)this.minecraft);
        this.tags = clientboundUpdateTagsPacket.getTags();
        if (!this.connection.isMemoryConnection()) {
            this.tags.bindToGlobal();
        }

        this.minecraft.getSearchTree(SearchRegistry.CREATIVE_TAGS).refresh();
    }

    public void handlePlayerCombat(ClientboundPlayerCombatPacket clientboundPlayerCombatPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPlayerCombatPacket, this, (BlockableEventLoop)this.minecraft);
        if (clientboundPlayerCombatPacket.event == ClientboundPlayerCombatPacket.Event.ENTITY_DIED) {
            Entity entity = this.level.getEntity(clientboundPlayerCombatPacket.playerId);
            if (entity == this.minecraft.player) {
                if (this.minecraft.player.shouldShowDeathScreen()) {
                    this.minecraft.setScreen(new DeathScreen(clientboundPlayerCombatPacket.message, this.level.getLevelData().isHardcore()));
                } else {
                    this.minecraft.player.respawn();
                }
            }
        }

    }

    public void handleChangeDifficulty(ClientboundChangeDifficultyPacket clientboundChangeDifficultyPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundChangeDifficultyPacket, this, (BlockableEventLoop)this.minecraft);
        this.levelData.setDifficulty(clientboundChangeDifficultyPacket.getDifficulty());
        this.levelData.setDifficultyLocked(clientboundChangeDifficultyPacket.isLocked());
    }

    public void handleSetCamera(ClientboundSetCameraPacket clientboundSetCameraPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetCameraPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = clientboundSetCameraPacket.getEntity(this.level);
        if (entity != null) {
            this.minecraft.setCameraEntity(entity);
        }

    }

    public void handleSetBorder(ClientboundSetBorderPacket clientboundSetBorderPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetBorderPacket, this, (BlockableEventLoop)this.minecraft);
        clientboundSetBorderPacket.applyChanges(this.level.getWorldBorder());
    }

    public void handleSetTitles(ClientboundSetTitlesPacket clientboundSetTitlesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetTitlesPacket, this, (BlockableEventLoop)this.minecraft);
        ClientboundSetTitlesPacket.Type type = clientboundSetTitlesPacket.getType();
        Component component = null;
        Component component2 = null;
        Component component3 = clientboundSetTitlesPacket.getText() != null ? clientboundSetTitlesPacket.getText() : TextComponent.EMPTY;
        switch (type) {
            case TITLE:
                component = component3;
                break;
            case SUBTITLE:
                component2 = component3;
                break;
            case ACTIONBAR:
                this.minecraft.gui.setOverlayMessage(component3, false);
                return;
            case RESET:
                this.minecraft.gui.setTitles((Component)null, (Component)null, -1, -1, -1);
                this.minecraft.gui.resetTitleTimes();
                return;
        }

        this.minecraft.gui.setTitles(component, component2, clientboundSetTitlesPacket.getFadeInTime(), clientboundSetTitlesPacket.getStayTime(), clientboundSetTitlesPacket.getFadeOutTime());
    }

    public void handleTabListCustomisation(ClientboundTabListPacket clientboundTabListPacket) {
        this.minecraft.gui.getTabList().setHeader(clientboundTabListPacket.getHeader().getString().isEmpty() ? null : clientboundTabListPacket.getHeader());
        this.minecraft.gui.getTabList().setFooter(clientboundTabListPacket.getFooter().getString().isEmpty() ? null : clientboundTabListPacket.getFooter());
    }

    public void handleRemoveMobEffect(ClientboundRemoveMobEffectPacket clientboundRemoveMobEffectPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundRemoveMobEffectPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = clientboundRemoveMobEffectPacket.getEntity(this.level);
        if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).removeEffectNoUpdate(clientboundRemoveMobEffectPacket.getEffect());
        }

    }

    public void handlePlayerInfo(ClientboundPlayerInfoPacket clientboundPlayerInfoPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPlayerInfoPacket, this, (BlockableEventLoop)this.minecraft);
        Iterator var2 = clientboundPlayerInfoPacket.getEntries().iterator();

        while(var2.hasNext()) {
            ClientboundPlayerInfoPacket.PlayerUpdate playerUpdate = (ClientboundPlayerInfoPacket.PlayerUpdate)var2.next();
            if (clientboundPlayerInfoPacket.getAction() == ClientboundPlayerInfoPacket.Action.REMOVE_PLAYER) {
                this.playerInfoMap.remove(playerUpdate.getProfile().getId());
            } else {
                PlayerInfo playerInfo = (PlayerInfo)this.playerInfoMap.get(playerUpdate.getProfile().getId());
                if (clientboundPlayerInfoPacket.getAction() == ClientboundPlayerInfoPacket.Action.ADD_PLAYER) {
                    playerInfo = new PlayerInfo(playerUpdate);
                    this.playerInfoMap.put(playerInfo.getProfile().getId(), playerInfo);
                }

                if (playerInfo != null) {
                    switch (clientboundPlayerInfoPacket.getAction()) {
                        case ADD_PLAYER:
                            playerInfo.setGameMode(playerUpdate.getGameMode());
                            playerInfo.setLatency(playerUpdate.getLatency());
                            playerInfo.setTabListDisplayName(playerUpdate.getDisplayName());
                            break;
                        case UPDATE_GAME_MODE:
                            playerInfo.setGameMode(playerUpdate.getGameMode());
                            break;
                        case UPDATE_LATENCY:
                            playerInfo.setLatency(playerUpdate.getLatency());
                            break;
                        case UPDATE_DISPLAY_NAME:
                            playerInfo.setTabListDisplayName(playerUpdate.getDisplayName());
                    }
                }
            }
        }

    }

    public void handleKeepAlive(ClientboundKeepAlivePacket clientboundKeepAlivePacket) {
        this.send((Packet)(new ServerboundKeepAlivePacket(clientboundKeepAlivePacket.getId())));
    }

    public void handlePlayerAbilities(ClientboundPlayerAbilitiesPacket clientboundPlayerAbilitiesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPlayerAbilitiesPacket, this, (BlockableEventLoop)this.minecraft);
        Player player = this.minecraft.player;
        player.abilities.flying = clientboundPlayerAbilitiesPacket.isFlying();
        player.abilities.instabuild = clientboundPlayerAbilitiesPacket.canInstabuild();
        player.abilities.invulnerable = clientboundPlayerAbilitiesPacket.isInvulnerable();
        player.abilities.mayfly = clientboundPlayerAbilitiesPacket.canFly();
        player.abilities.setFlyingSpeed(clientboundPlayerAbilitiesPacket.getFlyingSpeed());
        player.abilities.setWalkingSpeed(clientboundPlayerAbilitiesPacket.getWalkingSpeed());
    }

    public void handleSoundEvent(ClientboundSoundPacket clientboundSoundPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSoundPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.level.playSound(this.minecraft.player, clientboundSoundPacket.getX(), clientboundSoundPacket.getY(), clientboundSoundPacket.getZ(), clientboundSoundPacket.getSound(), clientboundSoundPacket.getSource(), clientboundSoundPacket.getVolume(), clientboundSoundPacket.getPitch());
    }

    public void handleSoundEntityEvent(ClientboundSoundEntityPacket clientboundSoundEntityPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSoundEntityPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundSoundEntityPacket.getId());
        if (entity != null) {
            this.minecraft.level.playSound(this.minecraft.player, entity, clientboundSoundEntityPacket.getSound(), clientboundSoundEntityPacket.getSource(), clientboundSoundEntityPacket.getVolume(), clientboundSoundEntityPacket.getPitch());
        }
    }

    public void handleCustomSoundEvent(ClientboundCustomSoundPacket clientboundCustomSoundPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundCustomSoundPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.getSoundManager().play(new SimpleSoundInstance(clientboundCustomSoundPacket.getName(), clientboundCustomSoundPacket.getSource(), clientboundCustomSoundPacket.getVolume(), clientboundCustomSoundPacket.getPitch(), false, 0, SoundInstance.Attenuation.LINEAR, clientboundCustomSoundPacket.getX(), clientboundCustomSoundPacket.getY(), clientboundCustomSoundPacket.getZ(), false));
    }

    public void handleResourcePack(ClientboundResourcePackPacket clientboundResourcePackPacket) {
        String string = clientboundResourcePackPacket.getUrl();
        String string2 = clientboundResourcePackPacket.getHash();
        if (this.validateResourcePackUrl(string)) {
            if (string.startsWith("level://")) {
                try {
                    String string3 = URLDecoder.decode(string.substring("level://".length()), StandardCharsets.UTF_8.toString());
                    File file = new File(this.minecraft.gameDirectory, "saves");
                    File file2 = new File(file, string3);
                    if (file2.isFile()) {
                        this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                        CompletableFuture<?> completableFuture = this.minecraft.getClientPackSource().setServerPack(file2, PackSource.WORLD);
                        this.downloadCallback(completableFuture);
                        return;
                    }
                } catch (UnsupportedEncodingException var8) {
                }

                this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
            } else {
                ServerData serverData = this.minecraft.getCurrentServer();
                if (serverData != null && serverData.getResourcePackStatus() == ServerData.ServerPackStatus.ENABLED) {
                    this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                    this.downloadCallback(this.minecraft.getClientPackSource().downloadAndSelectResourcePack(string, string2));
                } else if (serverData != null && serverData.getResourcePackStatus() != ServerData.ServerPackStatus.PROMPT) {
                    this.send(ServerboundResourcePackPacket.Action.DECLINED);
                } else {
                    this.minecraft.execute(() -> {
                        this.minecraft.setScreen(new ConfirmScreen((bl) -> {
                            this.minecraft = Minecraft.getInstance();
                            ServerData serverData = this.minecraft.getCurrentServer();
                            if (bl) {
                                if (serverData != null) {
                                    serverData.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
                                }

                                this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                                this.downloadCallback(this.minecraft.getClientPackSource().downloadAndSelectResourcePack(string, string2));
                            } else {
                                if (serverData != null) {
                                    serverData.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
                                }

                                this.send(ServerboundResourcePackPacket.Action.DECLINED);
                            }

                            ServerList.saveSingleServer(serverData);
                            this.minecraft.setScreen((Screen)null);
                        }, new TranslatableComponent("multiplayer.texturePrompt.line1"), new TranslatableComponent("multiplayer.texturePrompt.line2")));
                    });
                }

            }
        }
    }

    private boolean validateResourcePackUrl(String string) {
        try {
            URI uRI = new URI(string);
            String string2 = uRI.getScheme();
            boolean bl = "level".equals(string2);
            if (!"http".equals(string2) && !"https".equals(string2) && !bl) {
                throw new URISyntaxException(string, "Wrong protocol");
            } else if (!bl || !string.contains("..") && string.endsWith("/resources.zip")) {
                return true;
            } else {
                throw new URISyntaxException(string, "Invalid levelstorage resourcepack path");
            }
        } catch (URISyntaxException var5) {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
            return false;
        }
    }

    private void downloadCallback(CompletableFuture<?> completableFuture) {
        completableFuture.thenRun(() -> {
            this.send(ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED);
        }).exceptionally((throwable) -> {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
            return null;
        });
    }

    private void send(ServerboundResourcePackPacket.Action action) {
        this.connection.send(new ServerboundResourcePackPacket(action));
    }

    public void handleBossUpdate(ClientboundBossEventPacket clientboundBossEventPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundBossEventPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.gui.getBossOverlay().update(clientboundBossEventPacket);
    }

    public void handleItemCooldown(ClientboundCooldownPacket clientboundCooldownPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundCooldownPacket, this, (BlockableEventLoop)this.minecraft);
        if (clientboundCooldownPacket.getDuration() == 0) {
            this.minecraft.player.getCooldowns().removeCooldown(clientboundCooldownPacket.getItem());
        } else {
            this.minecraft.player.getCooldowns().addCooldown(clientboundCooldownPacket.getItem(), clientboundCooldownPacket.getDuration());
        }

    }

    public void handleMoveVehicle(ClientboundMoveVehiclePacket clientboundMoveVehiclePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundMoveVehiclePacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.minecraft.player.getRootVehicle();
        if (entity != this.minecraft.player && entity.isControlledByLocalInstance()) {
            entity.absMoveTo(clientboundMoveVehiclePacket.getX(), clientboundMoveVehiclePacket.getY(), clientboundMoveVehiclePacket.getZ(), clientboundMoveVehiclePacket.getYRot(), clientboundMoveVehiclePacket.getXRot());
            this.connection.send(new ServerboundMoveVehiclePacket(entity));
        }

    }

    public void handleOpenBook(ClientboundOpenBookPacket clientboundOpenBookPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundOpenBookPacket, this, (BlockableEventLoop)this.minecraft);
        ItemStack itemStack = this.minecraft.player.getItemInHand(clientboundOpenBookPacket.getHand());
        if (itemStack.getItem() == Items.WRITTEN_BOOK) {
            this.minecraft.setScreen(new BookViewScreen(new BookViewScreen.WrittenBookAccess(itemStack)));
        }

    }

    public void handleCustomPayload(ClientboundCustomPayloadPacket clientboundCustomPayloadPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundCustomPayloadPacket, this, (BlockableEventLoop)this.minecraft);
        ResourceLocation resourceLocation = clientboundCustomPayloadPacket.getIdentifier();
        FriendlyByteBuf friendlyByteBuf = null;

        try {
            friendlyByteBuf = clientboundCustomPayloadPacket.getData();
            if (ClientboundCustomPayloadPacket.BRAND.equals(resourceLocation)) {
                this.minecraft.player.setServerBrand(friendlyByteBuf.readUtf(32767));
            } else {
                int y;
                if (ClientboundCustomPayloadPacket.DEBUG_PATHFINDING_PACKET.equals(resourceLocation)) {
                    y = friendlyByteBuf.readInt();
                    float f = friendlyByteBuf.readFloat();
                    Path path = Path.createFromStream(friendlyByteBuf);
                    this.minecraft.debugRenderer.pathfindingRenderer.addPath(y, path, f);
                } else if (ClientboundCustomPayloadPacket.DEBUG_NEIGHBORSUPDATE_PACKET.equals(resourceLocation)) {
                    long l = friendlyByteBuf.readVarLong();
                    BlockPos blockPos = friendlyByteBuf.readBlockPos();
                    ((NeighborsUpdateRenderer)this.minecraft.debugRenderer.neighborsUpdateRenderer).addUpdate(l, blockPos);
                } else {
                    ArrayList list5;
                    int w;
                    BlockPos blockPos13;
                    int ac;
                    if (ClientboundCustomPayloadPacket.DEBUG_CAVES_PACKET.equals(resourceLocation)) {
                        blockPos13 = friendlyByteBuf.readBlockPos();
                        ac = friendlyByteBuf.readInt();
                        List<BlockPos> list = Lists.newArrayList();
                        list5 = Lists.newArrayList();

                        for(w = 0; w < ac; ++w) {
                            list.add(friendlyByteBuf.readBlockPos());
                            list5.add(friendlyByteBuf.readFloat());
                        }

                        this.minecraft.debugRenderer.caveRenderer.addTunnel(blockPos13, list, list5);
                    } else {
                        int x;
                        int yb;
                        if (ClientboundCustomPayloadPacket.DEBUG_STRUCTURES_PACKET.equals(resourceLocation)) {
                            DimensionType dimensionType = (DimensionType)this.registryAccess.dimensionTypes().get(friendlyByteBuf.readResourceLocation());
                            BoundingBox boundingBox = new BoundingBox(friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt());
                            yb = friendlyByteBuf.readInt();
                            list5 = Lists.newArrayList();
                            List<Boolean> list4 = Lists.newArrayList();

                            for(x = 0; x < yb; ++x) {
                                list5.add(new BoundingBox(friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt()));
                                list4.add(friendlyByteBuf.readBoolean());
                            }

                            this.minecraft.debugRenderer.structureRenderer.addBoundingBox(boundingBox, list5, list4, dimensionType);
                        } else if (ClientboundCustomPayloadPacket.DEBUG_WORLDGENATTEMPT_PACKET.equals(resourceLocation)) {
                            ((WorldGenAttemptRenderer)this.minecraft.debugRenderer.worldGenAttemptRenderer).addPos(friendlyByteBuf.readBlockPos(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat());
                        } else if (ClientboundCustomPayloadPacket.DEBUG_VILLAGE_SECTIONS.equals(resourceLocation)) {
                            y = friendlyByteBuf.readInt();

                            for(ac = 0; ac < y; ++ac) {
                                this.minecraft.debugRenderer.villageSectionsDebugRenderer.setVillageSection(friendlyByteBuf.readSectionPos());
                            }

                            ac = friendlyByteBuf.readInt();

                            for(yb = 0; yb < ac; ++yb) {
                                this.minecraft.debugRenderer.villageSectionsDebugRenderer.setNotVillageSection(friendlyByteBuf.readSectionPos());
                            }
                        } else {
                            String string11;
                            if (ClientboundCustomPayloadPacket.DEBUG_POI_ADDED_PACKET.equals(resourceLocation)) {
                                blockPos13 = friendlyByteBuf.readBlockPos();
                                string11 = friendlyByteBuf.readUtf();
                                yb = friendlyByteBuf.readInt();
                                BrainDebugRenderer.PoiInfo poiInfo = new BrainDebugRenderer.PoiInfo(blockPos13, string11, yb);
                                this.minecraft.debugRenderer.brainDebugRenderer.addPoi(poiInfo);
                            } else if (ClientboundCustomPayloadPacket.DEBUG_POI_REMOVED_PACKET.equals(resourceLocation)) {
                                blockPos13 = friendlyByteBuf.readBlockPos();
                                this.minecraft.debugRenderer.brainDebugRenderer.removePoi(blockPos13);
                            } else if (ClientboundCustomPayloadPacket.DEBUG_POI_TICKET_COUNT_PACKET.equals(resourceLocation)) {
                                blockPos13 = friendlyByteBuf.readBlockPos();
                                ac = friendlyByteBuf.readInt();
                                this.minecraft.debugRenderer.brainDebugRenderer.setFreeTicketCount(blockPos13, ac);
                            } else if (ClientboundCustomPayloadPacket.DEBUG_GOAL_SELECTOR.equals(resourceLocation)) {
                                blockPos13 = friendlyByteBuf.readBlockPos();
                                ac = friendlyByteBuf.readInt();
                                yb = friendlyByteBuf.readInt();
                                list5 = Lists.newArrayList();

                                for(w = 0; w < yb; ++w) {
                                    x = friendlyByteBuf.readInt();
                                    boolean bl = friendlyByteBuf.readBoolean();
                                    String string2 = friendlyByteBuf.readUtf(255);
                                    list5.add(new GoalSelectorDebugRenderer.DebugGoal(blockPos13, x, string2, bl));
                                }

                                this.minecraft.debugRenderer.goalSelectorRenderer.addGoalSelector(ac, list5);
                            } else if (ClientboundCustomPayloadPacket.DEBUG_RAIDS.equals(resourceLocation)) {
                                y = friendlyByteBuf.readInt();
                                Collection<BlockPos> collection = Lists.newArrayList();

                                for(yb = 0; yb < y; ++yb) {
                                    collection.add(friendlyByteBuf.readBlockPos());
                                }

                                this.minecraft.debugRenderer.raidDebugRenderer.setRaidCenters(collection);
                            } else {
                                int sb;
                                int xb;
                                double pb;
                                double qb;
                                double rb;
                                PositionImpl position2;
                                UUID uUID2;
                                if (ClientboundCustomPayloadPacket.DEBUG_BRAIN.equals(resourceLocation)) {
                                    pb = friendlyByteBuf.readDouble();
                                    qb = friendlyByteBuf.readDouble();
                                    rb = friendlyByteBuf.readDouble();
                                    position2 = new PositionImpl(pb, qb, rb);
                                    uUID2 = friendlyByteBuf.readUUID();
                                    sb = friendlyByteBuf.readInt();
                                    String string3 = friendlyByteBuf.readUtf();
                                    String string4 = friendlyByteBuf.readUtf();
                                    int bb = friendlyByteBuf.readInt();
                                    float h = friendlyByteBuf.readFloat();
                                    float cb = friendlyByteBuf.readFloat();
                                    String string5 = friendlyByteBuf.readUtf();
                                    boolean bl2 = friendlyByteBuf.readBoolean();
                                    Path path3;
                                    if (bl2) {
                                        path3 = Path.createFromStream(friendlyByteBuf);
                                    } else {
                                        path3 = null;
                                    }

                                    boolean bl3 = friendlyByteBuf.readBoolean();
                                    BrainDebugRenderer.BrainDump brainDump = new BrainDebugRenderer.BrainDump(uUID2, sb, string3, string4, bb, h, cb, position2, string5, path3, bl3);
                                    xb = friendlyByteBuf.readInt();

                                    int fb;
                                    for(fb = 0; fb < xb; ++fb) {
                                        String string6 = friendlyByteBuf.readUtf();
                                        brainDump.activities.add(string6);
                                    }

                                    fb = friendlyByteBuf.readInt();

                                    int hb;
                                    for(hb = 0; hb < fb; ++hb) {
                                        String string7 = friendlyByteBuf.readUtf();
                                        brainDump.behaviors.add(string7);
                                    }

                                    hb = friendlyByteBuf.readInt();

                                    int jb;
                                    for(jb = 0; jb < hb; ++jb) {
                                        String string8 = friendlyByteBuf.readUtf();
                                        brainDump.memories.add(string8);
                                    }

                                    jb = friendlyByteBuf.readInt();

                                    int lb;
                                    for(lb = 0; lb < jb; ++lb) {
                                        BlockPos blockPos7 = friendlyByteBuf.readBlockPos();
                                        brainDump.pois.add(blockPos7);
                                    }

                                    lb = friendlyByteBuf.readInt();

                                    int nb;
                                    for(nb = 0; nb < lb; ++nb) {
                                        BlockPos blockPos8 = friendlyByteBuf.readBlockPos();
                                        brainDump.potentialPois.add(blockPos8);
                                    }

                                    nb = friendlyByteBuf.readInt();

                                    for(int ob = 0; ob < nb; ++ob) {
                                        String string9 = friendlyByteBuf.readUtf();
                                        brainDump.gossips.add(string9);
                                    }

                                    this.minecraft.debugRenderer.brainDebugRenderer.addOrUpdateBrainDump(brainDump);
                                } else if (ClientboundCustomPayloadPacket.DEBUG_BEE.equals(resourceLocation)) {
                                    pb = friendlyByteBuf.readDouble();
                                    qb = friendlyByteBuf.readDouble();
                                    rb = friendlyByteBuf.readDouble();
                                    position2 = new PositionImpl(pb, qb, rb);
                                    uUID2 = friendlyByteBuf.readUUID();
                                    sb = friendlyByteBuf.readInt();
                                    boolean bl4 = friendlyByteBuf.readBoolean();
                                    BlockPos blockPos9 = null;
                                    if (bl4) {
                                        blockPos9 = friendlyByteBuf.readBlockPos();
                                    }

                                    boolean bl5 = friendlyByteBuf.readBoolean();
                                    BlockPos blockPos10 = null;
                                    if (bl5) {
                                        blockPos10 = friendlyByteBuf.readBlockPos();
                                    }

                                    int tb = friendlyByteBuf.readInt();
                                    boolean bl6 = friendlyByteBuf.readBoolean();
                                    Path path4 = null;
                                    if (bl6) {
                                        path4 = Path.createFromStream(friendlyByteBuf);
                                    }

                                    BeeDebugRenderer.BeeInfo beeInfo = new BeeDebugRenderer.BeeInfo(uUID2, sb, position2, path4, blockPos9, blockPos10, tb);
                                    int ub = friendlyByteBuf.readInt();

                                    int wb;
                                    for(wb = 0; wb < ub; ++wb) {
                                        String string10 = friendlyByteBuf.readUtf();
                                        beeInfo.goals.add(string10);
                                    }

                                    wb = friendlyByteBuf.readInt();

                                    for(xb = 0; xb < wb; ++xb) {
                                        BlockPos blockPos11 = friendlyByteBuf.readBlockPos();
                                        beeInfo.blacklistedHives.add(blockPos11);
                                    }

                                    this.minecraft.debugRenderer.beeDebugRenderer.addOrUpdateBeeInfo(beeInfo);
                                } else {
                                    int bc;
                                    if (ClientboundCustomPayloadPacket.DEBUG_HIVE.equals(resourceLocation)) {
                                        blockPos13 = friendlyByteBuf.readBlockPos();
                                        string11 = friendlyByteBuf.readUtf();
                                        yb = friendlyByteBuf.readInt();
                                        bc = friendlyByteBuf.readInt();
                                        boolean bl7 = friendlyByteBuf.readBoolean();
                                        BeeDebugRenderer.HiveInfo hiveInfo = new BeeDebugRenderer.HiveInfo(blockPos13, string11, yb, bc, bl7, this.level.getGameTime());
                                        this.minecraft.debugRenderer.beeDebugRenderer.addOrUpdateHiveInfo(hiveInfo);
                                    } else if (ClientboundCustomPayloadPacket.DEBUG_GAME_TEST_CLEAR.equals(resourceLocation)) {
                                        this.minecraft.debugRenderer.gameTestDebugRenderer.clear();
                                    } else if (ClientboundCustomPayloadPacket.DEBUG_GAME_TEST_ADD_MARKER.equals(resourceLocation)) {
                                        blockPos13 = friendlyByteBuf.readBlockPos();
                                        ac = friendlyByteBuf.readInt();
                                        String string12 = friendlyByteBuf.readUtf();
                                        bc = friendlyByteBuf.readInt();
                                        this.minecraft.debugRenderer.gameTestDebugRenderer.addMarker(blockPos13, ac, string12, bc);
                                    } else {
                                        LOGGER.warn((String)"Unknown custom packed identifier: {}", (Object)resourceLocation);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } finally {
            if (friendlyByteBuf != null) {
                friendlyByteBuf.release();
            }

        }

    }

    public void handleAddObjective(ClientboundSetObjectivePacket clientboundSetObjectivePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetObjectivePacket, this, (BlockableEventLoop)this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        String string = clientboundSetObjectivePacket.getObjectiveName();
        if (clientboundSetObjectivePacket.getMethod() == 0) {
            scoreboard.addObjective(string, ObjectiveCriteria.DUMMY, clientboundSetObjectivePacket.getDisplayName(), clientboundSetObjectivePacket.getRenderType());
        } else if (scoreboard.hasObjective(string)) {
            Objective objective = scoreboard.getObjective(string);
            if (clientboundSetObjectivePacket.getMethod() == 1) {
                scoreboard.removeObjective(objective);
            } else if (clientboundSetObjectivePacket.getMethod() == 2) {
                objective.setRenderType(clientboundSetObjectivePacket.getRenderType());
                objective.setDisplayName(clientboundSetObjectivePacket.getDisplayName());
            }
        }

    }

    public void handleSetScore(ClientboundSetScorePacket clientboundSetScorePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetScorePacket, this, (BlockableEventLoop)this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        String string = clientboundSetScorePacket.getObjectiveName();
        switch (clientboundSetScorePacket.getMethod()) {
            case CHANGE:
                Objective objective = scoreboard.getOrCreateObjective(string);
                Score score = scoreboard.getOrCreatePlayerScore(clientboundSetScorePacket.getOwner(), objective);
                score.setScore(clientboundSetScorePacket.getScore());
                break;
            case REMOVE:
                scoreboard.resetPlayerScore(clientboundSetScorePacket.getOwner(), scoreboard.getObjective(string));
        }

    }

    public void handleSetDisplayObjective(ClientboundSetDisplayObjectivePacket clientboundSetDisplayObjectivePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetDisplayObjectivePacket, this, (BlockableEventLoop)this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        String string = clientboundSetDisplayObjectivePacket.getObjectiveName();
        Objective objective = string == null ? null : scoreboard.getOrCreateObjective(string);
        scoreboard.setDisplayObjective(clientboundSetDisplayObjectivePacket.getSlot(), objective);
    }

    public void handleSetPlayerTeamPacket(ClientboundSetPlayerTeamPacket clientboundSetPlayerTeamPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetPlayerTeamPacket, this, (BlockableEventLoop)this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        PlayerTeam playerTeam2;
        if (clientboundSetPlayerTeamPacket.getMethod() == 0) {
            playerTeam2 = scoreboard.addPlayerTeam(clientboundSetPlayerTeamPacket.getName());
        } else {
            playerTeam2 = scoreboard.getPlayerTeam(clientboundSetPlayerTeamPacket.getName());
        }

        if (clientboundSetPlayerTeamPacket.getMethod() == 0 || clientboundSetPlayerTeamPacket.getMethod() == 2) {
            playerTeam2.setDisplayName(clientboundSetPlayerTeamPacket.getDisplayName());
            playerTeam2.setColor(clientboundSetPlayerTeamPacket.getColor());
            playerTeam2.unpackOptions(clientboundSetPlayerTeamPacket.getOptions());
            Team.Visibility visibility = Team.Visibility.byName(clientboundSetPlayerTeamPacket.getNametagVisibility());
            if (visibility != null) {
                playerTeam2.setNameTagVisibility(visibility);
            }

            Team.CollisionRule collisionRule = Team.CollisionRule.byName(clientboundSetPlayerTeamPacket.getCollisionRule());
            if (collisionRule != null) {
                playerTeam2.setCollisionRule(collisionRule);
            }

            playerTeam2.setPlayerPrefix(clientboundSetPlayerTeamPacket.getPlayerPrefix());
            playerTeam2.setPlayerSuffix(clientboundSetPlayerTeamPacket.getPlayerSuffix());
        }

        Iterator var6;
        String string2;
        if (clientboundSetPlayerTeamPacket.getMethod() == 0 || clientboundSetPlayerTeamPacket.getMethod() == 3) {
            var6 = clientboundSetPlayerTeamPacket.getPlayers().iterator();

            while(var6.hasNext()) {
                string2 = (String)var6.next();
                scoreboard.addPlayerToTeam(string2, playerTeam2);
            }
        }

        if (clientboundSetPlayerTeamPacket.getMethod() == 4) {
            var6 = clientboundSetPlayerTeamPacket.getPlayers().iterator();

            while(var6.hasNext()) {
                string2 = (String)var6.next();
                scoreboard.removePlayerFromTeam(string2, playerTeam2);
            }
        }

        if (clientboundSetPlayerTeamPacket.getMethod() == 1) {
            scoreboard.removePlayerTeam(playerTeam2);
        }

    }

    public void handleParticleEvent(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundLevelParticlesPacket, this, (BlockableEventLoop)this.minecraft);
        if (clientboundLevelParticlesPacket.getCount() == 0) {
            double d = (double)(clientboundLevelParticlesPacket.getMaxSpeed() * clientboundLevelParticlesPacket.getXDist());
            double e = (double)(clientboundLevelParticlesPacket.getMaxSpeed() * clientboundLevelParticlesPacket.getYDist());
            double f = (double)(clientboundLevelParticlesPacket.getMaxSpeed() * clientboundLevelParticlesPacket.getZDist());

            try {
                this.level.addParticle(clientboundLevelParticlesPacket.getParticle(), clientboundLevelParticlesPacket.isOverrideLimiter(), clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ(), d, e, f);
            } catch (Throwable var17) {
                LOGGER.warn((String)"Could not spawn particle effect {}", (Object)clientboundLevelParticlesPacket.getParticle());
            }
        } else {
            for(int i = 0; i < clientboundLevelParticlesPacket.getCount(); ++i) {
                double g = this.random.nextGaussian() * (double)clientboundLevelParticlesPacket.getXDist();
                double h = this.random.nextGaussian() * (double)clientboundLevelParticlesPacket.getYDist();
                double j = this.random.nextGaussian() * (double)clientboundLevelParticlesPacket.getZDist();
                double k = this.random.nextGaussian() * (double)clientboundLevelParticlesPacket.getMaxSpeed();
                double l = this.random.nextGaussian() * (double)clientboundLevelParticlesPacket.getMaxSpeed();
                double m = this.random.nextGaussian() * (double)clientboundLevelParticlesPacket.getMaxSpeed();

                try {
                    this.level.addParticle(clientboundLevelParticlesPacket.getParticle(), clientboundLevelParticlesPacket.isOverrideLimiter(), clientboundLevelParticlesPacket.getX() + g, clientboundLevelParticlesPacket.getY() + h, clientboundLevelParticlesPacket.getZ() + j, k, l, m);
                } catch (Throwable var16) {
                    LOGGER.warn((String)"Could not spawn particle effect {}", (Object)clientboundLevelParticlesPacket.getParticle());
                    return;
                }
            }
        }

    }

    public void handleUpdateAttributes(ClientboundUpdateAttributesPacket clientboundUpdateAttributesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundUpdateAttributesPacket, this, (BlockableEventLoop)this.minecraft);
        Entity entity = this.level.getEntity(clientboundUpdateAttributesPacket.getEntityId());
        if (entity != null) {
            if (!(entity instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + entity + ")");
            } else {
                AttributeMap attributeMap = ((LivingEntity)entity).getAttributes();
                Iterator var4 = clientboundUpdateAttributesPacket.getValues().iterator();

                while(true) {
                    while(var4.hasNext()) {
                        ClientboundUpdateAttributesPacket.AttributeSnapshot attributeSnapshot = (ClientboundUpdateAttributesPacket.AttributeSnapshot)var4.next();
                        AttributeInstance attributeInstance = attributeMap.getInstance(attributeSnapshot.getAttribute());
                        if (attributeInstance == null) {
                            LOGGER.warn((String)"Entity {} does not have attribute {}", (Object)entity, (Object)Registry.ATTRIBUTE.getKey(attributeSnapshot.getAttribute()));
                        } else {
                            attributeInstance.setBaseValue(attributeSnapshot.getBase());
                            attributeInstance.removeModifiers();
                            Iterator var7 = attributeSnapshot.getModifiers().iterator();

                            while(var7.hasNext()) {
                                AttributeModifier attributeModifier = (AttributeModifier)var7.next();
                                attributeInstance.addTransientModifier(attributeModifier);
                            }
                        }
                    }

                    return;
                }
            }
        }
    }

    public void handlePlaceRecipe(ClientboundPlaceGhostRecipePacket clientboundPlaceGhostRecipePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPlaceGhostRecipePacket, this, (BlockableEventLoop)this.minecraft);
        AbstractContainerMenu abstractContainerMenu = this.minecraft.player.containerMenu;
        if (abstractContainerMenu.containerId == clientboundPlaceGhostRecipePacket.getContainerId() && abstractContainerMenu.isSynched(this.minecraft.player)) {
            this.recipeManager.byKey(clientboundPlaceGhostRecipePacket.getRecipe()).ifPresent((recipe) -> {
                if (this.minecraft.screen instanceof RecipeUpdateListener) {
                    RecipeBookComponent recipeBookComponent = ((RecipeUpdateListener)this.minecraft.screen).getRecipeBookComponent();
                    recipeBookComponent.setupGhostRecipe(recipe, abstractContainerMenu.slots);
                }

            });
        }
    }

    public void handleLightUpdatePacked(ClientboundLightUpdatePacket clientboundLightUpdatePacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundLightUpdatePacket, this, (BlockableEventLoop)this.minecraft);
        int i = clientboundLightUpdatePacket.getX();
        int j = clientboundLightUpdatePacket.getZ();
        LevelLightEngine levelLightEngine = this.level.getChunkSource().getLightEngine();
        int k = clientboundLightUpdatePacket.getSkyYMask();
        int l = clientboundLightUpdatePacket.getEmptySkyYMask();
        Iterator<byte[]> iterator = clientboundLightUpdatePacket.getSkyUpdates().iterator();
        this.readSectionList(i, j, levelLightEngine, LightLayer.SKY, k, l, iterator, clientboundLightUpdatePacket.getTrustEdges());
        int m = clientboundLightUpdatePacket.getBlockYMask();
        int n = clientboundLightUpdatePacket.getEmptyBlockYMask();
        Iterator<byte[]> iterator2 = clientboundLightUpdatePacket.getBlockUpdates().iterator();
        this.readSectionList(i, j, levelLightEngine, LightLayer.BLOCK, m, n, iterator2, clientboundLightUpdatePacket.getTrustEdges());
    }

    public void handleMerchantOffers(ClientboundMerchantOffersPacket clientboundMerchantOffersPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundMerchantOffersPacket, this, (BlockableEventLoop)this.minecraft);
        AbstractContainerMenu abstractContainerMenu = this.minecraft.player.containerMenu;
        if (clientboundMerchantOffersPacket.getContainerId() == abstractContainerMenu.containerId && abstractContainerMenu instanceof MerchantMenu) {
            ((MerchantMenu)abstractContainerMenu).setOffers(new MerchantOffers(clientboundMerchantOffersPacket.getOffers().createTag()));
            ((MerchantMenu)abstractContainerMenu).setXp(clientboundMerchantOffersPacket.getVillagerXp());
            ((MerchantMenu)abstractContainerMenu).setMerchantLevel(clientboundMerchantOffersPacket.getVillagerLevel());
            ((MerchantMenu)abstractContainerMenu).setShowProgressBar(clientboundMerchantOffersPacket.showProgress());
            ((MerchantMenu)abstractContainerMenu).setCanRestock(clientboundMerchantOffersPacket.canRestock());
        }

    }

    public void handleSetChunkCacheRadius(ClientboundSetChunkCacheRadiusPacket clientboundSetChunkCacheRadiusPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetChunkCacheRadiusPacket, this, (BlockableEventLoop)this.minecraft);
        this.serverChunkRadius = clientboundSetChunkCacheRadiusPacket.getRadius();
        this.level.getChunkSource().updateViewRadius(clientboundSetChunkCacheRadiusPacket.getRadius());
    }

    public void handleSetChunkCacheCenter(ClientboundSetChunkCacheCenterPacket clientboundSetChunkCacheCenterPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetChunkCacheCenterPacket, this, (BlockableEventLoop)this.minecraft);
        this.level.getChunkSource().updateViewCenter(clientboundSetChunkCacheCenterPacket.getX(), clientboundSetChunkCacheCenterPacket.getZ());
    }

    public void handleBlockBreakAck(ClientboundBlockBreakAckPacket clientboundBlockBreakAckPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundBlockBreakAckPacket, this, (BlockableEventLoop)this.minecraft);
        this.minecraft.gameMode.handleBlockBreakAck(this.level, clientboundBlockBreakAckPacket.getPos(), clientboundBlockBreakAckPacket.getState(), clientboundBlockBreakAckPacket.action(), clientboundBlockBreakAckPacket.allGood());
    }

    private void readSectionList(int i, int j, LevelLightEngine levelLightEngine, LightLayer lightLayer, int k, int l, Iterator<byte[]> iterator, boolean bl) {
        for(int m = 0; m < 18; ++m) {
            int n = -1 + m;
            boolean bl2 = (k & 1 << m) != 0;
            boolean bl3 = (l & 1 << m) != 0;
            if (bl2 || bl3) {
                levelLightEngine.queueSectionData(lightLayer, SectionPos.of(i, n, j), bl2 ? new DataLayer((byte[])((byte[])iterator.next()).clone()) : new DataLayer(), bl);
                this.level.setSectionDirtyWithNeighbors(i, n, j);
            }
        }

    }

    public Connection getConnection() {
        return this.connection;
    }

    public Collection<PlayerInfo> getOnlinePlayers() {
        return this.playerInfoMap.values();
    }

    @Nullable
    public PlayerInfo getPlayerInfo(UUID uUID) {
        return (PlayerInfo)this.playerInfoMap.get(uUID);
    }

    @Nullable
    public PlayerInfo getPlayerInfo(String string) {
        Iterator var2 = this.playerInfoMap.values().iterator();

        PlayerInfo playerInfo;
        do {
            if (!var2.hasNext()) {
                return null;
            }

            playerInfo = (PlayerInfo)var2.next();
        } while(!playerInfo.getProfile().getName().equals(string));

        return playerInfo;
    }

    public GameProfile getLocalGameProfile() {
        return this.localGameProfile;
    }

    public ClientAdvancements getAdvancements() {
        return this.advancements;
    }

    public CommandDispatcher<SharedSuggestionProvider> getCommands() {
        return this.commands;
    }

    public ClientLevel getLevel() {
        return this.level;
    }

    public TagManager getTags() {
        return this.tags;
    }

    public DebugQueryHandler getDebugQueryHandler() {
        return this.debugQueryHandler;
    }

    public UUID getId() {
        return this.id;
    }

    public Set<ResourceKey<Level>> levels() {
        return this.levels;
    }

    public RegistryAccess registryAccess() {
        return this.registryAccess;
    }
}

