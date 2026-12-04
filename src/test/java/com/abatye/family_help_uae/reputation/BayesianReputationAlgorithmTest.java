package com.abatye.family_help_uae.reputation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BayesianReputationAlgorithmTest {

    private static final double GLOBAL_MEAN = 3.0;

    @Test
    @DisplayName("A family with no reviews and no tasks gets the platform mean")
    void noReviewsFallsBackToGlobalMean() {
        assertThat(BayesianReputationAlgorithm.compute(0, 0.0, GLOBAL_MEAN, 0))
                .isEqualByComparingTo("3.00");
    }

    @Test
    @DisplayName("One 5-star review is pulled toward the mean: (5*3 + 1*5) / 6 = 3.33")
    void singleReviewIsPulledTowardMean() {
        assertThat(BayesianReputationAlgorithm.compute(1, 5.0, GLOBAL_MEAN, 0))
                .isEqualByComparingTo("3.33");
    }

    @Test
    @DisplayName("50 reviews at 4.8 outrank 1 review at 5.0")
    void manyGoodReviewsBeatOnePerfectReview() {
        BigDecimal established = BayesianReputationAlgorithm.compute(50, 4.8, GLOBAL_MEAN, 0);
        BigDecimal newcomer = BayesianReputationAlgorithm.compute(1, 5.0, GLOBAL_MEAN, 0);

        assertThat(established).isEqualByComparingTo("4.64");
        assertThat(established).isGreaterThan(newcomer);
    }

    @ParameterizedTest(name = "{0} completed tasks add a bonus of {1}")
    @CsvSource({
            "0,   3.00",
            "5,   3.25",
            "10,  3.50",
            "100, 3.50"
    })
    @DisplayName("Task bonus grows linearly and is capped at +0.5 from 10 tasks")
    void taskBonusIsLinearAndCapped(long completedTasks, String expected) {
        assertThat(BayesianReputationAlgorithm.compute(0, 0.0, GLOBAL_MEAN, completedTasks))
                .isEqualByComparingTo(expected);
    }

    @Test
    @DisplayName("The score never exceeds 5.0, even with a full task bonus")
    void scoreIsClampedToMaximum() {
        assertThat(BayesianReputationAlgorithm.compute(1000, 5.0, 5.0, 10))
                .isEqualByComparingTo("5.00");
    }

    @Test
    @DisplayName("Scores are rounded half-up to two decimals: 23/7 = 3.2857 -> 3.29")
    void scoreIsRoundedToTwoDecimals() {
        BigDecimal score = BayesianReputationAlgorithm.compute(2, 4.0, GLOBAL_MEAN, 0);

        assertThat(score).isEqualByComparingTo("3.29");
        assertThat(score.scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("The average rating is ignored when there are no reviews")
    void averageRatingIsNotValidatedWithoutReviews() {
        assertThat(BayesianReputationAlgorithm.compute(0, 0.0, GLOBAL_MEAN, 0))
                .isEqualByComparingTo("3.00");
    }

    @ParameterizedTest(name = "n={0}, avg={1}, mean={2}, tasks={3} is rejected")
    @CsvSource({
            "-1, 4.0, 3.0,  0",
            "3,  0.5, 3.0,  0",
            "3,  5.5, 3.0,  0",
            "3,  4.0, 0.0,  0",
            "3,  4.0, 6.0,  0",
            "3,  4.0, 3.0, -1"
    })
    @DisplayName("Out-of-range inputs are rejected")
    void invalidInputsAreRejected(int n, double avg, double mean, long tasks) {
        assertThatThrownBy(() -> BayesianReputationAlgorithm.compute(n, avg, mean, tasks))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
