package com.penguinmod.menu;

import com.penguinmod.entity.PenguinEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The tamed penguin's inventory: slots 0-3 = backpack (2x2), slot 4 = mouth, then the player's
 * inventory. The server side uses the penguin's own container; the client side starts with an
 * empty one that the server fills in through the normal slot syncing.
 */
public class PenguinMenu extends AbstractContainerMenu {
    private final PenguinEntity penguin;
    private final ContainerData settings;

    /** Client side. */
    public PenguinMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(PenguinEntity.INVENTORY_SIZE), null);
    }

    /** Server side. */
    public PenguinMenu(int containerId, Inventory playerInventory, Container container, PenguinEntity penguin) {
        super(PenguinMenus.PENGUIN, containerId);
        this.penguin = penguin;
        // the three settings buttons: 0 = follow, 1 = fight, 2 = sit (synced to the screen)
        this.settings = penguin == null ? new SimpleContainerData(3) : new SettingsData(penguin);
        this.addDataSlots(this.settings);

        for (int i = 0; i < PenguinEntity.BACKPACK_SLOTS; i++) {
            this.addSlot(new Slot(container, i, PenguinGuiLayout.BACKPACK_X[i], PenguinGuiLayout.BACKPACK_Y[i]));
        }
        // the mouth slot: food and other items (stacks are fine, one item is shown), no blocks
        this.addSlot(new Slot(container, PenguinEntity.MOUTH_SLOT, PenguinGuiLayout.MOUTH_X, PenguinGuiLayout.MOUTH_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return PenguinEntity.canHoldInMouth(stack);   // food and tools yes, blocks no
            }

        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        PenguinGuiLayout.INV_X + col * 18, PenguinGuiLayout.INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, PenguinGuiLayout.INV_X + col * 18, PenguinGuiLayout.HOTBAR_Y));
        }
    }

    /** 1 if the setting is on: 0 = follow me, 1 = fight with a sword, 2 = sit. */
    public int setting(int index) {
        return this.settings.get(index);
    }

    /** Handles the buttons of the screen (server side). */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.penguin == null || !this.penguin.isOwnedBy(player)) {
            return false;
        }
        switch (id) {
            case 0 -> this.penguin.setFollowEnabled(!this.penguin.isFollowEnabled());
            case 1 -> this.penguin.setFightEnabled(!this.penguin.isFightEnabled());
            case 2 -> {
                this.penguin.setSitting(!this.penguin.isSitting());
                this.penguin.getNavigation().stop();
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static final class SettingsData implements ContainerData {
        private final PenguinEntity penguin;

        private SettingsData(PenguinEntity penguin) {
            this.penguin = penguin;
        }

        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> this.penguin.isFollowEnabled() ? 1 : 0;
                case 1 -> this.penguin.isFightEnabled() ? 1 : 0;
                default -> this.penguin.isSitting() ? 1 : 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 3;
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.penguin == null
                || (this.penguin.isAlive() && this.penguin.isTamed() && this.penguin.distanceToSqr(player) < 64.0D);
    }

    /** Shift-click: backpack/mouth -> player inventory, player inventory -> backpack (the mouth is filled by hand). */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < PenguinEntity.INVENTORY_SIZE) {
            if (!this.moveItemStackTo(stack, PenguinEntity.INVENTORY_SIZE, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, PenguinEntity.BACKPACK_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }
}
