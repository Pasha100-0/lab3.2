package model;

import lombok.ToString;

@ToString(callSuper = true)
public class CorpClouds extends Clouds {
    public CorpClouds(String name, double basePrice, int type) {
        super(name, basePrice, type);
    }

    public CorpClouds(String name, double basePrice, int type, Tariff tariff) {
        super(name, basePrice, type, 1, tariff);
    }

    @Override
    public double calculatePrice() {
        double baseAmount = getBasePrice() * getCoeff(getType()) * 10;
        return applyTariff(baseAmount) + optionsCost();
    }
}
