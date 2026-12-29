package io.github.gr8monk3ys.weatherwise.client;

import io.github.gr8monk3ys.weatherwise.logic.Outlook;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/** How strongly each sign shows right now. Signs come and go over a few seconds, never at once. */
public final class SkySigns {
	/** The red of a red sky, laid over whatever sunset colour the biome has. */
	private static final Vector3fc RED = new Vector3f(1.0F, 0.16F, 0.07F);
	private static final float SECONDS_TO_SHOW = 6.0F;

	private static Outlook outlook = Outlook.UNSURE;
	private static float fair;
	private static float coming;
	private static long last;
	private static float moonAngle;
	private static float ring;

	private SkySigns() {
	}

	public static void outlook(Outlook next) {
		outlook = next;
	}

	/** Called once a frame when vanilla has worked out its sky, before it is drawn. */
	public static void apply(SkyRenderState sky) {
		long now = Util.getMillis();
		float step = Math.clamp((now - last) / 1000.0F / SECONDS_TO_SHOW, 0.0F, 1.0F);
		last = now;
		fair = Mth.approach(fair, outlook == Outlook.FAIR ? 1.0F : 0.0F, step);
		coming = Mth.approach(coming, outlook == Outlook.RAIN_COMING ? 1.0F : 0.0F, step);

		// The sun is overhead at angle 0 and sinks as it grows, so its sine tells evening from morning.
		boolean evening = Mth.sin(sky.sunAngle) > 0.0F;
		float red = (evening ? fair : coming) * sky.rainBrightness;
		Vector4fc glow = sky.sunriseAndSunsetColor;
		if (red > 0.0F && glow != null && glow.w() > 0.0F) {
			Vector3f tint = new Vector3f(glow.x(), glow.y(), glow.z()).lerp(RED, red * 0.85F);
			sky.sunriseAndSunsetColor = new Vector4f(tint, Math.min(1.0F, glow.w() * (1.0F + 0.6F * red)));
		}

		moonAngle = sky.moonAngle;
		ring = coming * Math.clamp(sky.starBrightness * 2.0F, 0.0F, 1.0F) * sky.rainBrightness;
	}

	/** The moon's angle this frame, in radians, 0 when it is overhead. */
	static float moonAngle() {
		return moonAngle;
	}

	/** How bright the ring round the moon is this frame, 0 to 1. */
	public static float ring() {
		return ring;
	}

	/** How red the next evening or morning glow would be: for the tests. */
	public static float strongest() {
		return Math.max(fair, coming);
	}
}
