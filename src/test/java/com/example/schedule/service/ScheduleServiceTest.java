package com.example.schedule.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.example.schedule.entity.Schedule;
import com.example.schedule.exception.ScheduleNotFoundException;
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

	@Test
	public void updateSchedule_Valid() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テストの勉強");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 12, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 12, 15, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonの勉強");
		schedule2.setContent("基礎の勉強");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 14, 14, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 14, 15, 0));

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		Mockito.when(mockRepository.save(schedule)).thenReturn(schedule);

		Schedule result = service.updatedSchedule(1L, schedule2);

		assertEquals(schedule2.getTitle(), result.getTitle());
		assertEquals(schedule2.getContent(), result.getContent());
		assertEquals(schedule2.getStartDateTime(), result.getStartDateTime());
		assertEquals(schedule2.getEndDateTime(), result.getEndDateTime());

		Mockito.verify(mockRepository, Mockito.times(1)).save(schedule);

	}

	@Test
	public void updateSchedule_Invalid_ThrowsException() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テストの勉強");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 12, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 12, 15, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonの勉強");
		schedule2.setContent("基礎の勉強");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 14, 15, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 14, 14, 0));

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> service.updatedSchedule(1L, schedule2));

		assertEquals("日時が不正です", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any());
	}

	@Test
	public void updateSchedule_NotFound_ThrowsException() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.empty());

		ScheduleNotFoundException e = assertThrows(ScheduleNotFoundException.class,
				() -> service.updatedSchedule(1L, null));

		assertEquals("予定が存在しません", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any());
	}

	@Test
	public void deleteSchedule_NotFound_ThrowsException() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.empty());

		ScheduleNotFoundException e = assertThrows(ScheduleNotFoundException.class, () -> service.deleteSchedule(1L));

		assertEquals("予定が存在しません", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).deleteById(Mockito.any());
	}

	@Test
	public void deleteSchedule_Valid() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		service.deleteSchedule(1L);

		Mockito.verify(mockRepository, Mockito.times(1)).deleteById(1L);
	}

	@Test
	public void getScheduleById_Valid() {

		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Schedule schedule = new Schedule();

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		Schedule result = service.getScheduleById(1L);

		assertEquals(schedule, result);

		Mockito.verify(mockRepository, Mockito.times(1)).findById(1L);

	}

	@Test
	public void getScheduleById_NotFound_ThrowsException() {
		ScheduleRepository mockRepository = Mockito.mock(ScheduleRepository.class);

		ScheduleService service = new ScheduleService(mockRepository);

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.empty());

		ScheduleNotFoundException e = assertThrows(ScheduleNotFoundException.class, () -> service.getScheduleById(1L));

		assertEquals("予定が存在しません", e.getMessage());
		
		Mockito.verify(mockRepository, Mockito.times(1)).findById(1L);
	}

}
