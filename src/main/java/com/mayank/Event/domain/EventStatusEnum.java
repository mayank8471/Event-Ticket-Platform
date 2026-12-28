package com.mayank.Event.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EventStatusEnum {

	DRAFT, PUBLISHED, CANCELLED, COMPLETED,
	@Deprecated COMPELETED;

	@JsonCreator
	public static EventStatusEnum fromJson(String value) {
		if ("COMPELETED".equalsIgnoreCase(value) || "COMPLETED".equalsIgnoreCase(value)) {
			return COMPLETED;
		}
		return value == null ? null : valueOf(value.toUpperCase());
	}

	@JsonValue
	public String toJson() {
		return this == COMPELETED ? COMPLETED.name() : name();
	}
}
