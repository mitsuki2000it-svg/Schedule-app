package com.example.schedule.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.schedule.dto.ScheduleRequest;
import com.example.schedule.dto.ScheduleResponse;
import com.example.schedule.entity.Schedule;
import com.example.schedule.exception.ScheduleNotFoundException;
import com.example.schedule.repository.ScheduleRepository;

@Service
public class ScheduleService {

	private final ScheduleRepository scheduleRepository;

	private static final Sort DEFAULT_SORT = Sort.by(Schedule::getStartDateTime, Schedule::getId).ascending();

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

		Schedule schedule = request.toEntity();

		validateDateTime(schedule.getStartDateTime(), schedule.getEndDateTime());

		return ScheduleResponse.from(scheduleRepository.save(schedule));

	}

	public Page<ScheduleResponse> getAllSchedules(int page, int size) {

		Pageable pageable = PageRequest.of(page, size, DEFAULT_SORT);

		Page<Schedule> schedules = scheduleRepository.findAll(pageable);
		
		return schedules.map(ScheduleResponse::from);

	}

	public ScheduleResponse getScheduleById(Long id) {
		Schedule schedule = scheduleRepository.findById(id)
				.orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		return ScheduleResponse.from(schedule);
	}

	public Page<ScheduleResponse> getSchedulesByDate(LocalDate date, int page, int size) {

		LocalDateTime dayStart = date.atStartOfDay();
		LocalDateTime dayEnd = date.atStartOfDay().plusDays(1);

		Pageable pageable = PageRequest.of(page, size, DEFAULT_SORT);

		Page<Schedule> schedules = scheduleRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(dayEnd, dayStart,
				pageable);

		return schedules.map(ScheduleResponse::from);
	}

	public ScheduleResponse updatedSchedule(Long id, ScheduleRequest updateRequest) {

		Schedule schedule = scheduleRepository.findById(id)
				.orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		validateDateTime(updateRequest.getStartDateTime(), updateRequest.getEndDateTime());

		schedule.setTitle(updateRequest.getTitle());
		schedule.setContent(updateRequest.getContent());
		schedule.setStartDateTime(updateRequest.getStartDateTime());
		schedule.setEndDateTime(updateRequest.getEndDateTime());

		return ScheduleResponse.from(scheduleRepository.save(schedule));
	}

	public void deleteSchedule(Long id) {
		scheduleRepository.findById(id).orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		scheduleRepository.deleteById(id);
	}

}
