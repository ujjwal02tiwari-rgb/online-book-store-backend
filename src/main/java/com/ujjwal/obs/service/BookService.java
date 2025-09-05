package com.ujjwal.obs.service;

import com.ujjwal.obs.dto.BookRequest;
import com.ujjwal.obs.dto.BookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookService {
    BookResponse create(BookRequest request);
    BookResponse get(Long id);
    Page<BookResponse> list(String q, Pageable pageable);
    BookResponse update(Long id, BookRequest request);
    void delete(Long id);
}
