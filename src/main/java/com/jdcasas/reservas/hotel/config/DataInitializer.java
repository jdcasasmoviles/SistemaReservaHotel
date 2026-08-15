package com.jdcasas.reservas.hotel.config;

import com.jdcasas.reservas.hotel.model.Client;
import com.jdcasas.reservas.hotel.model.Reservation;
import com.jdcasas.reservas.hotel.model.Role;
import com.jdcasas.reservas.hotel.model.Room;
import com.jdcasas.reservas.hotel.model.User;
import com.jdcasas.reservas.hotel.repository.ClientRepository;
import com.jdcasas.reservas.hotel.repository.ReservationRepository;
import com.jdcasas.reservas.hotel.repository.RoleRepository;
import com.jdcasas.reservas.hotel.repository.RoomRepository;
import com.jdcasas.reservas.hotel.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            UserRepository userRepository,
            RoleRepository roleRepository,
            ClientRepository clientRepository,
            RoomRepository roomRepository,
            ReservationRepository reservationRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println("========================================");
            System.out.println("🚀 INICIANDO CARGA DE DATOS INICIALES");
            System.out.println("========================================");

            // ==========================================
            // 1. CREAR ROLES
            // ==========================================
            if (roleRepository.count() == 0) {
                System.out.println("📌 Creando roles...");
                Role adminRole = new Role();
                adminRole.setNombre("ROLE_ADMIN");
                roleRepository.save(adminRole);
                
                Role userRole = new Role();
                userRole.setNombre("ROLE_USER");
                roleRepository.save(userRole);
                
                System.out.println("✅ Roles creados: ROLE_ADMIN, ROLE_USER");
            }

            // ==========================================
            // 2. CREAR USUARIO ADMIN
            // ==========================================
            if (userRepository.findByUsername("admin").isEmpty()) {
                System.out.println("📌 Creando usuario admin...");
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEnabled(true);
                admin.setRoles(roleRepository.findAll());
                userRepository.save(admin);
                System.out.println("✅ Usuario admin creado (admin/admin123)");
            }

            // ==========================================
            // 3. CREAR 8 CLIENTES (VERIFICANDO DUPLICADOS)
            // ==========================================
            System.out.println("📌 Creando 8 clientes...");
            
            Object[][] clientesData = {
                {"Luz Sara", "70433374", "999888777", "luz.sara@email.com"},
                {"Carlos Rodríguez", "456789123", "955544433", "carlos.rodriguez@email.com"},
                {"Ana Martínez", "789123456", "922233344", "ana.martinez@email.com"},
                {"Luis Fernández", "321654987", "988877766", "luis.fernandez@email.com"},
                {"María García", "987654321", "977766655", "maria.garcia@email.com"},
                {"Pedro Sánchez", "654321789", "966655544", "pedro.sanchez@email.com"},
                {"Laura Torres", "852963741", "955544433", "laura.torres@email.com"},
                {"Jorge Ramírez", "159753486", "944433322", "jorge.ramirez@email.com"}
            };

            int clientesCreados = 0;
            for (Object[] data : clientesData) {
                String documento = (String) data[1];
                // ✅ VERIFICAR QUE NO EXISTA
                if (clientRepository.findByDocumento(documento).isEmpty()) {
                    Client client = new Client();
                    client.setNombre((String) data[0]);
                    client.setDocumento(documento);
                    client.setContacto((String) data[2]);
                    client.setEmail((String) data[3]);
                    client.setFechaRegistro(LocalDateTime.now());
                    clientRepository.save(client);
                    clientesCreados++;
                }
            }
            
            System.out.println("✅ " + clientesCreados + " clientes nuevos creados");

            // ==========================================
            // 4. CREAR 15 HABITACIONES (VERIFICANDO DUPLICADOS)
            // ==========================================
            System.out.println("📌 Creando 15 habitaciones...");
            
            Object[][] habitacionesData = {
                // 10 HABITACIONES DISPONIBLES
                {"101", "HABITACION_SIMPLE", 80.00, 1, true, "Habitación simple con cama individual y baño privado"},
                {"102", "HABITACION_SIMPLE", 80.00, 1, true, "Habitación simple con cama individual y vista al jardín"},
                {"103", "HABITACION_SIMPLE", 85.00, 1, true, "Habitación simple con cama individual y aire acondicionado"},
                {"201", "HABITACION_DOBLE", 120.00, 2, true, "Habitación doble con 2 camas matrimoniales"},
                {"202", "HABITACION_DOBLE", 120.00, 2, true, "Habitación doble con cama king size"},
                {"203", "HABITACION_DOBLE", 130.00, 2, true, "Habitación doble con vista al mar"},
                {"301", "HABITACION_SUITE", 200.00, 3, true, "Suite de lujo con vista al mar, jacuzzi y terraza"},
                {"302", "HABITACION_SUITE", 200.00, 3, true, "Suite ejecutiva con sala de estar y cocina"},
                {"303", "HABITACION_SUITE", 220.00, 3, true, "Suite presidencial con jacuzzi y servicio incluido"},
                {"401", "HABITACION_FAMILIAR", 180.00, 5, true, "Habitación familiar con 2 habitaciones conectadas"},
                // 5 HABITACIONES OCUPADAS
                {"402", "HABITACION_FAMILIAR", 180.00, 5, false, "Habitación familiar con cama bunk bed y área de juegos"},
                {"501", "HABITACION_DOBLE", 150.00, 2, false, "Habitación doble deluxe con bañera"},
                {"502", "HABITACION_SIMPLE", 90.00, 1, false, "Habitación simple con balcón"},
                {"601", "HABITACION_SUITE", 250.00, 4, false, "Suite familiar con 2 habitaciones y sala"},
                {"602", "HABITACION_FAMILIAR", 190.00, 6, false, "Habitación familiar grande con 3 camas"}
            };

            int habitacionesCreadas = 0;
            for (Object[] data : habitacionesData) {
                String numero = (String) data[0];
                // ✅ VERIFICAR QUE NO EXISTA
                if (roomRepository.findByNumero(numero).isEmpty()) {
                    Room room = new Room();
                    room.setNumero(numero);
                    room.setTipo((String) data[1]);
                    room.setPrecioPorNoche((Double) data[2]);
                    room.setCapacidad((Integer) data[3]);
                    room.setDisponibilidad((Boolean) data[4]);
                    room.setDescripcion((String) data[5]);
                    roomRepository.save(room);
                    habitacionesCreadas++;
                }
            }
            
            System.out.println("✅ " + habitacionesCreadas + " habitaciones nuevas creadas");

            // ==========================================
            // 5. CREAR RESERVAS PARA LAS HABITACIONES OCUPADAS
            // ==========================================
            if (reservationRepository.count() == 0) {
                System.out.println("📌 Creando reservas para habitaciones ocupadas...");
                
                List<Client> clientes = clientRepository.findAll();
                List<Room> habitacionesOcupadas = roomRepository.findByDisponibilidadFalse();
                
                if (clientes.size() >= 5 && habitacionesOcupadas.size() >= 5) {
                    Object[][] reservasData = {
                        {clientes.get(0), habitacionesOcupadas.get(0), LocalDate.now().minusDays(5), LocalDate.now().minusDays(1)},
                        {clientes.get(1), habitacionesOcupadas.get(1), LocalDate.now().plusDays(2), LocalDate.now().plusDays(7)},
                        {clientes.get(2), habitacionesOcupadas.get(2), LocalDate.now().minusDays(10), LocalDate.now().minusDays(3)},
                        {clientes.get(3), habitacionesOcupadas.get(3), LocalDate.now().plusDays(5), LocalDate.now().plusDays(10)},
                        {clientes.get(4), habitacionesOcupadas.get(4), LocalDate.now().minusDays(2), LocalDate.now().plusDays(3)}
                    };
                    
                    for (Object[] data : reservasData) {
                        Reservation reservation = new Reservation();
                        reservation.setCliente((Client) data[0]);
                        reservation.setHabitacion((Room) data[1]);
                        reservation.setFechaEntrada((LocalDate) data[2]);
                        reservation.setFechaSalida((LocalDate) data[3]);
                        
                        long dias = java.time.temporal.ChronoUnit.DAYS.between((LocalDate) data[2], (LocalDate) data[3]);
                        double total = dias * ((Room) data[1]).getPrecioPorNoche();
                        reservation.setTotal(total);
                        reservation.setEstado("CONFIRMADA");
                        reservation.setFechaReserva(LocalDateTime.now());
                        reservationRepository.save(reservation);
                    }
                    
                    System.out.println("✅ 5 reservas creadas");
                }
            }

            System.out.println("========================================");
            System.out.println("✅ CARGA DE DATOS INICIALES COMPLETADA");
            System.out.println("📊 Resumen:");
            System.out.println("   - Roles: " + roleRepository.count());
            System.out.println("   - Usuarios: " + userRepository.count());
            System.out.println("   - Clientes: " + clientRepository.count());
            System.out.println("   - Habitaciones: " + roomRepository.count());
            System.out.println("   - Reservas: " + reservationRepository.count());
            System.out.println("========================================");
        };
    }
}