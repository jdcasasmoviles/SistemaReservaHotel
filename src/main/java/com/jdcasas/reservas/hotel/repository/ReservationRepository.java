package com.jdcasas.reservas.hotel.repository;

import com.jdcasas.reservas.hotel.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClienteId(Long clienteId);
    List<Reservation> findByEstado(String estado);
    List<Reservation> findByFechaEntradaBetween(LocalDate start, LocalDate end);
}