package com.ontariotechu.sofe3980U;


import java.io.FileReader; 
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        String filePath="model_1.csv";
        List<String[]> allData;
        try {
            FileReader filereader = new FileReader(filePath); 
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build(); 
            allData = csvReader.readAll();
        } catch(Exception e) {
            System.out.println( "Error reading the CSV file" );
            return;
        }

        double bceSum = 0;
        int tp = 0, tn = 0, fp = 0, fn = 0;
        int n = allData.size();
        double epsilon = 1e-15; // To prevent log(0)

        for (String[] row : allData) { 
            int y_true = Integer.parseInt(row[0]);
            float y_pred = Float.parseFloat(row[1]);

            // 1. Binary Cross Entropy (BCE)
            // Formula: -(y*log(p) + (1-y)*log(1-p))
            bceSum += -(y_true * Math.log(y_pred + epsilon) + (1 - y_true) * Math.log(1 - y_pred + epsilon));

            // 2. Confusion Matrix Logic (Threshold = 0.5)
            int y_class = (y_pred >= 0.5) ? 1 : 0;
            if (y_true == 1 && y_class == 1) tp++;
            else if (y_true == 0 && y_class == 0) tn++;
            else if (y_true == 0 && y_class == 1) fp++;
            else if (y_true == 1 && y_class == 0) fn++;
        }

        // Metrics Calculations
        double bce = bceSum / n;
        double accuracy = (double)(tp + tn) / n;
        double precision = (tp + fp > 0) ? (double)tp / (tp + fp) : 0;
        double recall = (tp + fn > 0) ? (double)tp / (tp + fn) : 0;
        double f1 = (precision + recall > 0) ? 2 * (precision * recall) / (precision + recall) : 0;
        double auc = calculateAUC(allData);

        // Output Results
        System.out.println("### Binary Classification Evaluation ###");
        System.out.printf("BCE:       %.4f\n", bce);
        System.out.println("\n--- Confusion Matrix ---");
        System.out.printf("TP: %d | FP: %d\n", tp, fp);
        System.out.printf("FN: %d | TN: %d\n", fn, tn);
        System.out.println("------------------------");
        System.out.printf("Accuracy:  %.4f\n", accuracy);
        System.out.printf("Precision: %.4f\n", precision);
        System.out.printf("Recall:    %.4f\n", recall);
        System.out.printf("F1-Score:  %.4f\n", f1);
        System.out.printf("AUC-ROC:   %.4f\n", auc);
    }

    // Simplified AUC Calculation using the Trapezoidal Rule
    private static double calculateAUC(List<String[]> data) {
        data.sort((a, b) -> Float.compare(Float.parseFloat(b[1]), Float.parseFloat(a[1])));
        
        double auc = 0.0;
        int totalPos = 0;
        int totalNeg = 0;
        for (String[] row : data) {
            if (Integer.parseInt(row[0]) == 1) totalPos++;
            else totalNeg++;
        }

        int tp = 0, fp = 0;
        double prevFPR = 0, prevTPR = 0;

        for (String[] row : data) {
            if (Integer.parseInt(row[0]) == 1) tp++;
            else fp++;
            
            double currentTPR = (double) tp / totalPos;
            double currentFPR = (double) fp / totalNeg;
            
            // Area under curve using trapezoids
            auc += (currentFPR - prevFPR) * (currentTPR + prevTPR) / 2.0;
            prevFPR = currentFPR;
            prevTPR = currentTPR;
        }
        return auc;
    }
}
