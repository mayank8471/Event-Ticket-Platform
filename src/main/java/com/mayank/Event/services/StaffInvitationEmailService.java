package com.mayank.Event.services;

public interface StaffInvitationEmailService {
	void sendStaffInvitation(String recipientEmail, String eventName, String invitationLink);
}
