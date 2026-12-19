package com.mojang.renderpearl.util.dx.d3d12;

import java.lang.foreign.MemorySegment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class D3D12DeviceChild extends D3D12Object {
	public D3D12DeviceChild(final MemorySegment address) {
		super(address);
	}
}
