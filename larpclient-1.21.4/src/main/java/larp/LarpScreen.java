package larp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class LarpScreen extends Screen {
    private static boolean entered;

    public LarpScreen() { super(Text.literal("Larp Client")); }

    @Override
    protected void init() {
        if (!entered) return;
        add(0, "Singleplayer", () -> client.setScreen(new SelectWorldScreen(this)));
        add(1, "Multiplayer", () -> client.setScreen(new MultiplayerScreen(this)));
        add(2, "Minecraft Settings", () -> client.setScreen(new OptionsScreen(this, client.options)));
        add(3, "Quit Game", () -> client.scheduleStop());
    }

    private void add(int i, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(width / 2 - 75, height / 2 - 10 + i * 24, 150, 20).build());
    }

    private void enter() { entered = true; clearAndInit(); }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (!entered && (key == 257 || key == 335)) { enter(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!entered) { enter(); return true; }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xFF1C1C22, 0xFF0C0C10);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int y = entered ? height / 2 - 70 : height / 2 - 40;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, y, 0);
        ctx.getMatrices().scale(3, 3, 1);
        ctx.drawCenteredTextWithShadow(textRenderer, "✦", 0, 0, 0xFFFFFFFF);
        ctx.getMatrices().pop();
        ctx.drawCenteredTextWithShadow(textRenderer, "Larp Client", width / 2, y + 34, 0xFFFFFFFF);
        if (!entered) ctx.drawCenteredTextWithShadow(textRenderer, "Press to enter", width / 2, y + 50, 0xFF888888);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
