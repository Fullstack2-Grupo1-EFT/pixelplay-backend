package cl.pixelplay.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Producto del catálogo de Pixel & Play")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre admite hasta 120 caracteres")
    @Column(nullable = false, length = 120)
    @Schema(example = "Playmat")
    private String nombre;

    @Size(max = 2000, message = "La descripción admite hasta 2000 caracteres")
    @Column(length = 2000)
    @Schema(example = "Maximiza la precisión de tu ratón y protege tu escritorio")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor a 0")
    @Schema(description = "Precio en pesos chilenos", example = "12990")
    private Integer precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Schema(example = "20")
    private Integer stock;

    @Builder.Default
    @Schema(description = "Se muestra en la portada", example = "true")
    private Boolean destacado = false;

    @Size(max = 300, message = "La ruta de la imagen admite hasta 300 caracteres")
    @Schema(description = "Imagen principal", example = "/assets/img/Playmat1.png")
    private String imagen;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "producto_imagenes", joinColumns = @JoinColumn(name = "producto_id"))
    @OrderColumn(name = "orden")
    @Column(name = "ruta", length = 300)
    @Schema(description = "Imágenes del carrusel del detalle")
    private List<String> imagenes = new ArrayList<>();

    @Size(max = 300, message = "La ruta del video admite hasta 300 caracteres")
    @Schema(example = "/assets/vid/PlaymatVideo1.mp4")
    private String video;

    // Relación @ManyToOne: el frontend la envía como objeto anidado { "categoria": { "id": 1 } }
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    @NotNull(message = "Debe seleccionar una categoría")
    private Categoria categoria;
}
