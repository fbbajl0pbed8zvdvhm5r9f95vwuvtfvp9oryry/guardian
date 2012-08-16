package net.minecraft.entity.player;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.NetworkSyncedItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.class_645;
import net.minecraft.network.class_651;
import net.minecraft.network.class_716;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.s2c.class_665;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseHandledScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.DestroyEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemCollectS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.StatisticsS2CPacket;
import net.minecraft.network.packet.s2c.play.class_687;
import net.minecraft.screen.BrewingScreenHandler;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.EnchantingScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.Generic3x3ScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;
import net.minecraft.screen.VillagerScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerPacketListener;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stat;
import net.minecraft.util.CanSleepEnum;
import net.minecraft.util.Language;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.village.TraderInventory;
import net.minecraft.village.TraderOfferList;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class ServerPlayerEntity extends PlayerEntity implements ScreenHandlerListener {
    private Language language = new Language("en_US");
    public ServerPacketListener field_2823;
    public MinecraftServer server;
    public ServerPlayerInteractionManager interactionManager;
    public double serverPosX;
    public double serverPosZ;
    public final List loadedChunks = new LinkedList();
    public final List removedEntities = new LinkedList();
    private int field_2827 = -99999999;
    private int lastHungerLevel = -99999999;
    private boolean wasHungry = true;
    private int lastXp = -99999999;
    private int spawnProtectionTicks = 60;
    private int viewDistance = 0;
    private int chatFilterLevel = 0;
    private boolean chatColors = true;
    private ItemStack[] field_2835 = new ItemStack[]{null, null, null, null, null};
    private int screenHandlerSyncId = 0;
    public boolean skipPacketSlotUpdates;
    public int ping;
    public boolean killedEnderdragon = false;

    public ServerPlayerEntity(MinecraftServer var1, World var2, String var3, ServerPlayerInteractionManager var4) {
        super(var2);
        var4.player = this;
        this.interactionManager = var4;
        this.viewDistance = var1.getPlayerManager().getViewDistance();
        BlockPos var5 = var2.getWorldSpawnPos();
        int var6 = var5.x;
        int var7 = var5.z;
        int var8 = var5.y;
        if (!var2.dimension.hasNoSkylight && var2.getLevelProperties().getGamemode() != GameMode.ADVENTURE) {
            var6 += this.random.nextInt(20) - 10;
            var8 = var2.method_3708(var6, var7);
            var7 += this.random.nextInt(20) - 10;
        }

        this.refreshPositionAndAngles(var6 + 0.5, var8, var7 + 0.5, 0.0F, 0.0F);
        this.server = var1;
        this.stepHeight = 0.0F;
        this.username = var3;
        this.heightOffset = 0.0F;
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        if (var1.contains("playerGameType")) {
            this.interactionManager.setGameMode(GameMode.setGameModeWithId(var1.getInt("playerGameType")));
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
    public ItemStack[] getArmorStacks() {
        return this.field_2835;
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
        this.openScreenHandler.sendContentUpdates();

        for (int var1 = 0; var1 < 5; var1++) {
            ItemStack var2 = this.method_2155(var1);
            if (var2 != this.field_2835[var1]) {
                this.getServerWorld().getEntityTracker().sendToOtherTrackingEntities(this, new EntityEquipmentUpdateS2CPacket(this.id, var1, var2));
                this.field_2835[var1] = var2;
            }
        }

        if (!this.loadedChunks.isEmpty()) {
            ArrayList var6 = new ArrayList();
            Iterator var8 = this.loadedChunks.iterator();
            ArrayList var3 = new ArrayList();

            while (var8.hasNext() && var6.size() < 5) {
                ChunkPos var4 = (ChunkPos)var8.next();
                var8.remove();
                if (var4 != null && this.world.isPosLoaded(var4.x << 4, 0, var4.z << 4)) {
                    var6.add(this.world.getChunk(var4.x, var4.z));
                    var3.addAll(((ServerWorld)this.world).method_2134(var4.x * 16, 0, var4.z * 16, var4.x * 16 + 16, 256, var4.z * 16 + 16));
                }
            }

            if (!var6.isEmpty()) {
                this.field_2823.sendPacket(new class_687(var6));

                for (BlockEntity var5 : var3) {
                    this.updateBlockEntity(var5);
                }
            }
        }

        if (!this.removedEntities.isEmpty()) {
            int var7 = Math.min(this.removedEntities.size(), 127);
            int[] var9 = new int[var7];
            Iterator var10 = this.removedEntities.iterator();
            int var12 = 0;

            while (var10.hasNext() && var12 < var7) {
                var9[var12++] = (Integer)var10.next();
                var10.remove();
            }

            this.field_2823.sendPacket(new DestroyEntityS2CPacket(var9));
        }
    }

    public void tickPlayer() {
        super.tick();

        for (int var1 = 0; var1 < this.inventory.getInvSize(); var1++) {
            ItemStack var2 = this.inventory.getInvStack(var1);
            if (var2 != null && Item.ITEMS[var2.id].isNetworkSynced() && this.field_2823.method_2202() <= 2) {
                Packet var3 = ((NetworkSyncedItem)Item.ITEMS[var2.id]).createSyncPacket(var2, this.world, this);
                if (var3 != null) {
                    this.field_2823.sendPacket(var3);
                }
            }
        }

        if (this.field_3996) {
            if (this.server.isNetherAllowed()) {
                if (this.openScreenHandler != this.playerScreenHandler) {
                    this.closeHandledScreen();
                }

                if (this.vehicle != null) {
                    this.startRiding(this.vehicle);
                } else {
                    this.field_3997 += 0.0125F;
                    if (this.field_3997 >= 1.0F) {
                        this.field_3997 = 1.0F;
                        this.field_3995 = 10;
                        byte var4 = 0;
                        if (this.dimension == -1) {
                            var4 = 0;
                        } else {
                            var4 = -1;
                        }

                        this.server.getPlayerManager().teleportToDimension(this, var4);
                        this.lastXp = -1;
                        this.field_2827 = -1;
                        this.lastHungerLevel = -1;
                        this.incrementStat(AchievementsAndCriterions.PORTAL);
                    }
                }

                this.field_3996 = false;
            }
        } else {
            if (this.field_3997 > 0.0F) {
                this.field_3997 -= 0.05F;
            }

            if (this.field_3997 < 0.0F) {
                this.field_3997 = 0.0F;
            }
        }

        if (this.field_3995 > 0) {
            this.field_3995--;
        }

        if (this.method_2600() != this.field_2827
            || this.lastHungerLevel != this.hungerManager.getFoodLevel()
            || this.hungerManager.getSaturationLevel() == 0.0F != this.wasHungry) {
            this.field_2823
                .sendPacket(new HealthUpdateS2CPacket(this.method_2600(), this.hungerManager.getFoodLevel(), this.hungerManager.getSaturationLevel()));
            this.field_2827 = this.method_2600();
            this.lastHungerLevel = this.hungerManager.getFoodLevel();
            this.wasHungry = this.hungerManager.getSaturationLevel() == 0.0F;
        }

        if (this.totalExperience != this.lastXp) {
            this.lastXp = this.totalExperience;
            this.field_2823.sendPacket(new class_716(this.experienceProgress, this.totalExperience, this.experienceLevel));
        }
    }

    public ItemStack method_2155(int var1) {
        return var1 == 0 ? this.inventory.getMainHandStack() : this.inventory.armor[var1 - 1];
    }

    @Override
    public void dropInventory(DamageSource var1) {
        this.server.getPlayerManager().sendToAll(new ChatMessageS2CPacket(var1.method_2420(this)));
        this.inventory.dropAll();
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.spawnProtectionTicks > 0) {
            return false;
        }

        if (!this.server.isPvpEnabled() && var1 instanceof EntityDamageSource) {
            Entity var3 = var1.getAttacker();
            if (var3 instanceof PlayerEntity) {
                return false;
            }

            if (var3 instanceof AbstractArrowEntity) {
                AbstractArrowEntity var4 = (AbstractArrowEntity)var3;
                if (var4.owner instanceof PlayerEntity) {
                    return false;
                }
            }
        }

        return super.damage(var1, var2);
    }

    @Override
    protected boolean method_3206() {
        return this.server.isPvpEnabled();
    }

    @Override
    public void method_3197(int var1) {
        if (this.dimension == 1 && var1 == 1) {
            this.incrementStat(AchievementsAndCriterions.THE_END_2);
            this.world.removeEntity(this);
            this.killedEnderdragon = true;
            this.field_2823.sendPacket(new GameStateChangeS2CPacket(4, 0));
        } else {
            this.incrementStat(AchievementsAndCriterions.THE_END);
            BlockPos var2 = this.server.getWorld(var1).getWorldSpawn();
            if (var2 != null) {
                this.field_2823.requestTeleport(var2.x, var2.y, var2.z, 0.0F, 0.0F);
            }

            this.server.getPlayerManager().teleportToDimension(this, 1);
            this.lastXp = -1;
            this.field_2827 = -1;
            this.lastHungerLevel = -1;
        }
    }

    private void updateBlockEntity(BlockEntity var1) {
        if (var1 != null) {
            Packet var2 = var1.getPacket();
            if (var2 != null) {
                this.field_2823.sendPacket(var2);
            }
        }
    }

    @Override
    public void method_3162(Entity var1, int var2) {
        if (!var1.removed) {
            EntityTracker var3 = this.getServerWorld().getEntityTracker();
            if (var1 instanceof ItemEntity) {
                var3.sendToOtherTrackingEntities(var1, new ItemCollectS2CPacket(var1.id, this.id));
            }

            if (var1 instanceof AbstractArrowEntity) {
                var3.sendToOtherTrackingEntities(var1, new ItemCollectS2CPacket(var1.id, this.id));
            }

            if (var1 instanceof ExperienceOrbEntity) {
                var3.sendToOtherTrackingEntities(var1, new ItemCollectS2CPacket(var1.id, this.id));
            }
        }

        super.method_3162(var1, var2);
        this.openScreenHandler.sendContentUpdates();
    }

    @Override
    public void method_3207() {
        if (!this.field_3979) {
            this.field_3981 = -1;
            this.field_3979 = true;
            this.getServerWorld().getEntityTracker().sendToOtherTrackingEntities(this, new class_645(this, 1));
        }
    }

    @Override
    public CanSleepEnum method_3152(int var1, int var2, int var3) {
        CanSleepEnum var4 = super.method_3152(var1, var2, var3);
        if (var4 == CanSleepEnum.OK) {
            class_665 var5 = new class_665(this, 0, var1, var2, var3);
            this.getServerWorld().getEntityTracker().sendToOtherTrackingEntities(this, var5);
            this.field_2823.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
            this.field_2823.sendPacket(var5);
        }

        return var4;
    }

    @Override
    public void awaken(boolean var1, boolean var2, boolean var3) {
        if (this.method_2641()) {
            this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new class_645(this, 3));
        }

        super.awaken(var1, var2, var3);
        if (this.field_2823 != null) {
            this.field_2823.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    public void startRiding(Entity var1) {
        super.startRiding(var1);
        this.field_2823.sendPacket(new EntityAttachS2CPacket(this, this.vehicle));
        this.field_2823.requestTeleport(this.x, this.y, this.z, this.yaw, this.pitch);
    }

    @Override
    protected void method_2489(double var1, boolean var3) {
    }

    public void handleFall(double var1, boolean var3) {
        super.method_2489(var1, var3);
    }

    private void incrementSyncId() {
        this.screenHandlerSyncId = this.screenHandlerSyncId % 100 + 1;
    }

    @Override
    public void method_3173(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.field_2823.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 1, "Crafting", 9));
        this.openScreenHandler = new CraftingScreenHandler(this.inventory, this.world, var1, var2, var3);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3198(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.field_2823.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 4, "Enchanting", 9));
        this.openScreenHandler = new EnchantingScreenHandler(this.inventory, this.world, var1, var2, var3);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void openInventory(Inventory var1) {
        if (this.openScreenHandler != this.playerScreenHandler) {
            this.closeHandledScreen();
        }

        this.incrementSyncId();
        this.field_2823.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 0, var1.getInvName(), var1.getInvSize()));
        this.openScreenHandler = new ChestScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3156(FurnaceBlockEntity var1) {
        this.incrementSyncId();
        this.field_2823.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 2, var1.getInvName(), var1.getInvSize()));
        this.openScreenHandler = new FurnaceScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3155(DispenserBlockEntity var1) {
        this.incrementSyncId();
        this.field_2823.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 3, var1.getInvName(), var1.getInvSize()));
        this.openScreenHandler = new Generic3x3ScreenHandler(this.inventory, var1);
        this.openScreenHandler.syncId = this.screenHandlerSyncId;
        this.openScreenHandler.addListener(this);
    }

    @Override
    public void method_3154(BrewingStandBlockEntity var1) {
        this.incrementSyncId();
        this.field_2823.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 5, var1.getInvName(), var1.getInvSize()));
        this.openScreenHandler = new BrewingScreenHandler(this.inventory, var1);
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
        this.field_2823.sendPacket(new OpenScreenS2CPacket(this.screenHandlerSyncId, 6, var2.getInvName(), var2.getInvSize()));
        TraderOfferList var3 = var1.getOffers(this);
        if (var3 != null) {
            try {
                ByteArrayOutputStream var4 = new ByteArrayOutputStream();
                DataOutputStream var5 = new DataOutputStream(var4);
                var5.writeInt(this.screenHandlerSyncId);
                var3.method_3560(var5);
                this.field_2823.sendPacket(new CustomPayloadC2SPacket("MC|TrList", var4.toByteArray()));
            } catch (IOException var6) {
                var6.printStackTrace();
            }
        }
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandler var1, int var2, ItemStack var3) {
        if (!(var1.getSlot(var2) instanceof CraftingResultSlot)) {
            if (!this.skipPacketSlotUpdates) {
                this.field_2823.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(var1.syncId, var2, var3));
            }
        }
    }

    public void refreshScreenHandler(ScreenHandler var1) {
        this.updateScreenHandler(var1, var1.getStacks());
    }

    @Override
    public void updateScreenHandler(ScreenHandler var1, List var2) {
        this.field_2823.sendPacket(new InventoryS2CPacket(var1.syncId, var2));
        this.field_2823.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(-1, -1, this.inventory.getCursorStack()));
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandler var1, int var2, int var3) {
        this.field_2823.sendPacket(new ScreenHandlerPropertyUpdateS2CPacket(var1.syncId, var2, var3));
    }

    @Override
    public void closeHandledScreen() {
        this.field_2823.sendPacket(new CloseHandledScreenS2CPacket(this.openScreenHandler.syncId));
        this.closeOpenedScreenHandler();
    }

    public void method_2158() {
        if (!this.skipPacketSlotUpdates) {
            this.field_2823.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(-1, -1, this.inventory.getCursorStack()));
        }
    }

    public void closeOpenedScreenHandler() {
        this.openScreenHandler.close(this);
        this.openScreenHandler = this.playerScreenHandler;
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (!var1.localOnly) {
                while (var2 > 100) {
                    this.field_2823.sendPacket(new StatisticsS2CPacket(var1.id, 100));
                    var2 -= 100;
                }

                this.field_2823.sendPacket(new StatisticsS2CPacket(var1.id, var2));
            }
        }
    }

    public void method_2160() {
        if (this.vehicle != null) {
            this.startRiding(this.vehicle);
        }

        if (this.rider != null) {
            this.rider.startRiding(this);
        }

        if (this.inBed) {
            this.awaken(true, false, false);
        }
    }

    public void markHealthDirty() {
        this.field_2827 = -99999999;
    }

    @Override
    public void method_3199(String var1) {
        Language var2 = Language.getInstance();
        String var3 = var2.translate(var1);
        this.field_2823.sendPacket(new ChatMessageS2CPacket(var3));
    }

    @Override
    protected void useItem() {
        this.field_2823.sendPacket(new EntityStatusS2CPacket(this.id, (byte)9));
        super.useItem();
    }

    @Override
    public void setUseItem(ItemStack var1, int var2) {
        super.setUseItem(var1, var2);
        if (var1 != null && var1.getItem() != null && var1.getItem().getUseAction(var1) == UseAction.EAT) {
            this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new class_645(this, 5));
        }
    }

    @Override
    protected void method_2582(StatusEffectInstance var1) {
        super.method_2582(var1);
        this.field_2823.sendPacket(new EntityStatusEffectS2CPacket(this.id, var1));
    }

    @Override
    protected void method_2628(StatusEffectInstance var1) {
        super.method_2628(var1);
        this.field_2823.sendPacket(new EntityStatusEffectS2CPacket(this.id, var1));
    }

    @Override
    protected void method_2649(StatusEffectInstance var1) {
        super.method_2649(var1);
        this.field_2823.sendPacket(new RemoveEntityStatusEffectS2CPacket(this.id, var1));
    }

    @Override
    public void setPosition(double var1, double var3, double var5) {
        this.field_2823.requestTeleport(var1, var3, var5, this.yaw, this.pitch);
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new class_645(var1, 6));
    }

    @Override
    public void addEnchantedHitParticles(Entity var1) {
        this.getServerWorld().getEntityTracker().sendToAllTrackingEntities(this, new class_645(var1, 7));
    }

    @Override
    public void sendAbilitiesUpdate() {
        if (this.field_2823 != null) {
            this.field_2823.sendPacket(new PlayerAbilitiesS2CPacket(this.abilities));
        }
    }

    public ServerWorld getServerWorld() {
        return (ServerWorld)this.world;
    }

    @Override
    public void method_3170(GameMode var1) {
        this.interactionManager.setGameMode(var1);
        this.field_2823.sendPacket(new GameStateChangeS2CPacket(3, var1.getGameModeId()));
    }

    @Override
    public void method_3331(String var1) {
        this.field_2823.sendPacket(new ChatMessageS2CPacket(var1));
    }

    @Override
    public boolean method_3333(String var1) {
        if ("seed".equals(var1) && !this.server.isDedicated()) {
            return true;
        } else {
            return !"tell".equals(var1) && !"help".equals(var1) && !"me".equals(var1) ? this.server.getPlayerManager().canCheat(this.username) : true;
        }
    }

    public String getIp() {
        String var1 = this.field_2823.connection.getAddress().toString();
        var1 = var1.substring(var1.indexOf("/") + 1);
        return var1.substring(0, var1.indexOf(":"));
    }

    public void method_2150(class_651 var1) {
        if (this.language.method_634().containsKey(var1.method_1802())) {
            this.language.setCode(var1.method_1802());
        }

        int var2 = 256 >> var1.method_1803();
        if (var2 > 3 && var2 < 15) {
            this.viewDistance = var2;
        }

        this.chatFilterLevel = var1.method_1804();
        this.chatColors = var1.method_1805();
        if (this.server.isSinglePlayer() && this.server.getUserName().equals(this.username)) {
            this.server.method_3016(var1.method_1806());
        }
    }

    @Override
    public Language getLanguage() {
        return this.language;
    }

    public int getChatFilterLevel() {
        return this.chatFilterLevel;
    }

    public void method_2151(String var1, int var2) {
        String var3 = var1 + "\u0000" + var2;
        this.field_2823.sendPacket(new CustomPayloadC2SPacket("MC|TPack", var3.getBytes()));
    }
}

