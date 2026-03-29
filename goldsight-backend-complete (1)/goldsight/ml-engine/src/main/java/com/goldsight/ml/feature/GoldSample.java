package com.goldsight.ml.feature;

import java.util.Arrays;
import java.util.List;

/**
 * GoldSample — Represents one geological sample with features and actual yield.
 */
public class GoldSample {

    private double depth;
    private double latitude;
    private double longitude;
    private double rockType;
    private double sulfideContent;
    private double quartzVeins;
    private double weatheringDegree;
    private double actualYieldGramsPerTon;

    public GoldSample() {}

    public GoldSample(double depth, double latitude, double longitude, double rockType,
                      double sulfideContent, double quartzVeins, double weatheringDegree,
                      double actualYieldGramsPerTon) {
        this.depth = depth;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rockType = rockType;
        this.sulfideContent = sulfideContent;
        this.quartzVeins = quartzVeins;
        this.weatheringDegree = weatheringDegree;
        this.actualYieldGramsPerTon = actualYieldGramsPerTon;
    }

    public double getDepth() { return depth; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getRockType() { return rockType; }
    public double getSulfideContent() { return sulfideContent; }
    public double getQuartzVeins() { return quartzVeins; }
    public double getWeatheringDegree() { return weatheringDegree; }
    public double getActualYieldGramsPerTon() { return actualYieldGramsPerTon; }

    public void setDepth(double depth) { this.depth = depth; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setRockType(double rockType) { this.rockType = rockType; }
    public void setSulfideContent(double sulfideContent) { this.sulfideContent = sulfideContent; }
    public void setQuartzVeins(double quartzVeins) { this.quartzVeins = quartzVeins; }
    public void setWeatheringDegree(double weatheringDegree) { this.weatheringDegree = weatheringDegree; }
    public void setActualYieldGramsPerTon(double actualYieldGramsPerTon) { this.actualYieldGramsPerTon = actualYieldGramsPerTon; }

    /**
     * Returns an expanded feature array with polynomial and interaction terms
     * to improve linear model expressiveness.
     *
     * Original (7):  depth, latitude, longitude, rockType, sulfideContent, quartzVeins, weatheringDegree
     * Squared (4):   depth^2, sulfideContent^2, quartzVeins^2, weatheringDegree^2
     * Interactions (6): sulfide*quartz, sulfide*depth, sulfide*weathering,
     *                   quartz*depth, quartz*weathering, depth*weathering
     * Total: 17 features
     */
    public double[] toFeatureArray() {
        return new double[] {
                // Original features
                depth, latitude, longitude, rockType,
                sulfideContent, quartzVeins, weatheringDegree,

                // Squared terms (non-linear relationships)
                depth * depth,
                sulfideContent * sulfideContent,
                quartzVeins * quartzVeins,
                weatheringDegree * weatheringDegree,

                // Interaction terms (combined geological effects)
                sulfideContent * quartzVeins,
                sulfideContent * depth,
                sulfideContent * weatheringDegree,
                quartzVeins * depth,
                quartzVeins * weatheringDegree,
                depth * weatheringDegree
        };
    }

    public static List<String> featureNames() {
        return Arrays.asList(
                // Original
                "depth", "latitude", "longitude", "rockType",
                "sulfideContent", "quartzVeins", "weatheringDegree",
                // Squared
                "depth^2", "sulfideContent^2", "quartzVeins^2", "weatheringDegree^2",
                // Interactions
                "sulfideContent*quartzVeins", "sulfideContent*depth",
                "sulfideContent*weatheringDegree", "quartzVeins*depth",
                "quartzVeins*weatheringDegree", "depth*weatheringDegree"
        );
    }

    @Override
    public String toString() {
        return "GoldSample{" +
                "depth=" + depth + ", latitude=" + latitude + ", longitude=" + longitude +
                ", rockType=" + rockType + ", sulfideContent=" + sulfideContent +
                ", quartzVeins=" + quartzVeins + ", weatheringDegree=" + weatheringDegree +
                ", actualYieldGramsPerTon=" + actualYieldGramsPerTon + '}';
    }
}
