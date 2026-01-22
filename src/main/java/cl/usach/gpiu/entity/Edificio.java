package cl.usach.gpiu.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un edificio dentro de un campus.
 * Contiene múltiples salas y espacios funcionales.
 *
 * @author Equipo GPIU
 * @version 1.0
 */
@Entity
@Table(name = "edificios", indexes = {
        @Index(name = "idx_edificio_codigo", columnList = "codigo")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Edificio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del edificio es obligatorio")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El código del edificio es obligatorio")
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(length = 200)
    private String direccion;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "numero_pisos")
    private Integer numeroPisos;

    // Coordenadas del edificio
    @Column(precision = 10, scale = 8)
    private Double latitud;

    @Column(precision = 11, scale = 8)
    private Double longitud;

    @Column(nullable = false)
    private Boolean activo = true;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // Relaciones
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", nullable = false)
    @NotNull(message = "El campus es obligatorio")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Campus campus;

    @OneToMany(mappedBy = "edificio", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Sala> salas = new ArrayList<>();

    /**
     * Agrega una sala al edificio.
     *
     * @param sala Sala a agregar
     */
    public void agregarSala(Sala sala) {
        salas.add(sala);
        sala.setEdificio(this);
    }

    /**
     * Remueve una sala del edificio.
     *
     * @param sala Sala a remover
     */
    public void removerSala(Sala sala) {
        salas.remove(sala);
        sala.setEdificio(null);
    }

    /**
     * Obtiene el número total de salas en el edificio.
     *
     * @return Cantidad de salas
     */
    public int getCantidadSalas() {
        return salas != null ? salas.size() : 0;
    }

    /**
     * Obtiene el nombre completo del edificio (código + nombre).
     *
     * @return Nombre completo
     */
    public String getNombreCompleto() {
        return codigo + " - " + nombre;
    }
}