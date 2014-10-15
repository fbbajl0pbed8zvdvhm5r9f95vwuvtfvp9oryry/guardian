package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stats;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class Block {
    private static final Identifier AIR_KEY = new Identifier("air");
    public static final DefaultedIdRegistry REGISTRY = new DefaultedIdRegistry(AIR_KEY);
    public static final CrudeIncrementalIntIdentityHashMap STATE_REGISTRY = new CrudeIncrementalIntIdentityHashMap();
    private CreativeModeTab creativeModeTab;
    public static final Block__Sounds DEFAULT_SOUNDS = new Block__Sounds("stone", 1.0F, 1.0F);
    public static final Block__Sounds WOOD_SOUNDS = new Block__Sounds("wood", 1.0F, 1.0F);
    public static final Block__Sounds GRAVEL_SOUNDS = new Block__Sounds("gravel", 1.0F, 1.0F);
    public static final Block__Sounds GRASS_SOUNDS = new Block__Sounds("grass", 1.0F, 1.0F);
    public static final Block__Sounds STONE_SOUNDS = new Block__Sounds("stone", 1.0F, 1.0F);
    public static final Block__Sounds METAL_SOUNDS = new Block__Sounds("stone", 1.0F, 1.5F);
    public static final Block__Sounds GLASS_SOUNDS = new Block__96978149("stone", 1.0F, 1.0F);
    public static final Block__Sounds CLOTH_SOUNDS = new Block__Sounds("cloth", 1.0F, 1.0F);
    public static final Block__Sounds SAND_SOUNDS = new Block__Sounds("sand", 1.0F, 1.0F);
    public static final Block__Sounds SNOW_SOUNDS = new Block__Sounds("snow", 1.0F, 1.0F);
    public static final Block__Sounds LADDER_SOUNDS = new Block__48198598("ladder", 1.0F, 1.0F);
    public static final Block__Sounds ANVIL_SOUNDS = new Block__23487049("anvil", 0.3F, 1.0F);
    public static final Block__Sounds SLIME_SOUNDS = new Block__66925778("slime", 1.0F, 1.0F);
    protected boolean opaqueCube;
    protected int opacity;
    protected boolean isTranslucent;
    protected int light;
    protected boolean useNeighborLight;
    protected float miningTime;
    protected float blastResistance;
    protected boolean stats = true;
    protected boolean ticksRandomly;
    protected boolean hasBlockEntity;
    protected double minX;
    protected double minY;
    protected double minZ;
    protected double maxX;
    protected double maxY;
    protected double maxZ;
    public Block__Sounds sounds = DEFAULT_SOUNDS;
    public float gravity = 1.0F;
    protected final Material material;
    protected final MapColor mapColor;
    public float slipperiness = 0.6F;
    protected final StateDefinition stateDefinition;
    private BlockState defaultState;
    private String key;

    public static int getId(Block var0) {
        return REGISTRY.getId(var0);
    }

    public static int serialize(BlockState var0) {
        Block var1 = var0.getBlock();
        return getId(var1) + (var1.getMetadataFromState(var0) << 12);
    }

    public static Block byId(int var0) {
        return (Block)REGISTRY.get(var0);
    }

    public static BlockState deserialize(int var0) {
        int var1 = var0 & 4095;
        int var2 = var0 >> 12 & 15;
        return byId(var1).getStateFromMetadata(var2);
    }

    public static Block byItem(Item var0) {
        return var0 instanceof BlockItem ? ((BlockItem)var0).getBlock() : null;
    }

    public static Block byKey(String var0) {
        Identifier var1 = new Identifier(var0);
        if (REGISTRY.containsKey(var1)) {
            return (Block)REGISTRY.get(var1);
        }

        try {
            return (Block)REGISTRY.get(Integer.parseInt(var0));
        } catch (NumberFormatException var3) {
            return null;
        }
    }

    public boolean isOpaque() {
        return this.opaqueCube;
    }

    public int getOpacity() {
        return this.opacity;
    }

    @Environment(EnvType.CLIENT)
    public boolean isTranslucent() {
        return this.isTranslucent;
    }

    public int getLight() {
        return this.light;
    }

    public boolean usesNeighborLight() {
        return this.useNeighborLight;
    }

    public Material getMaterial() {
        return this.material;
    }

    public MapColor getMapColor(BlockState var1) {
        return this.mapColor;
    }

    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState();
    }

    public int getMetadataFromState(BlockState var1) {
        if (var1 != null && !var1.properties().isEmpty()) {
            throw new IllegalArgumentException("Don't know how to convert " + var1 + " back into data...");
        } else {
            return 0;
        }
    }

    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        return var1;
    }

    public Block(Material var1, MapColor var2) {
        this.material = var1;
        this.mapColor = var2;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.opaqueCube = this.isSolidRender();
        this.opacity = this.isSolidRender() ? 255 : 0;
        this.isTranslucent = !var1.isOpaque();
        this.stateDefinition = this.createStateDefinition();
        this.setDefaultState(this.stateDefinition.any());
    }

    protected Block(Material var1) {
        this(var1, var1.getColor());
    }

    protected Block setSounds(Block__Sounds var1) {
        this.sounds = var1;
        return this;
    }

    protected Block setOpacity(int var1) {
        this.opacity = var1;
        return this;
    }

    protected Block setLight(float var1) {
        this.light = (int)(15.0F * var1);
        return this;
    }

    protected Block setBlastResistance(float var1) {
        this.blastResistance = var1 * 3.0F;
        return this;
    }

    public boolean blocksAmbientLight() {
        return this.material.blocksMovement() && this.isCube();
    }

    public boolean isSolid() {
        return this.material.isSolidBlocking() && this.isCube() && !this.isSignalSource();
    }

    public boolean isViewBlocking() {
        return this.material.blocksMovement() && this.isCube();
    }

    public boolean isCube() {
        return true;
    }

    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return !this.material.blocksMovement();
    }

    public int getRenderType() {
        return 3;
    }

    public boolean canBeReplaced(World var1, BlockPos var2) {
        return false;
    }

    protected Block setStrength(float var1) {
        this.miningTime = var1;
        if (this.blastResistance < var1 * 5.0F) {
            this.blastResistance = var1 * 5.0F;
        }

        return this;
    }

    protected Block setUnbreakable() {
        this.setStrength(-1.0F);
        return this;
    }

    public float getMiningTime(World var1, BlockPos var2) {
        return this.miningTime;
    }

    protected Block setTicksRandomly(boolean var1) {
        this.ticksRandomly = var1;
        return this;
    }

    public boolean ticksRandomly() {
        return this.ticksRandomly;
    }

    public boolean hasBlockEntity() {
        return this.hasBlockEntity;
    }

    protected final void setShape(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.minX = var1;
        this.minY = var2;
        this.minZ = var3;
        this.maxX = var4;
        this.maxY = var5;
        this.maxZ = var6;
    }

    public boolean isFaceSolid(WorldView var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2).getBlock().getMaterial().isSolid();
    }

    @Environment(EnvType.CLIENT)
    public int getLightColor(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        int var4 = var1.getLightColor(var2, var3.getLight());
        if (var4 == 0 && var3 instanceof SlabBlock) {
            var2 = var2.down();
            var3 = var1.getBlockState(var2).getBlock();
            return var1.getLightColor(var2, var3.getLight());
        } else {
            return var4;
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        if (var3 == Direction.DOWN && this.minY > 0.0) {
            return true;
        } else if (var3 == Direction.UP && this.maxY < 1.0) {
            return true;
        } else if (var3 == Direction.NORTH && this.minZ > 0.0) {
            return true;
        } else if (var3 == Direction.SOUTH && this.maxZ < 1.0) {
            return true;
        } else if (var3 == Direction.WEST && this.minX > 0.0) {
            return true;
        } else {
            return var3 == Direction.EAST && this.maxX < 1.0 ? true : !var1.getBlockState(var2).getBlock().isSolidRender();
        }
    }

    @Environment(EnvType.CLIENT)
    public Box getOutlineShape(World var1, BlockPos var2) {
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + this.maxY,
            var2.getZ() + this.maxZ
        );
    }

    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        Box var7 = this.getCollisionShape(var1, var2, var3);
        if (var7 != null && var4.intersects(var7)) {
            var5.add(var7);
        }
    }

    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + this.maxY,
            var2.getZ() + this.maxZ
        );
    }

    public boolean isSolidRender() {
        return true;
    }

    public boolean canRayTrace(BlockState var1, boolean var2) {
        return this.canRayTrace();
    }

    public boolean canRayTrace() {
        return true;
    }

    public void randomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.tick(var1, var2, var3, var4);
    }

    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    public void onBroken(World var1, BlockPos var2, BlockState var3) {
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
    }

    public int getTickRate(World var1) {
        return 10;
    }

    public void onAdded(World var1, BlockPos var2, BlockState var3) {
    }

    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
    }

    public int getBaseDropCount(Random var1) {
        return 1;
    }

    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(this);
    }

    public float getMiningSpeed(PlayerEntity var1, World var2, BlockPos var3) {
        float var4 = this.getMiningTime(var2, var3);
        if (var4 < 0.0F) {
            return 0.0F;
        } else {
            return !var1.canMineBlock(this) ? var1.getMiningSpeed(this) / var4 / 100.0F : var1.getMiningSpeed(this) / var4 / 30.0F;
        }
    }

    public final void dropItems(World var1, BlockPos var2, BlockState var3, int var4) {
        this.dropItems(var1, var2, var3, 1.0F, var4);
    }

    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            int var6 = this.getDropCount(var5, var1.random);

            for (int var7 = 0; var7 < var6; var7++) {
                if (!(var1.random.nextFloat() > var4)) {
                    Item var8 = this.getDropItem(var3, var1.random, var5);
                    if (var8 != null) {
                        dropItem(var1, var2, new ItemStack(var8, 1, this.getDropItemMetadata(var3)));
                    }
                }
            }
        }
    }

    public static void dropItem(World var0, BlockPos var1, ItemStack var2) {
        if (!var0.isClient && var0.getGameRules().getBoolean("doTileDrops")) {
            float var3 = 0.5F;
            double var4 = var0.random.nextFloat() * var3 + (1.0F - var3) * 0.5;
            double var6 = var0.random.nextFloat() * var3 + (1.0F - var3) * 0.5;
            double var8 = var0.random.nextFloat() * var3 + (1.0F - var3) * 0.5;
            ItemEntity var10 = new ItemEntity(var0, var1.getX() + var4, var1.getY() + var6, var1.getZ() + var8, var2);
            var10.setDefaultPickUpDelay();
            var0.addEntity(var10);
        }
    }

    protected void dropXp(World var1, BlockPos var2, int var3) {
        if (!var1.isClient) {
            while (var3 > 0) {
                int var4 = ExperienceOrbEntity.roundSize(var3);
                var3 -= var4;
                var1.addEntity(new ExperienceOrbEntity(var1, var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, var4));
            }
        }
    }

    public int getDropItemMetadata(BlockState var1) {
        return 0;
    }

    public float getBlastResistance(Entity var1) {
        return this.blastResistance / 5.0F;
    }

    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        var3 = var3.add(-var2.getX(), -var2.getY(), -var2.getZ());
        var4 = var4.add(-var2.getX(), -var2.getY(), -var2.getZ());
        Vec3d var5 = var3.intermediateWithX(var4, this.minX);
        Vec3d var6 = var3.intermediateWithX(var4, this.maxX);
        Vec3d var7 = var3.intermediateWithY(var4, this.minY);
        Vec3d var8 = var3.intermediateWithY(var4, this.maxY);
        Vec3d var9 = var3.intermediateWithZ(var4, this.minZ);
        Vec3d var10 = var3.intermediateWithZ(var4, this.maxZ);
        if (!this.containsX(var5)) {
            var5 = null;
        }

        if (!this.containsX(var6)) {
            var6 = null;
        }

        if (!this.containsY(var7)) {
            var7 = null;
        }

        if (!this.containsY(var8)) {
            var8 = null;
        }

        if (!this.containsZ(var9)) {
            var9 = null;
        }

        if (!this.containsZ(var10)) {
            var10 = null;
        }

        Vec3d var11 = null;
        if (var5 != null && (var11 == null || var3.squaredDistanceTo(var5) < var3.squaredDistanceTo(var11))) {
            var11 = var5;
        }

        if (var6 != null && (var11 == null || var3.squaredDistanceTo(var6) < var3.squaredDistanceTo(var11))) {
            var11 = var6;
        }

        if (var7 != null && (var11 == null || var3.squaredDistanceTo(var7) < var3.squaredDistanceTo(var11))) {
            var11 = var7;
        }

        if (var8 != null && (var11 == null || var3.squaredDistanceTo(var8) < var3.squaredDistanceTo(var11))) {
            var11 = var8;
        }

        if (var9 != null && (var11 == null || var3.squaredDistanceTo(var9) < var3.squaredDistanceTo(var11))) {
            var11 = var9;
        }

        if (var10 != null && (var11 == null || var3.squaredDistanceTo(var10) < var3.squaredDistanceTo(var11))) {
            var11 = var10;
        }

        if (var11 == null) {
            return null;
        }

        Direction var12 = null;
        if (var11 == var5) {
            var12 = Direction.WEST;
        }

        if (var11 == var6) {
            var12 = Direction.EAST;
        }

        if (var11 == var7) {
            var12 = Direction.DOWN;
        }

        if (var11 == var8) {
            var12 = Direction.UP;
        }

        if (var11 == var9) {
            var12 = Direction.NORTH;
        }

        if (var11 == var10) {
            var12 = Direction.SOUTH;
        }

        return new HitResult(var11.add(var2.getX(), var2.getY(), var2.getZ()), var12, var2);
    }

    private boolean containsX(Vec3d var1) {
        return var1 == null ? false : var1.y >= this.minY && var1.y <= this.maxY && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean containsY(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean containsZ(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.y >= this.minY && var1.y <= this.maxY;
    }

    public void onExploded(World var1, BlockPos var2, Explosion var3) {
    }

    @Environment(EnvType.CLIENT)
    public BlockLayer getRenderLayer() {
        return BlockLayer.SOLID;
    }

    public boolean canBePlaced(World var1, BlockPos var2, Direction var3, ItemStack var4) {
        return this.canBePlaced(var1, var2, var3);
    }

    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return this.canBePlaced(var1, var2);
    }

    public boolean canBePlaced(World var1, BlockPos var2) {
        return var1.getBlockState(var2).getBlock().material.isReplaceable();
    }

    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        return false;
    }

    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
    }

    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getStateFromMetadata(var7);
    }

    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
    }

    public Vec3d applyMaterialDrag(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return var4;
    }

    public void updateShape(WorldView var1, BlockPos var2) {
    }

    public final double getMinX() {
        return this.minX;
    }

    public final double getMaxX() {
        return this.maxX;
    }

    public final double getMinY() {
        return this.minY;
    }

    public final double getMaxY() {
        return this.maxY;
    }

    public final double getMinZ() {
        return this.minZ;
    }

    public final double getMaxZ() {
        return this.maxZ;
    }

    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(BlockState var1) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public final int getColor(WorldView var1, BlockPos var2) {
        return this.getColor(var1, var2, 0);
    }

    public boolean isSignalSource() {
        return false;
    }

    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
    }

    public int getDirectSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return 0;
    }

    public void resetShape() {
    }

    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        var2.incrementStat(Stats.BLOCKS_MINED[getId(this)]);
        var2.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var7 = this.getSilkTouchDrop(var4);
            if (var7 != null) {
                dropItem(var1, var3, var7);
            }
        } else {
            int var6 = EnchantmentHelper.getFortuneLevel(var2);
            this.dropItems(var1, var3, var4, var6);
        }
    }

    protected boolean hasSilkTouchDrops() {
        return this.isCube() && !this.hasBlockEntity;
    }

    protected ItemStack getSilkTouchDrop(BlockState var1) {
        int var2 = 0;
        Item var3 = Item.byBlock(this);
        if (var3 != null && var3.hasCustomData()) {
            var2 = this.getMetadataFromState(var1);
        }

        return new ItemStack(var3, 1, var2);
    }

    public int getDropCount(int var1, Random var2) {
        return this.getBaseDropCount(var2);
    }

    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
    }

    public Block setKey(String var1) {
        this.key = var1;
        return this;
    }

    public String getName() {
        return I18n.translate(this.getTranslationKey() + ".name");
    }

    public String getTranslationKey() {
        return "tile." + this.key;
    }

    public boolean doEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        return false;
    }

    public boolean hasStats() {
        return this.stats;
    }

    protected Block disableStats() {
        this.stats = false;
        return this;
    }

    public int getPistonMoveBehavior() {
        return this.material.getPistonMoveBehavior();
    }

    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLight() {
        return this.blocksAmbientLight() ? 0.2F : 1.0F;
    }

    public void onFallenOn(World var1, BlockPos var2, Entity var3, float var4) {
        var3.takeFallDamage(var4, 1.0F);
    }

    public void beforeCollision(World var1, Entity var2) {
        var2.velocityY = 0.0;
    }

    @Environment(EnvType.CLIENT)
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(this);
    }

    public int getPickItemMetadata(World var1, BlockPos var2) {
        return this.getDropItemMetadata(var1.getBlockState(var2));
    }

    public Block setCreativeModeTab(CreativeModeTab var1) {
        this.creativeModeTab = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
    }

    @Environment(EnvType.CLIENT)
    public CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
    }

    public void randomPrecipitationTick(World var1, BlockPos var2) {
    }

    @Environment(EnvType.CLIENT)
    public boolean hasPickItemMetadata() {
        return false;
    }

    public boolean acceptsImmediateTicks() {
        return true;
    }

    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return true;
    }

    public boolean is(Block var1) {
        return this == var1;
    }

    public static boolean areEqual(Block var0, Block var1) {
        if (var0 == null || var1 == null) {
            return false;
        } else {
            return var0 == var1 ? true : var0.is(var1);
        }
    }

    public boolean isAnalogSignalSource() {
        return false;
    }

    public int getAnalogSignal(World var1, BlockPos var2) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public BlockState getStateForRendering(BlockState var1) {
        return var1;
    }

    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this);
    }

    public StateDefinition stateDefinition() {
        return this.stateDefinition;
    }

    protected final void setDefaultState(BlockState var1) {
        this.defaultState = var1;
    }

    public final BlockState defaultState() {
        return this.defaultState;
    }

    @Environment(EnvType.CLIENT)
    public Block__OffsetType getOffsetType() {
        return Block__OffsetType.NONE;
    }

    @Override
    public String toString() {
        return "Block{" + REGISTRY.getKey(this) + "}";
    }

    public static void init() {
        register(0, AIR_KEY, new AirBlock().setKey("air"));
        register(1, "stone", new StoneBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stone"));
        register(2, "grass", new GrassBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("grass"));
        register(3, "dirt", new DirtBlock().setStrength(0.5F).setSounds(GRAVEL_SOUNDS).setKey("dirt"));
        Block var0 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("stonebrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register(4, "cobblestone", var0);
        Block var1 = new PlanksBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("wood");
        register(5, "planks", var1);
        register(6, "sapling", new SaplingBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("sapling"));
        register(
            7,
            "bedrock",
            new Block(Material.STONE)
                .setUnbreakable()
                .setBlastResistance(6000000.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("bedrock")
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(8, "flowing_water", new FlowingLiquidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats());
        register(9, "water", new LiquidSourceBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats());
        register(10, "flowing_lava", new FlowingLiquidBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).setKey("lava").disableStats());
        register(11, "lava", new LiquidSourceBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).setKey("lava").disableStats());
        register(12, "sand", new SandBlock().setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("sand"));
        register(13, "gravel", new GravelBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("gravel"));
        register(14, "gold_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreGold"));
        register(15, "iron_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreIron"));
        register(16, "coal_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreCoal"));
        register(17, "log", new LogBlock().setKey("log"));
        register(18, "leaves", new LeavesBlock().setKey("leaves"));
        register(19, "sponge", new SpongeBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("sponge"));
        register(20, "glass", new GlassBlock(Material.GLASS, false).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("glass"));
        register(21, "lapis_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreLapis"));
        register(
            22,
            "lapis_block",
            new Block(Material.IRON, MapColor.LAPIS)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("blockLapis")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(23, "dispenser", new DispenserBlock().setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dispenser"));
        Block var2 = new SandstoneBlock().setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("sandStone");
        register(24, "sandstone", var2);
        register(25, "noteblock", new NoteBlock().setStrength(0.8F).setKey("musicBlock"));
        register(26, "bed", new BedBlock().setSounds(WOOD_SOUNDS).setStrength(0.2F).setKey("bed").disableStats());
        register(27, "golden_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("goldenRail"));
        register(28, "detector_rail", new DetectorRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("detectorRail"));
        register(29, "sticky_piston", new PistonBaseBlock(true).setKey("pistonStickyBase"));
        register(30, "web", new CobwebBlock().setOpacity(1).setStrength(4.0F).setKey("web"));
        register(31, "tallgrass", new TallPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tallgrass"));
        register(32, "deadbush", new DeadBushBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("deadbush"));
        register(33, "piston", new PistonBaseBlock(false).setKey("pistonBase"));
        register(34, "piston_head", new PistonHeadBlock().setKey("pistonBase"));
        register(35, "wool", new ColoredBlock(Material.WOOL).setStrength(0.8F).setSounds(CLOTH_SOUNDS).setKey("cloth"));
        register(36, "piston_extension", new MovingBlock());
        register(37, "yellow_flower", new YellowFlowerBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("flower1"));
        register(38, "red_flower", new RedFlowerBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("flower2"));
        Block var3 = new MushroomPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setLight(0.125F).setKey("mushroom");
        register(39, "brown_mushroom", var3);
        Block var4 = new MushroomPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("mushroom");
        register(40, "red_mushroom", var4);
        register(
            41,
            "gold_block",
            new Block(Material.IRON, MapColor.GOLD)
                .setStrength(3.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockGold")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            42,
            "iron_block",
            new Block(Material.IRON, MapColor.IRON)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockIron")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(43, "double_stone_slab", new DoubleStoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab"));
        register(44, "stone_slab", new SingleStoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab"));
        Block var5 = new Block(Material.STONE, MapColor.RED)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("brick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register(45, "brick_block", var5);
        register(46, "tnt", new TntBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tnt"));
        register(47, "bookshelf", new BookshelfBlock().setStrength(1.5F).setSounds(WOOD_SOUNDS).setKey("bookshelf"));
        register(
            48,
            "mossy_cobblestone",
            new Block(Material.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("stoneMoss")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(49, "obsidian", new ObsidianBlock().setStrength(50.0F).setBlastResistance(2000.0F).setSounds(STONE_SOUNDS).setKey("obsidian"));
        register(50, "torch", new TorchBlock().setStrength(0.0F).setLight(0.9375F).setSounds(WOOD_SOUNDS).setKey("torch"));
        register(51, "fire", new FireBlock().setStrength(0.0F).setLight(1.0F).setSounds(CLOTH_SOUNDS).setKey("fire").disableStats());
        register(52, "mob_spawner", new MobSpawnerBlock().setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("mobSpawner").disableStats());
        register(53, "oak_stairs", new StairsBlock(var1.defaultState().set(PlanksBlock.VARIANT, PlanksBlock__Variant.OAK)).setKey("stairsWood"));
        register(54, "chest", new ChestBlock(0).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chest"));
        register(55, "redstone_wire", new RedstoneWireBlock().setStrength(0.0F).setSounds(DEFAULT_SOUNDS).setKey("redstoneDust").disableStats());
        register(56, "diamond_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreDiamond"));
        register(
            57,
            "diamond_block",
            new Block(Material.IRON, MapColor.DIAMOND)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockDiamond")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(58, "crafting_table", new CraftingTableBlock().setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("workbench"));
        register(59, "wheat", new WheatBlock().setKey("crops"));
        Block var6 = new FarmlandBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("farmland");
        register(60, "farmland", var6);
        register(
            61, "furnace", new FurnaceBlock(false).setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("furnace").setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(62, "lit_furnace", new FurnaceBlock(true).setStrength(3.5F).setSounds(STONE_SOUNDS).setLight(0.875F).setKey("furnace"));
        register(63, "standing_sign", new StandingSignBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("sign").disableStats());
        register(64, "wooden_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorOak").disableStats());
        register(65, "ladder", new LadderBlock().setStrength(0.4F).setSounds(LADDER_SOUNDS).setKey("ladder"));
        register(66, "rail", new RailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("rail"));
        register(67, "stone_stairs", new StairsBlock(var0.defaultState()).setKey("stairsStone"));
        register(68, "wall_sign", new WallSignBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("sign").disableStats());
        register(69, "lever", new LeverBlock().setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("lever"));
        register(
            70,
            "stone_pressure_plate",
            new PressurePlateBlock(Material.STONE, PressurePlateBlock__ActivationRule.MOBS)
                .setStrength(0.5F)
                .setSounds(STONE_SOUNDS)
                .setKey("pressurePlateStone")
        );
        register(71, "iron_door", new DoorBlock(Material.IRON).setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("doorIron").disableStats());
        register(
            72,
            "wooden_pressure_plate",
            new PressurePlateBlock(Material.WOOD, PressurePlateBlock__ActivationRule.EVERYTHING)
                .setStrength(0.5F)
                .setSounds(WOOD_SOUNDS)
                .setKey("pressurePlateWood")
        );
        register(
            73,
            "redstone_ore",
            new RedstoneOreBlock(false)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("oreRedstone")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            74,
            "lit_redstone_ore",
            new RedstoneOreBlock(true).setLight(0.625F).setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreRedstone")
        );
        register(75, "unlit_redstone_torch", new RedstoneTorchBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("notGate"));
        register(
            76,
            "redstone_torch",
            new RedstoneTorchBlock(true).setStrength(0.0F).setLight(0.5F).setSounds(WOOD_SOUNDS).setKey("notGate").setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register(77, "stone_button", new StoneButtonBlock().setStrength(0.5F).setSounds(STONE_SOUNDS).setKey("button"));
        register(78, "snow_layer", new SnowLayerBlock().setStrength(0.1F).setSounds(SNOW_SOUNDS).setKey("snow").setOpacity(0));
        register(79, "ice", new IceBlock().setStrength(0.5F).setOpacity(3).setSounds(GLASS_SOUNDS).setKey("ice"));
        register(80, "snow", new SnowBlock().setStrength(0.2F).setSounds(SNOW_SOUNDS).setKey("snow"));
        register(81, "cactus", new CactusBlock().setStrength(0.4F).setSounds(CLOTH_SOUNDS).setKey("cactus"));
        register(82, "clay", new ClayBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("clay"));
        register(83, "reeds", new SugarCaneBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("reeds").disableStats());
        register(84, "jukebox", new JukeboxBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("jukebox"));
        register(
            85,
            "fence",
            new FenceBlock(Material.WOOD, PlanksBlock__Variant.OAK.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(WOOD_SOUNDS)
                .setKey("fence")
        );
        Block var7 = new PumpkinBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("pumpkin");
        register(86, "pumpkin", var7);
        register(87, "netherrack", new NetherrackBlock().setStrength(0.4F).setSounds(STONE_SOUNDS).setKey("hellrock"));
        register(88, "soul_sand", new SoulSandBlock().setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("hellsand"));
        register(89, "glowstone", new GlowstoneBlock(Material.GLASS).setStrength(0.3F).setSounds(GLASS_SOUNDS).setLight(1.0F).setKey("lightgem"));
        register(90, "portal", new PortalBlock().setStrength(-1.0F).setSounds(GLASS_SOUNDS).setLight(0.75F).setKey("portal"));
        register(91, "lit_pumpkin", new PumpkinBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setLight(1.0F).setKey("litpumpkin"));
        register(92, "cake", new CakeBlock().setStrength(0.5F).setSounds(CLOTH_SOUNDS).setKey("cake").disableStats());
        register(93, "unpowered_repeater", new RepeaterBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("diode").disableStats());
        register(94, "powered_repeater", new RepeaterBlock(true).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("diode").disableStats());
        register(95, "stained_glass", new StainedGlassBlock(Material.GLASS).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("stainedGlass"));
        register(96, "trapdoor", new TrapdoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("trapdoor").disableStats());
        register(97, "monster_egg", new InfestedBlock().setStrength(0.75F).setKey("monsterStoneEgg"));
        Block var8 = new StonebrickBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stonebricksmooth");
        register(98, "stonebrick", var8);
        register(99, "brown_mushroom_block", new MushroomBlock(Material.WOOD, MapColor.DIRT, var3).setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("mushroom"));
        register(100, "red_mushroom_block", new MushroomBlock(Material.WOOD, MapColor.RED, var4).setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("mushroom"));
        register(101, "iron_bars", new PaneBlock(Material.IRON, true).setStrength(5.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("fenceIron"));
        register(102, "glass_pane", new PaneBlock(Material.GLASS, false).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("thinGlass"));
        Block var9 = new MelonBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("melon");
        register(103, "melon_block", var9);
        register(104, "pumpkin_stem", new StemBlock(var7).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("pumpkinStem"));
        register(105, "melon_stem", new StemBlock(var9).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("pumpkinStem"));
        register(106, "vine", new VineBlock().setStrength(0.2F).setSounds(GRASS_SOUNDS).setKey("vine"));
        register(
            107,
            "fence_gate",
            new FenceGateBlock(PlanksBlock__Variant.OAK).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("fenceGate")
        );
        register(108, "brick_stairs", new StairsBlock(var5.defaultState()).setKey("stairsBrick"));
        register(
            109,
            "stone_brick_stairs",
            new StairsBlock(var8.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock__Variant.DEFAULT)).setKey("stairsStoneBrickSmooth")
        );
        register(110, "mycelium", new MyceliumBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("mycel"));
        register(111, "waterlily", new LilyPadBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("waterlily"));
        Block var10 = new NetherBrickBlock()
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("netherBrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register(112, "nether_brick", var10);
        register(
            113,
            "nether_brick_fence",
            new FenceBlock(Material.STONE, MapColor.NETHER).setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("netherFence")
        );
        register(114, "nether_brick_stairs", new StairsBlock(var10.defaultState()).setKey("stairsNetherBrick"));
        register(115, "nether_wart", new NetherWartBlock().setKey("netherStalk"));
        register(116, "enchanting_table", new EnchantingTableBlock().setStrength(5.0F).setBlastResistance(2000.0F).setKey("enchantmentTable"));
        register(117, "brewing_stand", new BrewingStandBlock().setStrength(0.5F).setLight(0.125F).setKey("brewingStand"));
        register(118, "cauldron", new CauldronBlock().setStrength(2.0F).setKey("cauldron"));
        register(119, "end_portal", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F));
        register(
            120,
            "end_portal_frame",
            new EndPortalFrameBlock()
                .setSounds(GLASS_SOUNDS)
                .setLight(0.125F)
                .setStrength(-1.0F)
                .setKey("endPortalFrame")
                .setBlastResistance(6000000.0F)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            121,
            "end_stone",
            new Block(Material.STONE, MapColor.SAND)
                .setStrength(3.0F)
                .setBlastResistance(15.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("whiteStone")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            122, "dragon_egg", new DragonEggBlock().setStrength(3.0F).setBlastResistance(15.0F).setSounds(STONE_SOUNDS).setLight(0.125F).setKey("dragonEgg")
        );
        register(
            123,
            "redstone_lamp",
            new RedstoneLampBlock(false).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("redstoneLight").setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register(124, "lit_redstone_lamp", new RedstoneLampBlock(true).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("redstoneLight"));
        register(125, "double_wooden_slab", new DoubleWoodenSlabBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("woodSlab"));
        register(126, "wooden_slab", new SingleWoodenSlabBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("woodSlab"));
        register(127, "cocoa", new CocoaBlock().setStrength(0.2F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("cocoa"));
        register(128, "sandstone_stairs", new StairsBlock(var2.defaultState().set(SandstoneBlock.TYPE, SandstoneBlock__Type.SMOOTH)).setKey("stairsSandStone"));
        register(129, "emerald_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreEmerald"));
        register(
            130,
            "ender_chest",
            new EnderChestBlock().setStrength(22.5F).setBlastResistance(1000.0F).setSounds(STONE_SOUNDS).setKey("enderChest").setLight(0.5F)
        );
        register(131, "tripwire_hook", new TripwireHookBlock().setKey("tripWireSource"));
        register(132, "tripwire", new TripwireBlock().setKey("tripWire"));
        register(
            133,
            "emerald_block",
            new Block(Material.IRON, MapColor.EMERALD)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockEmerald")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(134, "spruce_stairs", new StairsBlock(var1.defaultState().set(PlanksBlock.VARIANT, PlanksBlock__Variant.SPRUCE)).setKey("stairsWoodSpruce"));
        register(135, "birch_stairs", new StairsBlock(var1.defaultState().set(PlanksBlock.VARIANT, PlanksBlock__Variant.BIRCH)).setKey("stairsWoodBirch"));
        register(136, "jungle_stairs", new StairsBlock(var1.defaultState().set(PlanksBlock.VARIANT, PlanksBlock__Variant.JUNGLE)).setKey("stairsWoodJungle"));
        register(137, "command_block", new CommandBlock().setUnbreakable().setBlastResistance(6000000.0F).setKey("commandBlock"));
        register(138, "beacon", new BeaconBlock().setKey("beacon").setLight(1.0F));
        register(139, "cobblestone_wall", new WallBlock(var0).setKey("cobbleWall"));
        register(140, "flower_pot", new FlowerPotBlock().setStrength(0.0F).setSounds(DEFAULT_SOUNDS).setKey("flowerPot"));
        register(141, "carrots", new CarrotsBlock().setKey("carrots"));
        register(142, "potatoes", new PotatoesBlock().setKey("potatoes"));
        register(143, "wooden_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("button"));
        register(144, "skull", new SkullBlock().setStrength(1.0F).setSounds(STONE_SOUNDS).setKey("skull"));
        register(145, "anvil", new AnvilBlock().setStrength(5.0F).setSounds(ANVIL_SOUNDS).setBlastResistance(2000.0F).setKey("anvil"));
        register(146, "trapped_chest", new ChestBlock(1).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chestTrap"));
        register(
            147,
            "light_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 15, MapColor.GOLD).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("weightedPlate_light")
        );
        register(
            148,
            "heavy_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 150).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("weightedPlate_heavy")
        );
        register(149, "unpowered_comparator", new ComparatorBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("comparator").disableStats());
        register(
            150, "powered_comparator", new ComparatorBlock(true).setStrength(0.0F).setLight(0.625F).setSounds(WOOD_SOUNDS).setKey("comparator").disableStats()
        );
        register(151, "daylight_detector", new DaylightDetectorBlock(false));
        register(
            152,
            "redstone_block",
            new RedstoneBlock(Material.IRON, MapColor.LAVA)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockRedstone")
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register(153, "quartz_ore", new OreBlock(MapColor.NETHER).setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("netherquartz"));
        register(154, "hopper", new HopperBlock().setStrength(3.0F).setBlastResistance(8.0F).setSounds(METAL_SOUNDS).setKey("hopper"));
        Block var11 = new QuartzBlock().setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("quartzBlock");
        register(155, "quartz_block", var11);
        register(156, "quartz_stairs", new StairsBlock(var11.defaultState().set(QuartzBlock.VARIANT, QuartzBlock__Variant.DEFAULT)).setKey("stairsQuartz"));
        register(157, "activator_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("activatorRail"));
        register(158, "dropper", new DropperBlock().setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dropper"));
        register(
            159,
            "stained_hardened_clay",
            new ColoredBlock(Material.STONE).setStrength(1.25F).setBlastResistance(7.0F).setSounds(STONE_SOUNDS).setKey("clayHardenedStained")
        );
        register(160, "stained_glass_pane", new StainedGlassPaneBlock().setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("thinStainedGlass"));
        register(161, "leaves2", new Leaves2Block().setKey("leaves"));
        register(162, "log2", new Log2Block().setKey("log"));
        register(163, "acacia_stairs", new StairsBlock(var1.defaultState().set(PlanksBlock.VARIANT, PlanksBlock__Variant.ACACIA)).setKey("stairsWoodAcacia"));
        register(
            164, "dark_oak_stairs", new StairsBlock(var1.defaultState().set(PlanksBlock.VARIANT, PlanksBlock__Variant.DARK_OAK)).setKey("stairsWoodDarkOak")
        );
        register(165, "slime", new SlimeBlock().setKey("slime").setSounds(SLIME_SOUNDS));
        register(166, "barrier", new BarrierBlock().setKey("barrier"));
        register(167, "iron_trapdoor", new TrapdoorBlock(Material.IRON).setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("ironTrapdoor").disableStats());
        register(168, "prismarine", new PrismarineBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("prismarine"));
        register(169, "sea_lantern", new SeaLanternBlock(Material.GLASS).setStrength(0.3F).setSounds(GLASS_SOUNDS).setLight(1.0F).setKey("seaLantern"));
        register(
            170, "hay_block", new HayBlock().setStrength(0.5F).setSounds(GRASS_SOUNDS).setKey("hayBlock").setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(171, "carpet", new CarpetBlock().setStrength(0.1F).setSounds(CLOTH_SOUNDS).setKey("woolCarpet").setOpacity(0));
        register(172, "hardened_clay", new HardenedClayBlock().setStrength(1.25F).setBlastResistance(7.0F).setSounds(STONE_SOUNDS).setKey("clayHardened"));
        register(
            173,
            "coal_block",
            new Block(Material.STONE, MapColor.BLACK)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("blockCoal")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(174, "packed_ice", new PackedIceBlock().setStrength(0.5F).setSounds(GLASS_SOUNDS).setKey("icePacked"));
        register(175, "double_plant", new DoublePlantBlock());
        register(176, "standing_banner", new BannerBlock__Standing().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("banner").disableStats());
        register(177, "wall_banner", new BannerBlock__Wall().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("banner").disableStats());
        register(178, "daylight_detector_inverted", new DaylightDetectorBlock(true));
        Block var12 = new RedSandstoneBlock().setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("redSandStone");
        register(179, "red_sandstone", var12);
        register(
            180,
            "red_sandstone_stairs",
            new StairsBlock(var12.defaultState().set(RedSandstoneBlock.TYPE, RedSandstoneBlock__Type.SMOOTH)).setKey("stairsRedSandStone")
        );
        register(
            181,
            "double_stone_slab2",
            new DoubleRedSandstoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab2")
        );
        register(182, "stone_slab2", new SingleRedSandstoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab2"));
        register(
            183,
            "spruce_fence_gate",
            new FenceGateBlock(PlanksBlock__Variant.SPRUCE).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("spruceFenceGate")
        );
        register(
            184,
            "birch_fence_gate",
            new FenceGateBlock(PlanksBlock__Variant.BIRCH).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("birchFenceGate")
        );
        register(
            185,
            "jungle_fence_gate",
            new FenceGateBlock(PlanksBlock__Variant.JUNGLE).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("jungleFenceGate")
        );
        register(
            186,
            "dark_oak_fence_gate",
            new FenceGateBlock(PlanksBlock__Variant.DARK_OAK).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("darkOakFenceGate")
        );
        register(
            187,
            "acacia_fence_gate",
            new FenceGateBlock(PlanksBlock__Variant.ACACIA).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("acaciaFenceGate")
        );
        register(
            188,
            "spruce_fence",
            new FenceBlock(Material.WOOD, PlanksBlock__Variant.SPRUCE.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(WOOD_SOUNDS)
                .setKey("spruceFence")
        );
        register(
            189,
            "birch_fence",
            new FenceBlock(Material.WOOD, PlanksBlock__Variant.BIRCH.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(WOOD_SOUNDS)
                .setKey("birchFence")
        );
        register(
            190,
            "jungle_fence",
            new FenceBlock(Material.WOOD, PlanksBlock__Variant.JUNGLE.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(WOOD_SOUNDS)
                .setKey("jungleFence")
        );
        register(
            191,
            "dark_oak_fence",
            new FenceBlock(Material.WOOD, PlanksBlock__Variant.DARK_OAK.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(WOOD_SOUNDS)
                .setKey("darkOakFence")
        );
        register(
            192,
            "acacia_fence",
            new FenceBlock(Material.WOOD, PlanksBlock__Variant.ACACIA.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(WOOD_SOUNDS)
                .setKey("acaciaFence")
        );
        register(193, "spruce_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorSpruce").disableStats());
        register(194, "birch_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorBirch").disableStats());
        register(195, "jungle_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorJungle").disableStats());
        register(196, "acacia_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorAcacia").disableStats());
        register(197, "dark_oak_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorDarkOak").disableStats());
        REGISTRY.validate();

        for (Block var14 : REGISTRY) {
            if (var14.material == Material.AIR) {
                var14.useNeighborLight = false;
            } else {
                boolean var15 = false;
                boolean var16 = var14 instanceof StairsBlock;
                boolean var17 = var14 instanceof SlabBlock;
                boolean var18 = var14 == var6;
                boolean var19 = var14.isTranslucent;
                boolean var20 = var14.opacity == 0;
                if (var16 || var17 || var18 || var19 || var20) {
                    var15 = true;
                }

                var14.useNeighborLight = var15;
            }
        }

        for (Block var22 : REGISTRY) {
            for (BlockState var24 : var22.stateDefinition().all()) {
                int var25 = REGISTRY.getId(var22) << 4 | var22.getMetadataFromState(var24);
                STATE_REGISTRY.put(var24, var25);
            }
        }
    }

    private static void register(int var0, Identifier var1, Block var2) {
        REGISTRY.register(var0, var1, var2);
    }

    private static void register(int var0, String var1, Block var2) {
        register(var0, new Identifier(var1), var2);
    }
}

