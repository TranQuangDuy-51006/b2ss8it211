package org.example.session08_exercise02.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.session08_exercise02.model.dto.BookingRequest;
import org.example.session08_exercise02.model.entity.Ticket;
import org.example.session08_exercise02.service.BookingService;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final BookingService bookingService;

    public TicketController(BookingService bookingService) {
        this.bookingService = bookingService;
    }


    // Post: http://localhost:8080/api/tickets/book
    @PostMapping("/book")
    public ResponseEntity<Ticket> processBooking(@Valid @RequestBody BookingRequest request) {
        Ticket ticket = bookingService.bookTicket(request.getFlightNumber(), request.getPassengerName());
        return ResponseEntity.ok(ticket);
    }

    //  Post: http://localhost:8080/api/tickets/cancel/1
    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<String> processCancellation(@PathVariable Long ticketId) {
        bookingService.cancelTicket(ticketId);
        return ResponseEntity.ok("Yêu cầu hủy vé máy bay của bạn đã được thực hiện thành công!");
    }
}