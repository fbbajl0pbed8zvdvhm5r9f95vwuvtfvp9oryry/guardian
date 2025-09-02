package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class LiquidBlockRenderer {
    private static final float MAX_FLUID_HEIGHT = 0.8888889F;
    private final TextureAtlasSprite[] lavaIcons = new TextureAtlasSprite[2];
    private final TextureAtlasSprite[] waterIcons = new TextureAtlasSprite[2];
    private TextureAtlasSprite waterOverlay;

    protected void setupSprites(BlockModelShaper blockModelShaper, MaterialSet materialSet) {
        this.lavaIcons[0] = blockModelShaper.getBlockModel(Blocks.LAVA.defaultBlockState()).particleIcon();
        this.lavaIcons[1] = materialSet.get(ModelBakery.LAVA_FLOW);
        this.waterIcons[0] = blockModelShaper.getBlockModel(Blocks.WATER.defaultBlockState()).particleIcon();
        this.waterIcons[1] = materialSet.get(ModelBakery.WATER_FLOW);
        this.waterOverlay = materialSet.get(ModelBakery.WATER_OVERLAY);
    }

    private static boolean isNeighborSameFluid(FluidState fluidState, FluidState fluidState2) {
        return fluidState2.getType().isSame(fluidState.getType());
    }

    private static boolean isFaceOccludedByState(Direction direction, float f, BlockState blockState) {
        VoxelShape voxelShape = blockState.getFaceOcclusionShape(direction.getOpposite());
        if (voxelShape == Shapes.empty()) {
            return false;
        } else if (voxelShape == Shapes.block()) {
            boolean bl = f == 1.0F;
            return direction != Direction.UP || bl;
        } else {
            VoxelShape voxelShape2 = Shapes.box(0.0, 0.0, 0.0, 1.0, f, 1.0);
            return Shapes.blockOccludes(voxelShape2, voxelShape, direction);
        }
    }

    private static boolean isFaceOccludedByNeighbor(Direction direction, float f, BlockState blockState) {
        return isFaceOccludedByState(direction, f, blockState);
    }

    private static boolean isFaceOccludedBySelf(BlockState blockState, Direction direction) {
        return isFaceOccludedByState(direction.getOpposite(), 1.0F, blockState);
    }

    public static boolean shouldRenderFace(FluidState fluidState, BlockState blockState, Direction direction, FluidState fluidState2) {
        return !isFaceOccludedBySelf(blockState, direction) && !isNeighborSameFluid(fluidState, fluidState2);
    }

    public void tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 000: aload 5
        // 002: getstatic net/minecraft/tags/FluidTags.LAVA Lnet/minecraft/tags/TagKey;
        // 005: invokevirtual net/minecraft/world/level/material/FluidState.is (Lnet/minecraft/tags/TagKey;)Z
        // 008: istore 6
        // 00a: iload 6
        // 00c: ifeq 016
        // 00f: aload 0
        // 010: getfield net/minecraft/client/renderer/block/LiquidBlockRenderer.lavaIcons [Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;
        // 013: goto 01a
        // 016: aload 0
        // 017: getfield net/minecraft/client/renderer/block/LiquidBlockRenderer.waterIcons [Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;
        // 01a: astore 7
        // 01c: iload 6
        // 01e: ifeq 026
        // 021: ldc 16777215
        // 023: goto 02b
        // 026: aload 1
        // 027: aload 2
        // 028: invokestatic net/minecraft/client/renderer/BiomeColors.getAverageWaterColor (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I
        // 02b: istore 8
        // 02d: iload 8
        // 02f: bipush 16
        // 031: ishr
        // 032: sipush 255
        // 035: iand
        // 036: i2f
        // 037: ldc 255.0
        // 039: fdiv
        // 03a: fstore 9
        // 03c: iload 8
        // 03e: bipush 8
        // 040: ishr
        // 041: sipush 255
        // 044: iand
        // 045: i2f
        // 046: ldc 255.0
        // 048: fdiv
        // 049: fstore 10
        // 04b: iload 8
        // 04d: sipush 255
        // 050: iand
        // 051: i2f
        // 052: ldc 255.0
        // 054: fdiv
        // 055: fstore 11
        // 057: aload 1
        // 058: aload 2
        // 059: getstatic net/minecraft/core/Direction.DOWN Lnet/minecraft/core/Direction;
        // 05c: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 05f: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 064: astore 12
        // 066: aload 12
        // 068: invokevirtual net/minecraft/world/level/block/state/BlockState.getFluidState ()Lnet/minecraft/world/level/material/FluidState;
        // 06b: astore 13
        // 06d: aload 1
        // 06e: aload 2
        // 06f: getstatic net/minecraft/core/Direction.UP Lnet/minecraft/core/Direction;
        // 072: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 075: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 07a: astore 14
        // 07c: aload 14
        // 07e: invokevirtual net/minecraft/world/level/block/state/BlockState.getFluidState ()Lnet/minecraft/world/level/material/FluidState;
        // 081: astore 15
        // 083: aload 1
        // 084: aload 2
        // 085: getstatic net/minecraft/core/Direction.NORTH Lnet/minecraft/core/Direction;
        // 088: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 08b: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 090: astore 16
        // 092: aload 16
        // 094: invokevirtual net/minecraft/world/level/block/state/BlockState.getFluidState ()Lnet/minecraft/world/level/material/FluidState;
        // 097: astore 17
        // 099: aload 1
        // 09a: aload 2
        // 09b: getstatic net/minecraft/core/Direction.SOUTH Lnet/minecraft/core/Direction;
        // 09e: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 0a1: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 0a6: astore 18
        // 0a8: aload 18
        // 0aa: invokevirtual net/minecraft/world/level/block/state/BlockState.getFluidState ()Lnet/minecraft/world/level/material/FluidState;
        // 0ad: astore 19
        // 0af: aload 1
        // 0b0: aload 2
        // 0b1: getstatic net/minecraft/core/Direction.WEST Lnet/minecraft/core/Direction;
        // 0b4: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 0b7: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 0bc: astore 20
        // 0be: aload 20
        // 0c0: invokevirtual net/minecraft/world/level/block/state/BlockState.getFluidState ()Lnet/minecraft/world/level/material/FluidState;
        // 0c3: astore 21
        // 0c5: aload 1
        // 0c6: aload 2
        // 0c7: getstatic net/minecraft/core/Direction.EAST Lnet/minecraft/core/Direction;
        // 0ca: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 0cd: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 0d2: astore 22
        // 0d4: aload 22
        // 0d6: invokevirtual net/minecraft/world/level/block/state/BlockState.getFluidState ()Lnet/minecraft/world/level/material/FluidState;
        // 0d9: astore 23
        // 0db: aload 5
        // 0dd: aload 15
        // 0df: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.isNeighborSameFluid (Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/material/FluidState;)Z
        // 0e2: ifne 0e9
        // 0e5: bipush 1
        // 0e6: goto 0ea
        // 0e9: bipush 0
        // 0ea: istore 24
        // 0ec: aload 5
        // 0ee: aload 4
        // 0f0: getstatic net/minecraft/core/Direction.DOWN Lnet/minecraft/core/Direction;
        // 0f3: aload 13
        // 0f5: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.shouldRenderFace (Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/FluidState;)Z
        // 0f8: ifeq 10c
        // 0fb: getstatic net/minecraft/core/Direction.DOWN Lnet/minecraft/core/Direction;
        // 0fe: ldc 0.8888889
        // 100: aload 12
        // 102: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.isFaceOccludedByNeighbor (Lnet/minecraft/core/Direction;FLnet/minecraft/world/level/block/state/BlockState;)Z
        // 105: ifne 10c
        // 108: bipush 1
        // 109: goto 10d
        // 10c: bipush 0
        // 10d: istore 25
        // 10f: aload 5
        // 111: aload 4
        // 113: getstatic net/minecraft/core/Direction.NORTH Lnet/minecraft/core/Direction;
        // 116: aload 17
        // 118: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.shouldRenderFace (Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/FluidState;)Z
        // 11b: istore 26
        // 11d: aload 5
        // 11f: aload 4
        // 121: getstatic net/minecraft/core/Direction.SOUTH Lnet/minecraft/core/Direction;
        // 124: aload 19
        // 126: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.shouldRenderFace (Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/FluidState;)Z
        // 129: istore 27
        // 12b: aload 5
        // 12d: aload 4
        // 12f: getstatic net/minecraft/core/Direction.WEST Lnet/minecraft/core/Direction;
        // 132: aload 21
        // 134: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.shouldRenderFace (Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/FluidState;)Z
        // 137: istore 28
        // 139: aload 5
        // 13b: aload 4
        // 13d: getstatic net/minecraft/core/Direction.EAST Lnet/minecraft/core/Direction;
        // 140: aload 23
        // 142: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.shouldRenderFace (Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/FluidState;)Z
        // 145: istore 29
        // 147: iload 24
        // 149: ifne 166
        // 14c: iload 25
        // 14e: ifne 166
        // 151: iload 29
        // 153: ifne 166
        // 156: iload 28
        // 158: ifne 166
        // 15b: iload 26
        // 15d: ifne 166
        // 160: iload 27
        // 162: ifne 166
        // 165: return
        // 166: aload 1
        // 167: getstatic net/minecraft/core/Direction.DOWN Lnet/minecraft/core/Direction;
        // 16a: bipush 1
        // 16b: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getShade (Lnet/minecraft/core/Direction;Z)F 3
        // 170: fstore 30
        // 172: aload 1
        // 173: getstatic net/minecraft/core/Direction.UP Lnet/minecraft/core/Direction;
        // 176: bipush 1
        // 177: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getShade (Lnet/minecraft/core/Direction;Z)F 3
        // 17c: fstore 31
        // 17e: aload 1
        // 17f: getstatic net/minecraft/core/Direction.NORTH Lnet/minecraft/core/Direction;
        // 182: bipush 1
        // 183: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getShade (Lnet/minecraft/core/Direction;Z)F 3
        // 188: fstore 32
        // 18a: aload 1
        // 18b: getstatic net/minecraft/core/Direction.WEST Lnet/minecraft/core/Direction;
        // 18e: bipush 1
        // 18f: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getShade (Lnet/minecraft/core/Direction;Z)F 3
        // 194: fstore 33
        // 196: aload 5
        // 198: invokevirtual net/minecraft/world/level/material/FluidState.getType ()Lnet/minecraft/world/level/material/Fluid;
        // 19b: astore 34
        // 19d: aload 0
        // 19e: aload 1
        // 19f: aload 34
        // 1a1: aload 2
        // 1a2: aload 4
        // 1a4: aload 5
        // 1a6: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F
        // 1a9: fstore 39
        // 1ab: fload 39
        // 1ad: fconst_1
        // 1ae: fcmpl
        // 1af: iflt 1c1
        // 1b2: fconst_1
        // 1b3: fstore 35
        // 1b5: fconst_1
        // 1b6: fstore 36
        // 1b8: fconst_1
        // 1b9: fstore 37
        // 1bb: fconst_1
        // 1bc: fstore 38
        // 1be: goto 275
        // 1c1: aload 0
        // 1c2: aload 1
        // 1c3: aload 34
        // 1c5: aload 2
        // 1c6: invokevirtual net/minecraft/core/BlockPos.north ()Lnet/minecraft/core/BlockPos;
        // 1c9: aload 16
        // 1cb: aload 17
        // 1cd: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F
        // 1d0: fstore 40
        // 1d2: aload 0
        // 1d3: aload 1
        // 1d4: aload 34
        // 1d6: aload 2
        // 1d7: invokevirtual net/minecraft/core/BlockPos.south ()Lnet/minecraft/core/BlockPos;
        // 1da: aload 18
        // 1dc: aload 19
        // 1de: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F
        // 1e1: fstore 41
        // 1e3: aload 0
        // 1e4: aload 1
        // 1e5: aload 34
        // 1e7: aload 2
        // 1e8: invokevirtual net/minecraft/core/BlockPos.east ()Lnet/minecraft/core/BlockPos;
        // 1eb: aload 22
        // 1ed: aload 23
        // 1ef: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F
        // 1f2: fstore 42
        // 1f4: aload 0
        // 1f5: aload 1
        // 1f6: aload 34
        // 1f8: aload 2
        // 1f9: invokevirtual net/minecraft/core/BlockPos.west ()Lnet/minecraft/core/BlockPos;
        // 1fc: aload 20
        // 1fe: aload 21
        // 200: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F
        // 203: fstore 43
        // 205: aload 0
        // 206: aload 1
        // 207: aload 34
        // 209: fload 39
        // 20b: fload 40
        // 20d: fload 42
        // 20f: aload 2
        // 210: getstatic net/minecraft/core/Direction.NORTH Lnet/minecraft/core/Direction;
        // 213: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 216: getstatic net/minecraft/core/Direction.EAST Lnet/minecraft/core/Direction;
        // 219: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 21c: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.calculateAverageHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;FFFLnet/minecraft/core/BlockPos;)F
        // 21f: fstore 35
        // 221: aload 0
        // 222: aload 1
        // 223: aload 34
        // 225: fload 39
        // 227: fload 40
        // 229: fload 43
        // 22b: aload 2
        // 22c: getstatic net/minecraft/core/Direction.NORTH Lnet/minecraft/core/Direction;
        // 22f: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 232: getstatic net/minecraft/core/Direction.WEST Lnet/minecraft/core/Direction;
        // 235: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 238: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.calculateAverageHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;FFFLnet/minecraft/core/BlockPos;)F
        // 23b: fstore 36
        // 23d: aload 0
        // 23e: aload 1
        // 23f: aload 34
        // 241: fload 39
        // 243: fload 41
        // 245: fload 42
        // 247: aload 2
        // 248: getstatic net/minecraft/core/Direction.SOUTH Lnet/minecraft/core/Direction;
        // 24b: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 24e: getstatic net/minecraft/core/Direction.EAST Lnet/minecraft/core/Direction;
        // 251: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 254: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.calculateAverageHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;FFFLnet/minecraft/core/BlockPos;)F
        // 257: fstore 37
        // 259: aload 0
        // 25a: aload 1
        // 25b: aload 34
        // 25d: fload 39
        // 25f: fload 41
        // 261: fload 43
        // 263: aload 2
        // 264: getstatic net/minecraft/core/Direction.SOUTH Lnet/minecraft/core/Direction;
        // 267: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 26a: getstatic net/minecraft/core/Direction.WEST Lnet/minecraft/core/Direction;
        // 26d: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 270: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.calculateAverageHeight (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;FFFLnet/minecraft/core/BlockPos;)F
        // 273: fstore 38
        // 275: aload 2
        // 276: invokevirtual net/minecraft/core/BlockPos.getX ()I
        // 279: bipush 15
        // 27b: iand
        // 27c: i2f
        // 27d: fstore 40
        // 27f: aload 2
        // 280: invokevirtual net/minecraft/core/BlockPos.getY ()I
        // 283: bipush 15
        // 285: iand
        // 286: i2f
        // 287: fstore 41
        // 289: aload 2
        // 28a: invokevirtual net/minecraft/core/BlockPos.getZ ()I
        // 28d: bipush 15
        // 28f: iand
        // 290: i2f
        // 291: fstore 42
        // 293: ldc_w 0.001
        // 296: fstore 43
        // 298: iload 25
        // 29a: ifeq 2a3
        // 29d: ldc_w 0.001
        // 2a0: goto 2a4
        // 2a3: fconst_0
        // 2a4: fstore 44
        // 2a6: iload 24
        // 2a8: ifeq 593
        // 2ab: getstatic net/minecraft/core/Direction.UP Lnet/minecraft/core/Direction;
        // 2ae: fload 36
        // 2b0: fload 38
        // 2b2: invokestatic java/lang/Math.min (FF)F
        // 2b5: fload 37
        // 2b7: fload 35
        // 2b9: invokestatic java/lang/Math.min (FF)F
        // 2bc: invokestatic java/lang/Math.min (FF)F
        // 2bf: aload 14
        // 2c1: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.isFaceOccludedByNeighbor (Lnet/minecraft/core/Direction;FLnet/minecraft/world/level/block/state/BlockState;)Z
        // 2c4: ifne 593
        // 2c7: fload 36
        // 2c9: ldc_w 0.001
        // 2cc: fsub
        // 2cd: fstore 36
        // 2cf: fload 38
        // 2d1: ldc_w 0.001
        // 2d4: fsub
        // 2d5: fstore 38
        // 2d7: fload 37
        // 2d9: ldc_w 0.001
        // 2dc: fsub
        // 2dd: fstore 37
        // 2df: fload 35
        // 2e1: ldc_w 0.001
        // 2e4: fsub
        // 2e5: fstore 35
        // 2e7: aload 5
        // 2e9: aload 1
        // 2ea: aload 2
        // 2eb: invokevirtual net/minecraft/world/level/material/FluidState.getFlow (Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;
        // 2ee: astore 53
        // 2f0: aload 53
        // 2f2: getfield net/minecraft/world/phys/Vec3.x D
        // 2f5: dconst_0
        // 2f6: dcmpl
        // 2f7: ifne 33d
        // 2fa: aload 53
        // 2fc: getfield net/minecraft/world/phys/Vec3.z D
        // 2ff: dconst_0
        // 300: dcmpl
        // 301: ifne 33d
        // 304: aload 7
        // 306: bipush 0
        // 307: aaload
        // 308: astore 54
        // 30a: aload 54
        // 30c: fconst_0
        // 30d: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 310: fstore 45
        // 312: aload 54
        // 314: fconst_0
        // 315: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 318: fstore 49
        // 31a: fload 45
        // 31c: fstore 46
        // 31e: aload 54
        // 320: fconst_1
        // 321: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 324: fstore 50
        // 326: aload 54
        // 328: fconst_1
        // 329: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 32c: fstore 47
        // 32e: fload 50
        // 330: fstore 51
        // 332: fload 47
        // 334: fstore 48
        // 336: fload 49
        // 338: fstore 52
        // 33a: goto 3f6
        // 33d: aload 7
        // 33f: bipush 1
        // 340: aaload
        // 341: astore 54
        // 343: aload 53
        // 345: getfield net/minecraft/world/phys/Vec3.z D
        // 348: aload 53
        // 34a: getfield net/minecraft/world/phys/Vec3.x D
        // 34d: invokestatic net/minecraft/util/Mth.atan2 (DD)D
        // 350: d2f
        // 351: ldc_w 1.5707964
        // 354: fsub
        // 355: fstore 55
        // 357: fload 55
        // 359: invokestatic net/minecraft/util/Mth.sin (F)F
        // 35c: ldc_w 0.25
        // 35f: fmul
        // 360: fstore 56
        // 362: fload 55
        // 364: invokestatic net/minecraft/util/Mth.cos (F)F
        // 367: ldc_w 0.25
        // 36a: fmul
        // 36b: fstore 57
        // 36d: ldc_w 0.5
        // 370: fstore 58
        // 372: aload 54
        // 374: ldc_w 0.5
        // 377: fload 57
        // 379: fneg
        // 37a: fload 56
        // 37c: fsub
        // 37d: fadd
        // 37e: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 381: fstore 45
        // 383: aload 54
        // 385: ldc_w 0.5
        // 388: fload 57
        // 38a: fneg
        // 38b: fload 56
        // 38d: fadd
        // 38e: fadd
        // 38f: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 392: fstore 49
        // 394: aload 54
        // 396: ldc_w 0.5
        // 399: fload 57
        // 39b: fneg
        // 39c: fload 56
        // 39e: fadd
        // 39f: fadd
        // 3a0: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 3a3: fstore 46
        // 3a5: aload 54
        // 3a7: ldc_w 0.5
        // 3aa: fload 57
        // 3ac: fload 56
        // 3ae: fadd
        // 3af: fadd
        // 3b0: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 3b3: fstore 50
        // 3b5: aload 54
        // 3b7: ldc_w 0.5
        // 3ba: fload 57
        // 3bc: fload 56
        // 3be: fadd
        // 3bf: fadd
        // 3c0: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 3c3: fstore 47
        // 3c5: aload 54
        // 3c7: ldc_w 0.5
        // 3ca: fload 57
        // 3cc: fload 56
        // 3ce: fsub
        // 3cf: fadd
        // 3d0: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 3d3: fstore 51
        // 3d5: aload 54
        // 3d7: ldc_w 0.5
        // 3da: fload 57
        // 3dc: fload 56
        // 3de: fsub
        // 3df: fadd
        // 3e0: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 3e3: fstore 48
        // 3e5: aload 54
        // 3e7: ldc_w 0.5
        // 3ea: fload 57
        // 3ec: fneg
        // 3ed: fload 56
        // 3ef: fsub
        // 3f0: fadd
        // 3f1: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 3f4: fstore 52
        // 3f6: fload 45
        // 3f8: fload 46
        // 3fa: fadd
        // 3fb: fload 47
        // 3fd: fadd
        // 3fe: fload 48
        // 400: fadd
        // 401: ldc_w 4.0
        // 404: fdiv
        // 405: fstore 54
        // 407: fload 49
        // 409: fload 50
        // 40b: fadd
        // 40c: fload 51
        // 40e: fadd
        // 40f: fload 52
        // 411: fadd
        // 412: ldc_w 4.0
        // 415: fdiv
        // 416: fstore 55
        // 418: aload 7
        // 41a: bipush 0
        // 41b: aaload
        // 41c: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.uvShrinkRatio ()F
        // 41f: fstore 56
        // 421: fload 56
        // 423: fload 45
        // 425: fload 54
        // 427: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 42a: fstore 45
        // 42c: fload 56
        // 42e: fload 46
        // 430: fload 54
        // 432: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 435: fstore 46
        // 437: fload 56
        // 439: fload 47
        // 43b: fload 54
        // 43d: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 440: fstore 47
        // 442: fload 56
        // 444: fload 48
        // 446: fload 54
        // 448: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 44b: fstore 48
        // 44d: fload 56
        // 44f: fload 49
        // 451: fload 55
        // 453: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 456: fstore 49
        // 458: fload 56
        // 45a: fload 50
        // 45c: fload 55
        // 45e: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 461: fstore 50
        // 463: fload 56
        // 465: fload 51
        // 467: fload 55
        // 469: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 46c: fstore 51
        // 46e: fload 56
        // 470: fload 52
        // 472: fload 55
        // 474: invokestatic net/minecraft/util/Mth.lerp (FFF)F
        // 477: fstore 52
        // 479: aload 0
        // 47a: aload 1
        // 47b: aload 2
        // 47c: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getLightColor (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I
        // 47f: istore 57
        // 481: fload 31
        // 483: fload 9
        // 485: fmul
        // 486: fstore 58
        // 488: fload 31
        // 48a: fload 10
        // 48c: fmul
        // 48d: fstore 59
        // 48f: fload 31
        // 491: fload 11
        // 493: fmul
        // 494: fstore 60
        // 496: aload 0
        // 497: aload 3
        // 498: fload 40
        // 49a: fconst_0
        // 49b: fadd
        // 49c: fload 41
        // 49e: fload 36
        // 4a0: fadd
        // 4a1: fload 42
        // 4a3: fconst_0
        // 4a4: fadd
        // 4a5: fload 58
        // 4a7: fload 59
        // 4a9: fload 60
        // 4ab: fload 45
        // 4ad: fload 49
        // 4af: iload 57
        // 4b1: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 4b4: aload 0
        // 4b5: aload 3
        // 4b6: fload 40
        // 4b8: fconst_0
        // 4b9: fadd
        // 4ba: fload 41
        // 4bc: fload 38
        // 4be: fadd
        // 4bf: fload 42
        // 4c1: fconst_1
        // 4c2: fadd
        // 4c3: fload 58
        // 4c5: fload 59
        // 4c7: fload 60
        // 4c9: fload 46
        // 4cb: fload 50
        // 4cd: iload 57
        // 4cf: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 4d2: aload 0
        // 4d3: aload 3
        // 4d4: fload 40
        // 4d6: fconst_1
        // 4d7: fadd
        // 4d8: fload 41
        // 4da: fload 37
        // 4dc: fadd
        // 4dd: fload 42
        // 4df: fconst_1
        // 4e0: fadd
        // 4e1: fload 58
        // 4e3: fload 59
        // 4e5: fload 60
        // 4e7: fload 47
        // 4e9: fload 51
        // 4eb: iload 57
        // 4ed: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 4f0: aload 0
        // 4f1: aload 3
        // 4f2: fload 40
        // 4f4: fconst_1
        // 4f5: fadd
        // 4f6: fload 41
        // 4f8: fload 35
        // 4fa: fadd
        // 4fb: fload 42
        // 4fd: fconst_0
        // 4fe: fadd
        // 4ff: fload 58
        // 501: fload 59
        // 503: fload 60
        // 505: fload 48
        // 507: fload 52
        // 509: iload 57
        // 50b: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 50e: aload 5
        // 510: aload 1
        // 511: aload 2
        // 512: invokevirtual net/minecraft/core/BlockPos.above ()Lnet/minecraft/core/BlockPos;
        // 515: invokevirtual net/minecraft/world/level/material/FluidState.shouldRenderBackwardUpFace (Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z
        // 518: ifeq 593
        // 51b: aload 0
        // 51c: aload 3
        // 51d: fload 40
        // 51f: fconst_0
        // 520: fadd
        // 521: fload 41
        // 523: fload 36
        // 525: fadd
        // 526: fload 42
        // 528: fconst_0
        // 529: fadd
        // 52a: fload 58
        // 52c: fload 59
        // 52e: fload 60
        // 530: fload 45
        // 532: fload 49
        // 534: iload 57
        // 536: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 539: aload 0
        // 53a: aload 3
        // 53b: fload 40
        // 53d: fconst_1
        // 53e: fadd
        // 53f: fload 41
        // 541: fload 35
        // 543: fadd
        // 544: fload 42
        // 546: fconst_0
        // 547: fadd
        // 548: fload 58
        // 54a: fload 59
        // 54c: fload 60
        // 54e: fload 48
        // 550: fload 52
        // 552: iload 57
        // 554: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 557: aload 0
        // 558: aload 3
        // 559: fload 40
        // 55b: fconst_1
        // 55c: fadd
        // 55d: fload 41
        // 55f: fload 37
        // 561: fadd
        // 562: fload 42
        // 564: fconst_1
        // 565: fadd
        // 566: fload 58
        // 568: fload 59
        // 56a: fload 60
        // 56c: fload 47
        // 56e: fload 51
        // 570: iload 57
        // 572: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 575: aload 0
        // 576: aload 3
        // 577: fload 40
        // 579: fconst_0
        // 57a: fadd
        // 57b: fload 41
        // 57d: fload 38
        // 57f: fadd
        // 580: fload 42
        // 582: fconst_1
        // 583: fadd
        // 584: fload 58
        // 586: fload 59
        // 588: fload 60
        // 58a: fload 46
        // 58c: fload 50
        // 58e: iload 57
        // 590: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 593: iload 25
        // 595: ifeq 64c
        // 598: aload 7
        // 59a: bipush 0
        // 59b: aaload
        // 59c: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU0 ()F
        // 59f: fstore 45
        // 5a1: aload 7
        // 5a3: bipush 0
        // 5a4: aaload
        // 5a5: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU1 ()F
        // 5a8: fstore 46
        // 5aa: aload 7
        // 5ac: bipush 0
        // 5ad: aaload
        // 5ae: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV0 ()F
        // 5b1: fstore 47
        // 5b3: aload 7
        // 5b5: bipush 0
        // 5b6: aaload
        // 5b7: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV1 ()F
        // 5ba: fstore 48
        // 5bc: aload 0
        // 5bd: aload 1
        // 5be: aload 2
        // 5bf: invokevirtual net/minecraft/core/BlockPos.below ()Lnet/minecraft/core/BlockPos;
        // 5c2: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getLightColor (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I
        // 5c5: istore 49
        // 5c7: fload 30
        // 5c9: fload 9
        // 5cb: fmul
        // 5cc: fstore 50
        // 5ce: fload 30
        // 5d0: fload 10
        // 5d2: fmul
        // 5d3: fstore 51
        // 5d5: fload 30
        // 5d7: fload 11
        // 5d9: fmul
        // 5da: fstore 52
        // 5dc: aload 0
        // 5dd: aload 3
        // 5de: fload 40
        // 5e0: fload 41
        // 5e2: fload 44
        // 5e4: fadd
        // 5e5: fload 42
        // 5e7: fconst_1
        // 5e8: fadd
        // 5e9: fload 50
        // 5eb: fload 51
        // 5ed: fload 52
        // 5ef: fload 45
        // 5f1: fload 48
        // 5f3: iload 49
        // 5f5: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 5f8: aload 0
        // 5f9: aload 3
        // 5fa: fload 40
        // 5fc: fload 41
        // 5fe: fload 44
        // 600: fadd
        // 601: fload 42
        // 603: fload 50
        // 605: fload 51
        // 607: fload 52
        // 609: fload 45
        // 60b: fload 47
        // 60d: iload 49
        // 60f: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 612: aload 0
        // 613: aload 3
        // 614: fload 40
        // 616: fconst_1
        // 617: fadd
        // 618: fload 41
        // 61a: fload 44
        // 61c: fadd
        // 61d: fload 42
        // 61f: fload 50
        // 621: fload 51
        // 623: fload 52
        // 625: fload 46
        // 627: fload 47
        // 629: iload 49
        // 62b: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 62e: aload 0
        // 62f: aload 3
        // 630: fload 40
        // 632: fconst_1
        // 633: fadd
        // 634: fload 41
        // 636: fload 44
        // 638: fadd
        // 639: fload 42
        // 63b: fconst_1
        // 63c: fadd
        // 63d: fload 50
        // 63f: fload 51
        // 641: fload 52
        // 643: fload 46
        // 645: fload 48
        // 647: iload 49
        // 649: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 64c: aload 0
        // 64d: aload 1
        // 64e: aload 2
        // 64f: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.getLightColor (Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I
        // 652: istore 45
        // 654: getstatic net/minecraft/core/Direction$Plane.HORIZONTAL Lnet/minecraft/core/Direction$Plane;
        // 657: invokevirtual net/minecraft/core/Direction$Plane.iterator ()Ljava/util/Iterator;
        // 65a: astore 46
        // 65c: aload 46
        // 65e: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 663: ifeq 8db
        // 666: aload 46
        // 668: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 66d: checkcast net/minecraft/core/Direction
        // 670: astore 47
        // 672: getstatic net/minecraft/client/renderer/block/LiquidBlockRenderer$1.$SwitchMap$net$minecraft$core$Direction [I
        // 675: aload 47
        // 677: invokevirtual net/minecraft/core/Direction.ordinal ()I
        // 67a: iaload
        // 67b: tableswitch 152 1 3 25 66 111
        // 694: fload 36
        // 696: fstore 48
        // 698: fload 35
        // 69a: fstore 49
        // 69c: fload 40
        // 69e: fstore 50
        // 6a0: fload 40
        // 6a2: fconst_1
        // 6a3: fadd
        // 6a4: fstore 52
        // 6a6: fload 42
        // 6a8: ldc_w 0.001
        // 6ab: fadd
        // 6ac: fstore 51
        // 6ae: fload 42
        // 6b0: ldc_w 0.001
        // 6b3: fadd
        // 6b4: fstore 53
        // 6b6: iload 26
        // 6b8: istore 54
        // 6ba: goto 73d
        // 6bd: fload 37
        // 6bf: fstore 48
        // 6c1: fload 38
        // 6c3: fstore 49
        // 6c5: fload 40
        // 6c7: fconst_1
        // 6c8: fadd
        // 6c9: fstore 50
        // 6cb: fload 40
        // 6cd: fstore 52
        // 6cf: fload 42
        // 6d1: fconst_1
        // 6d2: fadd
        // 6d3: ldc_w 0.001
        // 6d6: fsub
        // 6d7: fstore 51
        // 6d9: fload 42
        // 6db: fconst_1
        // 6dc: fadd
        // 6dd: ldc_w 0.001
        // 6e0: fsub
        // 6e1: fstore 53
        // 6e3: iload 27
        // 6e5: istore 54
        // 6e7: goto 73d
        // 6ea: fload 38
        // 6ec: fstore 48
        // 6ee: fload 36
        // 6f0: fstore 49
        // 6f2: fload 40
        // 6f4: ldc_w 0.001
        // 6f7: fadd
        // 6f8: fstore 50
        // 6fa: fload 40
        // 6fc: ldc_w 0.001
        // 6ff: fadd
        // 700: fstore 52
        // 702: fload 42
        // 704: fconst_1
        // 705: fadd
        // 706: fstore 51
        // 708: fload 42
        // 70a: fstore 53
        // 70c: iload 28
        // 70e: istore 54
        // 710: goto 73d
        // 713: fload 35
        // 715: fstore 48
        // 717: fload 37
        // 719: fstore 49
        // 71b: fload 40
        // 71d: fconst_1
        // 71e: fadd
        // 71f: ldc_w 0.001
        // 722: fsub
        // 723: fstore 50
        // 725: fload 40
        // 727: fconst_1
        // 728: fadd
        // 729: ldc_w 0.001
        // 72c: fsub
        // 72d: fstore 52
        // 72f: fload 42
        // 731: fstore 51
        // 733: fload 42
        // 735: fconst_1
        // 736: fadd
        // 737: fstore 53
        // 739: iload 29
        // 73b: istore 54
        // 73d: iload 54
        // 73f: ifeq 8d8
        // 742: aload 47
        // 744: fload 48
        // 746: fload 49
        // 748: invokestatic java/lang/Math.max (FF)F
        // 74b: aload 1
        // 74c: aload 2
        // 74d: aload 47
        // 74f: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 752: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 757: invokestatic net/minecraft/client/renderer/block/LiquidBlockRenderer.isFaceOccludedByNeighbor (Lnet/minecraft/core/Direction;FLnet/minecraft/world/level/block/state/BlockState;)Z
        // 75a: ifne 8d8
        // 75d: aload 2
        // 75e: aload 47
        // 760: invokevirtual net/minecraft/core/BlockPos.relative (Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
        // 763: astore 55
        // 765: aload 7
        // 767: bipush 1
        // 768: aaload
        // 769: astore 56
        // 76b: iload 6
        // 76d: ifne 793
        // 770: aload 1
        // 771: aload 55
        // 773: invokeinterface net/minecraft/world/level/BlockAndTintGetter.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState; 2
        // 778: invokevirtual net/minecraft/world/level/block/state/BlockState.getBlock ()Lnet/minecraft/world/level/block/Block;
        // 77b: astore 57
        // 77d: aload 57
        // 77f: instanceof net/minecraft/world/level/block/HalfTransparentBlock
        // 782: ifne 78d
        // 785: aload 57
        // 787: instanceof net/minecraft/world/level/block/LeavesBlock
        // 78a: ifeq 793
        // 78d: aload 0
        // 78e: getfield net/minecraft/client/renderer/block/LiquidBlockRenderer.waterOverlay Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;
        // 791: astore 56
        // 793: aload 56
        // 795: fconst_0
        // 796: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 799: fstore 57
        // 79b: aload 56
        // 79d: ldc_w 0.5
        // 7a0: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getU (F)F
        // 7a3: fstore 58
        // 7a5: aload 56
        // 7a7: fconst_1
        // 7a8: fload 48
        // 7aa: fsub
        // 7ab: ldc_w 0.5
        // 7ae: fmul
        // 7af: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 7b2: fstore 59
        // 7b4: aload 56
        // 7b6: fconst_1
        // 7b7: fload 49
        // 7b9: fsub
        // 7ba: ldc_w 0.5
        // 7bd: fmul
        // 7be: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 7c1: fstore 60
        // 7c3: aload 56
        // 7c5: ldc_w 0.5
        // 7c8: invokevirtual net/minecraft/client/renderer/texture/TextureAtlasSprite.getV (F)F
        // 7cb: fstore 61
        // 7cd: aload 47
        // 7cf: invokevirtual net/minecraft/core/Direction.getAxis ()Lnet/minecraft/core/Direction$Axis;
        // 7d2: getstatic net/minecraft/core/Direction$Axis.Z Lnet/minecraft/core/Direction$Axis;
        // 7d5: if_acmpne 7dd
        // 7d8: fload 32
        // 7da: goto 7df
        // 7dd: fload 33
        // 7df: fstore 62
        // 7e1: fload 31
        // 7e3: fload 62
        // 7e5: fmul
        // 7e6: fload 9
        // 7e8: fmul
        // 7e9: fstore 63
        // 7eb: fload 31
        // 7ed: fload 62
        // 7ef: fmul
        // 7f0: fload 10
        // 7f2: fmul
        // 7f3: fstore 64
        // 7f5: fload 31
        // 7f7: fload 62
        // 7f9: fmul
        // 7fa: fload 11
        // 7fc: fmul
        // 7fd: fstore 65
        // 7ff: aload 0
        // 800: aload 3
        // 801: fload 50
        // 803: fload 41
        // 805: fload 48
        // 807: fadd
        // 808: fload 51
        // 80a: fload 63
        // 80c: fload 64
        // 80e: fload 65
        // 810: fload 57
        // 812: fload 59
        // 814: iload 45
        // 816: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 819: aload 0
        // 81a: aload 3
        // 81b: fload 52
        // 81d: fload 41
        // 81f: fload 49
        // 821: fadd
        // 822: fload 53
        // 824: fload 63
        // 826: fload 64
        // 828: fload 65
        // 82a: fload 58
        // 82c: fload 60
        // 82e: iload 45
        // 830: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 833: aload 0
        // 834: aload 3
        // 835: fload 52
        // 837: fload 41
        // 839: fload 44
        // 83b: fadd
        // 83c: fload 53
        // 83e: fload 63
        // 840: fload 64
        // 842: fload 65
        // 844: fload 58
        // 846: fload 61
        // 848: iload 45
        // 84a: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 84d: aload 0
        // 84e: aload 3
        // 84f: fload 50
        // 851: fload 41
        // 853: fload 44
        // 855: fadd
        // 856: fload 51
        // 858: fload 63
        // 85a: fload 64
        // 85c: fload 65
        // 85e: fload 57
        // 860: fload 61
        // 862: iload 45
        // 864: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 867: aload 56
        // 869: aload 0
        // 86a: getfield net/minecraft/client/renderer/block/LiquidBlockRenderer.waterOverlay Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;
        // 86d: if_acmpeq 8d8
        // 870: aload 0
        // 871: aload 3
        // 872: fload 50
        // 874: fload 41
        // 876: fload 44
        // 878: fadd
        // 879: fload 51
        // 87b: fload 63
        // 87d: fload 64
        // 87f: fload 65
        // 881: fload 57
        // 883: fload 61
        // 885: iload 45
        // 887: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 88a: aload 0
        // 88b: aload 3
        // 88c: fload 52
        // 88e: fload 41
        // 890: fload 44
        // 892: fadd
        // 893: fload 53
        // 895: fload 63
        // 897: fload 64
        // 899: fload 65
        // 89b: fload 58
        // 89d: fload 61
        // 89f: iload 45
        // 8a1: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 8a4: aload 0
        // 8a5: aload 3
        // 8a6: fload 52
        // 8a8: fload 41
        // 8aa: fload 49
        // 8ac: fadd
        // 8ad: fload 53
        // 8af: fload 63
        // 8b1: fload 64
        // 8b3: fload 65
        // 8b5: fload 58
        // 8b7: fload 60
        // 8b9: iload 45
        // 8bb: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 8be: aload 0
        // 8bf: aload 3
        // 8c0: fload 50
        // 8c2: fload 41
        // 8c4: fload 48
        // 8c6: fadd
        // 8c7: fload 51
        // 8c9: fload 63
        // 8cb: fload 64
        // 8cd: fload 65
        // 8cf: fload 57
        // 8d1: fload 59
        // 8d3: iload 45
        // 8d5: invokevirtual net/minecraft/client/renderer/block/LiquidBlockRenderer.vertex (Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFI)V
        // 8d8: goto 65c
        // 8db: return
    }

    private float calculateAverageHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, float f, float g, float h, BlockPos blockPos) {
        if (!(h >= 1.0F) && !(g >= 1.0F)) {
            float[] fs = new float[2];
            if (h > 0.0F || g > 0.0F) {
                float i = this.getHeight(blockAndTintGetter, fluid, blockPos);
                if (i >= 1.0F) {
                    return 1.0F;
                }

                this.addWeightedHeight(fs, i);
            }

            this.addWeightedHeight(fs, f);
            this.addWeightedHeight(fs, h);
            this.addWeightedHeight(fs, g);
            return fs[0] / fs[1];
        } else {
            return 1.0F;
        }
    }

    private void addWeightedHeight(float[] fs, float f) {
        if (f >= 0.8F) {
            fs[0] += f * 10.0F;
            fs[1] += 10.0F;
        } else if (f >= 0.0F) {
            fs[0] += f;
            fs[1]++;
        }
    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos) {
        BlockState blockState = blockAndTintGetter.getBlockState(blockPos);
        return this.getHeight(blockAndTintGetter, fluid, blockPos, blockState, blockState.getFluidState());
    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (fluid.isSame(fluidState.getType())) {
            BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.above());
            return fluid.isSame(blockState2.getFluidState().getType()) ? 1.0F : fluidState.getOwnHeight();
        } else {
            return !blockState.isSolid() ? 0.0F : -1.0F;
        }
    }

    private void vertex(VertexConsumer vertexConsumer, float f, float g, float h, float i, float j, float k, float l, float m, int n) {
        vertexConsumer.addVertex(f, g, h).setColor(i, j, k, 1.0F).setUv(l, m).setLight(n).setNormal(0.0F, 1.0F, 0.0F);
    }

    private int getLightColor(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        int i = LevelRenderer.getLightColor(blockAndTintGetter, blockPos);
        int j = LevelRenderer.getLightColor(blockAndTintGetter, blockPos.above());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }
}

