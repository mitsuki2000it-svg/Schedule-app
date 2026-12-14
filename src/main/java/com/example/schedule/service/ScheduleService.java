package com.example.schedule.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.schedule.entity.Schedule;
import com.example.schedule.repository.ScheduleRepository;

@Service
public class ScheduleService {

	private final ScheduleRepository scheduleRepository;

	public ScheduleService(ScheduleRepository scheduleRepository) {
		this.scheduleRepository = scheduleRepository;
	}

	public Schedule createSchedule(Schedule schedule) {

		if (schedule.getStartDateTime() == null || schedule.getEndDateTime() == null) {
			throw new IllegalArgumentException("開始日時と終了日時は必須です");
		}

		if (!schedule.getEndDateTime().isAfter(schedule.getStartDateTime())) {
			throw new IllegalArgumentException("日時が不正です");
		}

		return scheduleRepository.save(schedule);

	}

	public List<Schedule> getAllSchedules() {

		List<Schedule> schedules = scheduleRepository.findAll();

		return schedules;

	}

	public Schedule updatedSchedule(Long id, Schedule updateSchedule) {

		Schedule schedule = scheduleRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("予定が存在しません"));

		schedule.setTitle(updateSchedule.getTitle());
		schedule.setContent(updateSchedule.getContent());

		return scheduleRepository.save(schedule);
	}

	public void deleteSchedule(Long id) {
		scheduleRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "予定が見つかりませんでした"));

		scheduleRepository.deleteById(id);
	}
}
