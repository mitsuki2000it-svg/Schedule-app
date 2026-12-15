package com.example.schedule.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.schedule.entity.Schedule;
import com.example.schedule.exception.ScheduleNotFoundException;
import com.example.schedule.repository.ScheduleRepository;

@Service
public class ScheduleService {

	private final ScheduleRepository scheduleRepository;

	public ScheduleService(ScheduleRepository scheduleRepository) {
		this.scheduleRepository = scheduleRepository;
	}

	private void validateDateTime(Schedule schedule) {
		if (schedule.getStartDateTime() == null || schedule.getEndDateTime() == null) {
			throw new IllegalArgumentException("開始日時と終了日時は必須です");
		}
		if (!schedule.getEndDateTime().isAfter(schedule.getStartDateTime())) {
			throw new IllegalArgumentException("日時が不正です");
		}
	}

	public Schedule createSchedule(Schedule schedule) {

		validateDateTime(schedule);

		return scheduleRepository.save(schedule);

	}

	public List<Schedule> getAllSchedules() {
		return scheduleRepository.findAll();
	}

	public Schedule getScheduleById(Long id) {
		return scheduleRepository.findById(id).orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));
	}

	public Schedule updatedSchedule(Long id, Schedule updateSchedule) {

		Schedule schedule = scheduleRepository.findById(id)
				.orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		validateDateTime(updateSchedule);

		schedule.setTitle(updateSchedule.getTitle());
		schedule.setContent(updateSchedule.getContent());
		schedule.setStartDateTime(updateSchedule.getStartDateTime());
		schedule.setEndDateTime(updateSchedule.getEndDateTime());

		return scheduleRepository.save(schedule);
	}

	public void deleteSchedule(Long id) {
		scheduleRepository.findById(id).orElseThrow(() -> new ScheduleNotFoundException("予定が存在しません"));

		scheduleRepository.deleteById(id);
	}
}
