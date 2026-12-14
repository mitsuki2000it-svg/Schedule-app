package com.example.schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.schedule.entity.Schedule;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
	

}
