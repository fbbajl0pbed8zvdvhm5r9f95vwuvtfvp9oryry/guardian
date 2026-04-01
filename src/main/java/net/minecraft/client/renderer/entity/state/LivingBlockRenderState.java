package net.minecraft.client.renderer.entity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public class LivingBlockRenderState extends EntityRenderState {
    public final ItemStackRenderState item = new ItemStackRenderState();
    public final BlockModelRenderState blockModel = new BlockModelRenderState();
    public BlockState blockState = Blocks.AIR.defaultBlockState();
    public final Quaternionf rotation = new Quaternionf();
    public boolean hasRotation;
    public boolean hasRedOverlay;
    public float deathTime;
    public Vector3fc pogoScale = new Vector3f(1.0F, 1.0F, 1.0F);
    public Vec3 rotationPivot = Vec3.ZERO;
}

