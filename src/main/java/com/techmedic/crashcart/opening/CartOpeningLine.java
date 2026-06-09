package com.techmedic.crashcart.opening;

import com.techmedic.crashcart.item.ItemCatalog;
import com.techmedic.crashcart.item.ItemLot;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "cart_opening_lines")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartOpeningLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opening_id", nullable = false)
    private CartOpening opening;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_catalog_id", nullable = false)
    private ItemCatalog itemCatalog;

    // Lote escaneado con código de barras interno; null para equipos sin lote
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_lot_id")
    private ItemLot itemLot;

    // Para entrada manual cuando el lote no está pre-registrado
    @Size(max = 50)
    @Column(name = "lot_number_manual", length = 50)
    private String lotNumberManual;

    @Column(name = "expiration_date_manual")
    private LocalDate expirationDateManual;

    @Min(0)
    @Column(name = "quantity_found", nullable = false)
    @Builder.Default
    private int quantityFound = 1;

    @Column(nullable = false)
    @Builder.Default
    private boolean present = true;

    // Fecha de mantenimiento preventivo (equipos biomédicos)
    @Column(name = "maintenance_date")
    private LocalDate maintenanceDate;

    @Size(max = 500)
    @Column(length = 500)
    private String observations;
}
