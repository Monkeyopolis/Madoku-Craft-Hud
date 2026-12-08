package madoku.craft.java.hud;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

/** Client world-information HUD, registered through Fabric's 1.21.1 HUD callback. */
public final class HudAPIManager {
	private static boolean initialized;

	private HudAPIManager() {
	}

	public static void initialize() {
		if (initialized) return;
		initialized = true;
		HudRenderCallback.EVENT.register(HudAPIManager::render);
		ClientTickEvents.END_CLIENT_TICK.register(client -> { });
	}

	public static void reset() {
		initialized = false;
	}

	private static void render(GuiGraphics graphics, DeltaTracker ticks) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		ClientLevel level = client.level;
		if (player == null || level == null || client.options.hideGui || player.isSpectator() || !HudConfigManager.isEnabled()) return;
		int x = 4;
		int y = 4;
		int row = 0;
		if (HudConfigManager.isEnabled("day")) graphics.drawString(client.font, "Day: " + Math.max(0L, level.getDayTime() / 24000L), x, y + row++ * 10, 0xFFFFFFFF, true);
		if (HudConfigManager.isEnabled("time")) {
			long dayTime = Math.floorMod(level.getDayTime(), 24000L);
			int hour = (int) ((dayTime + 6000L) / 1000L) % 24;
			int minute = (int) ((dayTime % 1000L) * 60L / 1000L);
			graphics.drawString(client.font, String.format(java.util.Locale.ROOT, "Time: %02d:%02d", hour, minute), x, y + row++ * 10, 0xFFFFFFFF, true);
		}
		if (HudConfigManager.isEnabled("biome")) {
			String biome = level.getBiome(player.blockPosition()).unwrapKey().map(key -> key.location().getPath().replace('_', ' ')).orElse("Unknown");
			graphics.drawString(client.font, "Biome: " + biome, x, y + row * 10, 0xFFFFFFFF, true);
		}
	}
}
