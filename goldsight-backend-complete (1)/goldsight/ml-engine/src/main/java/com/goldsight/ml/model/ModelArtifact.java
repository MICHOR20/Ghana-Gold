package com.goldsight.ml.model;

import java.util.List;

public class ModelArtifact {

    private String version;
    private String algorithm;
    private String modelPath;
    private int trainingSamples;
    private double rmse;
    private double mae;
    private double r2;
    private boolean meetsAccuracyTarget;
    private String trainedAt;
    private List<String> featureNames;

    public ModelArtifact() {}

    public ModelArtifact(String version, String algorithm, String modelPath, int trainingSamples,
                         double rmse, double mae, double r2, boolean meetsAccuracyTarget,
                         String trainedAt, List<String> featureNames) {
        this.version = version;
        this.algorithm = algorithm;
        this.modelPath = modelPath;
        this.trainingSamples = trainingSamples;
        this.rmse = rmse;
        this.mae = mae;
        this.r2 = r2;
        this.meetsAccuracyTarget = meetsAccuracyTarget;
        this.trainedAt = trainedAt;
        this.featureNames = featureNames;
    }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public String getModelPath() { return modelPath; }
    public void setModelPath(String modelPath) { this.modelPath = modelPath; }

    public int getTrainingSamples() { return trainingSamples; }
    public void setTrainingSamples(int trainingSamples) { this.trainingSamples = trainingSamples; }

    public double getRmse() { return rmse; }
    public void setRmse(double rmse) { this.rmse = rmse; }

    public double getMae() { return mae; }
    public void setMae(double mae) { this.mae = mae; }

    public double getR2() { return r2; }
    public void setR2(double r2) { this.r2 = r2; }

    public boolean isMeetsAccuracyTarget() { return meetsAccuracyTarget; }
    public void setMeetsAccuracyTarget(boolean meetsAccuracyTarget) { this.meetsAccuracyTarget = meetsAccuracyTarget; }

    public String getTrainedAt() { return trainedAt; }
    public void setTrainedAt(String trainedAt) { this.trainedAt = trainedAt; }

    public List<String> getFeatureNames() { return featureNames; }
    public void setFeatureNames(List<String> featureNames) { this.featureNames = featureNames; }

    public static ModelArtifactBuilder builder() {
        return new ModelArtifactBuilder();
    }

    public static class ModelArtifactBuilder {
        private String version;
        private String algorithm;
        private String modelPath;
        private int trainingSamples;
        private double rmse;
        private double mae;
        private double r2;
        private boolean meetsAccuracyTarget;
        private String trainedAt;
        private List<String> featureNames;

        public ModelArtifactBuilder version(String version) {
            this.version = version;
            return this;
        }

        public ModelArtifactBuilder algorithm(String algorithm) {
            this.algorithm = algorithm;
            return this;
        }

        public ModelArtifactBuilder modelPath(String modelPath) {
            this.modelPath = modelPath;
            return this;
        }

        public ModelArtifactBuilder trainingSamples(int trainingSamples) {
            this.trainingSamples = trainingSamples;
            return this;
        }

        public ModelArtifactBuilder rmse(double rmse) {
            this.rmse = rmse;
            return this;
        }

        public ModelArtifactBuilder mae(double mae) {
            this.mae = mae;
            return this;
        }

        public ModelArtifactBuilder r2(double r2) {
            this.r2 = r2;
            return this;
        }

        public ModelArtifactBuilder meetsAccuracyTarget(boolean meetsAccuracyTarget) {
            this.meetsAccuracyTarget = meetsAccuracyTarget;
            return this;
        }

        public ModelArtifactBuilder trainedAt(String trainedAt) {
            this.trainedAt = trainedAt;
            return this;
        }

        public ModelArtifactBuilder featureNames(List<String> featureNames) {
            this.featureNames = featureNames;
            return this;
        }

        public ModelArtifact build() {
            return new ModelArtifact(version, algorithm, modelPath, trainingSamples,
                    rmse, mae, r2, meetsAccuracyTarget, trainedAt, featureNames);
        }
    }

    @Override
    public String toString() {
        return "ModelArtifact{" +
                "version='" + version + '\'' +
                ", algorithm='" + algorithm + '\'' +
                ", modelPath='" + modelPath + '\'' +
                ", trainingSamples=" + trainingSamples +
                ", rmse=" + rmse +
                ", mae=" + mae +
                ", r2=" + r2 +
                ", meetsAccuracyTarget=" + meetsAccuracyTarget +
                ", trainedAt='" + trainedAt + '\'' +
                ", featureNames=" + featureNames +
                '}';
    }
}