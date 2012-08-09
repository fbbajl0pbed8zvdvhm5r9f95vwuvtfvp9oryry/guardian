package net.minecraft.server.entity.mob.player;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.mob.effect.StatusEffectInstance;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerEntity__SleepAllowedStatus;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.NetworkSyncedItem;
import net.minecraft.item.UseAction;
import net.minecraft.locale.Language;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.network.packet.ClientSettingsPacket;
import net.minecraft.network.packet.CloseInventoryMenuPacket;
import net.minecraft.network.packet.CustomPayloadPacket;
import net.minecraft.network.packet.EntityAnimationPacket;
import net.minecraft.network.packet.EntityEventPacket;
import net.minecraft.network.packet.EntityPickupPacket;
import net.minecraft.network.packet.EntityRemoveStatusEffectPacket;
import net.minecraft.network.packet.EntityStatusEffectPacket;
import net.minecraft.network.packet.GameEventPacket;
import net.minecraft.network.packet.InventoryMenuContentPacket;
import net.minecraft.network.packet.InventoryMenuDataPacket;
import net.minecraft.network.packet.InventoryMenuSlotContentPacket;
import net.minecraft.network.packet.OpenInventoryMenuPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PlayerAbilitiesPacket;
import net.minecraft.network.packet.PlayerHealthPacket;
import net.minecraft.network.packet.PlayerSleepPacket;
import net.minecraft.network.packet.PlayerXpPacket;
import net.minecraft.network.packet.RemoveEntitiesPacket;
import net.minecraft.network.packet.RideEntityPacket;
import net.minecraft.network.packet.StatPacket;
import net.minecraft.network.packet.WorldChunksPacket;
import net.minecraft.server.EntityMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerPlayerInteractionManager;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

public class ServerPlayerEntity extends PlayerEntity implements InventoryMenuListener {
    private Language lang = new Language("en_US");
    public ServerPlayNetworkHandler networkHandler;
    public MinecraftServer server;
    public ServerPlayerInteractionManager interactionManager;
    public double trackedX;
    public double trackedZ;
    public final List pendingChunks = new LinkedList();
    public final List removedEntities = new LinkedList();
    private int lastHealth = -99999999;
    private int lastHungerLevel = -99999999;
    private boolean wasHungry = true;
    private int lastSentXp = -99999999;
    private int spawnProtectionTicks = 60;
    private int chunkViewDistance = 0;
    private int chatVisibility = 0;
    private boolean chatColors = true;
    private int menuId = 0;
    public boolean useItemCooldown;
    public int ping;
    public boolean leavingTheEnd = false;

    public ServerPlayerEntity(MinecraftServer var1, World var2, String var3, ServerPlayerInteractionManager var4) {
        super(var2);
        var4.player = this;
        this.interactionManager = var4;
        this.chunkViewDistance = var1.getPlayerManager().getChunkViewDistance();
        Vec3i var5 = var2.getSpawnPoint();
        int var6 = var5.x;
        int var7 = var5.z;
        int var8 = var5.y;
        if (!var2.dimension.noSky && var2.getData().getDefaultGamemode() != WorldSettings__GameMode.ADVENTURE) {
            var6 += this.random.nextInt(20) - 10;
            var8 = var2.getSurfaceHeight(var6, var7);
            var7 += this.random.nextInt(20) - 10;
        }

        this.setPositionAndAngles(var6 + 0.5, var8, var7 + 0.5, 0.0F, 0.0F);
        this.server = var1;
        this.stepHeight = 0.0F;
        this.name = var3;
        this.eyeHeight = 0.0F;
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("playerGameType")) {
            this.interactionManager.setGameMode(WorldSettings__GameMode.byId(var1.getInt("playerGameType")));
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("playerGameType", this.interactionManager.getGameMode().getId());
    }

    @Override
    public void addXp(int var1) {
        super.addXp(var1);
        this.lastSentXp = -1;
    }

    public void initMenu() {
        this.menu.addListener(this);
    }

    @Override
    protected void setEyeHeight() {
        this.eyeHeight = 0.0F;
    }

    @Override
    public float getEyeHeight() {
        return 1.62F;
    }

    @Override
    public void tick() {
        this.interactionManager.tick();
        this.spawnProtectionTicks--;
        this.menu.updateListeners();
        if (!this.pendingChunks.isEmpty()) {
            ArrayList var1 = new ArrayList();
            Iterator var2 = this.pendingChunks.iterator();
            ArrayList var3 = new ArrayList();

            while (var2.hasNext() && var1.size() < 5) {
                ChunkPos var4 = (ChunkPos)var2.next();
                var2.remove();
                if (var4 != null && this.world.isChunkLoaded(var4.x << 4, 0, var4.z << 4)) {
                    var1.add(this.world.getChunkAt(var4.x, var4.z));
                    var3.addAll(((ServerWorld)this.world).getBlockEntities(var4.x * 16, 0, var4.z * 16, var4.x * 16 + 16, 256, var4.z * 16 + 16));
                }
            }

            if (!var1.isEmpty()) {
                this.networkHandler.sendPacket(new WorldChunksPacket(var1));

                for (BlockEntity var5 : var3) {
                    this.updateBlockEntity(var5);
                }
            }
        }

        if (!this.removedEntities.isEmpty()) {
            int var6 = Math.min(this.removedEntities.size(), 127);
            int[] var7 = new int[var6];
            Iterator var8 = this.removedEntities.iterator();
            int var10 = 0;

            while (var8.hasNext() && var10 < var6) {
                var7[var10++] = (Integer)var8.next();
                var8.remove();
            }

            this.networkHandler.sendPacket(new RemoveEntitiesPacket(var7));
        }
    }

    public void tickPlayer() {
        super.tick();

        for (int var1 = 0; var1 < this.inventory.getSize(); var1++) {
            ItemStack var2 = this.inventory.getItem(var1);
            if (var2 != null && Item.BY_ID[var2.id].isNetworkSynced() && this.networkHandler.getBlockDataSendQueueSize() <= 2) {
                Packet var3 = ((NetworkSyncedItem)Item.BY_ID[var2.id]).getUpdatePacket(var2, this.world, this);
                if (var3 != null) {
                    this.networkHandler.sendPacket(var3);
                }
            }
        }

        if (this.inPortal) {
            if (this.server.isNetherAllowed()) {
                if (this.menu != this.playerMenu) {
                    this.closeMenu();
                }

                if (this.vehicle != null) {
                    this.startRiding(this.vehicle);
                } else {
                    this.portalTime += 0.0125F;
                    if (this.portalTime >= 1.0F) {
                        this.portalTime = 1.0F;
                        this.portalCooldown = 10;
                        byte var4 = 0;
                        if (this.dimension == -1) {
                            var4 = 0;
                        } else {
                            var4 = -1;
                        }

                        this.server.getPlayerManager().changeDimension(this, var4);
                        this.lastSentXp = -1;
                        this.lastHealth = -1;
                        this.lastHungerLevel = -1;
                        this.incrementStat(Achievements.ENTER_THE_NETHER);
                    }
                }

                this.inPortal = false;
            }
        } else {
            if (this.portalTime > 0.0F) {
                this.portalTime -= 0.05F;
            }

            if (this.portalTime < 0.0F) {
                this.portalTime = 0.0F;
            }
        }

        if (this.portalCooldown > 0) {
            this.portalCooldown--;
        }

        if (this.getHealth() != this.lastHealth
            || this.lastHungerLevel != this.hungerManager.getFoodLevel()
            || this.hungerManager.getSaturationLevel() == 0.0F != this.wasHungry) {
            this.networkHandler
                .sendPacket(new PlayerHealthPacket(this.getHealth(), this.hungerManager.getFoodLevel(), this.hungerManager.getSaturationLevel()));
            this.lastHealth = this.getHealth();
            this.lastHungerLevel = this.hungerManager.getFoodLevel();
            this.wasHungry = this.hungerManager.getSaturationLevel() == 0.0F;
        }

        if (this.xp != this.lastSentXp) {
            this.lastSentXp = this.xp;
            this.networkHandler.sendPacket(new PlayerXpPacket(this.xpProgress, this.xp, this.xpLevel));
        }
    }

    @Override
    public ItemStack getEquipment(int var1) {
        return var1 == 0 ? this.inventory.getSelectedItem() : this.inventory.armor[var1 - 1];
    }

    @Override
    public ItemStack getDisplayItemInHand() {
        return this.inventory.getSelectedItem();
    }

    @Override
    public void setEquipment(int var1, ItemStack var2) {
        this.inventory.armor[var1] = var2;
    }

    @Override
    public ItemStack[] getEquipment() {
        return this.inventory.armor;
    }

    @Override
    public void die(DamageSource var1) {
        this.server.getPlayerManager().sendPacket(new ChatMessagePacket(var1.getDeathMessage(this)));
        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        if (this.spawnProtectionTicks > 0) {
            return false;
        }

        if (!this.server.isPvpEnabled() && var1 instanceof EntityDamageSource) {
            Entity var3 = var1.getAttacker();
            if (var3 instanceof PlayerEntity) {
                return false;
            }

            if (var3 instanceof ArrowEntity) {
                ArrowEntity var4 = (ArrowEntity)var3;
                if (var4.shooter instanceof PlayerEntity) {
                    return false;
                }
            }
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    protected boolean pvpEnabled() {
        return this.server.isPvpEnabled();
    }

    @Override
    public void changeDimension(int var1) {
        if (this.dimension == 1 && var1 == 1) {
            this.incrementStat(Achievements.LEAVE_THE_END);
            this.world.removeEntity(this);
            this.leavingTheEnd = true;
            this.networkHandler.sendPacket(new GameEventPacket(4, 0));
        } else {
            this.incrementStat(Achievements.ENTER_THE_END);
            Vec3i var2 = this.server.getWorld(var1).getForcedSpawnPoint();
            if (var2 != null) {
                this.networkHandler.teleport(var2.x, var2.y, var2.z, 0.0F, 0.0F);
            }

            this.server.getPlayerManager().changeDimension(this, 1);
            this.lastSentXp = -1;
            this.lastHealth = -1;
            this.lastHungerLevel = -1;
        }
    }

    private void updateBlockEntity(BlockEntity var1) {
        if (var1 != null) {
            Packet var2 = var1.createUpdatePacket();
            if (var2 != null) {
                this.networkHandler.sendPacket(var2);
            }
        }
    }

    @Override
    public void pickUp(Entity var1, int var2) {
        if (!var1.removed) {
            EntityMap var3 = this.getServerWorld().getEntityMap();
            if (var1 instanceof ItemEntity) {
                var3.sendPacket(var1, new EntityPickupPacket(var1.networkId, this.networkId));
            }

            if (var1 instanceof ArrowEntity) {
                var3.sendPacket(var1, new EntityPickupPacket(var1.networkId, this.networkId));
            }

            if (var1 instanceof ExperienceOrbEntity) {
                var3.sendPacket(var1, new EntityPickupPacket(var1.networkId, this.networkId));
            }
        }

        super.pickUp(var1, var2);
        this.menu.updateListeners();
    }

    @Override
    public PlayerEntity__SleepAllowedStatus trySleep(int var1, int var2, int var3) {
        PlayerEntity__SleepAllowedStatus var4 = super.trySleep(var1, var2, var3);
        if (var4 == PlayerEntity__SleepAllowedStatus.OK) {
            PlayerSleepPacket var5 = new PlayerSleepPacket(this, 0, var1, var2, var3);
            this.getServerWorld().getEntityMap().sendPacket(this, var5);
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
            this.networkHandler.sendPacket(var5);
        }

        return var4;
    }

    @Override
    public void wakeUp(boolean var1, boolean var2, boolean var3) {
        if (this.isSleeping()) {
            this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationPacket(this, 3));
        }

        super.wakeUp(var1, var2, var3);
        if (this.networkHandler != null) {
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    public void startRiding(Entity var1) {
        super.startRiding(var1);
        this.networkHandler.sendPacket(new RideEntityPacket(this, this.vehicle));
        this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3) {
    }

    public void handleFall(double var1, boolean var3) {
        super.checkFallDamage(var1, var3);
    }

    private void incrementSyncId() {
        this.menuId = this.menuId % 100 + 1;
    }

    @Override
    public void openCraftingTableMenu(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 1, "Crafting", 9));
        this.menu = new CraftingTableMenu(this.inventory, this.world, var1, var2, var3);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openEnchantingTableMenu(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 4, "Enchanting", 9));
        this.menu = new EnchantingTableMenu(this.inventory, this.world, var1, var2, var3);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openChestMenu(Inventory var1) {
        if (this.menu != this.playerMenu) {
            this.closeMenu();
        }

        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 0, var1.getInventoryName(), var1.getSize()));
        this.menu = new ChestMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openFurnaceMenu(FurnaceBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 2, var1.getInventoryName(), var1.getSize()));
        this.menu = new FurnaceMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openDispenserMenu(DispenserBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 3, var1.getInventoryName(), var1.getSize()));
        this.menu = new DispenserMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openBrewingStandMenu(BrewingStandBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 5, var1.getInventoryName(), var1.getSize()));
        this.menu = new BrewingStandMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openBeaconMenu(BeaconBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 7, var1.getInventoryName(), var1.getSize()));
        this.menu = new BeaconMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openTraderMenu(Trader var1) {
        this.incrementSyncId();
        this.menu = new TraderMenu(this.inventory, var1, this.world);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
        TraderInventory var2 = ((TraderMenu)this.menu).getTraderInventory();
        this.networkHandler.sendPacket(new OpenInventoryMenuPacket(this.menuId, 6, var2.getInventoryName(), var2.getSize()));
        TradeOffers var3 = var1.getOffers(this);
        if (var3 != null) {
            try {
                ByteArrayOutputStream var4 = new ByteArrayOutputStream();
                DataOutputStream var5 = new DataOutputStream(var4);
                var5.writeInt(this.menuId);
                var3.serialize(var5);
                this.networkHandler.sendPacket(new CustomPayloadPacket("MC|TrList", var4.toByteArray()));
            } catch (IOException var6) {
                var6.printStackTrace();
            }
        }
    }

    @Override
    public void onSlotChanged(InventoryMenu var1, int var2, ItemStack var3) {
        if (!(var1.getSlot(var2) instanceof CraftingResultSlot)) {
            if (!this.useItemCooldown) {
                this.networkHandler.sendPacket(new InventoryMenuSlotContentPacket(var1.networkId, var2, var3));
            }
        }
    }

    public void setMenu(InventoryMenu var1) {
        this.onMenuChanged(var1, var1.getItems());
    }

    @Override
    public void onMenuChanged(InventoryMenu var1, List var2) {
        this.networkHandler.sendPacket(new InventoryMenuContentPacket(var1.networkId, var2));
        this.networkHandler.sendPacket(new InventoryMenuSlotContentPacket(-1, -1, this.inventory.getCursorItem()));
    }

    @Override
    public void onDataChanged(InventoryMenu var1, int var2, int var3) {
        this.networkHandler.sendPacket(new InventoryMenuDataPacket(var1.networkId, var2, var3));
    }

    @Override
    public void closeMenu() {
        this.networkHandler.sendPacket(new CloseInventoryMenuPacket(this.menu.networkId));
        this.doCloseMenu();
    }

    public void use() {
        if (!this.useItemCooldown) {
            this.networkHandler.sendPacket(new InventoryMenuSlotContentPacket(-1, -1, this.inventory.getCursorItem()));
        }
    }

    public void doCloseMenu() {
        this.menu.close(this);
        this.menu = this.playerMenu;
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (!var1.local) {
                while (var2 > 100) {
                    this.networkHandler.sendPacket(new StatPacket(var1.id, 100));
                    var2 -= 100;
                }

                this.networkHandler.sendPacket(new StatPacket(var1.id, var2));
            }
        }
    }

    public void onDisconnect() {
        if (this.vehicle != null) {
            this.startRiding(this.vehicle);
        }

        if (this.rider != null) {
            this.rider.startRiding(this);
        }

        if (this.sleeping) {
            this.wakeUp(true, false, false);
        }
    }

    public void markHealthDirty() {
        this.lastHealth = -99999999;
    }

    @Override
    public void addMessage(String var1) {
        Language var2 = Language.getInstance();
        String var3 = var2.translate(var1);
        this.networkHandler.sendPacket(new ChatMessagePacket(var3));
    }

    @Override
    protected void finishUsingItem() {
        this.networkHandler.sendPacket(new EntityEventPacket(this.networkId, (byte)9));
        super.finishUsingItem();
    }

    @Override
    public void setItemInUse(ItemStack var1, int var2) {
        super.setItemInUse(var1, var2);
        if (var1 != null && var1.getItem() != null && var1.getItem().getUseAction(var1) == UseAction.EAT) {
            this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationPacket(this, 5));
        }
    }

    @Override
    protected void onStatusEffectApplied(StatusEffectInstance var1) {
        super.onStatusEffectApplied(var1);
        this.networkHandler.sendPacket(new EntityStatusEffectPacket(this.networkId, var1));
    }

    @Override
    protected void onStatusEffectUpgraded(StatusEffectInstance var1) {
        super.onStatusEffectUpgraded(var1);
        this.networkHandler.sendPacket(new EntityStatusEffectPacket(this.networkId, var1));
    }

    @Override
    protected void onStatusEffectRemoved(StatusEffectInstance var1) {
        super.onStatusEffectRemoved(var1);
        this.networkHandler.sendPacket(new EntityRemoveStatusEffectPacket(this.networkId, var1));
    }

    @Override
    public void teleport(double var1, double var3, double var5) {
        this.networkHandler.teleport(var1, var3, var5, this.yaw, this.pitch);
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationPacket(var1, 6));
    }

    @Override
    public void addEnchantedCritParticles(Entity var1) {
        this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationPacket(var1, 7));
    }

    @Override
    public void syncAbilities() {
        if (this.networkHandler != null) {
            this.networkHandler.sendPacket(new PlayerAbilitiesPacket(this.abilities));
        }
    }

    public ServerWorld getServerWorld() {
        return (ServerWorld)this.world;
    }

    @Override
    public void setGameMode(WorldSettings__GameMode var1) {
        this.interactionManager.setGameMode(var1);
        this.networkHandler.sendPacket(new GameEventPacket(3, var1.getId()));
    }

    @Override
    public void sendMessage(String var1) {
        this.networkHandler.sendPacket(new ChatMessagePacket(var1));
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        if ("seed".equals(var2) && !this.server.isDedicated()) {
            return true;
        } else {
            return !"tell".equals(var2) && !"help".equals(var2) && !"me".equals(var2) ? this.server.getPlayerManager().isOp(this.name) : true;
        }
    }

    public String getIp() {
        String var1 = this.networkHandler.connection.getAddress().toString();
        var1 = var1.substring(var1.indexOf("/") + 1);
        return var1.substring(0, var1.indexOf(":"));
    }

    public void updateSettings(ClientSettingsPacket var1) {
        if (this.lang.getLanguageNames().containsKey(var1.getLanguage())) {
            this.lang.loadLanguage(var1.getLanguage());
        }

        int var2 = 256 >> var1.getViewDistance();
        if (var2 > 3 && var2 < 15) {
            this.chunkViewDistance = var2;
        }

        this.chatVisibility = var1.getChatVisibility();
        this.chatColors = var1.getChatColors();
        if (this.server.isSingleplayer() && this.server.getUsername().equals(this.name)) {
            this.server.setDifficulty(var1.getDifficulty());
        }
    }

    @Override
    public Language getLanguage() {
        return this.lang;
    }

    public int getChatVisibility() {
        return this.chatVisibility;
    }

    public void sendResourcePack(String var1, int var2) {
        String var3 = var1 + "\u0000" + var2;
        this.networkHandler.sendPacket(new CustomPayloadPacket("MC|TPack", var3.getBytes()));
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(MathHelper.floor(this.x), MathHelper.floor(this.y + 0.5), MathHelper.floor(this.z));
    }
}

