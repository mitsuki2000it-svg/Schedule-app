package com.example.schedule.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.schedule.entity.Schedule;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

	Page<Schedule> findByStartDateTimeBeforeAndEndDateTimeAfter(LocalDateTime dayEnd, LocalDateTime dayStart,
			Pageable pageable);

}
