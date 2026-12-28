package com.mayank.Event.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mayank.Event.entities.Event;
import com.mayank.Event.domain.EventStatusEnum;
import java.util.List;



@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
	
	Page<Event> findByOrganizerId(UUID organizerid, Pageable pageable);
	List<Event> findByOrganizerId(UUID organizerId);
	Optional<Event> findByIdAndOrganizerId(UUID id, UUID organizerId);
	
	 Page<Event> findByStatus(EventStatusEnum status, Pageable pageable);

	 Optional<Event> findByIdAndStatus(UUID id, EventStatusEnum status);

	 @Query("""
			SELECT e FROM Event e
			WHERE e.status = :status
			AND (:query IS NULL OR :query = ''
				OR LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%'))
				OR LOWER(COALESCE(e.description, '')) LIKE LOWER(CONCAT('%', :query, '%'))
				OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :query, '%')))
			""")
	 Page<Event> searchPublishedEvents(@Param("status") EventStatusEnum status,
			@Param("query") String query, Pageable pageable);
}
