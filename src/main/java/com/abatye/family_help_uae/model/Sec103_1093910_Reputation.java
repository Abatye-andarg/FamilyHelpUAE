package com.abatye.family_help_uae.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reputation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sec103_1093910_Reputation {

    @Id
    @Column(name = "family_id", nullable = false)
    private Long familyId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "family_id", nullable = false)
    private Sec103_1093910_Family family;

    @Column(name = "avg_rating", nullable = false, precision = 3, scale = 2)
    private java.math.BigDecimal avgRating;

    @Column(name = "total_reviews", nullable = false)
    private Integer totalReviews;

    @Column(name = "completed_tasks", nullable = false)
    private Integer completedTasks;

    @Column(name = "reliability_score", nullable = false, precision = 5, scale = 2)
    private java.math.BigDecimal reliabilityScore;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;
}
