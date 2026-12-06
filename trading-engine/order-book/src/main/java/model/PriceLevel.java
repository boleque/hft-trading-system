package model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class PriceLevel {
    private final long price;

    @Setter
    private long quantity;
}
