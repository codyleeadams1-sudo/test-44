package com.penguinmod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * All penguin animation in one place (plain, tamed and baby model use it): a goofy waddle with a
 * little hop, head bob and flapping flippers, idle flaps and tail wags, belly sliding / swimming and
 * sitting - all blended smoothly in and out. Every value is added on top of the part's start pose.
 */
final class PenguinAnimator {
    private static final float LIE_PITCH = 1.5708F;   // 90 degrees: belly down

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart flipperPos;
    private final ModelPart flipperNeg;
    private final ModelPart tail;
    private final ModelPart footPos;
    private final ModelPart footNeg;
    private final float unit;       // size of the model compared to the plain penguin
    private final float lieRaise;   // lying: lift the body so the belly touches the ground
    private final float lieShift;   // lying: centre the body
    private final float footBack;   // lying: feet trail behind
    private final float sitDrop;    // sitting: sink onto the feet
    private final float sitFoot;    // sitting: feet move forward
    private final boolean canLie;

    PenguinAnimator(ModelPart body, ModelPart head, ModelPart flipperPos, ModelPart flipperNeg, ModelPart tail,
                    ModelPart footPos, ModelPart footNeg, float unit, float lieRaise, float lieShift,
                    float footBack, float sitDrop, float sitFoot, boolean canLie) {
        this.body = body;
        this.head = head;
        this.flipperPos = flipperPos;
        this.flipperNeg = flipperNeg;
        this.tail = tail;
        this.footPos = footPos;
        this.footNeg = footNeg;
        this.unit = unit;
        this.lieRaise = lieRaise;
        this.lieShift = lieShift;
        this.footBack = footBack;
        this.sitDrop = sitDrop;
        this.sitFoot = sitFoot;
        this.canLie = canLie;
    }

    void animate(PenguinRenderState s) {
        float t = s.ageInTicks;
        float p = t + s.phase;   // per-penguin clock for the idle animations (the server plays the matching sounds)
        float walk = s.walkAnimationPos * 0.6662F;
        float amount = Mth.clamp(s.walkAnimationSpeed * 1.4F, 0.0F, 1.0F);
        float lie = this.canLie ? s.lieAmount : 0.0F;      // sliding / swimming
        float swim = this.canLie ? s.swimAmount : 0.0F;
        float sit = this.canLie ? s.sitAmount : 0.0F;      // sitting = resting on its belly
        float flat = Math.max(lie, sit);                   // lying flat for any reason
        float flatE = flat + Mth.sin(flat * Mth.PI) * 0.1F; // a little flop bounce when it goes down
        float stand = 1.0F - flat;
        float sleep = this.canLie ? s.sleepAmount : 0.0F;
        float pad = this.canLie ? s.paddleAmount * stand : 0.0F;   // paddling at the water surface
        float run = this.canLie ? s.runAmount * stand : 0.0F;      // running to catch up
        float idle = (1.0F - amount) * stand * (1.0F - pad);
        float happy = this.canLie ? s.happyAmount * stand : 0.0F;   // happy hop
        float shake = this.canLie ? s.shakeAmount * stand : 0.0F;   // shaking off water
        float drowsy = this.canLie ? s.drowsyAmount : 0.0F;         // nodding off before sleep
        float step = Math.abs(Mth.sin(walk));
        float paddle = Mth.cos(t * 0.55F);

        // idle events: a wiggle every 10 s, flipper flaps every 12 s, a look around every 16 s
        float w = p % 200.0F;
        float wiggle = w < 26.0F ? Mth.sin(w / 26.0F * Mth.PI) : 0.0F;
        float fb = p % 240.0F - 100.0F;
        float burst = (fb >= 0.0F && fb < 24.0F) ? Mth.sin(fb / 24.0F * Mth.PI) : 0.0F;
        float pk = p % 410.0F - 200.0F;   // peck at the ground (three quick dips)
        float peck = (pk >= 0.0F && pk < 36.0F) ? Math.abs(Mth.sin(pk / 36.0F * Mth.PI * 3.0F)) : 0.0F;
        float st = p % 520.0F - 300.0F;   // a big stretch
        float stretch = (st >= 0.0F && st < 40.0F) ? Mth.sin(st / 40.0F * Mth.PI) : 0.0F;
        float lk = p % 330.0F - 150.0F;
        float look = (lk >= 0.0F && lk < 60.0F) ? Mth.sin(lk / 60.0F * Mth.PI) : 0.0F;

        // ---- body: waddle, twist, lean and a little hop on every step
        this.body.zRot += Mth.cos(walk) * 0.2F * amount * stand * (1.0F - 0.5F * run)
                + Mth.sin(t * 0.5F) * 0.05F * lie * (1.0F - swim)   // slide wobble
                + Mth.sin(w * 1.2F) * 0.14F * wiggle * idle         // idle wiggle
                + Mth.sin(t * 0.4F) * 0.06F * pad                   // paddling
                + Mth.sin(t * 0.7F) * 0.1F * happy                  // happy sway
                + Mth.sin(t * 2.2F) * 0.28F * shake;                // shaking off water
        this.body.yRot += Mth.sin(walk) * 0.08F * amount * stand + Mth.cos(t * 2.4F) * 0.22F * shake;
        this.body.xRot += (0.12F * amount + 0.4F * run) * stand   // leans forward when running
                + 0.18F * peck * idle - 0.2F * stretch * idle;
        this.body.y -= step * this.unit * amount * stand * (1.0F + 0.6F * run)
                + Math.abs(Mth.sin(t * 0.7F)) * 1.6F * this.unit * happy;   // hop for joy
        this.body.y += Mth.sin(t * 0.08F) * 0.2F * this.unit * idle;       // breathing
        this.body.y += Mth.sin(t * 0.15F) * 0.5F * this.unit * pad;
        // lying flat (slide / swim / sitting), pitched up or down with the swimming direction
        this.body.xRot += LIE_PITCH * flatE + s.swimPitch * lie * swim;
        this.body.y += -this.lieRaise * flatE + Mth.sin(t * 0.15F) * 0.6F * this.unit * lie * swim
                + Mth.sin(t * 0.1F) * 0.25F * this.unit * sit             // breathing while resting
                + Mth.sin(t * 0.06F) * 0.5F * this.unit * sleep;          // slow deep breaths while asleep
        this.body.z += this.lieShift * flat;

        // ---- head: looks around, bobs against the waddle, curious tilt; asleep it ignores you and droops
        float lookKeep = 1.0F - sleep;
        this.head.yRot += s.yRot * Mth.DEG_TO_RAD * lookKeep + Mth.sin(lk * 0.12F) * 0.6F * look * idle;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * (1.0F - 0.5F * flat) * lookKeep
                + flat * (-LIE_PITCH - 0.2F)
                + Mth.sin(walk * 2.0F) * 0.05F * amount * stand
                - 0.3F * run                                   // looks ahead when running
                + peck * 0.9F * idle - stretch * 0.4F * idle   // pecks at the ground / stretches its neck
                + (0.25F + Mth.sin(t * 0.12F) * 0.25F) * drowsy // nods off
                + (0.7F + Mth.sin(t * 0.06F) * 0.06F) * sleep; // rests its head down when asleep
        this.head.zRot += -Mth.cos(walk) * 0.15F * amount * stand
                + Mth.sin(t * 0.07F) * 0.05F * idle
                + Mth.cos(w * 1.2F) * 0.1F * wiggle * idle
                + Mth.sin(t * 0.04F) * 0.1F * sit * (1.0F - sleep)
                + Mth.sin(t * 0.03F) * 0.08F * sleep
                + Mth.sin(t * 0.7F) * 0.2F * happy
                + Mth.sin(t * 2.2F + 1.0F) * 0.25F * shake;

        // ---- flippers: sway, flap when walking, flap bursts when standing still, spread out when lying
        float flap = Mth.cos(t * 0.09F) * 0.05F * stand
                + burst * (0.3F + Mth.cos(t * 0.9F) * 0.35F) * idle
                + wiggle * 0.2F * idle
                + (0.3F + Mth.cos(walk * 2.0F) * 0.25F) * amount * stand
                + pad * (0.35F + Mth.cos(t * 0.5F) * 0.3F)
                + lie * (0.7F * (1.0F - swim) + (0.5F + paddle * 0.5F) * swim)
                + Math.max(0.0F, sit - lie) * 0.7F + wiggle * 0.3F * sit
                + run * (0.45F + Mth.cos(t * 1.3F) * 0.3F)   // running: flippers streaming back and flapping
                + happy * (0.7F + Mth.cos(t * 1.4F) * 0.4F)
                + shake * (0.5F + Mth.cos(t * 2.0F) * 0.4F)
                + stretch * 0.9F * idle
                - 0.2F * sleep;
        this.flipperPos.zRot += flap;
        this.flipperNeg.zRot -= flap;
        float swing = Mth.cos(walk) * 0.4F * amount * stand;
        this.flipperPos.xRot += swing + 0.9F * run;   // swept back when running
        this.flipperNeg.xRot += -swing + 0.9F * run;

        // ---- feet: alternate steps / kick when swimming / paddle at the surface / trail behind when lying
        float kick = Mth.cos(t * 0.5F) * 0.6F * pad;
        float stride = 0.9F * (1.0F + 0.5F * run) * amount * stand;
        float sitKick = Mth.sin(w * 0.9F) * 0.25F * wiggle * sit;   // feet wiggle behind it while resting
        this.footPos.xRot += Mth.cos(walk) * stride + swim * paddle * 0.5F + kick + sitKick;
        this.footNeg.xRot += Mth.cos(walk + Mth.PI) * stride - swim * paddle * 0.5F - kick - sitKick;
        this.footPos.xRot += Mth.sin(t * 0.7F) * 0.3F * happy;   // happy foot taps
        this.footNeg.xRot -= Mth.sin(t * 0.7F) * 0.3F * happy;
        this.footPos.z += this.footBack * flat;
        this.footNeg.z += this.footBack * flat;

        // ---- tail: wag when walking, lazy idle wag, wiggle when sliding / swimming
        this.tail.yRot += Mth.cos(walk) * 0.3F * amount * stand * (1.0F + run)
                + Mth.sin(t * 0.15F) * 0.1F * idle
                + Mth.sin(t * 0.15F) * 0.1F * Math.max(0.0F, sit - lie)
                + paddle * 0.3F * lie * swim
                + Mth.sin(t * 0.4F) * 0.15F * lie * (1.0F - swim)
                + Mth.cos(t * 1.2F) * 0.5F * happy
                + Mth.sin(t * 2.6F) * 0.5F * shake;
        this.tail.xRot += Mth.sin(walk * 2.0F) * 0.15F * amount * stand - 0.3F * stretch * idle;
    }
}
