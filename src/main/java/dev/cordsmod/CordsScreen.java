package dev.cordsmod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Settings screen (opens from Mod Menu or /cords settings). */
public class CordsScreen extends Screen {
    private final Screen parent;
    public CordsScreen(Screen parent) { super(Component.literal("Cords settings")); this.parent = parent; }

    @Override
    protected void init() {
        CordsConfig c = CordsConfig.INSTANCE;
        int cx = this.width / 2, y = this.height / 2 - 70;

        EditBox format = new EditBox(this.font, cx - 150, y, 300, 20, Component.literal("Message"));
        format.setMaxLength(200); format.setValue(c.format); format.setResponder(v -> c.format = v);
        addRenderableWidget(format);

        EditBox priv = new EditBox(this.font, cx - 150, y + 44, 145, 20, Component.literal("Private"));
        priv.setMaxLength(30); priv.setValue(c.privateCommand); priv.setResponder(v -> c.privateCommand = v);
        addRenderableWidget(priv);

        EditBox pub = new EditBox(this.font, cx + 5, y + 44, 145, 20, Component.literal("Public"));
        pub.setMaxLength(30); pub.setValue(c.publicCommand); pub.setResponder(v -> c.publicCommand = v);
        addRenderableWidget(pub);

        addRenderableWidget(Button.builder(Component.literal("Decimals: " + (c.decimals ? "ON" : "OFF")), b -> {
            c.decimals = !c.decimals; b.setMessage(Component.literal("Decimals: " + (c.decimals ? "ON" : "OFF")));
        }).bounds(cx - 150, y + 76, 300, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(cx - 100, y + 112, 200, 20).build());
    }

    @Override
    public void onClose() { CordsConfig.save(); this.minecraft.setScreen(parent); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cx = this.width / 2, y = this.height / 2 - 70;
        g.drawCenteredString(this.font, this.title, cx, y - 36, 0xFFFFFF);
        g.drawString(this.font, "Message  ({x} {y} {z} {dim} {name})", cx - 150, y - 12, 0xE0E0E0);
        g.drawString(this.font, "/cords command word", cx - 150, y + 32, 0xE0E0E0);
        g.drawString(this.font, "/cordspublic command word", cx + 5, y + 32, 0xE0E0E0);
    }
}
