package com.penguinmod.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

/** While asleep the penguin ignores everything: its head no longer follows or looks around. */
public class PenguinSleepGoal extends Goal {
    private final PenguinEntity penguin;

    public PenguinSleepGoal(PenguinEntity penguin) {
        this.penguin = penguin;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.penguin.isSnoozing();
    }

    @Override
    public boolean canContinueToUse() {
        return this.penguin.isSnoozing();
    }
}
