package com.jdcasas.reservas.hotel.controller;

import com.jdcasas.reservas.hotel.model.Client;
import com.jdcasas.reservas.hotel.model.Reservation;
import com.jdcasas.reservas.hotel.model.Room;
import com.jdcasas.reservas.hotel.service.ClientService;
import com.jdcasas.reservas.hotel.service.ReservationService;
import com.jdcasas.reservas.hotel.service.RoomService;
import org.jboss.logging.Logger;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Controller
@RequestMapping("/reservas")
public class ReservationController {

    private static final Logger LOG = Logger.getLogger(ReservationController.class);
    private final ReservationService reservationService;
    private final ClientService clientService;
    private final RoomService roomService;

    public ReservationController(ReservationService reservationService,
                                 ClientService clientService,
                                 RoomService roomService) {
        this.reservationService = reservationService;
        this.clientService = clientService;
        this.roomService = roomService;
    }


    @GetMapping
    public String listReservations(Model model) {
        LOG.info("ReservationController listReservations");
        List<Reservation> reservas = reservationService.findAll();
        
        // Calcular días para cada reserva
        reservas.forEach(reserva -> {
            long dias = ChronoUnit.DAYS.between(reserva.getFechaEntrada(), reserva.getFechaSalida());
            // Puedes agregar esto como un atributo adicional si lo deseas
        });
        
        model.addAttribute("reservas", reservas);
        return "reservations/list";
    }

    @GetMapping("/nuevo")
    public String showCreateForm(Model model) {
        LOG.info("ReservationController showCreateForm");
        
        List<Client> clientes = clientService.findAll();
        List<Room> habitacionesDisponibles = roomService.findAvailableRooms();
        
        LOG.info("Clientes encontrados: " + clientes.size());
        LOG.info("Habitaciones disponibles: " + habitacionesDisponibles.size());
        
        // Serializar a JSON para JavaScript
        try {
            ObjectMapper mapper = new ObjectMapper();
            // REGISTRAR EL MÓDULO PARA JAVA 8 TIME
            mapper.registerModule(new JavaTimeModule());
            // OPCIONAL: Desactivar la escritura de fechas como timestamps
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            
            String clientesJson = mapper.writeValueAsString(clientes);
            String habitacionesJson = mapper.writeValueAsString(habitacionesDisponibles);
            
            model.addAttribute("clientesJson", clientesJson);
            model.addAttribute("habitacionesJson", habitacionesJson);
        } catch (Exception e) {
            LOG.error("Error serializando datos", e);
            model.addAttribute("clientesJson", "[]");
            model.addAttribute("habitacionesJson", "[]");
        }
        
        model.addAttribute("reserva", new Reservation());
        model.addAttribute("clientes", clientes);
        model.addAttribute("habitaciones", habitacionesDisponibles);
        model.addAttribute("fechaEntrada", LocalDate.now());
        model.addAttribute("fechaSalida", LocalDate.now().plusDays(1));
        
        return "reservations/form";
    }
    @GetMapping("/editar/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        LOG.info("ReservationController showEditForm");
        Reservation reservation = reservationService.findById(id);
        if (reservation != null) {
            model.addAttribute("reserva", reservation);
            model.addAttribute("clientes", clientService.findAll());
            model.addAttribute("habitaciones", roomService.findAll());
            return "reservations/form";
        }
        return "redirect:/reservas";
    }

    @PostMapping("/guardar")
    public String saveReservation(@ModelAttribute("reserva") Reservation reservation,
                                 @RequestParam("clienteId") Long clienteId,
                                 @RequestParam("habitacionId") Long habitacionId,
                                 @RequestParam("fechaEntrada") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEntrada,
                                 @RequestParam("fechaSalida") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaSalida,
                                 RedirectAttributes redirectAttributes) {
        LOG.info("ReservationController saveReservation");
        try {
            var client = clientService.findById(clienteId);
            var room = roomService.findById(habitacionId);
            
            if (client == null || room == null) {
                redirectAttributes.addFlashAttribute("error", "Cliente o habitación no válidos");
                return "redirect:/reservas/nuevo";
            }
            
            reservation.setCliente(client);
            reservation.setHabitacion(room);
            reservation.setFechaEntrada(fechaEntrada);
            reservation.setFechaSalida(fechaSalida);
            
            reservationService.save(reservation);
            redirectAttributes.addFlashAttribute("success", "Reserva creada con éxito");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear la reserva");
        }
        return "redirect:/reservas";
    }

    @GetMapping("/cancelar/{id}")
    public String cancelReservation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        LOG.info("ReservationController cancelReservation");
        try {
            reservationService.cancelReservation(id);
            redirectAttributes.addFlashAttribute("success", "Reserva cancelada con éxito");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar la reserva");
        }
        return "redirect:/reservas";
    }

    @GetMapping("/calcular-total")
    @ResponseBody
    public double calcularTotal(@RequestParam Long habitacionId,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEntrada,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaSalida) {
        LOG.info("ReservationController calcularTotal");
        return reservationService.calcularTotal(habitacionId, fechaEntrada, fechaSalida);
    }
}
