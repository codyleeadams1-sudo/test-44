package com.penguinmod.client;

import com.penguinmod.PenguinMod;
import com.penguinmod.menu.PenguinGuiLayout;
import com.penguinmod.menu.PenguinMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** The tamed penguin's inventory screen (picture: textures/gui/penguin_inventory.png). */
public class PenguinScreen extends AbstractContainerScreen<PenguinMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(PenguinMod.MOD_ID, "textures/gui/penguin_inventory.png");

    private Button followButton;
    private Button fightButton;
    private Button sitButton;

    public PenguinScreen(PenguinMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PenguinGuiLayout.WIDTH;
        this.imageHeight = PenguinGuiLayout.HEIGHT;
        this.titleLabelY = -1000;   // no title text on top of the penguin picture
        this.inventoryLabelY = PenguinGuiLayout.INV_Y - 10;
    }

    @Override
    protected void init() {
        super.init();
        // the settings of this penguin: green = on, red = off
        this.followButton = this.addRenderableWidget(Button.builder(label("Follow", true), b -> this.press(0))
                .bounds(this.leftPos + 4, this.topPos + 5, 44, 14).build());
        this.sitButton = this.addRenderableWidget(Button.builder(label("Sit", false), b -> this.press(2))
                .bounds(this.leftPos + 4, this.topPos + 21, 44, 14).build());
        this.fightButton = this.addRenderableWidget(Button.builder(label("Fight", true), b -> this.press(1))
                .bounds(this.leftPos + this.imageWidth - 48, this.topPos + 5, 44, 14).build());
    }

    private void press(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private static Component label(String text, boolean on) {
        return Component.literal(text).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.followButton.setMessage(label("Follow", this.menu.setting(0) != 0));
        this.fightButton.setMessage(label("Fight", this.menu.setting(1) != 0));
        this.sitButton.setMessage(label("Sit", this.menu.setting(2) != 0));
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos,
                0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }
}
