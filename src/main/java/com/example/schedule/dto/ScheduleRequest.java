package com.example.schedule.dto;

import java.time.LocalDateTime;

import com.example.schedule.entity.Schedule;

public class ScheduleRequest {

	private String title;

	private String content;

	private LocalDateTime startDateTime;

	private LocalDateTime endDateTime;

	public Schedule toEntity() {
		Schedule schedule = new Schedule();

		schedule.setTitle(title);
		schedule.setContent(content);
		schedule.setStartDateTime(startDateTime);
		schedule.setEndDateTime(endDateTime);

		return schedule;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public LocalDateTime getStartDateTime() {
		return startDateTime;
	}

	public void setStartDateTime(LocalDateTime startDateTime) {
		this.startDateTime = startDateTime;
	}

	public LocalDateTime getEndDateTime() {
		return endDateTime;
	}

	public void setEndDateTime(LocalDateTime endDateTime) {
		this.endDateTime = endDateTime;
	}

}
