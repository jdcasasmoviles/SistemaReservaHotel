package com.jdcasas.reservas.hotel.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.jdcasas.reservas.hotel.model.Client;
import com.jdcasas.reservas.hotel.model.Reservation;
import com.jdcasas.reservas.hotel.model.Room;
import com.jdcasas.reservas.hotel.service.ClientService;
import com.jdcasas.reservas.hotel.service.ReservationService;
import com.jdcasas.reservas.hotel.service.RoomService;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import java.util.List;
import org.jboss.logging.Logger;

@Controller
public class AuthController {
    private static final Logger LOG = Logger.getLogger(AuthController.class);

    private final ClientService clientService;
    private final RoomService roomService;
    private final ReservationService reservationService;

    public AuthController(ClientService clientService,
                          RoomService roomService,
                          ReservationService reservationService) {
        this.clientService = clientService;
        this.roomService = roomService;
        this.reservationService = reservationService;
    }

    @GetMapping("/login")
    public String login() {
        LOG.info("GetMapping login");
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        LOG.info("GetMapping dashboard");
        // Obtener datos de la base de datos
        List<Client> clients = clientService.findAll();
        List<Room> rooms = roomService.findAll();
        List<Room> availableRooms = roomService.findAvailableRooms();
        List<Reservation> reservations = reservationService.findAll();

        // Agregar al modelo
        model.addAttribute("clientes", clients);
        model.addAttribute("habitaciones", rooms);
        model.addAttribute("habitacionesDisponibles", availableRooms);
        model.addAttribute("reservas", reservations);

        // Opcional: mostrar el nombre del usuario
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("nombreUsuario", authentication.getName());
        }

        return "dashboard";
    }
}