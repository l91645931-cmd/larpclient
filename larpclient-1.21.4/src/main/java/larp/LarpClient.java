package larp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class LarpClient implements ClientModInitializer {
    private Entity target;
    private int ticks;

    @Override
    public void onInitializeClient() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) { target = entity; ticks = 60; }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.currentScreen instanceof TitleScreen) mc.setScreen(new LarpScreen());
            if (mc.world == null || target == null || target.isRemoved() || ticks <= 0 || mc.isPaused()) return;
            ticks--;
            for (int i = 0; i < 3; i++) {
                double a = ticks * 0.3 + i * Math.PI * 2 / 3;
                mc.world.addParticle(ParticleTypes.FLAME,
                        target.getX() + Math.cos(a) * 0.8, target.getY() + 0.1,
                        target.getZ() + Math.sin(a) * 0.8, 0, 0.01, 0);
            }
        });

        HudRenderCallback.EVENT.register((ctx, counter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            String server = mc.getCurrentServerEntry() == null ? "singleplayer" : mc.getCurrentServerEntry().address;
            String text = "✦ " + mc.getSession().getUsername() + "  |  " + server + "  |  "
                    + mc.getCurrentFps() + " fps  |  "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            int w = mc.textRenderer.getWidth(text);
            ctx.fill(4, 4, w + 16, 20, 0xAA101014);
            ctx.drawTextWithShadow(mc.textRenderer, text, 10, 8, 0xFFFFFFFF);
        });
    }
}
