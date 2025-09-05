package com.ujjwal.obs.service.impl;

import com.ujjwal.obs.dto.order.OrderItemRequest;
import com.ujjwal.obs.dto.order.OrderItemResponse;
import com.ujjwal.obs.dto.order.OrderResponse;
import com.ujjwal.obs.dto.order.PlaceOrderRequest;
import com.ujjwal.obs.entity.*;
import com.ujjwal.obs.exception.BadRequestException;
import com.ujjwal.obs.exception.NotFoundException;
import com.ujjwal.obs.repository.BookRepository;
import com.ujjwal.obs.repository.OrderRepository;
import com.ujjwal.obs.repository.UserRepository;
import com.ujjwal.obs.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    public OrderServiceImpl(UserRepository userRepository, BookRepository bookRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    @Override
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Order must contain at least one item");
        }

        Order order = new Order();
        order.setUser(user);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItemResponse> itemDtos = new ArrayList<>();

        for (OrderItemRequest item : request.getItems()) {
            Book book = bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new NotFoundException("Book not found: " + item.getBookId()));

            if (book.getStock() < item.getQuantity()) {
                throw new BadRequestException("Insufficient stock for book: " + book.getTitle());
            }

            // Deduct stock
            book.setStock(book.getStock() - item.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setBook(book);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setUnitPrice(book.getPrice());
            orderItem.setLineTotal(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            order.addItem(orderItem);

            total = total.add(orderItem.getLineTotal());
        }

        order.setTotal(total);
        Order saved = orderRepository.save(order);

        saved = orderRepository.findById(saved.getId()).orElseThrow(); // ensure items are loaded if needed

        for (OrderItem oi : saved.getItems()) {
            itemDtos.add(new OrderItemResponse(
                    oi.getId(),
                    oi.getBook().getId(),
                    oi.getBook().getTitle(),
                    oi.getQuantity(),
                    oi.getUnitPrice(),
                    oi.getLineTotal()
            ));
        }

        return new OrderResponse(saved.getId(), saved.getUser().getId(), saved.getStatus(),
                saved.getTotal(), saved.getCreatedAt(), itemDtos);
    }

    @Override
    public OrderResponse getById(Long id) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new NotFoundException("Order not found"));
        List<OrderItemResponse> itemDtos = new ArrayList<>();
        for (OrderItem oi : o.getItems()) {
            itemDtos.add(new OrderItemResponse(
                    oi.getId(),
                    oi.getBook().getId(),
                    oi.getBook().getTitle(),
                    oi.getQuantity(),
                    oi.getUnitPrice(),
                    oi.getLineTotal()
            ));
        }
        return new OrderResponse(o.getId(), o.getUser().getId(), o.getStatus(), o.getTotal(), o.getCreatedAt(), itemDtos);
    }

    @Override
    public List<OrderResponse> getOrdersByUser(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<OrderResponse> responses = new ArrayList<>();
        for (Order o : orders) {
            List<OrderItemResponse> itemDtos = new ArrayList<>();
            for (OrderItem oi : o.getItems()) {
                itemDtos.add(new OrderItemResponse(
                        oi.getId(),
                        oi.getBook().getId(),
                        oi.getBook().getTitle(),
                        oi.getQuantity(),
                        oi.getUnitPrice(),
                        oi.getLineTotal()
                ));
            }
            responses.add(new OrderResponse(o.getId(), o.getUser().getId(), o.getStatus(), o.getTotal(), o.getCreatedAt(), itemDtos));
        }
        return responses;
    }
}
