package com.example.schedule.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.example.schedule.entity.Schedule;
import com.example.schedule.repository.ScheduleRepository;

public class ScheduleServiceTest {

	@Test
	public void createSchedule_InvalidDate_ThrowsException() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 15, 0);
		LocalDateTime dateTime2 = LocalDateTime.of(2026, 12, 15, 14, 0);

		schedule.setStartDateTime(dateTime);
		schedule.setEndDateTime(dateTime2);

		assertThrows(IllegalArgumentException.class, () -> service.createSchedule(schedule));

		Mockito.verify(mockRepository, Mockito.never()).save(schedule);

	}

	@Test
	public void createSchedule_ValidDate() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 14, 0);
		LocalDateTime dateTime2 = LocalDateTime.of(2026, 12, 15, 15, 0);

		schedule.setStartDateTime(dateTime);
		schedule.setEndDateTime(dateTime2);

		Mockito.when(mockRepository.save(schedule)).thenReturn(schedule);

		Schedule result = service.createSchedule(schedule);

		assertEquals(schedule, result);

		Mockito.verify(mockRepository, Mockito.times(1)).save(schedule);
	}

	@Test
	public void createSchedule_SameDateTime_ThrowsException() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 14, 0);
		LocalDateTime dateTime2 = LocalDateTime.of(2026, 12, 15, 14, 0);

		schedule.setStartDateTime(dateTime);
		schedule.setEndDateTime(dateTime2);

		assertThrows(IllegalArgumentException.class, () -> service.createSchedule(schedule));

		Mockito.verify(mockRepository, Mockito.never()).save(schedule);
	}

	@Test
	public void createSchedule_NullStartDateTime_ThrowsException() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 15, 0);

		schedule.setStartDateTime(null);
		schedule.setEndDateTime(dateTime);

		assertThrows(IllegalArgumentException.class, () -> service.createSchedule(schedule));

		Mockito.verify(mockRepository, Mockito.never()).save(schedule);

	}

	@Test
	public void createSchedule_NullEndDateTime_ThrowsException() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 14, 0);

		schedule.setStartDateTime(dateTime);
		schedule.setEndDateTime(null);

		assertThrows(IllegalArgumentException.class, () -> service.createSchedule(schedule));

		Mockito.verify(mockRepository, Mockito.never()).save(schedule);
	}
}
