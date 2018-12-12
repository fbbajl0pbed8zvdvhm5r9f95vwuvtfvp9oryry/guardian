package net.minecraft.block.entity;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.EndGatewayConfiguration;
import net.minecraft.world.gen.feature.Feature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EndGatewayBlockEntity extends EndPortalBlockEntity implements Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    private long age;
    private int teleportCooldown;
    private BlockPos exitPos;
    private boolean exactTeleport;

    public EndGatewayBlockEntity() {
        super(BlockEntityType.END_GATEWAY);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putLong("Age", this.age);
        if (this.exitPos != null) {
            nbtCompound.put("ExitPortal", NbtUtils.writeBlockPos(this.exitPos));
        }

        if (this.exactTeleport) {
            nbtCompound.putBoolean("ExactTeleport", this.exactTeleport);
        }

        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.age = nbtCompound.getLong("Age");
        if (nbtCompound.contains("ExitPortal", 10)) {
            this.exitPos = NbtUtils.readBlockPos(nbtCompound.getCompound("ExitPortal"));
        }

        this.exactTeleport = nbtCompound.getBoolean("ExactTeleport");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public double getSquaredViewDistance() {
        return 65536.0;
    }

    @Override
    public void tick() {
        boolean bl = this.isSpawning();
        boolean bl2 = this.isOnCooldown();
        this.age++;
        if (bl2) {
            this.teleportCooldown--;
        } else if (!this.world.isClient) {
            List<Entity> list = this.world.getEntities(Entity.class, new Box(this.getPos()));
            if (!list.isEmpty()) {
                this.teleport(list.get(0));
            }

            if (this.age % 2400L == 0L) {
                this.startCooldown();
            }
        }

        if (bl != this.isSpawning() || bl2 != this.isOnCooldown()) {
            this.markDirty();
        }
    }

    public boolean isSpawning() {
        return this.age < 200L;
    }

    public boolean isOnCooldown() {
        return this.teleportCooldown > 0;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 8, this.toNbt());
    }

    @Environment(EnvType.CLIENT)
    public float getSpawningBeamHeight(float f) {
        return MathHelper.clamp(((float)this.age + f) / 200.0F, 0.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public float getCooldownBeamHeight(float f) {
        return 1.0F - MathHelper.clamp((this.teleportCooldown - f) / 40.0F, 0.0F, 1.0F);
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    public void startCooldown() {
        if (!this.world.isClient) {
            this.teleportCooldown = 40;
            this.world.addBlockEvent(this.getPos(), this.getBlockState().getBlock(), 1, 0);
            this.markDirty();
        }
    }

    @Override
    public boolean doEvent(int i, int j) {
        if (i == 1) {
            this.teleportCooldown = 40;
            return true;
        } else {
            return super.doEvent(i, j);
        }
    }

    public void teleport(Entity entity) {
        if (!this.world.isClient && !this.isOnCooldown()) {
            this.teleportCooldown = 100;
            if (this.exitPos == null && this.world.dimension instanceof TheEndDimension) {
                this.findExitPortal();
            }

            if (this.exitPos != null) {
                BlockPos blockPos = this.exactTeleport ? this.exitPos : this.findExitPos();
                entity.teleport(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
            }

            this.startCooldown();
        }
    }

    private BlockPos findExitPos() {
        BlockPos blockPos = findExitPos(this.world, this.exitPos, 5, false);
        LOGGER.debug("Best exit position for portal at {} is {}", this.exitPos, blockPos);
        return blockPos.up();
    }

    private void findExitPortal() {
        Vec3d vec3d = new Vec3d(this.getPos().getX(), 0.0, this.getPos().getZ()).normalize();
        Vec3d vec3d2 = vec3d.scale(1024.0);

        for (int i = 16; getChunk(this.world, vec3d2).getHighestSectionOffset() > 0 && i-- > 0; vec3d2 = vec3d2.add(vec3d.scale(-16.0))) {
            LOGGER.debug("Skipping backwards past nonempty chunk at {}", vec3d2);
        }

        for (int var5 = 16; getChunk(this.world, vec3d2).getHighestSectionOffset() == 0 && var5-- > 0; vec3d2 = vec3d2.add(vec3d.scale(16.0))) {
            LOGGER.debug("Skipping forward past empty chunk at {}", vec3d2);
        }

        LOGGER.debug("Found chunk at {}", vec3d2);
        WorldChunk worldChunk = getChunk(this.world, vec3d2);
        this.exitPos = findValidExitPos(worldChunk);
        if (this.exitPos == null) {
            this.exitPos = new BlockPos(vec3d2.x + 0.5, 75.0, vec3d2.z + 0.5);
            LOGGER.debug("Failed to find suitable block, settling on {}", this.exitPos);
            Feature.END_PILLAR
                .place(
                    this.world,
                    (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)this.world.getChunkSource().getGenerator(),
                    new Random(this.exitPos.toLong()),
                    this.exitPos,
                    Configuration.NONE
                );
        } else {
            LOGGER.debug("Found block at {}", this.exitPos);
        }

        this.exitPos = findExitPos(this.world, this.exitPos, 16, true);
        LOGGER.debug("Creating portal at {}", this.exitPos);
        this.exitPos = this.exitPos.up(10);
        this.placeExitPortal(this.exitPos);
        this.markDirty();
    }

    private static BlockPos findExitPos(BlockView blockView, BlockPos blockPos, int i, boolean bl) {
        BlockPos blockPos2 = null;

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                if (j != 0 || k != 0 || bl) {
                    for (int l = 255; l > (blockPos2 == null ? 0 : blockPos2.getY()); l--) {
                        BlockPos blockPos3 = new BlockPos(blockPos.getX() + j, l, blockPos.getZ() + k);
                        BlockState blockState = blockView.getBlockState(blockPos3);
                        if (blockState.blocksAmbientLight(blockView, blockPos3) && (bl || blockState.getBlock() != Blocks.BEDROCK)) {
                            blockPos2 = blockPos3;
                            break;
                        }
                    }
                }
            }
        }

        return blockPos2 == null ? blockPos : blockPos2;
    }

    private static WorldChunk getChunk(World world, Vec3d vec3d) {
        return world.m_27928573(MathHelper.floor(vec3d.x / 16.0), MathHelper.floor(vec3d.z / 16.0));
    }

    @Nullable
    private static BlockPos findValidExitPos(WorldChunk worldChunk) {
        ChunkPos chunkPos = worldChunk.getPos();
        BlockPos blockPos = new BlockPos(chunkPos.getMinBlockPosX(), 30, chunkPos.getMinBlockPosZ());
        int i = worldChunk.getHighestSectionOffset() + 16 - 1;
        BlockPos blockPos2 = new BlockPos(chunkPos.getMaxBlockPosX(), i, chunkPos.getMaxBlockPosZ());
        BlockPos blockPos3 = null;
        double d = 0.0;

        for (BlockPos blockPos4 : BlockPos.iterateRegion(blockPos, blockPos2)) {
            BlockState blockState = worldChunk.getBlockState(blockPos4);
            BlockPos blockPos5 = blockPos4.up();
            BlockPos blockPos6 = blockPos4.up(2);
            if (blockState.getBlock() == Blocks.END_STONE
                && !worldChunk.getBlockState(blockPos5).blocksAmbientLight(worldChunk, blockPos5)
                && !worldChunk.getBlockState(blockPos6).blocksAmbientLight(worldChunk, blockPos6)) {
                double e = blockPos4.squaredDistanceToCenter(0.0, 0.0, 0.0);
                if (blockPos3 == null || e < d) {
                    blockPos3 = blockPos4;
                    d = e;
                }
            }
        }

        return blockPos3;
    }

    private void placeExitPortal(BlockPos blockPos) {
        Feature.END_GATEWAY
            .place(
                this.world,
                (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)this.world.getChunkSource().getGenerator(),
                new Random(),
                blockPos,
                new EndGatewayConfiguration(false)
            );
        BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
        if (blockEntity instanceof EndGatewayBlockEntity) {
            EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)blockEntity;
            endGatewayBlockEntity.exitPos = new BlockPos(this.getPos());
            endGatewayBlockEntity.markDirty();
        } else {
            LOGGER.warn("Couldn't save exit portal at {}", blockPos);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(Direction direction) {
        return Block.shouldRender(this.getBlockState(), this.world, this.getPos(), direction);
    }

    @Environment(EnvType.CLIENT)
    public int getParticleCount() {
        int i = 0;

        for (Direction direction : Direction.values()) {
            i += this.shouldRenderFace(direction) ? 1 : 0;
        }

        return i;
    }

    public void setExitPos(BlockPos blockPos) {
        this.exactTeleport = true;
        this.exitPos = blockPos;
    }
}

