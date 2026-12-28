package com.mayank.Event.domain.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizerAnalyticsResponseDto {
    private long totalEvents;
    private long ticketsSold;
    private double totalRevenue;
    private int availableTickets;
    private List<EventSalesDto> eventSales;
    private List<BookingReportDto> dailyBookings;
    private List<BookingReportDto> monthlyBookings;
}
