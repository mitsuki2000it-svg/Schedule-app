package com.example.schedule.dto;

import java.time.LocalDateTime;

import com.example.schedule.entity.Schedule;

public class ScheduleResponse {

	private final Long id;

	private final String title;

	private final String content;

	private final LocalDateTime startDateTime;

	private final LocalDateTime endDateTime;

	public ScheduleResponse(Long id, String title, String content, LocalDateTime startDateTime,
			LocalDateTime endDateTime) {
		this.id = id;
		this.title = title;
		this.content = content;
		this.startDateTime = startDateTime;
		this.endDateTime = endDateTime;
	}

	public static ScheduleResponse from(Schedule schedule) {
		return new ScheduleResponse(schedule.getId(), schedule.getTitle(), schedule.getContent(),
				schedule.getStartDateTime(), schedule.getEndDateTime());
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getContent() {
		return content;
	}

	public LocalDateTime getStartDateTime() {
		return startDateTime;
	}

	public LocalDateTime getEndDateTime() {
		return endDateTime;
	}

}
