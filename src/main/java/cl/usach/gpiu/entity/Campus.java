package cl.usach.gpiu.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un campus físico de la universidad.
 * Agrupa edificios, puntos de interés y rutas internas.
 *
 * @author Equipo GPIU
 * @version 1.0
 */
@Entity
@Table(name = "campus")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Campus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del campus es obligatorio")
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 10)
    private String codigo;

    @Column(length = 200)
    private String direccion;

    @Column(length = 100)
    private String comuna;

    @Column(length = 100)
    private String ciudad;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    // Coordenadas geográficas del centro del campus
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
    @OneToMany(mappedBy = "campus", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Edificio> edificios = new ArrayList<>();

    @OneToMany(mappedBy = "campus", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<PuntoInteres> puntosInteres = new ArrayList<>();

    /**
     * Agrega un edificio al campus.
     *
     * @param edificio Edificio a agregar
     */
    public void agregarEdificio(Edificio edificio) {
        edificios.add(edificio);
        edificio.setCampus(this);
    }

    /**
     * Remueve un edificio del campus.
     *
     * @param edificio Edificio a remover
     */
    public void removerEdificio(Edificio edificio) {
        edificios.remove(edificio);
        edificio.setCampus(null);
    }

    /**
     * Agrega un punto de interés al campus.
     *
     * @param punto Punto de interés a agregar
     */
    public void agregarPuntoInteres(PuntoInteres punto) {
        puntosInteres.add(punto);
        punto.setCampus(this);
    }

    /**
     * Remueve un punto de interés del campus.
     *
     * @param punto Punto de interés a remover
     */
    public void removerPuntoInteres(PuntoInteres punto) {
        puntosInteres.remove(punto);
        punto.setCampus(null);
    }

    /**
     * Obtiene el número total de edificios en el campus.
     *
     * @return Cantidad de edificios
     */
    public int getCantidadEdificios() {
        return edificios != null ? edificios.size() : 0;
    }
}