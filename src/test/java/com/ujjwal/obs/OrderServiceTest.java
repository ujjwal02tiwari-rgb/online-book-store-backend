package com.ujjwal.obs;

import com.ujjwal.obs.dto.RegisterUserRequest;
import com.ujjwal.obs.dto.order.OrderResponse;
import com.ujjwal.obs.dto.order.PlaceOrderRequest;
import com.ujjwal.obs.dto.order.OrderItemRequest;
import com.ujjwal.obs.entity.Book;
import com.ujjwal.obs.repository.BookRepository;
import com.ujjwal.obs.service.OrderService;
import com.ujjwal.obs.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@SpringBootTest
@Transactional
public class OrderServiceTest {

    @Autowired
    private OrderService orderService;
    @Autowired
    private UserService userService;
    @Autowired
    private BookRepository bookRepository;

    @Test
    void placeOrder_reducesStock_andComputesTotal() {
        // Arrange: user + books
        RegisterUserRequest reg = new RegisterUserRequest();
        reg.setName("Test User");
        reg.setEmail("test@example.com");
        reg.setPassword("password");
        var user = userService.register(reg);

        Book b1 = new Book();
        b1.setTitle("Book A");
        b1.setAuthor("Author A");
        b1.setPrice(new BigDecimal("100.00"));
        b1.setStock(5);
        bookRepository.save(b1);

        Book b2 = new Book();
        b2.setTitle("Book B");
        b2.setAuthor("Author B");
        b2.setPrice(new BigDecimal("200.00"));
        b2.setStock(5);
        bookRepository.save(b2);

        PlaceOrderRequest por = new PlaceOrderRequest();
        por.setUserId(user.getId());
        por.setItems(List.of(
                mkItem(b1.getId(), 2),
                mkItem(b2.getId(), 1)
        ));

        // Act
        OrderResponse resp = orderService.placeOrder(por);

        // Assert
        Assertions.assertEquals(new BigDecimal("400.00"), resp.getTotal());
        Book a = bookRepository.findById(b1.getId()).orElseThrow();
        Book bb = bookRepository.findById(b2.getId()).orElseThrow();
        Assertions.assertEquals(3, a.getStock());
        Assertions.assertEquals(4, bb.getStock());
    }

    private OrderItemRequest mkItem(Long bookId, int qty) {
        OrderItemRequest r = new OrderItemRequest();
        r.setBookId(bookId);
        r.setQuantity(qty);
        return r;
    }
}
