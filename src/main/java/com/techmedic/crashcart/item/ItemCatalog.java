package com.techmedic.crashcart.item;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "item_catalog")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemCatalog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ItemCategory category;

    @Size(max = 50)
    @Column(name = "invima_registry", length = 50)
    private String invimaRegistry;

    // Código de inventario institucional para equipos biomédicos (ej: TM-UG-026)
    @Size(max = 30)
    @Column(name = "inventory_code", length = 30)
    private String inventoryCode;

    // Indica si este ítem requiere registro de lote y vencimiento
    @Column(name = "requires_lot", nullable = false)
    @Builder.Default
    private boolean requiresLot = true;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
