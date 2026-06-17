package com.ujjwalpatel.projects.AirBnb_SpringBoot.strategy;

import com.ujjwalpatel.projects.AirBnb_SpringBoot.entity.Inventories.Inventory;
import com.ujjwalpatel.projects.AirBnb_SpringBoot.entity.Rooms.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PricingStrategyTest {

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        Room room = new Room();
        room.setBasePrice(new BigDecimal("100.00"));

        inventory = new Inventory();
        inventory.setRoom(room);
        inventory.setSurgeFactor(new BigDecimal("1.0"));
        inventory.setBookedCount(0);
        inventory.setTotalCount(10);
        inventory.setDate(LocalDate.now().plusMonths(2)); // outside urgency window
        inventory.setPrice(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Base strategy returns the room's base price")
    void baseStrategyReturnsBasePrice() {
        PricingStrategy strategy = new BasePricingStrategy();

        BigDecimal price = strategy.calculatePrice(inventory);

        assertThat(price).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("Surge strategy multiplies the wrapped price by the surge factor")
    void surgeStrategyAppliesSurgeFactor() {
        inventory.setSurgeFactor(new BigDecimal("1.5"));
        PricingStrategy strategy = new SurgePricingStrategy(new BasePricingStrategy());

        BigDecimal price = strategy.calculatePrice(inventory);

        assertThat(price).isEqualByComparingTo("150.00");
    }

    @Test
    @DisplayName("Occupancy strategy adds 20% when occupancy is above 80%")
    void occupancyStrategyAppliesPremiumWhenHighlyBooked() {
        inventory.setBookedCount(9); // 9/10 = 90% > 80%
        PricingStrategy strategy = new OccupancyPricingStrategy(new BasePricingStrategy());

        BigDecimal price = strategy.calculatePrice(inventory);

        assertThat(price).isEqualByComparingTo("120.00");
    }

    @Test
    @DisplayName("Occupancy strategy leaves price unchanged at or below 80% occupancy")
    void occupancyStrategyNoPremiumWhenLowOccupancy() {
        inventory.setBookedCount(5); // 5/10 = 50%
        PricingStrategy strategy = new OccupancyPricingStrategy(new BasePricingStrategy());

        BigDecimal price = strategy.calculatePrice(inventory);

        assertThat(price).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("Urgency strategy adds 15% for dates within the next 7 days")
    void urgencyStrategyAppliesPremiumWithinWindow() {
        inventory.setDate(LocalDate.now().plusDays(3));
        PricingStrategy strategy = new UrgencyPricingStrategy(new BasePricingStrategy());

        BigDecimal price = strategy.calculatePrice(inventory);

        assertThat(price).isEqualByComparingTo("115.00");
    }

    @Test
    @DisplayName("Urgency strategy leaves price unchanged for far-off dates")
    void urgencyStrategyNoPremiumOutsideWindow() {
        inventory.setDate(LocalDate.now().plusDays(30));
        PricingStrategy strategy = new UrgencyPricingStrategy(new BasePricingStrategy());

        BigDecimal price = strategy.calculatePrice(inventory);

        assertThat(price).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("Decorators compose: surge then occupancy stack multiplicatively")
    void decoratorsComposeMultiplicatively() {
        inventory.setSurgeFactor(new BigDecimal("1.5")); // 100 -> 150
        inventory.setBookedCount(9);                     // 150 -> 180 (x1.2)

        PricingStrategy strategy =
                new OccupancyPricingStrategy(
                        new SurgePricingStrategy(
                                new BasePricingStrategy()));

        BigDecimal price = strategy.calculatePrice(inventory);

        assertThat(price).isEqualByComparingTo("180.00");
    }
}
