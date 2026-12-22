package com.example.schedule.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.schedule.dto.ScheduleRequest;
import com.example.schedule.dto.ScheduleResponse;
import com.example.schedule.service.ScheduleService;

import jakarta.validation.Valid;

@RestController
public class ScheduleController {

	private final ScheduleService scheduleService;

	public ScheduleController(ScheduleService scheduleService) {
		this.scheduleService = scheduleService;

	}

	@PostMapping("/schedules")
	public ScheduleResponse createSchedule(@Valid @RequestBody ScheduleRequest schedule) {
		return scheduleService.createSchedule(schedule);
	}

	@PutMapping("/schedules/{id}")
	public ScheduleResponse updatedSchedule(@PathVariable Long id, @Valid @RequestBody ScheduleRequest updateSchedule) {
		return scheduleService.updatedSchedule(id, updateSchedule);
	}

	@GetMapping("/schedules/{id}")
	public ScheduleResponse getScheduleById(@PathVariable Long id) {
		return scheduleService.getScheduleById(id);
	}

	@GetMapping("/schedules")
	public List<ScheduleResponse> getSchedules(@RequestParam(required = false) LocalDate date) {

		if (date == null) {
			return scheduleService.getAllSchedules();
		}

		return scheduleService.getSchedulesByDate(date);

	}

	@DeleteMapping("/schedules/{id}")
	public void deleteSchedule(@PathVariable Long id) {
		scheduleService.deleteSchedule(id);
	}

}
