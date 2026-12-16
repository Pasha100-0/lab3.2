package model;

import lombok.ToString;

@ToString(callSuper = true)
public class UserClouds extends Clouds {
    public UserClouds(String name, double basePrice, int type) {
        super(name, basePrice, type);
    }

    public UserClouds(String name, double basePrice, int type, int frequency) {
        super(name, basePrice, type, frequency);
    }

    public UserClouds(String name, double basePrice, int type, int frequency, Tariff tariff) {
        super(name, basePrice, type, frequency, tariff);
    }

    @Override
    public double calculatePrice() {
        double baseAmount = getBasePrice() * getCoeff(getType()) * getFrequency();
        return applyTariff(baseAmount) + optionsCost();
    }
}
