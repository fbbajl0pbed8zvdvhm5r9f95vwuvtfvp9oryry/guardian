package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.math.Vector3f;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ItemModelGenerator {
    public static final List<String> LAYERS = Lists.newArrayList("layer0", "layer1", "layer2", "layer3", "layer4");

    @Nullable
    public BlockModel generate(TextureAtlas textureAtlas, BlockModel blockModel) {
        Map<String, String> map = Maps.newHashMap();
        List<BlockElement> list = Lists.newArrayList();

        for (int i = 0; i < LAYERS.size(); i++) {
            String string = LAYERS.get(i);
            if (!blockModel.hasTexture(string)) {
                break;
            }

            String string2 = blockModel.getTexture(string);
            map.put(string, string2);
            TextureAtlasSprite textureAtlasSprite = textureAtlas.getSprite(new Identifier(string2).toString());
            list.addAll(this.processFrames(i, string, textureAtlasSprite));
        }

        if (list.isEmpty()) {
            return null;
        }

        map.put("particle", blockModel.hasTexture("particle") ? blockModel.getTexture("particle") : map.get("layer0"));
        return new BlockModel(null, list, map, false, false, blockModel.getTransformations(), blockModel.getOverrides());
    }

    private List<BlockElement> processFrames(int i, String string, TextureAtlasSprite textureAtlasSprite) {
        Map<Direction, BlockElementFace> map = Maps.newHashMap();
        map.put(Direction.SOUTH, new BlockElementFace(null, i, string, new BlockElementTexture(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)));
        map.put(Direction.NORTH, new BlockElementFace(null, i, string, new BlockElementTexture(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0)));
        List<BlockElement> list = Lists.newArrayList();
        list.add(new BlockElement(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), map, null, true));
        list.addAll(this.addSideElements(textureAtlasSprite, string, i));
        return list;
    }

    private List<BlockElement> addSideElements(TextureAtlasSprite textureAtlasSprite, String string, int i) {
        float f = textureAtlasSprite.getWidth();
        float g = textureAtlasSprite.getHeight();
        List<BlockElement> list = Lists.newArrayList();

        for (ItemModelGenerator.Span span : this.getSpans(textureAtlasSprite)) {
            float h = 0.0F;
            float j = 0.0F;
            float k = 0.0F;
            float l = 0.0F;
            float m = 0.0F;
            float n = 0.0F;
            float o = 0.0F;
            float p = 0.0F;
            float q = 0.0F;
            float r = 0.0F;
            float s = span.getMin();
            float t = span.getMax();
            float u = span.getAnchor();
            ItemModelGenerator.Facing facing = span.getFacing();
            switch (facing) {
                case UP:
                    m = s;
                    h = s;
                    k = n = t + 1.0F;
                    o = u;
                    j = u;
                    p = u;
                    l = u;
                    q = 16.0F / f;
                    r = 16.0F / (g - 1.0F);
                    break;
                case DOWN:
                    p = u;
                    o = u;
                    m = s;
                    h = s;
                    k = n = t + 1.0F;
                    j = u + 1.0F;
                    l = u + 1.0F;
                    q = 16.0F / f;
                    r = 16.0F / (g - 1.0F);
                    break;
                case LEFT:
                    m = u;
                    h = u;
                    n = u;
                    k = u;
                    p = s;
                    j = s;
                    l = o = t + 1.0F;
                    q = 16.0F / (f - 1.0F);
                    r = 16.0F / g;
                    break;
                case RIGHT:
                    n = u;
                    m = u;
                    h = u + 1.0F;
                    k = u + 1.0F;
                    p = s;
                    j = s;
                    l = o = t + 1.0F;
                    q = 16.0F / (f - 1.0F);
                    r = 16.0F / g;
            }

            float v = 16.0F / f;
            float w = 16.0F / g;
            h *= v;
            k *= v;
            j *= w;
            l *= w;
            j = 16.0F - j;
            l = 16.0F - l;
            m *= q;
            n *= q;
            o *= r;
            p *= r;
            Map<Direction, BlockElementFace> map = Maps.newHashMap();
            map.put(facing.asDirection(), new BlockElementFace(null, i, string, new BlockElementTexture(new float[]{m, o, n, p}, 0)));
            switch (facing) {
                case UP:
                    list.add(new BlockElement(new Vector3f(h, j, 7.5F), new Vector3f(k, j, 8.5F), map, null, true));
                    break;
                case DOWN:
                    list.add(new BlockElement(new Vector3f(h, l, 7.5F), new Vector3f(k, l, 8.5F), map, null, true));
                    break;
                case LEFT:
                    list.add(new BlockElement(new Vector3f(h, j, 7.5F), new Vector3f(h, l, 8.5F), map, null, true));
                    break;
                case RIGHT:
                    list.add(new BlockElement(new Vector3f(k, j, 7.5F), new Vector3f(k, l, 8.5F), map, null, true));
            }
        }

        return list;
    }

    private List<ItemModelGenerator.Span> getSpans(TextureAtlasSprite textureAtlasSprite) {
        int i = textureAtlasSprite.getWidth();
        int j = textureAtlasSprite.getHeight();
        List<ItemModelGenerator.Span> list = Lists.newArrayList();

        for (int k = 0; k < textureAtlasSprite.getFrameCount(); k++) {
            for (int l = 0; l < j; l++) {
                for (int m = 0; m < i; m++) {
                    boolean bl = !this.isTransparent(textureAtlasSprite, k, m, l, i, j);
                    this.checkTransition(ItemModelGenerator.Facing.UP, list, textureAtlasSprite, k, m, l, i, j, bl);
                    this.checkTransition(ItemModelGenerator.Facing.DOWN, list, textureAtlasSprite, k, m, l, i, j, bl);
                    this.checkTransition(ItemModelGenerator.Facing.LEFT, list, textureAtlasSprite, k, m, l, i, j, bl);
                    this.checkTransition(ItemModelGenerator.Facing.RIGHT, list, textureAtlasSprite, k, m, l, i, j, bl);
                }
            }
        }

        return list;
    }

    private void checkTransition(
        ItemModelGenerator.Facing facing,
        List<ItemModelGenerator.Span> list,
        TextureAtlasSprite textureAtlasSprite,
        int i,
        int j,
        int k,
        int l,
        int m,
        boolean bl
    ) {
        boolean bl2 = this.isTransparent(textureAtlasSprite, i, j + facing.getOffsetX(), k + facing.getOffsetY(), l, m) && bl;
        if (bl2) {
            this.expandSpan(list, facing, j, k);
        }
    }

    private void expandSpan(List<ItemModelGenerator.Span> list, ItemModelGenerator.Facing facing, int i, int j) {
        ItemModelGenerator.Span span = null;

        for (ItemModelGenerator.Span span2 : list) {
            if (span2.getFacing() == facing) {
                int k = facing.isVertical() ? j : i;
                if (span2.getAnchor() == k) {
                    span = span2;
                    break;
                }
            }
        }

        int l = facing.isVertical() ? j : i;
        int m = facing.isVertical() ? i : j;
        if (span == null) {
            list.add(new ItemModelGenerator.Span(facing, m, l));
        } else {
            span.expand(m);
        }
    }

    private boolean isTransparent(TextureAtlasSprite textureAtlasSprite, int i, int j, int k, int l, int m) {
        return j >= 0 && k >= 0 && j < l && k < m ? textureAtlasSprite.isTransparent(i, j, k) : true;
    }

    @Environment(EnvType.CLIENT)
    enum Facing {
        UP(Direction.UP, 0, -1),
        DOWN(Direction.DOWN, 0, 1),
        LEFT(Direction.EAST, -1, 0),
        RIGHT(Direction.WEST, 1, 0);

        private final Direction dir;
        private final int offsetX;
        private final int offsetY;

        Facing(Direction direction, int i, int j) {
            this.dir = direction;
            this.offsetX = i;
            this.offsetY = j;
        }

        public Direction asDirection() {
            return this.dir;
        }

        public int getOffsetX() {
            return this.offsetX;
        }

        public int getOffsetY() {
            return this.offsetY;
        }

        private boolean isVertical() {
            return this == DOWN || this == UP;
        }
    }

    @Environment(EnvType.CLIENT)
    static class Span {
        private final ItemModelGenerator.Facing facing;
        private int min;
        private int max;
        private final int anchor;

        public Span(ItemModelGenerator.Facing facing, int i, int j) {
            this.facing = facing;
            this.min = i;
            this.max = i;
            this.anchor = j;
        }

        public void expand(int i) {
            if (i < this.min) {
                this.min = i;
            } else if (i > this.max) {
                this.max = i;
            }
        }

        public ItemModelGenerator.Facing getFacing() {
            return this.facing;
        }

        public int getMin() {
            return this.min;
        }

        public int getMax() {
            return this.max;
        }

        public int getAnchor() {
            return this.anchor;
        }
    }
}

