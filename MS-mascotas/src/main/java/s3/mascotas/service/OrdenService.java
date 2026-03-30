package s3.mascotas.service;

import org.springframework.stereotype.Service;
import s3.mascotas.dto.OrdenCompraDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrdenService {

    private final List<OrdenCompraDTO> ordenes = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong(1);

    public OrdenService() {
        agregarOrdenInicial("Alimento Premium Perro 15kg", "Perro", 2, 45000, "ENTREGADA");
        agregarOrdenInicial("Arena Sanitaria Gato 10kg", "Gato", 3, 12000, "ENVIADA");
        agregarOrdenInicial("Juguete Rascador Torre", "Gato", 1, 35000, "PROCESANDO");
        agregarOrdenInicial("Correa Retráctil 5m", "Perro", 1, 15000, "CREADA");
        agregarOrdenInicial("Shampoo Avena Piel Sensible", "Perro/Gato", 2, 8500, "ENTREGADA");
        agregarOrdenInicial("Cama Ortopédica Talla L", "Perro", 1, 42000, "ENVIADA");
        agregarOrdenInicial("Bebedero Fuente Eléctrica", "Gato", 1, 25000, "PROCESANDO");
        agregarOrdenInicial("Snacks Dentales (Pack 3)", "Perro", 4, 5000, "CREADA");
    }

    private void agregarOrdenInicial(String producto, String categoria, Integer cantidad, Integer precio, String estado) {
    Integer total = cantidad * precio; // Ahora es una operación de enteros
    ordenes.add(new OrdenCompraDTO(counter.getAndIncrement(), producto, categoria, cantidad, precio, total, estado));
    }

    public OrdenCompraDTO crearOrden(OrdenCompraDTO nuevaOrden) {
        nuevaOrden.setId(counter.getAndIncrement());
        // El total se calcula automáticamente en el backend por seguridad
        nuevaOrden.setTotal(nuevaOrden.getCantidad() * nuevaOrden.getPrecioUnitario());
        nuevaOrden.setEstado("CREADA");
        ordenes.add(nuevaOrden);
        return nuevaOrden;
    }

    public List<OrdenCompraDTO> obtenerTodas() {
        return ordenes;
    }

    public Optional<String> consultarEstado(Long id) {
        return ordenes.stream()
                .filter(orden -> orden.getId().equals(id))
                .map(OrdenCompraDTO::getEstado)
                .findFirst();
    }
}