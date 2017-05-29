package net.minecraft.block;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TooltipFlag;
import net.minecraft.locale.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stats;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class Block {
    private static final Identifier AIR_KEY = new Identifier("air");
    public static final DefaultedIdRegistry<Identifier, Block> REGISTRY = new DefaultedIdRegistry<>(AIR_KEY);
    public static final Id2ObjectBiMap<BlockState> STATE_REGISTRY = new Id2ObjectBiMap<>();
    public static final Box FULL_BLOCK_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    @Nullable
    public static final Box EMPTY_BLOCK_SHAPE = null;
    private CreativeModeTab creativeModeTab;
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
    protected BlockSounds sounds = BlockSounds.STONE;
    public float gravity = 1.0F;
    protected final Material material;
    protected final MapColor mapColor;
    public float slipperiness = 0.6F;
    protected final StateDefinition stateDefinition;
    private BlockState defaultState;
    private String key;

    public static int getId(Block block) {
        return REGISTRY.getId(block);
    }

    public static int serialize(BlockState blockState) {
        Block block = blockState.getBlock();
        return getId(block) + (block.getMetadataFromState(blockState) << 12);
    }

    public static Block byId(int i) {
        return REGISTRY.get(i);
    }

    public static BlockState deserialize(int i) {
        int j = i & 4095;
        int k = i >> 12 & 15;
        return byId(j).getStateFromMetadata(k);
    }

    public static Block byItem(@Nullable Item item) {
        return item instanceof BlockItem ? ((BlockItem)item).getBlock() : Blocks.AIR;
    }

    @Nullable
    public static Block byKey(String string) {
        Identifier identifier = new Identifier(string);
        if (REGISTRY.containsKey(identifier)) {
            return REGISTRY.get(identifier);
        }

        try {
            return REGISTRY.get(Integer.parseInt(string));
        } catch (NumberFormatException var3) {
            return null;
        }
    }

    @Deprecated
    public boolean isFullBlock(BlockState blockState) {
        return blockState.getMaterial().isSolidBlocking() && blockState.isCube();
    }

    @Deprecated
    public boolean isOpaque(BlockState blockState) {
        return this.opaqueCube;
    }

    @Deprecated
    public boolean canSpawn(BlockState blockState, Entity entity) {
        return true;
    }

    @Deprecated
    public int getOpacity(BlockState blockState) {
        return this.opacity;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public boolean isTranslucent(BlockState blockState) {
        return this.isTranslucent;
    }

    @Deprecated
    public int getLight(BlockState blockState) {
        return this.light;
    }

    @Deprecated
    public boolean usesNeighborLight(BlockState blockState) {
        return this.useNeighborLight;
    }

    @Deprecated
    public Material getMaterial(BlockState blockState) {
        return this.material;
    }

    @Deprecated
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.mapColor;
    }

    @Deprecated
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState();
    }

    public int getMetadataFromState(BlockState blockState) {
        if (blockState.properties().isEmpty()) {
            return 0;
        } else {
            throw new IllegalArgumentException("Don't know how to convert " + blockState + " back into data...");
        }
    }

    @Deprecated
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState;
    }

    @Deprecated
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState;
    }

    @Deprecated
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState;
    }

    public Block(Material material, MapColor mapColor) {
        this.material = material;
        this.mapColor = mapColor;
        this.stateDefinition = this.createStateDefinition();
        this.setDefaultState(this.stateDefinition.any());
        this.opaqueCube = this.defaultState().isSolidRender();
        this.opacity = this.opaqueCube ? 255 : 0;
        this.isTranslucent = !material.isOpaque();
    }

    protected Block(Material material) {
        this(material, material.getColor());
    }

    protected Block setSounds(BlockSounds blockSounds) {
        this.sounds = blockSounds;
        return this;
    }

    protected Block setOpacity(int i) {
        this.opacity = i;
        return this;
    }

    protected Block setLight(float f) {
        this.light = (int)(15.0F * f);
        return this;
    }

    protected Block setBlastResistance(float f) {
        this.blastResistance = f * 3.0F;
        return this;
    }

    protected static boolean isExceptionForPlacement(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof AbstractLeavesBlock
            || block instanceof TrapdoorBlock
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.GLASS
            || block == Blocks.GLOWSTONE
            || block == Blocks.ICE
            || block == Blocks.SEA_LANTERN
            || block == Blocks.STAINED_GLASS
            || block == Blocks.LIT_PUMPKIN;
    }

    protected static boolean isExceptionForAttachment(Block block) {
        return isExceptionForPlacement(block) || block == Blocks.PISTON || block == Blocks.STICKY_PISTON || block == Blocks.PISTON_HEAD;
    }

    @Deprecated
    public boolean blocksAmbientLight(BlockState blockState) {
        return blockState.getMaterial().blocksMovement() && blockState.isCube();
    }

    @Deprecated
    public boolean isSolid(BlockState blockState) {
        return blockState.getMaterial().isSolidBlocking() && blockState.isCube() && !blockState.isSignalSource();
    }

    @Deprecated
    public boolean isViewBlocking(BlockState blockState) {
        return this.material.blocksMovement() && this.defaultState().isCube();
    }

    @Deprecated
    public boolean isCube(BlockState blockState) {
        return true;
    }

    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return !this.material.blocksMovement();
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return false;
    }

    @Deprecated
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    public boolean canBeReplaced(WorldView worldView, BlockPos blockPos) {
        return false;
    }

    protected Block setStrength(float f) {
        this.miningTime = f;
        if (this.blastResistance < f * 5.0F) {
            this.blastResistance = f * 5.0F;
        }

        return this;
    }

    protected Block setUnbreakable() {
        this.setStrength(-1.0F);
        return this;
    }

    @Deprecated
    public float getMiningTime(BlockState blockState, World world, BlockPos blockPos) {
        return this.miningTime;
    }

    protected Block setTicksRandomly(boolean bl) {
        this.ticksRandomly = bl;
        return this;
    }

    public boolean ticksRandomly() {
        return this.ticksRandomly;
    }

    public boolean hasBlockEntity() {
        return this.hasBlockEntity;
    }

    @Deprecated
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return FULL_BLOCK_SHAPE;
    }

    @Deprecated
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.SOLID;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public int getLightColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = worldView.getLightColor(blockPos, blockState.getLight());
        if (i == 0 && blockState.getBlock() instanceof SlabBlock) {
            blockPos = blockPos.down();
            blockState = worldView.getBlockState(blockPos);
            return worldView.getLightColor(blockPos, blockState.getLight());
        } else {
            return i;
        }
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        Box box = blockState.getShape(worldView, blockPos);
        switch (direction) {
            case DOWN:
                if (box.minY > 0.0) {
                    return true;
                }
                break;
            case UP:
                if (box.maxY < 1.0) {
                    return true;
                }
                break;
            case NORTH:
                if (box.minZ > 0.0) {
                    return true;
                }
                break;
            case SOUTH:
                if (box.maxZ < 1.0) {
                    return true;
                }
                break;
            case WEST:
                if (box.minX > 0.0) {
                    return true;
                }
                break;
            case EAST:
                if (box.maxX < 1.0) {
                    return true;
                }
        }

        return !worldView.getBlockState(blockPos.offset(direction)).isSolidRender();
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public Box getOutlineShape(BlockState blockState, World world, BlockPos blockPos) {
        return blockState.getShape(world, blockPos).move(blockPos);
    }

    @Deprecated
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        addCollision(blockPos, box, list, blockState.getCollisionShape(world, blockPos));
    }

    protected static void addCollision(BlockPos blockPos, Box box, List<Box> list, @Nullable Box box2) {
        if (box2 != EMPTY_BLOCK_SHAPE) {
            Box box3 = box2.move(blockPos);
            if (box.intersects(box3)) {
                list.add(box3);
            }
        }
    }

    @Deprecated
    @Nullable
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.getShape(worldView, blockPos);
    }

    @Deprecated
    public boolean isSolidRender(BlockState blockState) {
        return true;
    }

    public boolean canRayTrace(BlockState blockState, boolean bl) {
        return this.canRayTrace();
    }

    public boolean canRayTrace() {
        return true;
    }

    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        this.tick(world, blockPos, blockState, random);
    }

    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
    }

    @Deprecated
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
    }

    public int getTickRate(World world) {
        return 10;
    }

    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
    }

    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
    }

    public int getBaseDropCount(Random random) {
        return 1;
    }

    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(this);
    }

    @Deprecated
    public float getMiningSpeed(BlockState blockState, PlayerEntity playerEntity, World world, BlockPos blockPos) {
        float f = blockState.getMiningSpeed(world, blockPos);
        if (f < 0.0F) {
            return 0.0F;
        } else {
            return !playerEntity.canMineBlock(blockState)
                ? playerEntity.getMiningSpeed(blockState) / f / 100.0F
                : playerEntity.getMiningSpeed(blockState) / f / 30.0F;
        }
    }

    public final void dropItems(World world, BlockPos blockPos, BlockState blockState, int i) {
        this.dropItems(world, blockPos, blockState, 1.0F, i);
    }

    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        if (!world.isClient) {
            int j = this.getDropCount(i, world.random);

            for (int k = 0; k < j; k++) {
                if (!(world.random.nextFloat() > f)) {
                    Item item = this.getDropItem(blockState, world.random, i);
                    if (item != Items.AIR) {
                        dropItem(world, blockPos, new ItemStack(item, 1, this.getDropItemMetadata(blockState)));
                    }
                }
            }
        }
    }

    public static void dropItem(World world, BlockPos blockPos, ItemStack itemStack) {
        if (!world.isClient && !itemStack.isEmpty() && world.getGameRules().getBoolean("doTileDrops")) {
            float f = 0.5F;
            double d = world.random.nextFloat() * 0.5F + 0.25;
            double e = world.random.nextFloat() * 0.5F + 0.25;
            double g = world.random.nextFloat() * 0.5F + 0.25;
            ItemEntity itemEntity = new ItemEntity(world, blockPos.getX() + d, blockPos.getY() + e, blockPos.getZ() + g, itemStack);
            itemEntity.setDefaultPickUpDelay();
            world.addEntity(itemEntity);
        }
    }

    protected void dropXp(World world, BlockPos blockPos, int i) {
        if (!world.isClient && world.getGameRules().getBoolean("doTileDrops")) {
            while (i > 0) {
                int j = ExperienceOrbEntity.roundSize(i);
                i -= j;
                world.addEntity(new ExperienceOrbEntity(world, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, j));
            }
        }
    }

    public int getDropItemMetadata(BlockState blockState) {
        return 0;
    }

    public float getBlastResistance(Entity entity) {
        return this.blastResistance / 5.0F;
    }

    @Deprecated
    @Nullable
    public HitResult rayTrace(BlockState blockState, World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        return this.rayTrace(blockPos, vec3d, vec3d2, blockState.getShape(world, blockPos));
    }

    @Nullable
    protected HitResult rayTrace(BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2, Box box) {
        Vec3d vec3d3 = vec3d.subtract(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        Vec3d vec3d4 = vec3d2.subtract(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        HitResult hitResult = box.clip(vec3d3, vec3d4);
        return hitResult == null ? null : new HitResult(hitResult.facePos.add(blockPos.getX(), blockPos.getY(), blockPos.getZ()), hitResult.face, blockPos);
    }

    public void onExploded(World world, BlockPos blockPos, Explosion explosion) {
    }

    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return this.canBePlaced(world, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public BlockLayer getRenderLayer() {
        return BlockLayer.SOLID;
    }

    public boolean canBePlaced(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos).getBlock().material.isReplaceable();
    }

    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return false;
    }

    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
    }

    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.getStateFromMetadata(i);
    }

    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
    }

    public Vec3d applyMaterialDrag(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
        return vec3d;
    }

    @Deprecated
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return 0;
    }

    @Deprecated
    public boolean isSignalSource(BlockState blockState) {
        return false;
    }

    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
    }

    @Deprecated
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return 0;
    }

    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        playerEntity.incrementStat(Stats.blockMined(this));
        playerEntity.addFatigue(0.005F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, itemStack) > 0) {
            ItemStack itemStack2 = this.getSilkTouchDrop(blockState);
            dropItem(world, blockPos, itemStack2);
        } else {
            int i = EnchantmentHelper.getLevel(Enchantments.FORTUNE, itemStack);
            this.dropItems(world, blockPos, blockState, i);
        }
    }

    protected boolean hasSilkTouchDrops() {
        return this.defaultState().isCube() && !this.hasBlockEntity;
    }

    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        Item item = Item.byBlock(this);
        int i = 0;
        if (item.hasCustomData()) {
            i = this.getMetadataFromState(blockState);
        }

        return new ItemStack(item, 1, i);
    }

    public int getDropCount(int i, Random random) {
        return this.getBaseDropCount(random);
    }

    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
    }

    public boolean canRespawnIn() {
        return !this.material.isSolid() && !this.material.isLiquid();
    }

    public Block setKey(String string) {
        this.key = string;
        return this;
    }

    public String getName() {
        return I18n.translate(this.getTranslationKey() + ".name");
    }

    public String getTranslationKey() {
        return "tile." + this.key;
    }

    @Deprecated
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        return false;
    }

    public boolean hasStats() {
        return this.stats;
    }

    protected Block disableStats() {
        this.stats = false;
        return this;
    }

    @Deprecated
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return this.material.getPistonMoveBehavior();
    }

    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        entity.takeFallDamage(f, 1.0F);
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLightLevel(BlockState blockState) {
        return blockState.blocksAmbientLight() ? 0.2F : 1.0F;
    }

    public void beforeCollision(World world, Entity entity) {
        entity.velocityY = 0.0;
    }

    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Item.byBlock(this), 1, this.getDropItemMetadata(blockState));
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(this));
    }

    @Environment(EnvType.CLIENT)
    public CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public Block setCreativeModeTab(CreativeModeTab creativeModeTab) {
        this.creativeModeTab = creativeModeTab;
        return this;
    }

    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
    }

    public void randomPrecipitationTick(World world, BlockPos blockPos) {
    }

    public boolean acceptsImmediateTicks() {
        return true;
    }

    public boolean shouldDropItemsOnExplosion(Explosion explosion) {
        return true;
    }

    public boolean is(Block block) {
        return this == block;
    }

    public static boolean areEqual(Block block, Block block2) {
        if (block == null || block2 == null) {
            return false;
        } else {
            return block == block2 ? true : block.is(block2);
        }
    }

    @Deprecated
    public boolean isAnalogSignalSource(BlockState blockState) {
        return false;
    }

    @Deprecated
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return 0;
    }

    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this);
    }

    public StateDefinition stateDefinition() {
        return this.stateDefinition;
    }

    protected final void setDefaultState(BlockState blockState) {
        this.defaultState = blockState;
    }

    public final BlockState defaultState() {
        return this.defaultState;
    }

    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.NONE;
    }

    @Deprecated
    public Vec3d getOffset(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block.OffsetType offsetType = this.getOffsetType();
        if (offsetType == Block.OffsetType.NONE) {
            return Vec3d.ZERO;
        }

        long l = MathHelper.hashCode(blockPos.getX(), 0, blockPos.getZ());
        return new Vec3d(
            ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.5,
            offsetType == Block.OffsetType.XYZ ? ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.2 : 0.0,
            ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.5
        );
    }

    public BlockSounds getSounds() {
        return this.sounds;
    }

    @Override
    public String toString() {
        return "Block{" + REGISTRY.getKey(this) + "}";
    }

    public static void init() {
        register(0, AIR_KEY, new AirBlock().setKey("air"));
        register(1, "stone", new StoneBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("stone"));
        register(2, "grass", new GrassBlock().setStrength(0.6F).setSounds(BlockSounds.GRASS).setKey("grass"));
        register(3, "dirt", new DirtBlock().setStrength(0.5F).setSounds(BlockSounds.GRAVEL).setKey("dirt"));
        Block block = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setKey("stonebrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register(4, "cobblestone", block);
        Block block2 = new PlanksBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("wood");
        register(5, "planks", block2);
        register(6, "sapling", new SaplingBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("sapling"));
        register(
            7,
            "bedrock",
            new BedrockBlock(Material.STONE)
                .setUnbreakable()
                .setBlastResistance(6000000.0F)
                .setSounds(BlockSounds.STONE)
                .setKey("bedrock")
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(8, "flowing_water", new FlowingLiquidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats());
        register(9, "water", new LiquidSourceBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats());
        register(10, "flowing_lava", new FlowingLiquidBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).setKey("lava").disableStats());
        register(11, "lava", new LiquidSourceBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).setKey("lava").disableStats());
        register(12, "sand", new SandBlock().setStrength(0.5F).setSounds(BlockSounds.SAND).setKey("sand"));
        register(13, "gravel", new GravelBlock().setStrength(0.6F).setSounds(BlockSounds.GRAVEL).setKey("gravel"));
        register(14, "gold_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("oreGold"));
        register(15, "iron_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("oreIron"));
        register(16, "coal_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("oreCoal"));
        register(17, "log", new LogBlock().setKey("log"));
        register(18, "leaves", new LeavesBlock().setKey("leaves"));
        register(19, "sponge", new SpongeBlock().setStrength(0.6F).setSounds(BlockSounds.GRASS).setKey("sponge"));
        register(20, "glass", new GlassBlock(Material.GLASS, false).setStrength(0.3F).setSounds(BlockSounds.GLASS).setKey("glass"));
        register(21, "lapis_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("oreLapis"));
        register(
            22,
            "lapis_block",
            new Block(Material.IRON, MapColor.LAPIS)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.STONE)
                .setKey("blockLapis")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(23, "dispenser", new DispenserBlock().setStrength(3.5F).setSounds(BlockSounds.STONE).setKey("dispenser"));
        Block block3 = new SandstoneBlock().setSounds(BlockSounds.STONE).setStrength(0.8F).setKey("sandStone");
        register(24, "sandstone", block3);
        register(25, "noteblock", new NoteBlock().setSounds(BlockSounds.WOOD).setStrength(0.8F).setKey("musicBlock"));
        register(26, "bed", new BedBlock().setSounds(BlockSounds.WOOD).setStrength(0.2F).setKey("bed").disableStats());
        register(27, "golden_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL).setKey("goldenRail"));
        register(28, "detector_rail", new DetectorRailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL).setKey("detectorRail"));
        register(29, "sticky_piston", new PistonBaseBlock(true).setKey("pistonStickyBase"));
        register(30, "web", new CobwebBlock().setOpacity(1).setStrength(4.0F).setKey("web"));
        register(31, "tallgrass", new TallPlantBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("tallgrass"));
        register(32, "deadbush", new DeadBushBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("deadbush"));
        register(33, "piston", new PistonBaseBlock(false).setKey("pistonBase"));
        register(34, "piston_head", new PistonHeadBlock().setKey("pistonBase"));
        register(35, "wool", new ColoredBlock(Material.WOOL).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setKey("cloth"));
        register(36, "piston_extension", new MovingBlock());
        register(37, "yellow_flower", new YellowFlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("flower1"));
        register(38, "red_flower", new RedFlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("flower2"));
        Block block4 = new MushroomPlantBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setLight(0.125F).setKey("mushroom");
        register(39, "brown_mushroom", block4);
        Block block5 = new MushroomPlantBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("mushroom");
        register(40, "red_mushroom", block5);
        register(
            41,
            "gold_block",
            new Block(Material.IRON, MapColor.GOLD)
                .setStrength(3.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setKey("blockGold")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            42,
            "iron_block",
            new Block(Material.IRON, MapColor.IRON)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setKey("blockIron")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            43, "double_stone_slab", new DoubleStoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("stoneSlab")
        );
        register(44, "stone_slab", new SingleStoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("stoneSlab"));
        Block block6 = new Block(Material.STONE, MapColor.RED)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setKey("brick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register(45, "brick_block", block6);
        register(46, "tnt", new TntBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("tnt"));
        register(47, "bookshelf", new BookshelfBlock().setStrength(1.5F).setSounds(BlockSounds.WOOD).setKey("bookshelf"));
        register(
            48,
            "mossy_cobblestone",
            new Block(Material.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setKey("stoneMoss")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(49, "obsidian", new ObsidianBlock().setStrength(50.0F).setBlastResistance(2000.0F).setSounds(BlockSounds.STONE).setKey("obsidian"));
        register(50, "torch", new TorchBlock().setStrength(0.0F).setLight(0.9375F).setSounds(BlockSounds.WOOD).setKey("torch"));
        register(51, "fire", new FireBlock().setStrength(0.0F).setLight(1.0F).setSounds(BlockSounds.CLOTH).setKey("fire").disableStats());
        register(52, "mob_spawner", new MobSpawnerBlock().setStrength(5.0F).setSounds(BlockSounds.METAL).setKey("mobSpawner").disableStats());
        register(53, "oak_stairs", new StairsBlock(block2.defaultState().set(PlanksBlock.VARIANT, PlanksBlock.Variant.OAK)).setKey("stairsWood"));
        register(54, "chest", new ChestBlock(ChestBlock.Type.BASIC).setStrength(2.5F).setSounds(BlockSounds.WOOD).setKey("chest"));
        register(55, "redstone_wire", new RedstoneWireBlock().setStrength(0.0F).setSounds(BlockSounds.STONE).setKey("redstoneDust").disableStats());
        register(56, "diamond_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("oreDiamond"));
        register(
            57,
            "diamond_block",
            new Block(Material.IRON, MapColor.DIAMOND)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setKey("blockDiamond")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(58, "crafting_table", new CraftingTableBlock().setStrength(2.5F).setSounds(BlockSounds.WOOD).setKey("workbench"));
        register(59, "wheat", new WheatBlock().setKey("crops"));
        Block block7 = new FarmlandBlock().setStrength(0.6F).setSounds(BlockSounds.GRAVEL).setKey("farmland");
        register(60, "farmland", block7);
        register(
            61,
            "furnace",
            new FurnaceBlock(false).setStrength(3.5F).setSounds(BlockSounds.STONE).setKey("furnace").setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(62, "lit_furnace", new FurnaceBlock(true).setStrength(3.5F).setSounds(BlockSounds.STONE).setLight(0.875F).setKey("furnace"));
        register(63, "standing_sign", new StandingSignBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).setKey("sign").disableStats());
        register(64, "wooden_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).setKey("doorOak").disableStats());
        register(65, "ladder", new LadderBlock().setStrength(0.4F).setSounds(BlockSounds.LADDER).setKey("ladder"));
        register(66, "rail", new RailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL).setKey("rail"));
        register(67, "stone_stairs", new StairsBlock(block.defaultState()).setKey("stairsStone"));
        register(68, "wall_sign", new WallSignBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).setKey("sign").disableStats());
        register(69, "lever", new LeverBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD).setKey("lever"));
        register(
            70,
            "stone_pressure_plate",
            new PressurePlateBlock(Material.STONE, PressurePlateBlock.ActivationRule.MOBS)
                .setStrength(0.5F)
                .setSounds(BlockSounds.STONE)
                .setKey("pressurePlateStone")
        );
        register(71, "iron_door", new DoorBlock(Material.IRON).setStrength(5.0F).setSounds(BlockSounds.METAL).setKey("doorIron").disableStats());
        register(
            72,
            "wooden_pressure_plate",
            new PressurePlateBlock(Material.WOOD, PressurePlateBlock.ActivationRule.EVERYTHING)
                .setStrength(0.5F)
                .setSounds(BlockSounds.WOOD)
                .setKey("pressurePlateWood")
        );
        register(
            73,
            "redstone_ore",
            new RedstoneOreBlock(false)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.STONE)
                .setKey("oreRedstone")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            74,
            "lit_redstone_ore",
            new RedstoneOreBlock(true).setLight(0.625F).setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("oreRedstone")
        );
        register(75, "unlit_redstone_torch", new RedstoneTorchBlock(false).setStrength(0.0F).setSounds(BlockSounds.WOOD).setKey("notGate"));
        register(
            76,
            "redstone_torch",
            new RedstoneTorchBlock(true)
                .setStrength(0.0F)
                .setLight(0.5F)
                .setSounds(BlockSounds.WOOD)
                .setKey("notGate")
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register(77, "stone_button", new StoneButtonBlock().setStrength(0.5F).setSounds(BlockSounds.STONE).setKey("button"));
        register(78, "snow_layer", new SnowLayerBlock().setStrength(0.1F).setSounds(BlockSounds.SNOW).setKey("snow").setOpacity(0));
        register(79, "ice", new IceBlock().setStrength(0.5F).setOpacity(3).setSounds(BlockSounds.GLASS).setKey("ice"));
        register(80, "snow", new SnowBlock().setStrength(0.2F).setSounds(BlockSounds.SNOW).setKey("snow"));
        register(81, "cactus", new CactusBlock().setStrength(0.4F).setSounds(BlockSounds.CLOTH).setKey("cactus"));
        register(82, "clay", new ClayBlock().setStrength(0.6F).setSounds(BlockSounds.GRAVEL).setKey("clay"));
        register(83, "reeds", new SugarCaneBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("reeds").disableStats());
        register(84, "jukebox", new JukeboxBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("jukebox"));
        register(
            85,
            "fence",
            new FenceBlock(Material.WOOD, PlanksBlock.Variant.OAK.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setKey("fence")
        );
        Block block8 = new PumpkinBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).setKey("pumpkin");
        register(86, "pumpkin", block8);
        register(87, "netherrack", new NetherrackBlock().setStrength(0.4F).setSounds(BlockSounds.STONE).setKey("hellrock"));
        register(88, "soul_sand", new SoulSandBlock().setStrength(0.5F).setSounds(BlockSounds.SAND).setKey("hellsand"));
        register(89, "glowstone", new GlowstoneBlock(Material.GLASS).setStrength(0.3F).setSounds(BlockSounds.GLASS).setLight(1.0F).setKey("lightgem"));
        register(90, "portal", new PortalBlock().setStrength(-1.0F).setSounds(BlockSounds.GLASS).setLight(0.75F).setKey("portal"));
        register(91, "lit_pumpkin", new PumpkinBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).setLight(1.0F).setKey("litpumpkin"));
        register(92, "cake", new CakeBlock().setStrength(0.5F).setSounds(BlockSounds.CLOTH).setKey("cake").disableStats());
        register(93, "unpowered_repeater", new RepeaterBlock(false).setStrength(0.0F).setSounds(BlockSounds.WOOD).setKey("diode").disableStats());
        register(94, "powered_repeater", new RepeaterBlock(true).setStrength(0.0F).setSounds(BlockSounds.WOOD).setKey("diode").disableStats());
        register(95, "stained_glass", new StainedGlassBlock(Material.GLASS).setStrength(0.3F).setSounds(BlockSounds.GLASS).setKey("stainedGlass"));
        register(96, "trapdoor", new TrapdoorBlock(Material.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).setKey("trapdoor").disableStats());
        register(97, "monster_egg", new InfestedBlock().setStrength(0.75F).setKey("monsterStoneEgg"));
        Block block9 = new StonebrickBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("stonebricksmooth");
        register(98, "stonebrick", block9);
        register(
            99,
            "brown_mushroom_block",
            new MushroomBlock(Material.WOOD, MapColor.DIRT, block4).setStrength(0.2F).setSounds(BlockSounds.WOOD).setKey("mushroom")
        );
        register(
            100, "red_mushroom_block", new MushroomBlock(Material.WOOD, MapColor.RED, block5).setStrength(0.2F).setSounds(BlockSounds.WOOD).setKey("mushroom")
        );
        register(
            101, "iron_bars", new PaneBlock(Material.IRON, true).setStrength(5.0F).setBlastResistance(10.0F).setSounds(BlockSounds.METAL).setKey("fenceIron")
        );
        register(102, "glass_pane", new PaneBlock(Material.GLASS, false).setStrength(0.3F).setSounds(BlockSounds.GLASS).setKey("thinGlass"));
        Block block10 = new MelonBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).setKey("melon");
        register(103, "melon_block", block10);
        register(104, "pumpkin_stem", new StemBlock(block8).setStrength(0.0F).setSounds(BlockSounds.WOOD).setKey("pumpkinStem"));
        register(105, "melon_stem", new StemBlock(block10).setStrength(0.0F).setSounds(BlockSounds.WOOD).setKey("pumpkinStem"));
        register(106, "vine", new VineBlock().setStrength(0.2F).setSounds(BlockSounds.GRASS).setKey("vine"));
        register(
            107,
            "fence_gate",
            new FenceGateBlock(PlanksBlock.Variant.OAK).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("fenceGate")
        );
        register(108, "brick_stairs", new StairsBlock(block6.defaultState()).setKey("stairsBrick"));
        register(
            109,
            "stone_brick_stairs",
            new StairsBlock(block9.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock.Variant.DEFAULT)).setKey("stairsStoneBrickSmooth")
        );
        register(110, "mycelium", new MyceliumBlock().setStrength(0.6F).setSounds(BlockSounds.GRASS).setKey("mycel"));
        register(111, "waterlily", new LilyPadBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setKey("waterlily"));
        Block block11 = new NetherBrickBlock()
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setKey("netherBrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register(112, "nether_brick", block11);
        register(
            113,
            "nether_brick_fence",
            new FenceBlock(Material.STONE, MapColor.NETHER).setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("netherFence")
        );
        register(114, "nether_brick_stairs", new StairsBlock(block11.defaultState()).setKey("stairsNetherBrick"));
        register(115, "nether_wart", new NetherWartBlock().setKey("netherStalk"));
        register(116, "enchanting_table", new EnchantingTableBlock().setStrength(5.0F).setBlastResistance(2000.0F).setKey("enchantmentTable"));
        register(117, "brewing_stand", new BrewingStandBlock().setStrength(0.5F).setLight(0.125F).setKey("brewingStand"));
        register(118, "cauldron", new CauldronBlock().setStrength(2.0F).setKey("cauldron"));
        register(119, "end_portal", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F));
        register(
            120,
            "end_portal_frame",
            new EndPortalFrameBlock()
                .setSounds(BlockSounds.GLASS)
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
                .setSounds(BlockSounds.STONE)
                .setKey("whiteStone")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            122,
            "dragon_egg",
            new DragonEggBlock().setStrength(3.0F).setBlastResistance(15.0F).setSounds(BlockSounds.STONE).setLight(0.125F).setKey("dragonEgg")
        );
        register(
            123,
            "redstone_lamp",
            new RedstoneLampBlock(false).setStrength(0.3F).setSounds(BlockSounds.GLASS).setKey("redstoneLight").setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register(124, "lit_redstone_lamp", new RedstoneLampBlock(true).setStrength(0.3F).setSounds(BlockSounds.GLASS).setKey("redstoneLight"));
        register(
            125, "double_wooden_slab", new DoubleWoodenSlabBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("woodSlab")
        );
        register(126, "wooden_slab", new SingleWoodenSlabBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("woodSlab"));
        register(127, "cocoa", new CocoaBlock().setStrength(0.2F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("cocoa"));
        register(128, "sandstone_stairs", new StairsBlock(block3.defaultState().set(SandstoneBlock.TYPE, SandstoneBlock.Type.SMOOTH)).setKey("stairsSandStone"));
        register(129, "emerald_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("oreEmerald"));
        register(
            130,
            "ender_chest",
            new EnderChestBlock().setStrength(22.5F).setBlastResistance(1000.0F).setSounds(BlockSounds.STONE).setKey("enderChest").setLight(0.5F)
        );
        register(131, "tripwire_hook", new TripwireHookBlock().setKey("tripWireSource"));
        register(132, "tripwire", new TripwireBlock().setKey("tripWire"));
        register(
            133,
            "emerald_block",
            new Block(Material.IRON, MapColor.EMERALD)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setKey("blockEmerald")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(134, "spruce_stairs", new StairsBlock(block2.defaultState().set(PlanksBlock.VARIANT, PlanksBlock.Variant.SPRUCE)).setKey("stairsWoodSpruce"));
        register(135, "birch_stairs", new StairsBlock(block2.defaultState().set(PlanksBlock.VARIANT, PlanksBlock.Variant.BIRCH)).setKey("stairsWoodBirch"));
        register(136, "jungle_stairs", new StairsBlock(block2.defaultState().set(PlanksBlock.VARIANT, PlanksBlock.Variant.JUNGLE)).setKey("stairsWoodJungle"));
        register(137, "command_block", new CommandBlock(MapColor.BROWN).setUnbreakable().setBlastResistance(6000000.0F).setKey("commandBlock"));
        register(138, "beacon", new BeaconBlock().setKey("beacon").setLight(1.0F));
        register(139, "cobblestone_wall", new WallBlock(block).setKey("cobbleWall"));
        register(140, "flower_pot", new FlowerPotBlock().setStrength(0.0F).setSounds(BlockSounds.STONE).setKey("flowerPot"));
        register(141, "carrots", new CarrotsBlock().setKey("carrots"));
        register(142, "potatoes", new PotatoesBlock().setKey("potatoes"));
        register(143, "wooden_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD).setKey("button"));
        register(144, "skull", new SkullBlock().setStrength(1.0F).setSounds(BlockSounds.STONE).setKey("skull"));
        register(145, "anvil", new AnvilBlock().setStrength(5.0F).setSounds(BlockSounds.ANVIL).setBlastResistance(2000.0F).setKey("anvil"));
        register(146, "trapped_chest", new ChestBlock(ChestBlock.Type.TRAP).setStrength(2.5F).setSounds(BlockSounds.WOOD).setKey("chestTrap"));
        register(
            147,
            "light_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 15, MapColor.GOLD).setStrength(0.5F).setSounds(BlockSounds.WOOD).setKey("weightedPlate_light")
        );
        register(
            148,
            "heavy_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 150).setStrength(0.5F).setSounds(BlockSounds.WOOD).setKey("weightedPlate_heavy")
        );
        register(149, "unpowered_comparator", new ComparatorBlock(false).setStrength(0.0F).setSounds(BlockSounds.WOOD).setKey("comparator").disableStats());
        register(
            150,
            "powered_comparator",
            new ComparatorBlock(true).setStrength(0.0F).setLight(0.625F).setSounds(BlockSounds.WOOD).setKey("comparator").disableStats()
        );
        register(151, "daylight_detector", new DaylightDetectorBlock(false));
        register(
            152,
            "redstone_block",
            new RedstoneBlock(Material.IRON, MapColor.LAVA)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setKey("blockRedstone")
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register(
            153, "quartz_ore", new OreBlock(MapColor.NETHER).setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE).setKey("netherquartz")
        );
        register(154, "hopper", new HopperBlock().setStrength(3.0F).setBlastResistance(8.0F).setSounds(BlockSounds.METAL).setKey("hopper"));
        Block block12 = new QuartzBlock().setSounds(BlockSounds.STONE).setStrength(0.8F).setKey("quartzBlock");
        register(155, "quartz_block", block12);
        register(156, "quartz_stairs", new StairsBlock(block12.defaultState().set(QuartzBlock.VARIANT, QuartzBlock.Variant.DEFAULT)).setKey("stairsQuartz"));
        register(157, "activator_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL).setKey("activatorRail"));
        register(158, "dropper", new DropperBlock().setStrength(3.5F).setSounds(BlockSounds.STONE).setKey("dropper"));
        register(
            159,
            "stained_hardened_clay",
            new StainedHardenedClayBlock().setStrength(1.25F).setBlastResistance(7.0F).setSounds(BlockSounds.STONE).setKey("clayHardenedStained")
        );
        register(160, "stained_glass_pane", new StainedGlassPaneBlock().setStrength(0.3F).setSounds(BlockSounds.GLASS).setKey("thinStainedGlass"));
        register(161, "leaves2", new Leaves2Block().setKey("leaves"));
        register(162, "log2", new Log2Block().setKey("log"));
        register(163, "acacia_stairs", new StairsBlock(block2.defaultState().set(PlanksBlock.VARIANT, PlanksBlock.Variant.ACACIA)).setKey("stairsWoodAcacia"));
        register(
            164, "dark_oak_stairs", new StairsBlock(block2.defaultState().set(PlanksBlock.VARIANT, PlanksBlock.Variant.DARK_OAK)).setKey("stairsWoodDarkOak")
        );
        register(165, "slime", new SlimeBlock().setKey("slime").setSounds(BlockSounds.SLIME));
        register(166, "barrier", new BarrierBlock().setKey("barrier"));
        register(167, "iron_trapdoor", new TrapdoorBlock(Material.IRON).setStrength(5.0F).setSounds(BlockSounds.METAL).setKey("ironTrapdoor").disableStats());
        register(168, "prismarine", new PrismarineBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("prismarine"));
        register(169, "sea_lantern", new SeaLanternBlock(Material.GLASS).setStrength(0.3F).setSounds(BlockSounds.GLASS).setLight(1.0F).setKey("seaLantern"));
        register(
            170,
            "hay_block",
            new HayBlock().setStrength(0.5F).setSounds(BlockSounds.GRASS).setKey("hayBlock").setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(171, "carpet", new CarpetBlock().setStrength(0.1F).setSounds(BlockSounds.CLOTH).setKey("woolCarpet").setOpacity(0));
        register(172, "hardened_clay", new HardenedClayBlock().setStrength(1.25F).setBlastResistance(7.0F).setSounds(BlockSounds.STONE).setKey("clayHardened"));
        register(
            173,
            "coal_block",
            new Block(Material.STONE, MapColor.BLACK)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setKey("blockCoal")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(174, "packed_ice", new PackedIceBlock().setStrength(0.5F).setSounds(BlockSounds.GLASS).setKey("icePacked"));
        register(175, "double_plant", new DoublePlantBlock());
        register(176, "standing_banner", new BannerBlock.Standing().setStrength(1.0F).setSounds(BlockSounds.WOOD).setKey("banner").disableStats());
        register(177, "wall_banner", new BannerBlock.Wall().setStrength(1.0F).setSounds(BlockSounds.WOOD).setKey("banner").disableStats());
        register(178, "daylight_detector_inverted", new DaylightDetectorBlock(true));
        Block block13 = new RedSandstoneBlock().setSounds(BlockSounds.STONE).setStrength(0.8F).setKey("redSandStone");
        register(179, "red_sandstone", block13);
        register(
            180,
            "red_sandstone_stairs",
            new StairsBlock(block13.defaultState().set(RedSandstoneBlock.TYPE, RedSandstoneBlock.Type.SMOOTH)).setKey("stairsRedSandStone")
        );
        register(
            181,
            "double_stone_slab2",
            new DoubleRedSandstoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("stoneSlab2")
        );
        register(
            182, "stone_slab2", new SingleRedSandstoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("stoneSlab2")
        );
        register(
            183,
            "spruce_fence_gate",
            new FenceGateBlock(PlanksBlock.Variant.SPRUCE).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("spruceFenceGate")
        );
        register(
            184,
            "birch_fence_gate",
            new FenceGateBlock(PlanksBlock.Variant.BIRCH).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("birchFenceGate")
        );
        register(
            185,
            "jungle_fence_gate",
            new FenceGateBlock(PlanksBlock.Variant.JUNGLE).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("jungleFenceGate")
        );
        register(
            186,
            "dark_oak_fence_gate",
            new FenceGateBlock(PlanksBlock.Variant.DARK_OAK).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("darkOakFenceGate")
        );
        register(
            187,
            "acacia_fence_gate",
            new FenceGateBlock(PlanksBlock.Variant.ACACIA).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD).setKey("acaciaFenceGate")
        );
        register(
            188,
            "spruce_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.Variant.SPRUCE.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setKey("spruceFence")
        );
        register(
            189,
            "birch_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.Variant.BIRCH.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setKey("birchFence")
        );
        register(
            190,
            "jungle_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.Variant.JUNGLE.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setKey("jungleFence")
        );
        register(
            191,
            "dark_oak_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.Variant.DARK_OAK.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setKey("darkOakFence")
        );
        register(
            192,
            "acacia_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.Variant.ACACIA.getColor())
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setKey("acaciaFence")
        );
        register(193, "spruce_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).setKey("doorSpruce").disableStats());
        register(194, "birch_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).setKey("doorBirch").disableStats());
        register(195, "jungle_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).setKey("doorJungle").disableStats());
        register(196, "acacia_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).setKey("doorAcacia").disableStats());
        register(197, "dark_oak_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).setKey("doorDarkOak").disableStats());
        register(198, "end_rod", new EndRodBlock().setStrength(0.0F).setLight(0.9375F).setSounds(BlockSounds.WOOD).setKey("endRod"));
        register(199, "chorus_plant", new ChorusPlantBlock().setStrength(0.4F).setSounds(BlockSounds.WOOD).setKey("chorusPlant"));
        register(200, "chorus_flower", new ChorusFlowerBlock().setStrength(0.4F).setSounds(BlockSounds.WOOD).setKey("chorusFlower"));
        Block block14 = new Block(Material.STONE, MapColor.MAGENTA)
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
            .setKey("purpurBlock");
        register(201, "purpur_block", block14);
        register(
            202,
            "purpur_pillar",
            new AxisBlock(Material.STONE, MapColor.MAGENTA)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setKey("purpurPillar")
        );
        register(203, "purpur_stairs", new StairsBlock(block14.defaultState()).setKey("stairsPurpur"));
        register(
            204,
            "purpur_double_slab",
            new PurpurSlabBlock.Double().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("purpurSlab")
        );
        register(205, "purpur_slab", new PurpurSlabBlock.Single().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setKey("purpurSlab"));
        register(
            206,
            "end_bricks",
            new Block(Material.STONE, MapColor.SAND)
                .setSounds(BlockSounds.STONE)
                .setStrength(0.8F)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setKey("endBricks")
        );
        register(207, "beetroots", new BeetrootsBlock().setKey("beetroots"));
        Block block15 = new GrassPathBlock().setStrength(0.65F).setSounds(BlockSounds.GRASS).setKey("grassPath").disableStats();
        register(208, "grass_path", block15);
        register(209, "end_gateway", new EndGatewayBlock(Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F));
        register(
            210, "repeating_command_block", new CommandBlock(MapColor.PURPLE).setUnbreakable().setBlastResistance(6000000.0F).setKey("repeatingCommandBlock")
        );
        register(211, "chain_command_block", new CommandBlock(MapColor.GREEN).setUnbreakable().setBlastResistance(6000000.0F).setKey("chainCommandBlock"));
        register(212, "frosted_ice", new FrostedIceBlock().setStrength(0.5F).setOpacity(3).setSounds(BlockSounds.GLASS).setKey("frostedIce"));
        register(213, "magma", new MagmaBlock().setStrength(0.5F).setSounds(BlockSounds.STONE).setKey("magma"));
        register(
            214,
            "nether_wart_block",
            new Block(Material.GRASS, MapColor.RED)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .setKey("netherWartBlock")
        );
        register(
            215,
            "red_nether_brick",
            new NetherBrickBlock()
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setKey("redNetherBrick")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(216, "bone_block", new BoneBlock().setKey("boneBlock"));
        register(217, "structure_void", new StructureVoidBlock().setKey("structureVoid"));
        register(218, "observer", new ObserverBlock().setStrength(3.0F).setKey("observer"));
        register(219, "white_shulker_box", new ShulkerBoxBlock(DyeColor.WHITE).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxWhite"));
        register(220, "orange_shulker_box", new ShulkerBoxBlock(DyeColor.ORANGE).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxOrange"));
        register(221, "magenta_shulker_box", new ShulkerBoxBlock(DyeColor.MAGENTA).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxMagenta"));
        register(
            222,
            "light_blue_shulker_box",
            new ShulkerBoxBlock(DyeColor.LIGHT_BLUE).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxLightBlue")
        );
        register(223, "yellow_shulker_box", new ShulkerBoxBlock(DyeColor.YELLOW).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxYellow"));
        register(224, "lime_shulker_box", new ShulkerBoxBlock(DyeColor.LIME).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxLime"));
        register(225, "pink_shulker_box", new ShulkerBoxBlock(DyeColor.PINK).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxPink"));
        register(226, "gray_shulker_box", new ShulkerBoxBlock(DyeColor.GRAY).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxGray"));
        register(227, "silver_shulker_box", new ShulkerBoxBlock(DyeColor.SILVER).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxSilver"));
        register(228, "cyan_shulker_box", new ShulkerBoxBlock(DyeColor.CYAN).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxCyan"));
        register(229, "purple_shulker_box", new ShulkerBoxBlock(DyeColor.PURPLE).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxPurple"));
        register(230, "blue_shulker_box", new ShulkerBoxBlock(DyeColor.BLUE).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxBlue"));
        register(231, "brown_shulker_box", new ShulkerBoxBlock(DyeColor.BROWN).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxBrown"));
        register(232, "green_shulker_box", new ShulkerBoxBlock(DyeColor.GREEN).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxGreen"));
        register(233, "red_shulker_box", new ShulkerBoxBlock(DyeColor.RED).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxRed"));
        register(234, "black_shulker_box", new ShulkerBoxBlock(DyeColor.BLACK).setStrength(2.0F).setSounds(BlockSounds.STONE).setKey("shulkerBoxBlack"));
        register(235, "white_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.WHITE));
        register(236, "orange_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.ORANGE));
        register(237, "magenta_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.MAGENTA));
        register(238, "light_blue_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.LIGHT_BLUE));
        register(239, "yellow_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.YELLOW));
        register(240, "lime_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.LIME));
        register(241, "pink_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.PINK));
        register(242, "gray_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.GRAY));
        register(243, "silver_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.SILVER));
        register(244, "cyan_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.CYAN));
        register(245, "purple_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.PURPLE));
        register(246, "blue_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.BLUE));
        register(247, "brown_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.BROWN));
        register(248, "green_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.GREEN));
        register(249, "red_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.RED));
        register(250, "black_glazed_terracotta", new GlazedTerracottaBlock(DyeColor.BLACK));
        register(251, "concrete", new ColoredBlock(Material.STONE).setStrength(1.8F).setSounds(BlockSounds.STONE).setKey("concrete"));
        register(252, "concrete_powder", new ConcretePowderBlock().setStrength(0.5F).setSounds(BlockSounds.SAND).setKey("concretePowder"));
        register(255, "structure_block", new StructureBlock().setUnbreakable().setBlastResistance(6000000.0F).setKey("structureBlock"));
        REGISTRY.validate();

        for (Block block16 : REGISTRY) {
            if (block16.material == Material.AIR) {
                block16.useNeighborLight = false;
            } else {
                boolean bl = false;
                boolean bl2 = block16 instanceof StairsBlock;
                boolean bl3 = block16 instanceof SlabBlock;
                boolean bl4 = block16 == block7 || block16 == block15;
                boolean bl5 = block16.isTranslucent;
                boolean bl6 = block16.opacity == 0;
                if (bl2 || bl3 || bl4 || bl5 || bl6) {
                    bl = true;
                }

                block16.useNeighborLight = bl;
            }
        }

        Set<Block> set = Sets.newHashSet(REGISTRY.get(new Identifier("tripwire")));

        for (Block block17 : REGISTRY) {
            if (set.contains(block17)) {
                for (int i = 0; i < 15; i++) {
                    int j = REGISTRY.getId(block17) << 4 | i;
                    STATE_REGISTRY.put(block17.getStateFromMetadata(i), j);
                }
            } else {
                for (BlockState blockState : block17.stateDefinition().all()) {
                    int k = REGISTRY.getId(block17) << 4 | block17.getMetadataFromState(blockState);
                    STATE_REGISTRY.put(blockState, k);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
    }

    private static void register(int i, Identifier identifier, Block block) {
        REGISTRY.register(i, identifier, block);
    }

    private static void register(int i, String string, Block block) {
        register(i, new Identifier(string), block);
    }

    public enum OffsetType {
        NONE,
        XZ,
        XYZ;
    }
}

