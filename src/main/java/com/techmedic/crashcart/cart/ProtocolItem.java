package com.techmedic.crashcart.cart;

import com.techmedic.crashcart.item.ItemCatalog;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "protocol_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"protocol_id", "item_catalog_id"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProtocolItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "protocol_id", nullable = false)
    private CartProtocol protocol;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_catalog_id", nullable = false)
    private ItemCatalog itemCatalog;

    @Min(1)
    @Column(name = "required_quantity", nullable = false)
    private int requiredQuantity;

    @Size(max = 300)
    @Column(length = 300)
    private String notes;
}
