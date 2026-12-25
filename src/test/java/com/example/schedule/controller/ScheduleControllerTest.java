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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

		Pageable pageable = PageRequest.of(0, 10);

		Page<ScheduleResponse> response = new PageImpl<>(List.of(response1, response2), pageable, 2);

		Mockito.when(scheduleService.getAllSchedules(0, 10)).thenReturn(response);

		mockMvc.perform(get("/schedules")).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[0].title").value("Javaの勉強"))
				.andExpect(jsonPath("$.content[1].title").value("Pythonの勉強"))
				.andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.totalPages").value(1))
				.andExpect(jsonPath("$.size").value(10)).andExpect(jsonPath("$.number").value(0));

		Mockito.verify(scheduleService).getAllSchedules(0, 10);
		Mockito.verify(scheduleService, Mockito.never()).getSchedulesByDate(Mockito.any(), Mockito.anyInt(),
				Mockito.anyInt());

	}

	@Test
	void getAllSchedules_Empty() throws Exception {

		Pageable pageable = PageRequest.of(0, 10);

		Mockito.when(scheduleService.getAllSchedules(0, 10)).thenReturn(Page.empty(pageable));

		mockMvc.perform(get("/schedules")).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(0))
				.andExpect(jsonPath("$.totalElements").value(0)).andExpect(jsonPath("$.totalPages").value(0))
				.andExpect(jsonPath("$.size").value(10)).andExpect(jsonPath("$.number").value(0));

		Mockito.verify(scheduleService).getAllSchedules(0, 10);
		Mockito.verify(scheduleService, Mockito.never()).getSchedulesByDate(Mockito.any(), Mockito.anyInt(),
				Mockito.anyInt());

	}

	@Test
	void getSchedulesByDate_Valid() throws Exception {

		ScheduleResponse response1 = new ScheduleResponse(4L, "Javaの勉強", "テスト", LocalDateTime.of(2026, 12, 15, 14, 0),
				LocalDateTime.of(2026, 12, 15, 15, 0));

		LocalDate date = LocalDate.of(2026, 12, 15);

		Pageable pageable = PageRequest.of(1, 3);

		Page<ScheduleResponse> response = new PageImpl<>(List.of(response1), pageable, 4);

		Mockito.when(scheduleService.getSchedulesByDate(date, 1, 3)).thenReturn(response);

		mockMvc.perform(get("/schedules").param("date", "2026-12-15").param("page", "1").param("size", "3"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].title").value("Javaの勉強"))
				.andExpect(jsonPath("$.totalElements").value(4)).andExpect(jsonPath("$.totalPages").value(2))
				.andExpect(jsonPath("$.size").value(3)).andExpect(jsonPath("$.number").value(1));

		Mockito.verify(scheduleService).getSchedulesByDate(date, 1, 3);
		Mockito.verify(scheduleService, Mockito.never()).getAllSchedules(Mockito.anyInt(), Mockito.anyInt());

	}

	@Test
	void getSchedulesByDate_InvalidFormat() throws Exception {

		mockMvc.perform(get("/schedules").param("date", "abc")).andExpect(status().isBadRequest());

		Mockito.verifyNoInteractions(scheduleService);

	}

	@Test
	void getSchedules_InvalidPage() throws Exception {

		mockMvc.perform(get("/schedules").param("page", "-1")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.page").value("ページ番号は0以上で指定してください"));

		Mockito.verifyNoInteractions(scheduleService);

	}

	@Test
	void getSchedules_SizeTooSmall() throws Exception {

		mockMvc.perform(get("/schedules").param("size", "0")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.size").value("取得件数は1以上で指定してください"));

		Mockito.verifyNoInteractions(scheduleService);

	}

	@Test
	void getSchedules_SizeTooLarge() throws Exception {

		mockMvc.perform(get("/schedules").param("size", "101")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.size").value("取得件数は100以下で指定してください"));

		Mockito.verifyNoInteractions(scheduleService);

	}

	@Test
	void getSchedules_SizeMin() throws Exception {

		Pageable pageable = PageRequest.of(0, 1);

		Mockito.when(scheduleService.getAllSchedules(0, 1)).thenReturn(Page.empty(pageable));

		mockMvc.perform(get("/schedules").param("size", "1")).andExpect(status().isOk())
				.andExpect(jsonPath("$.size").value(1)).andExpect(jsonPath("$.numberOfElements").value(0))
				.andExpect(jsonPath("$.totalElements").value(0));

		Mockito.verify(scheduleService).getAllSchedules(0, 1);
		Mockito.verify(scheduleService, Mockito.never()).getSchedulesByDate(Mockito.any(), Mockito.anyInt(),
				Mockito.anyInt());

	}

	@Test
	void getSchedules_SizeMax() throws Exception {

		Pageable pageable = PageRequest.of(0, 100);

		Mockito.when(scheduleService.getAllSchedules(0, 100)).thenReturn(Page.empty(pageable));

		mockMvc.perform(get("/schedules").param("size", "100")).andExpect(status().isOk())
				.andExpect(jsonPath("$.size").value(100)).andExpect(jsonPath("$.numberOfElements").value(0))
				.andExpect(jsonPath("$.totalElements").value(0));

		Mockito.verify(scheduleService).getAllSchedules(0, 100);
		Mockito.verify(scheduleService, Mockito.never()).getSchedulesByDate(Mockito.any(), Mockito.anyInt(),
				Mockito.anyInt());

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
