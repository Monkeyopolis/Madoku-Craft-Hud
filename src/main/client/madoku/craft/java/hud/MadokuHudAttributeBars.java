package madoku.craft.java.hud;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;

/** Renders compact attribute readouts using the 1.21.1 HUD callback API. */
public final class MadokuHudAttributeBars {
	private static boolean initialized;

	private MadokuHudAttributeBars() {
	}

	public static void initialize() {
		if (initialized) return;
		initialized = true;
		HudRenderCallback.EVENT.register(MadokuHudAttributeBars::render);
	}

	public static void reset() {
		initialized = false;
	}

	private static void render(GuiGraphics graphics, DeltaTracker ticks) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null || client.level == null || client.options.hideGui || player.isSpectator()) return;
		int x = 4;
		int y = graphics.guiHeight() - 42;
		int row = 0;
		if (HudConfigManager.isEnabled("health")) {
			graphics.drawString(client.font, "Health: " + format(player.getHealth() + player.getAbsorptionAmount()) + "/" + format(player.getMaxHealth()), x, y + row++ * 10, 0xFFFF5555, true);
		}
		if (HudConfigManager.isEnabled("hunger")) {
			graphics.drawString(client.font, "Hunger: " + player.getFoodData().getFoodLevel() + "/20", x, y + row++ * 10, 0xFFFFAA55, true);
		}
		if (HudConfigManager.isEnabled("armor")) {
			int pieces = 0;
			for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) if (!player.getItemBySlot(slot).isEmpty()) pieces++;
			graphics.drawString(client.font, "Armor: " + pieces, x, y + row++ * 10, 0xFFAAAAAA, true);
		}
		if (HudConfigManager.isEnabled("oxygen") && player.getAirSupply() < player.getMaxAirSupply()) {
			graphics.drawString(client.font, "Oxygen: " + Math.max(0, player.getAirSupply() / 20) + "s", x, y + row * 10, 0xFF55AAFF, true);
		}
	}

	private static String format(float value) {
		return value == Math.round(value) ? Integer.toString(Math.round(value)) : String.format(java.util.Locale.ROOT, "%.1f", value);
	}
}
