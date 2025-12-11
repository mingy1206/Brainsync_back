package com.brainsync.api.auth.dto;

public record TokenResponse(
	    String accessToken,
	    String refreshToken
	) {}


