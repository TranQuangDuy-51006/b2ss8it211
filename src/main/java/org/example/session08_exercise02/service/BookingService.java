package org.example.session08_exercise02.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.session08_exercise02.model.entity.Flight;
import org.example.session08_exercise02.model.entity.Ticket;
import org.example.session08_exercise02.repository.FlightRepository;
import org.example.session08_exercise02.repository.TicketRepository;

@Service
public class BookingService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public BookingService(FlightRepository flightRepository, TicketRepository ticketRepository) {
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến bay mang mã số: " + flightNumber));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("Chuyến bay " + flightNumber + " đã hết ghế trống!");
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Ticket ticket = Ticket.builder()
                .passengerName(passengerName)
                .flightId(flight.getId())
                .status("BOOKED")
                .build();

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin vé máy bay có ID: " + ticketId));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Vé máy bay này đã được hủy từ trước!");
        }

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu chuyến bay tương ứng với vé này."));

        ticket.setStatus("CANCELED");
        ticketRepository.save(ticket);

        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);
    }
}