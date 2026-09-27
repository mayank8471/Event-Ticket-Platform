package com.mayank.Event.Entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import com.mayank.Event.domain.EventStatusEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "events")
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "name", nullable = false)
	private String name;

	@Column(name = "start_date", nullable = false)
	private LocalDateTime startDate;

	@Column(name = "end_date", nullable = false)
	private LocalDateTime endDate;

	@Column(name = "description", nullable = false)
	private String description;

	@Column(name = "venue", nullable = false)
	private String venue;

	@Column(name = "status", nullable = false)
	@Enumerated(EnumType.STRING)
	private EventStatusEnum status;

	@Column(name = "sales_start_date", nullable = true)
	private LocalDateTime salesStartDate;

	@Column(name = "end_start_date", nullable = true)
	private LocalDateTime endStartDate;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "organizer_id")
	private User organizer;

	@ManyToMany(mappedBy = "attendingEvents")
	private List<User> attendees = new ArrayList<>();

	@ManyToMany(mappedBy = "staffingEvents")
	private List<User> staff = new ArrayList<>();

	@OneToMany(mappedBy = "event", cascade = CascadeType.ALL)
	private List<TicketType> ticketType = new ArrayList<>();

	@CreatedDate
	@Column(name = "created_at", updatable = false, nullable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@Override
	public int hashCode() {
		return Objects.hash(createdAt, description, endDate, endStartDate, id, name, salesStartDate, startDate, status,
				updatedAt, venue);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Event other = (Event) obj;
		return Objects.equals(createdAt, other.createdAt) && Objects.equals(description, other.description)
				&& Objects.equals(endDate, other.endDate) && Objects.equals(endStartDate, other.endStartDate)
				&& Objects.equals(id, other.id) && Objects.equals(name, other.name)
				&& Objects.equals(salesStartDate, other.salesStartDate) && Objects.equals(startDate, other.startDate)
				&& status == other.status && Objects.equals(updatedAt, other.updatedAt)
				&& Objects.equals(venue, other.venue);
	}

}
