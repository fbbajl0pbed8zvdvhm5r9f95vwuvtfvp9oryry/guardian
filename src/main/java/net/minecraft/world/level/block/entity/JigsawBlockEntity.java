package net.minecraft.world.level.block.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.feature.structures.JigsawPlacement;
import net.minecraft.world.level.levelgen.feature.structures.SinglePoolElement;
import net.minecraft.world.level.levelgen.feature.structures.StructurePoolElement;
import net.minecraft.world.level.levelgen.feature.structures.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class JigsawBlockEntity extends BlockEntity {
    private ResourceLocation name;
    private ResourceLocation target;
    private ResourceLocation pool;
    private JointType joint;
    private String finalState;

    public JigsawBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
        this.name = new ResourceLocation("empty");
        this.target = new ResourceLocation("empty");
        this.pool = new ResourceLocation("empty");
        this.joint = JigsawBlockEntity.JointType.ROLLABLE;
        this.finalState = "minecraft:air";
    }

    public JigsawBlockEntity() {
        this(BlockEntityType.JIGSAW);
    }

    @Environment(EnvType.CLIENT)
    public ResourceLocation getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public ResourceLocation getTarget() {
        return this.target;
    }

    @Environment(EnvType.CLIENT)
    public ResourceLocation getPool() {
        return this.pool;
    }

    @Environment(EnvType.CLIENT)
    public String getFinalState() {
        return this.finalState;
    }

    @Environment(EnvType.CLIENT)
    public JointType getJoint() {
        return this.joint;
    }

    public void setName(ResourceLocation resourceLocation) {
        this.name = resourceLocation;
    }

    public void setTarget(ResourceLocation resourceLocation) {
        this.target = resourceLocation;
    }

    public void setPool(ResourceLocation resourceLocation) {
        this.pool = resourceLocation;
    }

    public void setFinalState(String string) {
        this.finalState = string;
    }

    public void setJoint(JointType jointType) {
        this.joint = jointType;
    }

    public CompoundTag save(CompoundTag compoundTag) {
        super.save(compoundTag);
        compoundTag.putString("name", this.name.toString());
        compoundTag.putString("target", this.target.toString());
        compoundTag.putString("pool", this.pool.toString());
        compoundTag.putString("final_state", this.finalState);
        compoundTag.putString("joint", this.joint.getSerializedName());
        return compoundTag;
    }

    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        this.name = new ResourceLocation(compoundTag.getString("name"));
        this.target = new ResourceLocation(compoundTag.getString("target"));
        this.pool = new ResourceLocation(compoundTag.getString("pool"));
        this.finalState = compoundTag.getString("final_state");
        this.joint = (JointType)JigsawBlockEntity.JointType.byName(compoundTag.getString("joint")).orElseGet(() -> {
            return JigsawBlock.getFrontFacing(blockState).getAxis().isHorizontal() ? JigsawBlockEntity.JointType.ALIGNED : JigsawBlockEntity.JointType.ROLLABLE;
        });
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 12, this.getUpdateTag());
    }

    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    public void generate(ServerLevel serverLevel, int i, boolean bl) {
        ChunkGenerator chunkGenerator = serverLevel.getChunkSource().getGenerator();
        StructureManager structureManager = serverLevel.getStructureManager();
        StructureFeatureManager structureFeatureManager = serverLevel.structureFeatureManager();
        Random random = serverLevel.getRandom();
        BlockPos blockPos = this.getBlockPos();
        List<PoolElementStructurePiece> list = Lists.newArrayList();
        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.fillFromWorld(serverLevel, blockPos, new BlockPos(1, 1, 1), false, (Block)null);
        StructurePoolElement structurePoolElement = new SinglePoolElement(structureTemplate, ImmutableList.of(), StructureTemplatePool.Projection.RIGID);
        RuntimePiece runtimePiece = new RuntimePiece(structureManager, structurePoolElement, blockPos, 1, Rotation.NONE, new BoundingBox(blockPos, blockPos));
        JigsawPlacement.addPieces(runtimePiece, i, RuntimePiece::new, chunkGenerator, structureManager, list, random);
        Iterator var13 = list.iterator();

        while(var13.hasNext()) {
            PoolElementStructurePiece poolElementStructurePiece = (PoolElementStructurePiece)var13.next();
            poolElementStructurePiece.place(serverLevel, structureFeatureManager, chunkGenerator, random, BoundingBox.infinite(), blockPos, bl);
        }

    }

    public static final class RuntimePiece extends PoolElementStructurePiece {
        public RuntimePiece(StructureManager structureManager, StructurePoolElement structurePoolElement, BlockPos blockPos, int i, Rotation rotation, BoundingBox boundingBox) {
            super(StructurePieceType.RUNTIME, structureManager, structurePoolElement, blockPos, i, rotation, boundingBox);
        }

        public RuntimePiece(StructureManager structureManager, CompoundTag compoundTag) {
            super(structureManager, compoundTag, StructurePieceType.RUNTIME);
        }
    }

    public static enum JointType implements StringRepresentable {
        ROLLABLE("rollable"),
        ALIGNED("aligned");

        private final String name;

        private JointType(String string) {
            this.name = string;
        }

        public String getSerializedName() {
            return this.name;
        }

        public static Optional<JointType> byName(String string) {
            return Arrays.stream(values()).filter((jointType) -> {
                return jointType.getSerializedName().equals(string);
            }).findFirst();
        }
    }
}

