package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.Lists;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryReadOps;
import net.minecraft.resources.RegistryWriteOps;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.feature.structures.JigsawJunction;
import net.minecraft.world.level.levelgen.feature.structures.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PoolElementStructurePiece extends StructurePiece {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final StructurePoolElement element;
    protected BlockPos position;
    private final int groundLevelDelta;
    protected final Rotation rotation;
    private final List<JigsawJunction> junctions = Lists.newArrayList();
    private final StructureManager structureManager;

    public PoolElementStructurePiece(
        StructureManager structureManager, StructurePoolElement element, BlockPos position, int groundLevelDelta, Rotation rotation, BoundingBox box
    ) {
        super(StructurePieceType.JIGSAW, 0, box);
        this.structureManager = structureManager;
        this.element = element;
        this.position = position;
        this.groundLevelDelta = groundLevelDelta;
        this.rotation = rotation;
    }

    public PoolElementStructurePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(StructurePieceType.JIGSAW, tag);
        this.structureManager = context.structureManager();
        this.position = new BlockPos(tag.getInt("PosX"), tag.getInt("PosY"), tag.getInt("PosZ"));
        this.groundLevelDelta = tag.getInt("ground_level_delta");
        RegistryReadOps<Tag> registryReadOps = RegistryReadOps.create(NbtOps.INSTANCE, context.resourceManager(), context.registryAccess());
        this.element = StructurePoolElement.CODEC
            .parse(registryReadOps, tag.getCompound("pool_element"))
            .resultOrPartial(LOGGER::error)
            .orElseThrow(() -> new IllegalStateException("Invalid pool element found"));
        this.rotation = Rotation.valueOf(tag.getString("rotation"));
        this.boundingBox = this.element.getBoundingBox(this.structureManager, this.position, this.rotation);
        ListTag listTag = tag.getList("junctions", 10);
        this.junctions.clear();
        listTag.forEach(junctionTag -> this.junctions.add(JigsawJunction.deserialize(new Dynamic<>(registryReadOps, junctionTag))));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("PosX", this.position.getX());
        tag.putInt("PosY", this.position.getY());
        tag.putInt("PosZ", this.position.getZ());
        tag.putInt("ground_level_delta", this.groundLevelDelta);
        RegistryWriteOps<Tag> registryWriteOps = RegistryWriteOps.create(NbtOps.INSTANCE, context.registryAccess());
        StructurePoolElement.CODEC
            .encodeStart(registryWriteOps, this.element)
            .resultOrPartial(LOGGER::error)
            .ifPresent(elementTag -> tag.put("pool_element", elementTag));
        tag.putString("rotation", this.rotation.name());
        ListTag listTag = new ListTag();

        for (JigsawJunction jigsawJunction : this.junctions) {
            listTag.add(jigsawJunction.serialize(registryWriteOps).getValue());
        }

        tag.put("junctions", listTag);
    }

    @Override
    public void postProcess(
        WorldGenLevel level,
        StructureFeatureManager structureFeatureManager,
        ChunkGenerator chunkGenerator,
        Random random,
        BoundingBox box,
        ChunkPos chunkPos,
        BlockPos pos
    ) {
        this.place(level, structureFeatureManager, chunkGenerator, random, box, pos, false);
    }

    public void place(
        WorldGenLevel level,
        StructureFeatureManager structureFeatureManager,
        ChunkGenerator chunkGenerator,
        Random random,
        BoundingBox box,
        BlockPos pos,
        boolean keepJigsaws
    ) {
        this.element.place(this.structureManager, level, structureFeatureManager, chunkGenerator, this.position, pos, this.rotation, box, random, keepJigsaws);
    }

    @Override
    public void move(int x, int y, int z) {
        super.move(x, y, z);
        this.position = this.position.offset(x, y, z);
    }

    @Override
    public Rotation getRotation() {
        return this.rotation;
    }

    @Override
    public String toString() {
        return String.format("<%s | %s | %s | %s>", this.getClass().getSimpleName(), this.position, this.rotation, this.element);
    }

    public StructurePoolElement getElement() {
        return this.element;
    }

    public BlockPos getPosition() {
        return this.position;
    }

    public int getGroundLevelDelta() {
        return this.groundLevelDelta;
    }

    public void addJunction(JigsawJunction junction) {
        this.junctions.add(junction);
    }

    public List<JigsawJunction> getJunctions() {
        return this.junctions;
    }
}

