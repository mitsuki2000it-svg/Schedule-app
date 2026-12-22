package com.example.schedule.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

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
	

}
