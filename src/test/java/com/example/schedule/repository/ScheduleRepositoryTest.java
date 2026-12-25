package com.example.schedule.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.schedule.entity.Schedule;

import jakarta.persistence.EntityManager;

@DataJpaTest
public class ScheduleRepositoryTest {

	@Autowired
	private ScheduleRepository scheduleRepository;

	@Autowired
	private EntityManager entityManager;

	@Test
	void save_ValidSchedule() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		Schedule result = scheduleRepository.saveAndFlush(schedule);

		assertNotNull(result.getId());

		entityManager.clear();

		Schedule found = scheduleRepository.findById(result.getId()).orElseThrow();

		assertEquals("Javaの勉強", found.getTitle());

	}

	@Test
	void save_NullTitle_ThrowsException() {

		Schedule schedule = new Schedule();

		schedule.setTitle(null);
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		assertThrows(DataIntegrityViolationException.class, () -> scheduleRepository.saveAndFlush(schedule));

	}

	@Test
	void save_TitleTooLong_ThrowsException() {

		Schedule schedule = new Schedule();

		schedule.setTitle("あ".repeat(101));
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		assertThrows(DataIntegrityViolationException.class, () -> scheduleRepository.saveAndFlush(schedule));

	}

	@Test
	void save_TitleMaxLength() {

		Schedule schedule = new Schedule();

		schedule.setTitle("あ".repeat(100));
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		Schedule result = scheduleRepository.saveAndFlush(schedule);

		assertNotNull(result.getId());
		assertEquals("あ".repeat(100), result.getTitle());

	}

	@Test
	void save_InvalidDateTime_ThrowsException() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaのテスト");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));

		assertThrows(DataIntegrityViolationException.class, () -> scheduleRepository.saveAndFlush(schedule));

	}

	@Test
	void save_SameDateTime_ThrowsException() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaのテスト");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));

		assertThrows(DataIntegrityViolationException.class, () -> scheduleRepository.saveAndFlush(schedule));

	}

	@Test
	void update_DirtyChecking() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaのテスト");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		scheduleRepository.saveAndFlush(schedule);

		schedule.setTitle("Pythonの勉強");

		entityManager.flush();
		entityManager.clear();

		Schedule found = scheduleRepository.findById(schedule.getId()).orElseThrow();

		assertEquals("Pythonの勉強", found.getTitle());

	}

	@Test
	void findSchedulesByDate_Valid() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonのテスト");
		schedule2.setContent("テスト");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 16, 14, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 16, 15, 0));

		scheduleRepository.saveAllAndFlush(List.of(schedule, schedule2));
		entityManager.clear();

		Page<Schedule> result = scheduleRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(
				LocalDateTime.of(2026, 12, 16, 0, 0), LocalDateTime.of(2026, 12, 15, 0, 0), PageRequest.of(0, 10));

		assertEquals(1, result.getNumberOfElements());
		assertEquals("Javaの勉強", result.getContent().get(0).getTitle());

	}

	@Test
	void findSchedulesByDate_Overlapping() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 14, 23, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 2, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonの勉強");
		schedule2.setContent("テスト");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 15, 23, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 16, 2, 0));

		Schedule schedule3 = new Schedule();

		schedule3.setTitle("SQLの勉強");
		schedule3.setContent("テスト");
		schedule3.setStartDateTime(LocalDateTime.of(2026, 12, 14, 10, 0));
		schedule3.setEndDateTime(LocalDateTime.of(2026, 12, 16, 12, 0));

		scheduleRepository.saveAllAndFlush(List.of(schedule, schedule2, schedule3));
		entityManager.clear();

		Page<Schedule> result = scheduleRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(
				LocalDateTime.of(2026, 12, 16, 0, 0), LocalDateTime.of(2026, 12, 15, 0, 0), PageRequest.of(0, 10));

		assertEquals(3, result.getNumberOfElements());

		List<String> titles = result.stream().map(Schedule::getTitle).toList();

		assertTrue(titles.contains("Javaの勉強"));
		assertTrue(titles.contains("Pythonの勉強"));
		assertTrue(titles.contains("SQLの勉強"));

	}

	@Test
	void findSchedulesByDate_Boundary() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 14, 23, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 0, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonの勉強");
		schedule2.setContent("テスト");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 16, 0, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 16, 1, 0));

		Schedule schedule3 = new Schedule();

		schedule3.setTitle("SQLの勉強");
		schedule3.setContent("テスト");
		schedule3.setStartDateTime(LocalDateTime.of(2026, 12, 15, 0, 0));
		schedule3.setEndDateTime(LocalDateTime.of(2026, 12, 16, 0, 0));

		scheduleRepository.saveAllAndFlush(List.of(schedule, schedule2, schedule3));
		entityManager.clear();

		Page<Schedule> result = scheduleRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(
				LocalDateTime.of(2026, 12, 16, 0, 0), LocalDateTime.of(2026, 12, 15, 0, 0), PageRequest.of(0, 10));

		assertEquals(1, result.getNumberOfElements());
		assertEquals("SQLの勉強", result.getContent().get(0).getTitle());

	}

	@Test
	void findSchedulesByDate_Empty() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 14, 0, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 0, 0));

		scheduleRepository.saveAndFlush(schedule);
		entityManager.clear();

		Page<Schedule> result = scheduleRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(
				LocalDateTime.of(2026, 12, 16, 0, 0), LocalDateTime.of(2026, 12, 15, 0, 0), PageRequest.of(0, 10));

		assertTrue(result.isEmpty());

	}

	@Test
	void findSchedulesByDate_Sorted() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 16, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonの勉強");
		schedule2.setContent("テスト");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 15, 10, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 15, 11, 0));

		Schedule schedule3 = new Schedule();

		schedule3.setTitle("SQLの勉強");
		schedule3.setContent("テスト");
		schedule3.setStartDateTime(LocalDateTime.of(2026, 12, 15, 10, 0));
		schedule3.setEndDateTime(LocalDateTime.of(2026, 12, 15, 12, 0));

		Schedule schedule4 = new Schedule();

		schedule4.setTitle("HTMLの勉強");
		schedule4.setContent("テスト");
		schedule4.setStartDateTime(LocalDateTime.of(2026, 12, 15, 13, 0));
		schedule4.setEndDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));

		scheduleRepository.saveAllAndFlush(List.of(schedule, schedule2, schedule3, schedule4));
		entityManager.clear();

		Page<Schedule> result = scheduleRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(
				LocalDateTime.of(2026, 12, 16, 0, 0), LocalDateTime.of(2026, 12, 15, 0, 0),
				PageRequest.of(0, 10, Sort.by("startDateTime", "id").ascending()));

		assertEquals(4, result.getNumberOfElements());

		List<String> titles = result.stream().map(Schedule::getTitle).toList();

		assertEquals(List.of("Pythonの勉強", "SQLの勉強", "HTMLの勉強", "Javaの勉強"), titles);

	}

	@Test
	void findSchedulesByDate_Pagination() {

		Schedule schedule = new Schedule();

		schedule.setTitle("Javaの勉強");
		schedule.setContent("テスト");
		schedule.setStartDateTime(LocalDateTime.of(2026, 12, 15, 15, 0));
		schedule.setEndDateTime(LocalDateTime.of(2026, 12, 15, 16, 0));

		Schedule schedule2 = new Schedule();

		schedule2.setTitle("Pythonの勉強");
		schedule2.setContent("テスト");
		schedule2.setStartDateTime(LocalDateTime.of(2026, 12, 15, 10, 0));
		schedule2.setEndDateTime(LocalDateTime.of(2026, 12, 15, 11, 0));

		Schedule schedule3 = new Schedule();

		schedule3.setTitle("SQLの勉強");
		schedule3.setContent("テスト");
		schedule3.setStartDateTime(LocalDateTime.of(2026, 12, 15, 10, 0));
		schedule3.setEndDateTime(LocalDateTime.of(2026, 12, 15, 12, 0));

		Schedule schedule4 = new Schedule();

		schedule4.setTitle("HTMLの勉強");
		schedule4.setContent("テスト");
		schedule4.setStartDateTime(LocalDateTime.of(2026, 12, 15, 13, 0));
		schedule4.setEndDateTime(LocalDateTime.of(2026, 12, 15, 14, 0));

		scheduleRepository.saveAllAndFlush(List.of(schedule, schedule2, schedule3, schedule4));
		entityManager.clear();

		Page<Schedule> result = scheduleRepository.findByStartDateTimeBeforeAndEndDateTimeAfter(
				LocalDateTime.of(2026, 12, 16, 0, 0), LocalDateTime.of(2026, 12, 15, 0, 0),
				PageRequest.of(1, 3, Sort.by("startDateTime", "id").ascending()));

		assertEquals(4, result.getTotalElements());
		assertEquals(2, result.getTotalPages());
		assertEquals(1, result.getNumber());
		assertEquals(3, result.getSize());
		assertEquals(1, result.getNumberOfElements());
		assertFalse(result.hasNext());
		assertEquals("Javaの勉強", result.getContent().get(0).getTitle());

	}

}
