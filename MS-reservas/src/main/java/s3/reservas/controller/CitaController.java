package s3.reservas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import s3.reservas.dto.CitaMedicaDTO;
import s3.reservas.service.CitaService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    // 1. Programación de nuevas citas
    @PostMapping
    public ResponseEntity<?> programarCita(@Valid @RequestBody CitaMedicaDTO cita) {
        try {
            CitaMedicaDTO nuevaCita = citaService.programarCita(cita);
            return new ResponseEntity<>(nuevaCita, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. Cancelación de citas
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<String> cancelarCita(@PathVariable Long id) {
        boolean cancelada = citaService.cancelarCita(id);
        if (cancelada) {
            return ResponseEntity.ok("Cita cancelada exitosamente.");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cita no encontrada.");
    }

    // 3. Consulta de disponibilidad de horarios
    // Ejemplo de uso: GET /citas/disponibilidad?medico=Dr. Pérez&fecha=2026-03-30
    @GetMapping("/disponibilidad")
        public ResponseEntity<List<LocalTime>> consultarDisponibilidad(
            @RequestParam String medico,
            @RequestParam LocalDate fecha) {
     // El servicio lanzará la excepción y el GlobalExceptionHandler la atrapará
            List<LocalTime> disponibles = citaService.consultarDisponibilidad(medico, fecha);
                return ResponseEntity.ok(disponibles);
    }

    // Endpoint adicional útil para revisar los registros en memoria
    @GetMapping
    public ResponseEntity<List<CitaMedicaDTO>> listarTodas() {
        return ResponseEntity.ok(citaService.obtenerTodas());
    }
}
