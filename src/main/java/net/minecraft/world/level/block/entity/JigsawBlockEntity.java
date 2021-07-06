package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.structures.JigsawPlacement;
import net.minecraft.world.level.levelgen.feature.structures.SinglePoolElement;
import net.minecraft.world.level.levelgen.feature.structures.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class JigsawBlockEntity extends BlockEntity {
    public static final String TARGET = "target";
    public static final String POOL = "pool";
    public static final String JOINT = "joint";
    public static final String NAME = "name";
    public static final String FINAL_STATE = "final_state";
    private ResourceLocation name = new ResourceLocation("empty");
    private ResourceLocation target = new ResourceLocation("empty");
    private ResourceLocation pool = new ResourceLocation("empty");
    private JigsawBlockEntity.JointType joint = JigsawBlockEntity.JointType.ROLLABLE;
    private String finalState = "minecraft:air";

    public JigsawBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(BlockEntityType.JIGSAW, worldPosition, blockState);
    }

    public ResourceLocation getName() {
        return this.name;
    }

    public ResourceLocation getTarget() {
        return this.target;
    }

    public ResourceLocation getPool() {
        return this.pool;
    }

    public String getFinalState() {
        return this.finalState;
    }

    public JigsawBlockEntity.JointType getJoint() {
        return this.joint;
    }

    public void setName(ResourceLocation name) {
        this.name = name;
    }

    public void setTarget(ResourceLocation target) {
        this.target = target;
    }

    public void setPool(ResourceLocation pool) {
        this.pool = pool;
    }

    public void setFinalState(String finalState) {
        this.finalState = finalState;
    }

    public void setJoint(JigsawBlockEntity.JointType joint) {
        this.joint = joint;
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        compound.putString("name", this.name.toString());
        compound.putString("target", this.target.toString());
        compound.putString("pool", this.pool.toString());
        compound.putString("final_state", this.finalState);
        compound.putString("joint", this.joint.getSerializedName());
        return compound;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.name = new ResourceLocation(tag.getString("name"));
        this.target = new ResourceLocation(tag.getString("target"));
        this.pool = new ResourceLocation(tag.getString("pool"));
        this.finalState = tag.getString("final_state");
        this.joint = JigsawBlockEntity.JointType.byName(tag.getString("joint"))
            .orElseGet(
                () -> JigsawBlock.getFrontFacing(this.getBlockState()).getAxis().isHorizontal()
                    ? JigsawBlockEntity.JointType.ALIGNED
                    : JigsawBlockEntity.JointType.ROLLABLE
            );
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 12, this.getUpdateTag());
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    public void generate(ServerLevel level, int i, boolean bl) {
        ChunkGenerator chunkGenerator = level.getChunkSource().getGenerator();
        StructureManager structureManager = level.getStructureManager();
        StructureFeatureManager structureFeatureManager = level.structureFeatureManager();
        Random random = level.getRandom();
        BlockPos blockPos = this.getBlockPos();
        List<PoolElementStructurePiece> list = Lists.newArrayList();
        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.fillFromWorld(level, blockPos, new Vec3i(1, 1, 1), false, null);
        StructurePoolElement structurePoolElement = new SinglePoolElement(structureTemplate);
        PoolElementStructurePiece poolElementStructurePiece = new PoolElementStructurePiece(
            structureManager, structurePoolElement, blockPos, 1, Rotation.NONE, new BoundingBox(blockPos)
        );
        JigsawPlacement.addPieces(
            level.registryAccess(), poolElementStructurePiece, i, PoolElementStructurePiece::new, chunkGenerator, structureManager, list, random, level
        );

        for (PoolElementStructurePiece poolElementStructurePiece2 : list) {
            poolElementStructurePiece2.place(level, structureFeatureManager, chunkGenerator, random, BoundingBox.infinite(), blockPos, bl);
        }
    }

    public enum JointType implements StringRepresentable {
        ROLLABLE("rollable"),
        ALIGNED("aligned");

        private final String name;

        JointType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public static Optional<JigsawBlockEntity.JointType> byName(String name) {
            return Arrays.stream(values()).filter(jointType -> jointType.getSerializedName().equals(name)).findFirst();
        }

        public Component getTranslatedName() {
            return new TranslatableComponent("jigsaw_block.joint." + this.name);
        }
    }
}

