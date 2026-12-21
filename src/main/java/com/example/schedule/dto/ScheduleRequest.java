package com.example.schedule.dto;

import java.time.LocalDateTime;

import com.example.schedule.entity.Schedule;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ScheduleRequest {

	@NotBlank(message = "タイトルは必須です")
	@Size(max = 100, message = "タイトルは100文字以内で入力してください")
	private String title;

	@Size(max = 500, message = "内容は500文字以内で入力してください")
	private String content;

	@NotNull(message = "開始日時は必須です")
	private LocalDateTime startDateTime;
	
	@NotNull(message = "終了日時は必須です")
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
