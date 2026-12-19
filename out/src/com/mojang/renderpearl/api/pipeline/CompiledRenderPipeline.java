package com.mojang.renderpearl.api.pipeline;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public interface CompiledRenderPipeline extends UncheckedAutoCloseable {
	boolean isClosed();

	@Environment(EnvType.CLIENT)
	record CreateInfo(
		String name,
		List<SpvModule> shaders,
		List<CompiledRenderPipeline.CreateInfo.VertexBuffer> vertexBuffers,
		List<CompiledRenderPipeline.CreateInfo.AttribBinding> attribBindings,
		List<CompiledRenderPipeline.CreateInfo.Uniform> uniforms,
		int pushConstantsSize,
		@Nullable DepthStencilState depthStencilState,
		PolygonMode polygonMode,
		boolean cull,
		List<@Nullable ColorTargetState> colorTargetStates,
		PrimitiveTopology primitiveTopology,
		RenderPassLayout.Subpass subpass
	) {
		public static int MIN_VERTEX_STRIDE_ALIGNMENT = 4;
		public static int MAX_VERTEX_BUFFERS = 8;
		public static int MAX_VERTEX_ATTRIBS = 16;

		@Environment(EnvType.CLIENT)
		public record AttribBinding(int bufferSlot, int location, int offset, GpuFormat format) {
		}

		@Environment(EnvType.CLIENT)
		public record Uniform(String name, int inputAttachmentIndex, int binding, UniformType type, @Nullable GpuFormat gpuFormat) {
		}

		@Environment(EnvType.CLIENT)
		public record VertexBuffer(int bufferSlot, int stride, int stepRate) {
		}
	}

	@FunctionalInterface
	@Environment(EnvType.CLIENT)
	interface Pending {
		CompiledRenderPipeline.Pending NULL = () -> null;

		@Nullable CompiledRenderPipeline finishCompile();
	}
}
