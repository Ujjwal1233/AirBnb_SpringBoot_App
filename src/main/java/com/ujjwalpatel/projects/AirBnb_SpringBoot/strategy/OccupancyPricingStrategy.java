package com.ujjwalpatel.projects.AirBnb_SpringBoot.strategy;

import com.ujjwalpatel.projects.AirBnb_SpringBoot.entity.Inventories.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;


@RequiredArgsConstructor
public class OccupancyPricingStrategy implements PricingStrategy{
    private final PricingStrategy wrapped;
    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        double occupancyRate = (double) inventory.getBookedCount() /inventory.getTotalCount();
        if(occupancyRate > 0.8){
            return price.multiply(BigDecimal.valueOf(1.2));

        }
        return price;
    }
}
