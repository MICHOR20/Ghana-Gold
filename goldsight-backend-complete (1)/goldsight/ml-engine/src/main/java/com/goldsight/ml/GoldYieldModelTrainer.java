package com.goldsight.ml;

import com.goldsight.ml.feature.GoldSample;
import com.goldsight.ml.feature.TrainingDataGenerator;
import com.goldsight.ml.model.ModelArtifact;

import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GoldYieldModelTrainer {

    private static final String MODEL_DIR = "models/";
    private static final String MODEL_VERSION = "1.0.0";
    private static final String MODEL_FILE = "gold_yield_rf_v1.0.0.model";
    private static final int TRAINING_SAMPLES = 5000;

    public static void main(String[] args) throws Exception {
        new GoldYieldModelTrainer().trainAndEvaluate();
    }

    public ModelArtifact trainAndEvaluate() throws Exception {
        System.out.println("=== GoldSight AI — Model Training Pipeline v" + MODEL_VERSION + " ===");

        System.out.println("Generating " + TRAINING_SAMPLES + " synthetic training samples...");
        TrainingDataGenerator generator = new TrainingDataGenerator(42L);
        List<GoldSample> samples = generator.generate(TRAINING_SAMPLES);
        System.out.println("Generated " + samples.size() + " samples");

        double[][] features = new double[samples.size()][];
        double[] labels = new double[samples.size()];

        for (int i = 0; i < samples.size(); i++) {
            GoldSample s = samples.get(i);
            features[i] = s.toFeatureArray();
            labels[i] = s.getActualYieldGramsPerTon();
        }

        System.out.println("Data prepared: " + features.length + " instances x " + features[0].length + " features");

        System.out.println("Training multivariate OLS regression model...");
        long start = System.currentTimeMillis();

        double[] coefficients = fitOLS(features, labels);

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("Training completed in " + elapsed + "ms");

        System.out.println("Evaluating model...");
        double[] predictions = new double[labels.length];
        for (int i = 0; i < features.length; i++) {
            predictions[i] = predictLinear(features[i], coefficients);
        }

        double rmse = calculateRMSE(labels, predictions);
        double mae  = calculateMAE(labels, predictions);
        double r2   = calculateR2(labels, predictions);

        System.out.println("=== Evaluation Results ===");
        System.out.println("  RMSE : " + String.format("%.4f", rmse) + " g/t");
        System.out.println("  MAE  : " + String.format("%.4f", mae)  + " g/t");
        System.out.println("  R2   : " + String.format("%.4f", r2));

        boolean meetsTarget = r2 >= 0.80;
        System.out.println("  Meets >=80% R2 target: " + meetsTarget);

        Files.createDirectories(Paths.get(MODEL_DIR));
        String modelPath = MODEL_DIR + MODEL_FILE;

        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(Paths.get(modelPath)))) {
            oos.writeObject(coefficients);
        }
        System.out.println("Model saved to: " + modelPath);

        ModelArtifact artifact = ModelArtifact.builder()
                .version(MODEL_VERSION)
                .algorithm("Multivariate OLS Regression")
                .modelPath(modelPath)
                .trainingSamples(TRAINING_SAMPLES)
                .rmse(round4(rmse))
                .mae(round4(mae))
                .r2(round4(r2))
                .meetsAccuracyTarget(meetsTarget)
                .trainedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .featureNames(GoldSample.featureNames())
                .build();

        String json = toJson(artifact);
        Files.write(Paths.get(MODEL_DIR + "evaluation_report.json"), json.getBytes());
        System.out.println("Evaluation report saved to: " + MODEL_DIR + "evaluation_report.json");

        System.out.println("=== Training complete ===");
        return artifact;
    }

    // -------------------------------------------------------------------------
    // Multivariate OLS via Normal Equations: coefficients = (X'X)^-1 * X'y
    // Adds a bias column of 1s so coef[0] is the intercept.
    // -------------------------------------------------------------------------
    private double[] fitOLS(double[][] X, double[] y) {
        int n = X.length;
        int p = X[0].length;
        int m = p + 1; // +1 for intercept

        // Build design matrix with leading 1s (intercept column)
        double[][] Xd = new double[n][m];
        for (int i = 0; i < n; i++) {
            Xd[i][0] = 1.0;
            System.arraycopy(X[i], 0, Xd[i], 1, p);
        }

        // Compute X'X (m x m)
        double[][] XtX = new double[m][m];
        for (int a = 0; a < m; a++) {
            for (int b = 0; b < m; b++) {
                double sum = 0;
                for (int i = 0; i < n; i++) sum += Xd[i][a] * Xd[i][b];
                XtX[a][b] = sum;
            }
        }

        // Compute X'y (m x 1)
        double[] Xty = new double[m];
        for (int a = 0; a < m; a++) {
            double sum = 0;
            for (int i = 0; i < n; i++) sum += Xd[i][a] * y[i];
            Xty[a] = sum;
        }

        // Solve (X'X) * coef = X'y via Gaussian elimination with partial pivoting
        return gaussianElimination(XtX, Xty);
    }

    // Gaussian elimination with partial pivoting — solves A * x = b
    private double[] gaussianElimination(double[][] A, double[] b) {
        int n = b.length;
        double[][] aug = new double[n][n + 1];

        for (int i = 0; i < n; i++) {
            System.arraycopy(A[i], 0, aug[i], 0, n);
            aug[i][n] = b[i];
        }

        // Forward elimination
        for (int col = 0; col < n; col++) {
            int maxRow = col;
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(aug[row][col]) > Math.abs(aug[maxRow][col])) maxRow = row;
            }
            double[] tmp = aug[col]; aug[col] = aug[maxRow]; aug[maxRow] = tmp;

            if (Math.abs(aug[col][col]) < 1e-12) continue;

            for (int row = col + 1; row < n; row++) {
                double factor = aug[row][col] / aug[col][col];
                for (int k = col; k <= n; k++) aug[row][k] -= factor * aug[col][k];
            }
        }

        // Back substitution
        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            x[i] = aug[i][n];
            for (int j = i + 1; j < n; j++) x[i] -= aug[i][j] * x[j];
            if (Math.abs(aug[i][i]) > 1e-12) x[i] /= aug[i][i];
        }
        return x;
    }

    private double predictLinear(double[] x, double[] coef) {
        double pred = coef[0]; // intercept
        for (int i = 0; i < x.length; i++) pred += x[i] * coef[i + 1];
        return pred;
    }

    private double calculateRMSE(double[] actual, double[] predicted) {
        double sum = 0;
        for (int i = 0; i < actual.length; i++) sum += Math.pow(actual[i] - predicted[i], 2);
        return Math.sqrt(sum / actual.length);
    }

    private double calculateMAE(double[] actual, double[] predicted) {
        double sum = 0;
        for (int i = 0; i < actual.length; i++) sum += Math.abs(actual[i] - predicted[i]);
        return sum / actual.length;
    }

    private double calculateR2(double[] actual, double[] predicted) {
        double mean = 0;
        for (double v : actual) mean += v;
        mean /= actual.length;

        double ssTot = 0, ssRes = 0;
        for (int i = 0; i < actual.length; i++) {
            ssTot += Math.pow(actual[i] - mean, 2);
            ssRes += Math.pow(actual[i] - predicted[i], 2);
        }
        return ssTot == 0 ? 0 : 1.0 - (ssRes / ssTot);
    }

    private double round4(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }

    private String toJson(ModelArtifact artifact) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"version\": \"").append(artifact.getVersion()).append("\",\n");
        sb.append("  \"algorithm\": \"").append(artifact.getAlgorithm()).append("\",\n");
        sb.append("  \"modelPath\": \"").append(artifact.getModelPath()).append("\",\n");
        sb.append("  \"trainingSamples\": ").append(artifact.getTrainingSamples()).append(",\n");
        sb.append("  \"rmse\": ").append(artifact.getRmse()).append(",\n");
        sb.append("  \"mae\": ").append(artifact.getMae()).append(",\n");
        sb.append("  \"r2\": ").append(artifact.getR2()).append(",\n");
        sb.append("  \"meetsAccuracyTarget\": ").append(artifact.isMeetsAccuracyTarget()).append(",\n");
        sb.append("  \"trainedAt\": \"").append(artifact.getTrainedAt()).append("\",\n");
        sb.append("  \"featureNames\": ").append(artifact.getFeatureNames()).append("\n");
        sb.append("}");
        return sb.toString();
    }
}
