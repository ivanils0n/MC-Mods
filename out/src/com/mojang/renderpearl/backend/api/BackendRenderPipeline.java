package com.mojang.renderpearl.backend.api;

import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public interface BackendRenderPipeline extends UncheckedAutoCloseable {
	boolean isClosed();

	@FunctionalInterface
	@Environment(EnvType.CLIENT)
	interface Pending {
		BackendRenderPipeline.Pending NULL = () -> null;

		@Nullable BackendRenderPipeline finishCompile();
	}
}
