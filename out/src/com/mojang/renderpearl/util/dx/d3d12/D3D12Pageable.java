package com.mojang.renderpearl.util.dx.d3d12;

import java.lang.foreign.MemorySegment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class D3D12Pageable extends D3D12DeviceChild {
	public D3D12Pageable(final MemorySegment address) {
		super(address);
	}
}
