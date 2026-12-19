package dev.pearlcolors.client;

import dev.pearlcolors.config.PearlConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.Entity;

public class PearlColorsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PearlConfig.load();
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			ClientLevel level = mc.level;
			PearlConfig cfg = PearlConfig.get();
			if (level == null || !cfg.enabled || !cfg.trail) return;
			for (Entity e : level.entitiesForRendering()) {
				int color = PearlHelper.colorFor(e);
				if (color == -1) continue;
				DustParticleOptions dust = new DustParticleOptions(color, 1.2f);
				level.addParticle(dust, e.getX(), e.getY() + 0.1, e.getZ(), 0, 0, 0);
			}
		});
	}
}
