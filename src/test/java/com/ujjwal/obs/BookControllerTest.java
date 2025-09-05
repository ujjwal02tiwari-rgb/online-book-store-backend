package com.ujjwal.obs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ujjwal.obs.controller.BookController;
import com.ujjwal.obs.dto.BookResponse;
import com.ujjwal.obs.service.BookService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listBooks_returnsPage() throws Exception {
        BookResponse b = new BookResponse(1L, "Clean Code", "Robert", "isbn",
                new BigDecimal("100.00"), 10, LocalDateTime.now());
        Page<BookResponse> page = new PageImpl<>(List.of(b), PageRequest.of(0, 10), 1);
        Mockito.when(bookService.list(Mockito.anyString(), Mockito.any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/books").param("q", "Clean"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Clean Code"));
    }
}
