package net.minecraft.client.renderer.pipeline.variant;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface RenderPipelineVariant {
	String name();

	boolean supportsOit();
}
