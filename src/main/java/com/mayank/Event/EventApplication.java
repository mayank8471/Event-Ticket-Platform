package com.mayank.Event;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EventApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventApplication.class, args);
        System.out.println("Java TimeZone: " +
                java.util.TimeZone.getDefault().getID());
	}


}
