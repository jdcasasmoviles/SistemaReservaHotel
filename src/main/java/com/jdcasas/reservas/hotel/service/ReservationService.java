package com.jdcasas.reservas.hotel.service;
import com.jdcasas.reservas.hotel.model.Reservation;
import com.jdcasas.reservas.hotel.model.Room;
import com.jdcasas.reservas.hotel.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RoomService roomService;
    private final ClientService clientService;

    public ReservationService(ReservationRepository reservationRepository, 
                              RoomService roomService, 
                              ClientService clientService) {
        this.reservationRepository = reservationRepository;
        this.roomService = roomService;
        this.clientService = clientService;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id).orElse(null);
    }

    public List<Reservation> findByClient(Long clientId) {
        return reservationRepository.findByClienteId(clientId);
    }

    @Transactional
    public Reservation save(Reservation reservation) {
        // Calcular total
        long dias = ChronoUnit.DAYS.between(reservation.getFechaEntrada(), reservation.getFechaSalida());
        double total = dias * reservation.getHabitacion().getPrecioPorNoche();
        reservation.setTotal(total);
        
        // Actualizar disponibilidad de la habitación
        Room room = reservation.getHabitacion();
        room.setDisponibilidad(false);
        roomService.save(room);
        
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = findById(id);
        if (reservation != null && "CONFIRMADA".equals(reservation.getEstado())) {
            reservation.setEstado("CANCELADA");
            
            // Liberar habitación
            Room room = reservation.getHabitacion();
            room.setDisponibilidad(true);
            roomService.save(room);
            
            reservationRepository.save(reservation);
        }
    }

    public double calcularTotal(Long habitacionId, LocalDate fechaEntrada, LocalDate fechaSalida) {
        Room room = roomService.findById(habitacionId);
        if (room == null) return 0;
        
        long dias = ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
        return dias * room.getPrecioPorNoche();
    }
    
 
}