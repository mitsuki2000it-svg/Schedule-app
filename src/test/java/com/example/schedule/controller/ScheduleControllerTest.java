package com.example.schedule.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.schedule.dto.ScheduleRequest;
import com.example.schedule.dto.ScheduleResponse;
import com.example.schedule.exception.ScheduleNotFoundException;
import com.example.schedule.service.ScheduleService;

@WebMvcTest(ScheduleController.class)
public class ScheduleControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ScheduleService scheduleService;

	@Test
	void getScheduleById_Valid() throws Exception {

		ScheduleResponse response = new ScheduleResponse(1L, "Javaの勉強", "テスト", LocalDateTime.of(2026, 12, 15, 14, 0),
				LocalDateTime.of(2026, 12, 15, 14, 0));

		Mockito.when(scheduleService.getScheduleById(1L)).thenReturn(response);

		mockMvc.perform(get("/schedules/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("Javaの勉強")).andExpect(jsonPath("$.content").value("テスト"));

		Mockito.verify(scheduleService).getScheduleById(1L);

	}

	@Test
	void getScheduleById_NotFound() throws Exception {

		Mockito.when(scheduleService.getScheduleById(1L)).thenThrow(new ScheduleNotFoundException("予定が存在しません"));

		mockMvc.perform(get("/schedules/1")).andExpect(status().isNotFound()).andExpect(content().string("予定が存在しません"));

		Mockito.verify(scheduleService).getScheduleById(1L);

	}

	@Test
	void getAllSchedules_Valid() throws Exception {

		ScheduleResponse response1 = new ScheduleResponse(1L, "Javaの勉強", "テスト", LocalDateTime.of(2026, 12, 15, 14, 0),
				LocalDateTime.of(2026, 12, 15, 15, 0));

		ScheduleResponse response2 = new ScheduleResponse(2L, "Pythonの勉強", "テスト", LocalDateTime.of(2026, 12, 15, 14, 0),
				LocalDateTime.of(2026, 12, 15, 15, 0));

		Mockito.when(scheduleService.getAllSchedules()).thenReturn(List.of(response1, response2));

		mockMvc.perform(get("/schedules")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].title").value("Javaの勉強"))
				.andExpect(jsonPath("$[1].title").value("Pythonの勉強"));

		Mockito.verify(scheduleService).getAllSchedules();
		Mockito.verify(scheduleService, Mockito.never()).getSchedulesByDate(Mockito.any());
	}

	@Test
	void getAllSchedules_Empty() throws Exception {

		Mockito.when(scheduleService.getAllSchedules()).thenReturn(List.of());

		mockMvc.perform(get("/schedules")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));

		Mockito.verify(scheduleService).getAllSchedules();
		Mockito.verify(scheduleService, Mockito.never()).getSchedulesByDate(Mockito.any());
	}

	@Test
	void getSchedulesBydate_Valid() throws Exception {
		ScheduleResponse response = new ScheduleResponse(1L, "Javaの勉強", "テスト", LocalDateTime.of(2026, 12, 15, 14, 0),
				LocalDateTime.of(2026, 12, 15, 15, 0));
		
		LocalDate date = LocalDate.of(2026, 12, 15);

		Mockito.when(scheduleService.getSchedulesByDate(date)).thenReturn(List.of(response));

		mockMvc.perform(get("/schedules").param("date", "2026-12-15")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].title").value("Javaの勉強"));

		Mockito.verify(scheduleService).getSchedulesByDate(date);
		Mockito.verify(scheduleService, Mockito.never()).getAllSchedules();

	}
	
	@Test
	void getSchedulesByDate_InvalidFormat() throws Exception {
		
		mockMvc.perform(get("/schedules").param("date", "abc")).andExpect(status().isBadRequest());
		
		Mockito.verifyNoInteractions(scheduleService);
		
	}

	@Test
	void createSchedule_Valid() throws Exception {

		ScheduleResponse response = new ScheduleResponse(1L, "Javaの勉強", "テスト", LocalDateTime.of(2026, 12, 15, 14, 0),
				LocalDateTime.of(2026, 12, 15, 15, 0));

		String json = """
				{
				    "title": "Javaの勉強",
				    "content": "テスト",
				    "startDateTime": "2026-12-15T14:00:00",
				    "endDateTime": "2026-12-15T15:00:00"
				}
				""";

		Mockito.when(scheduleService.createSchedule(Mockito.any(ScheduleRequest.class))).thenReturn(response);

		mockMvc.perform(post("/schedules").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("Javaの勉強")).andExpect(jsonPath("$.content").value("テスト"));

		Mockito.verify(scheduleService).createSchedule(Mockito.any(ScheduleRequest.class));

	}

	@Test
	void createSchedule_BlankTitle() throws Exception {

		String json = """
				{
				    "title": "",
				    "content": "テスト",
				    "startDateTime": "2026-12-15T14:00:00",
				    "endDateTime": "2026-12-15T15:00:00"
				}
				""";

		mockMvc.perform(post("/schedules").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("タイトルは必須です"));

		Mockito.verify(scheduleService, Mockito.never()).createSchedule(Mockito.any(ScheduleRequest.class));

	}

	@Test
	void createSchedule_InvalidDateTime() throws Exception {

		String json = """
				{
				    "title": "Javaの勉強",
				    "content": "テスト",
				    "startDateTime": "2026-12-15T15:00:00",
				    "endDateTime": "2026-12-15T14:00:00"
				}
				""";

		Mockito.when(scheduleService.createSchedule(Mockito.any(ScheduleRequest.class)))
				.thenThrow(new IllegalArgumentException("日時が不正です"));

		mockMvc.perform(post("/schedules").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest()).andExpect(content().string("日時が不正です"));

		Mockito.verify(scheduleService).createSchedule(Mockito.any(ScheduleRequest.class));

	}

	@Test
	void updatedSchedule_Valid() throws Exception {

		ScheduleResponse response = new ScheduleResponse(1L, "Pythonの勉強", "テスト", LocalDateTime.of(2026, 12, 15, 14, 0),
				LocalDateTime.of(2026, 12, 15, 15, 0));

		String json = """
				{
				"title": "Pythonの勉強",
				"content": "テスト",
				"startDateTime": "2026-12-15T14:00:00",
				"endDateTime": "2026-12-15T15:00:00"
				}
				""";

		Mockito.when(scheduleService.updatedSchedule(Mockito.eq(1L), Mockito.any(ScheduleRequest.class)))
				.thenReturn(response);

		mockMvc.perform(put("/schedules/1").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("Pythonの勉強")).andExpect(jsonPath("$.content").value("テスト"));

		Mockito.verify(scheduleService).updatedSchedule(Mockito.eq(1L), Mockito.any(ScheduleRequest.class));

	}

	@Test
	void updatedSchedule_NotFound() throws Exception {

		String json = """
					{
				    "title": "Javaの勉強",
				    "content": "テスト",
				    "startDateTime": "2026-12-15T14:00:00",
				    "endDateTime": "2026-12-15T15:00:00"
				}
				""";

		Mockito.when(scheduleService.updatedSchedule(Mockito.eq(1L), Mockito.any(ScheduleRequest.class)))
				.thenThrow(new ScheduleNotFoundException("予定が存在しません"));

		mockMvc.perform(put("/schedules/1").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isNotFound()).andExpect(content().string("予定が存在しません"));

		Mockito.verify(scheduleService).updatedSchedule(Mockito.eq(1L), Mockito.any(ScheduleRequest.class));

	}

	@Test
	void updatedSchedule_InvalidDateTime() throws Exception {

		String json = """
					{
				    "title": "Javaの勉強",
				    "content": "テスト",
				    "startDateTime": "2026-12-15T15:00:00",
				    "endDateTime": "2026-12-15T14:00:00"
				}
				""";

		Mockito.when(scheduleService.updatedSchedule(Mockito.eq(1L), Mockito.any(ScheduleRequest.class)))
				.thenThrow(new IllegalArgumentException("日時が不正です"));

		mockMvc.perform(put("/schedules/1").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest()).andExpect(content().string("日時が不正です"));

		Mockito.verify(scheduleService).updatedSchedule(Mockito.eq(1L), Mockito.any(ScheduleRequest.class));

	}

	@Test
	void updatedSchedule_BlankTitle() throws Exception {

		String json = """
					{
				    "title": "",
				    "content": "テスト",
				    "startDateTime": "2026-12-15T14:00:00",
				    "endDateTime": "2026-12-15T15:00:00"
				}
				""";

		mockMvc.perform(put("/schedules/1").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("タイトルは必須です"));

		Mockito.verifyNoInteractions(scheduleService);

	}

	@Test
	void deleteSchedule_Valid() throws Exception {

		mockMvc.perform(delete("/schedules/1")).andExpect(status().isOk());

		Mockito.verify(scheduleService).deleteSchedule(1L);

	}

	@Test
	void deleteSchedule_NotFound() throws Exception {

		Mockito.doThrow(new ScheduleNotFoundException("予定が存在しません")).when(scheduleService).deleteSchedule(1L);

		mockMvc.perform(delete("/schedules/1")).andExpect(status().isNotFound())
				.andExpect(content().string("予定が存在しません"));

		Mockito.verify(scheduleService).deleteSchedule(1L);

	}

}
