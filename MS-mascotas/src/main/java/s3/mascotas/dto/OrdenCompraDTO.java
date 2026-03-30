package s3.mascotas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdenCompraDTO {
    
    private Long id;

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String producto;

    @NotBlank(message = "La categoría (ej. Perro, Gato) es obligatoria")
    private String categoria;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad mínima debe ser 1")
    private Integer cantidad;

    @NotNull(message = "El precio unitario es obligatorio")
    @Min(value = 1, message = "El precio unitario debe ser mayor a 0")
    private Integer precioUnitario;
    
    private Integer total;

    // Estados posibles: "CREADA", "PROCESANDO", "ENVIADA", "ENTREGADA"
    private String estado;
}