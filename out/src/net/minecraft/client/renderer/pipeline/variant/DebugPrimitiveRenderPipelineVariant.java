package net.minecraft.client.renderer.pipeline.variant;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record DebugPrimitiveRenderPipelineVariant(String name, PrimitiveTopology primitiveTopology) {
	public static final DebugPrimitiveRenderPipelineVariant POINTS = new DebugPrimitiveRenderPipelineVariant("points", PrimitiveTopology.POINTS);
	public static final DebugPrimitiveRenderPipelineVariant QUADS = new DebugPrimitiveRenderPipelineVariant("quads", PrimitiveTopology.QUADS);
	public static final DebugPrimitiveRenderPipelineVariant TRIANGLE_FAN = new DebugPrimitiveRenderPipelineVariant("triangle_fan", PrimitiveTopology.TRIANGLE_FAN);
}
