package com.mayank.Event.services.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.mayank.Event.services.StaffInvitationEmailService;

@Service
public class StaffInvitationEmailServiceImpl implements StaffInvitationEmailService {
	private final JavaMailSender mailSender;
	private final String fromAddress;

	public StaffInvitationEmailServiceImpl(JavaMailSender mailSender,
			@Value("${spring.mail.from:no-reply@event-ticket-app.local}") String fromAddress) {
		this.mailSender = mailSender;
		this.fromAddress = fromAddress;
	}

	@Override
	public void sendStaffInvitation(String recipientEmail, String eventName, String invitationLink) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setTo(recipientEmail);
		message.setSubject("Staff invitation: " + eventName);
		message.setText("You have been invited to staff " + eventName + "\n\nAccept your invitation: " + invitationLink
				+ "\n\nThis invitation expires after 48 hours.");
		mailSender.send(message);
	}
}
