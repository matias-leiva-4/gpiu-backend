package cl.usach.gpiu.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
 * Entidad que representa una unidad organizacional de la universidad.
 * Puede ser: facultad, departamento, escuela, dirección, vicerrectoría, etc.
 * Estas unidades son responsables de crear y validar contenidos institucionales.
 */
@Entity
@Table(name = "unidades_organizacionales", indexes = {
        @Index(name = "idx_unidad_codigo", columnList = "codigo"),
        @Index(name = "idx_unidad_tipo", columnList = "tipo"),
        @Index(name = "idx_unidad_nombre", columnList = "nombre")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnidadOrganizacional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único de la unidad organizacional
     * Ejemplos: "FINF" (Facultad de Ingeniería), "DIIC" (Depto. Ing. Informática)
     */
    @NotBlank(message = "El código de la unidad organizacional es obligatorio")
    @Column(unique = true, nullable = false, length = 20)
    private String codigo;

    /**
     * Nombre de la unidad organizacional
     * Ejemplo: "Facultad de Ingeniería", "Departamento de Ingeniería Informática"
     */
    @NotBlank(message = "El nombre de la unidad organizacional es obligatorio")
    @Column(nullable = false, length = 200)
    private String nombre;

    /**
     * Tipo de unidad organizacional
     * Ejemplos: "FACULTAD", "DEPARTAMENTO", "ESCUELA", "DIRECCION", "VICERRECTORIA"
     */
    @NotBlank(message = "El tipo de unidad organizacional es obligatorio")
    @Column(nullable = false, length = 50)
    private String tipo;

    /**
     * Descripción de la unidad organizacional
     */
    @Column(length = 1000)
    private String descripcion;

    /**
     * Email institucional de contacto de la unidad
     */
    @Column(length = 100)
    private String email;

    /**
     * Teléfono de contacto de la unidad
     */
    @Column(length = 20)
    private String telefono;

    /**
     * Sitio web de la unidad organizacional
     */
    @Column(length = 255)
    private String sitioWeb;

    /**
     * Indica si la unidad está activa
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean activa = true;

    /**
     * Unidad organizacional padre (para jerarquía)
     * Ejemplo: Un departamento pertenece a una facultad
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_padre_id")
    private UnidadOrganizacional unidadPadre;

    /**
     * Lista de unidades organizacionales hijas
     */
    @OneToMany(mappedBy = "unidadPadre", cascade = CascadeType.ALL)
    @Builder.Default
    private List<UnidadOrganizacional> unidadesHijas = new ArrayList<>();

    /**
     * Usuario responsable de la unidad organizacional
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Usuario responsable;

    /**
     * Lista de contenidos creados por esta unidad organizacional
     */
    @OneToMany(mappedBy = "unidadOrganizacional", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Contenido> contenidos = new ArrayList<>();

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
     * Verifica si la unidad es de tipo facultad.
     *
     * @return true si es facultad, false en caso contrario
     */
    public boolean esFacultad() {
        return tipo != null && tipo.toUpperCase().contains("FACULTAD");
    }

    /**
     * Verifica si la unidad es de tipo departamento.
     *
     * @return true si es departamento, false en caso contrario
     */
    public boolean esDepartamento() {
        return tipo != null && tipo.toUpperCase().contains("DEPARTAMENTO");
    }

    /**
     * Verifica si la unidad es de tipo escuela.
     *
     * @return true si es escuela, false en caso contrario
     */
    public boolean esEscuela() {
        return tipo != null && tipo.toUpperCase().contains("ESCUELA");
    }

    /**
     * Verifica si la unidad es de tipo dirección.
     *
     * @return true si es dirección, false en caso contrario
     */
    public boolean esDireccion() {
        return tipo != null && tipo.toUpperCase().contains("DIRECCION");
    }

    /**
     * Verifica si la unidad es de tipo vicerrectoría.
     *
     * @return true si es vicerrectoría, false en caso contrario
     */
    public boolean esVicerrectoria() {
        return tipo != null && tipo.toUpperCase().contains("VICERRECTORIA");
    }

    /**
     * Verifica si la unidad tiene una unidad padre.
     *
     * @return true si tiene unidad padre, false en caso contrario
     */
    public boolean tieneUnidadPadre() {
        return unidadPadre != null;
    }

    /**
     * Verifica si la unidad tiene unidades hijas.
     *
     * @return true si tiene unidades hijas, false en caso contrario
     */
    public boolean tieneUnidadesHijas() {
        return unidadesHijas != null && !unidadesHijas.isEmpty();
    }

    /**
     * Obtiene el nombre completo de la unidad incluyendo la jerarquía.
     * Ejemplo: "Facultad de Ingeniería > Departamento de Ingeniería Informática"
     *
     * @return Nombre completo con jerarquía
     */
    public String getNombreCompleto() {
        if (unidadPadre != null) {
            return unidadPadre.getNombre() + " > " + nombre;
        }
        return nombre;
    }

    /**
     * Obtiene el nivel jerárquico de la unidad (0 = raíz, 1 = primer nivel, etc.).
     *
     * @return Nivel jerárquico
     */
    public int getNivelJerarquico() {
        if (unidadPadre == null) {
            return 0;
        }
        return 1 + unidadPadre.getNivelJerarquico();
    }

    /**
     * Obtiene la cantidad de unidades hijas directas.
     *
     * @return Número de unidades hijas
     */
    public int getCantidadUnidadesHijas() {
        return unidadesHijas != null ? unidadesHijas.size() : 0;
    }

    /**
     * Obtiene la cantidad de contenidos creados por esta unidad.
     *
     * @return Número de contenidos
     */
    public int getCantidadContenidos() {
        return contenidos != null ? contenidos.size() : 0;
    }

    /**
     * Agrega una unidad hija a esta unidad.
     *
     * @param unidadHija Unidad hija a agregar
     */
    public void agregarUnidadHija(UnidadOrganizacional unidadHija) {
        if (unidadesHijas == null) {
            unidadesHijas = new ArrayList<>();
        }
        unidadesHijas.add(unidadHija);
        unidadHija.setUnidadPadre(this);
    }

    /**
     * Remueve una unidad hija de esta unidad.
     *
     * @param unidadHija Unidad hija a remover
     */
    public void removerUnidadHija(UnidadOrganizacional unidadHija) {
        if (unidadesHijas != null) {
            unidadesHijas.remove(unidadHija);
            unidadHija.setUnidadPadre(null);
        }
    }

    /**
     * Agrega un contenido a esta unidad.
     *
     * @param contenido Contenido a agregar
     */
    public void agregarContenido(Contenido contenido) {
        if (contenidos == null) {
            contenidos = new ArrayList<>();
        }
        contenidos.add(contenido);
        contenido.setUnidadOrganizacional(this);
    }

    /**
     * Verifica si la unidad tiene información de contacto completa.
     *
     * @return true si tiene email y teléfono, false en caso contrario
     */
    public boolean tieneContactoCompleto() {
        return email != null && !email.isBlank() &&
                telefono != null && !telefono.isBlank();
    }

    @Override
    public String toString() {
        return "UnidadOrganizacional{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + tipo + '\'' +
                ", activa=" + activa +
                ", unidadPadre=" + (unidadPadre != null ? unidadPadre.getCodigo() : "null") +
                ", responsable=" + (responsable != null ? responsable.getNombreCompleto() : "null") +
                '}';
    }
}