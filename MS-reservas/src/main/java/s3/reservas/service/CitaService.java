package s3.reservas.service;

import org.springframework.stereotype.Service;
import s3.reservas.dto.CitaMedicaDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class CitaService {

    private final List<CitaMedicaDTO> citas = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong(1);

    public CitaService() {
        
        LocalDate manana = LocalDate.now().plusDays(1);
        LocalDate pasado = LocalDate.now().plusDays(2);

        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "Ana Rojas", "Dr. Pérez", manana, LocalTime.of(9, 0), "PROGRAMADA"));
        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "Luis Gómez", "Dr. Pérez", manana, LocalTime.of(10, 0), "PROGRAMADA"));
        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "Carlos Silva", "Dra. Muñoz", manana, LocalTime.of(11, 0), "PROGRAMADA"));
        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "María Paz", "Dra. Muñoz", manana, LocalTime.of(12, 0), "PROGRAMADA"));
        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "Pedro Soto", "Dr. Pérez", pasado, LocalTime.of(14, 0), "PROGRAMADA"));
        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "Laura Vega", "Dr. Pérez", pasado, LocalTime.of(15, 0), "CANCELADA"));
        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "Jorge Toro", "Dra. Muñoz", pasado, LocalTime.of(16, 0), "PROGRAMADA"));
        citas.add(new CitaMedicaDTO(counter.getAndIncrement(), "Elena Ruiz", "Dra. Muñoz", pasado, LocalTime.of(17, 0), "PROGRAMADA"));
    }

    public CitaMedicaDTO programarCita(CitaMedicaDTO nuevaCita) {
        // Validación de integridad: Verificar si el médico ya tiene una cita a esa hora y fecha
        boolean ocupado = citas.stream()
                .anyMatch(c -> c.getMedico().equalsIgnoreCase(nuevaCita.getMedico()) &&
                               c.getFecha().equals(nuevaCita.getFecha()) &&
                               c.getHora().equals(nuevaCita.getHora()) &&
                               c.getEstado().equals("PROGRAMADA"));

        if (ocupado) {
            throw new IllegalArgumentException("El médico ya tiene una cita programada en ese horario.");
        }

        nuevaCita.setId(counter.getAndIncrement());
        nuevaCita.setEstado("PROGRAMADA");
        citas.add(nuevaCita);
        return nuevaCita;
    }

    public boolean cancelarCita(Long id) {
        Optional<CitaMedicaDTO> citaOpt = citas.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (citaOpt.isPresent()) {
            citaOpt.get().setEstado("CANCELADA");
            return true;
        }
        return false;
    }

    public List<LocalTime> consultarDisponibilidad(String medico, LocalDate fecha) {
        
        // Nueva validación: Error si la fecha es anterior a hoy
            if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se puede consultar disponibilidad para fechas pasadas.");
         }
        
        // Horario de atención estándar: 09:00 a 17:00
        List<LocalTime> horarioLaboral = List.of(
                LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0),
                LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0)
        );

        List<LocalTime> horasOcupadas = citas.stream()
                .filter(c -> c.getMedico().equalsIgnoreCase(medico) &&
                             c.getFecha().equals(fecha) &&
                             c.getEstado().equals("PROGRAMADA"))
                .map(CitaMedicaDTO::getHora)
                .toList();

        // Retorna las horas que NO están ocupadas
        return horarioLaboral.stream()
                .filter(hora -> !horasOcupadas.contains(hora))
                .collect(Collectors.toList());
    }
    
    public List<CitaMedicaDTO> obtenerTodas() {
        return citas;
    }
}