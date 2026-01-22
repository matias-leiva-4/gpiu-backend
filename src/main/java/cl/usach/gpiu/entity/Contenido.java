package cl.usach.gpiu.entity;

import cl.usach.gpiu.enums.EstadoContenido;
import cl.usach.gpiu.enums.TipoContenido;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa contenido institucional publicable en el GPIU.
 * Puede ser: noticia, evento, proceso administrativo, información general, etc.
 * El contenido pasa por un flujo de validación antes de ser publicado.
 */
@Entity
@Table(name = "contenidos", indexes = {
        @Index(name = "idx_contenido_estado", columnList = "estado"),
        @Index(name = "idx_contenido_tipo", columnList = "tipo"),
        @Index(name = "idx_contenido_creador", columnList = "creador_id"),
        @Index(name = "idx_contenido_unidad", columnList = "unidad_organizacional_id"),
        @Index(name = "idx_contenido_vigencia", columnList = "fecha_inicio_vigencia, fecha_fin_vigencia")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Título del contenido
     */
    @NotBlank(message = "El título del contenido es obligatorio")
    @Column(nullable = false, length = 255)
    private String titulo;

    /**
     * Resumen corto del contenido (para vistas previas)
     */
    @Column(length = 500)
    private String resumen;

    /**
     * Cuerpo principal del contenido (puede ser HTML)
     */
    @Column(columnDefinition = "TEXT")
    private String cuerpo;

    /**
     * Tipo de contenido
     */
    @NotNull(message = "El tipo de contenido es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoContenido tipo;

    /**
     * Estado del contenido en el flujo de validación
     */
    @NotNull(message = "El estado del contenido es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private EstadoContenido estado = EstadoContenido.BORRADOR;

    /**
     * Fecha de inicio de vigencia del contenido
     */
    @Column(name = "fecha_inicio_vigencia")
    private LocalDateTime fechaInicioVigencia;

    /**
     * Fecha de fin de vigencia del contenido
     */
    @Column(name = "fecha_fin_vigencia")
    private LocalDateTime fechaFinVigencia;

    /**
     * Fecha de publicación del contenido
     */
    @Column(name = "fecha_publicacion")
    private LocalDateTime fechaPublicacion;

    /**
     * URL de imagen destacada del contenido
     */
    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    /**
     * URLs de imágenes adicionales separadas por comas
     */
    @Column(name = "imagenes_adicionales", length = 2000)
    private String imagenesAdicionales;

    /**
     * URLs de archivos adjuntos separados por comas
     */
    @Column(name = "archivos_adjuntos", length = 2000)
    private String archivosAdjuntos;

    /**
     * Etiquetas del contenido separadas por comas (para búsqueda y filtrado)
     */
    @Column(length = 500)
    private String etiquetas;

    /**
     * Indica si el contenido es destacado (aparece en portada)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean destacado = false;

    /**
     * Indica si el contenido permite comentarios
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean permiteComentarios = false;

    /**
     * Número de vistas del contenido
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer vistas = 0;

    /**
     * Usuario creador del contenido
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creador_id", nullable = false)
    @NotNull(message = "El creador del contenido es obligatorio")
    private Usuario creador;

    /**
     * Usuario que validó el contenido (aprobó o rechazó)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validador_id")
    private Usuario validador;

    /**
     * Fecha de validación del contenido
     */
    @Column(name = "fecha_validacion")
    private LocalDateTime fechaValidacion;

    /**
     * Comentarios del validador (razón de aprobación o rechazo)
     */
    @Column(name = "comentarios_validacion", length = 1000)
    private String comentariosValidacion;

    /**
     * Unidad organizacional responsable del contenido
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_organizacional_id", nullable = false)
    @NotNull(message = "La unidad organizacional es obligatoria")
    private UnidadOrganizacional unidadOrganizacional;

    /**
     * Lista de eventos asociados a este contenido
     */
    @OneToMany(mappedBy = "contenido", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Evento> eventos = new ArrayList<>();

    /**
     * Fecha y hora de creación del registro
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha y hora de última actualización del registro
     */
    @UpdateTimestamp
    @Column
    private LocalDateTime fechaActualizacion;

    // ==================== MÉTODOS AUXILIARES ====================

    /**
     * Verifica si el contenido está publicado.
     *
     * @return true si está publicado, false en caso contrario
     */
    public boolean estaPublicado() {
        return EstadoContenido.PUBLICADO.equals(estado);
    }

    /**
     * Verifica si el contenido está en borrador.
     *
     * @return true si está en borrador, false en caso contrario
     */
    public boolean esBorrador() {
        return EstadoContenido.BORRADOR.equals(estado);
    }

    /**
     * Verifica si el contenido está en revisión.
     *
     * @return true si está en revisión, false en caso contrario
     */
    public boolean estaEnRevision() {
        return EstadoContenido.EN_REVISION.equals(estado);
    }

    /**
     * Verifica si el contenido fue rechazado.
     *
     * @return true si fue rechazado, false en caso contrario
     */
    public boolean fueRechazado() {
        return EstadoContenido.RECHAZADO.equals(estado);
    }

    /**
     * Verifica si el contenido fue archivado.
     *
     * @return true si fue archivado, false en caso contrario
     */
    public boolean estaArchivado() {
        return EstadoContenido.ARCHIVADO.equals(estado);
    }

    /**
     * Verifica si el contenido está vigente (dentro del período de vigencia).
     *
     * @return true si está vigente, false en caso contrario
     */
    public boolean estaVigente() {
        LocalDateTime ahora = LocalDateTime.now();

        if (fechaInicioVigencia != null && ahora.isBefore(fechaInicioVigencia)) {
            return false;
        }

        if (fechaFinVigencia != null && ahora.isAfter(fechaFinVigencia)) {
            return false;
        }

        return true;
    }

    /**
     * Verifica si el contenido es visible (publicado y vigente).
     *
     * @return true si es visible, false en caso contrario
     */
    public boolean esVisible() {
        return estaPublicado() && estaVigente();
    }

    /**
     * Envía el contenido a revisión.
     */
    public void enviarARevision() {
        if (esBorrador() || fueRechazado()) {
            this.estado = EstadoContenido.EN_REVISION;
        }
    }

    /**
     * Aprueba y publica el contenido.
     *
     * @param validador Usuario que aprueba el contenido
     * @param comentarios Comentarios del validador
     */
    public void aprobar(Usuario validador, String comentarios) {
        this.estado = EstadoContenido.PUBLICADO;
        this.validador = validador;
        this.fechaValidacion = LocalDateTime.now();
        this.fechaPublicacion = LocalDateTime.now();
        this.comentariosValidacion = comentarios;
    }

    /**
     * Rechaza el contenido.
     *
     * @param validador Usuario que rechaza el contenido
     * @param motivo Motivo del rechazo
     */
    public void rechazar(Usuario validador, String motivo) {
        this.estado = EstadoContenido.RECHAZADO;
        this.validador = validador;
        this.fechaValidacion = LocalDateTime.now();
        this.comentariosValidacion = motivo;
    }

    /**
     * Archiva el contenido.
     */
    public void archivar() {
        this.estado = EstadoContenido.ARCHIVADO;
    }

    /**
     * Incrementa el contador de vistas.
     */
    public void incrementarVistas() {
        if (vistas == null) {
            vistas = 0;
        }
        vistas++;
    }

    /**
     * Verifica si el contenido tiene imagen destacada.
     *
     * @return true si tiene imagen, false en caso contrario
     */
    public boolean tieneImagenDestacada() {
        return imagenUrl != null && !imagenUrl.isBlank();
    }

    /**
     * Verifica si el contenido tiene imágenes adicionales.
     *
     * @return true si tiene imágenes adicionales, false en caso contrario
     */
    public boolean tieneImagenesAdicionales() {
        return imagenesAdicionales != null && !imagenesAdicionales.isBlank();
    }

    /**
     * Verifica si el contenido tiene archivos adjuntos.
     *
     * @return true si tiene archivos adjuntos, false en caso contrario
     */
    public boolean tieneArchivosAdjuntos() {
        return archivosAdjuntos != null && !archivosAdjuntos.isBlank();
    }

    /**
     * Obtiene las etiquetas como lista.
     *
     * @return Lista de etiquetas
     */
    public List<String> getEtiquetasLista() {
        if (etiquetas == null || etiquetas.isBlank()) {
            return new ArrayList<>();
        }
        return List.of(etiquetas.split(","));
    }

    /**
     * Verifica si el contenido tiene una etiqueta específica.
     *
     * @param etiqueta Etiqueta a verificar
     * @return true si tiene la etiqueta, false en caso contrario
     */
    public boolean tieneEtiqueta(String etiqueta) {
        return getEtiquetasLista().stream()
                .anyMatch(e -> e.trim().equalsIgnoreCase(etiqueta.trim()));
    }

    /**
     * Agrega un evento asociado a este contenido.
     *
     * @param evento Evento a agregar
     */
    public void agregarEvento(Evento evento) {
        if (eventos == null) {
            eventos = new ArrayList<>();
        }
        eventos.add(evento);
        evento.setContenido(this);
    }

    @Override
    public String toString() {
        return "Contenido{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", tipo=" + tipo +
                ", estado=" + estado +
                ", creador=" + (creador != null ? creador.getNombreCompleto() : "null") +
                ", unidad=" + (unidadOrganizacional != null ? unidadOrganizacional.getCodigo() : "null") +
                ", vigente=" + estaVigente() +
                ", vistas=" + vistas +
                '}';
    }
}