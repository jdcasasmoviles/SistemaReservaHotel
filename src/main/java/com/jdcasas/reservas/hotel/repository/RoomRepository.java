package com.jdcasas.reservas.hotel.repository;
import com.jdcasas.reservas.hotel.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByDisponibilidadTrue();
    
    @Query("SELECT r FROM Room r WHERE r.disponibilidad = true AND r.id NOT IN " +
           "(SELECT res.habitacion.id FROM Reservation res WHERE " +
           "res.estado = 'CONFIRMADA' AND " +
           "(res.fechaEntrada <= :fechaSalida AND res.fechaSalida >= :fechaEntrada))")
    List<Room> findAvailableRoomsBetweenDates(@Param("fechaEntrada") LocalDate fechaEntrada,
                                             @Param("fechaSalida") LocalDate fechaSalida);
    
    
List<Room> findByDisponibilidadFalse();
Optional<Room> findByNumero(String numero);
   
}
