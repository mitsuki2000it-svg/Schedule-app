package com.example.schedule.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.schedule.entity.Schedule;
import com.example.schedule.service.ScheduleService;

@RestController
public class ScheduleController {

	private final ScheduleService scheduleService;

	public ScheduleController(ScheduleService scheduleService) {
		this.scheduleService = scheduleService;

	}

	@PostMapping("/schedules")
	public Schedule createSchedule(@RequestBody Schedule schedule) {

		return scheduleService.createSchedule(schedule);
	}

	@PutMapping("/schedules/{id}")
	public Schedule updatedSchedule(@PathVariable Long id, @RequestBody Schedule updateSchedule) {
		return scheduleService.updatedSchedule(id, updateSchedule);
	}

	@GetMapping("/schedules")
	public List<Schedule> getAllSchedules() {

		return scheduleService.getAllSchedules();
	}

	@GetMapping("/schedules/{id}")
	public Schedule getScheduleById(@PathVariable Long id) {
		return scheduleService.getScheduleById(id);
	}

	@DeleteMapping("/schedules/{id}")
	public void deleteSchedule(@PathVariable Long id) {

		scheduleService.deleteSchedule(id);
	}

}
