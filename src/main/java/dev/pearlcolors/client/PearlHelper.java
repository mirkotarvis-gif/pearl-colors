package dev.pearlcolors.client;

import dev.pearlcolors.config.PearlConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;

public final class PearlHelper {
	private PearlHelper() {}

	public static boolean isPearl(Entity e) {
		return e.getType() == EntityType.ENDER_PEARL;
	}

	public static boolean isOwn(Entity e) {
		if (e instanceof Projectile p) {
			Entity owner = p.getOwner();
			return owner != null && owner == Minecraft.getInstance().player;
		}
		return false;
	}

	/** RGB color for this pearl, or -1 if it should not be colored. */
	public static int colorFor(Entity e) {
		PearlConfig c = PearlConfig.get();
		if (!c.enabled || !isPearl(e)) return -1;
		if (isOwn(e)) return c.colorOwn ? c.ownColor : -1;
		return c.colorEnemy ? c.enemyColor : -1;
	}
}
