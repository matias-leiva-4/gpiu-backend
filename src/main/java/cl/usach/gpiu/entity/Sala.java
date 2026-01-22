package cl.usach.gpiu.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
 * Entidad que representa una sala física dentro de un edificio.
 * Una sala puede ser: aula, laboratorio, auditorio, oficina, etc.
 * Puede albergar uno o más PIUs y estar asociada a eventos.
 */
@Entity
@Table(name = "salas", indexes = {
        @Index(name = "idx_sala_codigo", columnList = "codigo"),
        @Index(name = "idx_sala_edificio", columnList = "edificio_id"),
        @Index(name = "idx_sala_nombre", columnList = "nombre")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único de la sala (ej: "B-201", "LAB-3", "AUD-CENTRAL")
     */
    @NotBlank(message = "El código de la sala es obligatorio")
    @Column(unique = true, nullable = false, length = 20)
    private String codigo;

    /**
     * Nombre descriptivo de la sala (ej: "Sala de Clases B-201", "Laboratorio de Computación 3")
     */
    @NotBlank(message = "El nombre de la sala es obligatorio")
    @Column(nullable = false, length = 150)
    private String nombre;

    /**
     * Descripción adicional de la sala
     */
    @Column(length = 500)
    private String descripcion;

    /**
     * Piso donde se encuentra la sala
     */
    @NotNull(message = "El piso es obligatorio")
    @Column(nullable = false)
    private Integer piso;

    /**
     * Capacidad de personas que puede albergar la sala
     */
    @Positive(message = "La capacidad debe ser mayor a cero")
    @Column(nullable = false)
    private Integer capacidad;

    /**
     * Tipo de sala (ej: "AULA", "LABORATORIO", "AUDITORIO", "OFICINA")
     */
    @NotBlank(message = "El tipo de sala es obligatorio")
    @Column(nullable = false, length = 50)
    private String tipo;

    /**
     * Indica si la sala tiene accesibilidad para personas con movilidad reducida
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean accesible = false;

    /**
     * Indica si la sala está disponible para uso
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean disponible = true;

    /**
     * Edificio al que pertenece esta sala
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "edificio_id", nullable = false)
    @NotNull(message = "El edificio es obligatorio")
    private Edificio edificio;

    /**
     * Lista de PIUs instalados en esta sala
     */
    @OneToMany(mappedBy = "sala", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PIU> pius = new ArrayList<>();

    /**
     * Lista de eventos que se realizan en esta sala
     */
    @OneToMany(mappedBy = "sala", cascade = CascadeType.ALL)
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
     * Obtiene el código completo de la sala incluyendo el código del edificio.
     * Ejemplo: "Edificio A - B-201"
     *
     * @return Código completo de la sala
     */
    public String getCodigoCompleto() {
        if (edificio != null) {
            return edificio.getCodigo() + " - " + codigo;
        }
        return codigo;
    }

    /**
     * Verifica si la sala tiene capacidad suficiente para un número de personas.
     *
     * @param numeroPersonas Número de personas a verificar
     * @return true si la capacidad es suficiente, false en caso contrario
     */
    public boolean tieneCapacidadPara(Integer numeroPersonas) {
        return capacidad != null && numeroPersonas != null && capacidad >= numeroPersonas;
    }

    /**
     * Verifica si la sala es de tipo laboratorio.
     *
     * @return true si es laboratorio, false en caso contrario
     */
    public boolean esLaboratorio() {
        return tipo != null && tipo.toUpperCase().contains("LABORATORIO");
    }

    /**
     * Verifica si la sala es de tipo auditorio.
     *
     * @return true si es auditorio, false en caso contrario
     */
    public boolean esAuditorio() {
        return tipo != null && tipo.toUpperCase().contains("AUDITORIO");
    }

    /**
     * Verifica si la sala es de tipo oficina.
     *
     * @return true si es oficina, false en caso contrario
     */
    public boolean esOficina() {
        return tipo != null && tipo.toUpperCase().contains("OFICINA");
    }

    /**
     * Obtiene la cantidad de PIUs instalados en esta sala.
     *
     * @return Número de PIUs
     */
    public int getCantidadPIUs() {
        return pius != null ? pius.size() : 0;
    }

    /**
     * Verifica si la sala tiene al menos un PIU instalado.
     *
     * @return true si tiene PIUs, false en caso contrario
     */
    public boolean tienePIUs() {
        return getCantidadPIUs() > 0;
    }

    /**
     * Agrega un PIU a la sala.
     *
     * @param piu PIU a agregar
     */
    public void agregarPIU(PIU piu) {
        if (pius == null) {
            pius = new ArrayList<>();
        }
        pius.add(piu);
        piu.setSala(this);
    }

    /**
     * Remueve un PIU de la sala.
     *
     * @param piu PIU a remover
     */
    public void removerPIU(PIU piu) {
        if (pius != null) {
            pius.remove(piu);
            piu.setSala(null);
        }
    }

    /**
     * Agrega un evento a la sala.
     *
     * @param evento Evento a agregar
     */
    public void agregarEvento(Evento evento) {
        if (eventos == null) {
            eventos = new ArrayList<>();
        }
        eventos.add(evento);
        evento.setSala(this);
    }

    /**
     * Remueve un evento de la sala.
     *
     * @param evento Evento a remover
     */
    public void removerEvento(Evento evento) {
        if (eventos != null) {
            eventos.remove(evento);
            evento.setSala(null);
        }
    }

    @Override
    public String toString() {
        return "Sala{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", piso=" + piso +
                ", capacidad=" + capacidad +
                ", tipo='" + tipo + '\'' +
                ", accesible=" + accesible +
                ", disponible=" + disponible +
                ", edificio=" + (edificio != null ? edificio.getCodigo() : "null") +
                '}';
    }
}