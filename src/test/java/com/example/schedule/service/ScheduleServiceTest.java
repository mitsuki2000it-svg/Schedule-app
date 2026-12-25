package com.example.schedule.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.example.schedule.dto.ScheduleRequest;
import com.example.schedule.dto.ScheduleResponse;
import com.example.schedule.entity.Schedule;
import com.example.schedule.exception.ScheduleNotFoundException;
import com.example.schedule.repository.ScheduleRepository;

public class ScheduleServiceTest {

	private ScheduleRepository mockRepository;
	private ScheduleService service;
	private static final Sort EXPECTED_SORT = Sort.by("startDateTime", "id").ascending();

	@BeforeEach
	void setUp() {
		mockRepository = Mockito.mock(ScheduleRepository.class);
		service = new ScheduleService(mockRepository);
	}

	@Test
	void createSchedule_InvalidDate_ThrowsException() {

		ScheduleRequest request = new ScheduleRequest();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 15, 0);
		LocalDateTime dateTime2 = LocalDateTime.of(2026, 12, 15, 14, 0);

		request.setStartDateTime(dateTime);
		request.setEndDateTime(dateTime2);

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> service.createSchedule(request));

		assertEquals("日時が不正です", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any(Schedule.class));

	}

	@Test
	void createSchedule_ValidDate() {

		ScheduleRequest request = new ScheduleRequest();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 14, 0);
		LocalDateTime dateTime2 = LocalDateTime.of(2026, 12, 15, 15, 0);

		request.setTitle("Javaの勉強");
		request.setContent("正常系テスト");
		request.setStartDateTime(dateTime);
		request.setEndDateTime(dateTime2);

		Mockito.when(mockRepository.save(Mockito.any(Schedule.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		ScheduleResponse result = service.createSchedule(request);

		assertEquals(request.getTitle(), result.getTitle());
		assertEquals(request.getContent(), result.getContent());
		assertEquals(request.getStartDateTime(), result.getStartDateTime());
		assertEquals(request.getEndDateTime(), result.getEndDateTime());

		ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);

		Mockito.verify(mockRepository, Mockito.times(1)).save(captor.capture());

		Schedule captured = captor.getValue();

		assertEquals(request.getTitle(), captured.getTitle());
		assertEquals(request.getContent(), captured.getContent());
		assertEquals(request.getStartDateTime(), captured.getStartDateTime());
		assertEquals(request.getEndDateTime(), captured.getEndDateTime());

	}

	@Test
	void createSchedule_SameDateTime_ThrowsException() {

		ScheduleRequest request = new ScheduleRequest();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 14, 0);
		LocalDateTime dateTime2 = LocalDateTime.of(2026, 12, 15, 14, 0);

		request.setStartDateTime(dateTime);
		request.setEndDateTime(dateTime2);

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> service.createSchedule(request));

		assertEquals("日時が不正です", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any(Schedule.class));
	}

	@Test
	void createSchedule_NullStartDateTime_ThrowsException() {

		ScheduleRequest request = new ScheduleRequest();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 15, 0);

		request.setStartDateTime(null);
		request.setEndDateTime(dateTime);

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> service.createSchedule(request));

		assertEquals("開始日時と終了日時は必須です", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any(Schedule.class));

	}

	@Test
	void createSchedule_NullEndDateTime_ThrowsException() {

		ScheduleRequest request = new ScheduleRequest();

		LocalDateTime dateTime = LocalDateTime.of(2026, 12, 15, 14, 0);

		request.setStartDateTime(dateTime);
		request.setEndDateTime(null);

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> service.createSchedule(request));

		assertEquals("開始日時と終了日時は必須です", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any(Schedule.class));
	}

	@Test
	void updateSchedule_Valid() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テストの勉強");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 12, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 12, 15, 0));

		ScheduleRequest updateRequest = new ScheduleRequest();

		updateRequest.setTitle("Pythonの勉強");
		updateRequest.setContent("基礎の勉強");
		updateRequest.setStartDateTime(LocalDateTime.of(2026, 12, 14, 14, 0));
		updateRequest.setEndDateTime(LocalDateTime.of(2026, 12, 14, 15, 0));

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		Mockito.when(mockRepository.save(schedule)).thenReturn(schedule);

		ScheduleResponse result = service.updatedSchedule(1L, updateRequest);

		assertEquals(updateRequest.getTitle(), result.getTitle());
		assertEquals(updateRequest.getContent(), result.getContent());
		assertEquals(updateRequest.getStartDateTime(), result.getStartDateTime());
		assertEquals(updateRequest.getEndDateTime(), result.getEndDateTime());

		Mockito.verify(mockRepository, Mockito.times(1)).save(schedule);

	}

	@Test
	void updateSchedule_Invalid_ThrowsException() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テストの勉強");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 12, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 12, 15, 0));

		ScheduleRequest updateRequest = new ScheduleRequest();

		updateRequest.setTitle("Pythonの勉強");
		updateRequest.setContent("基礎の勉強");
		updateRequest.setStartDateTime(LocalDateTime.of(2026, 12, 14, 15, 0));
		updateRequest.setEndDateTime(LocalDateTime.of(2026, 12, 14, 14, 0));

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> service.updatedSchedule(1L, updateRequest));

		assertEquals("日時が不正です", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any());
	}

	@Test
	void updateSchedule_NotFound_ThrowsException() {

		ScheduleRequest updateRequest = new ScheduleRequest();

		updateRequest.setTitle("Javaの勉強");
		updateRequest.setContent("テストの勉強");
		updateRequest.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		updateRequest.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.empty());

		ScheduleNotFoundException e = assertThrows(ScheduleNotFoundException.class,
				() -> service.updatedSchedule(1L, updateRequest));

		assertEquals("予定が存在しません", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).save(Mockito.any());
	}

	@Test
	public void deleteSchedule_NotFound_ThrowsException() {

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.empty());

		ScheduleNotFoundException e = assertThrows(ScheduleNotFoundException.class, () -> service.deleteSchedule(1L));

		assertEquals("予定が存在しません", e.getMessage());

		Mockito.verify(mockRepository, Mockito.never()).deleteById(Mockito.any());
	}

	@Test
	void deleteSchedule_Valid() {

		Schedule schedule = new Schedule();

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		service.deleteSchedule(1L);

		Mockito.verify(mockRepository, Mockito.times(1)).deleteById(1L);
	}

	@Test
	void getScheduleById_Valid() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テストの勉強");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.of(schedule));

		ScheduleResponse result = service.getScheduleById(1L);

		assertEquals(schedule.getTitle(), result.getTitle());
		assertEquals(schedule.getContent(), result.getContent());
		assertEquals(schedule.getStartDateTime(), result.getStartDateTime());
		assertEquals(schedule.getEndDateTime(), result.getEndDateTime());

		Mockito.verify(mockRepository, Mockito.times(1)).findById(1L);

	}

	@Test
	void getScheduleById_NotFound_ThrowsException() {

		Mockito.when(mockRepository.findById(1L)).thenReturn(Optional.empty());

		ScheduleNotFoundException e = assertThrows(ScheduleNotFoundException.class, () -> service.getScheduleById(1L));

		assertEquals("予定が存在しません", e.getMessage());

		Mockito.verify(mockRepository, Mockito.times(1)).findById(1L);
	}

	@Test
	void getAllSchedules_Valid() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テストの勉強");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonの勉強");
		schedule2.setContent("基礎の勉強");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 16, 14, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 16, 15, 0));

		Pageable pageable = PageRequest.of(0, 10, EXPECTED_SORT);

		Page<Schedule> schedules = new PageImpl<>(List.of(schedule, schedule2), pageable, 2);

		Mockito.when(mockRepository.findAll(pageable)).thenReturn(schedules);

		Page<ScheduleResponse> result = service.getAllSchedules(0, 10);

		assertEquals(2, result.getNumberOfElements());
		assertEquals("Javaの勉強", result.getContent().get(0).getTitle());
		assertEquals("Pythonの勉強", result.getContent().get(1).getTitle());

		Mockito.verify(mockRepository).findAll(pageable);

	}

	@Test
	void getAllSchedules_Empty() {

		Pageable pageable = PageRequest.of(0, 10, EXPECTED_SORT);

		Mockito.when(mockRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

		Page<ScheduleResponse> result = service.getAllSchedules(0, 10);

		assertTrue(result.isEmpty());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getTotalPages());
		assertFalse(result.hasNext());

		Mockito.verify(mockRepository).findAll(pageable);
	}

	@Test
	void getSchedulesByDate_Valid() {

		LocalDate date = LocalDate.of(2026, 12, 15);

		LocalDateTime dayStart = LocalDateTime.of(2026, 12, 15, 0, 0);
		LocalDateTime dayEnd = LocalDateTime.of(2026, 12, 16, 0, 0);

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テストの勉強");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		Pageable pageable = PageRequest.of(0, 10, EXPECTED_SORT);

		Page<Schedule> page = new PageImpl<>(List.of(schedule), pageable, 1);

		Mockito.when(mockRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(dayEnd, dayStart, pageable))
				.thenReturn(page);

		Page<ScheduleResponse> result = service.getSchedulesByDate(date, 0, 10);

		assertEquals(1, result.getNumberOfElements());
		assertEquals("Javaの勉強", result.getContent().get(0).getTitle());
		assertEquals("テストの勉強", result.getContent().get(0).getContent());
		assertEquals(LocalDateTime.of(2026, 12, 15, 14, 0), result.getContent().get(0).getStartDateTime());
		assertEquals(LocalDateTime.of(2026, 12, 15, 15, 0), result.getContent().get(0).getEndDateTime());

		Mockito.verify(mockRepository).findByStartDateTimeBeforeAndEndDateTimeAfter(dayEnd, dayStart, pageable);

	}

	@Test
	void getSchedulesByDate_Empty() {

		LocalDate date = LocalDate.of(2026, 12, 15);

		LocalDateTime dayStart = LocalDateTime.of(2026, 12, 15, 0, 0);
		LocalDateTime dayEnd = LocalDateTime.of(2026, 12, 16, 0, 0);
		
		Pageable pageable = PageRequest.of(0, 10, EXPECTED_SORT);

		Mockito.when(mockRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(dayEnd, dayStart, pageable))
				.thenReturn(Page.empty(pageable));

		Page<ScheduleResponse> result = service.getSchedulesByDate(date, 0, 10);

		assertTrue(result.isEmpty());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getTotalPages());
		assertEquals(10, result.getSize());
		assertFalse(result.hasNext());

		Mockito.verify(mockRepository).findByStartDateTimeBeforeAndEndDateTimeAfter(dayEnd, dayStart, pageable);

	}

}
