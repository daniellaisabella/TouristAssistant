package org.example.touristassistant.model;

public class WeatherData {
    private double temperature;
    private String condition;

    public WeatherData(String condition, double temperature) {
        this.condition = condition;
        this.temperature = temperature;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }
}
