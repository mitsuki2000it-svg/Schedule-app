package com.example.schedule.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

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
	public Page<ScheduleResponse> getSchedules(@RequestParam(required = false) LocalDate date,
			@RequestParam(defaultValue = "0") @Min(value = 0, message = "ページ番号は0以上で指定してください") int page,
			@RequestParam(defaultValue = "10") @Min(value = 1, message = "取得件数は1以上で指定してください") @Max(value = 100, message = "取得件数は100以下で指定してください") int size) {

		if (date == null) {
			return scheduleService.getAllSchedules(page, size);
		}

		return scheduleService.getSchedulesByDate(date, page, size);

	}

	@DeleteMapping("/schedules/{id}")
	public void deleteSchedule(@PathVariable Long id) {
		scheduleService.deleteSchedule(id);
	}

}
