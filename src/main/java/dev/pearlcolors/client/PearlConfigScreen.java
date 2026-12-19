package dev.pearlcolors.client;

import dev.pearlcolors.config.PearlConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class PearlConfigScreen extends Screen {
	private final Screen parent;
	private final PearlConfig cfg = PearlConfig.get();
	private Button enabledBtn, ownBtn, enemyBtn, glowBtn, trailBtn;

	public PearlConfigScreen(Screen parent) {
		super(Component.literal("Pearl Colors"));
		this.parent = parent;
	}

	private static Component onOff(String name, boolean v) {
		return Component.literal(name + ": " + (v ? "ON" : "OFF"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int top = 104;
		int lx = cx - 155, rx = cx + 5, w = 150, h = 20, step = 22;

		enabledBtn = addRenderableWidget(Button.builder(onOff("Mod", cfg.enabled), b -> {
			cfg.enabled = !cfg.enabled; b.setMessage(onOff("Mod", cfg.enabled));
		}).bounds(lx, top, w, h).build());
		ownBtn = addRenderableWidget(Button.builder(onOff("My pearls", cfg.colorOwn), b -> {
			cfg.colorOwn = !cfg.colorOwn; b.setMessage(onOff("My pearls", cfg.colorOwn));
		}).bounds(lx, top + step, w, h).build());
		enemyBtn = addRenderableWidget(Button.builder(onOff("Enemy pearls", cfg.colorEnemy), b -> {
			cfg.colorEnemy = !cfg.colorEnemy; b.setMessage(onOff("Enemy pearls", cfg.colorEnemy));
		}).bounds(lx, top + step * 2, w, h).build());
		glowBtn = addRenderableWidget(Button.builder(onOff("Glow", cfg.glow), b -> {
			cfg.glow = !cfg.glow; b.setMessage(onOff("Glow", cfg.glow));
		}).bounds(lx, top + step * 3, w, h).build());
		trailBtn = addRenderableWidget(Button.builder(onOff("Particle trail", cfg.trail), b -> {
			cfg.trail = !cfg.trail; b.setMessage(onOff("Particle trail", cfg.trail));
		}).bounds(lx, top + step * 4, w, h).build());

		addChannel(rx, top, w, h, "My R", 16, () -> cfg.ownColor, v -> cfg.ownColor = v);
		addChannel(rx, top + step, w, h, "My G", 8, () -> cfg.ownColor, v -> cfg.ownColor = v);
		addChannel(rx, top + step * 2, w, h, "My B", 0, () -> cfg.ownColor, v -> cfg.ownColor = v);
		addChannel(rx, top + step * 3, w, h, "Enemy R", 16, () -> cfg.enemyColor, v -> cfg.enemyColor = v);
		addChannel(rx, top + step * 4, w, h, "Enemy G", 8, () -> cfg.enemyColor, v -> cfg.enemyColor = v);
		addChannel(rx, top + step * 5, w, h, "Enemy B", 0, () -> cfg.enemyColor, v -> cfg.enemyColor = v);

		addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
			cfg.reset(); PearlConfig.save(); rebuildWidgets();
		}).bounds(lx, top + step * 5, 72, h).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(lx + 78, top + step * 5, 72, h).build());
	}

	private void addChannel(int x, int y, int w, int h, String label, int shift, IntSupplier get, IntConsumer set) {
		addRenderableWidget(new ChannelSlider(x, y, w, h, label, shift, get, set));
	}

	private static class ChannelSlider extends AbstractSliderButton {
		private final String label; private final int shift; private final IntSupplier get; private final IntConsumer set;

		ChannelSlider(int x, int y, int w, int h, String label, int shift, IntSupplier get, IntConsumer set) {
			super(x, y, w, h, Component.empty(), ((get.getAsInt() >> shift) & 0xFF) / 255.0);
			this.label = label; this.shift = shift; this.get = get; this.set = set;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(label + ": " + (int) Math.round(this.value * 255)));
		}

		@Override
		protected void applyValue() {
			int ch = (int) Math.round(this.value * 255);
			int rgb = get.getAsInt() & ~(0xFF << shift) | (ch << shift);
			set.accept(rgb & 0xFFFFFF);
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		int cx = this.width / 2;
		g.drawCenteredString(this.font, this.title, cx, 8, 0xFFFFFFFF);
		g.drawCenteredString(this.font, Component.literal("Live preview"), cx, 20, 0xFFAAAAAA);
		drawPearl(g, cx - 80, 58, cfg.ownColor, cfg.colorOwn, "You");
		drawPearl(g, cx + 80, 58, cfg.enemyColor, cfg.colorEnemy, "Enemy");
	}

	/** Draws a pearl with glow halo + trail exactly mirroring the current settings. */
	private void drawPearl(GuiGraphics g, int x, int y, int rgb, boolean colored, String label) {
		boolean active = cfg.enabled && colored;
		double t = (System.currentTimeMillis() % 2000L) / 2000.0;
		int color = rgb & 0xFFFFFF;

		if (active && cfg.trail) {
			for (int i = 1; i <= 8; i++) {
				int a = Math.max(0, 200 - i * 24);
				int tx = x - 14 - i * 6;
				int ty = y + (int) Math.round(Math.sin((t * 6.283) + i * 0.7) * 3);
				g.fill(tx - 2, ty - 2, tx + 2, ty + 2, (a << 24) | color);
			}
		}
		if (active && cfg.glow) {
			double pulse = 0.85 + 0.15 * Math.sin(t * 6.283);
			for (int r = 20; r >= 10; r -= 2) {
				int a = (int) ((24 - (r - 10) * 1.5) * pulse);
				disc(g, x, y, r, (Math.max(8, a) << 24) | color);
			}
			disc(g, x, y, 11, (0xCC << 24) | color);
		}
		g.renderItem(new ItemStack(Items.ENDER_PEARL), x - 8, y - 8);
		g.drawCenteredString(this.font, Component.literal(label), x, y + 26,
				active ? (0xFF000000 | color) : 0xFF777777);
	}

	private static void disc(GuiGraphics g, int cx, int cy, int r, int argb) {
		for (int dy = -r; dy <= r; dy++) {
			int hw = (int) Math.round(Math.sqrt((double) r * r - (double) dy * dy));
			g.fill(cx - hw, cy + dy, cx + hw, cy + dy + 1, argb);
		}
	}

	@Override
	public void onClose() {
		PearlConfig.save();
		Minecraft.getInstance().setScreen(parent);
	}

	@Override
	public void removed() {
		PearlConfig.save();
	}
}
