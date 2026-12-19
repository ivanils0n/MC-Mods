package com.mojang.renderpearl.api.pipeline;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record StencilTest(StencilTest.PerFace front, StencilTest.PerFace back) {
	@Environment(EnvType.CLIENT)
	public enum Op {
		KEEP,
		ZERO,
		REPLACE,
		INCREMENT_CLAMP,
		DECREEMENT_CLAMP,
		INVERT,
		INCREMENT_WRAP,
		DECREMENT_WRAP;
	}

	@Environment(EnvType.CLIENT)
	public record PerFace(StencilTest.Op fail, StencilTest.Op pass, StencilTest.Op depthFail, CompareOp compare, byte compareMask, byte writeMask, byte reference) {
	}
}
