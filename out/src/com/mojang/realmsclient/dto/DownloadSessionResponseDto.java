package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public record DownloadSessionResponseDto(@SerializedName("result") DownloadSessionResponseDto.@Nullable Result result) implements ReflectionBasedSerialization {
	@Environment(EnvType.CLIENT)
	public record Result(
		@SerializedName("downloadUrl") @Nullable String downloadUrl,
		@SerializedName("status") @Nullable String status,
		@SerializedName("resourcePackUrl") @Nullable String resourcePackUrl,
		@SerializedName("resourcePackHash") @Nullable String resourcePackHash
	) implements ReflectionBasedSerialization {
	}
}
