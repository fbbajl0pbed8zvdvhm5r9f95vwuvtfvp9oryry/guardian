package net.minecraft.client.animation.definitions;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.AnimationDefinition;

@Environment(EnvType.CLIENT)
public class CopperGolemAnimation {
    public static final AnimationDefinition COPPER_GOLEM_WALK;
    public static final AnimationDefinition COPPER_GOLEM_IDLE;
    public static final AnimationDefinition COPPER_GOLEM_WALK_ITEM;
    public static final AnimationDefinition COPPER_GOLEM_CHEST_INTERACTION_ITEM_DROP;
    public static final AnimationDefinition COPPER_GOLEM_CHEST_INTERACTION_ITEM_NODROP;
    public static final AnimationDefinition COPPER_GOLEM_CHEST_INTERACTION_NOITEM_GET;
    public static final AnimationDefinition COPPER_GOLEM_CHEST_INTERACTION_NOITEM_NOGET;

    static {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 0000: ldc 0.8333
        // 0002: invokestatic net/minecraft/client/animation/AnimationDefinition$Builder.withLength (F)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0005: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.looping ()Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0008: ldc "body"
        // 000a: new net/minecraft/client/animation/AnimationChannel
        // 000d: dup
        // 000e: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0011: bipush 5
        // 0012: anewarray 60
        // 0015: dup
        // 0016: bipush 0
        // 0017: new net/minecraft/client/animation/Keyframe
        // 001a: dup
        // 001b: fconst_0
        // 001c: ldc 10.0
        // 001e: ldc 15.0
        // 0020: fconst_0
        // 0021: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0024: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0027: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 002a: aastore
        // 002b: dup
        // 002c: bipush 1
        // 002d: new net/minecraft/client/animation/Keyframe
        // 0030: dup
        // 0031: ldc 0.2083
        // 0033: ldc 10.0
        // 0035: ldc -1.87
        // 0037: ldc -10.0
        // 0039: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 003c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 003f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0042: aastore
        // 0043: dup
        // 0044: bipush 2
        // 0045: new net/minecraft/client/animation/Keyframe
        // 0048: dup
        // 0049: ldc 0.4167
        // 004b: ldc 10.0
        // 004d: ldc -15.0
        // 004f: fconst_0
        // 0050: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0053: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0056: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0059: aastore
        // 005a: dup
        // 005b: bipush 3
        // 005c: new net/minecraft/client/animation/Keyframe
        // 005f: dup
        // 0060: ldc 0.625
        // 0062: ldc 10.0
        // 0064: ldc -0.82
        // 0066: ldc 10.0
        // 0068: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 006b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 006e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0071: aastore
        // 0072: dup
        // 0073: bipush 4
        // 0074: new net/minecraft/client/animation/Keyframe
        // 0077: dup
        // 0078: ldc 0.8333
        // 007a: ldc 10.0
        // 007c: ldc 15.0
        // 007e: fconst_0
        // 007f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0082: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0085: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0088: aastore
        // 0089: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 008c: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 008f: ldc "head"
        // 0091: new net/minecraft/client/animation/AnimationChannel
        // 0094: dup
        // 0095: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0098: bipush 5
        // 0099: anewarray 60
        // 009c: dup
        // 009d: bipush 0
        // 009e: new net/minecraft/client/animation/Keyframe
        // 00a1: dup
        // 00a2: fconst_0
        // 00a3: ldc -10.0
        // 00a5: fconst_0
        // 00a6: fconst_0
        // 00a7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 00aa: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 00ad: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 00b0: aastore
        // 00b1: dup
        // 00b2: bipush 1
        // 00b3: new net/minecraft/client/animation/Keyframe
        // 00b6: dup
        // 00b7: ldc 0.2083
        // 00b9: ldc -10.0
        // 00bb: ldc 1.87
        // 00bd: ldc 10.0
        // 00bf: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 00c2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 00c5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 00c8: aastore
        // 00c9: dup
        // 00ca: bipush 2
        // 00cb: new net/minecraft/client/animation/Keyframe
        // 00ce: dup
        // 00cf: ldc 0.4167
        // 00d1: ldc -10.0
        // 00d3: fconst_0
        // 00d4: fconst_0
        // 00d5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 00d8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 00db: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 00de: aastore
        // 00df: dup
        // 00e0: bipush 3
        // 00e1: new net/minecraft/client/animation/Keyframe
        // 00e4: dup
        // 00e5: ldc 0.625
        // 00e7: ldc -10.0
        // 00e9: ldc 0.82
        // 00eb: ldc -10.0
        // 00ed: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 00f0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 00f3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 00f6: aastore
        // 00f7: dup
        // 00f8: bipush 4
        // 00f9: new net/minecraft/client/animation/Keyframe
        // 00fc: dup
        // 00fd: ldc 0.8333
        // 00ff: ldc -10.0
        // 0101: fconst_0
        // 0102: fconst_0
        // 0103: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0106: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0109: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 010c: aastore
        // 010d: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0110: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0113: ldc "right_arm"
        // 0115: new net/minecraft/client/animation/AnimationChannel
        // 0118: dup
        // 0119: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 011c: bipush 3
        // 011d: anewarray 60
        // 0120: dup
        // 0121: bipush 0
        // 0122: new net/minecraft/client/animation/Keyframe
        // 0125: dup
        // 0126: fconst_0
        // 0127: ldc 70.0
        // 0129: fconst_0
        // 012a: fconst_0
        // 012b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 012e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0131: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0134: aastore
        // 0135: dup
        // 0136: bipush 1
        // 0137: new net/minecraft/client/animation/Keyframe
        // 013a: dup
        // 013b: ldc 0.4167
        // 013d: ldc -80.0
        // 013f: fconst_0
        // 0140: fconst_0
        // 0141: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0144: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0147: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 014a: aastore
        // 014b: dup
        // 014c: bipush 2
        // 014d: new net/minecraft/client/animation/Keyframe
        // 0150: dup
        // 0151: ldc 0.8333
        // 0153: ldc 70.0
        // 0155: fconst_0
        // 0156: fconst_0
        // 0157: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 015a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 015d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0160: aastore
        // 0161: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0164: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0167: ldc "left_arm"
        // 0169: new net/minecraft/client/animation/AnimationChannel
        // 016c: dup
        // 016d: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0170: bipush 3
        // 0171: anewarray 60
        // 0174: dup
        // 0175: bipush 0
        // 0176: new net/minecraft/client/animation/Keyframe
        // 0179: dup
        // 017a: fconst_0
        // 017b: ldc -80.0
        // 017d: fconst_0
        // 017e: fconst_0
        // 017f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0182: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0185: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0188: aastore
        // 0189: dup
        // 018a: bipush 1
        // 018b: new net/minecraft/client/animation/Keyframe
        // 018e: dup
        // 018f: ldc 0.4167
        // 0191: ldc 70.0
        // 0193: fconst_0
        // 0194: fconst_0
        // 0195: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0198: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 019b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 019e: aastore
        // 019f: dup
        // 01a0: bipush 2
        // 01a1: new net/minecraft/client/animation/Keyframe
        // 01a4: dup
        // 01a5: ldc 0.8333
        // 01a7: ldc -80.0
        // 01a9: fconst_0
        // 01aa: fconst_0
        // 01ab: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 01ae: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 01b1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 01b4: aastore
        // 01b5: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 01b8: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 01bb: ldc "right_leg"
        // 01bd: new net/minecraft/client/animation/AnimationChannel
        // 01c0: dup
        // 01c1: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 01c4: bipush 3
        // 01c5: anewarray 60
        // 01c8: dup
        // 01c9: bipush 0
        // 01ca: new net/minecraft/client/animation/Keyframe
        // 01cd: dup
        // 01ce: fconst_0
        // 01cf: ldc -60.0
        // 01d1: fconst_0
        // 01d2: fconst_0
        // 01d3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 01d6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 01d9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 01dc: aastore
        // 01dd: dup
        // 01de: bipush 1
        // 01df: new net/minecraft/client/animation/Keyframe
        // 01e2: dup
        // 01e3: ldc 0.4167
        // 01e5: ldc 60.0
        // 01e7: fconst_0
        // 01e8: fconst_0
        // 01e9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 01ec: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 01ef: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 01f2: aastore
        // 01f3: dup
        // 01f4: bipush 2
        // 01f5: new net/minecraft/client/animation/Keyframe
        // 01f8: dup
        // 01f9: ldc 0.8333
        // 01fb: ldc -60.0
        // 01fd: fconst_0
        // 01fe: fconst_0
        // 01ff: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0202: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0205: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0208: aastore
        // 0209: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 020c: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 020f: ldc "left_leg"
        // 0211: new net/minecraft/client/animation/AnimationChannel
        // 0214: dup
        // 0215: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0218: bipush 3
        // 0219: anewarray 60
        // 021c: dup
        // 021d: bipush 0
        // 021e: new net/minecraft/client/animation/Keyframe
        // 0221: dup
        // 0222: fconst_0
        // 0223: ldc 60.0
        // 0225: fconst_0
        // 0226: fconst_0
        // 0227: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 022a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 022d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0230: aastore
        // 0231: dup
        // 0232: bipush 1
        // 0233: new net/minecraft/client/animation/Keyframe
        // 0236: dup
        // 0237: ldc 0.4167
        // 0239: ldc -60.0
        // 023b: fconst_0
        // 023c: fconst_0
        // 023d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0240: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0243: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0246: aastore
        // 0247: dup
        // 0248: bipush 2
        // 0249: new net/minecraft/client/animation/Keyframe
        // 024c: dup
        // 024d: ldc 0.8333
        // 024f: ldc 60.0
        // 0251: fconst_0
        // 0252: fconst_0
        // 0253: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0256: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0259: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 025c: aastore
        // 025d: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0260: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0263: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.build ()Lnet/minecraft/client/animation/AnimationDefinition;
        // 0266: putstatic net/minecraft/client/animation/definitions/CopperGolemAnimation.COPPER_GOLEM_WALK Lnet/minecraft/client/animation/AnimationDefinition;
        // 0269: ldc 3.5
        // 026b: invokestatic net/minecraft/client/animation/AnimationDefinition$Builder.withLength (F)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 026e: ldc "body"
        // 0270: new net/minecraft/client/animation/AnimationChannel
        // 0273: dup
        // 0274: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0277: bipush 8
        // 0279: anewarray 60
        // 027c: dup
        // 027d: bipush 0
        // 027e: new net/minecraft/client/animation/Keyframe
        // 0281: dup
        // 0282: fconst_0
        // 0283: fconst_0
        // 0284: fconst_0
        // 0285: fconst_0
        // 0286: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0289: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 028c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 028f: aastore
        // 0290: dup
        // 0291: bipush 1
        // 0292: new net/minecraft/client/animation/Keyframe
        // 0295: dup
        // 0296: ldc 0.125
        // 0298: fconst_0
        // 0299: ldc -35.0
        // 029b: fconst_0
        // 029c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 029f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 02a2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 02a5: aastore
        // 02a6: dup
        // 02a7: bipush 2
        // 02a8: new net/minecraft/client/animation/Keyframe
        // 02ab: dup
        // 02ac: ldc 0.5
        // 02ae: fconst_0
        // 02af: ldc -35.0
        // 02b1: fconst_0
        // 02b2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 02b5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 02b8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 02bb: aastore
        // 02bc: dup
        // 02bd: bipush 3
        // 02be: new net/minecraft/client/animation/Keyframe
        // 02c1: dup
        // 02c2: ldc 0.625
        // 02c4: fconst_0
        // 02c5: ldc 35.0
        // 02c7: fconst_0
        // 02c8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 02cb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 02ce: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 02d1: aastore
        // 02d2: dup
        // 02d3: bipush 4
        // 02d4: new net/minecraft/client/animation/Keyframe
        // 02d7: dup
        // 02d8: ldc 1.2083
        // 02da: fconst_0
        // 02db: ldc 35.0
        // 02dd: fconst_0
        // 02de: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 02e1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 02e4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 02e7: aastore
        // 02e8: dup
        // 02e9: bipush 5
        // 02ea: new net/minecraft/client/animation/Keyframe
        // 02ed: dup
        // 02ee: ldc 2.7083
        // 02f0: fconst_0
        // 02f1: ldc 35.0
        // 02f3: fconst_0
        // 02f4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 02f7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 02fa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 02fd: aastore
        // 02fe: dup
        // 02ff: bipush 6
        // 0301: new net/minecraft/client/animation/Keyframe
        // 0304: dup
        // 0305: ldc 3.0
        // 0307: fconst_0
        // 0308: fconst_0
        // 0309: fconst_0
        // 030a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 030d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0310: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0313: aastore
        // 0314: dup
        // 0315: bipush 7
        // 0317: new net/minecraft/client/animation/Keyframe
        // 031a: dup
        // 031b: ldc 3.5
        // 031d: fconst_0
        // 031e: fconst_0
        // 031f: fconst_0
        // 0320: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0323: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0326: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0329: aastore
        // 032a: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 032d: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0330: ldc "head"
        // 0332: new net/minecraft/client/animation/AnimationChannel
        // 0335: dup
        // 0336: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0339: bipush 11
        // 033b: anewarray 60
        // 033e: dup
        // 033f: bipush 0
        // 0340: new net/minecraft/client/animation/Keyframe
        // 0343: dup
        // 0344: fconst_0
        // 0345: fconst_0
        // 0346: fconst_0
        // 0347: fconst_0
        // 0348: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 034b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 034e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0351: aastore
        // 0352: dup
        // 0353: bipush 1
        // 0354: new net/minecraft/client/animation/Keyframe
        // 0357: dup
        // 0358: ldc 0.125
        // 035a: fconst_0
        // 035b: fconst_0
        // 035c: fconst_0
        // 035d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0360: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0363: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0366: aastore
        // 0367: dup
        // 0368: bipush 2
        // 0369: new net/minecraft/client/animation/Keyframe
        // 036c: dup
        // 036d: ldc 0.5
        // 036f: fconst_0
        // 0370: fconst_0
        // 0371: fconst_0
        // 0372: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0375: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0378: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 037b: aastore
        // 037c: dup
        // 037d: bipush 3
        // 037e: new net/minecraft/client/animation/Keyframe
        // 0381: dup
        // 0382: ldc 0.625
        // 0384: fconst_0
        // 0385: fconst_0
        // 0386: fconst_0
        // 0387: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 038a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 038d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0390: aastore
        // 0391: dup
        // 0392: bipush 4
        // 0393: new net/minecraft/client/animation/Keyframe
        // 0396: dup
        // 0397: ldc 1.2083
        // 0399: fconst_0
        // 039a: fconst_0
        // 039b: fconst_0
        // 039c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 039f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 03a2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 03a5: aastore
        // 03a6: dup
        // 03a7: bipush 5
        // 03a8: new net/minecraft/client/animation/Keyframe
        // 03ab: dup
        // 03ac: ldc 1.5
        // 03ae: fconst_0
        // 03af: ldc 300.0
        // 03b1: fconst_0
        // 03b2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 03b5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 03b8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 03bb: aastore
        // 03bc: dup
        // 03bd: bipush 6
        // 03bf: new net/minecraft/client/animation/Keyframe
        // 03c2: dup
        // 03c3: ldc 1.6667
        // 03c5: fconst_0
        // 03c6: ldc 300.0
        // 03c8: fconst_0
        // 03c9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 03cc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 03cf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 03d2: aastore
        // 03d3: dup
        // 03d4: bipush 7
        // 03d6: new net/minecraft/client/animation/Keyframe
        // 03d9: dup
        // 03da: ldc 1.75
        // 03dc: ldc -25.0
        // 03de: ldc 300.0
        // 03e0: fconst_0
        // 03e1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 03e4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 03e7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 03ea: aastore
        // 03eb: dup
        // 03ec: bipush 8
        // 03ee: new net/minecraft/client/animation/Keyframe
        // 03f1: dup
        // 03f2: ldc 2.7083
        // 03f4: ldc -25.0
        // 03f6: ldc 300.0
        // 03f8: fconst_0
        // 03f9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 03fc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 03ff: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0402: aastore
        // 0403: dup
        // 0404: bipush 9
        // 0406: new net/minecraft/client/animation/Keyframe
        // 0409: dup
        // 040a: ldc 3.0
        // 040c: fconst_0
        // 040d: ldc 360.0
        // 040f: fconst_0
        // 0410: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0413: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0416: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0419: aastore
        // 041a: dup
        // 041b: bipush 10
        // 041d: new net/minecraft/client/animation/Keyframe
        // 0420: dup
        // 0421: ldc 3.5
        // 0423: fconst_0
        // 0424: ldc 360.0
        // 0426: fconst_0
        // 0427: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 042a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 042d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0430: aastore
        // 0431: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0434: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0437: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.build ()Lnet/minecraft/client/animation/AnimationDefinition;
        // 043a: putstatic net/minecraft/client/animation/definitions/CopperGolemAnimation.COPPER_GOLEM_IDLE Lnet/minecraft/client/animation/AnimationDefinition;
        // 043d: ldc 0.8333
        // 043f: invokestatic net/minecraft/client/animation/AnimationDefinition$Builder.withLength (F)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0442: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.looping ()Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0445: ldc "body"
        // 0447: new net/minecraft/client/animation/AnimationChannel
        // 044a: dup
        // 044b: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 044e: bipush 5
        // 044f: anewarray 60
        // 0452: dup
        // 0453: bipush 0
        // 0454: new net/minecraft/client/animation/Keyframe
        // 0457: dup
        // 0458: fconst_0
        // 0459: ldc 10.0
        // 045b: ldc 7.5
        // 045d: fconst_0
        // 045e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0461: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0464: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0467: aastore
        // 0468: dup
        // 0469: bipush 1
        // 046a: new net/minecraft/client/animation/Keyframe
        // 046d: dup
        // 046e: ldc 0.2083
        // 0470: ldc 10.0
        // 0472: ldc -1.87
        // 0474: ldc -5.0
        // 0476: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0479: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 047c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 047f: aastore
        // 0480: dup
        // 0481: bipush 2
        // 0482: new net/minecraft/client/animation/Keyframe
        // 0485: dup
        // 0486: ldc 0.4167
        // 0488: ldc 10.0
        // 048a: ldc -7.5
        // 048c: fconst_0
        // 048d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0490: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0493: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0496: aastore
        // 0497: dup
        // 0498: bipush 3
        // 0499: new net/minecraft/client/animation/Keyframe
        // 049c: dup
        // 049d: ldc 0.625
        // 049f: ldc 10.0
        // 04a1: ldc -0.82
        // 04a3: ldc 5.0
        // 04a5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 04a8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 04ab: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 04ae: aastore
        // 04af: dup
        // 04b0: bipush 4
        // 04b1: new net/minecraft/client/animation/Keyframe
        // 04b4: dup
        // 04b5: ldc 0.8333
        // 04b7: ldc 10.0
        // 04b9: ldc 7.5
        // 04bb: fconst_0
        // 04bc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 04bf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 04c2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 04c5: aastore
        // 04c6: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 04c9: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 04cc: ldc "head"
        // 04ce: new net/minecraft/client/animation/AnimationChannel
        // 04d1: dup
        // 04d2: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 04d5: bipush 5
        // 04d6: anewarray 60
        // 04d9: dup
        // 04da: bipush 0
        // 04db: new net/minecraft/client/animation/Keyframe
        // 04de: dup
        // 04df: fconst_0
        // 04e0: ldc -10.0
        // 04e2: fconst_0
        // 04e3: fconst_0
        // 04e4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 04e7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 04ea: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 04ed: aastore
        // 04ee: dup
        // 04ef: bipush 1
        // 04f0: new net/minecraft/client/animation/Keyframe
        // 04f3: dup
        // 04f4: ldc 0.2083
        // 04f6: ldc -10.0
        // 04f8: ldc 1.87
        // 04fa: ldc 10.0
        // 04fc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 04ff: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0502: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0505: aastore
        // 0506: dup
        // 0507: bipush 2
        // 0508: new net/minecraft/client/animation/Keyframe
        // 050b: dup
        // 050c: ldc 0.4167
        // 050e: ldc -10.0
        // 0510: fconst_0
        // 0511: fconst_0
        // 0512: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0515: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0518: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 051b: aastore
        // 051c: dup
        // 051d: bipush 3
        // 051e: new net/minecraft/client/animation/Keyframe
        // 0521: dup
        // 0522: ldc 0.625
        // 0524: ldc -10.0
        // 0526: ldc 0.82
        // 0528: ldc -10.0
        // 052a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 052d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0530: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0533: aastore
        // 0534: dup
        // 0535: bipush 4
        // 0536: new net/minecraft/client/animation/Keyframe
        // 0539: dup
        // 053a: ldc 0.8333
        // 053c: ldc -10.0
        // 053e: fconst_0
        // 053f: fconst_0
        // 0540: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0543: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0546: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0549: aastore
        // 054a: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 054d: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0550: ldc "right_arm"
        // 0552: new net/minecraft/client/animation/AnimationChannel
        // 0555: dup
        // 0556: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0559: bipush 1
        // 055a: anewarray 60
        // 055d: dup
        // 055e: bipush 0
        // 055f: new net/minecraft/client/animation/Keyframe
        // 0562: dup
        // 0563: fconst_0
        // 0564: ldc -59.78638
        // 0566: ldc -6.49053
        // 0568: ldc -3.76613
        // 056a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 056d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0570: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0573: aastore
        // 0574: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0577: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 057a: ldc "left_arm"
        // 057c: new net/minecraft/client/animation/AnimationChannel
        // 057f: dup
        // 0580: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0583: bipush 1
        // 0584: anewarray 60
        // 0587: dup
        // 0588: bipush 0
        // 0589: new net/minecraft/client/animation/Keyframe
        // 058c: dup
        // 058d: fconst_0
        // 058e: ldc -59.78638
        // 0590: ldc 6.49053
        // 0592: ldc 3.76613
        // 0594: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0597: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 059a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 059d: aastore
        // 059e: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 05a1: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 05a4: ldc "left_arm"
        // 05a6: new net/minecraft/client/animation/AnimationChannel
        // 05a9: dup
        // 05aa: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 05ad: bipush 1
        // 05ae: anewarray 60
        // 05b1: dup
        // 05b2: bipush 0
        // 05b3: new net/minecraft/client/animation/Keyframe
        // 05b6: dup
        // 05b7: fconst_0
        // 05b8: ldc -0.21129
        // 05ba: ldc -0.0212
        // 05bc: ldc -0.07004
        // 05be: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 05c1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 05c4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 05c7: aastore
        // 05c8: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 05cb: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 05ce: ldc "right_leg"
        // 05d0: new net/minecraft/client/animation/AnimationChannel
        // 05d3: dup
        // 05d4: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 05d7: bipush 3
        // 05d8: anewarray 60
        // 05db: dup
        // 05dc: bipush 0
        // 05dd: new net/minecraft/client/animation/Keyframe
        // 05e0: dup
        // 05e1: fconst_0
        // 05e2: ldc -30.0
        // 05e4: fconst_0
        // 05e5: fconst_0
        // 05e6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 05e9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 05ec: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 05ef: aastore
        // 05f0: dup
        // 05f1: bipush 1
        // 05f2: new net/minecraft/client/animation/Keyframe
        // 05f5: dup
        // 05f6: ldc 0.4167
        // 05f8: ldc 30.0
        // 05fa: fconst_0
        // 05fb: fconst_0
        // 05fc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 05ff: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0602: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0605: aastore
        // 0606: dup
        // 0607: bipush 2
        // 0608: new net/minecraft/client/animation/Keyframe
        // 060b: dup
        // 060c: ldc 0.8333
        // 060e: ldc -30.0
        // 0610: fconst_0
        // 0611: fconst_0
        // 0612: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0615: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0618: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 061b: aastore
        // 061c: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 061f: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0622: ldc "left_leg"
        // 0624: new net/minecraft/client/animation/AnimationChannel
        // 0627: dup
        // 0628: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 062b: bipush 3
        // 062c: anewarray 60
        // 062f: dup
        // 0630: bipush 0
        // 0631: new net/minecraft/client/animation/Keyframe
        // 0634: dup
        // 0635: fconst_0
        // 0636: ldc 30.0
        // 0638: fconst_0
        // 0639: fconst_0
        // 063a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 063d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0640: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0643: aastore
        // 0644: dup
        // 0645: bipush 1
        // 0646: new net/minecraft/client/animation/Keyframe
        // 0649: dup
        // 064a: ldc 0.4167
        // 064c: ldc -30.0
        // 064e: fconst_0
        // 064f: fconst_0
        // 0650: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0653: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0656: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0659: aastore
        // 065a: dup
        // 065b: bipush 2
        // 065c: new net/minecraft/client/animation/Keyframe
        // 065f: dup
        // 0660: ldc 0.8333
        // 0662: ldc 30.0
        // 0664: fconst_0
        // 0665: fconst_0
        // 0666: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0669: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.CATMULLROM Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 066c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 066f: aastore
        // 0670: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0673: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0676: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.build ()Lnet/minecraft/client/animation/AnimationDefinition;
        // 0679: putstatic net/minecraft/client/animation/definitions/CopperGolemAnimation.COPPER_GOLEM_WALK_ITEM Lnet/minecraft/client/animation/AnimationDefinition;
        // 067c: ldc 3.0
        // 067e: invokestatic net/minecraft/client/animation/AnimationDefinition$Builder.withLength (F)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0681: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.looping ()Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0684: ldc "body"
        // 0686: new net/minecraft/client/animation/AnimationChannel
        // 0689: dup
        // 068a: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 068d: bipush 31
        // 068f: anewarray 60
        // 0692: dup
        // 0693: bipush 0
        // 0694: new net/minecraft/client/animation/Keyframe
        // 0697: dup
        // 0698: fconst_0
        // 0699: fconst_0
        // 069a: fconst_0
        // 069b: fconst_0
        // 069c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 069f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 06a2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 06a5: aastore
        // 06a6: dup
        // 06a7: bipush 1
        // 06a8: new net/minecraft/client/animation/Keyframe
        // 06ab: dup
        // 06ac: ldc 0.125
        // 06ae: fconst_0
        // 06af: fconst_0
        // 06b0: fconst_0
        // 06b1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 06b4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 06b7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 06ba: aastore
        // 06bb: dup
        // 06bc: bipush 2
        // 06bd: new net/minecraft/client/animation/Keyframe
        // 06c0: dup
        // 06c1: ldc 0.1667
        // 06c3: ldc 18.0
        // 06c5: fconst_0
        // 06c6: fconst_0
        // 06c7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 06ca: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 06cd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 06d0: aastore
        // 06d1: dup
        // 06d2: bipush 3
        // 06d3: new net/minecraft/client/animation/Keyframe
        // 06d6: dup
        // 06d7: ldc 0.2917
        // 06d9: ldc 24.0
        // 06db: fconst_0
        // 06dc: fconst_0
        // 06dd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 06e0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 06e3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 06e6: aastore
        // 06e7: dup
        // 06e8: bipush 4
        // 06e9: new net/minecraft/client/animation/Keyframe
        // 06ec: dup
        // 06ed: ldc 0.375
        // 06ef: ldc 15.0
        // 06f1: fconst_0
        // 06f2: fconst_0
        // 06f3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 06f6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 06f9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 06fc: aastore
        // 06fd: dup
        // 06fe: bipush 5
        // 06ff: new net/minecraft/client/animation/Keyframe
        // 0702: dup
        // 0703: ldc 0.4167
        // 0705: ldc 12.5
        // 0707: fconst_0
        // 0708: fconst_0
        // 0709: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 070c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 070f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0712: aastore
        // 0713: dup
        // 0714: bipush 6
        // 0716: new net/minecraft/client/animation/Keyframe
        // 0719: dup
        // 071a: ldc 0.5833
        // 071c: ldc 12.5
        // 071e: fconst_0
        // 071f: fconst_0
        // 0720: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0723: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0726: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0729: aastore
        // 072a: dup
        // 072b: bipush 7
        // 072d: new net/minecraft/client/animation/Keyframe
        // 0730: dup
        // 0731: ldc 0.75
        // 0733: ldc 12.5
        // 0735: fconst_0
        // 0736: fconst_0
        // 0737: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 073a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 073d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0740: aastore
        // 0741: dup
        // 0742: bipush 8
        // 0744: new net/minecraft/client/animation/Keyframe
        // 0747: dup
        // 0748: ldc 0.8333
        // 074a: ldc 14.72765
        // 074c: ldc -31.63886
        // 074e: ldc -7.85085
        // 0750: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0753: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0756: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0759: aastore
        // 075a: dup
        // 075b: bipush 9
        // 075d: new net/minecraft/client/animation/Keyframe
        // 0760: dup
        // 0761: ldc 0.9167
        // 0763: ldc 14.72765
        // 0765: ldc -31.63886
        // 0767: ldc -7.85085
        // 0769: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 076c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 076f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0772: aastore
        // 0773: dup
        // 0774: bipush 10
        // 0776: new net/minecraft/client/animation/Keyframe
        // 0779: dup
        // 077a: ldc 1.0417
        // 077c: ldc 14.72765
        // 077e: ldc -31.63886
        // 0780: ldc -7.85085
        // 0782: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0785: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0788: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 078b: aastore
        // 078c: dup
        // 078d: bipush 11
        // 078f: new net/minecraft/client/animation/Keyframe
        // 0792: dup
        // 0793: ldc 1.125
        // 0795: ldc 12.40525
        // 0797: ldc -4.4E-4
        // 0799: ldc 0.00829
        // 079b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 079e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 07a1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 07a4: aastore
        // 07a5: dup
        // 07a6: bipush 12
        // 07a8: new net/minecraft/client/animation/Keyframe
        // 07ab: dup
        // 07ac: ldc 1.2083
        // 07ae: ldc 12.40525
        // 07b0: ldc -4.4E-4
        // 07b2: ldc 0.00829
        // 07b4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 07b7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 07ba: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 07bd: aastore
        // 07be: dup
        // 07bf: bipush 13
        // 07c1: new net/minecraft/client/animation/Keyframe
        // 07c4: dup
        // 07c5: ldc 1.2917
        // 07c7: ldc 13.92716
        // 07c9: ldc 26.80536
        // 07cb: ldc 6.38918
        // 07cd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 07d0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 07d3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 07d6: aastore
        // 07d7: dup
        // 07d8: bipush 14
        // 07da: new net/minecraft/client/animation/Keyframe
        // 07dd: dup
        // 07de: ldc 1.625
        // 07e0: ldc 13.93
        // 07e2: ldc 26.81
        // 07e4: ldc 6.39
        // 07e6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 07e9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 07ec: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 07ef: aastore
        // 07f0: dup
        // 07f1: bipush 15
        // 07f3: new net/minecraft/client/animation/Keyframe
        // 07f6: dup
        // 07f7: ldc 1.6667
        // 07f9: ldc 21.43
        // 07fb: ldc 26.81
        // 07fd: ldc 6.39
        // 07ff: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0802: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0805: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0808: aastore
        // 0809: dup
        // 080a: bipush 16
        // 080c: new net/minecraft/client/animation/Keyframe
        // 080f: dup
        // 0810: ldc 1.7917
        // 0812: ldc 21.43
        // 0814: ldc 26.81
        // 0816: ldc 6.39
        // 0818: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 081b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 081e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0821: aastore
        // 0822: dup
        // 0823: bipush 17
        // 0825: new net/minecraft/client/animation/Keyframe
        // 0828: dup
        // 0829: ldc 1.8333
        // 082b: ldc 13.93
        // 082d: ldc 26.81
        // 082f: ldc 6.39
        // 0831: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0834: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0837: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 083a: aastore
        // 083b: dup
        // 083c: bipush 18
        // 083e: new net/minecraft/client/animation/Keyframe
        // 0841: dup
        // 0842: ldc 2.0417
        // 0844: ldc 13.93
        // 0846: ldc 26.81
        // 0848: ldc 6.39
        // 084a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 084d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0850: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0853: aastore
        // 0854: dup
        // 0855: bipush 19
        // 0857: new net/minecraft/client/animation/Keyframe
        // 085a: dup
        // 085b: ldc 2.125
        // 085d: ldc 12.40725
        // 085f: fconst_0
        // 0860: ldc 0.00783
        // 0862: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0865: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0868: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 086b: aastore
        // 086c: dup
        // 086d: bipush 20
        // 086f: new net/minecraft/client/animation/Keyframe
        // 0872: dup
        // 0873: ldc 2.1667
        // 0875: fconst_0
        // 0876: fconst_0
        // 0877: fconst_0
        // 0878: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 087b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 087e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0881: aastore
        // 0882: dup
        // 0883: bipush 21
        // 0885: new net/minecraft/client/animation/Keyframe
        // 0888: dup
        // 0889: ldc 2.2917
        // 088b: fconst_0
        // 088c: fconst_0
        // 088d: fconst_0
        // 088e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0891: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0894: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0897: aastore
        // 0898: dup
        // 0899: bipush 22
        // 089b: new net/minecraft/client/animation/Keyframe
        // 089e: dup
        // 089f: ldc 2.375
        // 08a1: ldc -7.5
        // 08a3: fconst_0
        // 08a4: fconst_0
        // 08a5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 08a8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 08ab: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 08ae: aastore
        // 08af: dup
        // 08b0: bipush 23
        // 08b2: new net/minecraft/client/animation/Keyframe
        // 08b5: dup
        // 08b6: ldc 2.4167
        // 08b8: ldc -10.0
        // 08ba: fconst_0
        // 08bb: fconst_0
        // 08bc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 08bf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 08c2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 08c5: aastore
        // 08c6: dup
        // 08c7: bipush 24
        // 08c9: new net/minecraft/client/animation/Keyframe
        // 08cc: dup
        // 08cd: ldc 2.4583
        // 08cf: ldc -10.0
        // 08d1: fconst_0
        // 08d2: fconst_0
        // 08d3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 08d6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 08d9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 08dc: aastore
        // 08dd: dup
        // 08de: bipush 25
        // 08e0: new net/minecraft/client/animation/Keyframe
        // 08e3: dup
        // 08e4: ldc 2.5417
        // 08e6: fconst_0
        // 08e7: fconst_0
        // 08e8: fconst_0
        // 08e9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 08ec: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 08ef: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 08f2: aastore
        // 08f3: dup
        // 08f4: bipush 26
        // 08f6: new net/minecraft/client/animation/Keyframe
        // 08f9: dup
        // 08fa: ldc 2.625
        // 08fc: ldc 15.0
        // 08fe: fconst_0
        // 08ff: fconst_0
        // 0900: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0903: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0906: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0909: aastore
        // 090a: dup
        // 090b: bipush 27
        // 090d: new net/minecraft/client/animation/Keyframe
        // 0910: dup
        // 0911: ldc 2.6667
        // 0913: ldc 17.5
        // 0915: fconst_0
        // 0916: fconst_0
        // 0917: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 091a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 091d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0920: aastore
        // 0921: dup
        // 0922: bipush 28
        // 0924: new net/minecraft/client/animation/Keyframe
        // 0927: dup
        // 0928: ldc 2.7083
        // 092a: ldc 22.5
        // 092c: fconst_0
        // 092d: fconst_0
        // 092e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0931: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0934: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0937: aastore
        // 0938: dup
        // 0939: bipush 29
        // 093b: new net/minecraft/client/animation/Keyframe
        // 093e: dup
        // 093f: ldc 2.875
        // 0941: fconst_0
        // 0942: fconst_0
        // 0943: fconst_0
        // 0944: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0947: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 094a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 094d: aastore
        // 094e: dup
        // 094f: bipush 30
        // 0951: new net/minecraft/client/animation/Keyframe
        // 0954: dup
        // 0955: ldc 3.0
        // 0957: fconst_0
        // 0958: fconst_0
        // 0959: fconst_0
        // 095a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 095d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0960: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0963: aastore
        // 0964: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0967: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 096a: ldc "body"
        // 096c: new net/minecraft/client/animation/AnimationChannel
        // 096f: dup
        // 0970: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0973: bipush 16
        // 0975: anewarray 60
        // 0978: dup
        // 0979: bipush 0
        // 097a: new net/minecraft/client/animation/Keyframe
        // 097d: dup
        // 097e: fconst_0
        // 097f: fconst_0
        // 0980: fconst_0
        // 0981: fconst_0
        // 0982: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0985: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0988: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 098b: aastore
        // 098c: dup
        // 098d: bipush 1
        // 098e: new net/minecraft/client/animation/Keyframe
        // 0991: dup
        // 0992: ldc 0.125
        // 0994: fconst_0
        // 0995: fconst_0
        // 0996: fconst_0
        // 0997: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 099a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 099d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 09a0: aastore
        // 09a1: dup
        // 09a2: bipush 2
        // 09a3: new net/minecraft/client/animation/Keyframe
        // 09a6: dup
        // 09a7: ldc 0.2083
        // 09a9: fconst_0
        // 09aa: ldc 0.6
        // 09ac: fconst_0
        // 09ad: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 09b0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 09b3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 09b6: aastore
        // 09b7: dup
        // 09b8: bipush 3
        // 09b9: new net/minecraft/client/animation/Keyframe
        // 09bc: dup
        // 09bd: ldc 0.4167
        // 09bf: fconst_0
        // 09c0: ldc 0.5
        // 09c2: fconst_0
        // 09c3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 09c6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 09c9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 09cc: aastore
        // 09cd: dup
        // 09ce: bipush 4
        // 09cf: new net/minecraft/client/animation/Keyframe
        // 09d2: dup
        // 09d3: ldc 1.625
        // 09d5: fconst_0
        // 09d6: ldc 0.4
        // 09d8: fconst_0
        // 09d9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 09dc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 09df: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 09e2: aastore
        // 09e3: dup
        // 09e4: bipush 5
        // 09e5: new net/minecraft/client/animation/Keyframe
        // 09e8: dup
        // 09e9: ldc 1.6667
        // 09eb: ldc -0.01805
        // 09ed: ldc 0.88303
        // 09ef: ldc -0.09783
        // 09f1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 09f4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 09f7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 09fa: aastore
        // 09fb: dup
        // 09fc: bipush 6
        // 09fe: new net/minecraft/client/animation/Keyframe
        // 0a01: dup
        // 0a02: ldc 1.7917
        // 0a04: ldc -0.01805
        // 0a06: ldc 0.88303
        // 0a08: ldc -0.09783
        // 0a0a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0a0d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0a10: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0a13: aastore
        // 0a14: dup
        // 0a15: bipush 7
        // 0a17: new net/minecraft/client/animation/Keyframe
        // 0a1a: dup
        // 0a1b: ldc 1.8333
        // 0a1d: fconst_0
        // 0a1e: ldc 0.6
        // 0a20: fconst_0
        // 0a21: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0a24: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0a27: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0a2a: aastore
        // 0a2b: dup
        // 0a2c: bipush 8
        // 0a2e: new net/minecraft/client/animation/Keyframe
        // 0a31: dup
        // 0a32: ldc 2.0417
        // 0a34: fconst_0
        // 0a35: ldc 0.6
        // 0a37: fconst_0
        // 0a38: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0a3b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0a3e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0a41: aastore
        // 0a42: dup
        // 0a43: bipush 9
        // 0a45: new net/minecraft/client/animation/Keyframe
        // 0a48: dup
        // 0a49: ldc 2.1667
        // 0a4b: fconst_0
        // 0a4c: fconst_0
        // 0a4d: fconst_0
        // 0a4e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0a51: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0a54: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0a57: aastore
        // 0a58: dup
        // 0a59: bipush 10
        // 0a5b: new net/minecraft/client/animation/Keyframe
        // 0a5e: dup
        // 0a5f: ldc 2.2917
        // 0a61: fconst_0
        // 0a62: fconst_0
        // 0a63: fconst_0
        // 0a64: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0a67: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0a6a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0a6d: aastore
        // 0a6e: dup
        // 0a6f: bipush 11
        // 0a71: new net/minecraft/client/animation/Keyframe
        // 0a74: dup
        // 0a75: ldc 2.375
        // 0a77: fconst_0
        // 0a78: fconst_0
        // 0a79: ldc -1.0
        // 0a7b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0a7e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0a81: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0a84: aastore
        // 0a85: dup
        // 0a86: bipush 12
        // 0a88: new net/minecraft/client/animation/Keyframe
        // 0a8b: dup
        // 0a8c: ldc 2.4583
        // 0a8e: fconst_0
        // 0a8f: fconst_0
        // 0a90: ldc -1.0
        // 0a92: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0a95: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0a98: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0a9b: aastore
        // 0a9c: dup
        // 0a9d: bipush 13
        // 0a9f: new net/minecraft/client/animation/Keyframe
        // 0aa2: dup
        // 0aa3: ldc 2.5417
        // 0aa5: fconst_0
        // 0aa6: fconst_0
        // 0aa7: fconst_0
        // 0aa8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0aab: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0aae: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0ab1: aastore
        // 0ab2: dup
        // 0ab3: bipush 14
        // 0ab5: new net/minecraft/client/animation/Keyframe
        // 0ab8: dup
        // 0ab9: ldc 2.875
        // 0abb: fconst_0
        // 0abc: fconst_0
        // 0abd: fconst_0
        // 0abe: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0ac1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0ac4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0ac7: aastore
        // 0ac8: dup
        // 0ac9: bipush 15
        // 0acb: new net/minecraft/client/animation/Keyframe
        // 0ace: dup
        // 0acf: ldc 3.0
        // 0ad1: fconst_0
        // 0ad2: fconst_0
        // 0ad3: fconst_0
        // 0ad4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0ad7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0ada: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0add: aastore
        // 0ade: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0ae1: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0ae4: ldc "head"
        // 0ae6: new net/minecraft/client/animation/AnimationChannel
        // 0ae9: dup
        // 0aea: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0aed: bipush 35
        // 0aef: anewarray 60
        // 0af2: dup
        // 0af3: bipush 0
        // 0af4: new net/minecraft/client/animation/Keyframe
        // 0af7: dup
        // 0af8: fconst_0
        // 0af9: fconst_0
        // 0afa: fconst_0
        // 0afb: fconst_0
        // 0afc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0aff: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b02: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b05: aastore
        // 0b06: dup
        // 0b07: bipush 1
        // 0b08: new net/minecraft/client/animation/Keyframe
        // 0b0b: dup
        // 0b0c: ldc 0.125
        // 0b0e: fconst_0
        // 0b0f: fconst_0
        // 0b10: fconst_0
        // 0b11: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0b14: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b17: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b1a: aastore
        // 0b1b: dup
        // 0b1c: bipush 2
        // 0b1d: new net/minecraft/client/animation/Keyframe
        // 0b20: dup
        // 0b21: ldc 0.1667
        // 0b23: ldc -20.0
        // 0b25: fconst_0
        // 0b26: fconst_0
        // 0b27: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0b2a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b2d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b30: aastore
        // 0b31: dup
        // 0b32: bipush 3
        // 0b33: new net/minecraft/client/animation/Keyframe
        // 0b36: dup
        // 0b37: ldc 0.2083
        // 0b39: ldc -20.0
        // 0b3b: fconst_0
        // 0b3c: fconst_0
        // 0b3d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0b40: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b43: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b46: aastore
        // 0b47: dup
        // 0b48: bipush 4
        // 0b49: new net/minecraft/client/animation/Keyframe
        // 0b4c: dup
        // 0b4d: ldc 0.25
        // 0b4f: ldc -2.5
        // 0b51: fconst_0
        // 0b52: fconst_0
        // 0b53: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0b56: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b59: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b5c: aastore
        // 0b5d: dup
        // 0b5e: bipush 5
        // 0b5f: new net/minecraft/client/animation/Keyframe
        // 0b62: dup
        // 0b63: ldc 0.2917
        // 0b65: ldc -5.0
        // 0b67: fconst_0
        // 0b68: fconst_0
        // 0b69: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0b6c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b6f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b72: aastore
        // 0b73: dup
        // 0b74: bipush 6
        // 0b76: new net/minecraft/client/animation/Keyframe
        // 0b79: dup
        // 0b7a: ldc 0.375
        // 0b7c: fconst_0
        // 0b7d: fconst_0
        // 0b7e: fconst_0
        // 0b7f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0b82: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b85: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b88: aastore
        // 0b89: dup
        // 0b8a: bipush 7
        // 0b8c: new net/minecraft/client/animation/Keyframe
        // 0b8f: dup
        // 0b90: ldc 0.4167
        // 0b92: fconst_0
        // 0b93: fconst_0
        // 0b94: fconst_0
        // 0b95: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0b98: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0b9b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0b9e: aastore
        // 0b9f: dup
        // 0ba0: bipush 8
        // 0ba2: new net/minecraft/client/animation/Keyframe
        // 0ba5: dup
        // 0ba6: ldc 0.5833
        // 0ba8: fconst_0
        // 0ba9: fconst_0
        // 0baa: fconst_0
        // 0bab: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0bae: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0bb1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0bb4: aastore
        // 0bb5: dup
        // 0bb6: bipush 9
        // 0bb8: new net/minecraft/client/animation/Keyframe
        // 0bbb: dup
        // 0bbc: ldc 0.6667
        // 0bbe: fconst_0
        // 0bbf: ldc -20.0
        // 0bc1: fconst_0
        // 0bc2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0bc5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0bc8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0bcb: aastore
        // 0bcc: dup
        // 0bcd: bipush 10
        // 0bcf: new net/minecraft/client/animation/Keyframe
        // 0bd2: dup
        // 0bd3: ldc 0.75
        // 0bd5: fconst_0
        // 0bd6: ldc -20.0
        // 0bd8: fconst_0
        // 0bd9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0bdc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0bdf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0be2: aastore
        // 0be3: dup
        // 0be4: bipush 11
        // 0be6: new net/minecraft/client/animation/Keyframe
        // 0be9: dup
        // 0bea: ldc 0.8333
        // 0bec: fconst_0
        // 0bed: ldc 10.0
        // 0bef: fconst_0
        // 0bf0: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0bf3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0bf6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0bf9: aastore
        // 0bfa: dup
        // 0bfb: bipush 12
        // 0bfd: new net/minecraft/client/animation/Keyframe
        // 0c00: dup
        // 0c01: ldc 1.0417
        // 0c03: fconst_0
        // 0c04: ldc 10.0
        // 0c06: fconst_0
        // 0c07: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0c0a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0c0d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0c10: aastore
        // 0c11: dup
        // 0c12: bipush 13
        // 0c14: new net/minecraft/client/animation/Keyframe
        // 0c17: dup
        // 0c18: ldc 1.1667
        // 0c1a: fconst_0
        // 0c1b: ldc 10.0
        // 0c1d: fconst_0
        // 0c1e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0c21: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0c24: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0c27: aastore
        // 0c28: dup
        // 0c29: bipush 14
        // 0c2b: new net/minecraft/client/animation/Keyframe
        // 0c2e: dup
        // 0c2f: ldc 1.2083
        // 0c31: fconst_0
        // 0c32: ldc 27.5
        // 0c34: fconst_0
        // 0c35: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0c38: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0c3b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0c3e: aastore
        // 0c3f: dup
        // 0c40: bipush 15
        // 0c42: new net/minecraft/client/animation/Keyframe
        // 0c45: dup
        // 0c46: ldc 1.2917
        // 0c48: fconst_0
        // 0c49: fconst_0
        // 0c4a: fconst_0
        // 0c4b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0c4e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0c51: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0c54: aastore
        // 0c55: dup
        // 0c56: bipush 16
        // 0c58: new net/minecraft/client/animation/Keyframe
        // 0c5b: dup
        // 0c5c: ldc 1.4167
        // 0c5e: fconst_0
        // 0c5f: fconst_0
        // 0c60: fconst_0
        // 0c61: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0c64: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0c67: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0c6a: aastore
        // 0c6b: dup
        // 0c6c: bipush 17
        // 0c6e: new net/minecraft/client/animation/Keyframe
        // 0c71: dup
        // 0c72: ldc 1.4583
        // 0c74: fconst_0
        // 0c75: fconst_0
        // 0c76: fconst_0
        // 0c77: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0c7a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0c7d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0c80: aastore
        // 0c81: dup
        // 0c82: bipush 18
        // 0c84: new net/minecraft/client/animation/Keyframe
        // 0c87: dup
        // 0c88: ldc 1.5
        // 0c8a: fconst_0
        // 0c8b: ldc -2.5
        // 0c8d: fconst_0
        // 0c8e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0c91: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0c94: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0c97: aastore
        // 0c98: dup
        // 0c99: bipush 19
        // 0c9b: new net/minecraft/client/animation/Keyframe
        // 0c9e: dup
        // 0c9f: ldc 1.625
        // 0ca1: fconst_0
        // 0ca2: ldc -2.5
        // 0ca4: fconst_0
        // 0ca5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0ca8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0cab: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0cae: aastore
        // 0caf: dup
        // 0cb0: bipush 20
        // 0cb2: new net/minecraft/client/animation/Keyframe
        // 0cb5: dup
        // 0cb6: ldc 1.6667
        // 0cb8: ldc 9.73588
        // 0cba: ldc -1.93433
        // 0cbc: ldc -3.73384
        // 0cbe: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0cc1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0cc4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0cc7: aastore
        // 0cc8: dup
        // 0cc9: bipush 21
        // 0ccb: new net/minecraft/client/animation/Keyframe
        // 0cce: dup
        // 0ccf: ldc 1.7083
        // 0cd1: ldc 9.73588
        // 0cd3: ldc -1.93433
        // 0cd5: ldc -3.73384
        // 0cd7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0cda: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0cdd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0ce0: aastore
        // 0ce1: dup
        // 0ce2: bipush 22
        // 0ce4: new net/minecraft/client/animation/Keyframe
        // 0ce7: dup
        // 0ce8: ldc 1.7917
        // 0cea: ldc 10.15255
        // 0cec: ldc -1.93433
        // 0cee: ldc -3.73384
        // 0cf0: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0cf3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0cf6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0cf9: aastore
        // 0cfa: dup
        // 0cfb: bipush 23
        // 0cfd: new net/minecraft/client/animation/Keyframe
        // 0d00: dup
        // 0d01: ldc 1.8333
        // 0d03: ldc 17.86088
        // 0d05: ldc -1.93433
        // 0d07: ldc -3.73384
        // 0d09: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0d0c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0d0f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0d12: aastore
        // 0d13: dup
        // 0d14: bipush 24
        // 0d16: new net/minecraft/client/animation/Keyframe
        // 0d19: dup
        // 0d1a: ldc 1.875
        // 0d1c: ldc 17.23588
        // 0d1e: ldc -1.93433
        // 0d20: ldc -3.73384
        // 0d22: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0d25: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0d28: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0d2b: aastore
        // 0d2c: dup
        // 0d2d: bipush 25
        // 0d2f: new net/minecraft/client/animation/Keyframe
        // 0d32: dup
        // 0d33: ldc 1.9167
        // 0d35: ldc 17.23588
        // 0d37: ldc -1.93433
        // 0d39: ldc -3.73384
        // 0d3b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0d3e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0d41: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0d44: aastore
        // 0d45: dup
        // 0d46: bipush 26
        // 0d48: new net/minecraft/client/animation/Keyframe
        // 0d4b: dup
        // 0d4c: ldc 2.0417
        // 0d4e: ldc 17.23588
        // 0d50: ldc -1.93433
        // 0d52: ldc -3.73384
        // 0d54: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0d57: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0d5a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0d5d: aastore
        // 0d5e: dup
        // 0d5f: bipush 27
        // 0d61: new net/minecraft/client/animation/Keyframe
        // 0d64: dup
        // 0d65: ldc 2.0833
        // 0d67: ldc -0.26
        // 0d69: ldc -1.93
        // 0d6b: ldc -3.73
        // 0d6d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0d70: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0d73: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0d76: aastore
        // 0d77: dup
        // 0d78: bipush 28
        // 0d7a: new net/minecraft/client/animation/Keyframe
        // 0d7d: dup
        // 0d7e: ldc 2.1667
        // 0d80: fconst_0
        // 0d81: fconst_0
        // 0d82: fconst_0
        // 0d83: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0d86: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0d89: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0d8c: aastore
        // 0d8d: dup
        // 0d8e: bipush 29
        // 0d90: new net/minecraft/client/animation/Keyframe
        // 0d93: dup
        // 0d94: ldc 2.4583
        // 0d96: ldc -10.0
        // 0d98: fconst_0
        // 0d99: fconst_0
        // 0d9a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0d9d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0da0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0da3: aastore
        // 0da4: dup
        // 0da5: bipush 30
        // 0da7: new net/minecraft/client/animation/Keyframe
        // 0daa: dup
        // 0dab: ldc 2.5417
        // 0dad: ldc -15.0
        // 0daf: fconst_0
        // 0db0: fconst_0
        // 0db1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0db4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0db7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0dba: aastore
        // 0dbb: dup
        // 0dbc: bipush 31
        // 0dbe: new net/minecraft/client/animation/Keyframe
        // 0dc1: dup
        // 0dc2: ldc 2.6667
        // 0dc4: ldc -15.0
        // 0dc6: fconst_0
        // 0dc7: fconst_0
        // 0dc8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0dcb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0dce: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0dd1: aastore
        // 0dd2: dup
        // 0dd3: bipush 32
        // 0dd5: new net/minecraft/client/animation/Keyframe
        // 0dd8: dup
        // 0dd9: ldc 2.7083
        // 0ddb: ldc -5.0
        // 0ddd: fconst_0
        // 0dde: fconst_0
        // 0ddf: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0de2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0de5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0de8: aastore
        // 0de9: dup
        // 0dea: bipush 33
        // 0dec: new net/minecraft/client/animation/Keyframe
        // 0def: dup
        // 0df0: ldc 2.875
        // 0df2: fconst_0
        // 0df3: fconst_0
        // 0df4: fconst_0
        // 0df5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0df8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0dfb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0dfe: aastore
        // 0dff: dup
        // 0e00: bipush 34
        // 0e02: new net/minecraft/client/animation/Keyframe
        // 0e05: dup
        // 0e06: ldc 3.0
        // 0e08: fconst_0
        // 0e09: fconst_0
        // 0e0a: fconst_0
        // 0e0b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 0e0e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0e11: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0e14: aastore
        // 0e15: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 0e18: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 0e1b: ldc "head"
        // 0e1d: new net/minecraft/client/animation/AnimationChannel
        // 0e20: dup
        // 0e21: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 0e24: bipush 22
        // 0e26: anewarray 60
        // 0e29: dup
        // 0e2a: bipush 0
        // 0e2b: new net/minecraft/client/animation/Keyframe
        // 0e2e: dup
        // 0e2f: fconst_0
        // 0e30: fconst_0
        // 0e31: fconst_0
        // 0e32: fconst_0
        // 0e33: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0e36: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0e39: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0e3c: aastore
        // 0e3d: dup
        // 0e3e: bipush 1
        // 0e3f: new net/minecraft/client/animation/Keyframe
        // 0e42: dup
        // 0e43: ldc 0.125
        // 0e45: fconst_0
        // 0e46: fconst_0
        // 0e47: fconst_0
        // 0e48: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0e4b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0e4e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0e51: aastore
        // 0e52: dup
        // 0e53: bipush 2
        // 0e54: new net/minecraft/client/animation/Keyframe
        // 0e57: dup
        // 0e58: ldc 0.1667
        // 0e5a: fconst_0
        // 0e5b: ldc -0.15451
        // 0e5d: ldc 0.47553
        // 0e5f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0e62: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0e65: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0e68: aastore
        // 0e69: dup
        // 0e6a: bipush 3
        // 0e6b: new net/minecraft/client/animation/Keyframe
        // 0e6e: dup
        // 0e6f: ldc 0.25
        // 0e71: fconst_0
        // 0e72: fconst_0
        // 0e73: fconst_0
        // 0e74: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0e77: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0e7a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0e7d: aastore
        // 0e7e: dup
        // 0e7f: bipush 4
        // 0e80: new net/minecraft/client/animation/Keyframe
        // 0e83: dup
        // 0e84: ldc 0.4167
        // 0e86: fconst_0
        // 0e87: fconst_0
        // 0e88: fconst_0
        // 0e89: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0e8c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0e8f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0e92: aastore
        // 0e93: dup
        // 0e94: bipush 5
        // 0e95: new net/minecraft/client/animation/Keyframe
        // 0e98: dup
        // 0e99: ldc 1.0417
        // 0e9b: fconst_0
        // 0e9c: fconst_0
        // 0e9d: fconst_0
        // 0e9e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0ea1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0ea4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0ea7: aastore
        // 0ea8: dup
        // 0ea9: bipush 6
        // 0eab: new net/minecraft/client/animation/Keyframe
        // 0eae: dup
        // 0eaf: ldc 1.1667
        // 0eb1: fconst_0
        // 0eb2: fconst_0
        // 0eb3: fconst_0
        // 0eb4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0eb7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0eba: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0ebd: aastore
        // 0ebe: dup
        // 0ebf: bipush 7
        // 0ec1: new net/minecraft/client/animation/Keyframe
        // 0ec4: dup
        // 0ec5: ldc 1.2917
        // 0ec7: fconst_0
        // 0ec8: fconst_0
        // 0ec9: fconst_0
        // 0eca: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0ecd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0ed0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0ed3: aastore
        // 0ed4: dup
        // 0ed5: bipush 8
        // 0ed7: new net/minecraft/client/animation/Keyframe
        // 0eda: dup
        // 0edb: ldc 1.4167
        // 0edd: fconst_0
        // 0ede: fconst_0
        // 0edf: fconst_0
        // 0ee0: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0ee3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0ee6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0ee9: aastore
        // 0eea: dup
        // 0eeb: bipush 9
        // 0eed: new net/minecraft/client/animation/Keyframe
        // 0ef0: dup
        // 0ef1: ldc 1.4583
        // 0ef3: fconst_0
        // 0ef4: fconst_0
        // 0ef5: fconst_0
        // 0ef6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0ef9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0efc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0eff: aastore
        // 0f00: dup
        // 0f01: bipush 10
        // 0f03: new net/minecraft/client/animation/Keyframe
        // 0f06: dup
        // 0f07: ldc 1.5
        // 0f09: fconst_0
        // 0f0a: fconst_0
        // 0f0b: fconst_0
        // 0f0c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0f0f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0f12: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0f15: aastore
        // 0f16: dup
        // 0f17: bipush 11
        // 0f19: new net/minecraft/client/animation/Keyframe
        // 0f1c: dup
        // 0f1d: ldc 1.625
        // 0f1f: fconst_0
        // 0f20: fconst_0
        // 0f21: fconst_0
        // 0f22: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0f25: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0f28: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0f2b: aastore
        // 0f2c: dup
        // 0f2d: bipush 12
        // 0f2f: new net/minecraft/client/animation/Keyframe
        // 0f32: dup
        // 0f33: ldc 1.6667
        // 0f35: ldc -0.22438
        // 0f37: ldc 0.82319
        // 0f39: ldc -1.27252
        // 0f3b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0f3e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0f41: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0f44: aastore
        // 0f45: dup
        // 0f46: bipush 13
        // 0f48: new net/minecraft/client/animation/Keyframe
        // 0f4b: dup
        // 0f4c: ldc 1.875
        // 0f4e: ldc -0.22438
        // 0f50: ldc 0.82319
        // 0f52: ldc -1.27252
        // 0f54: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0f57: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0f5a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0f5d: aastore
        // 0f5e: dup
        // 0f5f: bipush 14
        // 0f61: new net/minecraft/client/animation/Keyframe
        // 0f64: dup
        // 0f65: ldc 1.9167
        // 0f67: ldc -0.22438
        // 0f69: ldc 0.82319
        // 0f6b: ldc -1.27252
        // 0f6d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0f70: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0f73: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0f76: aastore
        // 0f77: dup
        // 0f78: bipush 15
        // 0f7a: new net/minecraft/client/animation/Keyframe
        // 0f7d: dup
        // 0f7e: ldc 2.0417
        // 0f80: ldc -0.22438
        // 0f82: ldc 0.82319
        // 0f84: ldc -1.27252
        // 0f86: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0f89: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0f8c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0f8f: aastore
        // 0f90: dup
        // 0f91: bipush 16
        // 0f93: new net/minecraft/client/animation/Keyframe
        // 0f96: dup
        // 0f97: ldc 2.0833
        // 0f99: ldc -0.39
        // 0f9b: ldc 0.52
        // 0f9d: ldc -2.21
        // 0f9f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0fa2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0fa5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0fa8: aastore
        // 0fa9: dup
        // 0faa: bipush 17
        // 0fac: new net/minecraft/client/animation/Keyframe
        // 0faf: dup
        // 0fb0: ldc 2.1667
        // 0fb2: fconst_0
        // 0fb3: fconst_0
        // 0fb4: fconst_0
        // 0fb5: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0fb8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0fbb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0fbe: aastore
        // 0fbf: dup
        // 0fc0: bipush 18
        // 0fc2: new net/minecraft/client/animation/Keyframe
        // 0fc5: dup
        // 0fc6: ldc 2.4583
        // 0fc8: fconst_0
        // 0fc9: fconst_0
        // 0fca: fconst_0
        // 0fcb: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0fce: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0fd1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0fd4: aastore
        // 0fd5: dup
        // 0fd6: bipush 19
        // 0fd8: new net/minecraft/client/animation/Keyframe
        // 0fdb: dup
        // 0fdc: ldc 2.6667
        // 0fde: fconst_0
        // 0fdf: fconst_0
        // 0fe0: fconst_0
        // 0fe1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0fe4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0fe7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 0fea: aastore
        // 0feb: dup
        // 0fec: bipush 20
        // 0fee: new net/minecraft/client/animation/Keyframe
        // 0ff1: dup
        // 0ff2: ldc 2.875
        // 0ff4: fconst_0
        // 0ff5: fconst_0
        // 0ff6: fconst_0
        // 0ff7: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 0ffa: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 0ffd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1000: aastore
        // 1001: dup
        // 1002: bipush 21
        // 1004: new net/minecraft/client/animation/Keyframe
        // 1007: dup
        // 1008: ldc 3.0
        // 100a: fconst_0
        // 100b: fconst_0
        // 100c: fconst_0
        // 100d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1010: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1013: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1016: aastore
        // 1017: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 101a: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 101d: ldc "right_arm"
        // 101f: new net/minecraft/client/animation/AnimationChannel
        // 1022: dup
        // 1023: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 1026: bipush 27
        // 1028: anewarray 60
        // 102b: dup
        // 102c: bipush 0
        // 102d: new net/minecraft/client/animation/Keyframe
        // 1030: dup
        // 1031: fconst_0
        // 1032: fconst_0
        // 1033: fconst_0
        // 1034: fconst_0
        // 1035: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1038: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 103b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 103e: aastore
        // 103f: dup
        // 1040: bipush 1
        // 1041: new net/minecraft/client/animation/Keyframe
        // 1044: dup
        // 1045: ldc 0.125
        // 1047: fconst_0
        // 1048: fconst_0
        // 1049: fconst_0
        // 104a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 104d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1050: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1053: aastore
        // 1054: dup
        // 1055: bipush 2
        // 1056: new net/minecraft/client/animation/Keyframe
        // 1059: dup
        // 105a: ldc 0.1667
        // 105c: ldc -7.38733
        // 105e: ldc 1.29876
        // 1060: ldc 9.91615
        // 1062: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1065: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1068: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 106b: aastore
        // 106c: dup
        // 106d: bipush 3
        // 106e: new net/minecraft/client/animation/Keyframe
        // 1071: dup
        // 1072: ldc 0.2917
        // 1074: ldc -7.38733
        // 1076: ldc 1.29876
        // 1078: ldc 9.91615
        // 107a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 107d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1080: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1083: aastore
        // 1084: dup
        // 1085: bipush 4
        // 1086: new net/minecraft/client/animation/Keyframe
        // 1089: dup
        // 108a: ldc 0.375
        // 108c: ldc 10.0
        // 108e: fconst_0
        // 108f: ldc 32.5
        // 1091: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1094: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1097: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 109a: aastore
        // 109b: dup
        // 109c: bipush 5
        // 109d: new net/minecraft/client/animation/Keyframe
        // 10a0: dup
        // 10a1: ldc 0.4167
        // 10a3: ldc -34.55418
        // 10a5: ldc 11.73507
        // 10a7: ldc 36.8361
        // 10a9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 10ac: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 10af: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 10b2: aastore
        // 10b3: dup
        // 10b4: bipush 6
        // 10b6: new net/minecraft/client/animation/Keyframe
        // 10b9: dup
        // 10ba: ldc 0.4583
        // 10bc: ldc -117.82767
        // 10be: ldc 2.94538
        // 10c0: ldc 0.22703
        // 10c2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 10c5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 10c8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 10cb: aastore
        // 10cc: dup
        // 10cd: bipush 7
        // 10cf: new net/minecraft/client/animation/Keyframe
        // 10d2: dup
        // 10d3: ldc 0.5417
        // 10d5: ldc -97.7902
        // 10d7: ldc 0.73403
        // 10d9: ldc 1.39387
        // 10db: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 10de: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 10e1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 10e4: aastore
        // 10e5: dup
        // 10e6: bipush 8
        // 10e8: new net/minecraft/client/animation/Keyframe
        // 10eb: dup
        // 10ec: ldc 0.5833
        // 10ee: ldc -92.79
        // 10f0: ldc 0.73
        // 10f2: ldc 1.39
        // 10f4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 10f7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 10fa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 10fd: aastore
        // 10fe: dup
        // 10ff: bipush 9
        // 1101: new net/minecraft/client/animation/Keyframe
        // 1104: dup
        // 1105: ldc 0.75
        // 1107: ldc -92.79
        // 1109: ldc 0.73
        // 110b: ldc 1.39
        // 110d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1110: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1113: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1116: aastore
        // 1117: dup
        // 1118: bipush 10
        // 111a: new net/minecraft/client/animation/Keyframe
        // 111d: dup
        // 111e: ldc 0.8333
        // 1120: ldc -95.83405
        // 1122: ldc 33.18639
        // 1124: ldc -0.40081
        // 1126: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1129: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 112c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 112f: aastore
        // 1130: dup
        // 1131: bipush 11
        // 1133: new net/minecraft/client/animation/Keyframe
        // 1136: dup
        // 1137: ldc 1.5
        // 1139: ldc -95.83
        // 113b: ldc 33.19
        // 113d: ldc -0.4
        // 113f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1142: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1145: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1148: aastore
        // 1149: dup
        // 114a: bipush 12
        // 114c: new net/minecraft/client/animation/Keyframe
        // 114f: dup
        // 1150: ldc 1.5833
        // 1152: ldc_w -44.60123
        // 1155: ldc_w 10.14454
        // 1158: ldc_w 8.66307
        // 115b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 115e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1161: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1164: aastore
        // 1165: dup
        // 1166: bipush 13
        // 1168: new net/minecraft/client/animation/Keyframe
        // 116b: dup
        // 116c: ldc 1.8333
        // 116e: ldc_w -4.31506
        // 1171: ldc_w 6.54961
        // 1174: ldc_w 13.21388
        // 1177: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 117a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 117d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1180: aastore
        // 1181: dup
        // 1182: bipush 14
        // 1184: new net/minecraft/client/animation/Keyframe
        // 1187: dup
        // 1188: ldc 2.0833
        // 118a: ldc_w -4.31506
        // 118d: ldc_w 6.54961
        // 1190: ldc_w 13.21388
        // 1193: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1196: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1199: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 119c: aastore
        // 119d: dup
        // 119e: bipush 15
        // 11a0: new net/minecraft/client/animation/Keyframe
        // 11a3: dup
        // 11a4: ldc 2.125
        // 11a6: ldc_w -4.31506
        // 11a9: ldc_w 6.54961
        // 11ac: ldc_w 13.21388
        // 11af: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 11b2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 11b5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 11b8: aastore
        // 11b9: dup
        // 11ba: bipush 16
        // 11bc: new net/minecraft/client/animation/Keyframe
        // 11bf: dup
        // 11c0: ldc_w 2.2083
        // 11c3: ldc_w -113.7629
        // 11c6: ldc_w 21.38835
        // 11c9: ldc_w 15.48184
        // 11cc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 11cf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 11d2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 11d5: aastore
        // 11d6: dup
        // 11d7: bipush 17
        // 11d9: new net/minecraft/client/animation/Keyframe
        // 11dc: dup
        // 11dd: ldc 2.4583
        // 11df: ldc_w -113.76
        // 11e2: ldc_w 21.39
        // 11e5: ldc_w 15.48
        // 11e8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 11eb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 11ee: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 11f1: aastore
        // 11f2: dup
        // 11f3: bipush 18
        // 11f5: new net/minecraft/client/animation/Keyframe
        // 11f8: dup
        // 11f9: ldc 2.5417
        // 11fb: ldc_w -39.99304
        // 11fe: ldc_w 7.3511
        // 1201: ldc_w 14.05666
        // 1204: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1207: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 120a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 120d: aastore
        // 120e: dup
        // 120f: bipush 19
        // 1211: new net/minecraft/client/animation/Keyframe
        // 1214: dup
        // 1215: ldc 2.625
        // 1217: ldc_w 68.07913
        // 121a: ldc_w -3.61348
        // 121d: ldc_w 1.39182
        // 1220: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1223: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1226: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1229: aastore
        // 122a: dup
        // 122b: bipush 20
        // 122d: new net/minecraft/client/animation/Keyframe
        // 1230: dup
        // 1231: ldc 2.6667
        // 1233: ldc_w 193.16708
        // 1236: ldc_w -1.90441
        // 1239: ldc_w -0.43495
        // 123c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 123f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1242: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1245: aastore
        // 1246: dup
        // 1247: bipush 21
        // 1249: new net/minecraft/client/animation/Keyframe
        // 124c: dup
        // 124d: ldc 2.7083
        // 124f: ldc_w 250.66708
        // 1252: ldc_w -1.90441
        // 1255: ldc_w -0.43495
        // 1258: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 125b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 125e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1261: aastore
        // 1262: dup
        // 1263: bipush 22
        // 1265: new net/minecraft/client/animation/Keyframe
        // 1268: dup
        // 1269: ldc_w 2.7917
        // 126c: ldc_w 264.19006
        // 126f: ldc_w -4.41519
        // 1272: ldc_w -0.66792
        // 1275: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1278: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 127b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 127e: aastore
        // 127f: dup
        // 1280: bipush 23
        // 1282: new net/minecraft/client/animation/Keyframe
        // 1285: dup
        // 1286: ldc_w 2.8333
        // 1289: ldc_w 270.53693
        // 128c: ldc_w 16.03493
        // 128f: ldc_w 0.47968
        // 1292: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1295: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1298: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 129b: aastore
        // 129c: dup
        // 129d: bipush 24
        // 129f: new net/minecraft/client/animation/Keyframe
        // 12a2: dup
        // 12a3: ldc 2.875
        // 12a5: ldc_w 319.31668
        // 12a8: ldc_w 17.97846
        // 12ab: ldc_w 1.34328
        // 12ae: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 12b1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 12b4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 12b7: aastore
        // 12b8: dup
        // 12b9: bipush 25
        // 12bb: new net/minecraft/client/animation/Keyframe
        // 12be: dup
        // 12bf: ldc_w 2.9167
        // 12c2: fconst_0
        // 12c3: ldc -5.0
        // 12c5: fconst_0
        // 12c6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 12c9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 12cc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 12cf: aastore
        // 12d0: dup
        // 12d1: bipush 26
        // 12d3: new net/minecraft/client/animation/Keyframe
        // 12d6: dup
        // 12d7: ldc 3.0
        // 12d9: fconst_0
        // 12da: fconst_0
        // 12db: fconst_0
        // 12dc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 12df: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 12e2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 12e5: aastore
        // 12e6: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 12e9: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 12ec: ldc "right_arm"
        // 12ee: new net/minecraft/client/animation/AnimationChannel
        // 12f1: dup
        // 12f2: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 12f5: bipush 16
        // 12f7: anewarray 60
        // 12fa: dup
        // 12fb: bipush 0
        // 12fc: new net/minecraft/client/animation/Keyframe
        // 12ff: dup
        // 1300: fconst_0
        // 1301: fconst_0
        // 1302: fconst_0
        // 1303: fconst_0
        // 1304: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1307: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 130a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 130d: aastore
        // 130e: dup
        // 130f: bipush 1
        // 1310: new net/minecraft/client/animation/Keyframe
        // 1313: dup
        // 1314: ldc 0.125
        // 1316: fconst_0
        // 1317: fconst_0
        // 1318: fconst_0
        // 1319: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 131c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 131f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1322: aastore
        // 1323: dup
        // 1324: bipush 2
        // 1325: new net/minecraft/client/animation/Keyframe
        // 1328: dup
        // 1329: ldc 0.2917
        // 132b: fconst_0
        // 132c: fconst_0
        // 132d: fconst_0
        // 132e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1331: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1334: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1337: aastore
        // 1338: dup
        // 1339: bipush 3
        // 133a: new net/minecraft/client/animation/Keyframe
        // 133d: dup
        // 133e: ldc 0.375
        // 1340: fconst_0
        // 1341: fconst_0
        // 1342: fconst_0
        // 1343: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1346: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1349: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 134c: aastore
        // 134d: dup
        // 134e: bipush 4
        // 134f: new net/minecraft/client/animation/Keyframe
        // 1352: dup
        // 1353: ldc 0.5833
        // 1355: fconst_0
        // 1356: fconst_0
        // 1357: fconst_0
        // 1358: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 135b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 135e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1361: aastore
        // 1362: dup
        // 1363: bipush 5
        // 1364: new net/minecraft/client/animation/Keyframe
        // 1367: dup
        // 1368: ldc 0.75
        // 136a: fconst_0
        // 136b: fconst_0
        // 136c: fconst_0
        // 136d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1370: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1373: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1376: aastore
        // 1377: dup
        // 1378: bipush 6
        // 137a: new net/minecraft/client/animation/Keyframe
        // 137d: dup
        // 137e: ldc 0.8333
        // 1380: ldc_w 0.25358
        // 1383: ldc_w -0.20153
        // 1386: ldc_w 2.21248
        // 1389: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 138c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 138f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1392: aastore
        // 1393: dup
        // 1394: bipush 7
        // 1396: new net/minecraft/client/animation/Keyframe
        // 1399: dup
        // 139a: ldc 1.5
        // 139c: ldc 0.25
        // 139e: ldc_w -0.2
        // 13a1: ldc_w 2.21
        // 13a4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 13a7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 13aa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 13ad: aastore
        // 13ae: dup
        // 13af: bipush 8
        // 13b1: new net/minecraft/client/animation/Keyframe
        // 13b4: dup
        // 13b5: ldc_w 1.5417
        // 13b8: ldc_w -0.79739
        // 13bb: ldc_w -0.10573
        // 13be: ldc_w 1.70592
        // 13c1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 13c4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 13c7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 13ca: aastore
        // 13cb: dup
        // 13cc: bipush 9
        // 13ce: new net/minecraft/client/animation/Keyframe
        // 13d1: dup
        // 13d2: ldc 1.5833
        // 13d4: ldc_w -0.26323
        // 13d7: ldc_w -1.46323
        // 13da: ldc_w 0.66566
        // 13dd: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 13e0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 13e3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 13e6: aastore
        // 13e7: dup
        // 13e8: bipush 10
        // 13ea: new net/minecraft/client/animation/Keyframe
        // 13ed: dup
        // 13ee: ldc 1.8333
        // 13f0: ldc_w -0.51052
        // 13f3: ldc_w -0.38088
        // 13f6: ldc_w 0.79745
        // 13f9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 13fc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 13ff: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1402: aastore
        // 1403: dup
        // 1404: bipush 11
        // 1406: new net/minecraft/client/animation/Keyframe
        // 1409: dup
        // 140a: ldc 2.0833
        // 140c: ldc_w -0.51052
        // 140f: ldc_w -0.38088
        // 1412: ldc_w 0.79745
        // 1415: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1418: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 141b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 141e: aastore
        // 141f: dup
        // 1420: bipush 12
        // 1422: new net/minecraft/client/animation/Keyframe
        // 1425: dup
        // 1426: ldc 2.125
        // 1428: ldc_w -0.51052
        // 142b: ldc_w -0.38088
        // 142e: ldc_w 0.79745
        // 1431: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1434: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1437: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 143a: aastore
        // 143b: dup
        // 143c: bipush 13
        // 143e: new net/minecraft/client/animation/Keyframe
        // 1441: dup
        // 1442: ldc 2.4583
        // 1444: ldc_w -0.51
        // 1447: ldc_w -0.38
        // 144a: ldc_w 0.8
        // 144d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1450: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1453: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1456: aastore
        // 1457: dup
        // 1458: bipush 14
        // 145a: new net/minecraft/client/animation/Keyframe
        // 145d: dup
        // 145e: ldc 2.875
        // 1460: fconst_0
        // 1461: fconst_0
        // 1462: fconst_0
        // 1463: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1466: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1469: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 146c: aastore
        // 146d: dup
        // 146e: bipush 15
        // 1470: new net/minecraft/client/animation/Keyframe
        // 1473: dup
        // 1474: ldc 3.0
        // 1476: fconst_0
        // 1477: fconst_0
        // 1478: fconst_0
        // 1479: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 147c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 147f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1482: aastore
        // 1483: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 1486: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1489: ldc "left_arm"
        // 148b: new net/minecraft/client/animation/AnimationChannel
        // 148e: dup
        // 148f: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 1492: bipush 25
        // 1494: anewarray 60
        // 1497: dup
        // 1498: bipush 0
        // 1499: new net/minecraft/client/animation/Keyframe
        // 149c: dup
        // 149d: fconst_0
        // 149e: fconst_0
        // 149f: fconst_0
        // 14a0: fconst_0
        // 14a1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 14a4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 14a7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 14aa: aastore
        // 14ab: dup
        // 14ac: bipush 1
        // 14ad: new net/minecraft/client/animation/Keyframe
        // 14b0: dup
        // 14b1: ldc 0.125
        // 14b3: fconst_0
        // 14b4: fconst_0
        // 14b5: fconst_0
        // 14b6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 14b9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 14bc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 14bf: aastore
        // 14c0: dup
        // 14c1: bipush 2
        // 14c2: new net/minecraft/client/animation/Keyframe
        // 14c5: dup
        // 14c6: ldc 0.2083
        // 14c8: ldc_w 25.0
        // 14cb: fconst_0
        // 14cc: ldc_w -37.5
        // 14cf: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 14d2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 14d5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 14d8: aastore
        // 14d9: dup
        // 14da: bipush 3
        // 14db: new net/minecraft/client/animation/Keyframe
        // 14de: dup
        // 14df: ldc 0.25
        // 14e1: ldc_w -21.59341
        // 14e4: ldc_w -12.60837
        // 14e7: ldc_w -45.69252
        // 14ea: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 14ed: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 14f0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 14f3: aastore
        // 14f4: dup
        // 14f5: bipush 4
        // 14f6: new net/minecraft/client/animation/Keyframe
        // 14f9: dup
        // 14fa: ldc 0.2917
        // 14fc: ldc_w -120.7755
        // 14ff: ldc_w -5.21988
        // 1502: ldc_w -2.02064
        // 1505: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1508: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 150b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 150e: aastore
        // 150f: dup
        // 1510: bipush 5
        // 1511: new net/minecraft/client/animation/Keyframe
        // 1514: dup
        // 1515: ldc 0.375
        // 1517: ldc_w -98.27419
        // 151a: ldc_w -1.79323
        // 151d: ldc_w -1.15048
        // 1520: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1523: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1526: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1529: aastore
        // 152a: dup
        // 152b: bipush 6
        // 152d: new net/minecraft/client/animation/Keyframe
        // 1530: dup
        // 1531: ldc 0.4167
        // 1533: ldc_w -93.27
        // 1536: ldc_w -1.79
        // 1539: ldc_w -1.15
        // 153c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 153f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1542: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1545: aastore
        // 1546: dup
        // 1547: bipush 7
        // 1549: new net/minecraft/client/animation/Keyframe
        // 154c: dup
        // 154d: ldc 0.5417
        // 154f: ldc_w -93.27419
        // 1552: ldc_w -1.79323
        // 1555: ldc_w -1.15048
        // 1558: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 155b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 155e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1561: aastore
        // 1562: dup
        // 1563: bipush 8
        // 1565: new net/minecraft/client/animation/Keyframe
        // 1568: dup
        // 1569: ldc 0.5833
        // 156b: ldc_w -93.55693
        // 156e: ldc_w -22.3224
        // 1571: ldc_w 3.64383
        // 1574: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1577: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 157a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 157d: aastore
        // 157e: dup
        // 157f: bipush 9
        // 1581: new net/minecraft/client/animation/Keyframe
        // 1584: dup
        // 1585: ldc_w 0.7083
        // 1588: ldc_w -93.55693
        // 158b: ldc_w -22.3224
        // 158e: ldc_w 3.64383
        // 1591: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1594: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1597: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 159a: aastore
        // 159b: dup
        // 159c: bipush 10
        // 159e: new net/minecraft/client/animation/Keyframe
        // 15a1: dup
        // 15a2: ldc 1.1667
        // 15a4: ldc_w -93.55693
        // 15a7: ldc_w -22.3224
        // 15aa: ldc_w 3.64383
        // 15ad: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 15b0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 15b3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 15b6: aastore
        // 15b7: dup
        // 15b8: bipush 11
        // 15ba: new net/minecraft/client/animation/Keyframe
        // 15bd: dup
        // 15be: ldc 1.2083
        // 15c0: ldc_w -95.75
        // 15c3: ldc_w -2.42
        // 15c6: ldc_w 5.97
        // 15c9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 15cc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 15cf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 15d2: aastore
        // 15d3: dup
        // 15d4: bipush 12
        // 15d6: new net/minecraft/client/animation/Keyframe
        // 15d9: dup
        // 15da: ldc_w 1.25
        // 15dd: ldc_w -98.4029
        // 15e0: ldc_w -17.39503
        // 15e3: ldc_w 6.85104
        // 15e6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 15e9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 15ec: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 15ef: aastore
        // 15f0: dup
        // 15f1: bipush 13
        // 15f3: new net/minecraft/client/animation/Keyframe
        // 15f6: dup
        // 15f7: ldc 1.2917
        // 15f9: ldc_w -101.24523
        // 15fc: ldc_w -29.87096
        // 15ff: ldc_w 7.69993
        // 1602: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1605: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1608: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 160b: aastore
        // 160c: dup
        // 160d: bipush 14
        // 160f: new net/minecraft/client/animation/Keyframe
        // 1612: dup
        // 1613: ldc 1.5833
        // 1615: ldc_w -101.25
        // 1618: ldc_w -29.87
        // 161b: ldc_w 7.7
        // 161e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1621: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1624: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1627: aastore
        // 1628: dup
        // 1629: bipush 15
        // 162b: new net/minecraft/client/animation/Keyframe
        // 162e: dup
        // 162f: ldc 1.6667
        // 1631: ldc_w -88.17772
        // 1634: ldc_w -42.09094
        // 1637: ldc_w 10.96195
        // 163a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 163d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1640: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1643: aastore
        // 1644: dup
        // 1645: bipush 16
        // 1647: new net/minecraft/client/animation/Keyframe
        // 164a: dup
        // 164b: ldc 1.8333
        // 164d: ldc_w -88.17772
        // 1650: ldc_w -42.09094
        // 1653: ldc_w 10.96195
        // 1656: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1659: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 165c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 165f: aastore
        // 1660: dup
        // 1661: bipush 17
        // 1663: new net/minecraft/client/animation/Keyframe
        // 1666: dup
        // 1667: ldc 2.0417
        // 1669: ldc_w -88.17772
        // 166c: ldc_w -42.09094
        // 166f: ldc_w 10.96195
        // 1672: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1675: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1678: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 167b: aastore
        // 167c: dup
        // 167d: bipush 18
        // 167f: new net/minecraft/client/animation/Keyframe
        // 1682: dup
        // 1683: ldc_w 2.25
        // 1686: ldc_w -88.17772
        // 1689: ldc_w -42.09094
        // 168c: ldc_w 10.96195
        // 168f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1692: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1695: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1698: aastore
        // 1699: dup
        // 169a: bipush 19
        // 169c: new net/minecraft/client/animation/Keyframe
        // 169f: dup
        // 16a0: ldc 2.2917
        // 16a2: ldc_w -88.17772
        // 16a5: ldc_w -42.09094
        // 16a8: ldc_w 10.96195
        // 16ab: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 16ae: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 16b1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 16b4: aastore
        // 16b5: dup
        // 16b6: bipush 20
        // 16b8: new net/minecraft/client/animation/Keyframe
        // 16bb: dup
        // 16bc: ldc_w 2.3333
        // 16bf: ldc_w -88.58526
        // 16c2: ldc_w -17.10045
        // 16c5: ldc_w 11.7676
        // 16c8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 16cb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 16ce: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 16d1: aastore
        // 16d2: dup
        // 16d3: bipush 21
        // 16d5: new net/minecraft/client/animation/Keyframe
        // 16d8: dup
        // 16d9: ldc 2.4583
        // 16db: ldc_w -88.59
        // 16de: ldc_w -17.1
        // 16e1: ldc_w 11.77
        // 16e4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 16e7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 16ea: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 16ed: aastore
        // 16ee: dup
        // 16ef: bipush 22
        // 16f1: new net/minecraft/client/animation/Keyframe
        // 16f4: dup
        // 16f5: ldc 2.5417
        // 16f7: ldc_w -46.59531
        // 16fa: ldc_w -16.13694
        // 16fd: ldc_w -3.85578
        // 1700: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1703: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1706: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1709: aastore
        // 170a: dup
        // 170b: bipush 23
        // 170d: new net/minecraft/client/animation/Keyframe
        // 1710: dup
        // 1711: ldc 2.875
        // 1713: fconst_0
        // 1714: fconst_0
        // 1715: fconst_0
        // 1716: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1719: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 171c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 171f: aastore
        // 1720: dup
        // 1721: bipush 24
        // 1723: new net/minecraft/client/animation/Keyframe
        // 1726: dup
        // 1727: ldc 3.0
        // 1729: fconst_0
        // 172a: fconst_0
        // 172b: fconst_0
        // 172c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 172f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1732: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1735: aastore
        // 1736: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 1739: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 173c: ldc "left_arm"
        // 173e: new net/minecraft/client/animation/AnimationChannel
        // 1741: dup
        // 1742: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 1745: bipush 10
        // 1747: anewarray 60
        // 174a: dup
        // 174b: bipush 0
        // 174c: new net/minecraft/client/animation/Keyframe
        // 174f: dup
        // 1750: fconst_0
        // 1751: fconst_0
        // 1752: fconst_0
        // 1753: fconst_0
        // 1754: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1757: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 175a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 175d: aastore
        // 175e: dup
        // 175f: bipush 1
        // 1760: new net/minecraft/client/animation/Keyframe
        // 1763: dup
        // 1764: ldc 0.125
        // 1766: fconst_0
        // 1767: fconst_0
        // 1768: fconst_0
        // 1769: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 176c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 176f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1772: aastore
        // 1773: dup
        // 1774: bipush 2
        // 1775: new net/minecraft/client/animation/Keyframe
        // 1778: dup
        // 1779: ldc 0.2083
        // 177b: fconst_0
        // 177c: fconst_0
        // 177d: fconst_0
        // 177e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1781: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1784: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1787: aastore
        // 1788: dup
        // 1789: bipush 3
        // 178a: new net/minecraft/client/animation/Keyframe
        // 178d: dup
        // 178e: ldc 0.4167
        // 1790: fconst_0
        // 1791: fconst_0
        // 1792: fconst_0
        // 1793: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1796: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1799: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 179c: aastore
        // 179d: dup
        // 179e: bipush 4
        // 179f: new net/minecraft/client/animation/Keyframe
        // 17a2: dup
        // 17a3: ldc 1.2083
        // 17a5: fconst_0
        // 17a6: fconst_0
        // 17a7: fconst_0
        // 17a8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 17ab: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 17ae: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 17b1: aastore
        // 17b2: dup
        // 17b3: bipush 5
        // 17b4: new net/minecraft/client/animation/Keyframe
        // 17b7: dup
        // 17b8: ldc 1.5833
        // 17ba: fconst_0
        // 17bb: fconst_0
        // 17bc: fconst_0
        // 17bd: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 17c0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 17c3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 17c6: aastore
        // 17c7: dup
        // 17c8: bipush 6
        // 17ca: new net/minecraft/client/animation/Keyframe
        // 17cd: dup
        // 17ce: ldc 1.6667
        // 17d0: ldc_w -0.00677
        // 17d3: ldc_w -0.76064
        // 17d6: ldc_w 3.19059
        // 17d9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 17dc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 17df: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 17e2: aastore
        // 17e3: dup
        // 17e4: bipush 7
        // 17e6: new net/minecraft/client/animation/Keyframe
        // 17e9: dup
        // 17ea: ldc 2.4583
        // 17ec: ldc_w 0.0512
        // 17ef: ldc_w -0.76176
        // 17f2: ldc_w 3.12882
        // 17f5: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 17f8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 17fb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 17fe: aastore
        // 17ff: dup
        // 1800: bipush 8
        // 1802: new net/minecraft/client/animation/Keyframe
        // 1805: dup
        // 1806: ldc 2.875
        // 1808: fconst_0
        // 1809: fconst_0
        // 180a: fconst_0
        // 180b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 180e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1811: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1814: aastore
        // 1815: dup
        // 1816: bipush 9
        // 1818: new net/minecraft/client/animation/Keyframe
        // 181b: dup
        // 181c: ldc 3.0
        // 181e: fconst_0
        // 181f: fconst_0
        // 1820: fconst_0
        // 1821: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1824: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1827: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 182a: aastore
        // 182b: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 182e: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1831: ldc "right_leg"
        // 1833: new net/minecraft/client/animation/AnimationChannel
        // 1836: dup
        // 1837: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 183a: bipush 13
        // 183c: anewarray 60
        // 183f: dup
        // 1840: bipush 0
        // 1841: new net/minecraft/client/animation/Keyframe
        // 1844: dup
        // 1845: fconst_0
        // 1846: fconst_0
        // 1847: fconst_0
        // 1848: fconst_0
        // 1849: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 184c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 184f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1852: aastore
        // 1853: dup
        // 1854: bipush 1
        // 1855: new net/minecraft/client/animation/Keyframe
        // 1858: dup
        // 1859: ldc 0.125
        // 185b: fconst_0
        // 185c: fconst_0
        // 185d: fconst_0
        // 185e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1861: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1864: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1867: aastore
        // 1868: dup
        // 1869: bipush 2
        // 186a: new net/minecraft/client/animation/Keyframe
        // 186d: dup
        // 186e: ldc 0.2083
        // 1870: ldc 7.5
        // 1872: fconst_0
        // 1873: fconst_0
        // 1874: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1877: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 187a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 187d: aastore
        // 187e: dup
        // 187f: bipush 3
        // 1880: new net/minecraft/client/animation/Keyframe
        // 1883: dup
        // 1884: ldc 2.125
        // 1886: ldc 7.5
        // 1888: fconst_0
        // 1889: fconst_0
        // 188a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 188d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1890: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1893: aastore
        // 1894: dup
        // 1895: bipush 4
        // 1896: new net/minecraft/client/animation/Keyframe
        // 1899: dup
        // 189a: ldc 2.1667
        // 189c: fconst_0
        // 189d: fconst_0
        // 189e: fconst_0
        // 189f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 18a2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 18a5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 18a8: aastore
        // 18a9: dup
        // 18aa: bipush 5
        // 18ab: new net/minecraft/client/animation/Keyframe
        // 18ae: dup
        // 18af: ldc 2.2917
        // 18b1: fconst_0
        // 18b2: fconst_0
        // 18b3: fconst_0
        // 18b4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 18b7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 18ba: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 18bd: aastore
        // 18be: dup
        // 18bf: bipush 6
        // 18c1: new net/minecraft/client/animation/Keyframe
        // 18c4: dup
        // 18c5: ldc 2.375
        // 18c7: ldc_w 2.5
        // 18ca: fconst_0
        // 18cb: fconst_0
        // 18cc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 18cf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 18d2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 18d5: aastore
        // 18d6: dup
        // 18d7: bipush 7
        // 18d9: new net/minecraft/client/animation/Keyframe
        // 18dc: dup
        // 18dd: ldc 2.4583
        // 18df: ldc 5.0
        // 18e1: fconst_0
        // 18e2: fconst_0
        // 18e3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 18e6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 18e9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 18ec: aastore
        // 18ed: dup
        // 18ee: bipush 8
        // 18f0: new net/minecraft/client/animation/Keyframe
        // 18f3: dup
        // 18f4: ldc 2.5417
        // 18f6: ldc 5.0
        // 18f8: fconst_0
        // 18f9: fconst_0
        // 18fa: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 18fd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1900: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1903: aastore
        // 1904: dup
        // 1905: bipush 9
        // 1907: new net/minecraft/client/animation/Keyframe
        // 190a: dup
        // 190b: ldc_w 2.5833
        // 190e: ldc 5.0
        // 1910: fconst_0
        // 1911: fconst_0
        // 1912: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1915: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1918: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 191b: aastore
        // 191c: dup
        // 191d: bipush 10
        // 191f: new net/minecraft/client/animation/Keyframe
        // 1922: dup
        // 1923: ldc 2.625
        // 1925: fconst_0
        // 1926: fconst_0
        // 1927: fconst_0
        // 1928: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 192b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 192e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1931: aastore
        // 1932: dup
        // 1933: bipush 11
        // 1935: new net/minecraft/client/animation/Keyframe
        // 1938: dup
        // 1939: ldc 2.875
        // 193b: fconst_0
        // 193c: fconst_0
        // 193d: fconst_0
        // 193e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1941: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1944: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1947: aastore
        // 1948: dup
        // 1949: bipush 12
        // 194b: new net/minecraft/client/animation/Keyframe
        // 194e: dup
        // 194f: ldc 3.0
        // 1951: fconst_0
        // 1952: fconst_0
        // 1953: fconst_0
        // 1954: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1957: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 195a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 195d: aastore
        // 195e: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 1961: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1964: ldc "right_leg"
        // 1966: new net/minecraft/client/animation/AnimationChannel
        // 1969: dup
        // 196a: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 196d: bipush 11
        // 196f: anewarray 60
        // 1972: dup
        // 1973: bipush 0
        // 1974: new net/minecraft/client/animation/Keyframe
        // 1977: dup
        // 1978: fconst_0
        // 1979: fconst_0
        // 197a: fconst_0
        // 197b: fconst_0
        // 197c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 197f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1982: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1985: aastore
        // 1986: dup
        // 1987: bipush 1
        // 1988: new net/minecraft/client/animation/Keyframe
        // 198b: dup
        // 198c: ldc 0.125
        // 198e: fconst_0
        // 198f: fconst_0
        // 1990: fconst_0
        // 1991: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1994: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1997: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 199a: aastore
        // 199b: dup
        // 199c: bipush 2
        // 199d: new net/minecraft/client/animation/Keyframe
        // 19a0: dup
        // 19a1: ldc 0.2083
        // 19a3: fconst_0
        // 19a4: fconst_0
        // 19a5: fconst_0
        // 19a6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 19a9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 19ac: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 19af: aastore
        // 19b0: dup
        // 19b1: bipush 3
        // 19b2: new net/minecraft/client/animation/Keyframe
        // 19b5: dup
        // 19b6: ldc 2.125
        // 19b8: fconst_0
        // 19b9: fconst_0
        // 19ba: fconst_0
        // 19bb: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 19be: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 19c1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 19c4: aastore
        // 19c5: dup
        // 19c6: bipush 4
        // 19c7: new net/minecraft/client/animation/Keyframe
        // 19ca: dup
        // 19cb: ldc 2.1667
        // 19cd: fconst_0
        // 19ce: fconst_0
        // 19cf: fconst_0
        // 19d0: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 19d3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 19d6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 19d9: aastore
        // 19da: dup
        // 19db: bipush 5
        // 19dc: new net/minecraft/client/animation/Keyframe
        // 19df: dup
        // 19e0: ldc 2.2917
        // 19e2: fconst_0
        // 19e3: fconst_0
        // 19e4: fconst_0
        // 19e5: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 19e8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 19eb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 19ee: aastore
        // 19ef: dup
        // 19f0: bipush 6
        // 19f2: new net/minecraft/client/animation/Keyframe
        // 19f5: dup
        // 19f6: ldc 2.375
        // 19f8: fconst_0
        // 19f9: ldc_w 0.0909
        // 19fc: ldc_w -0.10834
        // 19ff: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1a02: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1a05: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1a08: aastore
        // 1a09: dup
        // 1a0a: bipush 7
        // 1a0c: new net/minecraft/client/animation/Keyframe
        // 1a0f: dup
        // 1a10: ldc 2.4583
        // 1a12: fconst_0
        // 1a13: ldc_w 0.09
        // 1a16: ldc_w -0.11
        // 1a19: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1a1c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1a1f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1a22: aastore
        // 1a23: dup
        // 1a24: bipush 8
        // 1a26: new net/minecraft/client/animation/Keyframe
        // 1a29: dup
        // 1a2a: ldc 2.5417
        // 1a2c: fconst_0
        // 1a2d: ldc_w 0.09
        // 1a30: ldc_w -0.11
        // 1a33: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1a36: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1a39: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1a3c: aastore
        // 1a3d: dup
        // 1a3e: bipush 9
        // 1a40: new net/minecraft/client/animation/Keyframe
        // 1a43: dup
        // 1a44: ldc 2.875
        // 1a46: fconst_0
        // 1a47: fconst_0
        // 1a48: fconst_0
        // 1a49: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1a4c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1a4f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1a52: aastore
        // 1a53: dup
        // 1a54: bipush 10
        // 1a56: new net/minecraft/client/animation/Keyframe
        // 1a59: dup
        // 1a5a: ldc 3.0
        // 1a5c: fconst_0
        // 1a5d: fconst_0
        // 1a5e: fconst_0
        // 1a5f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1a62: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1a65: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1a68: aastore
        // 1a69: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 1a6c: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1a6f: ldc "left_leg"
        // 1a71: new net/minecraft/client/animation/AnimationChannel
        // 1a74: dup
        // 1a75: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 1a78: bipush 12
        // 1a7a: anewarray 60
        // 1a7d: dup
        // 1a7e: bipush 0
        // 1a7f: new net/minecraft/client/animation/Keyframe
        // 1a82: dup
        // 1a83: fconst_0
        // 1a84: fconst_0
        // 1a85: fconst_0
        // 1a86: fconst_0
        // 1a87: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1a8a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1a8d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1a90: aastore
        // 1a91: dup
        // 1a92: bipush 1
        // 1a93: new net/minecraft/client/animation/Keyframe
        // 1a96: dup
        // 1a97: ldc 0.125
        // 1a99: fconst_0
        // 1a9a: fconst_0
        // 1a9b: fconst_0
        // 1a9c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1a9f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1aa2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1aa5: aastore
        // 1aa6: dup
        // 1aa7: bipush 2
        // 1aa8: new net/minecraft/client/animation/Keyframe
        // 1aab: dup
        // 1aac: ldc 0.2083
        // 1aae: ldc -10.0
        // 1ab0: fconst_0
        // 1ab1: fconst_0
        // 1ab2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1ab5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1ab8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1abb: aastore
        // 1abc: dup
        // 1abd: bipush 3
        // 1abe: new net/minecraft/client/animation/Keyframe
        // 1ac1: dup
        // 1ac2: ldc 2.125
        // 1ac4: ldc -10.0
        // 1ac6: fconst_0
        // 1ac7: fconst_0
        // 1ac8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1acb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1ace: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1ad1: aastore
        // 1ad2: dup
        // 1ad3: bipush 4
        // 1ad4: new net/minecraft/client/animation/Keyframe
        // 1ad7: dup
        // 1ad8: ldc 2.1667
        // 1ada: fconst_0
        // 1adb: fconst_0
        // 1adc: fconst_0
        // 1add: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1ae0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1ae3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1ae6: aastore
        // 1ae7: dup
        // 1ae8: bipush 5
        // 1ae9: new net/minecraft/client/animation/Keyframe
        // 1aec: dup
        // 1aed: ldc 2.2917
        // 1aef: fconst_0
        // 1af0: fconst_0
        // 1af1: fconst_0
        // 1af2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1af5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1af8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1afb: aastore
        // 1afc: dup
        // 1afd: bipush 6
        // 1aff: new net/minecraft/client/animation/Keyframe
        // 1b02: dup
        // 1b03: ldc 2.375
        // 1b05: ldc_w 2.5
        // 1b08: fconst_0
        // 1b09: fconst_0
        // 1b0a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1b0d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1b10: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1b13: aastore
        // 1b14: dup
        // 1b15: bipush 7
        // 1b17: new net/minecraft/client/animation/Keyframe
        // 1b1a: dup
        // 1b1b: ldc 2.4583
        // 1b1d: ldc 5.0
        // 1b1f: fconst_0
        // 1b20: fconst_0
        // 1b21: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1b24: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1b27: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1b2a: aastore
        // 1b2b: dup
        // 1b2c: bipush 8
        // 1b2e: new net/minecraft/client/animation/Keyframe
        // 1b31: dup
        // 1b32: ldc 2.5417
        // 1b34: ldc 5.0
        // 1b36: fconst_0
        // 1b37: fconst_0
        // 1b38: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1b3b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1b3e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1b41: aastore
        // 1b42: dup
        // 1b43: bipush 9
        // 1b45: new net/minecraft/client/animation/Keyframe
        // 1b48: dup
        // 1b49: ldc_w 2.5833
        // 1b4c: ldc 5.0
        // 1b4e: fconst_0
        // 1b4f: fconst_0
        // 1b50: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1b53: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1b56: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1b59: aastore
        // 1b5a: dup
        // 1b5b: bipush 10
        // 1b5d: new net/minecraft/client/animation/Keyframe
        // 1b60: dup
        // 1b61: ldc 2.625
        // 1b63: fconst_0
        // 1b64: fconst_0
        // 1b65: fconst_0
        // 1b66: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1b69: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1b6c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1b6f: aastore
        // 1b70: dup
        // 1b71: bipush 11
        // 1b73: new net/minecraft/client/animation/Keyframe
        // 1b76: dup
        // 1b77: ldc 3.0
        // 1b79: fconst_0
        // 1b7a: fconst_0
        // 1b7b: fconst_0
        // 1b7c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1b7f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1b82: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1b85: aastore
        // 1b86: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 1b89: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1b8c: ldc "left_leg"
        // 1b8e: new net/minecraft/client/animation/AnimationChannel
        // 1b91: dup
        // 1b92: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 1b95: bipush 10
        // 1b97: anewarray 60
        // 1b9a: dup
        // 1b9b: bipush 0
        // 1b9c: new net/minecraft/client/animation/Keyframe
        // 1b9f: dup
        // 1ba0: fconst_0
        // 1ba1: fconst_0
        // 1ba2: fconst_0
        // 1ba3: fconst_0
        // 1ba4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1ba7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1baa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1bad: aastore
        // 1bae: dup
        // 1baf: bipush 1
        // 1bb0: new net/minecraft/client/animation/Keyframe
        // 1bb3: dup
        // 1bb4: ldc 0.125
        // 1bb6: fconst_0
        // 1bb7: fconst_0
        // 1bb8: fconst_0
        // 1bb9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1bbc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1bbf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1bc2: aastore
        // 1bc3: dup
        // 1bc4: bipush 2
        // 1bc5: new net/minecraft/client/animation/Keyframe
        // 1bc8: dup
        // 1bc9: ldc 0.2083
        // 1bcb: fconst_0
        // 1bcc: fconst_0
        // 1bcd: fconst_0
        // 1bce: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1bd1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1bd4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1bd7: aastore
        // 1bd8: dup
        // 1bd9: bipush 3
        // 1bda: new net/minecraft/client/animation/Keyframe
        // 1bdd: dup
        // 1bde: ldc 2.125
        // 1be0: fconst_0
        // 1be1: fconst_0
        // 1be2: fconst_0
        // 1be3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1be6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1be9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1bec: aastore
        // 1bed: dup
        // 1bee: bipush 4
        // 1bef: new net/minecraft/client/animation/Keyframe
        // 1bf2: dup
        // 1bf3: ldc 2.1667
        // 1bf5: fconst_0
        // 1bf6: fconst_0
        // 1bf7: fconst_0
        // 1bf8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1bfb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1bfe: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1c01: aastore
        // 1c02: dup
        // 1c03: bipush 5
        // 1c04: new net/minecraft/client/animation/Keyframe
        // 1c07: dup
        // 1c08: ldc 2.2917
        // 1c0a: fconst_0
        // 1c0b: fconst_0
        // 1c0c: fconst_0
        // 1c0d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1c10: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1c13: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1c16: aastore
        // 1c17: dup
        // 1c18: bipush 6
        // 1c1a: new net/minecraft/client/animation/Keyframe
        // 1c1d: dup
        // 1c1e: ldc 2.375
        // 1c20: fconst_0
        // 1c21: ldc_w 0.0909
        // 1c24: ldc_w -0.10834
        // 1c27: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1c2a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1c2d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1c30: aastore
        // 1c31: dup
        // 1c32: bipush 7
        // 1c34: new net/minecraft/client/animation/Keyframe
        // 1c37: dup
        // 1c38: ldc 2.4583
        // 1c3a: fconst_0
        // 1c3b: ldc_w 0.09
        // 1c3e: ldc_w -0.11
        // 1c41: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1c44: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1c47: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1c4a: aastore
        // 1c4b: dup
        // 1c4c: bipush 8
        // 1c4e: new net/minecraft/client/animation/Keyframe
        // 1c51: dup
        // 1c52: ldc 2.5417
        // 1c54: fconst_0
        // 1c55: ldc_w 0.09
        // 1c58: ldc_w -0.11
        // 1c5b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1c5e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1c61: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1c64: aastore
        // 1c65: dup
        // 1c66: bipush 9
        // 1c68: new net/minecraft/client/animation/Keyframe
        // 1c6b: dup
        // 1c6c: ldc 3.0
        // 1c6e: fconst_0
        // 1c6f: fconst_0
        // 1c70: fconst_0
        // 1c71: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1c74: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1c77: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1c7a: aastore
        // 1c7b: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 1c7e: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1c81: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.build ()Lnet/minecraft/client/animation/AnimationDefinition;
        // 1c84: putstatic net/minecraft/client/animation/definitions/CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_ITEM_DROP Lnet/minecraft/client/animation/AnimationDefinition;
        // 1c87: ldc 3.0
        // 1c89: invokestatic net/minecraft/client/animation/AnimationDefinition$Builder.withLength (F)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1c8c: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.looping ()Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1c8f: ldc "body"
        // 1c91: new net/minecraft/client/animation/AnimationChannel
        // 1c94: dup
        // 1c95: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 1c98: bipush 25
        // 1c9a: anewarray 60
        // 1c9d: dup
        // 1c9e: bipush 0
        // 1c9f: new net/minecraft/client/animation/Keyframe
        // 1ca2: dup
        // 1ca3: fconst_0
        // 1ca4: fconst_0
        // 1ca5: fconst_0
        // 1ca6: fconst_0
        // 1ca7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1caa: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1cad: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1cb0: aastore
        // 1cb1: dup
        // 1cb2: bipush 1
        // 1cb3: new net/minecraft/client/animation/Keyframe
        // 1cb6: dup
        // 1cb7: ldc 0.125
        // 1cb9: fconst_0
        // 1cba: fconst_0
        // 1cbb: fconst_0
        // 1cbc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1cbf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1cc2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1cc5: aastore
        // 1cc6: dup
        // 1cc7: bipush 2
        // 1cc8: new net/minecraft/client/animation/Keyframe
        // 1ccb: dup
        // 1ccc: ldc 0.1667
        // 1cce: ldc 18.0
        // 1cd0: fconst_0
        // 1cd1: fconst_0
        // 1cd2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1cd5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1cd8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1cdb: aastore
        // 1cdc: dup
        // 1cdd: bipush 3
        // 1cde: new net/minecraft/client/animation/Keyframe
        // 1ce1: dup
        // 1ce2: ldc 0.2917
        // 1ce4: ldc 24.0
        // 1ce6: fconst_0
        // 1ce7: fconst_0
        // 1ce8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1ceb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1cee: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1cf1: aastore
        // 1cf2: dup
        // 1cf3: bipush 4
        // 1cf4: new net/minecraft/client/animation/Keyframe
        // 1cf7: dup
        // 1cf8: ldc 0.375
        // 1cfa: ldc 15.0
        // 1cfc: fconst_0
        // 1cfd: fconst_0
        // 1cfe: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1d01: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1d04: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1d07: aastore
        // 1d08: dup
        // 1d09: bipush 5
        // 1d0a: new net/minecraft/client/animation/Keyframe
        // 1d0d: dup
        // 1d0e: ldc 0.4167
        // 1d10: ldc 12.5
        // 1d12: fconst_0
        // 1d13: fconst_0
        // 1d14: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1d17: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1d1a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1d1d: aastore
        // 1d1e: dup
        // 1d1f: bipush 6
        // 1d21: new net/minecraft/client/animation/Keyframe
        // 1d24: dup
        // 1d25: ldc 0.5833
        // 1d27: ldc 12.5
        // 1d29: fconst_0
        // 1d2a: fconst_0
        // 1d2b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1d2e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1d31: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1d34: aastore
        // 1d35: dup
        // 1d36: bipush 7
        // 1d38: new net/minecraft/client/animation/Keyframe
        // 1d3b: dup
        // 1d3c: ldc 0.75
        // 1d3e: ldc 12.5
        // 1d40: fconst_0
        // 1d41: fconst_0
        // 1d42: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1d45: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1d48: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1d4b: aastore
        // 1d4c: dup
        // 1d4d: bipush 8
        // 1d4f: new net/minecraft/client/animation/Keyframe
        // 1d52: dup
        // 1d53: ldc 0.8333
        // 1d55: ldc 14.72765
        // 1d57: ldc -31.63886
        // 1d59: ldc -7.85085
        // 1d5b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1d5e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1d61: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1d64: aastore
        // 1d65: dup
        // 1d66: bipush 9
        // 1d68: new net/minecraft/client/animation/Keyframe
        // 1d6b: dup
        // 1d6c: ldc 0.9167
        // 1d6e: ldc 14.72765
        // 1d70: ldc -31.63886
        // 1d72: ldc -7.85085
        // 1d74: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1d77: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1d7a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1d7d: aastore
        // 1d7e: dup
        // 1d7f: bipush 10
        // 1d81: new net/minecraft/client/animation/Keyframe
        // 1d84: dup
        // 1d85: ldc 1.0417
        // 1d87: ldc 14.72765
        // 1d89: ldc -31.63886
        // 1d8b: ldc -7.85085
        // 1d8d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1d90: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1d93: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1d96: aastore
        // 1d97: dup
        // 1d98: bipush 11
        // 1d9a: new net/minecraft/client/animation/Keyframe
        // 1d9d: dup
        // 1d9e: ldc 1.125
        // 1da0: ldc 12.40525
        // 1da2: ldc -4.4E-4
        // 1da4: ldc 0.00829
        // 1da6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1da9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1dac: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1daf: aastore
        // 1db0: dup
        // 1db1: bipush 12
        // 1db3: new net/minecraft/client/animation/Keyframe
        // 1db6: dup
        // 1db7: ldc 1.2083
        // 1db9: ldc 12.40525
        // 1dbb: ldc -4.4E-4
        // 1dbd: ldc 0.00829
        // 1dbf: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1dc2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1dc5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1dc8: aastore
        // 1dc9: dup
        // 1dca: bipush 13
        // 1dcc: new net/minecraft/client/animation/Keyframe
        // 1dcf: dup
        // 1dd0: ldc 1.2917
        // 1dd2: ldc 13.92716
        // 1dd4: ldc 26.80536
        // 1dd6: ldc 6.38918
        // 1dd8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1ddb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1dde: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1de1: aastore
        // 1de2: dup
        // 1de3: bipush 14
        // 1de5: new net/minecraft/client/animation/Keyframe
        // 1de8: dup
        // 1de9: ldc 1.625
        // 1deb: ldc 13.93
        // 1ded: ldc 26.81
        // 1def: ldc 6.39
        // 1df1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1df4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1df7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1dfa: aastore
        // 1dfb: dup
        // 1dfc: bipush 15
        // 1dfe: new net/minecraft/client/animation/Keyframe
        // 1e01: dup
        // 1e02: ldc 1.6667
        // 1e04: ldc 21.43
        // 1e06: ldc 26.81
        // 1e08: ldc 6.39
        // 1e0a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1e0d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1e10: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1e13: aastore
        // 1e14: dup
        // 1e15: bipush 16
        // 1e17: new net/minecraft/client/animation/Keyframe
        // 1e1a: dup
        // 1e1b: ldc 1.7917
        // 1e1d: ldc 21.43
        // 1e1f: ldc 26.81
        // 1e21: ldc 6.39
        // 1e23: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1e26: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1e29: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1e2c: aastore
        // 1e2d: dup
        // 1e2e: bipush 17
        // 1e30: new net/minecraft/client/animation/Keyframe
        // 1e33: dup
        // 1e34: ldc 1.8333
        // 1e36: ldc 13.93
        // 1e38: ldc 26.81
        // 1e3a: ldc 6.39
        // 1e3c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1e3f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1e42: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1e45: aastore
        // 1e46: dup
        // 1e47: bipush 18
        // 1e49: new net/minecraft/client/animation/Keyframe
        // 1e4c: dup
        // 1e4d: ldc 2.0417
        // 1e4f: ldc 13.93
        // 1e51: ldc 26.81
        // 1e53: ldc 6.39
        // 1e55: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1e58: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1e5b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1e5e: aastore
        // 1e5f: dup
        // 1e60: bipush 19
        // 1e62: new net/minecraft/client/animation/Keyframe
        // 1e65: dup
        // 1e66: ldc 2.1667
        // 1e68: ldc 12.40725
        // 1e6a: fconst_0
        // 1e6b: ldc 0.00783
        // 1e6d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1e70: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1e73: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1e76: aastore
        // 1e77: dup
        // 1e78: bipush 20
        // 1e7a: new net/minecraft/client/animation/Keyframe
        // 1e7d: dup
        // 1e7e: ldc_w 2.25
        // 1e81: fconst_0
        // 1e82: fconst_0
        // 1e83: fconst_0
        // 1e84: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1e87: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1e8a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1e8d: aastore
        // 1e8e: dup
        // 1e8f: bipush 21
        // 1e91: new net/minecraft/client/animation/Keyframe
        // 1e94: dup
        // 1e95: ldc_w 2.3333
        // 1e98: ldc -2.5
        // 1e9a: fconst_0
        // 1e9b: fconst_0
        // 1e9c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1e9f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1ea2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1ea5: aastore
        // 1ea6: dup
        // 1ea7: bipush 22
        // 1ea9: new net/minecraft/client/animation/Keyframe
        // 1eac: dup
        // 1ead: ldc_w 2.5
        // 1eb0: fconst_0
        // 1eb1: fconst_0
        // 1eb2: fconst_0
        // 1eb3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1eb6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1eb9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1ebc: aastore
        // 1ebd: dup
        // 1ebe: bipush 23
        // 1ec0: new net/minecraft/client/animation/Keyframe
        // 1ec3: dup
        // 1ec4: ldc 2.875
        // 1ec6: fconst_0
        // 1ec7: fconst_0
        // 1ec8: fconst_0
        // 1ec9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1ecc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1ecf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1ed2: aastore
        // 1ed3: dup
        // 1ed4: bipush 24
        // 1ed6: new net/minecraft/client/animation/Keyframe
        // 1ed9: dup
        // 1eda: ldc 3.0
        // 1edc: fconst_0
        // 1edd: fconst_0
        // 1ede: fconst_0
        // 1edf: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 1ee2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1ee5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1ee8: aastore
        // 1ee9: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 1eec: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 1eef: ldc "body"
        // 1ef1: new net/minecraft/client/animation/AnimationChannel
        // 1ef4: dup
        // 1ef5: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 1ef8: bipush 14
        // 1efa: anewarray 60
        // 1efd: dup
        // 1efe: bipush 0
        // 1eff: new net/minecraft/client/animation/Keyframe
        // 1f02: dup
        // 1f03: fconst_0
        // 1f04: fconst_0
        // 1f05: fconst_0
        // 1f06: fconst_0
        // 1f07: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1f0a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1f0d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1f10: aastore
        // 1f11: dup
        // 1f12: bipush 1
        // 1f13: new net/minecraft/client/animation/Keyframe
        // 1f16: dup
        // 1f17: ldc 0.125
        // 1f19: fconst_0
        // 1f1a: fconst_0
        // 1f1b: fconst_0
        // 1f1c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1f1f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1f22: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1f25: aastore
        // 1f26: dup
        // 1f27: bipush 2
        // 1f28: new net/minecraft/client/animation/Keyframe
        // 1f2b: dup
        // 1f2c: ldc 0.2083
        // 1f2e: fconst_0
        // 1f2f: ldc 0.6
        // 1f31: fconst_0
        // 1f32: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1f35: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1f38: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1f3b: aastore
        // 1f3c: dup
        // 1f3d: bipush 3
        // 1f3e: new net/minecraft/client/animation/Keyframe
        // 1f41: dup
        // 1f42: ldc 0.4167
        // 1f44: fconst_0
        // 1f45: ldc 0.5
        // 1f47: fconst_0
        // 1f48: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1f4b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1f4e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1f51: aastore
        // 1f52: dup
        // 1f53: bipush 4
        // 1f54: new net/minecraft/client/animation/Keyframe
        // 1f57: dup
        // 1f58: ldc 1.625
        // 1f5a: fconst_0
        // 1f5b: ldc 0.4
        // 1f5d: fconst_0
        // 1f5e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1f61: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1f64: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1f67: aastore
        // 1f68: dup
        // 1f69: bipush 5
        // 1f6a: new net/minecraft/client/animation/Keyframe
        // 1f6d: dup
        // 1f6e: ldc 1.6667
        // 1f70: ldc -0.01805
        // 1f72: ldc 0.88303
        // 1f74: ldc -0.09783
        // 1f76: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1f79: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1f7c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1f7f: aastore
        // 1f80: dup
        // 1f81: bipush 6
        // 1f83: new net/minecraft/client/animation/Keyframe
        // 1f86: dup
        // 1f87: ldc 1.7917
        // 1f89: ldc -0.01805
        // 1f8b: ldc 0.88303
        // 1f8d: ldc -0.09783
        // 1f8f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1f92: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1f95: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1f98: aastore
        // 1f99: dup
        // 1f9a: bipush 7
        // 1f9c: new net/minecraft/client/animation/Keyframe
        // 1f9f: dup
        // 1fa0: ldc 1.8333
        // 1fa2: fconst_0
        // 1fa3: ldc 0.6
        // 1fa5: fconst_0
        // 1fa6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1fa9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1fac: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1faf: aastore
        // 1fb0: dup
        // 1fb1: bipush 8
        // 1fb3: new net/minecraft/client/animation/Keyframe
        // 1fb6: dup
        // 1fb7: ldc 2.0417
        // 1fb9: fconst_0
        // 1fba: ldc 0.6
        // 1fbc: fconst_0
        // 1fbd: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1fc0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1fc3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1fc6: aastore
        // 1fc7: dup
        // 1fc8: bipush 9
        // 1fca: new net/minecraft/client/animation/Keyframe
        // 1fcd: dup
        // 1fce: ldc_w 2.25
        // 1fd1: fconst_0
        // 1fd2: fconst_0
        // 1fd3: fconst_0
        // 1fd4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1fd7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1fda: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1fdd: aastore
        // 1fde: dup
        // 1fdf: bipush 10
        // 1fe1: new net/minecraft/client/animation/Keyframe
        // 1fe4: dup
        // 1fe5: ldc_w 2.3333
        // 1fe8: fconst_0
        // 1fe9: fconst_0
        // 1fea: fconst_0
        // 1feb: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 1fee: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 1ff1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 1ff4: aastore
        // 1ff5: dup
        // 1ff6: bipush 11
        // 1ff8: new net/minecraft/client/animation/Keyframe
        // 1ffb: dup
        // 1ffc: ldc_w 2.5
        // 1fff: fconst_0
        // 2000: fconst_0
        // 2001: fconst_0
        // 2002: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2005: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2008: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 200b: aastore
        // 200c: dup
        // 200d: bipush 12
        // 200f: new net/minecraft/client/animation/Keyframe
        // 2012: dup
        // 2013: ldc 2.875
        // 2015: fconst_0
        // 2016: fconst_0
        // 2017: fconst_0
        // 2018: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 201b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 201e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2021: aastore
        // 2022: dup
        // 2023: bipush 13
        // 2025: new net/minecraft/client/animation/Keyframe
        // 2028: dup
        // 2029: ldc 3.0
        // 202b: fconst_0
        // 202c: fconst_0
        // 202d: fconst_0
        // 202e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2031: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2034: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2037: aastore
        // 2038: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 203b: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 203e: ldc "head"
        // 2040: new net/minecraft/client/animation/AnimationChannel
        // 2043: dup
        // 2044: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 2047: bipush 34
        // 2049: anewarray 60
        // 204c: dup
        // 204d: bipush 0
        // 204e: new net/minecraft/client/animation/Keyframe
        // 2051: dup
        // 2052: fconst_0
        // 2053: fconst_0
        // 2054: fconst_0
        // 2055: fconst_0
        // 2056: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2059: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 205c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 205f: aastore
        // 2060: dup
        // 2061: bipush 1
        // 2062: new net/minecraft/client/animation/Keyframe
        // 2065: dup
        // 2066: ldc 0.125
        // 2068: fconst_0
        // 2069: fconst_0
        // 206a: fconst_0
        // 206b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 206e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2071: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2074: aastore
        // 2075: dup
        // 2076: bipush 2
        // 2077: new net/minecraft/client/animation/Keyframe
        // 207a: dup
        // 207b: ldc 0.1667
        // 207d: ldc -20.0
        // 207f: fconst_0
        // 2080: fconst_0
        // 2081: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2084: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2087: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 208a: aastore
        // 208b: dup
        // 208c: bipush 3
        // 208d: new net/minecraft/client/animation/Keyframe
        // 2090: dup
        // 2091: ldc 0.2083
        // 2093: ldc -20.0
        // 2095: fconst_0
        // 2096: fconst_0
        // 2097: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 209a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 209d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 20a0: aastore
        // 20a1: dup
        // 20a2: bipush 4
        // 20a3: new net/minecraft/client/animation/Keyframe
        // 20a6: dup
        // 20a7: ldc 0.25
        // 20a9: ldc -2.5
        // 20ab: fconst_0
        // 20ac: fconst_0
        // 20ad: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 20b0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 20b3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 20b6: aastore
        // 20b7: dup
        // 20b8: bipush 5
        // 20b9: new net/minecraft/client/animation/Keyframe
        // 20bc: dup
        // 20bd: ldc 0.2917
        // 20bf: ldc -5.0
        // 20c1: fconst_0
        // 20c2: fconst_0
        // 20c3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 20c6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 20c9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 20cc: aastore
        // 20cd: dup
        // 20ce: bipush 6
        // 20d0: new net/minecraft/client/animation/Keyframe
        // 20d3: dup
        // 20d4: ldc 0.375
        // 20d6: fconst_0
        // 20d7: fconst_0
        // 20d8: fconst_0
        // 20d9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 20dc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 20df: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 20e2: aastore
        // 20e3: dup
        // 20e4: bipush 7
        // 20e6: new net/minecraft/client/animation/Keyframe
        // 20e9: dup
        // 20ea: ldc 0.4167
        // 20ec: fconst_0
        // 20ed: fconst_0
        // 20ee: fconst_0
        // 20ef: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 20f2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 20f5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 20f8: aastore
        // 20f9: dup
        // 20fa: bipush 8
        // 20fc: new net/minecraft/client/animation/Keyframe
        // 20ff: dup
        // 2100: ldc 0.5833
        // 2102: fconst_0
        // 2103: fconst_0
        // 2104: fconst_0
        // 2105: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2108: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 210b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 210e: aastore
        // 210f: dup
        // 2110: bipush 9
        // 2112: new net/minecraft/client/animation/Keyframe
        // 2115: dup
        // 2116: ldc 0.6667
        // 2118: fconst_0
        // 2119: ldc -20.0
        // 211b: fconst_0
        // 211c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 211f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2122: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2125: aastore
        // 2126: dup
        // 2127: bipush 10
        // 2129: new net/minecraft/client/animation/Keyframe
        // 212c: dup
        // 212d: ldc 0.75
        // 212f: fconst_0
        // 2130: ldc -20.0
        // 2132: fconst_0
        // 2133: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2136: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2139: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 213c: aastore
        // 213d: dup
        // 213e: bipush 11
        // 2140: new net/minecraft/client/animation/Keyframe
        // 2143: dup
        // 2144: ldc 0.8333
        // 2146: fconst_0
        // 2147: ldc 10.0
        // 2149: fconst_0
        // 214a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 214d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2150: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2153: aastore
        // 2154: dup
        // 2155: bipush 12
        // 2157: new net/minecraft/client/animation/Keyframe
        // 215a: dup
        // 215b: ldc 1.0417
        // 215d: fconst_0
        // 215e: ldc 10.0
        // 2160: fconst_0
        // 2161: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2164: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2167: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 216a: aastore
        // 216b: dup
        // 216c: bipush 13
        // 216e: new net/minecraft/client/animation/Keyframe
        // 2171: dup
        // 2172: ldc 1.1667
        // 2174: fconst_0
        // 2175: ldc 10.0
        // 2177: fconst_0
        // 2178: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 217b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 217e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2181: aastore
        // 2182: dup
        // 2183: bipush 14
        // 2185: new net/minecraft/client/animation/Keyframe
        // 2188: dup
        // 2189: ldc 1.2083
        // 218b: fconst_0
        // 218c: ldc 27.5
        // 218e: fconst_0
        // 218f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2192: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2195: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2198: aastore
        // 2199: dup
        // 219a: bipush 15
        // 219c: new net/minecraft/client/animation/Keyframe
        // 219f: dup
        // 21a0: ldc 1.2917
        // 21a2: fconst_0
        // 21a3: fconst_0
        // 21a4: fconst_0
        // 21a5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 21a8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 21ab: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 21ae: aastore
        // 21af: dup
        // 21b0: bipush 16
        // 21b2: new net/minecraft/client/animation/Keyframe
        // 21b5: dup
        // 21b6: ldc 1.4167
        // 21b8: fconst_0
        // 21b9: fconst_0
        // 21ba: fconst_0
        // 21bb: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 21be: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 21c1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 21c4: aastore
        // 21c5: dup
        // 21c6: bipush 17
        // 21c8: new net/minecraft/client/animation/Keyframe
        // 21cb: dup
        // 21cc: ldc 1.4583
        // 21ce: fconst_0
        // 21cf: fconst_0
        // 21d0: fconst_0
        // 21d1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 21d4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 21d7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 21da: aastore
        // 21db: dup
        // 21dc: bipush 18
        // 21de: new net/minecraft/client/animation/Keyframe
        // 21e1: dup
        // 21e2: ldc 1.5
        // 21e4: fconst_0
        // 21e5: ldc -2.5
        // 21e7: fconst_0
        // 21e8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 21eb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 21ee: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 21f1: aastore
        // 21f2: dup
        // 21f3: bipush 19
        // 21f5: new net/minecraft/client/animation/Keyframe
        // 21f8: dup
        // 21f9: ldc 1.625
        // 21fb: fconst_0
        // 21fc: ldc -2.5
        // 21fe: fconst_0
        // 21ff: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2202: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2205: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2208: aastore
        // 2209: dup
        // 220a: bipush 20
        // 220c: new net/minecraft/client/animation/Keyframe
        // 220f: dup
        // 2210: ldc 1.6667
        // 2212: ldc 9.73588
        // 2214: ldc -1.93433
        // 2216: ldc -3.73384
        // 2218: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 221b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 221e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2221: aastore
        // 2222: dup
        // 2223: bipush 21
        // 2225: new net/minecraft/client/animation/Keyframe
        // 2228: dup
        // 2229: ldc 1.7083
        // 222b: ldc 9.73588
        // 222d: ldc -1.93433
        // 222f: ldc -3.73384
        // 2231: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2234: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2237: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 223a: aastore
        // 223b: dup
        // 223c: bipush 22
        // 223e: new net/minecraft/client/animation/Keyframe
        // 2241: dup
        // 2242: ldc 1.7917
        // 2244: ldc 10.15255
        // 2246: ldc -1.93433
        // 2248: ldc -3.73384
        // 224a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 224d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2250: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2253: aastore
        // 2254: dup
        // 2255: bipush 23
        // 2257: new net/minecraft/client/animation/Keyframe
        // 225a: dup
        // 225b: ldc 1.8333
        // 225d: ldc 17.86088
        // 225f: ldc -1.93433
        // 2261: ldc -3.73384
        // 2263: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2266: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2269: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 226c: aastore
        // 226d: dup
        // 226e: bipush 24
        // 2270: new net/minecraft/client/animation/Keyframe
        // 2273: dup
        // 2274: ldc 1.875
        // 2276: ldc 17.23588
        // 2278: ldc -1.93433
        // 227a: ldc -3.73384
        // 227c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 227f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2282: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2285: aastore
        // 2286: dup
        // 2287: bipush 25
        // 2289: new net/minecraft/client/animation/Keyframe
        // 228c: dup
        // 228d: ldc 1.9167
        // 228f: ldc 17.23588
        // 2291: ldc -1.93433
        // 2293: ldc -3.73384
        // 2295: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2298: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 229b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 229e: aastore
        // 229f: dup
        // 22a0: bipush 26
        // 22a2: new net/minecraft/client/animation/Keyframe
        // 22a5: dup
        // 22a6: ldc 2.0417
        // 22a8: ldc 17.23588
        // 22aa: ldc -1.93433
        // 22ac: ldc -3.73384
        // 22ae: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 22b1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 22b4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 22b7: aastore
        // 22b8: dup
        // 22b9: bipush 27
        // 22bb: new net/minecraft/client/animation/Keyframe
        // 22be: dup
        // 22bf: ldc 2.0833
        // 22c1: ldc -0.26
        // 22c3: ldc -1.93
        // 22c5: ldc -3.73
        // 22c7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 22ca: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 22cd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 22d0: aastore
        // 22d1: dup
        // 22d2: bipush 28
        // 22d4: new net/minecraft/client/animation/Keyframe
        // 22d7: dup
        // 22d8: ldc_w 2.25
        // 22db: fconst_0
        // 22dc: fconst_0
        // 22dd: fconst_0
        // 22de: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 22e1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 22e4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 22e7: aastore
        // 22e8: dup
        // 22e9: bipush 29
        // 22eb: new net/minecraft/client/animation/Keyframe
        // 22ee: dup
        // 22ef: ldc 2.2917
        // 22f1: ldc_w 1.25
        // 22f4: fconst_0
        // 22f5: fconst_0
        // 22f6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 22f9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 22fc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 22ff: aastore
        // 2300: dup
        // 2301: bipush 30
        // 2303: new net/minecraft/client/animation/Keyframe
        // 2306: dup
        // 2307: ldc_w 2.3333
        // 230a: ldc_w 2.5
        // 230d: fconst_0
        // 230e: fconst_0
        // 230f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2312: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2315: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2318: aastore
        // 2319: dup
        // 231a: bipush 31
        // 231c: new net/minecraft/client/animation/Keyframe
        // 231f: dup
        // 2320: ldc 2.6667
        // 2322: fconst_0
        // 2323: fconst_0
        // 2324: fconst_0
        // 2325: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2328: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 232b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 232e: aastore
        // 232f: dup
        // 2330: bipush 32
        // 2332: new net/minecraft/client/animation/Keyframe
        // 2335: dup
        // 2336: ldc_w 2.9583
        // 2339: fconst_0
        // 233a: ldc_w -360.0
        // 233d: fconst_0
        // 233e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2341: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2344: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2347: aastore
        // 2348: dup
        // 2349: bipush 33
        // 234b: new net/minecraft/client/animation/Keyframe
        // 234e: dup
        // 234f: ldc 3.0
        // 2351: fconst_0
        // 2352: fconst_0
        // 2353: fconst_0
        // 2354: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2357: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 235a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 235d: aastore
        // 235e: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 2361: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 2364: ldc "head"
        // 2366: new net/minecraft/client/animation/AnimationChannel
        // 2369: dup
        // 236a: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 236d: bipush 23
        // 236f: anewarray 60
        // 2372: dup
        // 2373: bipush 0
        // 2374: new net/minecraft/client/animation/Keyframe
        // 2377: dup
        // 2378: fconst_0
        // 2379: fconst_0
        // 237a: fconst_0
        // 237b: fconst_0
        // 237c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 237f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2382: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2385: aastore
        // 2386: dup
        // 2387: bipush 1
        // 2388: new net/minecraft/client/animation/Keyframe
        // 238b: dup
        // 238c: ldc 0.125
        // 238e: fconst_0
        // 238f: fconst_0
        // 2390: fconst_0
        // 2391: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2394: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2397: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 239a: aastore
        // 239b: dup
        // 239c: bipush 2
        // 239d: new net/minecraft/client/animation/Keyframe
        // 23a0: dup
        // 23a1: ldc 0.1667
        // 23a3: fconst_0
        // 23a4: ldc -0.15451
        // 23a6: ldc 0.47553
        // 23a8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 23ab: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 23ae: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 23b1: aastore
        // 23b2: dup
        // 23b3: bipush 3
        // 23b4: new net/minecraft/client/animation/Keyframe
        // 23b7: dup
        // 23b8: ldc 0.25
        // 23ba: fconst_0
        // 23bb: fconst_0
        // 23bc: fconst_0
        // 23bd: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 23c0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 23c3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 23c6: aastore
        // 23c7: dup
        // 23c8: bipush 4
        // 23c9: new net/minecraft/client/animation/Keyframe
        // 23cc: dup
        // 23cd: ldc 0.4167
        // 23cf: fconst_0
        // 23d0: fconst_0
        // 23d1: fconst_0
        // 23d2: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 23d5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 23d8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 23db: aastore
        // 23dc: dup
        // 23dd: bipush 5
        // 23de: new net/minecraft/client/animation/Keyframe
        // 23e1: dup
        // 23e2: ldc 1.0417
        // 23e4: fconst_0
        // 23e5: fconst_0
        // 23e6: fconst_0
        // 23e7: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 23ea: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 23ed: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 23f0: aastore
        // 23f1: dup
        // 23f2: bipush 6
        // 23f4: new net/minecraft/client/animation/Keyframe
        // 23f7: dup
        // 23f8: ldc 1.1667
        // 23fa: fconst_0
        // 23fb: fconst_0
        // 23fc: fconst_0
        // 23fd: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2400: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2403: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2406: aastore
        // 2407: dup
        // 2408: bipush 7
        // 240a: new net/minecraft/client/animation/Keyframe
        // 240d: dup
        // 240e: ldc 1.2917
        // 2410: fconst_0
        // 2411: fconst_0
        // 2412: fconst_0
        // 2413: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2416: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2419: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 241c: aastore
        // 241d: dup
        // 241e: bipush 8
        // 2420: new net/minecraft/client/animation/Keyframe
        // 2423: dup
        // 2424: ldc 1.4167
        // 2426: fconst_0
        // 2427: fconst_0
        // 2428: fconst_0
        // 2429: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 242c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 242f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2432: aastore
        // 2433: dup
        // 2434: bipush 9
        // 2436: new net/minecraft/client/animation/Keyframe
        // 2439: dup
        // 243a: ldc 1.4583
        // 243c: fconst_0
        // 243d: fconst_0
        // 243e: fconst_0
        // 243f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2442: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2445: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2448: aastore
        // 2449: dup
        // 244a: bipush 10
        // 244c: new net/minecraft/client/animation/Keyframe
        // 244f: dup
        // 2450: ldc 1.5
        // 2452: fconst_0
        // 2453: fconst_0
        // 2454: fconst_0
        // 2455: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2458: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 245b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 245e: aastore
        // 245f: dup
        // 2460: bipush 11
        // 2462: new net/minecraft/client/animation/Keyframe
        // 2465: dup
        // 2466: ldc 1.625
        // 2468: fconst_0
        // 2469: fconst_0
        // 246a: fconst_0
        // 246b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 246e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2471: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2474: aastore
        // 2475: dup
        // 2476: bipush 12
        // 2478: new net/minecraft/client/animation/Keyframe
        // 247b: dup
        // 247c: ldc 1.6667
        // 247e: ldc -0.22438
        // 2480: ldc 0.82319
        // 2482: ldc -1.27252
        // 2484: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2487: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 248a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 248d: aastore
        // 248e: dup
        // 248f: bipush 13
        // 2491: new net/minecraft/client/animation/Keyframe
        // 2494: dup
        // 2495: ldc 1.875
        // 2497: ldc -0.22438
        // 2499: ldc 0.82319
        // 249b: ldc -1.27252
        // 249d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 24a0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 24a3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 24a6: aastore
        // 24a7: dup
        // 24a8: bipush 14
        // 24aa: new net/minecraft/client/animation/Keyframe
        // 24ad: dup
        // 24ae: ldc 1.9167
        // 24b0: ldc -0.22438
        // 24b2: ldc 0.82319
        // 24b4: ldc -1.27252
        // 24b6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 24b9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 24bc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 24bf: aastore
        // 24c0: dup
        // 24c1: bipush 15
        // 24c3: new net/minecraft/client/animation/Keyframe
        // 24c6: dup
        // 24c7: ldc 2.0417
        // 24c9: ldc -0.22438
        // 24cb: ldc 0.82319
        // 24cd: ldc -1.27252
        // 24cf: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 24d2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 24d5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 24d8: aastore
        // 24d9: dup
        // 24da: bipush 16
        // 24dc: new net/minecraft/client/animation/Keyframe
        // 24df: dup
        // 24e0: ldc 2.0833
        // 24e2: ldc -0.39
        // 24e4: ldc 0.52
        // 24e6: ldc -2.21
        // 24e8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 24eb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 24ee: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 24f1: aastore
        // 24f2: dup
        // 24f3: bipush 17
        // 24f5: new net/minecraft/client/animation/Keyframe
        // 24f8: dup
        // 24f9: ldc_w 2.25
        // 24fc: fconst_0
        // 24fd: fconst_0
        // 24fe: ldc 0.5
        // 2500: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2503: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2506: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2509: aastore
        // 250a: dup
        // 250b: bipush 18
        // 250d: new net/minecraft/client/animation/Keyframe
        // 2510: dup
        // 2511: ldc 2.2917
        // 2513: fconst_0
        // 2514: ldc_w -0.01091
        // 2517: ldc_w -0.02988
        // 251a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 251d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2520: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2523: aastore
        // 2524: dup
        // 2525: bipush 19
        // 2527: new net/minecraft/client/animation/Keyframe
        // 252a: dup
        // 252b: ldc_w 2.3333
        // 252e: fconst_0
        // 252f: ldc_w -0.01
        // 2532: ldc_w -0.03
        // 2535: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2538: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 253b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 253e: aastore
        // 253f: dup
        // 2540: bipush 20
        // 2542: new net/minecraft/client/animation/Keyframe
        // 2545: dup
        // 2546: ldc 2.6667
        // 2548: fconst_0
        // 2549: ldc_w -0.01
        // 254c: ldc_w -0.03
        // 254f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2552: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2555: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2558: aastore
        // 2559: dup
        // 255a: bipush 21
        // 255c: new net/minecraft/client/animation/Keyframe
        // 255f: dup
        // 2560: ldc_w 2.9583
        // 2563: fconst_0
        // 2564: ldc_w -0.01
        // 2567: ldc_w -0.03
        // 256a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 256d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2570: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2573: aastore
        // 2574: dup
        // 2575: bipush 22
        // 2577: new net/minecraft/client/animation/Keyframe
        // 257a: dup
        // 257b: ldc 3.0
        // 257d: fconst_0
        // 257e: fconst_0
        // 257f: fconst_0
        // 2580: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2583: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2586: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2589: aastore
        // 258a: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 258d: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 2590: ldc "right_arm"
        // 2592: new net/minecraft/client/animation/AnimationChannel
        // 2595: dup
        // 2596: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 2599: bipush 24
        // 259b: anewarray 60
        // 259e: dup
        // 259f: bipush 0
        // 25a0: new net/minecraft/client/animation/Keyframe
        // 25a3: dup
        // 25a4: fconst_0
        // 25a5: fconst_0
        // 25a6: fconst_0
        // 25a7: fconst_0
        // 25a8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 25ab: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 25ae: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 25b1: aastore
        // 25b2: dup
        // 25b3: bipush 1
        // 25b4: new net/minecraft/client/animation/Keyframe
        // 25b7: dup
        // 25b8: ldc 0.125
        // 25ba: fconst_0
        // 25bb: fconst_0
        // 25bc: fconst_0
        // 25bd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 25c0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 25c3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 25c6: aastore
        // 25c7: dup
        // 25c8: bipush 2
        // 25c9: new net/minecraft/client/animation/Keyframe
        // 25cc: dup
        // 25cd: ldc 0.1667
        // 25cf: ldc -7.38733
        // 25d1: ldc 1.29876
        // 25d3: ldc 9.91615
        // 25d5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 25d8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 25db: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 25de: aastore
        // 25df: dup
        // 25e0: bipush 3
        // 25e1: new net/minecraft/client/animation/Keyframe
        // 25e4: dup
        // 25e5: ldc 0.2917
        // 25e7: ldc -7.38733
        // 25e9: ldc 1.29876
        // 25eb: ldc 9.91615
        // 25ed: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 25f0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 25f3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 25f6: aastore
        // 25f7: dup
        // 25f8: bipush 4
        // 25f9: new net/minecraft/client/animation/Keyframe
        // 25fc: dup
        // 25fd: ldc 0.375
        // 25ff: ldc 10.0
        // 2601: fconst_0
        // 2602: ldc 32.5
        // 2604: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2607: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 260a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 260d: aastore
        // 260e: dup
        // 260f: bipush 5
        // 2610: new net/minecraft/client/animation/Keyframe
        // 2613: dup
        // 2614: ldc 0.4167
        // 2616: ldc -34.55418
        // 2618: ldc 11.73507
        // 261a: ldc 36.8361
        // 261c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 261f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2622: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2625: aastore
        // 2626: dup
        // 2627: bipush 6
        // 2629: new net/minecraft/client/animation/Keyframe
        // 262c: dup
        // 262d: ldc 0.4583
        // 262f: ldc -117.82767
        // 2631: ldc 2.94538
        // 2633: ldc 0.22703
        // 2635: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2638: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 263b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 263e: aastore
        // 263f: dup
        // 2640: bipush 7
        // 2642: new net/minecraft/client/animation/Keyframe
        // 2645: dup
        // 2646: ldc 0.5417
        // 2648: ldc -97.7902
        // 264a: ldc 0.73403
        // 264c: ldc 1.39387
        // 264e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2651: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2654: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2657: aastore
        // 2658: dup
        // 2659: bipush 8
        // 265b: new net/minecraft/client/animation/Keyframe
        // 265e: dup
        // 265f: ldc 0.5833
        // 2661: ldc -92.79
        // 2663: ldc 0.73
        // 2665: ldc 1.39
        // 2667: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 266a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 266d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2670: aastore
        // 2671: dup
        // 2672: bipush 9
        // 2674: new net/minecraft/client/animation/Keyframe
        // 2677: dup
        // 2678: ldc 0.75
        // 267a: ldc -92.79
        // 267c: ldc 0.73
        // 267e: ldc 1.39
        // 2680: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2683: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2686: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2689: aastore
        // 268a: dup
        // 268b: bipush 10
        // 268d: new net/minecraft/client/animation/Keyframe
        // 2690: dup
        // 2691: ldc 0.8333
        // 2693: ldc -95.83405
        // 2695: ldc 33.18639
        // 2697: ldc -0.40081
        // 2699: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 269c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 269f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 26a2: aastore
        // 26a3: dup
        // 26a4: bipush 11
        // 26a6: new net/minecraft/client/animation/Keyframe
        // 26a9: dup
        // 26aa: ldc 1.5
        // 26ac: ldc -95.83
        // 26ae: ldc 33.19
        // 26b0: ldc -0.4
        // 26b2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 26b5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 26b8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 26bb: aastore
        // 26bc: dup
        // 26bd: bipush 12
        // 26bf: new net/minecraft/client/animation/Keyframe
        // 26c2: dup
        // 26c3: ldc 1.5833
        // 26c5: ldc_w -44.60123
        // 26c8: ldc_w 10.14454
        // 26cb: ldc_w 8.66307
        // 26ce: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 26d1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 26d4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 26d7: aastore
        // 26d8: dup
        // 26d9: bipush 13
        // 26db: new net/minecraft/client/animation/Keyframe
        // 26de: dup
        // 26df: ldc 1.8333
        // 26e1: ldc_w -4.31506
        // 26e4: ldc_w 6.54961
        // 26e7: ldc_w 13.21388
        // 26ea: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 26ed: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 26f0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 26f3: aastore
        // 26f4: dup
        // 26f5: bipush 14
        // 26f7: new net/minecraft/client/animation/Keyframe
        // 26fa: dup
        // 26fb: ldc 2.0833
        // 26fd: ldc_w -4.31506
        // 2700: ldc_w 6.54961
        // 2703: ldc_w 13.21388
        // 2706: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2709: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 270c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 270f: aastore
        // 2710: dup
        // 2711: bipush 15
        // 2713: new net/minecraft/client/animation/Keyframe
        // 2716: dup
        // 2717: ldc 2.1667
        // 2719: ldc_w -4.31506
        // 271c: ldc_w 6.54961
        // 271f: ldc_w 13.21388
        // 2722: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2725: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2728: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 272b: aastore
        // 272c: dup
        // 272d: bipush 16
        // 272f: new net/minecraft/client/animation/Keyframe
        // 2732: dup
        // 2733: ldc_w 2.25
        // 2736: ldc_w -6.53898
        // 2739: ldc_w 13.96898
        // 273c: ldc_w 14.34786
        // 273f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2742: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2745: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2748: aastore
        // 2749: dup
        // 274a: bipush 17
        // 274c: new net/minecraft/client/animation/Keyframe
        // 274f: dup
        // 2750: ldc_w 2.3333
        // 2753: ldc_w 3.50393
        // 2756: ldc_w -4.70737
        // 2759: ldc_w 8.3608
        // 275c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 275f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2762: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2765: aastore
        // 2766: dup
        // 2767: bipush 18
        // 2769: new net/minecraft/client/animation/Keyframe
        // 276c: dup
        // 276d: ldc 2.4583
        // 276f: ldc_w 3.50393
        // 2772: ldc_w -4.70737
        // 2775: ldc_w 8.3608
        // 2778: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 277b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 277e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2781: aastore
        // 2782: dup
        // 2783: bipush 19
        // 2785: new net/minecraft/client/animation/Keyframe
        // 2788: dup
        // 2789: ldc_w 2.5
        // 278c: ldc_w 3.90089
        // 278f: ldc_w -4.3843
        // 2792: ldc_w 3.35549
        // 2795: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2798: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 279b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 279e: aastore
        // 279f: dup
        // 27a0: bipush 20
        // 27a2: new net/minecraft/client/animation/Keyframe
        // 27a5: dup
        // 27a6: ldc 2.5417
        // 27a8: ldc_w 3.9
        // 27ab: ldc_w -4.38
        // 27ae: ldc_w 3.36
        // 27b1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 27b4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 27b7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 27ba: aastore
        // 27bb: dup
        // 27bc: bipush 21
        // 27be: new net/minecraft/client/animation/Keyframe
        // 27c1: dup
        // 27c2: ldc_w 2.9167
        // 27c5: ldc_w 3.9
        // 27c8: ldc_w -4.38
        // 27cb: ldc_w 3.36
        // 27ce: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 27d1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 27d4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 27d7: aastore
        // 27d8: dup
        // 27d9: bipush 22
        // 27db: new net/minecraft/client/animation/Keyframe
        // 27de: dup
        // 27df: ldc_w 2.9583
        // 27e2: ldc_w 3.90089
        // 27e5: ldc_w -4.3843
        // 27e8: ldc_w 3.35549
        // 27eb: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 27ee: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 27f1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 27f4: aastore
        // 27f5: dup
        // 27f6: bipush 23
        // 27f8: new net/minecraft/client/animation/Keyframe
        // 27fb: dup
        // 27fc: ldc 3.0
        // 27fe: fconst_0
        // 27ff: fconst_0
        // 2800: fconst_0
        // 2801: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2804: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2807: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 280a: aastore
        // 280b: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 280e: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 2811: ldc "right_arm"
        // 2813: new net/minecraft/client/animation/AnimationChannel
        // 2816: dup
        // 2817: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 281a: bipush 21
        // 281c: anewarray 60
        // 281f: dup
        // 2820: bipush 0
        // 2821: new net/minecraft/client/animation/Keyframe
        // 2824: dup
        // 2825: fconst_0
        // 2826: fconst_0
        // 2827: fconst_0
        // 2828: fconst_0
        // 2829: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 282c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 282f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2832: aastore
        // 2833: dup
        // 2834: bipush 1
        // 2835: new net/minecraft/client/animation/Keyframe
        // 2838: dup
        // 2839: ldc 0.125
        // 283b: fconst_0
        // 283c: fconst_0
        // 283d: fconst_0
        // 283e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2841: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2844: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2847: aastore
        // 2848: dup
        // 2849: bipush 2
        // 284a: new net/minecraft/client/animation/Keyframe
        // 284d: dup
        // 284e: ldc 0.2917
        // 2850: fconst_0
        // 2851: fconst_0
        // 2852: fconst_0
        // 2853: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2856: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2859: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 285c: aastore
        // 285d: dup
        // 285e: bipush 3
        // 285f: new net/minecraft/client/animation/Keyframe
        // 2862: dup
        // 2863: ldc 0.375
        // 2865: fconst_0
        // 2866: fconst_0
        // 2867: fconst_0
        // 2868: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 286b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 286e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2871: aastore
        // 2872: dup
        // 2873: bipush 4
        // 2874: new net/minecraft/client/animation/Keyframe
        // 2877: dup
        // 2878: ldc 0.5833
        // 287a: fconst_0
        // 287b: fconst_0
        // 287c: fconst_0
        // 287d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2880: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2883: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2886: aastore
        // 2887: dup
        // 2888: bipush 5
        // 2889: new net/minecraft/client/animation/Keyframe
        // 288c: dup
        // 288d: ldc 0.75
        // 288f: fconst_0
        // 2890: fconst_0
        // 2891: fconst_0
        // 2892: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2895: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2898: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 289b: aastore
        // 289c: dup
        // 289d: bipush 6
        // 289f: new net/minecraft/client/animation/Keyframe
        // 28a2: dup
        // 28a3: ldc 0.8333
        // 28a5: ldc_w 0.25358
        // 28a8: ldc_w -0.20153
        // 28ab: ldc_w 2.21248
        // 28ae: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 28b1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 28b4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 28b7: aastore
        // 28b8: dup
        // 28b9: bipush 7
        // 28bb: new net/minecraft/client/animation/Keyframe
        // 28be: dup
        // 28bf: ldc 1.5
        // 28c1: ldc 0.25
        // 28c3: ldc_w -0.2
        // 28c6: ldc_w 2.21
        // 28c9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 28cc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 28cf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 28d2: aastore
        // 28d3: dup
        // 28d4: bipush 8
        // 28d6: new net/minecraft/client/animation/Keyframe
        // 28d9: dup
        // 28da: ldc_w 1.5417
        // 28dd: ldc_w -0.79739
        // 28e0: ldc_w -0.10573
        // 28e3: ldc_w 1.70592
        // 28e6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 28e9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 28ec: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 28ef: aastore
        // 28f0: dup
        // 28f1: bipush 9
        // 28f3: new net/minecraft/client/animation/Keyframe
        // 28f6: dup
        // 28f7: ldc 1.5833
        // 28f9: ldc_w -0.26323
        // 28fc: ldc_w -1.46323
        // 28ff: ldc_w 0.66566
        // 2902: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2905: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2908: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 290b: aastore
        // 290c: dup
        // 290d: bipush 10
        // 290f: new net/minecraft/client/animation/Keyframe
        // 2912: dup
        // 2913: ldc 1.8333
        // 2915: ldc_w -0.51052
        // 2918: ldc_w -0.38088
        // 291b: ldc_w 0.79745
        // 291e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2921: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2924: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2927: aastore
        // 2928: dup
        // 2929: bipush 11
        // 292b: new net/minecraft/client/animation/Keyframe
        // 292e: dup
        // 292f: ldc 2.0833
        // 2931: ldc_w -0.51052
        // 2934: ldc_w -0.38088
        // 2937: ldc_w 0.79745
        // 293a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 293d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2940: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2943: aastore
        // 2944: dup
        // 2945: bipush 12
        // 2947: new net/minecraft/client/animation/Keyframe
        // 294a: dup
        // 294b: ldc 2.1667
        // 294d: ldc_w -0.51052
        // 2950: ldc_w -0.38088
        // 2953: ldc_w 0.79745
        // 2956: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2959: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 295c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 295f: aastore
        // 2960: dup
        // 2961: bipush 13
        // 2963: new net/minecraft/client/animation/Keyframe
        // 2966: dup
        // 2967: ldc_w 2.25
        // 296a: ldc_w -0.46
        // 296d: ldc_w -0.34
        // 2970: ldc_w 0.72
        // 2973: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2976: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2979: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 297c: aastore
        // 297d: dup
        // 297e: bipush 14
        // 2980: new net/minecraft/client/animation/Keyframe
        // 2983: dup
        // 2984: ldc_w 2.3333
        // 2987: ldc_w -0.46
        // 298a: ldc_w 0.1159
        // 298d: ldc_w -0.30086
        // 2990: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2993: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2996: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2999: aastore
        // 299a: dup
        // 299b: bipush 15
        // 299d: new net/minecraft/client/animation/Keyframe
        // 29a0: dup
        // 29a1: ldc 2.4583
        // 29a3: ldc_w -0.46
        // 29a6: ldc_w 0.1159
        // 29a9: ldc_w -0.30086
        // 29ac: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 29af: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 29b2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 29b5: aastore
        // 29b6: dup
        // 29b7: bipush 16
        // 29b9: new net/minecraft/client/animation/Keyframe
        // 29bc: dup
        // 29bd: ldc_w 2.5
        // 29c0: ldc_w -0.46
        // 29c3: ldc_w 0.1159
        // 29c6: ldc_w -0.30086
        // 29c9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 29cc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 29cf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 29d2: aastore
        // 29d3: dup
        // 29d4: bipush 17
        // 29d6: new net/minecraft/client/animation/Keyframe
        // 29d9: dup
        // 29da: ldc 2.5417
        // 29dc: ldc_w -0.46
        // 29df: ldc_w -0.88
        // 29e2: ldc_w -0.3
        // 29e5: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 29e8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 29eb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 29ee: aastore
        // 29ef: dup
        // 29f0: bipush 18
        // 29f2: new net/minecraft/client/animation/Keyframe
        // 29f5: dup
        // 29f6: ldc_w 2.9167
        // 29f9: ldc_w -0.46
        // 29fc: ldc_w -0.88
        // 29ff: ldc_w -0.3
        // 2a02: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2a05: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2a08: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2a0b: aastore
        // 2a0c: dup
        // 2a0d: bipush 19
        // 2a0f: new net/minecraft/client/animation/Keyframe
        // 2a12: dup
        // 2a13: ldc_w 2.9583
        // 2a16: ldc_w -0.46
        // 2a19: ldc_w 0.1159
        // 2a1c: ldc_w -0.30086
        // 2a1f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2a22: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2a25: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2a28: aastore
        // 2a29: dup
        // 2a2a: bipush 20
        // 2a2c: new net/minecraft/client/animation/Keyframe
        // 2a2f: dup
        // 2a30: ldc 3.0
        // 2a32: fconst_0
        // 2a33: fconst_0
        // 2a34: fconst_0
        // 2a35: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2a38: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2a3b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2a3e: aastore
        // 2a3f: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 2a42: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 2a45: ldc "left_arm"
        // 2a47: new net/minecraft/client/animation/AnimationChannel
        // 2a4a: dup
        // 2a4b: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 2a4e: bipush 26
        // 2a50: anewarray 60
        // 2a53: dup
        // 2a54: bipush 0
        // 2a55: new net/minecraft/client/animation/Keyframe
        // 2a58: dup
        // 2a59: fconst_0
        // 2a5a: fconst_0
        // 2a5b: fconst_0
        // 2a5c: fconst_0
        // 2a5d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2a60: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2a63: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2a66: aastore
        // 2a67: dup
        // 2a68: bipush 1
        // 2a69: new net/minecraft/client/animation/Keyframe
        // 2a6c: dup
        // 2a6d: ldc 0.125
        // 2a6f: fconst_0
        // 2a70: fconst_0
        // 2a71: fconst_0
        // 2a72: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2a75: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2a78: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2a7b: aastore
        // 2a7c: dup
        // 2a7d: bipush 2
        // 2a7e: new net/minecraft/client/animation/Keyframe
        // 2a81: dup
        // 2a82: ldc 0.2083
        // 2a84: ldc_w 25.0
        // 2a87: fconst_0
        // 2a88: ldc_w -37.5
        // 2a8b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2a8e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2a91: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2a94: aastore
        // 2a95: dup
        // 2a96: bipush 3
        // 2a97: new net/minecraft/client/animation/Keyframe
        // 2a9a: dup
        // 2a9b: ldc 0.25
        // 2a9d: ldc_w -21.59341
        // 2aa0: ldc_w -12.60837
        // 2aa3: ldc_w -45.69252
        // 2aa6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2aa9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2aac: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2aaf: aastore
        // 2ab0: dup
        // 2ab1: bipush 4
        // 2ab2: new net/minecraft/client/animation/Keyframe
        // 2ab5: dup
        // 2ab6: ldc 0.2917
        // 2ab8: ldc_w -120.7755
        // 2abb: ldc_w -5.21988
        // 2abe: ldc_w -2.02064
        // 2ac1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2ac4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2ac7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2aca: aastore
        // 2acb: dup
        // 2acc: bipush 5
        // 2acd: new net/minecraft/client/animation/Keyframe
        // 2ad0: dup
        // 2ad1: ldc 0.375
        // 2ad3: ldc_w -98.27419
        // 2ad6: ldc_w -1.79323
        // 2ad9: ldc_w -1.15048
        // 2adc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2adf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2ae2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2ae5: aastore
        // 2ae6: dup
        // 2ae7: bipush 6
        // 2ae9: new net/minecraft/client/animation/Keyframe
        // 2aec: dup
        // 2aed: ldc 0.4167
        // 2aef: ldc_w -93.27
        // 2af2: ldc_w -1.79
        // 2af5: ldc_w -1.15
        // 2af8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2afb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2afe: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2b01: aastore
        // 2b02: dup
        // 2b03: bipush 7
        // 2b05: new net/minecraft/client/animation/Keyframe
        // 2b08: dup
        // 2b09: ldc 0.5417
        // 2b0b: ldc_w -93.27419
        // 2b0e: ldc_w -1.79323
        // 2b11: ldc_w -1.15048
        // 2b14: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2b17: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2b1a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2b1d: aastore
        // 2b1e: dup
        // 2b1f: bipush 8
        // 2b21: new net/minecraft/client/animation/Keyframe
        // 2b24: dup
        // 2b25: ldc 0.5833
        // 2b27: ldc_w -93.55693
        // 2b2a: ldc_w -22.3224
        // 2b2d: ldc_w 3.64383
        // 2b30: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2b33: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2b36: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2b39: aastore
        // 2b3a: dup
        // 2b3b: bipush 9
        // 2b3d: new net/minecraft/client/animation/Keyframe
        // 2b40: dup
        // 2b41: ldc_w 0.7083
        // 2b44: ldc_w -93.55693
        // 2b47: ldc_w -22.3224
        // 2b4a: ldc_w 3.64383
        // 2b4d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2b50: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2b53: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2b56: aastore
        // 2b57: dup
        // 2b58: bipush 10
        // 2b5a: new net/minecraft/client/animation/Keyframe
        // 2b5d: dup
        // 2b5e: ldc 1.1667
        // 2b60: ldc_w -93.55693
        // 2b63: ldc_w -22.3224
        // 2b66: ldc_w 3.64383
        // 2b69: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2b6c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2b6f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2b72: aastore
        // 2b73: dup
        // 2b74: bipush 11
        // 2b76: new net/minecraft/client/animation/Keyframe
        // 2b79: dup
        // 2b7a: ldc 1.2083
        // 2b7c: ldc_w -95.75
        // 2b7f: ldc_w -2.42
        // 2b82: ldc_w 5.97
        // 2b85: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2b88: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2b8b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2b8e: aastore
        // 2b8f: dup
        // 2b90: bipush 12
        // 2b92: new net/minecraft/client/animation/Keyframe
        // 2b95: dup
        // 2b96: ldc_w 1.25
        // 2b99: ldc_w -98.4029
        // 2b9c: ldc_w -17.39503
        // 2b9f: ldc_w 6.85104
        // 2ba2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2ba5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2ba8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2bab: aastore
        // 2bac: dup
        // 2bad: bipush 13
        // 2baf: new net/minecraft/client/animation/Keyframe
        // 2bb2: dup
        // 2bb3: ldc 1.2917
        // 2bb5: ldc_w -101.24523
        // 2bb8: ldc_w -29.87096
        // 2bbb: ldc_w 7.69993
        // 2bbe: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2bc1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2bc4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2bc7: aastore
        // 2bc8: dup
        // 2bc9: bipush 14
        // 2bcb: new net/minecraft/client/animation/Keyframe
        // 2bce: dup
        // 2bcf: ldc 1.5833
        // 2bd1: ldc_w -101.25
        // 2bd4: ldc_w -29.87
        // 2bd7: ldc_w 7.7
        // 2bda: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2bdd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2be0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2be3: aastore
        // 2be4: dup
        // 2be5: bipush 15
        // 2be7: new net/minecraft/client/animation/Keyframe
        // 2bea: dup
        // 2beb: ldc 1.6667
        // 2bed: ldc_w -88.17772
        // 2bf0: ldc_w -42.09094
        // 2bf3: ldc_w 10.96195
        // 2bf6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2bf9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2bfc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2bff: aastore
        // 2c00: dup
        // 2c01: bipush 16
        // 2c03: new net/minecraft/client/animation/Keyframe
        // 2c06: dup
        // 2c07: ldc 1.8333
        // 2c09: ldc_w -88.17772
        // 2c0c: ldc_w -42.09094
        // 2c0f: ldc_w 10.96195
        // 2c12: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2c15: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2c18: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2c1b: aastore
        // 2c1c: dup
        // 2c1d: bipush 17
        // 2c1f: new net/minecraft/client/animation/Keyframe
        // 2c22: dup
        // 2c23: ldc 2.0417
        // 2c25: ldc_w -88.17772
        // 2c28: ldc_w -42.09094
        // 2c2b: ldc_w 10.96195
        // 2c2e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2c31: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2c34: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2c37: aastore
        // 2c38: dup
        // 2c39: bipush 18
        // 2c3b: new net/minecraft/client/animation/Keyframe
        // 2c3e: dup
        // 2c3f: ldc_w 2.25
        // 2c42: fconst_0
        // 2c43: fconst_0
        // 2c44: ldc -20.0
        // 2c46: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2c49: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2c4c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2c4f: aastore
        // 2c50: dup
        // 2c51: bipush 19
        // 2c53: new net/minecraft/client/animation/Keyframe
        // 2c56: dup
        // 2c57: ldc_w 2.3333
        // 2c5a: ldc_w 2.47864
        // 2c5d: ldc_w -0.32621
        // 2c60: ldc_w -12.50706
        // 2c63: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2c66: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2c69: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2c6c: aastore
        // 2c6d: dup
        // 2c6e: bipush 20
        // 2c70: new net/minecraft/client/animation/Keyframe
        // 2c73: dup
        // 2c74: ldc 2.4583
        // 2c76: ldc_w 2.47864
        // 2c79: ldc_w -0.32621
        // 2c7c: ldc_w -12.50706
        // 2c7f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2c82: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2c85: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2c88: aastore
        // 2c89: dup
        // 2c8a: bipush 21
        // 2c8c: new net/minecraft/client/animation/Keyframe
        // 2c8f: dup
        // 2c90: ldc_w 2.5
        // 2c93: ldc_w 2.41492
        // 2c96: ldc_w -0.64686
        // 2c99: ldc_w -5.01363
        // 2c9c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2c9f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2ca2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2ca5: aastore
        // 2ca6: dup
        // 2ca7: bipush 22
        // 2ca9: new net/minecraft/client/animation/Keyframe
        // 2cac: dup
        // 2cad: ldc 2.5417
        // 2caf: ldc_w 2.41
        // 2cb2: ldc_w -0.65
        // 2cb5: ldc_w -5.01
        // 2cb8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2cbb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2cbe: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2cc1: aastore
        // 2cc2: dup
        // 2cc3: bipush 23
        // 2cc5: new net/minecraft/client/animation/Keyframe
        // 2cc8: dup
        // 2cc9: ldc_w 2.9167
        // 2ccc: ldc_w 2.41
        // 2ccf: ldc_w -0.65
        // 2cd2: ldc_w -5.01
        // 2cd5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2cd8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2cdb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2cde: aastore
        // 2cdf: dup
        // 2ce0: bipush 24
        // 2ce2: new net/minecraft/client/animation/Keyframe
        // 2ce5: dup
        // 2ce6: ldc_w 2.9583
        // 2ce9: ldc_w 2.41492
        // 2cec: ldc_w -0.64686
        // 2cef: ldc_w -5.01363
        // 2cf2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2cf5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2cf8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2cfb: aastore
        // 2cfc: dup
        // 2cfd: bipush 25
        // 2cff: new net/minecraft/client/animation/Keyframe
        // 2d02: dup
        // 2d03: ldc 3.0
        // 2d05: fconst_0
        // 2d06: fconst_0
        // 2d07: fconst_0
        // 2d08: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2d0b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2d0e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2d11: aastore
        // 2d12: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 2d15: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 2d18: ldc "left_arm"
        // 2d1a: new net/minecraft/client/animation/AnimationChannel
        // 2d1d: dup
        // 2d1e: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 2d21: bipush 17
        // 2d23: anewarray 60
        // 2d26: dup
        // 2d27: bipush 0
        // 2d28: new net/minecraft/client/animation/Keyframe
        // 2d2b: dup
        // 2d2c: fconst_0
        // 2d2d: fconst_0
        // 2d2e: fconst_0
        // 2d2f: fconst_0
        // 2d30: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2d33: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2d36: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2d39: aastore
        // 2d3a: dup
        // 2d3b: bipush 1
        // 2d3c: new net/minecraft/client/animation/Keyframe
        // 2d3f: dup
        // 2d40: ldc 0.125
        // 2d42: fconst_0
        // 2d43: fconst_0
        // 2d44: fconst_0
        // 2d45: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2d48: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2d4b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2d4e: aastore
        // 2d4f: dup
        // 2d50: bipush 2
        // 2d51: new net/minecraft/client/animation/Keyframe
        // 2d54: dup
        // 2d55: ldc 0.2083
        // 2d57: fconst_0
        // 2d58: fconst_0
        // 2d59: fconst_0
        // 2d5a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2d5d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2d60: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2d63: aastore
        // 2d64: dup
        // 2d65: bipush 3
        // 2d66: new net/minecraft/client/animation/Keyframe
        // 2d69: dup
        // 2d6a: ldc 0.4167
        // 2d6c: fconst_0
        // 2d6d: fconst_0
        // 2d6e: fconst_0
        // 2d6f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2d72: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2d75: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2d78: aastore
        // 2d79: dup
        // 2d7a: bipush 4
        // 2d7b: new net/minecraft/client/animation/Keyframe
        // 2d7e: dup
        // 2d7f: ldc 1.2083
        // 2d81: fconst_0
        // 2d82: fconst_0
        // 2d83: fconst_0
        // 2d84: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2d87: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2d8a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2d8d: aastore
        // 2d8e: dup
        // 2d8f: bipush 5
        // 2d90: new net/minecraft/client/animation/Keyframe
        // 2d93: dup
        // 2d94: ldc 1.5833
        // 2d96: fconst_0
        // 2d97: fconst_0
        // 2d98: fconst_0
        // 2d99: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2d9c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2d9f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2da2: aastore
        // 2da3: dup
        // 2da4: bipush 6
        // 2da6: new net/minecraft/client/animation/Keyframe
        // 2da9: dup
        // 2daa: ldc 1.6667
        // 2dac: ldc_w -0.00677
        // 2daf: ldc_w -0.76064
        // 2db2: ldc_w 3.19059
        // 2db5: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2db8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2dbb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2dbe: aastore
        // 2dbf: dup
        // 2dc0: bipush 7
        // 2dc2: new net/minecraft/client/animation/Keyframe
        // 2dc5: dup
        // 2dc6: ldc 1.8333
        // 2dc8: ldc_w -0.00677
        // 2dcb: ldc_w -0.76064
        // 2dce: ldc_w 3.19059
        // 2dd1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2dd4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2dd7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2dda: aastore
        // 2ddb: dup
        // 2ddc: bipush 8
        // 2dde: new net/minecraft/client/animation/Keyframe
        // 2de1: dup
        // 2de2: ldc 2.0417
        // 2de4: ldc_w -0.00677
        // 2de7: ldc_w -0.76064
        // 2dea: ldc_w 3.19059
        // 2ded: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2df0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2df3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2df6: aastore
        // 2df7: dup
        // 2df8: bipush 9
        // 2dfa: new net/minecraft/client/animation/Keyframe
        // 2dfd: dup
        // 2dfe: ldc_w 2.25
        // 2e01: ldc_w 0.03
        // 2e04: ldc_w -0.76
        // 2e07: ldc_w 0.45
        // 2e0a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2e0d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2e10: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2e13: aastore
        // 2e14: dup
        // 2e15: bipush 10
        // 2e17: new net/minecraft/client/animation/Keyframe
        // 2e1a: dup
        // 2e1b: ldc_w 2.3333
        // 2e1e: ldc_w 0.03
        // 2e21: ldc_w -0.28229
        // 2e24: ldc_w -0.07133
        // 2e27: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2e2a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2e2d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2e30: aastore
        // 2e31: dup
        // 2e32: bipush 11
        // 2e34: new net/minecraft/client/animation/Keyframe
        // 2e37: dup
        // 2e38: ldc 2.4583
        // 2e3a: ldc_w 0.03
        // 2e3d: ldc_w -0.28229
        // 2e40: ldc_w -0.07133
        // 2e43: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2e46: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2e49: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2e4c: aastore
        // 2e4d: dup
        // 2e4e: bipush 12
        // 2e50: new net/minecraft/client/animation/Keyframe
        // 2e53: dup
        // 2e54: ldc_w 2.5
        // 2e57: ldc_w 0.03
        // 2e5a: ldc_w -0.28229
        // 2e5d: ldc_w -0.07133
        // 2e60: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2e63: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2e66: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2e69: aastore
        // 2e6a: dup
        // 2e6b: bipush 13
        // 2e6d: new net/minecraft/client/animation/Keyframe
        // 2e70: dup
        // 2e71: ldc 2.5417
        // 2e73: ldc_w 0.03
        // 2e76: ldc_w -1.28
        // 2e79: ldc_w -0.07
        // 2e7c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2e7f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2e82: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2e85: aastore
        // 2e86: dup
        // 2e87: bipush 14
        // 2e89: new net/minecraft/client/animation/Keyframe
        // 2e8c: dup
        // 2e8d: ldc_w 2.9167
        // 2e90: ldc_w 0.03
        // 2e93: ldc_w -1.28
        // 2e96: ldc_w -0.07
        // 2e99: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2e9c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2e9f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2ea2: aastore
        // 2ea3: dup
        // 2ea4: bipush 15
        // 2ea6: new net/minecraft/client/animation/Keyframe
        // 2ea9: dup
        // 2eaa: ldc_w 2.9583
        // 2ead: ldc_w 0.03
        // 2eb0: ldc_w -0.28229
        // 2eb3: ldc_w -0.07133
        // 2eb6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2eb9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2ebc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2ebf: aastore
        // 2ec0: dup
        // 2ec1: bipush 16
        // 2ec3: new net/minecraft/client/animation/Keyframe
        // 2ec6: dup
        // 2ec7: ldc 3.0
        // 2ec9: fconst_0
        // 2eca: fconst_0
        // 2ecb: fconst_0
        // 2ecc: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2ecf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2ed2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2ed5: aastore
        // 2ed6: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 2ed9: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 2edc: ldc "right_leg"
        // 2ede: new net/minecraft/client/animation/AnimationChannel
        // 2ee1: dup
        // 2ee2: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 2ee5: bipush 9
        // 2ee7: anewarray 60
        // 2eea: dup
        // 2eeb: bipush 0
        // 2eec: new net/minecraft/client/animation/Keyframe
        // 2eef: dup
        // 2ef0: fconst_0
        // 2ef1: fconst_0
        // 2ef2: fconst_0
        // 2ef3: fconst_0
        // 2ef4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2ef7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2efa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2efd: aastore
        // 2efe: dup
        // 2eff: bipush 1
        // 2f00: new net/minecraft/client/animation/Keyframe
        // 2f03: dup
        // 2f04: ldc 0.125
        // 2f06: fconst_0
        // 2f07: fconst_0
        // 2f08: fconst_0
        // 2f09: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2f0c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2f0f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2f12: aastore
        // 2f13: dup
        // 2f14: bipush 2
        // 2f15: new net/minecraft/client/animation/Keyframe
        // 2f18: dup
        // 2f19: ldc 0.2083
        // 2f1b: ldc 7.5
        // 2f1d: fconst_0
        // 2f1e: fconst_0
        // 2f1f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2f22: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2f25: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2f28: aastore
        // 2f29: dup
        // 2f2a: bipush 3
        // 2f2b: new net/minecraft/client/animation/Keyframe
        // 2f2e: dup
        // 2f2f: ldc 2.1667
        // 2f31: ldc 7.5
        // 2f33: fconst_0
        // 2f34: fconst_0
        // 2f35: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2f38: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2f3b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2f3e: aastore
        // 2f3f: dup
        // 2f40: bipush 4
        // 2f41: new net/minecraft/client/animation/Keyframe
        // 2f44: dup
        // 2f45: ldc_w 2.25
        // 2f48: fconst_0
        // 2f49: fconst_0
        // 2f4a: fconst_0
        // 2f4b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2f4e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2f51: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2f54: aastore
        // 2f55: dup
        // 2f56: bipush 5
        // 2f57: new net/minecraft/client/animation/Keyframe
        // 2f5a: dup
        // 2f5b: ldc_w 2.3333
        // 2f5e: fconst_0
        // 2f5f: fconst_0
        // 2f60: fconst_0
        // 2f61: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2f64: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2f67: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2f6a: aastore
        // 2f6b: dup
        // 2f6c: bipush 6
        // 2f6e: new net/minecraft/client/animation/Keyframe
        // 2f71: dup
        // 2f72: ldc_w 2.5
        // 2f75: fconst_0
        // 2f76: fconst_0
        // 2f77: fconst_0
        // 2f78: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2f7b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2f7e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2f81: aastore
        // 2f82: dup
        // 2f83: bipush 7
        // 2f85: new net/minecraft/client/animation/Keyframe
        // 2f88: dup
        // 2f89: ldc 2.875
        // 2f8b: fconst_0
        // 2f8c: fconst_0
        // 2f8d: fconst_0
        // 2f8e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2f91: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2f94: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2f97: aastore
        // 2f98: dup
        // 2f99: bipush 8
        // 2f9b: new net/minecraft/client/animation/Keyframe
        // 2f9e: dup
        // 2f9f: ldc 3.0
        // 2fa1: fconst_0
        // 2fa2: fconst_0
        // 2fa3: fconst_0
        // 2fa4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 2fa7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2faa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2fad: aastore
        // 2fae: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 2fb1: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 2fb4: ldc "right_leg"
        // 2fb6: new net/minecraft/client/animation/AnimationChannel
        // 2fb9: dup
        // 2fba: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 2fbd: bipush 9
        // 2fbf: anewarray 60
        // 2fc2: dup
        // 2fc3: bipush 0
        // 2fc4: new net/minecraft/client/animation/Keyframe
        // 2fc7: dup
        // 2fc8: fconst_0
        // 2fc9: fconst_0
        // 2fca: fconst_0
        // 2fcb: fconst_0
        // 2fcc: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2fcf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2fd2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2fd5: aastore
        // 2fd6: dup
        // 2fd7: bipush 1
        // 2fd8: new net/minecraft/client/animation/Keyframe
        // 2fdb: dup
        // 2fdc: ldc 0.125
        // 2fde: fconst_0
        // 2fdf: fconst_0
        // 2fe0: fconst_0
        // 2fe1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2fe4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2fe7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2fea: aastore
        // 2feb: dup
        // 2fec: bipush 2
        // 2fed: new net/minecraft/client/animation/Keyframe
        // 2ff0: dup
        // 2ff1: ldc 0.2083
        // 2ff3: fconst_0
        // 2ff4: fconst_0
        // 2ff5: fconst_0
        // 2ff6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 2ff9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 2ffc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 2fff: aastore
        // 3000: dup
        // 3001: bipush 3
        // 3002: new net/minecraft/client/animation/Keyframe
        // 3005: dup
        // 3006: ldc 2.1667
        // 3008: fconst_0
        // 3009: fconst_0
        // 300a: fconst_0
        // 300b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 300e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3011: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3014: aastore
        // 3015: dup
        // 3016: bipush 4
        // 3017: new net/minecraft/client/animation/Keyframe
        // 301a: dup
        // 301b: ldc_w 2.25
        // 301e: fconst_0
        // 301f: fconst_0
        // 3020: fconst_0
        // 3021: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3024: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3027: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 302a: aastore
        // 302b: dup
        // 302c: bipush 5
        // 302d: new net/minecraft/client/animation/Keyframe
        // 3030: dup
        // 3031: ldc_w 2.3333
        // 3034: fconst_0
        // 3035: fconst_0
        // 3036: fconst_0
        // 3037: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 303a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 303d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3040: aastore
        // 3041: dup
        // 3042: bipush 6
        // 3044: new net/minecraft/client/animation/Keyframe
        // 3047: dup
        // 3048: ldc_w 2.5
        // 304b: fconst_0
        // 304c: fconst_0
        // 304d: fconst_0
        // 304e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3051: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3054: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3057: aastore
        // 3058: dup
        // 3059: bipush 7
        // 305b: new net/minecraft/client/animation/Keyframe
        // 305e: dup
        // 305f: ldc 2.875
        // 3061: fconst_0
        // 3062: fconst_0
        // 3063: fconst_0
        // 3064: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3067: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 306a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 306d: aastore
        // 306e: dup
        // 306f: bipush 8
        // 3071: new net/minecraft/client/animation/Keyframe
        // 3074: dup
        // 3075: ldc 3.0
        // 3077: fconst_0
        // 3078: fconst_0
        // 3079: fconst_0
        // 307a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 307d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3080: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3083: aastore
        // 3084: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 3087: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 308a: ldc "left_leg"
        // 308c: new net/minecraft/client/animation/AnimationChannel
        // 308f: dup
        // 3090: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 3093: bipush 4
        // 3094: anewarray 60
        // 3097: dup
        // 3098: bipush 0
        // 3099: new net/minecraft/client/animation/Keyframe
        // 309c: dup
        // 309d: ldc 0.125
        // 309f: fconst_0
        // 30a0: fconst_0
        // 30a1: fconst_0
        // 30a2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 30a5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 30a8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 30ab: aastore
        // 30ac: dup
        // 30ad: bipush 1
        // 30ae: new net/minecraft/client/animation/Keyframe
        // 30b1: dup
        // 30b2: ldc 0.2083
        // 30b4: ldc -10.0
        // 30b6: fconst_0
        // 30b7: fconst_0
        // 30b8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 30bb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 30be: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 30c1: aastore
        // 30c2: dup
        // 30c3: bipush 2
        // 30c4: new net/minecraft/client/animation/Keyframe
        // 30c7: dup
        // 30c8: ldc 2.1667
        // 30ca: ldc -10.0
        // 30cc: fconst_0
        // 30cd: fconst_0
        // 30ce: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 30d1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 30d4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 30d7: aastore
        // 30d8: dup
        // 30d9: bipush 3
        // 30da: new net/minecraft/client/animation/Keyframe
        // 30dd: dup
        // 30de: ldc_w 2.25
        // 30e1: fconst_0
        // 30e2: fconst_0
        // 30e3: fconst_0
        // 30e4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 30e7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 30ea: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 30ed: aastore
        // 30ee: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 30f1: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 30f4: ldc "left_leg"
        // 30f6: new net/minecraft/client/animation/AnimationChannel
        // 30f9: dup
        // 30fa: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 30fd: bipush 6
        // 30ff: anewarray 60
        // 3102: dup
        // 3103: bipush 0
        // 3104: new net/minecraft/client/animation/Keyframe
        // 3107: dup
        // 3108: fconst_0
        // 3109: fconst_0
        // 310a: fconst_0
        // 310b: fconst_0
        // 310c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 310f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3112: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3115: aastore
        // 3116: dup
        // 3117: bipush 1
        // 3118: new net/minecraft/client/animation/Keyframe
        // 311b: dup
        // 311c: ldc 0.125
        // 311e: fconst_0
        // 311f: fconst_0
        // 3120: fconst_0
        // 3121: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3124: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3127: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 312a: aastore
        // 312b: dup
        // 312c: bipush 2
        // 312d: new net/minecraft/client/animation/Keyframe
        // 3130: dup
        // 3131: ldc 0.2083
        // 3133: fconst_0
        // 3134: fconst_0
        // 3135: fconst_0
        // 3136: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3139: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 313c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 313f: aastore
        // 3140: dup
        // 3141: bipush 3
        // 3142: new net/minecraft/client/animation/Keyframe
        // 3145: dup
        // 3146: ldc 2.1667
        // 3148: fconst_0
        // 3149: fconst_0
        // 314a: fconst_0
        // 314b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 314e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3151: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3154: aastore
        // 3155: dup
        // 3156: bipush 4
        // 3157: new net/minecraft/client/animation/Keyframe
        // 315a: dup
        // 315b: ldc_w 2.25
        // 315e: fconst_0
        // 315f: fconst_0
        // 3160: fconst_0
        // 3161: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3164: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3167: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 316a: aastore
        // 316b: dup
        // 316c: bipush 5
        // 316d: new net/minecraft/client/animation/Keyframe
        // 3170: dup
        // 3171: ldc 3.0
        // 3173: fconst_0
        // 3174: fconst_0
        // 3175: fconst_0
        // 3176: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3179: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 317c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 317f: aastore
        // 3180: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 3183: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 3186: ldc "left_leg"
        // 3188: new net/minecraft/client/animation/AnimationChannel
        // 318b: dup
        // 318c: getstatic net/minecraft/client/animation/AnimationChannel$Targets.SCALE Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 318f: bipush 2
        // 3190: anewarray 60
        // 3193: dup
        // 3194: bipush 0
        // 3195: new net/minecraft/client/animation/Keyframe
        // 3198: dup
        // 3199: fconst_0
        // 319a: dconst_1
        // 319b: dconst_1
        // 319c: dconst_1
        // 319d: invokestatic net/minecraft/client/animation/KeyframeAnimations.scaleVec (DDD)Lorg/joml/Vector3f;
        // 31a0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 31a3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 31a6: aastore
        // 31a7: dup
        // 31a8: bipush 1
        // 31a9: new net/minecraft/client/animation/Keyframe
        // 31ac: dup
        // 31ad: ldc 3.0
        // 31af: dconst_1
        // 31b0: dconst_1
        // 31b1: dconst_1
        // 31b2: invokestatic net/minecraft/client/animation/KeyframeAnimations.scaleVec (DDD)Lorg/joml/Vector3f;
        // 31b5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 31b8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 31bb: aastore
        // 31bc: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 31bf: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 31c2: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.build ()Lnet/minecraft/client/animation/AnimationDefinition;
        // 31c5: putstatic net/minecraft/client/animation/definitions/CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_ITEM_NODROP Lnet/minecraft/client/animation/AnimationDefinition;
        // 31c8: ldc 3.0
        // 31ca: invokestatic net/minecraft/client/animation/AnimationDefinition$Builder.withLength (F)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 31cd: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.looping ()Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 31d0: ldc "body"
        // 31d2: new net/minecraft/client/animation/AnimationChannel
        // 31d5: dup
        // 31d6: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 31d9: bipush 31
        // 31db: anewarray 60
        // 31de: dup
        // 31df: bipush 0
        // 31e0: new net/minecraft/client/animation/Keyframe
        // 31e3: dup
        // 31e4: fconst_0
        // 31e5: fconst_0
        // 31e6: fconst_0
        // 31e7: fconst_0
        // 31e8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 31eb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 31ee: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 31f1: aastore
        // 31f2: dup
        // 31f3: bipush 1
        // 31f4: new net/minecraft/client/animation/Keyframe
        // 31f7: dup
        // 31f8: ldc 0.125
        // 31fa: fconst_0
        // 31fb: fconst_0
        // 31fc: fconst_0
        // 31fd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3200: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3203: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3206: aastore
        // 3207: dup
        // 3208: bipush 2
        // 3209: new net/minecraft/client/animation/Keyframe
        // 320c: dup
        // 320d: ldc 0.1667
        // 320f: ldc 18.0
        // 3211: fconst_0
        // 3212: fconst_0
        // 3213: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3216: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3219: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 321c: aastore
        // 321d: dup
        // 321e: bipush 3
        // 321f: new net/minecraft/client/animation/Keyframe
        // 3222: dup
        // 3223: ldc 0.2917
        // 3225: ldc 24.0
        // 3227: fconst_0
        // 3228: fconst_0
        // 3229: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 322c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 322f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3232: aastore
        // 3233: dup
        // 3234: bipush 4
        // 3235: new net/minecraft/client/animation/Keyframe
        // 3238: dup
        // 3239: ldc 0.375
        // 323b: ldc 15.0
        // 323d: fconst_0
        // 323e: fconst_0
        // 323f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3242: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3245: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3248: aastore
        // 3249: dup
        // 324a: bipush 5
        // 324b: new net/minecraft/client/animation/Keyframe
        // 324e: dup
        // 324f: ldc 0.4167
        // 3251: ldc 12.5
        // 3253: fconst_0
        // 3254: fconst_0
        // 3255: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3258: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 325b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 325e: aastore
        // 325f: dup
        // 3260: bipush 6
        // 3262: new net/minecraft/client/animation/Keyframe
        // 3265: dup
        // 3266: ldc 0.5833
        // 3268: ldc 12.5
        // 326a: fconst_0
        // 326b: fconst_0
        // 326c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 326f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3272: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3275: aastore
        // 3276: dup
        // 3277: bipush 7
        // 3279: new net/minecraft/client/animation/Keyframe
        // 327c: dup
        // 327d: ldc 0.75
        // 327f: ldc 12.5
        // 3281: fconst_0
        // 3282: fconst_0
        // 3283: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3286: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3289: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 328c: aastore
        // 328d: dup
        // 328e: bipush 8
        // 3290: new net/minecraft/client/animation/Keyframe
        // 3293: dup
        // 3294: ldc 0.8333
        // 3296: ldc 14.72765
        // 3298: ldc -31.63886
        // 329a: ldc -7.85085
        // 329c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 329f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 32a2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 32a5: aastore
        // 32a6: dup
        // 32a7: bipush 9
        // 32a9: new net/minecraft/client/animation/Keyframe
        // 32ac: dup
        // 32ad: ldc 0.9167
        // 32af: ldc 14.72765
        // 32b1: ldc -31.63886
        // 32b3: ldc -7.85085
        // 32b5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 32b8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 32bb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 32be: aastore
        // 32bf: dup
        // 32c0: bipush 10
        // 32c2: new net/minecraft/client/animation/Keyframe
        // 32c5: dup
        // 32c6: ldc 1.0417
        // 32c8: ldc 14.72765
        // 32ca: ldc -31.63886
        // 32cc: ldc -7.85085
        // 32ce: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 32d1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 32d4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 32d7: aastore
        // 32d8: dup
        // 32d9: bipush 11
        // 32db: new net/minecraft/client/animation/Keyframe
        // 32de: dup
        // 32df: ldc 1.125
        // 32e1: ldc 12.40525
        // 32e3: ldc -4.4E-4
        // 32e5: ldc 0.00829
        // 32e7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 32ea: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 32ed: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 32f0: aastore
        // 32f1: dup
        // 32f2: bipush 12
        // 32f4: new net/minecraft/client/animation/Keyframe
        // 32f7: dup
        // 32f8: ldc 1.2083
        // 32fa: ldc 12.40525
        // 32fc: ldc -4.4E-4
        // 32fe: ldc 0.00829
        // 3300: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3303: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3306: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3309: aastore
        // 330a: dup
        // 330b: bipush 13
        // 330d: new net/minecraft/client/animation/Keyframe
        // 3310: dup
        // 3311: ldc 1.2917
        // 3313: ldc 13.92716
        // 3315: ldc 26.80536
        // 3317: ldc 6.38918
        // 3319: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 331c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 331f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3322: aastore
        // 3323: dup
        // 3324: bipush 14
        // 3326: new net/minecraft/client/animation/Keyframe
        // 3329: dup
        // 332a: ldc 1.625
        // 332c: ldc 13.93
        // 332e: ldc 26.81
        // 3330: ldc 6.39
        // 3332: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3335: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3338: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 333b: aastore
        // 333c: dup
        // 333d: bipush 15
        // 333f: new net/minecraft/client/animation/Keyframe
        // 3342: dup
        // 3343: ldc 1.6667
        // 3345: ldc 21.43
        // 3347: ldc 26.81
        // 3349: ldc 6.39
        // 334b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 334e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3351: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3354: aastore
        // 3355: dup
        // 3356: bipush 16
        // 3358: new net/minecraft/client/animation/Keyframe
        // 335b: dup
        // 335c: ldc 1.7917
        // 335e: ldc 21.43
        // 3360: ldc 26.81
        // 3362: ldc 6.39
        // 3364: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3367: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 336a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 336d: aastore
        // 336e: dup
        // 336f: bipush 17
        // 3371: new net/minecraft/client/animation/Keyframe
        // 3374: dup
        // 3375: ldc 1.8333
        // 3377: ldc 13.93
        // 3379: ldc 26.81
        // 337b: ldc 6.39
        // 337d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3380: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3383: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3386: aastore
        // 3387: dup
        // 3388: bipush 18
        // 338a: new net/minecraft/client/animation/Keyframe
        // 338d: dup
        // 338e: ldc 2.0417
        // 3390: ldc 13.93
        // 3392: ldc 26.81
        // 3394: ldc 6.39
        // 3396: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3399: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 339c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 339f: aastore
        // 33a0: dup
        // 33a1: bipush 19
        // 33a3: new net/minecraft/client/animation/Keyframe
        // 33a6: dup
        // 33a7: ldc 2.125
        // 33a9: ldc 12.40725
        // 33ab: fconst_0
        // 33ac: ldc 0.00783
        // 33ae: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 33b1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 33b4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 33b7: aastore
        // 33b8: dup
        // 33b9: bipush 20
        // 33bb: new net/minecraft/client/animation/Keyframe
        // 33be: dup
        // 33bf: ldc 2.1667
        // 33c1: fconst_0
        // 33c2: fconst_0
        // 33c3: fconst_0
        // 33c4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 33c7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 33ca: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 33cd: aastore
        // 33ce: dup
        // 33cf: bipush 21
        // 33d1: new net/minecraft/client/animation/Keyframe
        // 33d4: dup
        // 33d5: ldc_w 2.25
        // 33d8: fconst_0
        // 33d9: fconst_0
        // 33da: fconst_0
        // 33db: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 33de: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 33e1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 33e4: aastore
        // 33e5: dup
        // 33e6: bipush 22
        // 33e8: new net/minecraft/client/animation/Keyframe
        // 33eb: dup
        // 33ec: ldc 2.2917
        // 33ee: fconst_0
        // 33ef: fconst_0
        // 33f0: fconst_0
        // 33f1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 33f4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 33f7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 33fa: aastore
        // 33fb: dup
        // 33fc: bipush 23
        // 33fe: new net/minecraft/client/animation/Keyframe
        // 3401: dup
        // 3402: ldc 2.375
        // 3404: ldc 15.0
        // 3406: fconst_0
        // 3407: fconst_0
        // 3408: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 340b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 340e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3411: aastore
        // 3412: dup
        // 3413: bipush 24
        // 3415: new net/minecraft/client/animation/Keyframe
        // 3418: dup
        // 3419: ldc 2.4167
        // 341b: ldc 17.5
        // 341d: fconst_0
        // 341e: fconst_0
        // 341f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3422: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3425: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3428: aastore
        // 3429: dup
        // 342a: bipush 25
        // 342c: new net/minecraft/client/animation/Keyframe
        // 342f: dup
        // 3430: ldc 2.4583
        // 3432: ldc 22.5
        // 3434: fconst_0
        // 3435: fconst_0
        // 3436: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3439: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 343c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 343f: aastore
        // 3440: dup
        // 3441: bipush 26
        // 3443: new net/minecraft/client/animation/Keyframe
        // 3446: dup
        // 3447: ldc 2.625
        // 3449: ldc_w 24.14867
        // 344c: ldc_w -20.70481
        // 344f: ldc_w -9.00717
        // 3452: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3455: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3458: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 345b: aastore
        // 345c: dup
        // 345d: bipush 27
        // 345f: new net/minecraft/client/animation/Keyframe
        // 3462: dup
        // 3463: ldc 2.7083
        // 3465: ldc_w 24.14867
        // 3468: ldc_w -20.70481
        // 346b: ldc_w -9.00717
        // 346e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3471: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3474: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3477: aastore
        // 3478: dup
        // 3479: bipush 28
        // 347b: new net/minecraft/client/animation/Keyframe
        // 347e: dup
        // 347f: ldc_w 2.75
        // 3482: ldc 22.5
        // 3484: fconst_0
        // 3485: fconst_0
        // 3486: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3489: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 348c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 348f: aastore
        // 3490: dup
        // 3491: bipush 29
        // 3493: new net/minecraft/client/animation/Keyframe
        // 3496: dup
        // 3497: ldc_w 2.7917
        // 349a: fconst_0
        // 349b: fconst_0
        // 349c: fconst_0
        // 349d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 34a0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 34a3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 34a6: aastore
        // 34a7: dup
        // 34a8: bipush 30
        // 34aa: new net/minecraft/client/animation/Keyframe
        // 34ad: dup
        // 34ae: ldc_w 2.9583
        // 34b1: fconst_0
        // 34b2: fconst_0
        // 34b3: fconst_0
        // 34b4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 34b7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 34ba: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 34bd: aastore
        // 34be: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 34c1: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 34c4: ldc "body"
        // 34c6: new net/minecraft/client/animation/AnimationChannel
        // 34c9: dup
        // 34ca: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 34cd: bipush 16
        // 34cf: anewarray 60
        // 34d2: dup
        // 34d3: bipush 0
        // 34d4: new net/minecraft/client/animation/Keyframe
        // 34d7: dup
        // 34d8: fconst_0
        // 34d9: fconst_0
        // 34da: fconst_0
        // 34db: fconst_0
        // 34dc: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 34df: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 34e2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 34e5: aastore
        // 34e6: dup
        // 34e7: bipush 1
        // 34e8: new net/minecraft/client/animation/Keyframe
        // 34eb: dup
        // 34ec: ldc 0.125
        // 34ee: fconst_0
        // 34ef: fconst_0
        // 34f0: fconst_0
        // 34f1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 34f4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 34f7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 34fa: aastore
        // 34fb: dup
        // 34fc: bipush 2
        // 34fd: new net/minecraft/client/animation/Keyframe
        // 3500: dup
        // 3501: ldc 0.2083
        // 3503: fconst_0
        // 3504: ldc 0.6
        // 3506: fconst_0
        // 3507: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 350a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 350d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3510: aastore
        // 3511: dup
        // 3512: bipush 3
        // 3513: new net/minecraft/client/animation/Keyframe
        // 3516: dup
        // 3517: ldc 0.4167
        // 3519: fconst_0
        // 351a: ldc 0.5
        // 351c: fconst_0
        // 351d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3520: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3523: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3526: aastore
        // 3527: dup
        // 3528: bipush 4
        // 3529: new net/minecraft/client/animation/Keyframe
        // 352c: dup
        // 352d: ldc 1.625
        // 352f: fconst_0
        // 3530: ldc 0.4
        // 3532: fconst_0
        // 3533: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3536: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3539: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 353c: aastore
        // 353d: dup
        // 353e: bipush 5
        // 353f: new net/minecraft/client/animation/Keyframe
        // 3542: dup
        // 3543: ldc 1.6667
        // 3545: ldc -0.01805
        // 3547: ldc 0.88303
        // 3549: ldc -0.09783
        // 354b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 354e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3551: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3554: aastore
        // 3555: dup
        // 3556: bipush 6
        // 3558: new net/minecraft/client/animation/Keyframe
        // 355b: dup
        // 355c: ldc 1.7917
        // 355e: ldc -0.01805
        // 3560: ldc 0.88303
        // 3562: ldc -0.09783
        // 3564: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3567: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 356a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 356d: aastore
        // 356e: dup
        // 356f: bipush 7
        // 3571: new net/minecraft/client/animation/Keyframe
        // 3574: dup
        // 3575: ldc 1.8333
        // 3577: fconst_0
        // 3578: ldc 0.6
        // 357a: fconst_0
        // 357b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 357e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3581: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3584: aastore
        // 3585: dup
        // 3586: bipush 8
        // 3588: new net/minecraft/client/animation/Keyframe
        // 358b: dup
        // 358c: ldc 2.0417
        // 358e: fconst_0
        // 358f: ldc 0.6
        // 3591: fconst_0
        // 3592: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3595: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3598: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 359b: aastore
        // 359c: dup
        // 359d: bipush 9
        // 359f: new net/minecraft/client/animation/Keyframe
        // 35a2: dup
        // 35a3: ldc 2.1667
        // 35a5: fconst_0
        // 35a6: fconst_0
        // 35a7: fconst_0
        // 35a8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 35ab: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 35ae: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 35b1: aastore
        // 35b2: dup
        // 35b3: bipush 10
        // 35b5: new net/minecraft/client/animation/Keyframe
        // 35b8: dup
        // 35b9: ldc_w 2.25
        // 35bc: fconst_0
        // 35bd: fconst_0
        // 35be: fconst_0
        // 35bf: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 35c2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 35c5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 35c8: aastore
        // 35c9: dup
        // 35ca: bipush 11
        // 35cc: new net/minecraft/client/animation/Keyframe
        // 35cf: dup
        // 35d0: ldc 2.2917
        // 35d2: fconst_0
        // 35d3: fconst_0
        // 35d4: fconst_0
        // 35d5: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 35d8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 35db: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 35de: aastore
        // 35df: dup
        // 35e0: bipush 12
        // 35e2: new net/minecraft/client/animation/Keyframe
        // 35e5: dup
        // 35e6: ldc 2.625
        // 35e8: fconst_0
        // 35e9: ldc_w 0.46194
        // 35ec: ldc_w -0.19134
        // 35ef: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 35f2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 35f5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 35f8: aastore
        // 35f9: dup
        // 35fa: bipush 13
        // 35fc: new net/minecraft/client/animation/Keyframe
        // 35ff: dup
        // 3600: ldc 2.7083
        // 3602: fconst_0
        // 3603: ldc_w 0.46194
        // 3606: ldc_w -0.19134
        // 3609: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 360c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 360f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3612: aastore
        // 3613: dup
        // 3614: bipush 14
        // 3616: new net/minecraft/client/animation/Keyframe
        // 3619: dup
        // 361a: ldc_w 2.7917
        // 361d: fconst_0
        // 361e: fconst_0
        // 361f: fconst_0
        // 3620: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3623: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3626: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3629: aastore
        // 362a: dup
        // 362b: bipush 15
        // 362d: new net/minecraft/client/animation/Keyframe
        // 3630: dup
        // 3631: ldc_w 2.9583
        // 3634: fconst_0
        // 3635: fconst_0
        // 3636: fconst_0
        // 3637: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 363a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 363d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3640: aastore
        // 3641: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 3644: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 3647: ldc "head"
        // 3649: new net/minecraft/client/animation/AnimationChannel
        // 364c: dup
        // 364d: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 3650: bipush 39
        // 3652: anewarray 60
        // 3655: dup
        // 3656: bipush 0
        // 3657: new net/minecraft/client/animation/Keyframe
        // 365a: dup
        // 365b: fconst_0
        // 365c: fconst_0
        // 365d: fconst_0
        // 365e: fconst_0
        // 365f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3662: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3665: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3668: aastore
        // 3669: dup
        // 366a: bipush 1
        // 366b: new net/minecraft/client/animation/Keyframe
        // 366e: dup
        // 366f: ldc 0.125
        // 3671: fconst_0
        // 3672: fconst_0
        // 3673: fconst_0
        // 3674: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3677: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 367a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 367d: aastore
        // 367e: dup
        // 367f: bipush 2
        // 3680: new net/minecraft/client/animation/Keyframe
        // 3683: dup
        // 3684: ldc 0.1667
        // 3686: ldc -20.0
        // 3688: fconst_0
        // 3689: fconst_0
        // 368a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 368d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3690: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3693: aastore
        // 3694: dup
        // 3695: bipush 3
        // 3696: new net/minecraft/client/animation/Keyframe
        // 3699: dup
        // 369a: ldc 0.2083
        // 369c: ldc -20.0
        // 369e: fconst_0
        // 369f: fconst_0
        // 36a0: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 36a3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 36a6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 36a9: aastore
        // 36aa: dup
        // 36ab: bipush 4
        // 36ac: new net/minecraft/client/animation/Keyframe
        // 36af: dup
        // 36b0: ldc 0.25
        // 36b2: ldc -2.5
        // 36b4: fconst_0
        // 36b5: fconst_0
        // 36b6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 36b9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 36bc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 36bf: aastore
        // 36c0: dup
        // 36c1: bipush 5
        // 36c2: new net/minecraft/client/animation/Keyframe
        // 36c5: dup
        // 36c6: ldc 0.2917
        // 36c8: ldc -5.0
        // 36ca: fconst_0
        // 36cb: fconst_0
        // 36cc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 36cf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 36d2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 36d5: aastore
        // 36d6: dup
        // 36d7: bipush 6
        // 36d9: new net/minecraft/client/animation/Keyframe
        // 36dc: dup
        // 36dd: ldc 0.375
        // 36df: fconst_0
        // 36e0: fconst_0
        // 36e1: fconst_0
        // 36e2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 36e5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 36e8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 36eb: aastore
        // 36ec: dup
        // 36ed: bipush 7
        // 36ef: new net/minecraft/client/animation/Keyframe
        // 36f2: dup
        // 36f3: ldc 0.4167
        // 36f5: fconst_0
        // 36f6: fconst_0
        // 36f7: fconst_0
        // 36f8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 36fb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 36fe: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3701: aastore
        // 3702: dup
        // 3703: bipush 8
        // 3705: new net/minecraft/client/animation/Keyframe
        // 3708: dup
        // 3709: ldc 0.5833
        // 370b: fconst_0
        // 370c: fconst_0
        // 370d: fconst_0
        // 370e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3711: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3714: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3717: aastore
        // 3718: dup
        // 3719: bipush 9
        // 371b: new net/minecraft/client/animation/Keyframe
        // 371e: dup
        // 371f: ldc 0.6667
        // 3721: fconst_0
        // 3722: ldc -20.0
        // 3724: fconst_0
        // 3725: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3728: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 372b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 372e: aastore
        // 372f: dup
        // 3730: bipush 10
        // 3732: new net/minecraft/client/animation/Keyframe
        // 3735: dup
        // 3736: ldc 0.75
        // 3738: fconst_0
        // 3739: ldc -20.0
        // 373b: fconst_0
        // 373c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 373f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3742: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3745: aastore
        // 3746: dup
        // 3747: bipush 11
        // 3749: new net/minecraft/client/animation/Keyframe
        // 374c: dup
        // 374d: ldc 0.8333
        // 374f: fconst_0
        // 3750: ldc 10.0
        // 3752: fconst_0
        // 3753: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3756: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3759: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 375c: aastore
        // 375d: dup
        // 375e: bipush 12
        // 3760: new net/minecraft/client/animation/Keyframe
        // 3763: dup
        // 3764: ldc 1.0417
        // 3766: fconst_0
        // 3767: ldc 10.0
        // 3769: fconst_0
        // 376a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 376d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3770: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3773: aastore
        // 3774: dup
        // 3775: bipush 13
        // 3777: new net/minecraft/client/animation/Keyframe
        // 377a: dup
        // 377b: ldc 1.1667
        // 377d: fconst_0
        // 377e: ldc 10.0
        // 3780: fconst_0
        // 3781: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3784: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3787: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 378a: aastore
        // 378b: dup
        // 378c: bipush 14
        // 378e: new net/minecraft/client/animation/Keyframe
        // 3791: dup
        // 3792: ldc 1.2083
        // 3794: fconst_0
        // 3795: ldc 27.5
        // 3797: fconst_0
        // 3798: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 379b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 379e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 37a1: aastore
        // 37a2: dup
        // 37a3: bipush 15
        // 37a5: new net/minecraft/client/animation/Keyframe
        // 37a8: dup
        // 37a9: ldc 1.2917
        // 37ab: fconst_0
        // 37ac: fconst_0
        // 37ad: fconst_0
        // 37ae: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 37b1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 37b4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 37b7: aastore
        // 37b8: dup
        // 37b9: bipush 16
        // 37bb: new net/minecraft/client/animation/Keyframe
        // 37be: dup
        // 37bf: ldc 1.4167
        // 37c1: fconst_0
        // 37c2: fconst_0
        // 37c3: fconst_0
        // 37c4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 37c7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 37ca: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 37cd: aastore
        // 37ce: dup
        // 37cf: bipush 17
        // 37d1: new net/minecraft/client/animation/Keyframe
        // 37d4: dup
        // 37d5: ldc 1.4583
        // 37d7: fconst_0
        // 37d8: fconst_0
        // 37d9: fconst_0
        // 37da: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 37dd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 37e0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 37e3: aastore
        // 37e4: dup
        // 37e5: bipush 18
        // 37e7: new net/minecraft/client/animation/Keyframe
        // 37ea: dup
        // 37eb: ldc 1.5
        // 37ed: fconst_0
        // 37ee: fconst_0
        // 37ef: fconst_0
        // 37f0: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 37f3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 37f6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 37f9: aastore
        // 37fa: dup
        // 37fb: bipush 19
        // 37fd: new net/minecraft/client/animation/Keyframe
        // 3800: dup
        // 3801: ldc 1.5833
        // 3803: fconst_0
        // 3804: fconst_0
        // 3805: fconst_0
        // 3806: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3809: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 380c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 380f: aastore
        // 3810: dup
        // 3811: bipush 20
        // 3813: new net/minecraft/client/animation/Keyframe
        // 3816: dup
        // 3817: ldc 1.625
        // 3819: fconst_0
        // 381a: ldc -2.5
        // 381c: fconst_0
        // 381d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3820: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3823: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3826: aastore
        // 3827: dup
        // 3828: bipush 21
        // 382a: new net/minecraft/client/animation/Keyframe
        // 382d: dup
        // 382e: ldc 1.6667
        // 3830: ldc_w 10.16381
        // 3833: ldc_w -16.71134
        // 3836: ldc_w -6.35306
        // 3839: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 383c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 383f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3842: aastore
        // 3843: dup
        // 3844: bipush 22
        // 3846: new net/minecraft/client/animation/Keyframe
        // 3849: dup
        // 384a: ldc 1.8333
        // 384c: ldc_w 10.16381
        // 384f: ldc_w -16.71134
        // 3852: ldc_w -6.35306
        // 3855: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3858: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 385b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 385e: aastore
        // 385f: dup
        // 3860: bipush 23
        // 3862: new net/minecraft/client/animation/Keyframe
        // 3865: dup
        // 3866: ldc 1.9167
        // 3868: ldc_w 10.16381
        // 386b: ldc_w -16.71134
        // 386e: ldc_w -6.35306
        // 3871: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3874: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3877: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 387a: aastore
        // 387b: dup
        // 387c: bipush 24
        // 387e: new net/minecraft/client/animation/Keyframe
        // 3881: dup
        // 3882: ldc_w 1.9583
        // 3885: ldc_w 10.16381
        // 3888: ldc_w -16.71134
        // 388b: ldc_w -6.35306
        // 388e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3891: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3894: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3897: aastore
        // 3898: dup
        // 3899: bipush 25
        // 389b: new net/minecraft/client/animation/Keyframe
        // 389e: dup
        // 389f: fconst_2
        // 38a0: ldc_w 5.16381
        // 38a3: ldc_w -16.71134
        // 38a6: ldc_w -6.35306
        // 38a9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 38ac: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 38af: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 38b2: aastore
        // 38b3: dup
        // 38b4: bipush 26
        // 38b6: new net/minecraft/client/animation/Keyframe
        // 38b9: dup
        // 38ba: ldc 2.0417
        // 38bc: ldc_w 0.16381
        // 38bf: ldc_w -16.71134
        // 38c2: ldc_w -6.35306
        // 38c5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 38c8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 38cb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 38ce: aastore
        // 38cf: dup
        // 38d0: bipush 27
        // 38d2: new net/minecraft/client/animation/Keyframe
        // 38d5: dup
        // 38d6: ldc 2.0833
        // 38d8: ldc_w 0.15732
        // 38db: ldc_w -4.21139
        // 38de: ldc_w -6.31751
        // 38e1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 38e4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 38e7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 38ea: aastore
        // 38eb: dup
        // 38ec: bipush 28
        // 38ee: new net/minecraft/client/animation/Keyframe
        // 38f1: dup
        // 38f2: ldc 2.125
        // 38f4: ldc_w 0.07901
        // 38f7: ldc_w 5.3943
        // 38fa: ldc_w -3.15187
        // 38fd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3900: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3903: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3906: aastore
        // 3907: dup
        // 3908: bipush 29
        // 390a: new net/minecraft/client/animation/Keyframe
        // 390d: dup
        // 390e: ldc 2.1667
        // 3910: fconst_0
        // 3911: ldc 7.5
        // 3913: fconst_0
        // 3914: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3917: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 391a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 391d: aastore
        // 391e: dup
        // 391f: bipush 30
        // 3921: new net/minecraft/client/animation/Keyframe
        // 3924: dup
        // 3925: ldc 2.2917
        // 3927: ldc_w 4.53867
        // 392a: ldc_w 7.47675
        // 392d: ldc_w 0.59181
        // 3930: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3933: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3936: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3939: aastore
        // 393a: dup
        // 393b: bipush 31
        // 393d: new net/minecraft/client/animation/Keyframe
        // 3940: dup
        // 3941: ldc_w 2.3333
        // 3944: ldc_w -2.53852
        // 3947: ldc_w 9.99038
        // 394a: ldc_w -0.44067
        // 394d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3950: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3953: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3956: aastore
        // 3957: dup
        // 3958: bipush 32
        // 395a: new net/minecraft/client/animation/Keyframe
        // 395d: dup
        // 395e: ldc 2.4167
        // 3960: ldc_w -12.68664
        // 3963: ldc_w 9.76061
        // 3966: ldc_w -2.18558
        // 3969: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 396c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 396f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3972: aastore
        // 3973: dup
        // 3974: bipush 33
        // 3976: new net/minecraft/client/animation/Keyframe
        // 3979: dup
        // 397a: ldc 2.625
        // 397c: ldc_w -15.19938
        // 397f: ldc_w 22.36971
        // 3982: ldc_w -3.52259
        // 3985: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3988: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 398b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 398e: aastore
        // 398f: dup
        // 3990: bipush 34
        // 3992: new net/minecraft/client/animation/Keyframe
        // 3995: dup
        // 3996: ldc 2.6667
        // 3998: ldc_w -3.02173
        // 399b: ldc_w 22.37156
        // 399e: ldc_w -2.41802
        // 39a1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 39a4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 39a7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 39aa: aastore
        // 39ab: dup
        // 39ac: bipush 35
        // 39ae: new net/minecraft/client/animation/Keyframe
        // 39b1: dup
        // 39b2: ldc 2.7083
        // 39b4: ldc_w -0.52173
        // 39b7: ldc_w 22.37156
        // 39ba: ldc_w -2.41802
        // 39bd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 39c0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 39c3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 39c6: aastore
        // 39c7: dup
        // 39c8: bipush 36
        // 39ca: new net/minecraft/client/animation/Keyframe
        // 39cd: dup
        // 39ce: ldc_w 2.75
        // 39d1: ldc_w -12.40598
        // 39d4: ldc_w -0.4674
        // 39d7: ldc_w -1.79838
        // 39da: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 39dd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 39e0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 39e3: aastore
        // 39e4: dup
        // 39e5: bipush 37
        // 39e7: new net/minecraft/client/animation/Keyframe
        // 39ea: dup
        // 39eb: ldc_w 2.8333
        // 39ee: fconst_0
        // 39ef: fconst_0
        // 39f0: fconst_0
        // 39f1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 39f4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 39f7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 39fa: aastore
        // 39fb: dup
        // 39fc: bipush 38
        // 39fe: new net/minecraft/client/animation/Keyframe
        // 3a01: dup
        // 3a02: ldc_w 2.9583
        // 3a05: fconst_0
        // 3a06: fconst_0
        // 3a07: fconst_0
        // 3a08: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3a0b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3a0e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3a11: aastore
        // 3a12: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 3a15: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 3a18: ldc "head"
        // 3a1a: new net/minecraft/client/animation/AnimationChannel
        // 3a1d: dup
        // 3a1e: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 3a21: bipush 25
        // 3a23: anewarray 60
        // 3a26: dup
        // 3a27: bipush 0
        // 3a28: new net/minecraft/client/animation/Keyframe
        // 3a2b: dup
        // 3a2c: fconst_0
        // 3a2d: fconst_0
        // 3a2e: fconst_0
        // 3a2f: fconst_0
        // 3a30: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3a33: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3a36: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3a39: aastore
        // 3a3a: dup
        // 3a3b: bipush 1
        // 3a3c: new net/minecraft/client/animation/Keyframe
        // 3a3f: dup
        // 3a40: ldc 0.125
        // 3a42: fconst_0
        // 3a43: fconst_0
        // 3a44: fconst_0
        // 3a45: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3a48: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3a4b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3a4e: aastore
        // 3a4f: dup
        // 3a50: bipush 2
        // 3a51: new net/minecraft/client/animation/Keyframe
        // 3a54: dup
        // 3a55: ldc 0.1667
        // 3a57: fconst_0
        // 3a58: ldc -0.15451
        // 3a5a: ldc 0.47553
        // 3a5c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3a5f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3a62: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3a65: aastore
        // 3a66: dup
        // 3a67: bipush 3
        // 3a68: new net/minecraft/client/animation/Keyframe
        // 3a6b: dup
        // 3a6c: ldc 0.25
        // 3a6e: fconst_0
        // 3a6f: fconst_0
        // 3a70: fconst_0
        // 3a71: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3a74: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3a77: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3a7a: aastore
        // 3a7b: dup
        // 3a7c: bipush 4
        // 3a7d: new net/minecraft/client/animation/Keyframe
        // 3a80: dup
        // 3a81: ldc 0.4167
        // 3a83: fconst_0
        // 3a84: fconst_0
        // 3a85: fconst_0
        // 3a86: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3a89: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3a8c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3a8f: aastore
        // 3a90: dup
        // 3a91: bipush 5
        // 3a92: new net/minecraft/client/animation/Keyframe
        // 3a95: dup
        // 3a96: ldc 1.0417
        // 3a98: fconst_0
        // 3a99: fconst_0
        // 3a9a: fconst_0
        // 3a9b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3a9e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3aa1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3aa4: aastore
        // 3aa5: dup
        // 3aa6: bipush 6
        // 3aa8: new net/minecraft/client/animation/Keyframe
        // 3aab: dup
        // 3aac: ldc 1.1667
        // 3aae: fconst_0
        // 3aaf: fconst_0
        // 3ab0: fconst_0
        // 3ab1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3ab4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ab7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3aba: aastore
        // 3abb: dup
        // 3abc: bipush 7
        // 3abe: new net/minecraft/client/animation/Keyframe
        // 3ac1: dup
        // 3ac2: ldc 1.2917
        // 3ac4: fconst_0
        // 3ac5: fconst_0
        // 3ac6: fconst_0
        // 3ac7: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3aca: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3acd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ad0: aastore
        // 3ad1: dup
        // 3ad2: bipush 8
        // 3ad4: new net/minecraft/client/animation/Keyframe
        // 3ad7: dup
        // 3ad8: ldc 1.4167
        // 3ada: fconst_0
        // 3adb: fconst_0
        // 3adc: fconst_0
        // 3add: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3ae0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ae3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ae6: aastore
        // 3ae7: dup
        // 3ae8: bipush 9
        // 3aea: new net/minecraft/client/animation/Keyframe
        // 3aed: dup
        // 3aee: ldc 1.4583
        // 3af0: fconst_0
        // 3af1: fconst_0
        // 3af2: fconst_0
        // 3af3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3af6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3af9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3afc: aastore
        // 3afd: dup
        // 3afe: bipush 10
        // 3b00: new net/minecraft/client/animation/Keyframe
        // 3b03: dup
        // 3b04: ldc 1.5
        // 3b06: fconst_0
        // 3b07: fconst_0
        // 3b08: fconst_0
        // 3b09: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3b0c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3b0f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3b12: aastore
        // 3b13: dup
        // 3b14: bipush 11
        // 3b16: new net/minecraft/client/animation/Keyframe
        // 3b19: dup
        // 3b1a: ldc 1.5833
        // 3b1c: fconst_0
        // 3b1d: fconst_0
        // 3b1e: fconst_0
        // 3b1f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3b22: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3b25: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3b28: aastore
        // 3b29: dup
        // 3b2a: bipush 12
        // 3b2c: new net/minecraft/client/animation/Keyframe
        // 3b2f: dup
        // 3b30: ldc 1.625
        // 3b32: fconst_0
        // 3b33: fconst_0
        // 3b34: fconst_0
        // 3b35: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3b38: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3b3b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3b3e: aastore
        // 3b3f: dup
        // 3b40: bipush 13
        // 3b42: new net/minecraft/client/animation/Keyframe
        // 3b45: dup
        // 3b46: ldc 1.6667
        // 3b48: ldc -0.22438
        // 3b4a: ldc 0.82319
        // 3b4c: ldc -1.27252
        // 3b4e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3b51: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3b54: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3b57: aastore
        // 3b58: dup
        // 3b59: bipush 14
        // 3b5b: new net/minecraft/client/animation/Keyframe
        // 3b5e: dup
        // 3b5f: ldc 1.8333
        // 3b61: ldc -0.22438
        // 3b63: ldc 0.82319
        // 3b65: ldc -1.27252
        // 3b67: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3b6a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3b6d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3b70: aastore
        // 3b71: dup
        // 3b72: bipush 15
        // 3b74: new net/minecraft/client/animation/Keyframe
        // 3b77: dup
        // 3b78: ldc 1.9167
        // 3b7a: ldc -0.22438
        // 3b7c: ldc 0.82319
        // 3b7e: ldc -1.27252
        // 3b80: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3b83: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3b86: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3b89: aastore
        // 3b8a: dup
        // 3b8b: bipush 16
        // 3b8d: new net/minecraft/client/animation/Keyframe
        // 3b90: dup
        // 3b91: ldc_w 1.9583
        // 3b94: ldc_w -0.52521
        // 3b97: ldc_w 0.96725
        // 3b9a: ldc_w -0.32978
        // 3b9d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3ba0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ba3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ba6: aastore
        // 3ba7: dup
        // 3ba8: bipush 17
        // 3baa: new net/minecraft/client/animation/Keyframe
        // 3bad: dup
        // 3bae: fconst_2
        // 3baf: ldc_w -0.52521
        // 3bb2: ldc_w 0.96725
        // 3bb5: ldc_w -0.32978
        // 3bb8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3bbb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3bbe: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3bc1: aastore
        // 3bc2: dup
        // 3bc3: bipush 18
        // 3bc5: new net/minecraft/client/animation/Keyframe
        // 3bc8: dup
        // 3bc9: ldc 2.0417
        // 3bcb: ldc_w -0.5345
        // 3bce: ldc_w 1.16541
        // 3bd1: ldc_w -0.37206
        // 3bd4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3bd7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3bda: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3bdd: aastore
        // 3bde: dup
        // 3bdf: bipush 19
        // 3be1: new net/minecraft/client/animation/Keyframe
        // 3be4: dup
        // 3be5: ldc 2.0833
        // 3be7: ldc_w -0.5345
        // 3bea: ldc_w 1.16541
        // 3bed: ldc_w -0.37206
        // 3bf0: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3bf3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3bf6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3bf9: aastore
        // 3bfa: dup
        // 3bfb: bipush 20
        // 3bfd: new net/minecraft/client/animation/Keyframe
        // 3c00: dup
        // 3c01: ldc 2.1667
        // 3c03: fconst_0
        // 3c04: fconst_0
        // 3c05: fconst_0
        // 3c06: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3c09: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3c0c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3c0f: aastore
        // 3c10: dup
        // 3c11: bipush 21
        // 3c13: new net/minecraft/client/animation/Keyframe
        // 3c16: dup
        // 3c17: ldc_w 2.3333
        // 3c1a: fconst_0
        // 3c1b: fconst_0
        // 3c1c: fconst_0
        // 3c1d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3c20: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3c23: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3c26: aastore
        // 3c27: dup
        // 3c28: bipush 22
        // 3c2a: new net/minecraft/client/animation/Keyframe
        // 3c2d: dup
        // 3c2e: ldc 2.625
        // 3c30: fconst_0
        // 3c31: fconst_0
        // 3c32: fconst_0
        // 3c33: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3c36: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3c39: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3c3c: aastore
        // 3c3d: dup
        // 3c3e: bipush 23
        // 3c40: new net/minecraft/client/animation/Keyframe
        // 3c43: dup
        // 3c44: ldc_w 2.8333
        // 3c47: fconst_0
        // 3c48: fconst_0
        // 3c49: fconst_0
        // 3c4a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3c4d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3c50: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3c53: aastore
        // 3c54: dup
        // 3c55: bipush 24
        // 3c57: new net/minecraft/client/animation/Keyframe
        // 3c5a: dup
        // 3c5b: ldc_w 2.9583
        // 3c5e: fconst_0
        // 3c5f: fconst_0
        // 3c60: fconst_0
        // 3c61: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 3c64: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3c67: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3c6a: aastore
        // 3c6b: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 3c6e: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 3c71: ldc "right_arm"
        // 3c73: new net/minecraft/client/animation/AnimationChannel
        // 3c76: dup
        // 3c77: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 3c7a: bipush 37
        // 3c7c: anewarray 60
        // 3c7f: dup
        // 3c80: bipush 0
        // 3c81: new net/minecraft/client/animation/Keyframe
        // 3c84: dup
        // 3c85: fconst_0
        // 3c86: fconst_0
        // 3c87: fconst_0
        // 3c88: fconst_0
        // 3c89: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3c8c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3c8f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3c92: aastore
        // 3c93: dup
        // 3c94: bipush 1
        // 3c95: new net/minecraft/client/animation/Keyframe
        // 3c98: dup
        // 3c99: ldc 0.125
        // 3c9b: fconst_0
        // 3c9c: fconst_0
        // 3c9d: fconst_0
        // 3c9e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3ca1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ca4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ca7: aastore
        // 3ca8: dup
        // 3ca9: bipush 2
        // 3caa: new net/minecraft/client/animation/Keyframe
        // 3cad: dup
        // 3cae: ldc 0.1667
        // 3cb0: ldc -7.38733
        // 3cb2: ldc 1.29876
        // 3cb4: ldc 9.91615
        // 3cb6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3cb9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3cbc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3cbf: aastore
        // 3cc0: dup
        // 3cc1: bipush 3
        // 3cc2: new net/minecraft/client/animation/Keyframe
        // 3cc5: dup
        // 3cc6: ldc 0.2917
        // 3cc8: ldc -7.38733
        // 3cca: ldc 1.29876
        // 3ccc: ldc 9.91615
        // 3cce: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3cd1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3cd4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3cd7: aastore
        // 3cd8: dup
        // 3cd9: bipush 4
        // 3cda: new net/minecraft/client/animation/Keyframe
        // 3cdd: dup
        // 3cde: ldc 0.375
        // 3ce0: ldc 10.0
        // 3ce2: fconst_0
        // 3ce3: ldc 32.5
        // 3ce5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3ce8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ceb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3cee: aastore
        // 3cef: dup
        // 3cf0: bipush 5
        // 3cf1: new net/minecraft/client/animation/Keyframe
        // 3cf4: dup
        // 3cf5: ldc 0.4167
        // 3cf7: ldc -34.55418
        // 3cf9: ldc 11.73507
        // 3cfb: ldc 36.8361
        // 3cfd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3d00: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3d03: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3d06: aastore
        // 3d07: dup
        // 3d08: bipush 6
        // 3d0a: new net/minecraft/client/animation/Keyframe
        // 3d0d: dup
        // 3d0e: ldc 0.4583
        // 3d10: ldc_w -82.47403
        // 3d13: ldc_w 17.82361
        // 3d16: ldc_w 2.17224
        // 3d19: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3d1c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3d1f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3d22: aastore
        // 3d23: dup
        // 3d24: bipush 7
        // 3d26: new net/minecraft/client/animation/Keyframe
        // 3d29: dup
        // 3d2a: ldc 0.5
        // 3d2c: ldc_w -85.08388
        // 3d2f: ldc_w 14.26971
        // 3d32: ldc_w 1.99595
        // 3d35: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3d38: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3d3b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3d3e: aastore
        // 3d3f: dup
        // 3d40: bipush 8
        // 3d42: new net/minecraft/client/animation/Keyframe
        // 3d45: dup
        // 3d46: ldc 0.5417
        // 3d48: ldc_w -85.16266
        // 3d4b: ldc_w 13.19102
        // 3d4e: ldc_w 2.43976
        // 3d51: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3d54: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3d57: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3d5a: aastore
        // 3d5b: dup
        // 3d5c: bipush 9
        // 3d5e: new net/minecraft/client/animation/Keyframe
        // 3d61: dup
        // 3d62: ldc 0.5833
        // 3d64: ldc -92.79
        // 3d66: ldc 0.73
        // 3d68: ldc 1.39
        // 3d6a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3d6d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3d70: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3d73: aastore
        // 3d74: dup
        // 3d75: bipush 10
        // 3d77: new net/minecraft/client/animation/Keyframe
        // 3d7a: dup
        // 3d7b: ldc 0.75
        // 3d7d: ldc -92.79
        // 3d7f: ldc 0.73
        // 3d81: ldc 1.39
        // 3d83: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3d86: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3d89: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3d8c: aastore
        // 3d8d: dup
        // 3d8e: bipush 11
        // 3d90: new net/minecraft/client/animation/Keyframe
        // 3d93: dup
        // 3d94: ldc 0.8333
        // 3d96: ldc -95.83405
        // 3d98: ldc 33.18639
        // 3d9a: ldc -0.40081
        // 3d9c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3d9f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3da2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3da5: aastore
        // 3da6: dup
        // 3da7: bipush 12
        // 3da9: new net/minecraft/client/animation/Keyframe
        // 3dac: dup
        // 3dad: ldc_w 1.25
        // 3db0: ldc -95.83
        // 3db2: ldc 33.19
        // 3db4: ldc -0.4
        // 3db6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3db9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3dbc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3dbf: aastore
        // 3dc0: dup
        // 3dc1: bipush 13
        // 3dc3: new net/minecraft/client/animation/Keyframe
        // 3dc6: dup
        // 3dc7: ldc 1.2917
        // 3dc9: ldc_w -98.33
        // 3dcc: ldc 33.19
        // 3dce: ldc -0.4
        // 3dd0: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3dd3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3dd6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3dd9: aastore
        // 3dda: dup
        // 3ddb: bipush 14
        // 3ddd: new net/minecraft/client/animation/Keyframe
        // 3de0: dup
        // 3de1: ldc_w 1.5417
        // 3de4: ldc_w -56.46674
        // 3de7: ldc_w 3.3853
        // 3dea: ldc_w 14.45894
        // 3ded: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3df0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3df3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3df6: aastore
        // 3df7: dup
        // 3df8: bipush 15
        // 3dfa: new net/minecraft/client/animation/Keyframe
        // 3dfd: dup
        // 3dfe: ldc 1.6667
        // 3e00: ldc_w -56.46674
        // 3e03: ldc_w 3.3853
        // 3e06: ldc_w 14.45894
        // 3e09: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3e0c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3e0f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3e12: aastore
        // 3e13: dup
        // 3e14: bipush 16
        // 3e16: new net/minecraft/client/animation/Keyframe
        // 3e19: dup
        // 3e1a: ldc 1.8333
        // 3e1c: ldc_w -56.46674
        // 3e1f: ldc_w 3.3853
        // 3e22: ldc_w 14.45894
        // 3e25: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3e28: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3e2b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3e2e: aastore
        // 3e2f: dup
        // 3e30: bipush 17
        // 3e32: new net/minecraft/client/animation/Keyframe
        // 3e35: dup
        // 3e36: fconst_2
        // 3e37: ldc_w -56.46674
        // 3e3a: ldc_w 3.3853
        // 3e3d: ldc_w 14.45894
        // 3e40: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3e43: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3e46: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3e49: aastore
        // 3e4a: dup
        // 3e4b: bipush 18
        // 3e4d: new net/minecraft/client/animation/Keyframe
        // 3e50: dup
        // 3e51: ldc 2.0417
        // 3e53: ldc_w -56.46674
        // 3e56: ldc_w 3.3853
        // 3e59: ldc_w 14.45894
        // 3e5c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3e5f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3e62: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3e65: aastore
        // 3e66: dup
        // 3e67: bipush 19
        // 3e69: new net/minecraft/client/animation/Keyframe
        // 3e6c: dup
        // 3e6d: ldc 2.1667
        // 3e6f: ldc_w -84.12204
        // 3e72: ldc_w 8.95753
        // 3e75: ldc_w 14.11779
        // 3e78: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3e7b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3e7e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3e81: aastore
        // 3e82: dup
        // 3e83: bipush 20
        // 3e85: new net/minecraft/client/animation/Keyframe
        // 3e88: dup
        // 3e89: ldc_w 2.2083
        // 3e8c: ldc_w -84.12204
        // 3e8f: ldc_w 8.95753
        // 3e92: ldc_w 14.11779
        // 3e95: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3e98: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3e9b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3e9e: aastore
        // 3e9f: dup
        // 3ea0: bipush 21
        // 3ea2: new net/minecraft/client/animation/Keyframe
        // 3ea5: dup
        // 3ea6: ldc_w 2.25
        // 3ea9: ldc_w -93.6065
        // 3eac: ldc_w 13.90544
        // 3eaf: ldc_w 15.98524
        // 3eb2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3eb5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3eb8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ebb: aastore
        // 3ebc: dup
        // 3ebd: bipush 22
        // 3ebf: new net/minecraft/client/animation/Keyframe
        // 3ec2: dup
        // 3ec3: ldc_w 2.3333
        // 3ec6: ldc_w -124.48661
        // 3ec9: ldc_w 66.29146
        // 3ecc: ldc_w -7.28605
        // 3ecf: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3ed2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ed5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ed8: aastore
        // 3ed9: dup
        // 3eda: bipush 23
        // 3edc: new net/minecraft/client/animation/Keyframe
        // 3edf: dup
        // 3ee0: ldc 2.375
        // 3ee2: ldc_w -129.4866
        // 3ee5: ldc_w 66.29146
        // 3ee8: ldc_w -7.28605
        // 3eeb: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3eee: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ef1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ef4: aastore
        // 3ef5: dup
        // 3ef6: bipush 24
        // 3ef8: new net/minecraft/client/animation/Keyframe
        // 3efb: dup
        // 3efc: ldc 2.4167
        // 3efe: ldc_w -108.91607
        // 3f01: ldc_w 1.79762
        // 3f04: ldc_w 20.93924
        // 3f07: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3f0a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3f0d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3f10: aastore
        // 3f11: dup
        // 3f12: bipush 25
        // 3f14: new net/minecraft/client/animation/Keyframe
        // 3f17: dup
        // 3f18: ldc_w 2.5
        // 3f1b: ldc_w -102.18303
        // 3f1e: ldc_w 4.35881
        // 3f21: ldc_w 17.40962
        // 3f24: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3f27: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3f2a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3f2d: aastore
        // 3f2e: dup
        // 3f2f: bipush 26
        // 3f31: new net/minecraft/client/animation/Keyframe
        // 3f34: dup
        // 3f35: ldc 2.5417
        // 3f37: ldc_w -98.33642
        // 3f3a: ldc_w -0.70114
        // 3f3d: ldc_w 4.09322
        // 3f40: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3f43: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3f46: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3f49: aastore
        // 3f4a: dup
        // 3f4b: bipush 27
        // 3f4d: new net/minecraft/client/animation/Keyframe
        // 3f50: dup
        // 3f51: ldc 2.625
        // 3f53: ldc_w -98.39385
        // 3f56: ldc_w 6.71929
        // 3f59: ldc_w 3.00137
        // 3f5c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3f5f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3f62: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3f65: aastore
        // 3f66: dup
        // 3f67: bipush 28
        // 3f69: new net/minecraft/client/animation/Keyframe
        // 3f6c: dup
        // 3f6d: ldc 2.6667
        // 3f6f: ldc_w -98.33981
        // 3f72: ldc_w 1.77244
        // 3f75: ldc_w 3.7307
        // 3f78: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3f7b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3f7e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3f81: aastore
        // 3f82: dup
        // 3f83: bipush 29
        // 3f85: new net/minecraft/client/animation/Keyframe
        // 3f88: dup
        // 3f89: ldc 2.7083
        // 3f8b: ldc_w -100.70987
        // 3f8e: ldc_w 3.48829
        // 3f91: ldc_w 7.1138
        // 3f94: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3f97: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3f9a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3f9d: aastore
        // 3f9e: dup
        // 3f9f: bipush 30
        // 3fa1: new net/minecraft/client/animation/Keyframe
        // 3fa4: dup
        // 3fa5: ldc_w 2.75
        // 3fa8: ldc_w -97.95
        // 3fab: ldc_w 6.92
        // 3fae: ldc_w 13.88
        // 3fb1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3fb4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3fb7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3fba: aastore
        // 3fbb: dup
        // 3fbc: bipush 31
        // 3fbe: new net/minecraft/client/animation/Keyframe
        // 3fc1: dup
        // 3fc2: ldc_w 2.7917
        // 3fc5: ldc_w -87.95
        // 3fc8: ldc_w 6.92
        // 3fcb: ldc_w 13.88
        // 3fce: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3fd1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3fd4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3fd7: aastore
        // 3fd8: dup
        // 3fd9: bipush 32
        // 3fdb: new net/minecraft/client/animation/Keyframe
        // 3fde: dup
        // 3fdf: ldc_w 2.8333
        // 3fe2: ldc_w -97.95
        // 3fe5: ldc_w 6.92
        // 3fe8: ldc_w 13.88
        // 3feb: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 3fee: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 3ff1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 3ff4: aastore
        // 3ff5: dup
        // 3ff6: bipush 33
        // 3ff8: new net/minecraft/client/animation/Keyframe
        // 3ffb: dup
        // 3ffc: ldc 2.875
        // 3ffe: ldc_w -102.95
        // 4001: ldc_w 6.92
        // 4004: ldc_w 13.88
        // 4007: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 400a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 400d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4010: aastore
        // 4011: dup
        // 4012: bipush 34
        // 4014: new net/minecraft/client/animation/Keyframe
        // 4017: dup
        // 4018: ldc_w 2.9167
        // 401b: ldc_w -76.475
        // 401e: ldc_w 3.46
        // 4021: ldc_w 6.94
        // 4024: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4027: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 402a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 402d: aastore
        // 402e: dup
        // 402f: bipush 35
        // 4031: new net/minecraft/client/animation/Keyframe
        // 4034: dup
        // 4035: ldc_w 2.9583
        // 4038: ldc_w -26.475
        // 403b: ldc_w 3.46
        // 403e: ldc_w 6.94
        // 4041: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4044: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4047: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 404a: aastore
        // 404b: dup
        // 404c: bipush 36
        // 404e: new net/minecraft/client/animation/Keyframe
        // 4051: dup
        // 4052: ldc 3.0
        // 4054: fconst_0
        // 4055: fconst_0
        // 4056: fconst_0
        // 4057: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 405a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 405d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4060: aastore
        // 4061: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4064: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4067: ldc "right_arm"
        // 4069: new net/minecraft/client/animation/AnimationChannel
        // 406c: dup
        // 406d: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 4070: bipush 29
        // 4072: anewarray 60
        // 4075: dup
        // 4076: bipush 0
        // 4077: new net/minecraft/client/animation/Keyframe
        // 407a: dup
        // 407b: fconst_0
        // 407c: fconst_0
        // 407d: fconst_0
        // 407e: fconst_0
        // 407f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4082: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4085: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4088: aastore
        // 4089: dup
        // 408a: bipush 1
        // 408b: new net/minecraft/client/animation/Keyframe
        // 408e: dup
        // 408f: ldc 0.125
        // 4091: fconst_0
        // 4092: fconst_0
        // 4093: fconst_0
        // 4094: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4097: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 409a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 409d: aastore
        // 409e: dup
        // 409f: bipush 2
        // 40a0: new net/minecraft/client/animation/Keyframe
        // 40a3: dup
        // 40a4: ldc 0.2917
        // 40a6: fconst_0
        // 40a7: fconst_0
        // 40a8: fconst_0
        // 40a9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 40ac: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 40af: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 40b2: aastore
        // 40b3: dup
        // 40b4: bipush 3
        // 40b5: new net/minecraft/client/animation/Keyframe
        // 40b8: dup
        // 40b9: ldc 0.375
        // 40bb: fconst_0
        // 40bc: fconst_0
        // 40bd: fconst_0
        // 40be: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 40c1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 40c4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 40c7: aastore
        // 40c8: dup
        // 40c9: bipush 4
        // 40ca: new net/minecraft/client/animation/Keyframe
        // 40cd: dup
        // 40ce: ldc 0.5833
        // 40d0: fconst_0
        // 40d1: fconst_0
        // 40d2: fconst_0
        // 40d3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 40d6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 40d9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 40dc: aastore
        // 40dd: dup
        // 40de: bipush 5
        // 40df: new net/minecraft/client/animation/Keyframe
        // 40e2: dup
        // 40e3: ldc 0.75
        // 40e5: fconst_0
        // 40e6: fconst_0
        // 40e7: fconst_0
        // 40e8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 40eb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 40ee: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 40f1: aastore
        // 40f2: dup
        // 40f3: bipush 6
        // 40f5: new net/minecraft/client/animation/Keyframe
        // 40f8: dup
        // 40f9: ldc 0.8333
        // 40fb: ldc_w 0.25358
        // 40fe: ldc_w -0.20153
        // 4101: ldc_w 2.21248
        // 4104: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4107: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 410a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 410d: aastore
        // 410e: dup
        // 410f: bipush 7
        // 4111: new net/minecraft/client/animation/Keyframe
        // 4114: dup
        // 4115: ldc_w 1.25
        // 4118: ldc 0.25
        // 411a: ldc_w -0.2
        // 411d: ldc_w 2.21
        // 4120: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4123: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4126: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4129: aastore
        // 412a: dup
        // 412b: bipush 8
        // 412d: new net/minecraft/client/animation/Keyframe
        // 4130: dup
        // 4131: ldc 1.2917
        // 4133: ldc 0.25
        // 4135: ldc_w -0.2
        // 4138: ldc_w 2.21
        // 413b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 413e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4141: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4144: aastore
        // 4145: dup
        // 4146: bipush 9
        // 4148: new net/minecraft/client/animation/Keyframe
        // 414b: dup
        // 414c: ldc_w 1.5417
        // 414f: ldc_w -0.26323
        // 4152: ldc_w -1.46323
        // 4155: ldc_w 0.66566
        // 4158: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 415b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 415e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4161: aastore
        // 4162: dup
        // 4163: bipush 10
        // 4165: new net/minecraft/client/animation/Keyframe
        // 4168: dup
        // 4169: ldc 1.6667
        // 416b: ldc_w -0.26323
        // 416e: ldc_w -1.46323
        // 4171: ldc_w 0.66566
        // 4174: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4177: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 417a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 417d: aastore
        // 417e: dup
        // 417f: bipush 11
        // 4181: new net/minecraft/client/animation/Keyframe
        // 4184: dup
        // 4185: ldc 1.8333
        // 4187: ldc_w -0.26323
        // 418a: ldc_w -1.46323
        // 418d: ldc_w 0.66566
        // 4190: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4193: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4196: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4199: aastore
        // 419a: dup
        // 419b: bipush 12
        // 419d: new net/minecraft/client/animation/Keyframe
        // 41a0: dup
        // 41a1: fconst_2
        // 41a2: ldc_w -0.26323
        // 41a5: ldc_w -1.46323
        // 41a8: ldc_w 0.66566
        // 41ab: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 41ae: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 41b1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 41b4: aastore
        // 41b5: dup
        // 41b6: bipush 13
        // 41b8: new net/minecraft/client/animation/Keyframe
        // 41bb: dup
        // 41bc: ldc 2.0417
        // 41be: ldc_w -0.26323
        // 41c1: ldc_w -1.46323
        // 41c4: ldc_w 0.66566
        // 41c7: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 41ca: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 41cd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 41d0: aastore
        // 41d1: dup
        // 41d2: bipush 14
        // 41d4: new net/minecraft/client/animation/Keyframe
        // 41d7: dup
        // 41d8: ldc_w 2.25
        // 41db: ldc_w -0.51
        // 41de: ldc_w -0.38
        // 41e1: ldc_w 0.8
        // 41e4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 41e7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 41ea: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 41ed: aastore
        // 41ee: dup
        // 41ef: bipush 15
        // 41f1: new net/minecraft/client/animation/Keyframe
        // 41f4: dup
        // 41f5: ldc_w 2.3333
        // 41f8: ldc_w -0.51
        // 41fb: ldc_w -0.38
        // 41fe: ldc_w 0.8
        // 4201: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4204: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4207: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 420a: aastore
        // 420b: dup
        // 420c: bipush 16
        // 420e: new net/minecraft/client/animation/Keyframe
        // 4211: dup
        // 4212: ldc 2.375
        // 4214: ldc_w -0.51
        // 4217: ldc_w -0.38
        // 421a: ldc_w 0.8
        // 421d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4220: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4223: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4226: aastore
        // 4227: dup
        // 4228: bipush 17
        // 422a: new net/minecraft/client/animation/Keyframe
        // 422d: dup
        // 422e: ldc 2.4167
        // 4230: ldc_w -2.14094
        // 4233: ldc_w 0.69619
        // 4236: ldc_w 1.23422
        // 4239: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 423c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 423f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4242: aastore
        // 4243: dup
        // 4244: bipush 18
        // 4246: new net/minecraft/client/animation/Keyframe
        // 4249: dup
        // 424a: ldc 2.4583
        // 424c: ldc_w -0.97932
        // 424f: ldc_w 0.38244
        // 4252: ldc_w 0.12884
        // 4255: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4258: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 425b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 425e: aastore
        // 425f: dup
        // 4260: bipush 19
        // 4262: new net/minecraft/client/animation/Keyframe
        // 4265: dup
        // 4266: ldc 2.5417
        // 4268: ldc_w -1.55232
        // 426b: ldc_w 1.79904
        // 426e: ldc_w 0.37956
        // 4271: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4274: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4277: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 427a: aastore
        // 427b: dup
        // 427c: bipush 20
        // 427e: new net/minecraft/client/animation/Keyframe
        // 4281: dup
        // 4282: ldc 2.625
        // 4284: ldc_w -1.53125
        // 4287: ldc_w 1.64598
        // 428a: ldc_w 1.41168
        // 428d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4290: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4293: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4296: aastore
        // 4297: dup
        // 4298: bipush 21
        // 429a: new net/minecraft/client/animation/Keyframe
        // 429d: dup
        // 429e: ldc 2.6667
        // 42a0: ldc_w -1.57256
        // 42a3: ldc_w 1.05375
        // 42a6: ldc_w 1.32469
        // 42a9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 42ac: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 42af: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 42b2: aastore
        // 42b3: dup
        // 42b4: bipush 22
        // 42b6: new net/minecraft/client/animation/Keyframe
        // 42b9: dup
        // 42ba: ldc_w 2.75
        // 42bd: ldc_w -1.33
        // 42c0: ldc_w 0.16
        // 42c3: ldc_w 1.02
        // 42c6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 42c9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 42cc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 42cf: aastore
        // 42d0: dup
        // 42d1: bipush 23
        // 42d3: new net/minecraft/client/animation/Keyframe
        // 42d6: dup
        // 42d7: ldc_w 2.7917
        // 42da: ldc_w -1.33
        // 42dd: ldc_w 0.16
        // 42e0: ldc_w 1.02
        // 42e3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 42e6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 42e9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 42ec: aastore
        // 42ed: dup
        // 42ee: bipush 24
        // 42f0: new net/minecraft/client/animation/Keyframe
        // 42f3: dup
        // 42f4: ldc_w 2.8333
        // 42f7: ldc_w -1.33
        // 42fa: ldc_w 0.16
        // 42fd: ldc_w 1.02
        // 4300: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4303: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4306: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4309: aastore
        // 430a: dup
        // 430b: bipush 25
        // 430d: new net/minecraft/client/animation/Keyframe
        // 4310: dup
        // 4311: ldc 2.875
        // 4313: ldc_w -1.33
        // 4316: ldc_w 0.16
        // 4319: ldc_w 1.02
        // 431c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 431f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4322: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4325: aastore
        // 4326: dup
        // 4327: bipush 26
        // 4329: new net/minecraft/client/animation/Keyframe
        // 432c: dup
        // 432d: ldc_w 2.9167
        // 4330: ldc_w -0.5748
        // 4333: ldc_w 0.38848
        // 4336: ldc_w 1.45646
        // 4339: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 433c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 433f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4342: aastore
        // 4343: dup
        // 4344: bipush 27
        // 4346: new net/minecraft/client/animation/Keyframe
        // 4349: dup
        // 434a: ldc_w 2.9583
        // 434d: ldc_w -0.67
        // 4350: ldc_w 0.08
        // 4353: ldc_w 0.51
        // 4356: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4359: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 435c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 435f: aastore
        // 4360: dup
        // 4361: bipush 28
        // 4363: new net/minecraft/client/animation/Keyframe
        // 4366: dup
        // 4367: ldc 3.0
        // 4369: fconst_0
        // 436a: fconst_0
        // 436b: fconst_0
        // 436c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 436f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4372: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4375: aastore
        // 4376: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4379: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 437c: ldc "left_arm"
        // 437e: new net/minecraft/client/animation/AnimationChannel
        // 4381: dup
        // 4382: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 4385: bipush 25
        // 4387: anewarray 60
        // 438a: dup
        // 438b: bipush 0
        // 438c: new net/minecraft/client/animation/Keyframe
        // 438f: dup
        // 4390: fconst_0
        // 4391: fconst_0
        // 4392: fconst_0
        // 4393: fconst_0
        // 4394: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4397: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 439a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 439d: aastore
        // 439e: dup
        // 439f: bipush 1
        // 43a0: new net/minecraft/client/animation/Keyframe
        // 43a3: dup
        // 43a4: ldc 0.125
        // 43a6: fconst_0
        // 43a7: fconst_0
        // 43a8: fconst_0
        // 43a9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 43ac: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 43af: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 43b2: aastore
        // 43b3: dup
        // 43b4: bipush 2
        // 43b5: new net/minecraft/client/animation/Keyframe
        // 43b8: dup
        // 43b9: ldc 0.2083
        // 43bb: ldc_w 25.0
        // 43be: fconst_0
        // 43bf: ldc_w -37.5
        // 43c2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 43c5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 43c8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 43cb: aastore
        // 43cc: dup
        // 43cd: bipush 3
        // 43ce: new net/minecraft/client/animation/Keyframe
        // 43d1: dup
        // 43d2: ldc 0.25
        // 43d4: ldc_w -21.59341
        // 43d7: ldc_w -12.60837
        // 43da: ldc_w -45.69252
        // 43dd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 43e0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 43e3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 43e6: aastore
        // 43e7: dup
        // 43e8: bipush 4
        // 43e9: new net/minecraft/client/animation/Keyframe
        // 43ec: dup
        // 43ed: ldc 0.2917
        // 43ef: ldc_w -120.7755
        // 43f2: ldc_w -5.21988
        // 43f5: ldc_w -2.02064
        // 43f8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 43fb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 43fe: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4401: aastore
        // 4402: dup
        // 4403: bipush 5
        // 4404: new net/minecraft/client/animation/Keyframe
        // 4407: dup
        // 4408: ldc 0.375
        // 440a: ldc_w -98.27419
        // 440d: ldc_w -1.79323
        // 4410: ldc_w -1.15048
        // 4413: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4416: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4419: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 441c: aastore
        // 441d: dup
        // 441e: bipush 6
        // 4420: new net/minecraft/client/animation/Keyframe
        // 4423: dup
        // 4424: ldc 0.4167
        // 4426: ldc_w -93.27
        // 4429: ldc_w -1.79
        // 442c: ldc_w -1.15
        // 442f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4432: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4435: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4438: aastore
        // 4439: dup
        // 443a: bipush 7
        // 443c: new net/minecraft/client/animation/Keyframe
        // 443f: dup
        // 4440: ldc 0.5417
        // 4442: ldc_w -93.27419
        // 4445: ldc_w -1.79323
        // 4448: ldc_w -1.15048
        // 444b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 444e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4451: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4454: aastore
        // 4455: dup
        // 4456: bipush 8
        // 4458: new net/minecraft/client/animation/Keyframe
        // 445b: dup
        // 445c: ldc 0.5833
        // 445e: ldc_w -93.55693
        // 4461: ldc_w -22.3224
        // 4464: ldc_w 3.64383
        // 4467: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 446a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 446d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4470: aastore
        // 4471: dup
        // 4472: bipush 9
        // 4474: new net/minecraft/client/animation/Keyframe
        // 4477: dup
        // 4478: ldc_w 0.7083
        // 447b: ldc_w -93.55693
        // 447e: ldc_w -22.3224
        // 4481: ldc_w 3.64383
        // 4484: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4487: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 448a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 448d: aastore
        // 448e: dup
        // 448f: bipush 10
        // 4491: new net/minecraft/client/animation/Keyframe
        // 4494: dup
        // 4495: ldc 1.1667
        // 4497: ldc_w -93.55693
        // 449a: ldc_w -22.3224
        // 449d: ldc_w 3.64383
        // 44a0: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 44a3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 44a6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 44a9: aastore
        // 44aa: dup
        // 44ab: bipush 11
        // 44ad: new net/minecraft/client/animation/Keyframe
        // 44b0: dup
        // 44b1: ldc 1.2083
        // 44b3: ldc_w -95.75
        // 44b6: ldc_w -2.42
        // 44b9: ldc_w 5.97
        // 44bc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 44bf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 44c2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 44c5: aastore
        // 44c6: dup
        // 44c7: bipush 12
        // 44c9: new net/minecraft/client/animation/Keyframe
        // 44cc: dup
        // 44cd: ldc_w 1.25
        // 44d0: ldc_w -98.4029
        // 44d3: ldc_w -17.39503
        // 44d6: ldc_w 6.85104
        // 44d9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 44dc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 44df: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 44e2: aastore
        // 44e3: dup
        // 44e4: bipush 13
        // 44e6: new net/minecraft/client/animation/Keyframe
        // 44e9: dup
        // 44ea: ldc 1.2917
        // 44ec: ldc_w -101.24523
        // 44ef: ldc_w -29.87096
        // 44f2: ldc_w 7.69993
        // 44f5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 44f8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 44fb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 44fe: aastore
        // 44ff: dup
        // 4500: bipush 14
        // 4502: new net/minecraft/client/animation/Keyframe
        // 4505: dup
        // 4506: ldc 1.5833
        // 4508: ldc_w -101.25
        // 450b: ldc_w -29.87
        // 450e: ldc_w 7.7
        // 4511: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4514: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4517: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 451a: aastore
        // 451b: dup
        // 451c: bipush 15
        // 451e: new net/minecraft/client/animation/Keyframe
        // 4521: dup
        // 4522: ldc 1.6667
        // 4524: ldc_w -88.17772
        // 4527: ldc_w -42.09094
        // 452a: ldc_w 10.96195
        // 452d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4530: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4533: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4536: aastore
        // 4537: dup
        // 4538: bipush 16
        // 453a: new net/minecraft/client/animation/Keyframe
        // 453d: dup
        // 453e: ldc 1.8333
        // 4540: ldc_w -88.17772
        // 4543: ldc_w -42.09094
        // 4546: ldc_w 10.96195
        // 4549: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 454c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 454f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4552: aastore
        // 4553: dup
        // 4554: bipush 17
        // 4556: new net/minecraft/client/animation/Keyframe
        // 4559: dup
        // 455a: ldc_w 1.9583
        // 455d: ldc_w -88.17772
        // 4560: ldc_w -42.09094
        // 4563: ldc_w 10.96195
        // 4566: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4569: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 456c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 456f: aastore
        // 4570: dup
        // 4571: bipush 18
        // 4573: new net/minecraft/client/animation/Keyframe
        // 4576: dup
        // 4577: ldc 2.1667
        // 4579: ldc_w -88.17772
        // 457c: ldc_w -42.09094
        // 457f: ldc_w 10.96195
        // 4582: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4585: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4588: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 458b: aastore
        // 458c: dup
        // 458d: bipush 19
        // 458f: new net/minecraft/client/animation/Keyframe
        // 4592: dup
        // 4593: ldc_w 2.2083
        // 4596: ldc_w -88.58526
        // 4599: ldc_w -17.10045
        // 459c: ldc_w 11.7676
        // 459f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 45a2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 45a5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 45a8: aastore
        // 45a9: dup
        // 45aa: bipush 20
        // 45ac: new net/minecraft/client/animation/Keyframe
        // 45af: dup
        // 45b0: ldc_w 2.3333
        // 45b3: ldc_w -88.59
        // 45b6: ldc_w -17.1
        // 45b9: ldc_w 11.77
        // 45bc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 45bf: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 45c2: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 45c5: aastore
        // 45c6: dup
        // 45c7: bipush 21
        // 45c9: new net/minecraft/client/animation/Keyframe
        // 45cc: dup
        // 45cd: ldc 2.4167
        // 45cf: ldc_w -46.59531
        // 45d2: ldc_w -16.13694
        // 45d5: ldc_w -3.85578
        // 45d8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 45db: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 45de: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 45e1: aastore
        // 45e2: dup
        // 45e3: bipush 22
        // 45e5: new net/minecraft/client/animation/Keyframe
        // 45e8: dup
        // 45e9: ldc_w 2.5
        // 45ec: ldc_w -24.5317
        // 45ef: ldc_w -19.0214
        // 45f2: ldc_w -13.70805
        // 45f5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 45f8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 45fb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 45fe: aastore
        // 45ff: dup
        // 4600: bipush 23
        // 4602: new net/minecraft/client/animation/Keyframe
        // 4605: dup
        // 4606: ldc_w 2.8333
        // 4609: fconst_0
        // 460a: fconst_0
        // 460b: fconst_0
        // 460c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 460f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4612: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4615: aastore
        // 4616: dup
        // 4617: bipush 24
        // 4619: new net/minecraft/client/animation/Keyframe
        // 461c: dup
        // 461d: ldc_w 2.9583
        // 4620: fconst_0
        // 4621: fconst_0
        // 4622: fconst_0
        // 4623: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4626: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4629: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 462c: aastore
        // 462d: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4630: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4633: ldc "left_arm"
        // 4635: new net/minecraft/client/animation/AnimationChannel
        // 4638: dup
        // 4639: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 463c: bipush 10
        // 463e: anewarray 60
        // 4641: dup
        // 4642: bipush 0
        // 4643: new net/minecraft/client/animation/Keyframe
        // 4646: dup
        // 4647: fconst_0
        // 4648: fconst_0
        // 4649: fconst_0
        // 464a: fconst_0
        // 464b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 464e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4651: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4654: aastore
        // 4655: dup
        // 4656: bipush 1
        // 4657: new net/minecraft/client/animation/Keyframe
        // 465a: dup
        // 465b: ldc 0.125
        // 465d: fconst_0
        // 465e: fconst_0
        // 465f: fconst_0
        // 4660: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4663: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4666: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4669: aastore
        // 466a: dup
        // 466b: bipush 2
        // 466c: new net/minecraft/client/animation/Keyframe
        // 466f: dup
        // 4670: ldc 0.2083
        // 4672: fconst_0
        // 4673: fconst_0
        // 4674: fconst_0
        // 4675: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4678: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 467b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 467e: aastore
        // 467f: dup
        // 4680: bipush 3
        // 4681: new net/minecraft/client/animation/Keyframe
        // 4684: dup
        // 4685: ldc 0.4167
        // 4687: fconst_0
        // 4688: fconst_0
        // 4689: fconst_0
        // 468a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 468d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4690: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4693: aastore
        // 4694: dup
        // 4695: bipush 4
        // 4696: new net/minecraft/client/animation/Keyframe
        // 4699: dup
        // 469a: ldc 1.2083
        // 469c: fconst_0
        // 469d: fconst_0
        // 469e: fconst_0
        // 469f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 46a2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 46a5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 46a8: aastore
        // 46a9: dup
        // 46aa: bipush 5
        // 46ab: new net/minecraft/client/animation/Keyframe
        // 46ae: dup
        // 46af: ldc 1.5833
        // 46b1: fconst_0
        // 46b2: fconst_0
        // 46b3: fconst_0
        // 46b4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 46b7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 46ba: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 46bd: aastore
        // 46be: dup
        // 46bf: bipush 6
        // 46c1: new net/minecraft/client/animation/Keyframe
        // 46c4: dup
        // 46c5: ldc 1.6667
        // 46c7: ldc_w -0.00677
        // 46ca: ldc_w -0.76064
        // 46cd: ldc_w 3.19059
        // 46d0: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 46d3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 46d6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 46d9: aastore
        // 46da: dup
        // 46db: bipush 7
        // 46dd: new net/minecraft/client/animation/Keyframe
        // 46e0: dup
        // 46e1: ldc_w 2.3333
        // 46e4: ldc_w 0.0512
        // 46e7: ldc_w -0.76176
        // 46ea: ldc_w 3.12882
        // 46ed: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 46f0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 46f3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 46f6: aastore
        // 46f7: dup
        // 46f8: bipush 8
        // 46fa: new net/minecraft/client/animation/Keyframe
        // 46fd: dup
        // 46fe: ldc_w 2.8333
        // 4701: fconst_0
        // 4702: fconst_0
        // 4703: fconst_0
        // 4704: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4707: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 470a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 470d: aastore
        // 470e: dup
        // 470f: bipush 9
        // 4711: new net/minecraft/client/animation/Keyframe
        // 4714: dup
        // 4715: ldc_w 2.9583
        // 4718: fconst_0
        // 4719: fconst_0
        // 471a: fconst_0
        // 471b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 471e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4721: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4724: aastore
        // 4725: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4728: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 472b: ldc "right_leg"
        // 472d: new net/minecraft/client/animation/AnimationChannel
        // 4730: dup
        // 4731: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 4734: bipush 9
        // 4736: anewarray 60
        // 4739: dup
        // 473a: bipush 0
        // 473b: new net/minecraft/client/animation/Keyframe
        // 473e: dup
        // 473f: fconst_0
        // 4740: fconst_0
        // 4741: fconst_0
        // 4742: fconst_0
        // 4743: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4746: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4749: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 474c: aastore
        // 474d: dup
        // 474e: bipush 1
        // 474f: new net/minecraft/client/animation/Keyframe
        // 4752: dup
        // 4753: ldc 0.125
        // 4755: fconst_0
        // 4756: fconst_0
        // 4757: fconst_0
        // 4758: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 475b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 475e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4761: aastore
        // 4762: dup
        // 4763: bipush 2
        // 4764: new net/minecraft/client/animation/Keyframe
        // 4767: dup
        // 4768: ldc 0.2083
        // 476a: ldc 7.5
        // 476c: fconst_0
        // 476d: fconst_0
        // 476e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4771: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4774: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4777: aastore
        // 4778: dup
        // 4779: bipush 3
        // 477a: new net/minecraft/client/animation/Keyframe
        // 477d: dup
        // 477e: ldc 2.2917
        // 4780: ldc 7.5
        // 4782: fconst_0
        // 4783: fconst_0
        // 4784: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4787: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 478a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 478d: aastore
        // 478e: dup
        // 478f: bipush 4
        // 4790: new net/minecraft/client/animation/Keyframe
        // 4793: dup
        // 4794: ldc 2.7083
        // 4796: ldc 7.5
        // 4798: fconst_0
        // 4799: fconst_0
        // 479a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 479d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 47a0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 47a3: aastore
        // 47a4: dup
        // 47a5: bipush 5
        // 47a6: new net/minecraft/client/animation/Keyframe
        // 47a9: dup
        // 47aa: ldc_w 2.7917
        // 47ad: ldc 5.0
        // 47af: fconst_0
        // 47b0: fconst_0
        // 47b1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 47b4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 47b7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 47ba: aastore
        // 47bb: dup
        // 47bc: bipush 6
        // 47be: new net/minecraft/client/animation/Keyframe
        // 47c1: dup
        // 47c2: ldc_w 2.8333
        // 47c5: ldc 5.0
        // 47c7: fconst_0
        // 47c8: fconst_0
        // 47c9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 47cc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 47cf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 47d2: aastore
        // 47d3: dup
        // 47d4: bipush 7
        // 47d6: new net/minecraft/client/animation/Keyframe
        // 47d9: dup
        // 47da: ldc 2.875
        // 47dc: fconst_0
        // 47dd: fconst_0
        // 47de: fconst_0
        // 47df: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 47e2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 47e5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 47e8: aastore
        // 47e9: dup
        // 47ea: bipush 8
        // 47ec: new net/minecraft/client/animation/Keyframe
        // 47ef: dup
        // 47f0: ldc_w 2.9583
        // 47f3: fconst_0
        // 47f4: fconst_0
        // 47f5: fconst_0
        // 47f6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 47f9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 47fc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 47ff: aastore
        // 4800: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4803: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4806: ldc "right_leg"
        // 4808: new net/minecraft/client/animation/AnimationChannel
        // 480b: dup
        // 480c: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 480f: bipush 8
        // 4811: anewarray 60
        // 4814: dup
        // 4815: bipush 0
        // 4816: new net/minecraft/client/animation/Keyframe
        // 4819: dup
        // 481a: fconst_0
        // 481b: fconst_0
        // 481c: fconst_0
        // 481d: fconst_0
        // 481e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4821: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4824: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4827: aastore
        // 4828: dup
        // 4829: bipush 1
        // 482a: new net/minecraft/client/animation/Keyframe
        // 482d: dup
        // 482e: ldc 0.125
        // 4830: fconst_0
        // 4831: fconst_0
        // 4832: fconst_0
        // 4833: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4836: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4839: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 483c: aastore
        // 483d: dup
        // 483e: bipush 2
        // 483f: new net/minecraft/client/animation/Keyframe
        // 4842: dup
        // 4843: ldc 0.2083
        // 4845: fconst_0
        // 4846: fconst_0
        // 4847: fconst_0
        // 4848: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 484b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 484e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4851: aastore
        // 4852: dup
        // 4853: bipush 3
        // 4854: new net/minecraft/client/animation/Keyframe
        // 4857: dup
        // 4858: ldc 2.2917
        // 485a: fconst_0
        // 485b: fconst_0
        // 485c: fconst_0
        // 485d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4860: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4863: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4866: aastore
        // 4867: dup
        // 4868: bipush 4
        // 4869: new net/minecraft/client/animation/Keyframe
        // 486c: dup
        // 486d: ldc 2.7083
        // 486f: fconst_0
        // 4870: fconst_0
        // 4871: fconst_0
        // 4872: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4875: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4878: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 487b: aastore
        // 487c: dup
        // 487d: bipush 5
        // 487e: new net/minecraft/client/animation/Keyframe
        // 4881: dup
        // 4882: ldc_w 2.7917
        // 4885: fconst_0
        // 4886: ldc_w 0.09
        // 4889: ldc_w -0.11
        // 488c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 488f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4892: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4895: aastore
        // 4896: dup
        // 4897: bipush 6
        // 4899: new net/minecraft/client/animation/Keyframe
        // 489c: dup
        // 489d: ldc_w 2.8333
        // 48a0: fconst_0
        // 48a1: fconst_0
        // 48a2: fconst_0
        // 48a3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 48a6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 48a9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 48ac: aastore
        // 48ad: dup
        // 48ae: bipush 7
        // 48b0: new net/minecraft/client/animation/Keyframe
        // 48b3: dup
        // 48b4: ldc_w 2.9583
        // 48b7: fconst_0
        // 48b8: fconst_0
        // 48b9: fconst_0
        // 48ba: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 48bd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 48c0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 48c3: aastore
        // 48c4: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 48c7: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 48ca: ldc "left_leg"
        // 48cc: new net/minecraft/client/animation/AnimationChannel
        // 48cf: dup
        // 48d0: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 48d3: bipush 11
        // 48d5: anewarray 60
        // 48d8: dup
        // 48d9: bipush 0
        // 48da: new net/minecraft/client/animation/Keyframe
        // 48dd: dup
        // 48de: fconst_0
        // 48df: fconst_0
        // 48e0: fconst_0
        // 48e1: fconst_0
        // 48e2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 48e5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 48e8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 48eb: aastore
        // 48ec: dup
        // 48ed: bipush 1
        // 48ee: new net/minecraft/client/animation/Keyframe
        // 48f1: dup
        // 48f2: ldc 0.125
        // 48f4: fconst_0
        // 48f5: fconst_0
        // 48f6: fconst_0
        // 48f7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 48fa: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 48fd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4900: aastore
        // 4901: dup
        // 4902: bipush 2
        // 4903: new net/minecraft/client/animation/Keyframe
        // 4906: dup
        // 4907: ldc 0.2083
        // 4909: ldc -10.0
        // 490b: fconst_0
        // 490c: fconst_0
        // 490d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4910: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4913: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4916: aastore
        // 4917: dup
        // 4918: bipush 3
        // 4919: new net/minecraft/client/animation/Keyframe
        // 491c: dup
        // 491d: ldc 2.0417
        // 491f: ldc -10.0
        // 4921: fconst_0
        // 4922: fconst_0
        // 4923: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4926: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4929: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 492c: aastore
        // 492d: dup
        // 492e: bipush 4
        // 492f: new net/minecraft/client/animation/Keyframe
        // 4932: dup
        // 4933: ldc_w 2.25
        // 4936: ldc -10.0
        // 4938: fconst_0
        // 4939: fconst_0
        // 493a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 493d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4940: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4943: aastore
        // 4944: dup
        // 4945: bipush 5
        // 4946: new net/minecraft/client/animation/Keyframe
        // 4949: dup
        // 494a: ldc_w 2.3333
        // 494d: ldc -10.0
        // 494f: fconst_0
        // 4950: fconst_0
        // 4951: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4954: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4957: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 495a: aastore
        // 495b: dup
        // 495c: bipush 6
        // 495e: new net/minecraft/client/animation/Keyframe
        // 4961: dup
        // 4962: ldc 2.4167
        // 4964: ldc -10.0
        // 4966: fconst_0
        // 4967: fconst_0
        // 4968: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 496b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 496e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4971: aastore
        // 4972: dup
        // 4973: bipush 7
        // 4975: new net/minecraft/client/animation/Keyframe
        // 4978: dup
        // 4979: ldc 2.4583
        // 497b: ldc -10.0
        // 497d: fconst_0
        // 497e: fconst_0
        // 497f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4982: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4985: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4988: aastore
        // 4989: dup
        // 498a: bipush 8
        // 498c: new net/minecraft/client/animation/Keyframe
        // 498f: dup
        // 4990: ldc_w 2.5
        // 4993: ldc -10.0
        // 4995: fconst_0
        // 4996: fconst_0
        // 4997: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 499a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 499d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 49a0: aastore
        // 49a1: dup
        // 49a2: bipush 9
        // 49a4: new net/minecraft/client/animation/Keyframe
        // 49a7: dup
        // 49a8: ldc 2.625
        // 49aa: ldc -10.0
        // 49ac: fconst_0
        // 49ad: fconst_0
        // 49ae: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 49b1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 49b4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 49b7: aastore
        // 49b8: dup
        // 49b9: bipush 10
        // 49bb: new net/minecraft/client/animation/Keyframe
        // 49be: dup
        // 49bf: ldc_w 2.9583
        // 49c2: fconst_0
        // 49c3: fconst_0
        // 49c4: fconst_0
        // 49c5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 49c8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 49cb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 49ce: aastore
        // 49cf: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 49d2: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 49d5: ldc "left_leg"
        // 49d7: new net/minecraft/client/animation/AnimationChannel
        // 49da: dup
        // 49db: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 49de: bipush 11
        // 49e0: anewarray 60
        // 49e3: dup
        // 49e4: bipush 0
        // 49e5: new net/minecraft/client/animation/Keyframe
        // 49e8: dup
        // 49e9: fconst_0
        // 49ea: fconst_0
        // 49eb: fconst_0
        // 49ec: fconst_0
        // 49ed: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 49f0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 49f3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 49f6: aastore
        // 49f7: dup
        // 49f8: bipush 1
        // 49f9: new net/minecraft/client/animation/Keyframe
        // 49fc: dup
        // 49fd: ldc 0.125
        // 49ff: fconst_0
        // 4a00: fconst_0
        // 4a01: fconst_0
        // 4a02: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a05: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4a08: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4a0b: aastore
        // 4a0c: dup
        // 4a0d: bipush 2
        // 4a0e: new net/minecraft/client/animation/Keyframe
        // 4a11: dup
        // 4a12: ldc 0.2083
        // 4a14: fconst_0
        // 4a15: fconst_0
        // 4a16: fconst_0
        // 4a17: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a1a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4a1d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4a20: aastore
        // 4a21: dup
        // 4a22: bipush 3
        // 4a23: new net/minecraft/client/animation/Keyframe
        // 4a26: dup
        // 4a27: ldc 2.0417
        // 4a29: fconst_0
        // 4a2a: fconst_0
        // 4a2b: fconst_0
        // 4a2c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a2f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4a32: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4a35: aastore
        // 4a36: dup
        // 4a37: bipush 4
        // 4a38: new net/minecraft/client/animation/Keyframe
        // 4a3b: dup
        // 4a3c: ldc_w 2.25
        // 4a3f: fconst_0
        // 4a40: fconst_0
        // 4a41: fconst_0
        // 4a42: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a45: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4a48: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4a4b: aastore
        // 4a4c: dup
        // 4a4d: bipush 5
        // 4a4e: new net/minecraft/client/animation/Keyframe
        // 4a51: dup
        // 4a52: ldc_w 2.3333
        // 4a55: fconst_0
        // 4a56: fconst_0
        // 4a57: fconst_0
        // 4a58: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a5b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4a5e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4a61: aastore
        // 4a62: dup
        // 4a63: bipush 6
        // 4a65: new net/minecraft/client/animation/Keyframe
        // 4a68: dup
        // 4a69: ldc 2.4167
        // 4a6b: fconst_0
        // 4a6c: fconst_0
        // 4a6d: fconst_0
        // 4a6e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a71: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4a74: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4a77: aastore
        // 4a78: dup
        // 4a79: bipush 7
        // 4a7b: new net/minecraft/client/animation/Keyframe
        // 4a7e: dup
        // 4a7f: ldc 2.4583
        // 4a81: fconst_0
        // 4a82: fconst_0
        // 4a83: fconst_0
        // 4a84: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a87: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4a8a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4a8d: aastore
        // 4a8e: dup
        // 4a8f: bipush 8
        // 4a91: new net/minecraft/client/animation/Keyframe
        // 4a94: dup
        // 4a95: ldc_w 2.5
        // 4a98: fconst_0
        // 4a99: fconst_0
        // 4a9a: fconst_0
        // 4a9b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4a9e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4aa1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4aa4: aastore
        // 4aa5: dup
        // 4aa6: bipush 9
        // 4aa8: new net/minecraft/client/animation/Keyframe
        // 4aab: dup
        // 4aac: ldc 2.625
        // 4aae: fconst_0
        // 4aaf: fconst_0
        // 4ab0: fconst_0
        // 4ab1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4ab4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4ab7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4aba: aastore
        // 4abb: dup
        // 4abc: bipush 10
        // 4abe: new net/minecraft/client/animation/Keyframe
        // 4ac1: dup
        // 4ac2: ldc_w 2.9583
        // 4ac5: fconst_0
        // 4ac6: fconst_0
        // 4ac7: fconst_0
        // 4ac8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4acb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4ace: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4ad1: aastore
        // 4ad2: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4ad5: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4ad8: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.build ()Lnet/minecraft/client/animation/AnimationDefinition;
        // 4adb: putstatic net/minecraft/client/animation/definitions/CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_NOITEM_GET Lnet/minecraft/client/animation/AnimationDefinition;
        // 4ade: ldc 3.0
        // 4ae0: invokestatic net/minecraft/client/animation/AnimationDefinition$Builder.withLength (F)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4ae3: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.looping ()Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4ae6: ldc "body"
        // 4ae8: new net/minecraft/client/animation/AnimationChannel
        // 4aeb: dup
        // 4aec: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 4aef: bipush 23
        // 4af1: anewarray 60
        // 4af4: dup
        // 4af5: bipush 0
        // 4af6: new net/minecraft/client/animation/Keyframe
        // 4af9: dup
        // 4afa: fconst_0
        // 4afb: fconst_0
        // 4afc: fconst_0
        // 4afd: fconst_0
        // 4afe: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b01: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b04: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4b07: aastore
        // 4b08: dup
        // 4b09: bipush 1
        // 4b0a: new net/minecraft/client/animation/Keyframe
        // 4b0d: dup
        // 4b0e: ldc 0.125
        // 4b10: fconst_0
        // 4b11: fconst_0
        // 4b12: fconst_0
        // 4b13: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b16: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b19: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4b1c: aastore
        // 4b1d: dup
        // 4b1e: bipush 2
        // 4b1f: new net/minecraft/client/animation/Keyframe
        // 4b22: dup
        // 4b23: ldc 0.1667
        // 4b25: ldc 18.0
        // 4b27: fconst_0
        // 4b28: fconst_0
        // 4b29: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b2c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b2f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4b32: aastore
        // 4b33: dup
        // 4b34: bipush 3
        // 4b35: new net/minecraft/client/animation/Keyframe
        // 4b38: dup
        // 4b39: ldc 0.2917
        // 4b3b: ldc 24.0
        // 4b3d: fconst_0
        // 4b3e: fconst_0
        // 4b3f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b42: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b45: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4b48: aastore
        // 4b49: dup
        // 4b4a: bipush 4
        // 4b4b: new net/minecraft/client/animation/Keyframe
        // 4b4e: dup
        // 4b4f: ldc 0.375
        // 4b51: ldc 15.0
        // 4b53: fconst_0
        // 4b54: fconst_0
        // 4b55: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b58: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b5b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4b5e: aastore
        // 4b5f: dup
        // 4b60: bipush 5
        // 4b61: new net/minecraft/client/animation/Keyframe
        // 4b64: dup
        // 4b65: ldc 0.4167
        // 4b67: ldc 12.5
        // 4b69: fconst_0
        // 4b6a: fconst_0
        // 4b6b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b6e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b71: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4b74: aastore
        // 4b75: dup
        // 4b76: bipush 6
        // 4b78: new net/minecraft/client/animation/Keyframe
        // 4b7b: dup
        // 4b7c: ldc 0.5833
        // 4b7e: ldc 12.5
        // 4b80: fconst_0
        // 4b81: fconst_0
        // 4b82: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b85: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b88: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4b8b: aastore
        // 4b8c: dup
        // 4b8d: bipush 7
        // 4b8f: new net/minecraft/client/animation/Keyframe
        // 4b92: dup
        // 4b93: ldc 0.75
        // 4b95: ldc 12.5
        // 4b97: fconst_0
        // 4b98: fconst_0
        // 4b99: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4b9c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4b9f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4ba2: aastore
        // 4ba3: dup
        // 4ba4: bipush 8
        // 4ba6: new net/minecraft/client/animation/Keyframe
        // 4ba9: dup
        // 4baa: ldc 0.8333
        // 4bac: ldc 14.72765
        // 4bae: ldc -31.63886
        // 4bb0: ldc -7.85085
        // 4bb2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4bb5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4bb8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4bbb: aastore
        // 4bbc: dup
        // 4bbd: bipush 9
        // 4bbf: new net/minecraft/client/animation/Keyframe
        // 4bc2: dup
        // 4bc3: ldc 0.9167
        // 4bc5: ldc 14.72765
        // 4bc7: ldc -31.63886
        // 4bc9: ldc -7.85085
        // 4bcb: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4bce: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4bd1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4bd4: aastore
        // 4bd5: dup
        // 4bd6: bipush 10
        // 4bd8: new net/minecraft/client/animation/Keyframe
        // 4bdb: dup
        // 4bdc: ldc 1.0417
        // 4bde: ldc 14.72765
        // 4be0: ldc -31.63886
        // 4be2: ldc -7.85085
        // 4be4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4be7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4bea: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4bed: aastore
        // 4bee: dup
        // 4bef: bipush 11
        // 4bf1: new net/minecraft/client/animation/Keyframe
        // 4bf4: dup
        // 4bf5: ldc 1.125
        // 4bf7: ldc 12.40525
        // 4bf9: ldc -4.4E-4
        // 4bfb: ldc 0.00829
        // 4bfd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4c00: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4c03: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4c06: aastore
        // 4c07: dup
        // 4c08: bipush 12
        // 4c0a: new net/minecraft/client/animation/Keyframe
        // 4c0d: dup
        // 4c0e: ldc 1.2083
        // 4c10: ldc 12.40525
        // 4c12: ldc -4.4E-4
        // 4c14: ldc 0.00829
        // 4c16: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4c19: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4c1c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4c1f: aastore
        // 4c20: dup
        // 4c21: bipush 13
        // 4c23: new net/minecraft/client/animation/Keyframe
        // 4c26: dup
        // 4c27: ldc 1.2917
        // 4c29: ldc 13.92716
        // 4c2b: ldc 26.80536
        // 4c2d: ldc 6.38918
        // 4c2f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4c32: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4c35: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4c38: aastore
        // 4c39: dup
        // 4c3a: bipush 14
        // 4c3c: new net/minecraft/client/animation/Keyframe
        // 4c3f: dup
        // 4c40: ldc 1.625
        // 4c42: ldc 13.93
        // 4c44: ldc 26.81
        // 4c46: ldc 6.39
        // 4c48: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4c4b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4c4e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4c51: aastore
        // 4c52: dup
        // 4c53: bipush 15
        // 4c55: new net/minecraft/client/animation/Keyframe
        // 4c58: dup
        // 4c59: ldc 1.7083
        // 4c5b: ldc 12.40725
        // 4c5d: ldc_w 0.00444
        // 4c60: ldc 0.00783
        // 4c62: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4c65: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4c68: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4c6b: aastore
        // 4c6c: dup
        // 4c6d: bipush 16
        // 4c6f: new net/minecraft/client/animation/Keyframe
        // 4c72: dup
        // 4c73: ldc 2.0417
        // 4c75: ldc 12.40725
        // 4c77: ldc_w 0.00444
        // 4c7a: ldc 0.00783
        // 4c7c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4c7f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4c82: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4c85: aastore
        // 4c86: dup
        // 4c87: bipush 17
        // 4c89: new net/minecraft/client/animation/Keyframe
        // 4c8c: dup
        // 4c8d: ldc 2.125
        // 4c8f: ldc 12.40725
        // 4c91: fconst_0
        // 4c92: ldc 0.00783
        // 4c94: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4c97: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4c9a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4c9d: aastore
        // 4c9e: dup
        // 4c9f: bipush 18
        // 4ca1: new net/minecraft/client/animation/Keyframe
        // 4ca4: dup
        // 4ca5: ldc_w 2.25
        // 4ca8: fconst_0
        // 4ca9: fconst_0
        // 4caa: fconst_0
        // 4cab: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4cae: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4cb1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4cb4: aastore
        // 4cb5: dup
        // 4cb6: bipush 19
        // 4cb8: new net/minecraft/client/animation/Keyframe
        // 4cbb: dup
        // 4cbc: ldc 2.4583
        // 4cbe: fconst_0
        // 4cbf: fconst_0
        // 4cc0: fconst_0
        // 4cc1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4cc4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4cc7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4cca: aastore
        // 4ccb: dup
        // 4ccc: bipush 20
        // 4cce: new net/minecraft/client/animation/Keyframe
        // 4cd1: dup
        // 4cd2: ldc_w 2.5
        // 4cd5: fconst_0
        // 4cd6: fconst_0
        // 4cd7: fconst_0
        // 4cd8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4cdb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4cde: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4ce1: aastore
        // 4ce2: dup
        // 4ce3: bipush 21
        // 4ce5: new net/minecraft/client/animation/Keyframe
        // 4ce8: dup
        // 4ce9: ldc 2.6667
        // 4ceb: fconst_0
        // 4cec: fconst_0
        // 4ced: fconst_0
        // 4cee: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4cf1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4cf4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4cf7: aastore
        // 4cf8: dup
        // 4cf9: bipush 22
        // 4cfb: new net/minecraft/client/animation/Keyframe
        // 4cfe: dup
        // 4cff: ldc_w 2.9583
        // 4d02: fconst_0
        // 4d03: fconst_0
        // 4d04: fconst_0
        // 4d05: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4d08: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4d0b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4d0e: aastore
        // 4d0f: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4d12: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4d15: ldc "body"
        // 4d17: new net/minecraft/client/animation/AnimationChannel
        // 4d1a: dup
        // 4d1b: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 4d1e: bipush 12
        // 4d20: anewarray 60
        // 4d23: dup
        // 4d24: bipush 0
        // 4d25: new net/minecraft/client/animation/Keyframe
        // 4d28: dup
        // 4d29: fconst_0
        // 4d2a: fconst_0
        // 4d2b: fconst_0
        // 4d2c: fconst_0
        // 4d2d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4d30: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4d33: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4d36: aastore
        // 4d37: dup
        // 4d38: bipush 1
        // 4d39: new net/minecraft/client/animation/Keyframe
        // 4d3c: dup
        // 4d3d: ldc 0.125
        // 4d3f: fconst_0
        // 4d40: fconst_0
        // 4d41: fconst_0
        // 4d42: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4d45: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4d48: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4d4b: aastore
        // 4d4c: dup
        // 4d4d: bipush 2
        // 4d4e: new net/minecraft/client/animation/Keyframe
        // 4d51: dup
        // 4d52: ldc 0.2083
        // 4d54: fconst_0
        // 4d55: ldc 0.6
        // 4d57: fconst_0
        // 4d58: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4d5b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4d5e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4d61: aastore
        // 4d62: dup
        // 4d63: bipush 3
        // 4d64: new net/minecraft/client/animation/Keyframe
        // 4d67: dup
        // 4d68: ldc 0.4167
        // 4d6a: fconst_0
        // 4d6b: ldc 0.5
        // 4d6d: fconst_0
        // 4d6e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4d71: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4d74: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4d77: aastore
        // 4d78: dup
        // 4d79: bipush 4
        // 4d7a: new net/minecraft/client/animation/Keyframe
        // 4d7d: dup
        // 4d7e: ldc 1.625
        // 4d80: fconst_0
        // 4d81: ldc 0.4
        // 4d83: fconst_0
        // 4d84: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4d87: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4d8a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4d8d: aastore
        // 4d8e: dup
        // 4d8f: bipush 5
        // 4d90: new net/minecraft/client/animation/Keyframe
        // 4d93: dup
        // 4d94: ldc 1.7083
        // 4d96: fconst_0
        // 4d97: ldc_w 0.34
        // 4d9a: fconst_0
        // 4d9b: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4d9e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4da1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4da4: aastore
        // 4da5: dup
        // 4da6: bipush 6
        // 4da8: new net/minecraft/client/animation/Keyframe
        // 4dab: dup
        // 4dac: ldc 2.0417
        // 4dae: fconst_0
        // 4daf: ldc_w 0.34
        // 4db2: fconst_0
        // 4db3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4db6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4db9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4dbc: aastore
        // 4dbd: dup
        // 4dbe: bipush 7
        // 4dc0: new net/minecraft/client/animation/Keyframe
        // 4dc3: dup
        // 4dc4: ldc_w 2.25
        // 4dc7: fconst_0
        // 4dc8: fconst_0
        // 4dc9: fconst_0
        // 4dca: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4dcd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4dd0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4dd3: aastore
        // 4dd4: dup
        // 4dd5: bipush 8
        // 4dd7: new net/minecraft/client/animation/Keyframe
        // 4dda: dup
        // 4ddb: ldc 2.4583
        // 4ddd: fconst_0
        // 4dde: fconst_0
        // 4ddf: fconst_0
        // 4de0: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4de3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4de6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4de9: aastore
        // 4dea: dup
        // 4deb: bipush 9
        // 4ded: new net/minecraft/client/animation/Keyframe
        // 4df0: dup
        // 4df1: ldc_w 2.5
        // 4df4: fconst_0
        // 4df5: fconst_0
        // 4df6: fconst_0
        // 4df7: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4dfa: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4dfd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4e00: aastore
        // 4e01: dup
        // 4e02: bipush 10
        // 4e04: new net/minecraft/client/animation/Keyframe
        // 4e07: dup
        // 4e08: ldc 2.6667
        // 4e0a: fconst_0
        // 4e0b: fconst_0
        // 4e0c: fconst_0
        // 4e0d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4e10: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4e13: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4e16: aastore
        // 4e17: dup
        // 4e18: bipush 11
        // 4e1a: new net/minecraft/client/animation/Keyframe
        // 4e1d: dup
        // 4e1e: ldc_w 2.9583
        // 4e21: fconst_0
        // 4e22: fconst_0
        // 4e23: fconst_0
        // 4e24: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 4e27: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4e2a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4e2d: aastore
        // 4e2e: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 4e31: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 4e34: ldc "head"
        // 4e36: new net/minecraft/client/animation/AnimationChannel
        // 4e39: dup
        // 4e3a: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 4e3d: bipush 32
        // 4e3f: anewarray 60
        // 4e42: dup
        // 4e43: bipush 0
        // 4e44: new net/minecraft/client/animation/Keyframe
        // 4e47: dup
        // 4e48: fconst_0
        // 4e49: fconst_0
        // 4e4a: fconst_0
        // 4e4b: fconst_0
        // 4e4c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4e4f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4e52: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4e55: aastore
        // 4e56: dup
        // 4e57: bipush 1
        // 4e58: new net/minecraft/client/animation/Keyframe
        // 4e5b: dup
        // 4e5c: ldc 0.125
        // 4e5e: fconst_0
        // 4e5f: fconst_0
        // 4e60: fconst_0
        // 4e61: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4e64: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4e67: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4e6a: aastore
        // 4e6b: dup
        // 4e6c: bipush 2
        // 4e6d: new net/minecraft/client/animation/Keyframe
        // 4e70: dup
        // 4e71: ldc 0.1667
        // 4e73: ldc -20.0
        // 4e75: fconst_0
        // 4e76: fconst_0
        // 4e77: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4e7a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4e7d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4e80: aastore
        // 4e81: dup
        // 4e82: bipush 3
        // 4e83: new net/minecraft/client/animation/Keyframe
        // 4e86: dup
        // 4e87: ldc 0.2083
        // 4e89: ldc -20.0
        // 4e8b: fconst_0
        // 4e8c: fconst_0
        // 4e8d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4e90: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4e93: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4e96: aastore
        // 4e97: dup
        // 4e98: bipush 4
        // 4e99: new net/minecraft/client/animation/Keyframe
        // 4e9c: dup
        // 4e9d: ldc 0.25
        // 4e9f: ldc -2.5
        // 4ea1: fconst_0
        // 4ea2: fconst_0
        // 4ea3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4ea6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4ea9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4eac: aastore
        // 4ead: dup
        // 4eae: bipush 5
        // 4eaf: new net/minecraft/client/animation/Keyframe
        // 4eb2: dup
        // 4eb3: ldc 0.2917
        // 4eb5: ldc -5.0
        // 4eb7: fconst_0
        // 4eb8: fconst_0
        // 4eb9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4ebc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4ebf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4ec2: aastore
        // 4ec3: dup
        // 4ec4: bipush 6
        // 4ec6: new net/minecraft/client/animation/Keyframe
        // 4ec9: dup
        // 4eca: ldc 0.375
        // 4ecc: fconst_0
        // 4ecd: fconst_0
        // 4ece: fconst_0
        // 4ecf: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4ed2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4ed5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4ed8: aastore
        // 4ed9: dup
        // 4eda: bipush 7
        // 4edc: new net/minecraft/client/animation/Keyframe
        // 4edf: dup
        // 4ee0: ldc 0.4167
        // 4ee2: fconst_0
        // 4ee3: fconst_0
        // 4ee4: fconst_0
        // 4ee5: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4ee8: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4eeb: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4eee: aastore
        // 4eef: dup
        // 4ef0: bipush 8
        // 4ef2: new net/minecraft/client/animation/Keyframe
        // 4ef5: dup
        // 4ef6: ldc 0.5833
        // 4ef8: fconst_0
        // 4ef9: fconst_0
        // 4efa: fconst_0
        // 4efb: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4efe: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4f01: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4f04: aastore
        // 4f05: dup
        // 4f06: bipush 9
        // 4f08: new net/minecraft/client/animation/Keyframe
        // 4f0b: dup
        // 4f0c: ldc 0.6667
        // 4f0e: fconst_0
        // 4f0f: ldc -20.0
        // 4f11: fconst_0
        // 4f12: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4f15: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4f18: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4f1b: aastore
        // 4f1c: dup
        // 4f1d: bipush 10
        // 4f1f: new net/minecraft/client/animation/Keyframe
        // 4f22: dup
        // 4f23: ldc 0.75
        // 4f25: fconst_0
        // 4f26: ldc -20.0
        // 4f28: fconst_0
        // 4f29: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4f2c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4f2f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4f32: aastore
        // 4f33: dup
        // 4f34: bipush 11
        // 4f36: new net/minecraft/client/animation/Keyframe
        // 4f39: dup
        // 4f3a: ldc 0.8333
        // 4f3c: fconst_0
        // 4f3d: ldc 10.0
        // 4f3f: fconst_0
        // 4f40: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4f43: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4f46: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4f49: aastore
        // 4f4a: dup
        // 4f4b: bipush 12
        // 4f4d: new net/minecraft/client/animation/Keyframe
        // 4f50: dup
        // 4f51: ldc 1.0417
        // 4f53: fconst_0
        // 4f54: ldc 10.0
        // 4f56: fconst_0
        // 4f57: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4f5a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4f5d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4f60: aastore
        // 4f61: dup
        // 4f62: bipush 13
        // 4f64: new net/minecraft/client/animation/Keyframe
        // 4f67: dup
        // 4f68: ldc 1.1667
        // 4f6a: fconst_0
        // 4f6b: ldc 10.0
        // 4f6d: fconst_0
        // 4f6e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4f71: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4f74: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4f77: aastore
        // 4f78: dup
        // 4f79: bipush 14
        // 4f7b: new net/minecraft/client/animation/Keyframe
        // 4f7e: dup
        // 4f7f: ldc 1.2083
        // 4f81: fconst_0
        // 4f82: ldc 27.5
        // 4f84: fconst_0
        // 4f85: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4f88: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4f8b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4f8e: aastore
        // 4f8f: dup
        // 4f90: bipush 15
        // 4f92: new net/minecraft/client/animation/Keyframe
        // 4f95: dup
        // 4f96: ldc 1.2917
        // 4f98: fconst_0
        // 4f99: fconst_0
        // 4f9a: fconst_0
        // 4f9b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4f9e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4fa1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4fa4: aastore
        // 4fa5: dup
        // 4fa6: bipush 16
        // 4fa8: new net/minecraft/client/animation/Keyframe
        // 4fab: dup
        // 4fac: ldc 1.4167
        // 4fae: fconst_0
        // 4faf: fconst_0
        // 4fb0: fconst_0
        // 4fb1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4fb4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4fb7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4fba: aastore
        // 4fbb: dup
        // 4fbc: bipush 17
        // 4fbe: new net/minecraft/client/animation/Keyframe
        // 4fc1: dup
        // 4fc2: ldc 1.4583
        // 4fc4: fconst_0
        // 4fc5: fconst_0
        // 4fc6: fconst_0
        // 4fc7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4fca: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4fcd: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4fd0: aastore
        // 4fd1: dup
        // 4fd2: bipush 18
        // 4fd4: new net/minecraft/client/animation/Keyframe
        // 4fd7: dup
        // 4fd8: ldc 1.5
        // 4fda: fconst_0
        // 4fdb: fconst_0
        // 4fdc: fconst_0
        // 4fdd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4fe0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4fe3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4fe6: aastore
        // 4fe7: dup
        // 4fe8: bipush 19
        // 4fea: new net/minecraft/client/animation/Keyframe
        // 4fed: dup
        // 4fee: ldc 1.5833
        // 4ff0: fconst_0
        // 4ff1: fconst_0
        // 4ff2: fconst_0
        // 4ff3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 4ff6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 4ff9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 4ffc: aastore
        // 4ffd: dup
        // 4ffe: bipush 20
        // 5000: new net/minecraft/client/animation/Keyframe
        // 5003: dup
        // 5004: ldc 1.625
        // 5006: fconst_0
        // 5007: ldc -2.5
        // 5009: fconst_0
        // 500a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 500d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5010: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5013: aastore
        // 5014: dup
        // 5015: bipush 21
        // 5017: new net/minecraft/client/animation/Keyframe
        // 501a: dup
        // 501b: ldc 1.7083
        // 501d: ldc_w 0.57
        // 5020: ldc_w -1.25
        // 5023: ldc_w 0.07
        // 5026: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5029: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 502c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 502f: aastore
        // 5030: dup
        // 5031: bipush 22
        // 5033: new net/minecraft/client/animation/Keyframe
        // 5036: dup
        // 5037: ldc 1.75
        // 5039: ldc_w 0.89798
        // 503c: ldc_w -18.12465
        // 503f: ldc_w -0.16276
        // 5042: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5045: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5048: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 504b: aastore
        // 504c: dup
        // 504d: bipush 23
        // 504f: new net/minecraft/client/animation/Keyframe
        // 5052: dup
        // 5053: ldc 1.7917
        // 5055: ldc_w 1.21328
        // 5058: ldc_w -21.15422
        // 505b: ldc_w -0.2148
        // 505e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5061: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5064: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5067: aastore
        // 5068: dup
        // 5069: bipush 24
        // 506b: new net/minecraft/client/animation/Keyframe
        // 506e: dup
        // 506f: ldc 1.875
        // 5071: ldc_w 1.21328
        // 5074: ldc_w -21.15422
        // 5077: ldc_w -0.2148
        // 507a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 507d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5080: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5083: aastore
        // 5084: dup
        // 5085: bipush 25
        // 5087: new net/minecraft/client/animation/Keyframe
        // 508a: dup
        // 508b: fconst_2
        // 508c: ldc_w 1.21328
        // 508f: ldc_w -21.15422
        // 5092: ldc_w -0.2148
        // 5095: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5098: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 509b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 509e: aastore
        // 509f: dup
        // 50a0: bipush 26
        // 50a2: new net/minecraft/client/animation/Keyframe
        // 50a5: dup
        // 50a6: ldc 2.0417
        // 50a8: ldc_w 2.56546
        // 50ab: ldc_w 0.76525
        // 50ae: ldc_w 0.57246
        // 50b1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 50b4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 50b7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 50ba: aastore
        // 50bb: dup
        // 50bc: bipush 27
        // 50be: new net/minecraft/client/animation/Keyframe
        // 50c1: dup
        // 50c2: ldc 2.2917
        // 50c4: ldc_w 4.53867
        // 50c7: ldc_w 7.47675
        // 50ca: ldc_w 0.59181
        // 50cd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 50d0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 50d3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 50d6: aastore
        // 50d7: dup
        // 50d8: bipush 28
        // 50da: new net/minecraft/client/animation/Keyframe
        // 50dd: dup
        // 50de: ldc_w 2.5
        // 50e1: ldc_w 4.53867
        // 50e4: ldc_w 7.47675
        // 50e7: ldc_w 0.59181
        // 50ea: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 50ed: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 50f0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 50f3: aastore
        // 50f4: dup
        // 50f5: bipush 29
        // 50f7: new net/minecraft/client/animation/Keyframe
        // 50fa: dup
        // 50fb: ldc 2.5417
        // 50fd: fconst_0
        // 50fe: fconst_0
        // 50ff: fconst_0
        // 5100: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5103: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5106: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5109: aastore
        // 510a: dup
        // 510b: bipush 30
        // 510d: new net/minecraft/client/animation/Keyframe
        // 5110: dup
        // 5111: ldc_w 2.9583
        // 5114: fconst_0
        // 5115: ldc_w -360.0
        // 5118: fconst_0
        // 5119: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 511c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 511f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5122: aastore
        // 5123: dup
        // 5124: bipush 31
        // 5126: new net/minecraft/client/animation/Keyframe
        // 5129: dup
        // 512a: ldc 3.0
        // 512c: fconst_0
        // 512d: fconst_0
        // 512e: fconst_0
        // 512f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5132: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5135: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5138: aastore
        // 5139: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 513c: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 513f: ldc "head"
        // 5141: new net/minecraft/client/animation/AnimationChannel
        // 5144: dup
        // 5145: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 5148: bipush 17
        // 514a: anewarray 60
        // 514d: dup
        // 514e: bipush 0
        // 514f: new net/minecraft/client/animation/Keyframe
        // 5152: dup
        // 5153: fconst_0
        // 5154: fconst_0
        // 5155: fconst_0
        // 5156: fconst_0
        // 5157: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 515a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 515d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5160: aastore
        // 5161: dup
        // 5162: bipush 1
        // 5163: new net/minecraft/client/animation/Keyframe
        // 5166: dup
        // 5167: ldc 0.125
        // 5169: fconst_0
        // 516a: fconst_0
        // 516b: fconst_0
        // 516c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 516f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5172: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5175: aastore
        // 5176: dup
        // 5177: bipush 2
        // 5178: new net/minecraft/client/animation/Keyframe
        // 517b: dup
        // 517c: ldc 0.1667
        // 517e: fconst_0
        // 517f: ldc -0.15451
        // 5181: ldc 0.47553
        // 5183: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5186: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5189: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 518c: aastore
        // 518d: dup
        // 518e: bipush 3
        // 518f: new net/minecraft/client/animation/Keyframe
        // 5192: dup
        // 5193: ldc 0.25
        // 5195: fconst_0
        // 5196: fconst_0
        // 5197: fconst_0
        // 5198: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 519b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 519e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 51a1: aastore
        // 51a2: dup
        // 51a3: bipush 4
        // 51a4: new net/minecraft/client/animation/Keyframe
        // 51a7: dup
        // 51a8: ldc 0.4167
        // 51aa: fconst_0
        // 51ab: fconst_0
        // 51ac: fconst_0
        // 51ad: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 51b0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 51b3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 51b6: aastore
        // 51b7: dup
        // 51b8: bipush 5
        // 51b9: new net/minecraft/client/animation/Keyframe
        // 51bc: dup
        // 51bd: ldc 1.0417
        // 51bf: fconst_0
        // 51c0: fconst_0
        // 51c1: fconst_0
        // 51c2: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 51c5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 51c8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 51cb: aastore
        // 51cc: dup
        // 51cd: bipush 6
        // 51cf: new net/minecraft/client/animation/Keyframe
        // 51d2: dup
        // 51d3: ldc 1.1667
        // 51d5: fconst_0
        // 51d6: fconst_0
        // 51d7: fconst_0
        // 51d8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 51db: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 51de: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 51e1: aastore
        // 51e2: dup
        // 51e3: bipush 7
        // 51e5: new net/minecraft/client/animation/Keyframe
        // 51e8: dup
        // 51e9: ldc 1.2917
        // 51eb: fconst_0
        // 51ec: fconst_0
        // 51ed: fconst_0
        // 51ee: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 51f1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 51f4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 51f7: aastore
        // 51f8: dup
        // 51f9: bipush 8
        // 51fb: new net/minecraft/client/animation/Keyframe
        // 51fe: dup
        // 51ff: ldc 1.4167
        // 5201: fconst_0
        // 5202: fconst_0
        // 5203: fconst_0
        // 5204: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5207: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 520a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 520d: aastore
        // 520e: dup
        // 520f: bipush 9
        // 5211: new net/minecraft/client/animation/Keyframe
        // 5214: dup
        // 5215: ldc 1.4583
        // 5217: fconst_0
        // 5218: fconst_0
        // 5219: fconst_0
        // 521a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 521d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5220: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5223: aastore
        // 5224: dup
        // 5225: bipush 10
        // 5227: new net/minecraft/client/animation/Keyframe
        // 522a: dup
        // 522b: ldc 1.5
        // 522d: fconst_0
        // 522e: fconst_0
        // 522f: fconst_0
        // 5230: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5233: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5236: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5239: aastore
        // 523a: dup
        // 523b: bipush 11
        // 523d: new net/minecraft/client/animation/Keyframe
        // 5240: dup
        // 5241: ldc 1.5833
        // 5243: fconst_0
        // 5244: fconst_0
        // 5245: fconst_0
        // 5246: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5249: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 524c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 524f: aastore
        // 5250: dup
        // 5251: bipush 12
        // 5253: new net/minecraft/client/animation/Keyframe
        // 5256: dup
        // 5257: ldc 1.625
        // 5259: fconst_0
        // 525a: fconst_0
        // 525b: fconst_0
        // 525c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 525f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5262: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5265: aastore
        // 5266: dup
        // 5267: bipush 13
        // 5269: new net/minecraft/client/animation/Keyframe
        // 526c: dup
        // 526d: ldc 1.7083
        // 526f: fconst_0
        // 5270: fconst_0
        // 5271: fconst_0
        // 5272: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5275: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5278: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 527b: aastore
        // 527c: dup
        // 527d: bipush 14
        // 527f: new net/minecraft/client/animation/Keyframe
        // 5282: dup
        // 5283: ldc 2.5417
        // 5285: fconst_0
        // 5286: fconst_0
        // 5287: fconst_0
        // 5288: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 528b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 528e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5291: aastore
        // 5292: dup
        // 5293: bipush 15
        // 5295: new net/minecraft/client/animation/Keyframe
        // 5298: dup
        // 5299: ldc_w 2.9583
        // 529c: fconst_0
        // 529d: ldc_w -0.01
        // 52a0: ldc_w -0.03
        // 52a3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 52a6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 52a9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 52ac: aastore
        // 52ad: dup
        // 52ae: bipush 16
        // 52b0: new net/minecraft/client/animation/Keyframe
        // 52b3: dup
        // 52b4: ldc 3.0
        // 52b6: fconst_0
        // 52b7: fconst_0
        // 52b8: fconst_0
        // 52b9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 52bc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 52bf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 52c2: aastore
        // 52c3: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 52c6: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 52c9: ldc "right_arm"
        // 52cb: new net/minecraft/client/animation/AnimationChannel
        // 52ce: dup
        // 52cf: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 52d2: bipush 25
        // 52d4: anewarray 60
        // 52d7: dup
        // 52d8: bipush 0
        // 52d9: new net/minecraft/client/animation/Keyframe
        // 52dc: dup
        // 52dd: fconst_0
        // 52de: fconst_0
        // 52df: fconst_0
        // 52e0: fconst_0
        // 52e1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 52e4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 52e7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 52ea: aastore
        // 52eb: dup
        // 52ec: bipush 1
        // 52ed: new net/minecraft/client/animation/Keyframe
        // 52f0: dup
        // 52f1: ldc 0.125
        // 52f3: fconst_0
        // 52f4: fconst_0
        // 52f5: fconst_0
        // 52f6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 52f9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 52fc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 52ff: aastore
        // 5300: dup
        // 5301: bipush 2
        // 5302: new net/minecraft/client/animation/Keyframe
        // 5305: dup
        // 5306: ldc 0.1667
        // 5308: ldc -7.38733
        // 530a: ldc 1.29876
        // 530c: ldc 9.91615
        // 530e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5311: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5314: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5317: aastore
        // 5318: dup
        // 5319: bipush 3
        // 531a: new net/minecraft/client/animation/Keyframe
        // 531d: dup
        // 531e: ldc 0.2917
        // 5320: ldc -7.38733
        // 5322: ldc 1.29876
        // 5324: ldc 9.91615
        // 5326: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5329: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 532c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 532f: aastore
        // 5330: dup
        // 5331: bipush 4
        // 5332: new net/minecraft/client/animation/Keyframe
        // 5335: dup
        // 5336: ldc 0.375
        // 5338: ldc 10.0
        // 533a: fconst_0
        // 533b: ldc 32.5
        // 533d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5340: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5343: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5346: aastore
        // 5347: dup
        // 5348: bipush 5
        // 5349: new net/minecraft/client/animation/Keyframe
        // 534c: dup
        // 534d: ldc 0.4167
        // 534f: ldc -34.55418
        // 5351: ldc 11.73507
        // 5353: ldc 36.8361
        // 5355: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5358: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 535b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 535e: aastore
        // 535f: dup
        // 5360: bipush 6
        // 5362: new net/minecraft/client/animation/Keyframe
        // 5365: dup
        // 5366: ldc 0.4583
        // 5368: ldc_w -82.47403
        // 536b: ldc_w 17.82361
        // 536e: ldc_w 2.17224
        // 5371: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5374: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5377: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 537a: aastore
        // 537b: dup
        // 537c: bipush 7
        // 537e: new net/minecraft/client/animation/Keyframe
        // 5381: dup
        // 5382: ldc 0.5
        // 5384: ldc_w -85.08388
        // 5387: ldc_w 14.26971
        // 538a: ldc_w 1.99595
        // 538d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5390: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5393: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5396: aastore
        // 5397: dup
        // 5398: bipush 8
        // 539a: new net/minecraft/client/animation/Keyframe
        // 539d: dup
        // 539e: ldc 0.5417
        // 53a0: ldc_w -85.16266
        // 53a3: ldc_w 13.19102
        // 53a6: ldc_w 2.43976
        // 53a9: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 53ac: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 53af: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 53b2: aastore
        // 53b3: dup
        // 53b4: bipush 9
        // 53b6: new net/minecraft/client/animation/Keyframe
        // 53b9: dup
        // 53ba: ldc 0.5833
        // 53bc: ldc -92.79
        // 53be: ldc 0.73
        // 53c0: ldc 1.39
        // 53c2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 53c5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 53c8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 53cb: aastore
        // 53cc: dup
        // 53cd: bipush 10
        // 53cf: new net/minecraft/client/animation/Keyframe
        // 53d2: dup
        // 53d3: ldc 0.75
        // 53d5: ldc -92.79
        // 53d7: ldc 0.73
        // 53d9: ldc 1.39
        // 53db: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 53de: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 53e1: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 53e4: aastore
        // 53e5: dup
        // 53e6: bipush 11
        // 53e8: new net/minecraft/client/animation/Keyframe
        // 53eb: dup
        // 53ec: ldc 0.8333
        // 53ee: ldc -95.83405
        // 53f0: ldc 33.18639
        // 53f2: ldc -0.40081
        // 53f4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 53f7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 53fa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 53fd: aastore
        // 53fe: dup
        // 53ff: bipush 12
        // 5401: new net/minecraft/client/animation/Keyframe
        // 5404: dup
        // 5405: ldc_w 1.25
        // 5408: ldc -95.83
        // 540a: ldc 33.19
        // 540c: ldc -0.4
        // 540e: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5411: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5414: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5417: aastore
        // 5418: dup
        // 5419: bipush 13
        // 541b: new net/minecraft/client/animation/Keyframe
        // 541e: dup
        // 541f: ldc 1.2917
        // 5421: ldc_w -98.33
        // 5424: ldc 33.19
        // 5426: ldc -0.4
        // 5428: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 542b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 542e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5431: aastore
        // 5432: dup
        // 5433: bipush 14
        // 5435: new net/minecraft/client/animation/Keyframe
        // 5438: dup
        // 5439: ldc_w 1.5417
        // 543c: ldc_w -56.46674
        // 543f: ldc_w 3.3853
        // 5442: ldc_w 14.45894
        // 5445: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5448: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 544b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 544e: aastore
        // 544f: dup
        // 5450: bipush 15
        // 5452: new net/minecraft/client/animation/Keyframe
        // 5455: dup
        // 5456: ldc 1.6667
        // 5458: ldc_w -56.46674
        // 545b: ldc_w 3.3853
        // 545e: ldc_w 14.45894
        // 5461: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5464: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5467: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 546a: aastore
        // 546b: dup
        // 546c: bipush 16
        // 546e: new net/minecraft/client/animation/Keyframe
        // 5471: dup
        // 5472: ldc 1.8333
        // 5474: ldc_w -56.46674
        // 5477: ldc_w 3.3853
        // 547a: ldc_w 14.45894
        // 547d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5480: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5483: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5486: aastore
        // 5487: dup
        // 5488: bipush 17
        // 548a: new net/minecraft/client/animation/Keyframe
        // 548d: dup
        // 548e: fconst_2
        // 548f: ldc_w -56.46674
        // 5492: ldc_w 3.3853
        // 5495: ldc_w 14.45894
        // 5498: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 549b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 549e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 54a1: aastore
        // 54a2: dup
        // 54a3: bipush 18
        // 54a5: new net/minecraft/client/animation/Keyframe
        // 54a8: dup
        // 54a9: ldc 2.0417
        // 54ab: ldc_w -56.46674
        // 54ae: ldc_w 3.3853
        // 54b1: ldc_w 14.45894
        // 54b4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 54b7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 54ba: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 54bd: aastore
        // 54be: dup
        // 54bf: bipush 19
        // 54c1: new net/minecraft/client/animation/Keyframe
        // 54c4: dup
        // 54c5: ldc 2.1667
        // 54c7: fconst_0
        // 54c8: fconst_0
        // 54c9: fconst_0
        // 54ca: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 54cd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 54d0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 54d3: aastore
        // 54d4: dup
        // 54d5: bipush 20
        // 54d7: new net/minecraft/client/animation/Keyframe
        // 54da: dup
        // 54db: ldc_w 2.5
        // 54de: fconst_0
        // 54df: fconst_0
        // 54e0: fconst_0
        // 54e1: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 54e4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 54e7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 54ea: aastore
        // 54eb: dup
        // 54ec: bipush 21
        // 54ee: new net/minecraft/client/animation/Keyframe
        // 54f1: dup
        // 54f2: ldc 2.5417
        // 54f4: ldc_w 3.9
        // 54f7: ldc_w -4.38
        // 54fa: ldc_w 3.36
        // 54fd: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5500: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5503: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5506: aastore
        // 5507: dup
        // 5508: bipush 22
        // 550a: new net/minecraft/client/animation/Keyframe
        // 550d: dup
        // 550e: ldc_w 2.9167
        // 5511: ldc_w 3.9
        // 5514: ldc_w -4.38
        // 5517: ldc_w 3.36
        // 551a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 551d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5520: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5523: aastore
        // 5524: dup
        // 5525: bipush 23
        // 5527: new net/minecraft/client/animation/Keyframe
        // 552a: dup
        // 552b: ldc_w 2.9583
        // 552e: ldc_w 3.90089
        // 5531: ldc_w -4.3843
        // 5534: ldc_w 3.35549
        // 5537: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 553a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 553d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5540: aastore
        // 5541: dup
        // 5542: bipush 24
        // 5544: new net/minecraft/client/animation/Keyframe
        // 5547: dup
        // 5548: ldc 3.0
        // 554a: fconst_0
        // 554b: fconst_0
        // 554c: fconst_0
        // 554d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5550: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5553: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5556: aastore
        // 5557: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 555a: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 555d: ldc "right_arm"
        // 555f: new net/minecraft/client/animation/AnimationChannel
        // 5562: dup
        // 5563: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 5566: bipush 20
        // 5568: anewarray 60
        // 556b: dup
        // 556c: bipush 0
        // 556d: new net/minecraft/client/animation/Keyframe
        // 5570: dup
        // 5571: fconst_0
        // 5572: fconst_0
        // 5573: fconst_0
        // 5574: fconst_0
        // 5575: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5578: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 557b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 557e: aastore
        // 557f: dup
        // 5580: bipush 1
        // 5581: new net/minecraft/client/animation/Keyframe
        // 5584: dup
        // 5585: ldc 0.125
        // 5587: fconst_0
        // 5588: fconst_0
        // 5589: fconst_0
        // 558a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 558d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5590: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5593: aastore
        // 5594: dup
        // 5595: bipush 2
        // 5596: new net/minecraft/client/animation/Keyframe
        // 5599: dup
        // 559a: ldc 0.2917
        // 559c: fconst_0
        // 559d: fconst_0
        // 559e: fconst_0
        // 559f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 55a2: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 55a5: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 55a8: aastore
        // 55a9: dup
        // 55aa: bipush 3
        // 55ab: new net/minecraft/client/animation/Keyframe
        // 55ae: dup
        // 55af: ldc 0.375
        // 55b1: fconst_0
        // 55b2: fconst_0
        // 55b3: fconst_0
        // 55b4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 55b7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 55ba: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 55bd: aastore
        // 55be: dup
        // 55bf: bipush 4
        // 55c0: new net/minecraft/client/animation/Keyframe
        // 55c3: dup
        // 55c4: ldc 0.5833
        // 55c6: fconst_0
        // 55c7: fconst_0
        // 55c8: fconst_0
        // 55c9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 55cc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 55cf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 55d2: aastore
        // 55d3: dup
        // 55d4: bipush 5
        // 55d5: new net/minecraft/client/animation/Keyframe
        // 55d8: dup
        // 55d9: ldc 0.75
        // 55db: fconst_0
        // 55dc: fconst_0
        // 55dd: fconst_0
        // 55de: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 55e1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 55e4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 55e7: aastore
        // 55e8: dup
        // 55e9: bipush 6
        // 55eb: new net/minecraft/client/animation/Keyframe
        // 55ee: dup
        // 55ef: ldc 0.8333
        // 55f1: ldc_w 0.25358
        // 55f4: ldc_w -0.20153
        // 55f7: ldc_w 2.21248
        // 55fa: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 55fd: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5600: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5603: aastore
        // 5604: dup
        // 5605: bipush 7
        // 5607: new net/minecraft/client/animation/Keyframe
        // 560a: dup
        // 560b: ldc_w 1.25
        // 560e: ldc 0.25
        // 5610: ldc_w -0.2
        // 5613: ldc_w 2.21
        // 5616: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5619: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 561c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 561f: aastore
        // 5620: dup
        // 5621: bipush 8
        // 5623: new net/minecraft/client/animation/Keyframe
        // 5626: dup
        // 5627: ldc 1.2917
        // 5629: ldc 0.25
        // 562b: ldc_w -0.2
        // 562e: ldc_w 2.21
        // 5631: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5634: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5637: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 563a: aastore
        // 563b: dup
        // 563c: bipush 9
        // 563e: new net/minecraft/client/animation/Keyframe
        // 5641: dup
        // 5642: ldc_w 1.5417
        // 5645: ldc_w -0.26323
        // 5648: ldc_w -1.46323
        // 564b: ldc_w 0.66566
        // 564e: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5651: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5654: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5657: aastore
        // 5658: dup
        // 5659: bipush 10
        // 565b: new net/minecraft/client/animation/Keyframe
        // 565e: dup
        // 565f: ldc 1.6667
        // 5661: ldc_w -0.26323
        // 5664: ldc_w -1.46323
        // 5667: ldc_w 0.66566
        // 566a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 566d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5670: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5673: aastore
        // 5674: dup
        // 5675: bipush 11
        // 5677: new net/minecraft/client/animation/Keyframe
        // 567a: dup
        // 567b: ldc 1.8333
        // 567d: ldc_w -0.26323
        // 5680: ldc_w -1.46323
        // 5683: ldc_w 0.66566
        // 5686: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5689: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 568c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 568f: aastore
        // 5690: dup
        // 5691: bipush 12
        // 5693: new net/minecraft/client/animation/Keyframe
        // 5696: dup
        // 5697: fconst_2
        // 5698: ldc_w -0.26323
        // 569b: ldc_w -1.46323
        // 569e: ldc_w 0.66566
        // 56a1: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 56a4: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 56a7: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 56aa: aastore
        // 56ab: dup
        // 56ac: bipush 13
        // 56ae: new net/minecraft/client/animation/Keyframe
        // 56b1: dup
        // 56b2: ldc 2.0417
        // 56b4: ldc_w -0.26323
        // 56b7: ldc_w -1.46323
        // 56ba: ldc_w 0.66566
        // 56bd: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 56c0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 56c3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 56c6: aastore
        // 56c7: dup
        // 56c8: bipush 14
        // 56ca: new net/minecraft/client/animation/Keyframe
        // 56cd: dup
        // 56ce: ldc 2.1667
        // 56d0: fconst_0
        // 56d1: fconst_0
        // 56d2: fconst_0
        // 56d3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 56d6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 56d9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 56dc: aastore
        // 56dd: dup
        // 56de: bipush 15
        // 56e0: new net/minecraft/client/animation/Keyframe
        // 56e3: dup
        // 56e4: ldc_w 2.5
        // 56e7: fconst_0
        // 56e8: fconst_0
        // 56e9: fconst_0
        // 56ea: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 56ed: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 56f0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 56f3: aastore
        // 56f4: dup
        // 56f5: bipush 16
        // 56f7: new net/minecraft/client/animation/Keyframe
        // 56fa: dup
        // 56fb: ldc 2.5417
        // 56fd: ldc_w -0.46
        // 5700: ldc_w -0.88
        // 5703: ldc_w -0.3
        // 5706: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5709: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 570c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 570f: aastore
        // 5710: dup
        // 5711: bipush 17
        // 5713: new net/minecraft/client/animation/Keyframe
        // 5716: dup
        // 5717: ldc_w 2.9167
        // 571a: ldc_w -0.46
        // 571d: ldc_w -0.88
        // 5720: ldc_w -0.3
        // 5723: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5726: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5729: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 572c: aastore
        // 572d: dup
        // 572e: bipush 18
        // 5730: new net/minecraft/client/animation/Keyframe
        // 5733: dup
        // 5734: ldc_w 2.9583
        // 5737: ldc_w -0.46
        // 573a: ldc_w 0.1159
        // 573d: ldc_w -0.30086
        // 5740: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5743: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5746: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5749: aastore
        // 574a: dup
        // 574b: bipush 19
        // 574d: new net/minecraft/client/animation/Keyframe
        // 5750: dup
        // 5751: ldc 3.0
        // 5753: fconst_0
        // 5754: fconst_0
        // 5755: fconst_0
        // 5756: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5759: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 575c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 575f: aastore
        // 5760: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 5763: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 5766: ldc "left_arm"
        // 5768: new net/minecraft/client/animation/AnimationChannel
        // 576b: dup
        // 576c: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 576f: bipush 28
        // 5771: anewarray 60
        // 5774: dup
        // 5775: bipush 0
        // 5776: new net/minecraft/client/animation/Keyframe
        // 5779: dup
        // 577a: fconst_0
        // 577b: ldc -2.5
        // 577d: fconst_0
        // 577e: fconst_0
        // 577f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5782: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5785: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5788: aastore
        // 5789: dup
        // 578a: bipush 1
        // 578b: new net/minecraft/client/animation/Keyframe
        // 578e: dup
        // 578f: ldc 0.125
        // 5791: fconst_0
        // 5792: fconst_0
        // 5793: fconst_0
        // 5794: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5797: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 579a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 579d: aastore
        // 579e: dup
        // 579f: bipush 2
        // 57a0: new net/minecraft/client/animation/Keyframe
        // 57a3: dup
        // 57a4: ldc 0.2083
        // 57a6: ldc_w 25.0
        // 57a9: fconst_0
        // 57aa: ldc_w -37.5
        // 57ad: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 57b0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 57b3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 57b6: aastore
        // 57b7: dup
        // 57b8: bipush 3
        // 57b9: new net/minecraft/client/animation/Keyframe
        // 57bc: dup
        // 57bd: ldc 0.25
        // 57bf: ldc_w -21.59341
        // 57c2: ldc_w -12.60837
        // 57c5: ldc_w -45.69252
        // 57c8: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 57cb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 57ce: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 57d1: aastore
        // 57d2: dup
        // 57d3: bipush 4
        // 57d4: new net/minecraft/client/animation/Keyframe
        // 57d7: dup
        // 57d8: ldc 0.2917
        // 57da: ldc_w -120.7755
        // 57dd: ldc_w -5.21988
        // 57e0: ldc_w -2.02064
        // 57e3: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 57e6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 57e9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 57ec: aastore
        // 57ed: dup
        // 57ee: bipush 5
        // 57ef: new net/minecraft/client/animation/Keyframe
        // 57f2: dup
        // 57f3: ldc 0.375
        // 57f5: ldc_w -98.27419
        // 57f8: ldc_w -1.79323
        // 57fb: ldc_w -1.15048
        // 57fe: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5801: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5804: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5807: aastore
        // 5808: dup
        // 5809: bipush 6
        // 580b: new net/minecraft/client/animation/Keyframe
        // 580e: dup
        // 580f: ldc 0.4167
        // 5811: ldc_w -93.27
        // 5814: ldc_w -1.79
        // 5817: ldc_w -1.15
        // 581a: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 581d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5820: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5823: aastore
        // 5824: dup
        // 5825: bipush 7
        // 5827: new net/minecraft/client/animation/Keyframe
        // 582a: dup
        // 582b: ldc 0.5417
        // 582d: ldc_w -93.27419
        // 5830: ldc_w -1.79323
        // 5833: ldc_w -1.15048
        // 5836: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5839: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 583c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 583f: aastore
        // 5840: dup
        // 5841: bipush 8
        // 5843: new net/minecraft/client/animation/Keyframe
        // 5846: dup
        // 5847: ldc 0.5833
        // 5849: ldc_w -93.55693
        // 584c: ldc_w -22.3224
        // 584f: ldc_w 3.64383
        // 5852: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5855: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5858: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 585b: aastore
        // 585c: dup
        // 585d: bipush 9
        // 585f: new net/minecraft/client/animation/Keyframe
        // 5862: dup
        // 5863: ldc_w 0.7083
        // 5866: ldc_w -93.55693
        // 5869: ldc_w -22.3224
        // 586c: ldc_w 3.64383
        // 586f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5872: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5875: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5878: aastore
        // 5879: dup
        // 587a: bipush 10
        // 587c: new net/minecraft/client/animation/Keyframe
        // 587f: dup
        // 5880: ldc 1.1667
        // 5882: ldc_w -93.55693
        // 5885: ldc_w -22.3224
        // 5888: ldc_w 3.64383
        // 588b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 588e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5891: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5894: aastore
        // 5895: dup
        // 5896: bipush 11
        // 5898: new net/minecraft/client/animation/Keyframe
        // 589b: dup
        // 589c: ldc 1.2083
        // 589e: ldc_w -95.75
        // 58a1: ldc_w -2.42
        // 58a4: ldc_w 5.97
        // 58a7: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 58aa: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 58ad: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 58b0: aastore
        // 58b1: dup
        // 58b2: bipush 12
        // 58b4: new net/minecraft/client/animation/Keyframe
        // 58b7: dup
        // 58b8: ldc_w 1.25
        // 58bb: ldc_w -98.4029
        // 58be: ldc_w -17.39503
        // 58c1: ldc_w 6.85104
        // 58c4: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 58c7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 58ca: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 58cd: aastore
        // 58ce: dup
        // 58cf: bipush 13
        // 58d1: new net/minecraft/client/animation/Keyframe
        // 58d4: dup
        // 58d5: ldc 1.2917
        // 58d7: ldc_w -101.24523
        // 58da: ldc_w -29.87096
        // 58dd: ldc_w 7.69993
        // 58e0: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 58e3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 58e6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 58e9: aastore
        // 58ea: dup
        // 58eb: bipush 14
        // 58ed: new net/minecraft/client/animation/Keyframe
        // 58f0: dup
        // 58f1: ldc 1.5833
        // 58f3: ldc_w -101.25
        // 58f6: ldc_w -29.87
        // 58f9: ldc_w 7.7
        // 58fc: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 58ff: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5902: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5905: aastore
        // 5906: dup
        // 5907: bipush 15
        // 5909: new net/minecraft/client/animation/Keyframe
        // 590c: dup
        // 590d: ldc 1.6667
        // 590f: ldc_w -88.17772
        // 5912: ldc_w -42.09094
        // 5915: ldc_w 10.96195
        // 5918: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 591b: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 591e: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5921: aastore
        // 5922: dup
        // 5923: bipush 16
        // 5925: new net/minecraft/client/animation/Keyframe
        // 5928: dup
        // 5929: ldc 1.8333
        // 592b: ldc_w -88.17772
        // 592e: ldc_w -42.09094
        // 5931: ldc_w 10.96195
        // 5934: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5937: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 593a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 593d: aastore
        // 593e: dup
        // 593f: bipush 17
        // 5941: new net/minecraft/client/animation/Keyframe
        // 5944: dup
        // 5945: ldc 2.0833
        // 5947: ldc_w -88.17772
        // 594a: ldc_w -42.09094
        // 594d: ldc_w 10.96195
        // 5950: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5953: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5956: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5959: aastore
        // 595a: dup
        // 595b: bipush 18
        // 595d: new net/minecraft/client/animation/Keyframe
        // 5960: dup
        // 5961: ldc 2.1667
        // 5963: ldc_w -88.17772
        // 5966: ldc_w -42.09094
        // 5969: ldc_w 10.96195
        // 596c: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 596f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5972: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5975: aastore
        // 5976: dup
        // 5977: bipush 19
        // 5979: new net/minecraft/client/animation/Keyframe
        // 597c: dup
        // 597d: ldc_w 2.2083
        // 5980: ldc_w -88.58526
        // 5983: ldc_w -17.10045
        // 5986: ldc_w 11.7676
        // 5989: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 598c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 598f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5992: aastore
        // 5993: dup
        // 5994: bipush 20
        // 5996: new net/minecraft/client/animation/Keyframe
        // 5999: dup
        // 599a: ldc_w 2.3333
        // 599d: ldc_w -88.59
        // 59a0: ldc_w -17.1
        // 59a3: ldc_w 11.77
        // 59a6: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 59a9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 59ac: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 59af: aastore
        // 59b0: dup
        // 59b1: bipush 21
        // 59b3: new net/minecraft/client/animation/Keyframe
        // 59b6: dup
        // 59b7: ldc 2.4167
        // 59b9: ldc_w -46.59531
        // 59bc: ldc_w -16.13694
        // 59bf: ldc_w -3.85578
        // 59c2: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 59c5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 59c8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 59cb: aastore
        // 59cc: dup
        // 59cd: bipush 22
        // 59cf: new net/minecraft/client/animation/Keyframe
        // 59d2: dup
        // 59d3: ldc 2.4583
        // 59d5: ldc_w -24.5317
        // 59d8: ldc_w -19.0214
        // 59db: ldc_w -13.70805
        // 59de: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 59e1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 59e4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 59e7: aastore
        // 59e8: dup
        // 59e9: bipush 23
        // 59eb: new net/minecraft/client/animation/Keyframe
        // 59ee: dup
        // 59ef: ldc_w 2.5
        // 59f2: ldc_w -24.5317
        // 59f5: ldc_w -19.0214
        // 59f8: ldc_w -13.70805
        // 59fb: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 59fe: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5a01: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5a04: aastore
        // 5a05: dup
        // 5a06: bipush 24
        // 5a08: new net/minecraft/client/animation/Keyframe
        // 5a0b: dup
        // 5a0c: ldc 2.5417
        // 5a0e: ldc_w 2.41
        // 5a11: ldc_w -0.65
        // 5a14: ldc_w -5.01
        // 5a17: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5a1a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5a1d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5a20: aastore
        // 5a21: dup
        // 5a22: bipush 25
        // 5a24: new net/minecraft/client/animation/Keyframe
        // 5a27: dup
        // 5a28: ldc_w 2.9167
        // 5a2b: ldc_w 2.41
        // 5a2e: ldc_w -0.65
        // 5a31: ldc_w -5.01
        // 5a34: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5a37: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5a3a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5a3d: aastore
        // 5a3e: dup
        // 5a3f: bipush 26
        // 5a41: new net/minecraft/client/animation/Keyframe
        // 5a44: dup
        // 5a45: ldc_w 2.9583
        // 5a48: ldc_w 2.41492
        // 5a4b: ldc_w -0.64686
        // 5a4e: ldc_w -5.01363
        // 5a51: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5a54: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5a57: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5a5a: aastore
        // 5a5b: dup
        // 5a5c: bipush 27
        // 5a5e: new net/minecraft/client/animation/Keyframe
        // 5a61: dup
        // 5a62: ldc 3.0
        // 5a64: fconst_0
        // 5a65: fconst_0
        // 5a66: fconst_0
        // 5a67: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5a6a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5a6d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5a70: aastore
        // 5a71: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 5a74: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 5a77: ldc "left_arm"
        // 5a79: new net/minecraft/client/animation/AnimationChannel
        // 5a7c: dup
        // 5a7d: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 5a80: bipush 14
        // 5a82: anewarray 60
        // 5a85: dup
        // 5a86: bipush 0
        // 5a87: new net/minecraft/client/animation/Keyframe
        // 5a8a: dup
        // 5a8b: fconst_0
        // 5a8c: fconst_0
        // 5a8d: fconst_0
        // 5a8e: fconst_0
        // 5a8f: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5a92: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5a95: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5a98: aastore
        // 5a99: dup
        // 5a9a: bipush 1
        // 5a9b: new net/minecraft/client/animation/Keyframe
        // 5a9e: dup
        // 5a9f: ldc 0.125
        // 5aa1: fconst_0
        // 5aa2: fconst_0
        // 5aa3: fconst_0
        // 5aa4: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5aa7: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5aaa: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5aad: aastore
        // 5aae: dup
        // 5aaf: bipush 2
        // 5ab0: new net/minecraft/client/animation/Keyframe
        // 5ab3: dup
        // 5ab4: ldc 0.2083
        // 5ab6: fconst_0
        // 5ab7: fconst_0
        // 5ab8: fconst_0
        // 5ab9: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5abc: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5abf: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5ac2: aastore
        // 5ac3: dup
        // 5ac4: bipush 3
        // 5ac5: new net/minecraft/client/animation/Keyframe
        // 5ac8: dup
        // 5ac9: ldc 0.4167
        // 5acb: fconst_0
        // 5acc: fconst_0
        // 5acd: fconst_0
        // 5ace: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5ad1: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5ad4: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5ad7: aastore
        // 5ad8: dup
        // 5ad9: bipush 4
        // 5ada: new net/minecraft/client/animation/Keyframe
        // 5add: dup
        // 5ade: ldc 1.2083
        // 5ae0: fconst_0
        // 5ae1: fconst_0
        // 5ae2: fconst_0
        // 5ae3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5ae6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5ae9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5aec: aastore
        // 5aed: dup
        // 5aee: bipush 5
        // 5aef: new net/minecraft/client/animation/Keyframe
        // 5af2: dup
        // 5af3: ldc 1.5833
        // 5af5: fconst_0
        // 5af6: fconst_0
        // 5af7: fconst_0
        // 5af8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5afb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5afe: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5b01: aastore
        // 5b02: dup
        // 5b03: bipush 6
        // 5b05: new net/minecraft/client/animation/Keyframe
        // 5b08: dup
        // 5b09: ldc 1.6667
        // 5b0b: ldc_w -0.00677
        // 5b0e: ldc_w -0.76064
        // 5b11: ldc_w 3.19059
        // 5b14: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5b17: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5b1a: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5b1d: aastore
        // 5b1e: dup
        // 5b1f: bipush 7
        // 5b21: new net/minecraft/client/animation/Keyframe
        // 5b24: dup
        // 5b25: ldc_w 2.3333
        // 5b28: ldc_w 0.0512
        // 5b2b: ldc_w -0.76176
        // 5b2e: ldc_w 3.12882
        // 5b31: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5b34: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5b37: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5b3a: aastore
        // 5b3b: dup
        // 5b3c: bipush 8
        // 5b3e: new net/minecraft/client/animation/Keyframe
        // 5b41: dup
        // 5b42: ldc 2.4583
        // 5b44: ldc_w 0.03
        // 5b47: ldc_w -0.51
        // 5b4a: ldc_w 2.09
        // 5b4d: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5b50: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5b53: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5b56: aastore
        // 5b57: dup
        // 5b58: bipush 9
        // 5b5a: new net/minecraft/client/animation/Keyframe
        // 5b5d: dup
        // 5b5e: ldc_w 2.5
        // 5b61: ldc_w 0.03
        // 5b64: ldc_w -0.51
        // 5b67: ldc_w 2.09
        // 5b6a: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5b6d: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5b70: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5b73: aastore
        // 5b74: dup
        // 5b75: bipush 10
        // 5b77: new net/minecraft/client/animation/Keyframe
        // 5b7a: dup
        // 5b7b: ldc 2.5417
        // 5b7d: ldc_w 0.03
        // 5b80: ldc_w -1.28
        // 5b83: ldc_w -0.07
        // 5b86: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5b89: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5b8c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5b8f: aastore
        // 5b90: dup
        // 5b91: bipush 11
        // 5b93: new net/minecraft/client/animation/Keyframe
        // 5b96: dup
        // 5b97: ldc_w 2.9167
        // 5b9a: ldc_w 0.03
        // 5b9d: ldc_w -1.28
        // 5ba0: ldc_w -0.07
        // 5ba3: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5ba6: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5ba9: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5bac: aastore
        // 5bad: dup
        // 5bae: bipush 12
        // 5bb0: new net/minecraft/client/animation/Keyframe
        // 5bb3: dup
        // 5bb4: ldc_w 2.9583
        // 5bb7: ldc_w 0.03
        // 5bba: ldc_w -0.28229
        // 5bbd: ldc_w -0.07133
        // 5bc0: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5bc3: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5bc6: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5bc9: aastore
        // 5bca: dup
        // 5bcb: bipush 13
        // 5bcd: new net/minecraft/client/animation/Keyframe
        // 5bd0: dup
        // 5bd1: ldc 3.0
        // 5bd3: fconst_0
        // 5bd4: fconst_0
        // 5bd5: fconst_0
        // 5bd6: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5bd9: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5bdc: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5bdf: aastore
        // 5be0: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 5be3: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 5be6: ldc "right_leg"
        // 5be8: new net/minecraft/client/animation/AnimationChannel
        // 5beb: dup
        // 5bec: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 5bef: bipush 6
        // 5bf1: anewarray 60
        // 5bf4: dup
        // 5bf5: bipush 0
        // 5bf6: new net/minecraft/client/animation/Keyframe
        // 5bf9: dup
        // 5bfa: fconst_0
        // 5bfb: fconst_0
        // 5bfc: fconst_0
        // 5bfd: fconst_0
        // 5bfe: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5c01: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5c04: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5c07: aastore
        // 5c08: dup
        // 5c09: bipush 1
        // 5c0a: new net/minecraft/client/animation/Keyframe
        // 5c0d: dup
        // 5c0e: ldc 0.125
        // 5c10: fconst_0
        // 5c11: fconst_0
        // 5c12: fconst_0
        // 5c13: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5c16: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5c19: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5c1c: aastore
        // 5c1d: dup
        // 5c1e: bipush 2
        // 5c1f: new net/minecraft/client/animation/Keyframe
        // 5c22: dup
        // 5c23: ldc 0.2083
        // 5c25: ldc 7.5
        // 5c27: fconst_0
        // 5c28: fconst_0
        // 5c29: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5c2c: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5c2f: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5c32: aastore
        // 5c33: dup
        // 5c34: bipush 3
        // 5c35: new net/minecraft/client/animation/Keyframe
        // 5c38: dup
        // 5c39: ldc 2.2917
        // 5c3b: ldc 7.5
        // 5c3d: fconst_0
        // 5c3e: fconst_0
        // 5c3f: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5c42: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5c45: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5c48: aastore
        // 5c49: dup
        // 5c4a: bipush 4
        // 5c4b: new net/minecraft/client/animation/Keyframe
        // 5c4e: dup
        // 5c4f: ldc_w 2.3333
        // 5c52: fconst_0
        // 5c53: fconst_0
        // 5c54: fconst_0
        // 5c55: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5c58: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5c5b: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5c5e: aastore
        // 5c5f: dup
        // 5c60: bipush 5
        // 5c61: new net/minecraft/client/animation/Keyframe
        // 5c64: dup
        // 5c65: ldc_w 2.9583
        // 5c68: fconst_0
        // 5c69: fconst_0
        // 5c6a: fconst_0
        // 5c6b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5c6e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5c71: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5c74: aastore
        // 5c75: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 5c78: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 5c7b: ldc "right_leg"
        // 5c7d: new net/minecraft/client/animation/AnimationChannel
        // 5c80: dup
        // 5c81: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 5c84: bipush 6
        // 5c86: anewarray 60
        // 5c89: dup
        // 5c8a: bipush 0
        // 5c8b: new net/minecraft/client/animation/Keyframe
        // 5c8e: dup
        // 5c8f: fconst_0
        // 5c90: fconst_0
        // 5c91: fconst_0
        // 5c92: fconst_0
        // 5c93: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5c96: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5c99: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5c9c: aastore
        // 5c9d: dup
        // 5c9e: bipush 1
        // 5c9f: new net/minecraft/client/animation/Keyframe
        // 5ca2: dup
        // 5ca3: ldc 0.125
        // 5ca5: fconst_0
        // 5ca6: fconst_0
        // 5ca7: fconst_0
        // 5ca8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5cab: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5cae: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5cb1: aastore
        // 5cb2: dup
        // 5cb3: bipush 2
        // 5cb4: new net/minecraft/client/animation/Keyframe
        // 5cb7: dup
        // 5cb8: ldc 0.2083
        // 5cba: fconst_0
        // 5cbb: fconst_0
        // 5cbc: fconst_0
        // 5cbd: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5cc0: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5cc3: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5cc6: aastore
        // 5cc7: dup
        // 5cc8: bipush 3
        // 5cc9: new net/minecraft/client/animation/Keyframe
        // 5ccc: dup
        // 5ccd: ldc 2.2917
        // 5ccf: fconst_0
        // 5cd0: fconst_0
        // 5cd1: fconst_0
        // 5cd2: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5cd5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5cd8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5cdb: aastore
        // 5cdc: dup
        // 5cdd: bipush 4
        // 5cde: new net/minecraft/client/animation/Keyframe
        // 5ce1: dup
        // 5ce2: ldc_w 2.3333
        // 5ce5: fconst_0
        // 5ce6: fconst_0
        // 5ce7: fconst_0
        // 5ce8: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5ceb: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5cee: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5cf1: aastore
        // 5cf2: dup
        // 5cf3: bipush 5
        // 5cf4: new net/minecraft/client/animation/Keyframe
        // 5cf7: dup
        // 5cf8: ldc_w 2.9583
        // 5cfb: fconst_0
        // 5cfc: fconst_0
        // 5cfd: fconst_0
        // 5cfe: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5d01: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5d04: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5d07: aastore
        // 5d08: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 5d0b: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 5d0e: ldc "left_leg"
        // 5d10: new net/minecraft/client/animation/AnimationChannel
        // 5d13: dup
        // 5d14: getstatic net/minecraft/client/animation/AnimationChannel$Targets.ROTATION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 5d17: bipush 7
        // 5d19: anewarray 60
        // 5d1c: dup
        // 5d1d: bipush 0
        // 5d1e: new net/minecraft/client/animation/Keyframe
        // 5d21: dup
        // 5d22: fconst_0
        // 5d23: fconst_0
        // 5d24: fconst_0
        // 5d25: fconst_0
        // 5d26: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5d29: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5d2c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5d2f: aastore
        // 5d30: dup
        // 5d31: bipush 1
        // 5d32: new net/minecraft/client/animation/Keyframe
        // 5d35: dup
        // 5d36: ldc 0.125
        // 5d38: fconst_0
        // 5d39: fconst_0
        // 5d3a: fconst_0
        // 5d3b: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5d3e: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5d41: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5d44: aastore
        // 5d45: dup
        // 5d46: bipush 2
        // 5d47: new net/minecraft/client/animation/Keyframe
        // 5d4a: dup
        // 5d4b: ldc 0.2083
        // 5d4d: ldc -10.0
        // 5d4f: fconst_0
        // 5d50: fconst_0
        // 5d51: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5d54: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5d57: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5d5a: aastore
        // 5d5b: dup
        // 5d5c: bipush 3
        // 5d5d: new net/minecraft/client/animation/Keyframe
        // 5d60: dup
        // 5d61: ldc 2.0417
        // 5d63: ldc -10.0
        // 5d65: fconst_0
        // 5d66: fconst_0
        // 5d67: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5d6a: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5d6d: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5d70: aastore
        // 5d71: dup
        // 5d72: bipush 4
        // 5d73: new net/minecraft/client/animation/Keyframe
        // 5d76: dup
        // 5d77: ldc 2.2917
        // 5d79: ldc -10.0
        // 5d7b: fconst_0
        // 5d7c: fconst_0
        // 5d7d: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5d80: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5d83: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5d86: aastore
        // 5d87: dup
        // 5d88: bipush 5
        // 5d89: new net/minecraft/client/animation/Keyframe
        // 5d8c: dup
        // 5d8d: ldc_w 2.3333
        // 5d90: fconst_0
        // 5d91: fconst_0
        // 5d92: fconst_0
        // 5d93: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5d96: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5d99: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5d9c: aastore
        // 5d9d: dup
        // 5d9e: bipush 6
        // 5da0: new net/minecraft/client/animation/Keyframe
        // 5da3: dup
        // 5da4: ldc_w 2.9583
        // 5da7: fconst_0
        // 5da8: fconst_0
        // 5da9: fconst_0
        // 5daa: invokestatic net/minecraft/client/animation/KeyframeAnimations.degreeVec (FFF)Lorg/joml/Vector3f;
        // 5dad: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5db0: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5db3: aastore
        // 5db4: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 5db7: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 5dba: ldc "left_leg"
        // 5dbc: new net/minecraft/client/animation/AnimationChannel
        // 5dbf: dup
        // 5dc0: getstatic net/minecraft/client/animation/AnimationChannel$Targets.POSITION Lnet/minecraft/client/animation/AnimationChannel$Target;
        // 5dc3: bipush 7
        // 5dc5: anewarray 60
        // 5dc8: dup
        // 5dc9: bipush 0
        // 5dca: new net/minecraft/client/animation/Keyframe
        // 5dcd: dup
        // 5dce: fconst_0
        // 5dcf: fconst_0
        // 5dd0: fconst_0
        // 5dd1: fconst_0
        // 5dd2: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5dd5: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5dd8: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5ddb: aastore
        // 5ddc: dup
        // 5ddd: bipush 1
        // 5dde: new net/minecraft/client/animation/Keyframe
        // 5de1: dup
        // 5de2: ldc 0.125
        // 5de4: fconst_0
        // 5de5: fconst_0
        // 5de6: fconst_0
        // 5de7: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5dea: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5ded: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5df0: aastore
        // 5df1: dup
        // 5df2: bipush 2
        // 5df3: new net/minecraft/client/animation/Keyframe
        // 5df6: dup
        // 5df7: ldc 0.2083
        // 5df9: fconst_0
        // 5dfa: fconst_0
        // 5dfb: fconst_0
        // 5dfc: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5dff: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5e02: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5e05: aastore
        // 5e06: dup
        // 5e07: bipush 3
        // 5e08: new net/minecraft/client/animation/Keyframe
        // 5e0b: dup
        // 5e0c: ldc 2.0417
        // 5e0e: fconst_0
        // 5e0f: fconst_0
        // 5e10: fconst_0
        // 5e11: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5e14: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5e17: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5e1a: aastore
        // 5e1b: dup
        // 5e1c: bipush 4
        // 5e1d: new net/minecraft/client/animation/Keyframe
        // 5e20: dup
        // 5e21: ldc 2.2917
        // 5e23: fconst_0
        // 5e24: fconst_0
        // 5e25: fconst_0
        // 5e26: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5e29: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5e2c: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5e2f: aastore
        // 5e30: dup
        // 5e31: bipush 5
        // 5e32: new net/minecraft/client/animation/Keyframe
        // 5e35: dup
        // 5e36: ldc_w 2.3333
        // 5e39: fconst_0
        // 5e3a: fconst_0
        // 5e3b: fconst_0
        // 5e3c: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5e3f: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5e42: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5e45: aastore
        // 5e46: dup
        // 5e47: bipush 6
        // 5e49: new net/minecraft/client/animation/Keyframe
        // 5e4c: dup
        // 5e4d: ldc_w 2.9583
        // 5e50: fconst_0
        // 5e51: fconst_0
        // 5e52: fconst_0
        // 5e53: invokestatic net/minecraft/client/animation/KeyframeAnimations.posVec (FFF)Lorg/joml/Vector3f;
        // 5e56: getstatic net/minecraft/client/animation/AnimationChannel$Interpolations.LINEAR Lnet/minecraft/client/animation/AnimationChannel$Interpolation;
        // 5e59: invokespecial net/minecraft/client/animation/Keyframe.<init> (FLorg/joml/Vector3fc;Lnet/minecraft/client/animation/AnimationChannel$Interpolation;)V
        // 5e5c: aastore
        // 5e5d: invokespecial net/minecraft/client/animation/AnimationChannel.<init> (Lnet/minecraft/client/animation/AnimationChannel$Target;[Lnet/minecraft/client/animation/Keyframe;)V
        // 5e60: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.addAnimation (Ljava/lang/String;Lnet/minecraft/client/animation/AnimationChannel;)Lnet/minecraft/client/animation/AnimationDefinition$Builder;
        // 5e63: invokevirtual net/minecraft/client/animation/AnimationDefinition$Builder.build ()Lnet/minecraft/client/animation/AnimationDefinition;
        // 5e66: putstatic net/minecraft/client/animation/definitions/CopperGolemAnimation.COPPER_GOLEM_CHEST_INTERACTION_NOITEM_NOGET Lnet/minecraft/client/animation/AnimationDefinition;
        // 5e69: return
    }
}

