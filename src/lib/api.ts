import {
  CreateEventRequest,
  EventDetails,
  EventStaffMember,
  EventSummary,
  isErrorResponse,
  OrganizerAnalytics,
  OrganizerApplication,
  OrganizerApplicationStatus,
  PublishedEventDetails,
  PublishedEventSummary,
  SpringBootPagination,
  StaffInvitation,
  StaffRequest,
  TicketDetails,
  TicketSummary,
  TicketValidationRequest,
  TicketValidationResponse,
  UpdateEventRequest,
} from "@/domain/domain";

const throwResponseError = async (
  response: Response,
  fallbackMessage = "An unknown error occurred",
): Promise<never> => {
  const text = await response.text();
  if (text) {
    try {
      const parsed = JSON.parse(text);
      if (isErrorResponse(parsed)) {
        throw new Error(parsed.error);
      }
      console.error(JSON.stringify(parsed));
    } catch (err) {
      if (err instanceof Error && !(err instanceof SyntaxError)) {
        throw err;
      }
      console.error(text);
    }
  }
  if (response.status === 401) {
    throw new Error("Please log in to continue.");
  }
  if (response.status === 403) {
    throw new Error("You do not have permission to perform this action.");
  }
  if (response.status === 404) {
    throw new Error("The requested resource was not found.");
  }
  throw new Error(fallbackMessage);
};

export const createEvent = async (
  accessToken: string,
  request: CreateEventRequest,
): Promise<void> => {
  const response = await fetch("/api/v1/events", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to create event");
  }
};

export const updateEvent = async (
  accessToken: string,
  id: string,
  request: UpdateEventRequest,
): Promise<void> => {
  const response = await fetch(`/api/v1/events/${id}`, {
    method: "PUT",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to update event");
  }
};

export const listEvents = async (
  accessToken: string,
  page: number,
  size = 6,
): Promise<SpringBootPagination<EventSummary>> => {
  const response = await fetch(`/api/v1/events?page=${page}&size=${size}`, {
    method: "GET",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to load events");
  }

  return (await response.json()) as SpringBootPagination<EventSummary>;
};

export const getEvent = async (
  accessToken: string,
  id: string,
): Promise<EventDetails> => {
  const response = await fetch(`/api/v1/events/${id}`, {
    method: "GET",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to load event details");
  }

  return (await response.json()) as EventDetails;
};

export const deleteEvent = async (
  accessToken: string,
  id: string,
): Promise<void> => {
  const response = await fetch(`/api/v1/events/${id}`, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to delete event");
  }
};

export const listPublishedEvents = async (
  page: number,
  size = 8,
): Promise<SpringBootPagination<PublishedEventSummary>> => {
  const response = await fetch(
    `/api/v1/published-events?page=${page}&size=${size}`,
    {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to load published events");
  }

  return (await response.json()) as SpringBootPagination<PublishedEventSummary>;
};

export const searchPublishedEvents = async (
  query: string,
  page: number,
  size = 8,
): Promise<SpringBootPagination<PublishedEventSummary>> => {
  const response = await fetch(
    `/api/v1/published-events?q=${encodeURIComponent(query)}&page=${page}&size=${size}`,
    {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
      },
    },
  );

  if (!response.ok) {
    await throwResponseError(response, "Unable to search published events");
  }

  return (await response.json()) as SpringBootPagination<PublishedEventSummary>;
};

export const getPublishedEvent = async (
  id: string,
): Promise<PublishedEventDetails> => {
  const response = await fetch(`/api/v1/published-events/${id}`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to load event details");
  }

  return (await response.json()) as PublishedEventDetails;
};

export const purchaseTicket = async (
  accessToken: string,
  eventId: string,
  ticketTypeId: string,
): Promise<void> => {
  const response = await fetch(
    `/api/v1/events/${eventId}/ticket-types/${ticketTypeId}/tickets`,
    {
      method: "POST",
      headers: {
        Authorization: `Bearer ${accessToken}`,
        "Content-Type": "application/json",
      },
    },
  );

  if (!response.ok) {
    await throwResponseError(response, "Unable to purchase ticket");
  }
};

export const listTickets = async (
  accessToken: string,
  page: number,
): Promise<SpringBootPagination<TicketSummary>> => {
  const response = await fetch(`/api/v1/tickets?page=${page}&size=8`, {
    method: "GET",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to load tickets");
  }

  return (await response.json()) as SpringBootPagination<TicketSummary>;
};

export const getTicket = async (
  accessToken: string,
  id: string,
): Promise<TicketDetails> => {
  const response = await fetch(`/api/v1/tickets/${id}`, {
    method: "GET",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to load ticket details");
  }

  return (await response.json()) as TicketDetails;
};

export const getTicketQr = async (
  accessToken: string,
  id: string,
): Promise<Blob> => {
  const response = await fetch(`/api/v1/tickets/${id}/qr-codes`, {
    method: "GET",
    headers: {
      Authorization: `Bearer ${accessToken}`,
    },
  });

  if (response.ok) {
    return await response.blob();
  } else {
    throw new Error("Unable to get ticket QR code");
  }
};

export const validateTicket = async (
  accessToken: string,
  request: TicketValidationRequest,
): Promise<TicketValidationResponse> => {
  const response = await fetch(`/api/v1/ticket-validations`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to validate ticket");
  }

  return (await response.json()) as TicketValidationResponse;
};

export const getOrganizerAnalytics = async (
  accessToken: string,
): Promise<OrganizerAnalytics> => {
  const response = await fetch("/api/v1/events/analytics", {
    method: "GET",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
    },
  });

  if (!response.ok) {
    await throwResponseError(response, "Unable to load analytics");
  }

  return (await response.json()) as OrganizerAnalytics;
};

export const submitOrganizerApplication = async (
  accessToken: string,
  request: { organizationName: string; contactNumber: string; description: string },
): Promise<OrganizerApplication> => {
  const response = await fetch("/api/v1/organizer-applications", {
    method: "POST",
    headers: { Authorization: `Bearer ${accessToken}`, "Content-Type": "application/json" },
    body: JSON.stringify(request),
  });
  if (!response.ok) await throwResponseError(response, "Unable to submit organizer application");
  return await response.json() as OrganizerApplication;
};

export const getMyOrganizerApplication = async (accessToken: string): Promise<OrganizerApplication> => {
  const response = await fetch("/api/v1/organizer-applications/me", {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to load organizer application");
  return await response.json() as OrganizerApplication;
};

export const listOrganizerApplications = async (
  accessToken: string,
  status?: OrganizerApplicationStatus,
  page = 0,
): Promise<SpringBootPagination<OrganizerApplication>> => {
  const query = status ? `&status=${status}` : "";
  const response = await fetch(`/api/v1/admin/organizer-applications?page=${page}${query}`, {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to load organizer applications");
  return await response.json() as SpringBootPagination<OrganizerApplication>;
};

export const approveOrganizerApplication = async (accessToken: string, id: string): Promise<OrganizerApplication> => {
  const response = await fetch(`/api/v1/admin/organizer-applications/${id}/approve`, {
    method: "PATCH", headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to approve application");
  return await response.json() as OrganizerApplication;
};

export const rejectOrganizerApplication = async (accessToken: string, id: string, reason?: string): Promise<OrganizerApplication> => {
  const response = await fetch(`/api/v1/admin/organizer-applications/${id}/reject`, {
    method: "PATCH",
    headers: { Authorization: `Bearer ${accessToken}`, "Content-Type": "application/json" },
    body: JSON.stringify({ reason }),
  });
  if (!response.ok) await throwResponseError(response, "Unable to reject application");
  return await response.json() as OrganizerApplication;
};

export const createStaffInvitation = async (
  accessToken: string,
  eventId: string,
  email: string,
): Promise<StaffInvitation> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff/invitations`, {
    method: "POST",
    headers: { Authorization: `Bearer ${accessToken}`, "Content-Type": "application/json" },
    body: JSON.stringify({ email }),
  });
  if (!response.ok) await throwResponseError(response, "Unable to create staff invitation");
  return await response.json() as StaffInvitation;
};

export const listEventStaff = async (accessToken: string, eventId: string): Promise<EventStaffMember[]> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff`, {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to load event staff");
  return await response.json() as EventStaffMember[];
};

export const listMyStaffInvitations = async (accessToken: string): Promise<StaffInvitation[]> => {
  const response = await fetch("/api/v1/staff/invitations/me", {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to load staff invitations");
  return await response.json() as StaffInvitation[];
};

export const acceptStaffInvitation = async (accessToken: string, token: string): Promise<StaffInvitation> => {
  const response = await fetch(`/api/v1/staff/invitations/${encodeURIComponent(token)}/accept`, {
    method: "POST", headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to accept staff invitation");
  return await response.json() as StaffInvitation;
};

export const revokeStaffInvitation = async (accessToken: string, invitationId: string): Promise<void> => {
  const response = await fetch(`/api/v1/staff/invitations/${invitationId}`, {
    method: "DELETE", headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to revoke invitation");
};

export const removeEventStaff = async (accessToken: string, eventId: string, staffId: string): Promise<void> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff/${staffId}`, {
    method: "DELETE", headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to remove staff member");
};

export const listEventInvitations = async (accessToken: string, eventId: string): Promise<StaffInvitation[]> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff/invitations`, {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to load invitations");
  return await response.json() as StaffInvitation[];
};

export const createStaffRequest = async (
  accessToken: string,
  eventId: string,
  message?: string,
): Promise<StaffRequest> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff/requests`, {
    method: "POST",
    headers: { Authorization: `Bearer ${accessToken}`, "Content-Type": "application/json" },
    body: JSON.stringify({ message: message?.trim() || undefined }),
  });
  if (!response.ok) await throwResponseError(response, "Unable to submit staff request");
  return await response.json() as StaffRequest;
};

export const listMyStaffRequests = async (accessToken: string): Promise<StaffRequest[]> => {
  const response = await fetch("/api/v1/staff/requests/me", {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to load your staff requests");
  return await response.json() as StaffRequest[];
};

export const listEventStaffRequests = async (accessToken: string, eventId: string): Promise<StaffRequest[]> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff/requests`, {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to load staff requests");
  return await response.json() as StaffRequest[];
};

export const approveStaffRequest = async (
  accessToken: string,
  eventId: string,
  requestId: string,
): Promise<StaffRequest> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff/requests/${requestId}/approve`, {
    method: "POST",
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to approve staff request");
  return await response.json() as StaffRequest;
};

export const rejectStaffRequest = async (
  accessToken: string,
  eventId: string,
  requestId: string,
): Promise<StaffRequest> => {
  const response = await fetch(`/api/v1/events/${eventId}/staff/requests/${requestId}/reject`, {
    method: "POST",
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) await throwResponseError(response, "Unable to reject staff request");
  return await response.json() as StaffRequest;
};
