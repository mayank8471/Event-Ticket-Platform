package com.mayank.Event.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TicketValidationMethod {
		QR_SCAN, MANUAL,
		@Deprecated QR_CODE;

		@JsonCreator
		public static TicketValidationMethod fromJson(String value) {
			if ("QR_CODE".equalsIgnoreCase(value) || "QR_SCAN".equalsIgnoreCase(value)) {
				return QR_SCAN;
			}
			return value == null ? null : valueOf(value.toUpperCase());
		}

		@JsonValue
		public String toJson() {
			return this == QR_CODE ? QR_SCAN.name() : name();
		}
}
