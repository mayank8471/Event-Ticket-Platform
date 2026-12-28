package com.mayank.Event.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.mayank.Event.domain.EventStatusEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
@EntityListeners(AuditingEntityListener.class)
@Table(name = "events")
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "name", nullable = false)
	private String name;

	@Column(name = "start_date")
	private LocalDateTime start;

	@Column(name = "end_date")
	private LocalDateTime end;

	@Column(name = "description")
	private String description;

	@Column(name = "venue", nullable = false)
	private String venue;

	@Column(name = "status", nullable = false)
	@Enumerated(EnumType.STRING)
	private EventStatusEnum status;

	@Column(name = "sales_start_date", nullable = true)
	private LocalDateTime salesStart;

	@Column(name = "end_start_date", nullable = true)
	private LocalDateTime salesEnd
;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "organizer_id")
	private User organizer;

	@ManyToMany(mappedBy = "attendingEvents")
	private List<User> attendees = new ArrayList<>();

	@ManyToMany(mappedBy = "staffingEvents")
	private List<User> staff = new ArrayList<>();

	@OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TicketType> ticketTypes = new ArrayList<>();

	@CreatedDate
	@Column(name = "created_at", updatable = false, nullable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@Override
	public int hashCode() {
		return Objects.hash(createdAt, description, end, id, name, salesEnd, salesStart, start, status, updatedAt,
				venue);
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
				&& Objects.equals(end, other.end) && Objects.equals(id, other.id) && Objects.equals(name, other.name)
				&& Objects.equals(salesEnd, other.salesEnd) && Objects.equals(salesStart, other.salesStart)
				&& Objects.equals(start, other.start) && status == other.status
				&& Objects.equals(updatedAt, other.updatedAt) && Objects.equals(venue, other.venue);
	}


	
	

}
