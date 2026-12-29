package io.github.gr8monk3ys.weatherwise.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/** The pale ring round the moon before rain (design spec rule 3): two soft bands of light, drawn as a flat wheel. */
final class MoonRing {
	private static final int SPOKES = 64;
	/** Vanilla's fog begins at nine tenths of the view. The ring's rim reaches a little past its middle, so this is less. */
	private static final float SHORT_OF_THE_FOG = 0.8F;
	/** The ring's inner edge, brightest line and outer edge, as a share of its distance. The moon itself reaches about 0.1. */
	private static final float INNER = 0.27F;
	private static final float BRIGHT = 0.31F;
	private static final float OUTER = 0.40F;
	private static final int LIGHT = 0xCFDCF2;
	private static final float STRONGEST = 0.34F;

	private MoonRing() {
	}

	static void submit(LevelSubmitContext context) {
		float strength = SkySigns.ring();
		if (strength <= 0.01F) {
			return;
		}

		// Behind nearly everything the player can see, but short of the fog at the edge of the view, which hid a ring
		// that was straight overhead or right on the horizon.
		float far = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16.0F * SHORT_OF_THE_FOG;
		int bright = ARGB.color(Math.round(255 * STRONGEST * strength), LIGHT);
		int none = ARGB.color(0, LIGHT);
		PoseStack poses = context.poseStack();
		poses.pushPose();
		// The path the moon takes: turned a quarter to face east, then round by its angle.
		poses.rotate(Axis.YP, -Mth.HALF_PI);
		poses.rotate(Axis.XP, SkySigns.moonAngle());
		context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.lightning(), (pose, buffer) -> {
			for (int i = 0; i < SPOKES; i++) {
				float a = i * Mth.TWO_PI / SPOKES;
				float b = (i + 1) * Mth.TWO_PI / SPOKES;
				band(pose, buffer, far, a, b, INNER, none, BRIGHT, bright);
				band(pose, buffer, far, a, b, BRIGHT, bright, OUTER, none);
			}
		});
		poses.popPose();
	}

	private static void band(
		PoseStack.Pose pose, VertexConsumer buffer, float far, float a, float b, float in, int inColour, float out, int outColour
	) {
		buffer.addVertex(pose, far * in * Mth.cos(a), far, far * in * Mth.sin(a)).setColor(inColour);
		buffer.addVertex(pose, far * out * Mth.cos(a), far, far * out * Mth.sin(a)).setColor(outColour);
		buffer.addVertex(pose, far * out * Mth.cos(b), far, far * out * Mth.sin(b)).setColor(outColour);
		buffer.addVertex(pose, far * in * Mth.cos(b), far, far * in * Mth.sin(b)).setColor(inColour);
	}
}
