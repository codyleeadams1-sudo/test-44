package com.penguinmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Animates the tamed penguin parts built by {@link TamedPenguinParts}.
 * Same movement as the plain penguin (head look, waddle, flipper flap, steps, tail wiggle);
 * every angle is added on top of the part's own starting pose.
 */
final class TamedPenguinRig {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart flipperPos;
    private final ModelPart flipperNeg;
    private final ModelPart tail;
    private final ModelPart footPos;
    private final ModelPart footNeg;
    private final PenguinAnimator animator;

    TamedPenguinRig(ModelPart modelRoot) {
        this.root = modelRoot.getChild("tamed");
        this.body = this.root.getChild("t_body");
        this.head = this.body.getChild("t_head");
        this.flipperPos = this.body.getChild("t_flipper_pos");
        this.flipperNeg = this.body.getChild("t_flipper_neg");
        this.tail = this.body.getChild("t_tail");
        this.footPos = this.root.getChild("t_foot_pos");
        this.footNeg = this.root.getChild("t_foot_neg");
        this.animator = new PenguinAnimator(this.body, this.head, this.flipperPos, this.flipperNeg, this.tail,
                this.footPos, this.footNeg, TamedPenguinParts.MODEL_UNIT_SCALE, 15.0F, 60.0F, 80.0F, 6.0F, 30.0F, true);
    }

    /**
     * Moves the pose stack to the mouth: body -> head -> the mouth line of the beak. The item then
     * lies flat (like on the ground), turned sideways across the beak. Tools are held by the handle
     * with the blade sticking out to the penguin's right; other items lie across the mouth.
     */
    void translateToMouth(PoseStack poseStack, float itemScale, boolean tool) {
        this.body.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
        poseStack.translate(0.0F, -21.0F / 16.0F, -55.0F / 16.0F);
        float size = TamedPenguinParts.MODEL_UNIT_SCALE * itemScale;
        poseStack.scale(size, size, size);
        // lie flat (picture facing up), then turn so the item points sideways
        poseStack.mulPose(Axis.YP.rotationDegrees(tool ? -135.0F : -90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        if (tool) {
            poseStack.translate(0.19F, 0.19F, 0.0F);   // the handle end sits in the mouth
        }
    }

    void setVisible(boolean visible) {
        this.root.visible = visible;
    }

    /** Called after the model has reset every part to its starting pose. */
    void animate(PenguinRenderState state) {
        this.animator.animate(state);
    }
}
