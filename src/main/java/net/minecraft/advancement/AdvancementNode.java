package net.minecraft.advancement;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;

public class AdvancementNode {
    private final Advancement advancement;
    private final AdvancementNode parent;
    private final AdvancementNode previousSibling;
    private final int index;
    private final List<AdvancementNode> children = Lists.newArrayList();
    private AdvancementNode ancestor;
    private AdvancementNode priorityChild;
    private int depth;
    private float row;
    private float mod;
    private float change;
    private float shift;

    public AdvancementNode(Advancement advancement, @Nullable AdvancementNode advancementNode, @Nullable AdvancementNode advancementNode2, int i, int j) {
        if (advancement.getInfo() == null) {
            throw new IllegalArgumentException("Can't position an invisible advancement!");
        }

        this.advancement = advancement;
        this.parent = advancementNode;
        this.previousSibling = advancementNode2;
        this.index = i;
        this.ancestor = this;
        this.depth = j;
        this.row = -1.0F;
        AdvancementNode advancementNode3 = null;

        for (Advancement advancement2 : advancement.getChildren()) {
            advancementNode3 = this.addChild(advancement2, advancementNode3);
        }
    }

    @Nullable
    private AdvancementNode addChild(Advancement advancement, @Nullable AdvancementNode advancementNode) {
        if (advancement.getInfo() != null) {
            advancementNode = new AdvancementNode(advancement, this, advancementNode, this.children.size() + 1, this.depth + 1);
            this.children.add(advancementNode);
        } else {
            for (Advancement advancement2 : advancement.getChildren()) {
                advancementNode = this.addChild(advancement2, advancementNode);
            }
        }

        return advancementNode;
    }

    private void firstWalk() {
        if (this.children.isEmpty()) {
            if (this.previousSibling != null) {
                this.row = this.previousSibling.row + 1.0F;
            } else {
                this.row = 0.0F;
            }
        } else {
            AdvancementNode advancementNode = null;

            for (AdvancementNode advancementNode2 : this.children) {
                advancementNode2.firstWalk();
                advancementNode = advancementNode2.apportion(advancementNode == null ? advancementNode2 : advancementNode);
            }

            this.doShifts();
            float f = (this.children.get(0).row + this.children.get(this.children.size() - 1).row) / 2.0F;
            if (this.previousSibling != null) {
                this.row = this.previousSibling.row + 1.0F;
                this.mod = this.row - f;
            } else {
                this.row = f;
            }
        }
    }

    private float secondWalk(float f, int i, float g) {
        this.row += f;
        this.depth = i;
        if (this.row < g) {
            g = this.row;
        }

        for (AdvancementNode advancementNode : this.children) {
            g = advancementNode.secondWalk(f + this.mod, i + 1, g);
        }

        return g;
    }

    private void thirdWalk(float f) {
        this.row += f;

        for (AdvancementNode advancementNode : this.children) {
            advancementNode.thirdWalk(f);
        }
    }

    private void doShifts() {
        float f = 0.0F;
        float g = 0.0F;

        for (int i = this.children.size() - 1; i >= 0; i--) {
            AdvancementNode advancementNode = this.children.get(i);
            advancementNode.row += f;
            advancementNode.mod += f;
            g += advancementNode.change;
            f += advancementNode.shift + g;
        }
    }

    @Nullable
    private AdvancementNode getFirstChild() {
        if (this.priorityChild != null) {
            return this.priorityChild;
        } else {
            return !this.children.isEmpty() ? this.children.get(0) : null;
        }
    }

    @Nullable
    private AdvancementNode getLastChild() {
        if (this.priorityChild != null) {
            return this.priorityChild;
        } else {
            return !this.children.isEmpty() ? this.children.get(this.children.size() - 1) : null;
        }
    }

    private AdvancementNode apportion(AdvancementNode advancementNode) {
        if (this.previousSibling == null) {
            return advancementNode;
        }

        AdvancementNode advancementNode2 = this;
        AdvancementNode advancementNode3 = this;
        AdvancementNode advancementNode4 = this.previousSibling;
        AdvancementNode advancementNode5 = this.parent.children.get(0);
        float f = this.mod;
        float g = this.mod;
        float h = advancementNode4.mod;
        float i = advancementNode5.mod;

        while (advancementNode4.getLastChild() != null && advancementNode2.getFirstChild() != null) {
            advancementNode4 = advancementNode4.getLastChild();
            advancementNode2 = advancementNode2.getFirstChild();
            advancementNode5 = advancementNode5.getFirstChild();
            advancementNode3 = advancementNode3.getLastChild();
            advancementNode3.ancestor = this;
            float j = advancementNode4.row + h - (advancementNode2.row + f) + 1.0F;
            if (j > 0.0F) {
                advancementNode4.getAncestor(this, advancementNode).move(this, j);
                f += j;
                g += j;
            }

            h += advancementNode4.mod;
            f += advancementNode2.mod;
            i += advancementNode5.mod;
            g += advancementNode3.mod;
        }

        if (advancementNode4.getLastChild() != null && advancementNode3.getLastChild() == null) {
            advancementNode3.priorityChild = advancementNode4.getLastChild();
            advancementNode3.mod += h - g;
        } else {
            if (advancementNode2.getFirstChild() != null && advancementNode5.getFirstChild() == null) {
                advancementNode5.priorityChild = advancementNode2.getFirstChild();
                advancementNode5.mod += f - i;
            }

            advancementNode = this;
        }

        return advancementNode;
    }

    private void move(AdvancementNode advancementNode, float f) {
        float g = advancementNode.index - this.index;
        if (g != 0.0F) {
            advancementNode.change -= f / g;
            this.change += f / g;
        }

        advancementNode.shift += f;
        advancementNode.row += f;
        advancementNode.mod += f;
    }

    private AdvancementNode getAncestor(AdvancementNode advancementNode, AdvancementNode advancementNode2) {
        return this.ancestor != null && advancementNode.parent.children.contains(this.ancestor) ? this.ancestor : advancementNode2;
    }

    private void setPosition() {
        if (this.advancement.getInfo() != null) {
            this.advancement.getInfo().setPosition(this.depth, this.row);
        }

        if (!this.children.isEmpty()) {
            for (AdvancementNode advancementNode : this.children) {
                advancementNode.setPosition();
            }
        }
    }

    public static void run(Advancement advancement) {
        if (advancement.getInfo() == null) {
            throw new IllegalArgumentException("Can't position children of an invisible root!");
        }

        AdvancementNode advancementNode = new AdvancementNode(advancement, null, null, 1, 0);
        advancementNode.firstWalk();
        float f = advancementNode.secondWalk(0.0F, 0, advancementNode.row);
        if (f < 0.0F) {
            advancementNode.thirdWalk(-f);
        }

        advancementNode.setPosition();
    }
}

