package com.ujjwal.obs.service.impl;

import com.ujjwal.obs.dto.BookRequest;
import com.ujjwal.obs.dto.BookResponse;
import com.ujjwal.obs.entity.Book;
import com.ujjwal.obs.exception.NotFoundException;
import com.ujjwal.obs.repository.BookRepository;
import com.ujjwal.obs.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    @Override
    public BookResponse create(BookRequest req) {
        Book b = new Book();
        b.setTitle(req.getTitle());
        b.setAuthor(req.getAuthor());
        b.setIsbn(req.getIsbn());
        b.setPrice(req.getPrice());
        b.setStock(req.getStock());
        Book saved = bookRepository.save(b);
        return toDto(saved);
    }

    @Override
    public BookResponse get(Long id) {
        return bookRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Book not found"));
    }

    @Override
    public Page<BookResponse> list(String q, Pageable pageable) {
        if (q == null || q.isBlank()) {
            return bookRepository.findAll(pageable).map(this::toDto);
        }
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, pageable)
                .map(this::toDto);
    }

    @Transactional
    @Override
    public BookResponse update(Long id, BookRequest req) {
        Book b = bookRepository.findById(id).orElseThrow(() -> new NotFoundException("Book not found"));
        b.setTitle(req.getTitle());
        b.setAuthor(req.getAuthor());
        b.setIsbn(req.getIsbn());
        b.setPrice(req.getPrice());
        b.setStock(req.getStock());
        return toDto(b);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new NotFoundException("Book not found");
        }
        bookRepository.deleteById(id);
    }

    private BookResponse toDto(Book b) {
        return new BookResponse(
                b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                b.getPrice(), b.getStock(), b.getCreatedAt()
        );
    }
}
