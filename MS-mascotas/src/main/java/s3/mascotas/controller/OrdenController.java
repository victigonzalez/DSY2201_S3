package s3.mascotas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import s3.mascotas.dto.OrdenCompraDTO;
import s3.mascotas.service.OrdenService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    // 1. Creación de órdenes
    @PostMapping
    public ResponseEntity<OrdenCompraDTO> crearOrden(@Valid @RequestBody OrdenCompraDTO orden) {
        OrdenCompraDTO nuevaOrden = ordenService.crearOrden(orden);
        return new ResponseEntity<>(nuevaOrden, HttpStatus.CREATED);
    }

    // 2. Consulta de todas las órdenes
    @GetMapping
    public ResponseEntity<List<OrdenCompraDTO>> listarOrdenes() {
        return ResponseEntity.ok(ordenService.obtenerTodas());
    }

    // 3. Consulta del estado de una orden específica
    @GetMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>> consultarEstado(@PathVariable Long id) {
        Optional<String> estadoOpt = ordenService.consultarEstado(id);
        
        if (estadoOpt.isPresent()) {
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("id", id.toString());
            respuesta.put("estado", estadoOpt.get());
            return ResponseEntity.ok(respuesta);
        }
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}