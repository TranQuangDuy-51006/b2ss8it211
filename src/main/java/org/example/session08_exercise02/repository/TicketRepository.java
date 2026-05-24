package org.example.session08_exercise02.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.example.session08_exercise02.model.entity.Ticket;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
}