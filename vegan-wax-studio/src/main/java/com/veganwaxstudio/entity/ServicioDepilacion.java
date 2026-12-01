package com.veganwaxstudio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// Entidad que representa los servicios de depilación ofrecidos por el centro.
@Entity
@Table(
    name = "servicio_depilacion",
    uniqueConstraints = {
        // Evita registrar dos servicios con el mismo nombre y género.
        @UniqueConstraint(
            columnNames = {"nombre", "genero"}
        )
    }
)
public class ServicioDepilacion {

    // Identificador único del servicio, generado automáticamente.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre del servicio, obligatorio y con un máximo de 100 caracteres.
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nombre;

    // Descripción del servicio, obligatoria y con un máximo de 255 caracteres.
    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String descripcion;

    // Género al que corresponde el servicio: HOMBRE o MUJER.
    @NotNull(message = "El género es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Genero genero;

    // Precio del servicio, obligatorio y superior a cero.
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    // Duración estimada del servicio en minutos, obligatoria y positiva.
    @NotNull(message = "La duración es obligatoria")
    @Positive(message = "La duración debe ser mayor que cero")
    @Column(nullable = false)
    private Integer duracionMinutos;

    // Indica si el servicio está disponible o ha sido desactivado.
    @Column(nullable = false)
    private Boolean activo = true;

    // Constructor vacío requerido por JPA.
    public ServicioDepilacion() {
    }

    // Devuelve el identificador del servicio.
    public Long getId() {
        return id;
    }

    // Establece el identificador del servicio.
    public void setId(Long id) {
        this.id = id;
    }

    // Devuelve el nombre del servicio.
    public String getNombre() {
        return nombre;
    }

    // Establece el nombre del servicio.
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Devuelve la descripción del servicio.
    public String getDescripcion() {
        return descripcion;
    }

    // Establece la descripción del servicio.
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    // Devuelve el género asociado al servicio.
    public Genero getGenero() {
        return genero;
    }

    // Establece el género asociado al servicio.
    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    // Devuelve el precio del servicio.
    public BigDecimal getPrecio() {
        return precio;
    }

    // Establece el precio del servicio.
    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    // Devuelve la duración del servicio en minutos.
    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    // Establece la duración del servicio en minutos.
    public void setDuracionMinutos(Integer duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    // Devuelve el estado de activación del servicio.
    public Boolean getActivo() {
        return activo;
    }

    // Establece el estado de activación del servicio.
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
