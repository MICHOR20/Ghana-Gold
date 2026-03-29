package com.goldsight.ml.model;

public class ModelEvaluationResult {

    private String algorithm;
    private double rmse;
    private double mae;
    private double r2;

    public ModelEvaluationResult() {}

    public ModelEvaluationResult(String algorithm, double rmse, double mae, double r2) {
        this.algorithm = algorithm;
        this.rmse = rmse;
        this.mae = mae;
        this.r2 = r2;
    }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public double getRmse() { return rmse; }
    public void setRmse(double rmse) { this.rmse = rmse; }

    public double getMae() { return mae; }
    public void setMae(double mae) { this.mae = mae; }

    public double getR2() { return r2; }
    public void setR2(double r2) { this.r2 = r2; }

    @Override
    public String toString() {
        return "ModelEvaluationResult{" +
                "algorithm='" + algorithm + '\'' +
                ", rmse=" + rmse +
                ", mae=" + mae +
                ", r2=" + r2 +
                '}';
    }
}