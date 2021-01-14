package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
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
import java.util.Map.Entry;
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
import net.minecraft.client.resources.sounds.BeeSoundInstance;
import net.minecraft.client.resources.sounds.GuardianAttackSoundInstance;
import net.minecraft.client.resources.sounds.MinecartSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.searchtree.MutableSearchTree;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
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
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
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
import net.minecraft.tags.StaticTags;
import net.minecraft.tags.TagContainer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.item.crafting.Recipe;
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
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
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
    private static final Component GENERIC_DISCONNECT_MESSAGE = new TranslatableComponent("disconnect.lost");
    /**
     * The NetworkManager instance used to communicate with the server, used to respond to various packets (primarilly movement and plugin channel related ones) and check the status of the network connection externally
     */
    private final Connection connection;
    private final GameProfile localGameProfile;
    /**
     * Seems to be either null (integrated server) or an instance of either GuiMultiplayer (when connecting to a server) or GuiScreenReamlsTOS (when connecting to MCO server)
     */
    private final Screen callbackScreen;
    /**
     * Reference to the Minecraft instance, which many handler methods operate on
     */
    private Minecraft minecraft;
    /**
     * Reference to the current ClientWorld instance, which many handler methods operate on
     */
    private ClientLevel level;
    private ClientLevel.ClientLevelData levelData;
    /**
     * True if the client has finished downloading terrain and may spawn. Set upon receipt of S08PacketPlayerPosLook, reset upon respawning
     */
    private boolean started;
    /**
     * A mapping from player names to their respective GuiPlayerInfo (specifies the clients response time to the server)
     */
    private final Map<UUID, PlayerInfo> playerInfoMap = Maps.newHashMap();
    private final ClientAdvancements advancements;
    private final ClientSuggestionProvider suggestionsProvider;
    private TagContainer tags = TagContainer.EMPTY;
    private final DebugQueryHandler debugQueryHandler = new DebugQueryHandler(this);
    private int serverChunkRadius = 3;
    /**
     * Just an ordinary random number generator, used to randomize audio pitch of item/orb pickup and randomize both particlespawn offset and velocity
     */
    private final Random random = new Random();
    private CommandDispatcher<SharedSuggestionProvider> commands = new CommandDispatcher<>();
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

    /**
     * Clears the WorldClient instance associated with this NetHandlerPlayClient
     */
    public void cleanup() {
        this.level = null;
    }

    public RecipeManager getRecipeManager() {
        return this.recipeManager;
    }

    /**
     * Registers some server properties (gametype,hardcore-mode,terraintype,difficulty,player limit), creates a new WorldClient and sets the player initial dimension
     */
    @Override
    public void handleLogin(ClientboundLoginPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.gameMode = new MultiPlayerGameMode(this.minecraft, this);
        if (!this.connection.isMemoryConnection()) {
            StaticTags.resetAllToEmpty();
        }

        ArrayList<ResourceKey<Level>> arrayList = Lists.newArrayList(packet.levels());
        Collections.shuffle(arrayList);
        this.levels = Sets.newLinkedHashSet(arrayList);
        this.registryAccess = packet.registryAccess();
        ResourceKey<Level> resourceKey = packet.getDimension();
        DimensionType dimensionType = packet.getDimensionType();
        this.serverChunkRadius = packet.getChunkRadius();
        boolean bl = packet.isDebug();
        boolean bl2 = packet.isFlat();
        ClientLevel.ClientLevelData clientLevelData = new ClientLevel.ClientLevelData(Difficulty.NORMAL, packet.isHardcore(), bl2);
        this.levelData = clientLevelData;
        this.level = new ClientLevel(
            this,
            clientLevelData,
            resourceKey,
            dimensionType,
            this.serverChunkRadius,
            this.minecraft::getProfiler,
            this.minecraft.levelRenderer,
            bl,
            packet.getSeed()
        );
        this.minecraft.setLevel(this.level);
        if (this.minecraft.player == null) {
            this.minecraft.player = this.minecraft.gameMode.createPlayer(this.level, new StatsCounter(), new ClientRecipeBook());
            this.minecraft.player.yRot = -180.0F;
            if (this.minecraft.getSingleplayerServer() != null) {
                this.minecraft.getSingleplayerServer().setUUID(this.minecraft.player.getUUID());
            }
        }

        this.minecraft.debugRenderer.clear();
        this.minecraft.player.resetPos();
        int i = packet.getPlayerId();
        this.level.addPlayer(i, this.minecraft.player);
        this.minecraft.player.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.gameMode.adjustPlayer(this.minecraft.player);
        this.minecraft.cameraEntity = this.minecraft.player;
        this.minecraft.setScreen(new ReceivingLevelScreen());
        this.minecraft.player.setId(i);
        this.minecraft.player.setReducedDebugInfo(packet.isReducedDebugInfo());
        this.minecraft.player.setShowDeathScreen(packet.shouldShowDeathScreen());
        this.minecraft.gameMode.setLocalMode(packet.getGameType());
        this.minecraft.gameMode.setPreviousLocalMode(packet.getPreviousGameType());
        this.minecraft.options.broadcastOptions();
        this.connection
            .send(
                new ServerboundCustomPayloadPacket(
                    ServerboundCustomPayloadPacket.BRAND, new FriendlyByteBuf(Unpooled.buffer()).writeUtf(ClientBrandRetriever.getClientModName())
                )
            );
        this.minecraft.getGame().onStartGameSession();
    }

    /**
     * Spawns an instance of the objecttype indicated by the packet and sets its position and momentum
     */
    @Override
    public void handleAddEntity(ClientboundAddEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        double d = packet.getX();
        double e = packet.getY();
        double f = packet.getZ();
        EntityType<?> entityType = packet.getType();
        Entity entity;
        if (entityType == EntityType.CHEST_MINECART) {
            entity = new MinecartChest(this.level, d, e, f);
        } else if (entityType == EntityType.FURNACE_MINECART) {
            entity = new MinecartFurnace(this.level, d, e, f);
        } else if (entityType == EntityType.TNT_MINECART) {
            entity = new MinecartTNT(this.level, d, e, f);
        } else if (entityType == EntityType.SPAWNER_MINECART) {
            entity = new MinecartSpawner(this.level, d, e, f);
        } else if (entityType == EntityType.HOPPER_MINECART) {
            entity = new MinecartHopper(this.level, d, e, f);
        } else if (entityType == EntityType.COMMAND_BLOCK_MINECART) {
            entity = new MinecartCommandBlock(this.level, d, e, f);
        } else if (entityType == EntityType.MINECART) {
            entity = new Minecart(this.level, d, e, f);
        } else if (entityType == EntityType.FISHING_BOBBER) {
            Entity entity8 = this.level.getEntity(packet.getData());
            if (entity8 instanceof Player) {
                entity = new FishingHook(this.level, (Player)entity8, d, e, f);
            } else {
                entity = null;
            }
        } else if (entityType == EntityType.ARROW) {
            entity = new Arrow(this.level, d, e, f);
            Entity entity12 = this.level.getEntity(packet.getData());
            if (entity12 != null) {
                ((AbstractArrow)entity).setOwner(entity12);
            }
        } else if (entityType == EntityType.SPECTRAL_ARROW) {
            entity = new SpectralArrow(this.level, d, e, f);
            Entity entity14 = this.level.getEntity(packet.getData());
            if (entity14 != null) {
                ((AbstractArrow)entity).setOwner(entity14);
            }
        } else if (entityType == EntityType.TRIDENT) {
            entity = new ThrownTrident(this.level, d, e, f);
            Entity entity16 = this.level.getEntity(packet.getData());
            if (entity16 != null) {
                ((AbstractArrow)entity).setOwner(entity16);
            }
        } else if (entityType == EntityType.SNOWBALL) {
            entity = new Snowball(this.level, d, e, f);
        } else if (entityType == EntityType.LLAMA_SPIT) {
            entity = new LlamaSpit(this.level, d, e, f, packet.getXa(), packet.getYa(), packet.getZa());
        } else if (entityType == EntityType.ITEM_FRAME) {
            entity = new ItemFrame(this.level, new BlockPos(d, e, f), Direction.from3DDataValue(packet.getData()));
        } else if (entityType == EntityType.LEASH_KNOT) {
            entity = new LeashFenceKnotEntity(this.level, new BlockPos(d, e, f));
        } else if (entityType == EntityType.ENDER_PEARL) {
            entity = new ThrownEnderpearl(this.level, d, e, f);
        } else if (entityType == EntityType.EYE_OF_ENDER) {
            entity = new EyeOfEnder(this.level, d, e, f);
        } else if (entityType == EntityType.FIREWORK_ROCKET) {
            entity = new FireworkRocketEntity(this.level, d, e, f, ItemStack.EMPTY);
        } else if (entityType == EntityType.FIREBALL) {
            entity = new LargeFireball(this.level, d, e, f, packet.getXa(), packet.getYa(), packet.getZa());
        } else if (entityType == EntityType.DRAGON_FIREBALL) {
            entity = new DragonFireball(this.level, d, e, f, packet.getXa(), packet.getYa(), packet.getZa());
        } else if (entityType == EntityType.SMALL_FIREBALL) {
            entity = new SmallFireball(this.level, d, e, f, packet.getXa(), packet.getYa(), packet.getZa());
        } else if (entityType == EntityType.WITHER_SKULL) {
            entity = new WitherSkull(this.level, d, e, f, packet.getXa(), packet.getYa(), packet.getZa());
        } else if (entityType == EntityType.SHULKER_BULLET) {
            entity = new ShulkerBullet(this.level, d, e, f, packet.getXa(), packet.getYa(), packet.getZa());
        } else if (entityType == EntityType.EGG) {
            entity = new ThrownEgg(this.level, d, e, f);
        } else if (entityType == EntityType.EVOKER_FANGS) {
            entity = new EvokerFangs(this.level, d, e, f, 0.0F, 0, null);
        } else if (entityType == EntityType.POTION) {
            entity = new ThrownPotion(this.level, d, e, f);
        } else if (entityType == EntityType.EXPERIENCE_BOTTLE) {
            entity = new ThrownExperienceBottle(this.level, d, e, f);
        } else if (entityType == EntityType.BOAT) {
            entity = new Boat(this.level, d, e, f);
        } else if (entityType == EntityType.TNT) {
            entity = new PrimedTnt(this.level, d, e, f, null);
        } else if (entityType == EntityType.ARMOR_STAND) {
            entity = new ArmorStand(this.level, d, e, f);
        } else if (entityType == EntityType.END_CRYSTAL) {
            entity = new EndCrystal(this.level, d, e, f);
        } else if (entityType == EntityType.ITEM) {
            entity = new ItemEntity(this.level, d, e, f);
        } else if (entityType == EntityType.FALLING_BLOCK) {
            entity = new FallingBlockEntity(this.level, d, e, f, Block.stateById(packet.getData()));
        } else if (entityType == EntityType.AREA_EFFECT_CLOUD) {
            entity = new AreaEffectCloud(this.level, d, e, f);
        } else if (entityType == EntityType.LIGHTNING_BOLT) {
            entity = new LightningBolt(EntityType.LIGHTNING_BOLT, this.level);
        } else {
            entity = null;
        }

        if (entity != null) {
            int i = packet.getId();
            entity.setPacketCoordinates(d, e, f);
            entity.moveTo(d, e, f);
            entity.xRot = packet.getxRot() * 360 / 256.0F;
            entity.yRot = packet.getyRot() * 360 / 256.0F;
            entity.setId(i);
            entity.setUUID(packet.getUUID());
            this.level.putNonPlayerEntity(i, entity);
            if (entity instanceof AbstractMinecart) {
                this.minecraft.getSoundManager().play(new MinecartSoundInstance((AbstractMinecart)entity));
            }
        }
    }

    /**
     * Spawns an experience orb and sets its value (amount of XP)
     */
    @Override
    public void handleAddExperienceOrb(ClientboundAddExperienceOrbPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        double d = packet.getX();
        double e = packet.getY();
        double f = packet.getZ();
        Entity entity = new ExperienceOrb(this.level, d, e, f, packet.getValue());
        entity.setPacketCoordinates(d, e, f);
        entity.yRot = 0.0F;
        entity.xRot = 0.0F;
        entity.setId(packet.getId());
        this.level.putNonPlayerEntity(packet.getId(), entity);
    }

    /**
     * Handles the spawning of a painting object
     */
    @Override
    public void handleAddPainting(ClientboundAddPaintingPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Painting painting = new Painting(this.level, packet.getPos(), packet.getDirection(), packet.getMotive());
        painting.setId(packet.getId());
        painting.setUUID(packet.getUUID());
        this.level.putNonPlayerEntity(packet.getId(), painting);
    }

    /**
     * Sets the velocity of the specified entity to the specified value
     */
    @Override
    public void handleSetEntityMotion(ClientboundSetEntityMotionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getId());
        if (entity != null) {
            entity.lerpMotion(packet.getXa() / 8000.0, packet.getYa() / 8000.0, packet.getZa() / 8000.0);
        }
    }

    /**
     * Invoked when the server registers new proximate objects in your watchlist or when objects in your watchlist have changed -> Registers any changes locally
     */
    @Override
    public void handleSetEntityData(ClientboundSetEntityDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getId());
        if (entity != null && packet.getUnpackedData() != null) {
            entity.getEntityData().assignValues(packet.getUnpackedData());
        }
    }

    /**
     * Handles the creation of a nearby player entity, sets the position and held item
     */
    @Override
    public void handleAddPlayer(ClientboundAddPlayerPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        double d = packet.getX();
        double e = packet.getY();
        double f = packet.getZ();
        float g = packet.getyRot() * 360 / 256.0F;
        float h = packet.getxRot() * 360 / 256.0F;
        int i = packet.getEntityId();
        RemotePlayer remotePlayer = new RemotePlayer(this.minecraft.level, this.getPlayerInfo(packet.getPlayerId()).getProfile());
        remotePlayer.setId(i);
        remotePlayer.setPosAndOldPos(d, e, f);
        remotePlayer.setPacketCoordinates(d, e, f);
        remotePlayer.absMoveTo(d, e, f, g, h);
        this.level.addPlayer(i, remotePlayer);
    }

    /**
     * Updates an entity's position and rotation as specified by the packet
     */
    @Override
    public void handleTeleportEntity(ClientboundTeleportEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getId());
        if (entity != null) {
            double d = packet.getX();
            double e = packet.getY();
            double f = packet.getZ();
            entity.setPacketCoordinates(d, e, f);
            if (!entity.isControlledByLocalInstance()) {
                float g = packet.getyRot() * 360 / 256.0F;
                float h = packet.getxRot() * 360 / 256.0F;
                entity.lerpTo(d, e, f, g, h, 3, true);
                entity.setOnGround(packet.isOnGround());
            }
        }
    }

    /**
     * Updates which hotbar slot of the player is currently selected
     */
    @Override
    public void handleSetCarriedItem(ClientboundSetCarriedItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        if (Inventory.isHotbarSlot(packet.getSlot())) {
            this.minecraft.player.inventory.selected = packet.getSlot();
        }
    }

    /**
     * Updates the specified entity's position by the specified relative moment and absolute rotation. Note that subclassing of the packet allows for the specification of a subset of this data (e.g. only rel. position, abs. rotation or both).
     */
    @Override
    public void handleMoveEntity(ClientboundMoveEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = packet.getEntity(this.level);
        if (entity != null) {
            if (!entity.isControlledByLocalInstance()) {
                if (packet.hasPosition()) {
                    Vec3 vec3 = packet.updateEntityPosition(entity.getPacketCoordinates());
                    entity.setPacketCoordinates(vec3);
                    float f = packet.hasRotation() ? packet.getyRot() * 360 / 256.0F : entity.yRot;
                    float g = packet.hasRotation() ? packet.getxRot() * 360 / 256.0F : entity.xRot;
                    entity.lerpTo(vec3.x(), vec3.y(), vec3.z(), f, g, 3, false);
                } else if (packet.hasRotation()) {
                    float h = packet.getyRot() * 360 / 256.0F;
                    float i = packet.getxRot() * 360 / 256.0F;
                    entity.lerpTo(entity.getX(), entity.getY(), entity.getZ(), h, i, 3, false);
                }

                entity.setOnGround(packet.isOnGround());
            }
        }
    }

    /**
     * Updates the direction in which the specified entity is looking, normally this head rotation is independent of the rotation of the entity itself
     */
    @Override
    public void handleRotateMob(ClientboundRotateHeadPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = packet.getEntity(this.level);
        if (entity != null) {
            float f = packet.getYHeadRot() * 360 / 256.0F;
            entity.lerpHeadTo(f, 3);
        }
    }

    @Override
    public void handleRemoveEntity(ClientboundRemoveEntitiesPacket clientboundRemoveEntitiesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundRemoveEntitiesPacket, this, this.minecraft);

        for (int i = 0; i < clientboundRemoveEntitiesPacket.getEntityIds().length; i++) {
            int j = clientboundRemoveEntitiesPacket.getEntityIds()[i];
            this.level.removeEntity(j);
        }
    }

    @Override
    public void handleMovePlayer(ClientboundPlayerPositionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Player player = this.minecraft.player;
        Vec3 vec3 = player.getDeltaMovement();
        boolean bl = packet.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.X);
        boolean bl2 = packet.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.Y);
        boolean bl3 = packet.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.Z);
        double d;
        double e;
        if (bl) {
            d = vec3.x();
            e = player.getX() + packet.getX();
            player.xOld = player.xOld + packet.getX();
        } else {
            d = 0.0;
            e = packet.getX();
            player.xOld = e;
        }

        double h;
        double i;
        if (bl2) {
            h = vec3.y();
            i = player.getY() + packet.getY();
            player.yOld = player.yOld + packet.getY();
        } else {
            h = 0.0;
            i = packet.getY();
            player.yOld = i;
        }

        double l;
        double m;
        if (bl3) {
            l = vec3.z();
            m = player.getZ() + packet.getZ();
            player.zOld = player.zOld + packet.getZ();
        } else {
            l = 0.0;
            m = packet.getZ();
            player.zOld = m;
        }

        if (player.tickCount > 0 && player.getVehicle() != null) {
            player.removeVehicle();
        }

        player.setPosRaw(e, i, m);
        player.xo = e;
        player.yo = i;
        player.zo = m;
        player.setDeltaMovement(d, h, l);
        float p = packet.getYRot();
        float q = packet.getXRot();
        if (packet.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.X_ROT)) {
            q += player.xRot;
        }

        if (packet.getRelativeArguments().contains(ClientboundPlayerPositionPacket.RelativeArgument.Y_ROT)) {
            p += player.yRot;
        }

        player.absMoveTo(e, i, m, p, q);
        this.connection.send(new ServerboundAcceptTeleportationPacket(packet.getId()));
        this.connection.send(new ServerboundMovePlayerPacket.PosRot(player.getX(), player.getY(), player.getZ(), player.yRot, player.xRot, false));
        if (!this.started) {
            this.started = true;
            this.minecraft.setScreen(null);
        }
    }

    /**
     * Received from the servers PlayerManager if between 1 and 64 blocks in a chunk are changed. If only one block requires an update, the server sends S23PacketBlockChange and if 64 or more blocks are changed, the server sends S21PacketChunkData
     */
    @Override
    public void handleChunkBlocksUpdate(ClientboundSectionBlocksUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        int i = 19 | (packet.shouldSuppressLightUpdates() ? 128 : 0);
        packet.runUpdates((blockPos, blockState) -> this.level.setBlock(blockPos, blockState, i));
    }

    /**
     * Updates the specified chunk with the supplied data, marks it for re-rendering and lighting recalculation
     */
    @Override
    public void handleLevelChunk(ClientboundLevelChunkPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        int i = packet.getX();
        int j = packet.getZ();
        ChunkBiomeContainer chunkBiomeContainer = packet.getBiomes() == null
            ? null
            : new ChunkBiomeContainer(this.registryAccess.registryOrThrow(Registry.BIOME_REGISTRY), packet.getBiomes());
        LevelChunk levelChunk = this.level
            .getChunkSource()
            .replaceWithPacketData(
                i, j, chunkBiomeContainer, packet.getReadBuffer(), packet.getHeightmaps(), packet.getAvailableSections(), packet.isFullChunk()
            );
        if (levelChunk != null && packet.isFullChunk()) {
            this.level.reAddEntitiesToChunk(levelChunk);
        }

        for (int k = 0; k < 16; k++) {
            this.level.setSectionDirtyWithNeighbors(i, k, j);
        }

        for (CompoundTag compoundTag : packet.getBlockEntitiesTags()) {
            BlockPos blockPos = new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z"));
            BlockEntity blockEntity = this.level.getBlockEntity(blockPos);
            if (blockEntity != null) {
                blockEntity.load(this.level.getBlockState(blockPos), compoundTag);
            }
        }
    }

    @Override
    public void handleForgetLevelChunk(ClientboundForgetLevelChunkPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        int i = packet.getX();
        int j = packet.getZ();
        ClientChunkCache clientChunkCache = this.level.getChunkSource();
        clientChunkCache.drop(i, j);
        LevelLightEngine levelLightEngine = clientChunkCache.getLightEngine();

        for (int k = 0; k < 16; k++) {
            this.level.setSectionDirtyWithNeighbors(i, k, j);
            levelLightEngine.updateSectionStatus(SectionPos.of(i, k, j), true);
        }

        levelLightEngine.enableLightSources(new ChunkPos(i, j), false);
    }

    /**
     * Updates the block and metadata and generates a blockupdate (and notify the clients)
     */
    @Override
    public void handleBlockUpdate(ClientboundBlockUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.level.setKnownState(packet.getPos(), packet.getBlockState());
    }

    /**
     * Closes the network channel
     */
    @Override
    public void handleDisconnect(ClientboundDisconnectPacket packet) {
        this.connection.disconnect(packet.getReason());
    }

    /**
     * Invoked when disconnecting, the parameter is a ChatComponent describing the reason for termination
     */
    @Override
    public void onDisconnect(Component reason) {
        this.minecraft.clearLevel();
        if (this.callbackScreen != null) {
            if (this.callbackScreen instanceof RealmsScreen) {
                this.minecraft.setScreen(new DisconnectedRealmsScreen(this.callbackScreen, GENERIC_DISCONNECT_MESSAGE, reason));
            } else {
                this.minecraft.setScreen(new DisconnectedScreen(this.callbackScreen, GENERIC_DISCONNECT_MESSAGE, reason));
            }
        } else {
            this.minecraft.setScreen(new DisconnectedScreen(new JoinMultiplayerScreen(new TitleScreen()), GENERIC_DISCONNECT_MESSAGE, reason));
        }
    }

    public void send(Packet<?> packet) {
        this.connection.send(packet);
    }

    @Override
    public void handleTakeItemEntity(ClientboundTakeItemEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getItemId());
        LivingEntity livingEntity = (LivingEntity)this.level.getEntity(packet.getPlayerId());
        if (livingEntity == null) {
            livingEntity = this.minecraft.player;
        }

        if (entity != null) {
            if (entity instanceof ExperienceOrb) {
                this.level
                    .playLocalSound(
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.PLAYERS,
                        0.1F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.35F + 0.9F,
                        false
                    );
            } else {
                this.level
                    .playLocalSound(
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        SoundEvents.ITEM_PICKUP,
                        SoundSource.PLAYERS,
                        0.2F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 1.4F + 2.0F,
                        false
                    );
            }

            this.minecraft
                .particleEngine
                .add(new ItemPickupParticle(this.minecraft.getEntityRenderDispatcher(), this.minecraft.renderBuffers(), this.level, entity, livingEntity));
            if (entity instanceof ItemEntity) {
                ItemEntity itemEntity = (ItemEntity)entity;
                ItemStack itemStack = itemEntity.getItem();
                itemStack.shrink(packet.getAmount());
                if (itemStack.isEmpty()) {
                    this.level.removeEntity(packet.getItemId());
                }
            } else {
                this.level.removeEntity(packet.getItemId());
            }
        }
    }

    /**
     * Prints a chatmessage in the chat GUI
     */
    @Override
    public void handleChat(ClientboundChatPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.gui.handleChat(packet.getType(), packet.getMessage(), packet.getSender());
    }

    /**
     * Renders a specified animation: Waking up a player, a living entity swinging its currently held item, being hurt or receiving a critical hit by normal or magical means
     */
    @Override
    public void handleAnimate(ClientboundAnimatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getId());
        if (entity != null) {
            if (packet.getAction() == 0) {
                LivingEntity livingEntity = (LivingEntity)entity;
                livingEntity.swing(InteractionHand.MAIN_HAND);
            } else if (packet.getAction() == 3) {
                LivingEntity livingEntity2 = (LivingEntity)entity;
                livingEntity2.swing(InteractionHand.OFF_HAND);
            } else if (packet.getAction() == 1) {
                entity.animateHurt();
            } else if (packet.getAction() == 2) {
                Player player = (Player)entity;
                player.stopSleepInBed(false, false);
            } else if (packet.getAction() == 4) {
                this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.CRIT);
            } else if (packet.getAction() == 5) {
                this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.ENCHANTED_HIT);
            }
        }
    }

    /**
     * Spawns the mob entity at the specified location, with the specified rotation, momentum and type. Updates the entities Datawatchers with the entity metadata specified in the packet
     */
    @Override
    public void handleAddMob(ClientboundAddMobPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        double d = packet.getX();
        double e = packet.getY();
        double f = packet.getZ();
        float g = packet.getyRot() * 360 / 256.0F;
        float h = packet.getxRot() * 360 / 256.0F;
        LivingEntity livingEntity = (LivingEntity)EntityType.create(packet.getType(), this.minecraft.level);
        if (livingEntity != null) {
            livingEntity.setPacketCoordinates(d, e, f);
            livingEntity.yBodyRot = packet.getyHeadRot() * 360 / 256.0F;
            livingEntity.yHeadRot = packet.getyHeadRot() * 360 / 256.0F;
            if (livingEntity instanceof EnderDragon) {
                EnderDragonPart[] enderDragonParts = ((EnderDragon)livingEntity).getSubEntities();

                for (int i = 0; i < enderDragonParts.length; i++) {
                    enderDragonParts[i].setId(i + packet.getId());
                }
            }

            livingEntity.setId(packet.getId());
            livingEntity.setUUID(packet.getUUID());
            livingEntity.absMoveTo(d, e, f, g, h);
            livingEntity.setDeltaMovement(packet.getXd() / 8000.0F, packet.getYd() / 8000.0F, packet.getZd() / 8000.0F);
            this.level.putNonPlayerEntity(packet.getId(), livingEntity);
            if (livingEntity instanceof Bee) {
                boolean bl = ((Bee)livingEntity).isAngry();
                BeeSoundInstance beeSoundInstance;
                if (bl) {
                    beeSoundInstance = new BeeAggressiveSoundInstance((Bee)livingEntity);
                } else {
                    beeSoundInstance = new BeeFlyingSoundInstance((Bee)livingEntity);
                }

                this.minecraft.getSoundManager().queueTickingSound(beeSoundInstance);
            }
        } else {
            LOGGER.warn("Skipping Entity with id {}", packet.getType());
        }
    }

    @Override
    public void handleSetTime(ClientboundSetTimePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.level.setGameTime(packet.getGameTime());
        this.minecraft.level.setDayTime(packet.getDayTime());
    }

    @Override
    public void handleSetSpawn(ClientboundSetDefaultSpawnPositionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.level.setDefaultSpawnPos(packet.getPos(), packet.getAngle());
    }

    @Override
    public void handleSetEntityPassengersPacket(ClientboundSetPassengersPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getVehicle());
        if (entity == null) {
            LOGGER.warn("Received passengers for unknown entity");
        } else {
            boolean bl = entity.hasIndirectPassenger(this.minecraft.player);
            entity.ejectPassengers();

            for (int i : packet.getPassengers()) {
                Entity entity2 = this.level.getEntity(i);
                if (entity2 != null) {
                    entity2.startRiding(entity, true);
                    if (entity2 == this.minecraft.player && !bl) {
                        this.minecraft
                            .gui
                            .setOverlayMessage(new TranslatableComponent("mount.onboard", this.minecraft.options.keyShift.getTranslatedKeyMessage()), false);
                    }
                }
            }
        }
    }

    @Override
    public void handleEntityLinkPacket(ClientboundSetEntityLinkPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getSourceId());
        if (entity instanceof Mob) {
            ((Mob)entity).setDelayedLeashHolderId(packet.getDestId());
        }
    }

    private static ItemStack findTotem(Player player) {
        for (InteractionHand interactionHand : InteractionHand.values()) {
            ItemStack itemStack = player.getItemInHand(interactionHand);
            if (itemStack.getItem() == Items.TOTEM_OF_UNDYING) {
                return itemStack;
            }
        }

        return new ItemStack(Items.TOTEM_OF_UNDYING);
    }

    /**
     * Invokes the entities' handleUpdateHealth method which is implemented in LivingBase (hurt/death), MinecartMobSpawner (spawn delay), FireworkRocket & MinecartTNT (explosion), IronGolem (throwing,...), Witch (spawn particles), Zombie (villager transformation), Animal (breeding mode particles), Horse (breeding/smoke particles), Sheep (...), Tameable (...), Villager (particles for breeding mode, angry and happy), Wolf (...)
     */
    @Override
    public void handleEntityEvent(ClientboundEntityEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = packet.getEntity(this.level);
        if (entity != null) {
            if (packet.getEventId() == 21) {
                this.minecraft.getSoundManager().play(new GuardianAttackSoundInstance((Guardian)entity));
            } else if (packet.getEventId() == 35) {
                int i = 40;
                this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);
                this.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TOTEM_USE, entity.getSoundSource(), 1.0F, 1.0F, false);
                if (entity == this.minecraft.player) {
                    this.minecraft.gameRenderer.displayItemActivation(findTotem(this.minecraft.player));
                }
            } else {
                entity.handleEntityEvent(packet.getEventId());
            }
        }
    }

    @Override
    public void handleSetHealth(ClientboundSetHealthPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.player.hurtTo(packet.getHealth());
        this.minecraft.player.getFoodData().setFoodLevel(packet.getFood());
        this.minecraft.player.getFoodData().setSaturation(packet.getSaturation());
    }

    @Override
    public void handleSetExperience(ClientboundSetExperiencePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.player.setExperienceValues(packet.getExperienceProgress(), packet.getTotalExperience(), packet.getExperienceLevel());
    }

    @Override
    public void handleRespawn(ClientboundRespawnPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        ResourceKey<Level> resourceKey = packet.getDimension();
        DimensionType dimensionType = packet.getDimensionType();
        LocalPlayer localPlayer = this.minecraft.player;
        int i = localPlayer.getId();
        this.started = false;
        if (resourceKey != localPlayer.level.dimension()) {
            Scoreboard scoreboard = this.level.getScoreboard();
            boolean bl = packet.isDebug();
            boolean bl2 = packet.isFlat();
            ClientLevel.ClientLevelData clientLevelData = new ClientLevel.ClientLevelData(this.levelData.getDifficulty(), this.levelData.isHardcore(), bl2);
            this.levelData = clientLevelData;
            this.level = new ClientLevel(
                this,
                clientLevelData,
                resourceKey,
                dimensionType,
                this.serverChunkRadius,
                this.minecraft::getProfiler,
                this.minecraft.levelRenderer,
                bl,
                packet.getSeed()
            );
            this.level.setScoreboard(scoreboard);
            this.minecraft.setLevel(this.level);
            this.minecraft.setScreen(new ReceivingLevelScreen());
        }

        this.level.removeAllPendingEntityRemovals();
        String string = localPlayer.getServerBrand();
        this.minecraft.cameraEntity = null;
        LocalPlayer localPlayer2 = this.minecraft
            .gameMode
            .createPlayer(this.level, localPlayer.getStats(), localPlayer.getRecipeBook(), localPlayer.isShiftKeyDown(), localPlayer.isSprinting());
        localPlayer2.setId(i);
        this.minecraft.player = localPlayer2;
        if (resourceKey != localPlayer.level.dimension()) {
            this.minecraft.getMusicManager().stopPlaying();
        }

        this.minecraft.cameraEntity = localPlayer2;
        localPlayer2.getEntityData().assignValues(localPlayer.getEntityData().getAll());
        if (packet.shouldKeepAllPlayerData()) {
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
            this.minecraft.setScreen(null);
        }

        this.minecraft.gameMode.setLocalMode(packet.getPlayerGameType());
        this.minecraft.gameMode.setPreviousLocalMode(packet.getPreviousPlayerGameType());
    }

    /**
     * Initiates a new explosion (sound, particles, drop spawn) for the affected blocks indicated by the packet.
     */
    @Override
    public void handleExplosion(ClientboundExplodePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Explosion explosion = new Explosion(this.minecraft.level, null, packet.getX(), packet.getY(), packet.getZ(), packet.getPower(), packet.getToBlow());
        explosion.finalizeExplosion(true);
        this.minecraft
            .player
            .setDeltaMovement(this.minecraft.player.getDeltaMovement().add(packet.getKnockbackX(), packet.getKnockbackY(), packet.getKnockbackZ()));
    }

    @Override
    public void handleHorseScreenOpen(ClientboundHorseScreenOpenPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getEntityId());
        if (entity instanceof AbstractHorse) {
            LocalPlayer localPlayer = this.minecraft.player;
            AbstractHorse abstractHorse = (AbstractHorse)entity;
            SimpleContainer simpleContainer = new SimpleContainer(packet.getSize());
            HorseInventoryMenu horseInventoryMenu = new HorseInventoryMenu(packet.getContainerId(), localPlayer.inventory, simpleContainer, abstractHorse);
            localPlayer.containerMenu = horseInventoryMenu;
            this.minecraft.setScreen(new HorseInventoryScreen(horseInventoryMenu, localPlayer.inventory, abstractHorse));
        }
    }

    @Override
    public void handleOpenScreen(ClientboundOpenScreenPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        MenuScreens.create(packet.getType(), this.minecraft, packet.getContainerId(), packet.getTitle());
    }

    /**
     * Handles pickin up an ItemStack or dropping one in your inventory or an open (non-creative) container
     */
    @Override
    public void handleContainerSetSlot(ClientboundContainerSetSlotPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Player player = this.minecraft.player;
        ItemStack itemStack = packet.getItem();
        int i = packet.getSlot();
        this.minecraft.getTutorial().onGetItem(itemStack);
        if (packet.getContainerId() == -1) {
            if (!(this.minecraft.screen instanceof CreativeModeInventoryScreen)) {
                player.inventory.setCarried(itemStack);
            }
        } else if (packet.getContainerId() == -2) {
            player.inventory.setItem(i, itemStack);
        } else {
            boolean bl = false;
            if (this.minecraft.screen instanceof CreativeModeInventoryScreen) {
                CreativeModeInventoryScreen creativeModeInventoryScreen = (CreativeModeInventoryScreen)this.minecraft.screen;
                bl = creativeModeInventoryScreen.getSelectedTab() != CreativeModeTab.TAB_INVENTORY.getId();
            }

            if (packet.getContainerId() == 0 && packet.getSlot() >= 36 && i < 45) {
                if (!itemStack.isEmpty()) {
                    ItemStack itemStack2 = player.inventoryMenu.getSlot(i).getItem();
                    if (itemStack2.isEmpty() || itemStack2.getCount() < itemStack.getCount()) {
                        itemStack.setPopTime(5);
                    }
                }

                player.inventoryMenu.setItem(i, itemStack);
            } else if (packet.getContainerId() == player.containerMenu.containerId && (packet.getContainerId() != 0 || !bl)) {
                player.containerMenu.setItem(i, itemStack);
            }
        }
    }

    @Override
    public void handleContainerAck(ClientboundContainerAckPacket clientboundContainerAckPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundContainerAckPacket, this, this.minecraft);
        AbstractContainerMenu abstractContainerMenu = null;
        Player player = this.minecraft.player;
        if (clientboundContainerAckPacket.getContainerId() == 0) {
            abstractContainerMenu = player.inventoryMenu;
        } else if (clientboundContainerAckPacket.getContainerId() == player.containerMenu.containerId) {
            abstractContainerMenu = player.containerMenu;
        }

        if (abstractContainerMenu != null && !clientboundContainerAckPacket.isAccepted()) {
            this.send(new ServerboundContainerAckPacket(clientboundContainerAckPacket.getContainerId(), clientboundContainerAckPacket.getUid(), true));
        }
    }

    /**
     * Handles the placement of a specified ItemStack in a specified container/inventory slot
     */
    @Override
    public void handleContainerContent(ClientboundContainerSetContentPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Player player = this.minecraft.player;
        if (packet.getContainerId() == 0) {
            player.inventoryMenu.setAll(packet.getItems());
        } else if (packet.getContainerId() == player.containerMenu.containerId) {
            player.containerMenu.setAll(packet.getItems());
        }
    }

    /**
     * Creates a sign in the specified location if it didn't exist and opens the GUI to edit its text
     */
    @Override
    public void handleOpenSignEditor(ClientboundOpenSignEditorPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        BlockEntity blockEntity = this.level.getBlockEntity(packet.getPos());
        if (!(blockEntity instanceof SignBlockEntity)) {
            blockEntity = new SignBlockEntity();
            blockEntity.setLevelAndPosition(this.level, packet.getPos());
        }

        this.minecraft.player.openTextEdit((SignBlockEntity)blockEntity);
    }

    /**
     * Updates the NBTTagCompound metadata of instances of the following entitytypes: Mob spawners, command blocks, beacons, skulls, flowerpot
     */
    @Override
    public void handleBlockEntityData(ClientboundBlockEntityDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        BlockPos blockPos = packet.getPos();
        BlockEntity blockEntity = this.minecraft.level.getBlockEntity(blockPos);
        int i = packet.getType();
        boolean bl = i == 2 && blockEntity instanceof CommandBlockEntity;
        if (i == 1 && blockEntity instanceof SpawnerBlockEntity
            || bl
            || i == 3 && blockEntity instanceof BeaconBlockEntity
            || i == 4 && blockEntity instanceof SkullBlockEntity
            || i == 6 && blockEntity instanceof BannerBlockEntity
            || i == 7 && blockEntity instanceof StructureBlockEntity
            || i == 8 && blockEntity instanceof TheEndGatewayBlockEntity
            || i == 9 && blockEntity instanceof SignBlockEntity
            || i == 11 && blockEntity instanceof BedBlockEntity
            || i == 5 && blockEntity instanceof ConduitBlockEntity
            || i == 12 && blockEntity instanceof JigsawBlockEntity
            || i == 13 && blockEntity instanceof CampfireBlockEntity
            || i == 14 && blockEntity instanceof BeehiveBlockEntity) {
            blockEntity.load(this.minecraft.level.getBlockState(blockPos), packet.getTag());
        }

        if (bl && this.minecraft.screen instanceof CommandBlockEditScreen) {
            ((CommandBlockEditScreen)this.minecraft.screen).updateGui();
        }
    }

    /**
     * Sets the progressbar of the opened window to the specified value
     */
    @Override
    public void handleContainerSetData(ClientboundContainerSetDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Player player = this.minecraft.player;
        if (player.containerMenu != null && player.containerMenu.containerId == packet.getContainerId()) {
            player.containerMenu.setData(packet.getId(), packet.getValue());
        }
    }

    @Override
    public void handleSetEquipment(ClientboundSetEquipmentPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getEntity());
        if (entity != null) {
            packet.getSlots().forEach(pair -> entity.setItemSlot(pair.getFirst(), pair.getSecond()));
        }
    }

    /**
     * Resets the ItemStack held in hand and closes the window that is opened
     */
    @Override
    public void handleContainerClose(ClientboundContainerClosePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.player.clientSideCloseContainer();
    }

    /**
     * Triggers Block.onBlockEventReceived, which is implemented in BlockPistonBase for extension/retraction, BlockNote for setting the instrument (including audiovisual feedback) and in BlockContainer to set the number of players accessing a (Ender)Chest
     */
    @Override
    public void handleBlockEvent(ClientboundBlockEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.level.blockEvent(packet.getPos(), packet.getBlock(), packet.getB0(), packet.getB1());
    }

    /**
     * Updates all registered IWorldAccess instances with destroyBlockInWorldPartially
     */
    @Override
    public void handleBlockDestruction(ClientboundBlockDestructionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.level.destroyBlockProgress(packet.getId(), packet.getPos(), packet.getProgress());
    }

    @Override
    public void handleGameEvent(ClientboundGameEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Player player = this.minecraft.player;
        ClientboundGameEventPacket.Type type = packet.getEvent();
        float f = packet.getParam();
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
                this.minecraft.player.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
                this.minecraft.setScreen(new ReceivingLevelScreen());
            } else if (i == 1) {
                this.minecraft
                    .setScreen(
                        new WinScreen(
                            true,
                            () -> this.minecraft
                                .player
                                .connection
                                .send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN))
                        )
                    );
            }
        } else if (type == ClientboundGameEventPacket.DEMO_EVENT) {
            Options options = this.minecraft.options;
            if (f == 0.0F) {
                this.minecraft.setScreen(new DemoIntroScreen());
            } else if (f == 101.0F) {
                this.minecraft
                    .gui
                    .getChat()
                    .addMessage(
                        new TranslatableComponent(
                            "demo.help.movement",
                            options.keyUp.getTranslatedKeyMessage(),
                            options.keyLeft.getTranslatedKeyMessage(),
                            options.keyDown.getTranslatedKeyMessage(),
                            options.keyRight.getTranslatedKeyMessage()
                        )
                    );
            } else if (f == 102.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableComponent("demo.help.jump", options.keyJump.getTranslatedKeyMessage()));
            } else if (f == 103.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableComponent("demo.help.inventory", options.keyInventory.getTranslatedKeyMessage()));
            } else if (f == 104.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableComponent("demo.day.6", options.keyScreenshot.getTranslatedKeyMessage()));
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

    /**
     * Updates the worlds MapStorage with the specified MapData for the specified map-identifier and invokes a MapItemRenderer for it
     */
    @Override
    public void handleMapItemData(ClientboundMapItemDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        MapRenderer mapRenderer = this.minecraft.gameRenderer.getMapRenderer();
        String string = MapItem.makeKey(packet.getMapId());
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

        packet.applyToMap(mapItemSavedData);
        mapRenderer.update(mapItemSavedData);
    }

    @Override
    public void handleLevelEvent(ClientboundLevelEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        if (packet.isGlobalEvent()) {
            this.minecraft.level.globalLevelEvent(packet.getType(), packet.getPos(), packet.getData());
        } else {
            this.minecraft.level.levelEvent(packet.getType(), packet.getPos(), packet.getData());
        }
    }

    @Override
    public void handleUpdateAdvancementsPacket(ClientboundUpdateAdvancementsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.advancements.update(packet);
    }

    @Override
    public void handleSelectAdvancementsTab(ClientboundSelectAdvancementsTabPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        ResourceLocation resourceLocation = packet.getTab();
        if (resourceLocation == null) {
            this.advancements.setSelectedTab(null, false);
        } else {
            Advancement advancement = this.advancements.getAdvancements().get(resourceLocation);
            this.advancements.setSelectedTab(advancement, false);
        }
    }

    @Override
    public void handleCommands(ClientboundCommandsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.commands = new CommandDispatcher<>(packet.getRoot());
    }

    @Override
    public void handleStopSoundEvent(ClientboundStopSoundPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.getSoundManager().stop(packet.getName(), packet.getSource());
    }

    /**
     * This method is only called for manual tab-completion (the {@link net.minecraft.command.arguments.SuggestionProviders#ASK_SERVER minecraft:ask_server} suggestion provider).
     */
    @Override
    public void handleCommandSuggestions(ClientboundCommandSuggestionsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.suggestionsProvider.completeCustomSuggestions(packet.getId(), packet.getSuggestions());
    }

    @Override
    public void handleUpdateRecipes(ClientboundUpdateRecipesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.recipeManager.replaceRecipes(packet.getRecipes());
        MutableSearchTree<RecipeCollection> mutableSearchTree = this.minecraft.getSearchTree(SearchRegistry.RECIPE_COLLECTIONS);
        mutableSearchTree.clear();
        ClientRecipeBook clientRecipeBook = this.minecraft.player.getRecipeBook();
        clientRecipeBook.setupCollections(this.recipeManager.getRecipes());
        clientRecipeBook.getCollections().forEach(mutableSearchTree::add);
        mutableSearchTree.refresh();
    }

    @Override
    public void handleLookAt(ClientboundPlayerLookAtPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Vec3 vec3 = packet.getPosition(this.level);
        if (vec3 != null) {
            this.minecraft.player.lookAt(packet.getFromAnchor(), vec3);
        }
    }

    @Override
    public void handleTagQueryPacket(ClientboundTagQueryPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        if (!this.debugQueryHandler.handleResponse(packet.getTransactionId(), packet.getTag())) {
            LOGGER.debug("Got unhandled response to tag query {}", packet.getTransactionId());
        }
    }

    /**
     * Updates the players statistics or achievements
     */
    @Override
    public void handleAwardStats(ClientboundAwardStatsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);

        for (Entry<Stat<?>, Integer> entry : packet.getStats().entrySet()) {
            Stat<?> stat = entry.getKey();
            int i = entry.getValue();
            this.minecraft.player.getStats().setValue(this.minecraft.player, stat, i);
        }

        if (this.minecraft.screen instanceof StatsUpdateListener) {
            ((StatsUpdateListener)this.minecraft.screen).onStatsUpdated();
        }
    }

    @Override
    public void handleAddOrRemoveRecipes(ClientboundRecipePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        ClientRecipeBook clientRecipeBook = this.minecraft.player.getRecipeBook();
        clientRecipeBook.setBookSettings(packet.getBookSettings());
        ClientboundRecipePacket.State state = packet.getState();
        switch (state) {
            case REMOVE:
                for (ResourceLocation resourceLocation : packet.getRecipes()) {
                    this.recipeManager.byKey(resourceLocation).ifPresent(clientRecipeBook::remove);
                }
                break;
            case INIT:
                for (ResourceLocation resourceLocation2 : packet.getRecipes()) {
                    this.recipeManager.byKey(resourceLocation2).ifPresent(clientRecipeBook::add);
                }

                for (ResourceLocation resourceLocation3 : packet.getHighlights()) {
                    this.recipeManager.byKey(resourceLocation3).ifPresent(clientRecipeBook::addHighlight);
                }
                break;
            case ADD:
                for (ResourceLocation resourceLocation4 : packet.getRecipes()) {
                    this.recipeManager.byKey(resourceLocation4).ifPresent(recipe -> {
                        clientRecipeBook.add((Recipe<?>)recipe);
                        clientRecipeBook.addHighlight((Recipe<?>)recipe);
                        RecipeToast.addOrUpdate(this.minecraft.getToasts(), (Recipe<?>)recipe);
                    });
                }
        }

        clientRecipeBook.getCollections().forEach(recipeCollection -> recipeCollection.updateKnownRecipes(clientRecipeBook));
        if (this.minecraft.screen instanceof RecipeUpdateListener) {
            ((RecipeUpdateListener)this.minecraft.screen).recipesUpdated();
        }
    }

    @Override
    public void handleUpdateMobEffect(ClientboundUpdateMobEffectPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getEntityId());
        if (entity instanceof LivingEntity) {
            MobEffect mobEffect = MobEffect.byId(packet.getEffectId());
            if (mobEffect != null) {
                MobEffectInstance mobEffectInstance = new MobEffectInstance(
                    mobEffect,
                    packet.getEffectDurationTicks(),
                    packet.getEffectAmplifier(),
                    packet.isEffectAmbient(),
                    packet.isEffectVisible(),
                    packet.effectShowsIcon()
                );
                mobEffectInstance.setNoCounter(packet.isSuperLongDuration());
                ((LivingEntity)entity).forceAddEffect(mobEffectInstance);
            }
        }
    }

    @Override
    public void handleUpdateTags(ClientboundUpdateTagsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        TagContainer tagContainer = packet.getTags();
        Multimap<ResourceLocation, ResourceLocation> multimap = StaticTags.getAllMissingTags(tagContainer);
        if (!multimap.isEmpty()) {
            LOGGER.warn("Incomplete server tags, disconnecting. Missing: {}", multimap);
            this.connection.disconnect(new TranslatableComponent("multiplayer.disconnect.missing_tags"));
        } else {
            this.tags = tagContainer;
            if (!this.connection.isMemoryConnection()) {
                tagContainer.bindToGlobal();
            }

            this.minecraft.getSearchTree(SearchRegistry.CREATIVE_TAGS).refresh();
        }
    }

    @Override
    public void handlePlayerCombat(ClientboundPlayerCombatPacket clientboundPlayerCombatPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPlayerCombatPacket, this, this.minecraft);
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

    @Override
    public void handleChangeDifficulty(ClientboundChangeDifficultyPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.levelData.setDifficulty(packet.getDifficulty());
        this.levelData.setDifficultyLocked(packet.isLocked());
    }

    @Override
    public void handleSetCamera(ClientboundSetCameraPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = packet.getEntity(this.level);
        if (entity != null) {
            this.minecraft.setCameraEntity(entity);
        }
    }

    @Override
    public void handleSetBorder(ClientboundSetBorderPacket clientboundSetBorderPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetBorderPacket, this, this.minecraft);
        clientboundSetBorderPacket.applyChanges(this.level.getWorldBorder());
    }

    @Override
    public void handleSetTitles(ClientboundSetTitlesPacket clientboundSetTitlesPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundSetTitlesPacket, this, this.minecraft);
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
                this.minecraft.gui.setTitles(null, null, -1, -1, -1);
                this.minecraft.gui.resetTitleTimes();
                return;
        }

        this.minecraft
            .gui
            .setTitles(
                component,
                component2,
                clientboundSetTitlesPacket.getFadeInTime(),
                clientboundSetTitlesPacket.getStayTime(),
                clientboundSetTitlesPacket.getFadeOutTime()
            );
    }

    @Override
    public void handleTabListCustomisation(ClientboundTabListPacket packet) {
        this.minecraft.gui.getTabList().setHeader(packet.getHeader().getString().isEmpty() ? null : packet.getHeader());
        this.minecraft.gui.getTabList().setFooter(packet.getFooter().getString().isEmpty() ? null : packet.getFooter());
    }

    @Override
    public void handleRemoveMobEffect(ClientboundRemoveMobEffectPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = packet.getEntity(this.level);
        if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).removeEffectNoUpdate(packet.getEffect());
        }
    }

    @Override
    public void handlePlayerInfo(ClientboundPlayerInfoPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);

        for (ClientboundPlayerInfoPacket.PlayerUpdate playerUpdate : packet.getEntries()) {
            if (packet.getAction() == ClientboundPlayerInfoPacket.Action.REMOVE_PLAYER) {
                this.minecraft.getPlayerSocialManager().removePlayer(playerUpdate.getProfile().getId());
                this.playerInfoMap.remove(playerUpdate.getProfile().getId());
            } else {
                PlayerInfo playerInfo = this.playerInfoMap.get(playerUpdate.getProfile().getId());
                if (packet.getAction() == ClientboundPlayerInfoPacket.Action.ADD_PLAYER) {
                    playerInfo = new PlayerInfo(playerUpdate);
                    this.playerInfoMap.put(playerInfo.getProfile().getId(), playerInfo);
                    this.minecraft.getPlayerSocialManager().addPlayer(playerInfo);
                }

                if (playerInfo != null) {
                    switch (packet.getAction()) {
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

    @Override
    public void handleKeepAlive(ClientboundKeepAlivePacket packet) {
        this.send(new ServerboundKeepAlivePacket(packet.getId()));
    }

    @Override
    public void handlePlayerAbilities(ClientboundPlayerAbilitiesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Player player = this.minecraft.player;
        player.abilities.flying = packet.isFlying();
        player.abilities.instabuild = packet.canInstabuild();
        player.abilities.invulnerable = packet.isInvulnerable();
        player.abilities.mayfly = packet.canFly();
        player.abilities.setFlyingSpeed(packet.getFlyingSpeed());
        player.abilities.setWalkingSpeed(packet.getWalkingSpeed());
    }

    @Override
    public void handleSoundEvent(ClientboundSoundPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft
            .level
            .playSound(
                this.minecraft.player,
                packet.getX(),
                packet.getY(),
                packet.getZ(),
                packet.getSound(),
                packet.getSource(),
                packet.getVolume(),
                packet.getPitch()
            );
    }

    @Override
    public void handleSoundEntityEvent(ClientboundSoundEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getId());
        if (entity != null) {
            this.minecraft.level.playSound(this.minecraft.player, entity, packet.getSound(), packet.getSource(), packet.getVolume(), packet.getPitch());
        }
    }

    @Override
    public void handleCustomSoundEvent(ClientboundCustomSoundPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft
            .getSoundManager()
            .play(
                new SimpleSoundInstance(
                    packet.getName(),
                    packet.getSource(),
                    packet.getVolume(),
                    packet.getPitch(),
                    false,
                    0,
                    SoundInstance.Attenuation.LINEAR,
                    packet.getX(),
                    packet.getY(),
                    packet.getZ(),
                    false
                )
            );
    }

    @Override
    public void handleResourcePack(ClientboundResourcePackPacket packet) {
        String string = packet.getUrl();
        String string2 = packet.getHash();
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
                    this.minecraft.execute(() -> this.minecraft.setScreen(new ConfirmScreen(bl -> {
                        this.minecraft = Minecraft.getInstance();
                        ServerData serverDatax = this.minecraft.getCurrentServer();
                        if (bl) {
                            if (serverDatax != null) {
                                serverDatax.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
                            }

                            this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                            this.downloadCallback(this.minecraft.getClientPackSource().downloadAndSelectResourcePack(string, string2));
                        } else {
                            if (serverDatax != null) {
                                serverDatax.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
                            }

                            this.send(ServerboundResourcePackPacket.Action.DECLINED);
                        }

                        ServerList.saveSingleServer(serverDatax);
                        this.minecraft.setScreen(null);
                    }, new TranslatableComponent("multiplayer.texturePrompt.line1"), new TranslatableComponent("multiplayer.texturePrompt.line2"))));
                }
            }
        }
    }

    private boolean validateResourcePackUrl(String url) {
        try {
            URI uRI = new URI(url);
            String string = uRI.getScheme();
            boolean bl = "level".equals(string);
            if (!"http".equals(string) && !"https".equals(string) && !bl) {
                throw new URISyntaxException(url, "Wrong protocol");
            } else if (!bl || !url.contains("..") && url.endsWith("/resources.zip")) {
                return true;
            } else {
                throw new URISyntaxException(url, "Invalid levelstorage resourcepack path");
            }
        } catch (URISyntaxException uRISyntaxException) {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
            return false;
        }
    }

    private void downloadCallback(CompletableFuture<?> future) {
        future.thenRun(() -> this.send(ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED)).exceptionally(throwable -> {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
            return null;
        });
    }

    private void send(ServerboundResourcePackPacket.Action action) {
        this.connection.send(new ServerboundResourcePackPacket(action));
    }

    @Override
    public void handleBossUpdate(ClientboundBossEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.gui.getBossOverlay().update(packet);
    }

    @Override
    public void handleItemCooldown(ClientboundCooldownPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        if (packet.getDuration() == 0) {
            this.minecraft.player.getCooldowns().removeCooldown(packet.getItem());
        } else {
            this.minecraft.player.getCooldowns().addCooldown(packet.getItem(), packet.getDuration());
        }
    }

    @Override
    public void handleMoveVehicle(ClientboundMoveVehiclePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.minecraft.player.getRootVehicle();
        if (entity != this.minecraft.player && entity.isControlledByLocalInstance()) {
            entity.absMoveTo(packet.getX(), packet.getY(), packet.getZ(), packet.getYRot(), packet.getXRot());
            this.connection.send(new ServerboundMoveVehiclePacket(entity));
        }
    }

    @Override
    public void handleOpenBook(ClientboundOpenBookPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        ItemStack itemStack = this.minecraft.player.getItemInHand(packet.getHand());
        if (itemStack.getItem() == Items.WRITTEN_BOOK) {
            this.minecraft.setScreen(new BookViewScreen(new BookViewScreen.WrittenBookAccess(itemStack)));
        }
    }

    /**
     * Handles packets that have room for a channel specification. Vanilla implemented channels are "MC|TrList" to acquire a MerchantRecipeList trades for a villager merchant, "MC|Brand" which sets the server brand? on the player instance and finally "MC|RPack" which the server uses to communicate the identifier of the default server resourcepack for the client to load.
     */
    @Override
    public void handleCustomPayload(ClientboundCustomPayloadPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        ResourceLocation resourceLocation = packet.getIdentifier();
        FriendlyByteBuf friendlyByteBuf = null;

        try {
            friendlyByteBuf = packet.getData();
            if (ClientboundCustomPayloadPacket.BRAND.equals(resourceLocation)) {
                this.minecraft.player.setServerBrand(friendlyByteBuf.readUtf(32767));
            } else if (ClientboundCustomPayloadPacket.DEBUG_PATHFINDING_PACKET.equals(resourceLocation)) {
                int i = friendlyByteBuf.readInt();
                float f = friendlyByteBuf.readFloat();
                Path path = Path.createFromStream(friendlyByteBuf);
                this.minecraft.debugRenderer.pathfindingRenderer.addPath(i, path, f);
            } else if (ClientboundCustomPayloadPacket.DEBUG_NEIGHBORSUPDATE_PACKET.equals(resourceLocation)) {
                long l = friendlyByteBuf.readVarLong();
                BlockPos blockPos = friendlyByteBuf.readBlockPos();
                ((NeighborsUpdateRenderer)this.minecraft.debugRenderer.neighborsUpdateRenderer).addUpdate(l, blockPos);
            } else if (ClientboundCustomPayloadPacket.DEBUG_CAVES_PACKET.equals(resourceLocation)) {
                BlockPos blockPos2 = friendlyByteBuf.readBlockPos();
                int j = friendlyByteBuf.readInt();
                List<BlockPos> list = Lists.newArrayList();
                List<Float> list2 = Lists.newArrayList();

                for (int k = 0; k < j; k++) {
                    list.add(friendlyByteBuf.readBlockPos());
                    list2.add(friendlyByteBuf.readFloat());
                }

                this.minecraft.debugRenderer.caveRenderer.addTunnel(blockPos2, list, list2);
            } else if (ClientboundCustomPayloadPacket.DEBUG_STRUCTURES_PACKET.equals(resourceLocation)) {
                DimensionType dimensionType = this.registryAccess.dimensionTypes().get(friendlyByteBuf.readResourceLocation());
                BoundingBox boundingBox = new BoundingBox(
                    friendlyByteBuf.readInt(),
                    friendlyByteBuf.readInt(),
                    friendlyByteBuf.readInt(),
                    friendlyByteBuf.readInt(),
                    friendlyByteBuf.readInt(),
                    friendlyByteBuf.readInt()
                );
                int m = friendlyByteBuf.readInt();
                List<BoundingBox> list3 = Lists.newArrayList();
                List<Boolean> list4 = Lists.newArrayList();

                for (int n = 0; n < m; n++) {
                    list3.add(
                        new BoundingBox(
                            friendlyByteBuf.readInt(),
                            friendlyByteBuf.readInt(),
                            friendlyByteBuf.readInt(),
                            friendlyByteBuf.readInt(),
                            friendlyByteBuf.readInt(),
                            friendlyByteBuf.readInt()
                        )
                    );
                    list4.add(friendlyByteBuf.readBoolean());
                }

                this.minecraft.debugRenderer.structureRenderer.addBoundingBox(boundingBox, list3, list4, dimensionType);
            } else if (ClientboundCustomPayloadPacket.DEBUG_WORLDGENATTEMPT_PACKET.equals(resourceLocation)) {
                ((WorldGenAttemptRenderer)this.minecraft.debugRenderer.worldGenAttemptRenderer)
                    .addPos(
                        friendlyByteBuf.readBlockPos(),
                        friendlyByteBuf.readFloat(),
                        friendlyByteBuf.readFloat(),
                        friendlyByteBuf.readFloat(),
                        friendlyByteBuf.readFloat(),
                        friendlyByteBuf.readFloat()
                    );
            } else if (ClientboundCustomPayloadPacket.DEBUG_VILLAGE_SECTIONS.equals(resourceLocation)) {
                int o = friendlyByteBuf.readInt();

                for (int p = 0; p < o; p++) {
                    this.minecraft.debugRenderer.villageSectionsDebugRenderer.setVillageSection(friendlyByteBuf.readSectionPos());
                }

                int q = friendlyByteBuf.readInt();

                for (int r = 0; r < q; r++) {
                    this.minecraft.debugRenderer.villageSectionsDebugRenderer.setNotVillageSection(friendlyByteBuf.readSectionPos());
                }
            } else if (ClientboundCustomPayloadPacket.DEBUG_POI_ADDED_PACKET.equals(resourceLocation)) {
                BlockPos blockPos3 = friendlyByteBuf.readBlockPos();
                String string = friendlyByteBuf.readUtf();
                int s = friendlyByteBuf.readInt();
                BrainDebugRenderer.PoiInfo poiInfo = new BrainDebugRenderer.PoiInfo(blockPos3, string, s);
                this.minecraft.debugRenderer.brainDebugRenderer.addPoi(poiInfo);
            } else if (ClientboundCustomPayloadPacket.DEBUG_POI_REMOVED_PACKET.equals(resourceLocation)) {
                BlockPos blockPos4 = friendlyByteBuf.readBlockPos();
                this.minecraft.debugRenderer.brainDebugRenderer.removePoi(blockPos4);
            } else if (ClientboundCustomPayloadPacket.DEBUG_POI_TICKET_COUNT_PACKET.equals(resourceLocation)) {
                BlockPos blockPos5 = friendlyByteBuf.readBlockPos();
                int t = friendlyByteBuf.readInt();
                this.minecraft.debugRenderer.brainDebugRenderer.setFreeTicketCount(blockPos5, t);
            } else if (ClientboundCustomPayloadPacket.DEBUG_GOAL_SELECTOR.equals(resourceLocation)) {
                BlockPos blockPos6 = friendlyByteBuf.readBlockPos();
                int u = friendlyByteBuf.readInt();
                int v = friendlyByteBuf.readInt();
                List<GoalSelectorDebugRenderer.DebugGoal> list5 = Lists.newArrayList();

                for (int w = 0; w < v; w++) {
                    int x = friendlyByteBuf.readInt();
                    boolean bl = friendlyByteBuf.readBoolean();
                    String string2 = friendlyByteBuf.readUtf(255);
                    list5.add(new GoalSelectorDebugRenderer.DebugGoal(blockPos6, x, string2, bl));
                }

                this.minecraft.debugRenderer.goalSelectorRenderer.addGoalSelector(u, list5);
            } else if (ClientboundCustomPayloadPacket.DEBUG_RAIDS.equals(resourceLocation)) {
                int y = friendlyByteBuf.readInt();
                Collection<BlockPos> collection = Lists.newArrayList();

                for (int z = 0; z < y; z++) {
                    collection.add(friendlyByteBuf.readBlockPos());
                }

                this.minecraft.debugRenderer.raidDebugRenderer.setRaidCenters(collection);
            } else if (ClientboundCustomPayloadPacket.DEBUG_BRAIN.equals(resourceLocation)) {
                double d = friendlyByteBuf.readDouble();
                double e = friendlyByteBuf.readDouble();
                double g = friendlyByteBuf.readDouble();
                Position position = new PositionImpl(d, e, g);
                UUID uUID = friendlyByteBuf.readUUID();
                int ab = friendlyByteBuf.readInt();
                String string3 = friendlyByteBuf.readUtf();
                String string4 = friendlyByteBuf.readUtf();
                int bb = friendlyByteBuf.readInt();
                float h = friendlyByteBuf.readFloat();
                float cb = friendlyByteBuf.readFloat();
                String string5 = friendlyByteBuf.readUtf();
                boolean bl2 = friendlyByteBuf.readBoolean();
                Path path2;
                if (bl2) {
                    path2 = Path.createFromStream(friendlyByteBuf);
                } else {
                    path2 = null;
                }

                boolean bl3 = friendlyByteBuf.readBoolean();
                BrainDebugRenderer.BrainDump brainDump = new BrainDebugRenderer.BrainDump(uUID, ab, string3, string4, bb, h, cb, position, string5, path2, bl3);
                int db = friendlyByteBuf.readInt();

                for (int eb = 0; eb < db; eb++) {
                    String string6 = friendlyByteBuf.readUtf();
                    brainDump.activities.add(string6);
                }

                int fb = friendlyByteBuf.readInt();

                for (int gb = 0; gb < fb; gb++) {
                    String string7 = friendlyByteBuf.readUtf();
                    brainDump.behaviors.add(string7);
                }

                int hb = friendlyByteBuf.readInt();

                for (int ib = 0; ib < hb; ib++) {
                    String string8 = friendlyByteBuf.readUtf();
                    brainDump.memories.add(string8);
                }

                int jb = friendlyByteBuf.readInt();

                for (int kb = 0; kb < jb; kb++) {
                    BlockPos blockPos7 = friendlyByteBuf.readBlockPos();
                    brainDump.pois.add(blockPos7);
                }

                int lb = friendlyByteBuf.readInt();

                for (int mb = 0; mb < lb; mb++) {
                    BlockPos blockPos8 = friendlyByteBuf.readBlockPos();
                    brainDump.potentialPois.add(blockPos8);
                }

                int nb = friendlyByteBuf.readInt();

                for (int ob = 0; ob < nb; ob++) {
                    String string9 = friendlyByteBuf.readUtf();
                    brainDump.gossips.add(string9);
                }

                this.minecraft.debugRenderer.brainDebugRenderer.addOrUpdateBrainDump(brainDump);
            } else if (ClientboundCustomPayloadPacket.DEBUG_BEE.equals(resourceLocation)) {
                double pb = friendlyByteBuf.readDouble();
                double qb = friendlyByteBuf.readDouble();
                double rb = friendlyByteBuf.readDouble();
                Position position2 = new PositionImpl(pb, qb, rb);
                UUID uUID2 = friendlyByteBuf.readUUID();
                int sb = friendlyByteBuf.readInt();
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

                for (int vb = 0; vb < ub; vb++) {
                    String string10 = friendlyByteBuf.readUtf();
                    beeInfo.goals.add(string10);
                }

                int wb = friendlyByteBuf.readInt();

                for (int xb = 0; xb < wb; xb++) {
                    BlockPos blockPos11 = friendlyByteBuf.readBlockPos();
                    beeInfo.blacklistedHives.add(blockPos11);
                }

                this.minecraft.debugRenderer.beeDebugRenderer.addOrUpdateBeeInfo(beeInfo);
            } else if (ClientboundCustomPayloadPacket.DEBUG_HIVE.equals(resourceLocation)) {
                BlockPos blockPos12 = friendlyByteBuf.readBlockPos();
                String string11 = friendlyByteBuf.readUtf();
                int yb = friendlyByteBuf.readInt();
                int zb = friendlyByteBuf.readInt();
                boolean bl7 = friendlyByteBuf.readBoolean();
                BeeDebugRenderer.HiveInfo hiveInfo = new BeeDebugRenderer.HiveInfo(blockPos12, string11, yb, zb, bl7, this.level.getGameTime());
                this.minecraft.debugRenderer.beeDebugRenderer.addOrUpdateHiveInfo(hiveInfo);
            } else if (ClientboundCustomPayloadPacket.DEBUG_GAME_TEST_CLEAR.equals(resourceLocation)) {
                this.minecraft.debugRenderer.gameTestDebugRenderer.clear();
            } else if (ClientboundCustomPayloadPacket.DEBUG_GAME_TEST_ADD_MARKER.equals(resourceLocation)) {
                BlockPos blockPos13 = friendlyByteBuf.readBlockPos();
                int ac = friendlyByteBuf.readInt();
                String string12 = friendlyByteBuf.readUtf();
                int bc = friendlyByteBuf.readInt();
                this.minecraft.debugRenderer.gameTestDebugRenderer.addMarker(blockPos13, ac, string12, bc);
            } else {
                LOGGER.warn("Unknown custom packed identifier: {}", resourceLocation);
            }
        } finally {
            if (friendlyByteBuf != null) {
                friendlyByteBuf.release();
            }
        }
    }

    /**
     * May create a scoreboard objective, remove an objective from the scoreboard or update an objectives' displayname
     */
    @Override
    public void handleAddObjective(ClientboundSetObjectivePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        String string = packet.getObjectiveName();
        if (packet.getMethod() == 0) {
            scoreboard.addObjective(string, ObjectiveCriteria.DUMMY, packet.getDisplayName(), packet.getRenderType());
        } else if (scoreboard.hasObjective(string)) {
            Objective objective = scoreboard.getObjective(string);
            if (packet.getMethod() == 1) {
                scoreboard.removeObjective(objective);
            } else if (packet.getMethod() == 2) {
                objective.setRenderType(packet.getRenderType());
                objective.setDisplayName(packet.getDisplayName());
            }
        }
    }

    /**
     * Either updates the score with a specified value or removes the score for an objective
     */
    @Override
    public void handleSetScore(ClientboundSetScorePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        String string = packet.getObjectiveName();
        switch (packet.getMethod()) {
            case CHANGE:
                Objective objective = scoreboard.getOrCreateObjective(string);
                Score score = scoreboard.getOrCreatePlayerScore(packet.getOwner(), objective);
                score.setScore(packet.getScore());
                break;
            case REMOVE:
                scoreboard.resetPlayerScore(packet.getOwner(), scoreboard.getObjective(string));
        }
    }

    /**
     * Removes or sets the ScoreObjective to be displayed at a particular scoreboard position (list, sidebar, below name)
     */
    @Override
    public void handleSetDisplayObjective(ClientboundSetDisplayObjectivePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        String string = packet.getObjectiveName();
        Objective objective = string == null ? null : scoreboard.getOrCreateObjective(string);
        scoreboard.setDisplayObjective(packet.getSlot(), objective);
    }

    /**
     * Updates a team managed by the scoreboard: Create/Remove the team registration, Register/Remove the player-team-memberships, Set team displayname/prefix/suffix and/or whether friendly fire is enabled
     */
    @Override
    public void handleSetPlayerTeamPacket(ClientboundSetPlayerTeamPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Scoreboard scoreboard = this.level.getScoreboard();
        PlayerTeam playerTeam;
        if (packet.getMethod() == 0) {
            playerTeam = scoreboard.addPlayerTeam(packet.getName());
        } else {
            playerTeam = scoreboard.getPlayerTeam(packet.getName());
        }

        if (packet.getMethod() == 0 || packet.getMethod() == 2) {
            playerTeam.setDisplayName(packet.getDisplayName());
            playerTeam.setColor(packet.getColor());
            playerTeam.unpackOptions(packet.getOptions());
            Team.Visibility visibility = Team.Visibility.byName(packet.getNametagVisibility());
            if (visibility != null) {
                playerTeam.setNameTagVisibility(visibility);
            }

            Team.CollisionRule collisionRule = Team.CollisionRule.byName(packet.getCollisionRule());
            if (collisionRule != null) {
                playerTeam.setCollisionRule(collisionRule);
            }

            playerTeam.setPlayerPrefix(packet.getPlayerPrefix());
            playerTeam.setPlayerSuffix(packet.getPlayerSuffix());
        }

        if (packet.getMethod() == 0 || packet.getMethod() == 3) {
            for (String string : packet.getPlayers()) {
                scoreboard.addPlayerToTeam(string, playerTeam);
            }
        }

        if (packet.getMethod() == 4) {
            for (String string2 : packet.getPlayers()) {
                scoreboard.removePlayerFromTeam(string2, playerTeam);
            }
        }

        if (packet.getMethod() == 1) {
            scoreboard.removePlayerTeam(playerTeam);
        }
    }

    /**
     * Spawns a specified number of particles at the specified location with a randomized displacement according to specified bounds
     */
    @Override
    public void handleParticleEvent(ClientboundLevelParticlesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        if (packet.getCount() == 0) {
            double d = packet.getMaxSpeed() * packet.getXDist();
            double e = packet.getMaxSpeed() * packet.getYDist();
            double f = packet.getMaxSpeed() * packet.getZDist();

            try {
                this.level.addParticle(packet.getParticle(), packet.isOverrideLimiter(), packet.getX(), packet.getY(), packet.getZ(), d, e, f);
            } catch (Throwable throwable) {
                LOGGER.warn("Could not spawn particle effect {}", packet.getParticle());
            }
        } else {
            for (int i = 0; i < packet.getCount(); i++) {
                double g = this.random.nextGaussian() * packet.getXDist();
                double h = this.random.nextGaussian() * packet.getYDist();
                double j = this.random.nextGaussian() * packet.getZDist();
                double k = this.random.nextGaussian() * packet.getMaxSpeed();
                double l = this.random.nextGaussian() * packet.getMaxSpeed();
                double m = this.random.nextGaussian() * packet.getMaxSpeed();

                try {
                    this.level.addParticle(packet.getParticle(), packet.isOverrideLimiter(), packet.getX() + g, packet.getY() + h, packet.getZ() + j, k, l, m);
                } catch (Throwable throwable2) {
                    LOGGER.warn("Could not spawn particle effect {}", packet.getParticle());
                    return;
                }
            }
        }
    }

    /**
     * Updates en entity's attributes and their respective modifiers, which are used for speed bonusses (player sprinting, animals fleeing, baby speed), weapon/tool attackDamage, hostiles followRange randomization, zombie maxHealth and knockback resistance as well as reinforcement spawning chance.
     */
    @Override
    public void handleUpdateAttributes(ClientboundUpdateAttributesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        Entity entity = this.level.getEntity(packet.getEntityId());
        if (entity != null) {
            if (!(entity instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + entity + ")");
            }

            AttributeMap attributeMap = ((LivingEntity)entity).getAttributes();

            for (ClientboundUpdateAttributesPacket.AttributeSnapshot attributeSnapshot : packet.getValues()) {
                AttributeInstance attributeInstance = attributeMap.getInstance(attributeSnapshot.getAttribute());
                if (attributeInstance == null) {
                    LOGGER.warn("Entity {} does not have attribute {}", entity, Registry.ATTRIBUTE.getKey(attributeSnapshot.getAttribute()));
                } else {
                    attributeInstance.setBaseValue(attributeSnapshot.getBase());
                    attributeInstance.removeModifiers();

                    for (AttributeModifier attributeModifier : attributeSnapshot.getModifiers()) {
                        attributeInstance.addTransientModifier(attributeModifier);
                    }
                }
            }
        }
    }

    @Override
    public void handlePlaceRecipe(ClientboundPlaceGhostRecipePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        AbstractContainerMenu abstractContainerMenu = this.minecraft.player.containerMenu;
        if (abstractContainerMenu.containerId == packet.getContainerId() && abstractContainerMenu.isSynched(this.minecraft.player)) {
            this.recipeManager.byKey(packet.getRecipe()).ifPresent(recipe -> {
                if (this.minecraft.screen instanceof RecipeUpdateListener) {
                    RecipeBookComponent recipeBookComponent = ((RecipeUpdateListener)this.minecraft.screen).getRecipeBookComponent();
                    recipeBookComponent.setupGhostRecipe((Recipe<?>)recipe, abstractContainerMenu.slots);
                }
            });
        }
    }

    @Override
    public void handleLightUpdatePacked(ClientboundLightUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        int i = packet.getX();
        int j = packet.getZ();
        LevelLightEngine levelLightEngine = this.level.getChunkSource().getLightEngine();
        int k = packet.getSkyYMask();
        int l = packet.getEmptySkyYMask();
        Iterator<byte[]> iterator = packet.getSkyUpdates().iterator();
        this.readSectionList(i, j, levelLightEngine, LightLayer.SKY, k, l, iterator, packet.getTrustEdges());
        int m = packet.getBlockYMask();
        int n = packet.getEmptyBlockYMask();
        Iterator<byte[]> iterator2 = packet.getBlockUpdates().iterator();
        this.readSectionList(i, j, levelLightEngine, LightLayer.BLOCK, m, n, iterator2, packet.getTrustEdges());
    }

    @Override
    public void handleMerchantOffers(ClientboundMerchantOffersPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        AbstractContainerMenu abstractContainerMenu = this.minecraft.player.containerMenu;
        if (packet.getContainerId() == abstractContainerMenu.containerId && abstractContainerMenu instanceof MerchantMenu) {
            ((MerchantMenu)abstractContainerMenu).setOffers(new MerchantOffers(packet.getOffers().createTag()));
            ((MerchantMenu)abstractContainerMenu).setXp(packet.getVillagerXp());
            ((MerchantMenu)abstractContainerMenu).setMerchantLevel(packet.getVillagerLevel());
            ((MerchantMenu)abstractContainerMenu).setShowProgressBar(packet.showProgress());
            ((MerchantMenu)abstractContainerMenu).setCanRestock(packet.canRestock());
        }
    }

    @Override
    public void handleSetChunkCacheRadius(ClientboundSetChunkCacheRadiusPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.serverChunkRadius = packet.getRadius();
        this.level.getChunkSource().updateViewRadius(packet.getRadius());
    }

    @Override
    public void handleSetChunkCacheCenter(ClientboundSetChunkCacheCenterPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.level.getChunkSource().updateViewCenter(packet.getX(), packet.getZ());
    }

    @Override
    public void handleBlockBreakAck(ClientboundBlockBreakAckPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.minecraft.gameMode.handleBlockBreakAck(this.level, packet.getPos(), packet.getState(), packet.action(), packet.allGood());
    }

    private void readSectionList(int i, int j, LevelLightEngine levelLightEngine, LightLayer lightLayer, int k, int l, Iterator<byte[]> iterator, boolean bl) {
        for (int m = 0; m < 18; m++) {
            int n = -1 + m;
            boolean bl2 = (k & 1 << m) != 0;
            boolean bl3 = (l & 1 << m) != 0;
            if (bl2 || bl3) {
                levelLightEngine.queueSectionData(
                    lightLayer, SectionPos.of(i, n, j), bl2 ? new DataLayer((byte[])iterator.next().clone()) : new DataLayer(), bl
                );
                this.level.setSectionDirtyWithNeighbors(i, n, j);
            }
        }
    }

    /**
     * Returns this the NetworkManager instance registered with this NetworkHandlerPlayClient
     */
    @Override
    public Connection getConnection() {
        return this.connection;
    }

    public Collection<PlayerInfo> getOnlinePlayers() {
        return this.playerInfoMap.values();
    }

    public Collection<UUID> getOnlinePlayerIds() {
        return this.playerInfoMap.keySet();
    }

    @Nullable
    public PlayerInfo getPlayerInfo(UUID uniqueId) {
        return this.playerInfoMap.get(uniqueId);
    }

    /**
     * Gets the client's description information about another player on the server.
     */
    @Nullable
    public PlayerInfo getPlayerInfo(String name) {
        for (PlayerInfo playerInfo : this.playerInfoMap.values()) {
            if (playerInfo.getProfile().getName().equals(name)) {
                return playerInfo;
            }
        }

        return null;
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

    public TagContainer getTags() {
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

