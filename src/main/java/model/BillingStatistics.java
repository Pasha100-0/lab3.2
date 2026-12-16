package model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class BillingStatistics {
    private long totalSubscriptions;
    private long premiumSubscriptions;
    private double totalRevenue;
}
