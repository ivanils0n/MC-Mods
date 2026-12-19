package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public record UploadProcessingStatusResponseDto(@SerializedName("result") UploadProcessingStatusResponseDto.@Nullable Result result)
	implements ReflectionBasedSerialization {
	@Environment(EnvType.CLIENT)
	public record Result(@SerializedName("status") @Nullable String status) implements ReflectionBasedSerialization {
	}
}
