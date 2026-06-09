package com.techmedic.crashcart.opening;

import com.techmedic.crashcart.cart.Cart;
import com.techmedic.crashcart.user.AppUser;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cart_openings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartOpening {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @NotNull
    @Column(name = "opening_date", nullable = false)
    private LocalDate openingDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "opening_reason", nullable = false, length = 40)
    private OpeningReason openingReason;

    @Size(max = 200)
    @Column(name = "other_reason_detail", length = 200)
    private String otherReasonDetail;

    @Size(max = 30)
    @Column(name = "opening_lock_number", length = 30)
    private String openingLockNumber;

    @Size(max = 30)
    @Column(name = "closing_lock_number", length = 30)
    private String closingLockNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_id")
    private AppUser verifiedBy;

    // La persona que presencia puede no ser usuario del sistema
    @Size(max = 100)
    @Column(name = "witnessed_by_name", length = 100)
    private String witnessedByName;

    @Size(max = 100)
    @Column(name = "witnessed_by_position", length = 100)
    private String witnessedByPosition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OpeningStatus status = OpeningStatus.IN_PROGRESS;

    @Size(max = 500)
    @Column(length = 500)
    private String notes;

    @OneToMany(mappedBy = "opening", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CartOpeningLine> lines = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}
