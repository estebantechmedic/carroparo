package com.techmedic.crashcart.item;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "item_lots",
        uniqueConstraints = @UniqueConstraint(columnNames = {"item_catalog_id", "lot_number"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_catalog_id", nullable = false)
    private ItemCatalog itemCatalog;

    @NotBlank
    @Size(max = 50)
    @Column(name = "lot_number", nullable = false, length = 50)
    private String lotNumber;

    @NotNull
    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    // Código de barras interno generado por la aplicación (ej: CP-00001234)
    @Column(name = "internal_barcode", unique = true, length = 20)
    private String internalBarcode;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
