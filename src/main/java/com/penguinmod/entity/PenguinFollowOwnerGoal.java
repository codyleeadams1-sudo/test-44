package com.penguinmod.entity;

import com.penguinmod.PenguinConfig;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/** Tamed penguins follow the player that tamed them, and catch up if they get left far behind. */
public class PenguinFollowOwnerGoal extends Goal {
    private static final double START_DISTANCE_SQR = 6.0D * 6.0D;
    private static final double STOP_DISTANCE_SQR = 2.5D * 2.5D;
    private static final double RUN_START_SQR = 10.0D * 10.0D;
    private static final double RUN_STOP_SQR = 6.0D * 6.0D;
    private static final double TELEPORT_DISTANCE_SQR = 24.0D * 24.0D;

    private final PenguinEntity penguin;
    private final double speed;
    private Player owner;
    private int repathDelay;
    private boolean running;

    public PenguinFollowOwnerGoal(PenguinEntity penguin, double speed) {
        this.penguin = penguin;
        this.speed = speed;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.penguin.isTamed() || !this.penguin.isFollowEnabled() || this.penguin.isSitting() || this.penguin.isHoldingCod() || this.penguin.isInWater()) {
            return false;
        }
        Player player = this.penguin.getOwner();
        if (player == null || player.isSpectator() || this.penguin.distanceToSqr(player) < START_DISTANCE_SQR) {
            return false;
        }
        this.owner = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.owner != null
                && this.owner.isAlive()
                && !this.owner.isSpectator()
                && !this.penguin.isInWater()
                && this.penguin.distanceToSqr(this.owner) > STOP_DISTANCE_SQR;
    }

    @Override
    public void start() {
        this.repathDelay = 0;
    }

    @Override
    public void stop() {
        boolean wasRunning = this.running;
        Player caughtUp = this.owner;
        this.penguin.setRunning(false);
        this.running = false;
        this.owner = null;
        if (wasRunning && caughtUp != null && this.penguin.distanceToSqr(caughtUp) < 16.0D) {
            this.penguin.celebrate(50);   // made it! happy hop
        }
        this.penguin.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.penguin.getLookControl().setLookAt(this.owner, 10.0F, this.penguin.getMaxHeadXRot());
        if (this.penguin.distanceToSqr(this.owner) > TELEPORT_DISTANCE_SQR && this.owner.onGround()) {
            this.penguin.setPos(this.owner.getX() + (this.penguin.getRandom().nextDouble() - 0.5D) * 3.0D,
                    this.owner.getY(),
                    this.owner.getZ() + (this.penguin.getRandom().nextDouble() - 0.5D) * 3.0D);
            this.penguin.getNavigation().stop();
            return;
        }
        // far behind (you are moving fast): break into a run until it has caught up
        double distSqr = this.penguin.distanceToSqr(this.owner);
        if (!this.running && PenguinConfig.runToOwner && distSqr > RUN_START_SQR) {
            this.running = true;
        } else if (this.running && distSqr < RUN_STOP_SQR) {
            this.running = false;
        }
        this.penguin.setRunning(this.running);
        if (--this.repathDelay <= 0) {
            this.repathDelay = 10;
            this.penguin.getNavigation().moveTo(this.owner, this.running ? 1.9D : this.speed);
        }
    }
}
