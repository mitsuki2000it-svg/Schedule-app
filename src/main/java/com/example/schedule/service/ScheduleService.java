package com.example.schedule.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.schedule.dto.ScheduleRequest;
import com.example.schedule.dto.ScheduleResponse;
import com.example.schedule.entity.Schedule;
import com.example.schedule.exception.ScheduleNotFoundException;
import com.example.schedule.repository.ScheduleRepository;

@Service
public class ScheduleService {

	private final ScheduleRepository scheduleRepository;

	public ScheduleService(ScheduleRepository scheduleRepository) {
		this.scheduleRepository = scheduleRepository;
	}

	private void validateDateTime(LocalDateTime startDateTime, LocalDateTime endDateTime) {
		if (startDateTime == null || endDateTime == null) {
			throw new IllegalArgumentException("開始日時と終了日時は必須です");
		}
		if (!endDateTime.isAfter(startDateTime)) {
			throw new IllegalArgumentException("日時が不正です");
		}
	}

	public ScheduleResponse createSchedule(ScheduleRequest request) {

		Schedule schedule = toEntity(request);

		validateDateTime(schedule.getStartDateTime(), schedule.getEndDateTime());

		return toResponse(scheduleRepository.save(schedule));

	}

	public List<ScheduleResponse> getAllSchedules() {
		return scheduleRepository.findAll().stream().map(this::toResponse).toList();
	}

	public ScheduleResponse getScheduleById(Long id) {
		Schedule schedule = scheduleRepository.findById(id)
				.orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		return toResponse(schedule);
	}

	public ScheduleResponse updatedSchedule(Long id, ScheduleRequest updateRequest) {

		Schedule schedule = scheduleRepository.findById(id)
				.orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		validateDateTime(updateRequest.getStartDateTime(), updateRequest.getEndDateTime());

		schedule.setTitle(updateRequest.getTitle());
		schedule.setContent(updateRequest.getContent());
		schedule.setStartDateTime(updateRequest.getStartDateTime());
		schedule.setEndDateTime(updateRequest.getEndDateTime());

		return toResponse(scheduleRepository.save(schedule));
	}

	public void deleteSchedule(Long id) {
		scheduleRepository.findById(id).orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		scheduleRepository.deleteById(id);
	}

	private ScheduleResponse toResponse(Schedule schedule) {
		return new ScheduleResponse(schedule.getId(), schedule.getTitle(), schedule.getContent(),
				schedule.getStartDateTime(), schedule.getEndDateTime());
	}

	private Schedule toEntity(ScheduleRequest request) {

		Schedule schedule = new Schedule();

		schedule.setTitle(request.getTitle());
		schedule.setContent(request.getContent());
		schedule.setStartDateTime(request.getStartDateTime());
		schedule.setEndDateTime(request.getEndDateTime());

		return schedule;
	}
}
