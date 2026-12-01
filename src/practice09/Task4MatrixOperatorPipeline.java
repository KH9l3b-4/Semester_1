package practice09;

import java.util.Locale;

/**
 * Завдання 4: конвеєр матричних операторів.
 */

public class Task4MatrixOperatorPipeline {

    public static void main(String[] args) {
        System.out.println("================ КОНВЕЄР МАТРИЧНИХ ОПЕРАТОРІВ ================");

        double[][] source = {
                {1.0, 2.0},
                {3.0, 4.0}
        };
        EncapsulatedMatrix initial = new EncapsulatedMatrix(source);

        // Перевірка глибокого захисного копіювання вхідного масиву.
        source[0][0] = 999.0;
        System.out.println("[ПЕРЕВІРКА ЗАХИСНОГО КОПІЮВАННЯ]: зовнішній масив змінено, "
                + "матриця всередині об'єкта не змінилася.");
        System.out.println("[ВХІДНА МАТРИЦЯ X0]:");
        System.out.println(initial);

        MatrixPipeline pipeline = new MatrixPipeline("Основний конвеєр");
        pipeline.addStage(new ScaleMatrixOperator(2.0));
        pipeline.addStage(new TransposeMatrixOperator());
        pipeline.addStage(new DiagonalShiftOperator(3.0));
        pipeline.addStage(new MultiplyByMatrixOperator(new EncapsulatedMatrix(new double[][]{
                {1.0, 0.0},
                {0.0, 1.0}
        })));

        EncapsulatedMatrix result = pipeline.runPipeline(initial);
        System.out.println("[ФІНАЛЬНИЙ РЕЗУЛЬТАТ]:");
        System.out.println(result);
    }
}

final class EncapsulatedMatrix {
    private final int rows;
    private final int cols;
    private final double[][] grid;

    public EncapsulatedMatrix(double[][] source) {
        if (source == null || source.length == 0 || source[0] == null || source[0].length == 0) {
            throw new IllegalArgumentException("Матриця не може бути порожньою");
        }

        this.rows = source.length;
        this.cols = source[0].length;
        this.grid = new double[rows][cols];

        for (int row = 0; row < rows; row++) {
            if (source[row] == null || source[row].length != cols) {
                throw new IllegalArgumentException("Матриця повинна бути прямокутною");
            }
            for (int column = 0; column < cols; column++) {
                if (!Double.isFinite(source[row][column])) {
                    throw new IllegalArgumentException("Елементи матриці мають бути скінченними числами");
                }
            }
            System.arraycopy(source[row], 0, grid[row], 0, cols);
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public double[][] getGridCopy() {
        double[][] copy = new double[rows][cols];
        for (int row = 0; row < rows; row++) {
            System.arraycopy(grid[row], 0, copy[row], 0, cols);
        }
        return copy;
    }

    public double getElement(int row, int column) {
        checkIndexes(row, column);
        return grid[row][column];
    }

    public boolean isSquare() {
        return rows == cols;
    }

    public double getTrace() {
        requireSquare("слід");
        double trace = 0.0;
        for (int i = 0; i < rows; i++) {
            trace += grid[i][i];
        }
        return trace;
    }

    public double getFrobeniusNorm() {
        double sumOfSquares = 0.0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < cols; column++) {
                sumOfSquares += grid[row][column] * grid[row][column];
            }
        }
        return Math.sqrt(sumOfSquares);
    }

    public double getDeterminant() {
        requireSquare("визначник");
        if (rows == 1) {
            return grid[0][0];
        }
        if (rows == 2) {
            return grid[0][0] * grid[1][1] - grid[0][1] * grid[1][0];
        }
        if (rows == 3) {
            double a = grid[0][0];
            double b = grid[0][1];
            double c = grid[0][2];
            double d = grid[1][0];
            double e = grid[1][1];
            double f = grid[1][2];
            double g = grid[2][0];
            double h = grid[2][1];
            double i = grid[2][2];
            return a * (e * i - f * h) - b * (d * i - f * g) + c * (d * h - e * g);
        }
        throw new IllegalStateException("Визначник підтримується лише для матриць 1x1, 2x2 та 3x3");
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append(String.format(Locale.US, "Матриця (%dx%d | Норма Фробеніуса: %.2f",
                rows, cols, getFrobeniusNorm()));
        if (isSquare()) {
            result.append(String.format(Locale.US, " | Слід: %.2f | det: %.2f", getTrace(), getDeterminant()));
        }
        result.append("):\n");

        for (int row = 0; row < rows; row++) {
            result.append("  [");
            for (int column = 0; column < cols; column++) {
                result.append(String.format(Locale.US, "%8.2f", grid[row][column]));
            }
            result.append(" ]\n");
        }
        return result.toString().stripTrailing();
    }

    private void checkIndexes(int row, int column) {
        if (row < 0 || row >= rows || column < 0 || column >= cols) {
            throw new IndexOutOfBoundsException(
                    String.format("Індекс поза межами: (%d, %d)", row, column));
        }
    }

    private void requireSquare(String operation) {
        if (!isSquare()) {
            throw new IllegalStateException("Операція '" + operation + "' потребує квадратної матриці");
        }
    }
}

abstract class AbstractMatrixOperator {
    private final String operatorName;

    protected AbstractMatrixOperator(String operatorName) {
        if (operatorName == null || operatorName.isBlank()) {
            throw new IllegalArgumentException("Назва оператора не може бути порожньою");
        }
        this.operatorName = operatorName.trim();
    }

    public String getOperatorName() {
        return operatorName;
    }

    public abstract boolean isApplicable(EncapsulatedMatrix input);

    public abstract EncapsulatedMatrix apply(EncapsulatedMatrix input);

    public final EncapsulatedMatrix executeSafely(EncapsulatedMatrix input) {
        if (input == null) {
            System.out.println("Оператор '" + operatorName + "' пропущено: вхідна матриця null.");
            return null;
        }
        if (!isApplicable(input)) {
            System.out.println("Оператор '" + operatorName + "' несумісний із поточною матрицею; "
                    + "вхідні дані залишено без змін.");
            return input;
        }
        return apply(input);
    }
}

final class ScaleMatrixOperator extends AbstractMatrixOperator {
    private final double scaleFactor;

    public ScaleMatrixOperator(double scaleFactor) {
        super(String.format(Locale.US, "Scale(x%.1f)", scaleFactor));
        if (!Double.isFinite(scaleFactor)) {
            throw new IllegalArgumentException("Множник має бути скінченним числом");
        }
        this.scaleFactor = scaleFactor;
    }

    @Override
    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null;
    }

    @Override
    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] source = input.getGridCopy();
        for (int row = 0; row < source.length; row++) {
            for (int column = 0; column < source[row].length; column++) {
                source[row][column] *= scaleFactor;
            }
        }
        return new EncapsulatedMatrix(source);
    }
}

final class TransposeMatrixOperator extends AbstractMatrixOperator {
    public TransposeMatrixOperator() {
        super("Transpose(A^T)");
    }

    @Override
    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null;
    }

    @Override
    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] transposed = new double[input.getCols()][input.getRows()];
        for (int row = 0; row < input.getRows(); row++) {
            for (int column = 0; column < input.getCols(); column++) {
                transposed[column][row] = input.getElement(row, column);
            }
        }
        return new EncapsulatedMatrix(transposed);
    }
}

final class DiagonalShiftOperator extends AbstractMatrixOperator {
    private final double lambda;

    public DiagonalShiftOperator(double lambda) {
        super(String.format(Locale.US, "DiagonalShift(%+.1f*I)", lambda));
        if (!Double.isFinite(lambda)) {
            throw new IllegalArgumentException("Зсув діагоналі має бути скінченним числом");
        }
        this.lambda = lambda;
    }

    @Override
    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null && input.isSquare();
    }

    @Override
    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] shifted = input.getGridCopy();
        for (int i = 0; i < shifted.length; i++) {
            shifted[i][i] += lambda;
        }
        return new EncapsulatedMatrix(shifted);
    }
}

final class MultiplyByMatrixOperator extends AbstractMatrixOperator {
    private final EncapsulatedMatrix rightMatrix;

    public MultiplyByMatrixOperator(EncapsulatedMatrix rightMatrix) {
        super("Multiply(A*B)");
        if (rightMatrix == null) {
            throw new IllegalArgumentException("Права матриця не може бути null");
        }
        this.rightMatrix = rightMatrix;
    }

    @Override
    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null && input.getCols() == rightMatrix.getRows();
    }

    @Override
    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] product = new double[input.getRows()][rightMatrix.getCols()];
        for (int row = 0; row < input.getRows(); row++) {
            for (int column = 0; column < rightMatrix.getCols(); column++) {
                for (int k = 0; k < input.getCols(); k++) {
                    product[row][column] += input.getElement(row, k) * rightMatrix.getElement(k, column);
                }
            }
        }
        return new EncapsulatedMatrix(product);
    }
}

final class MatrixPipeline {
    private final String pipelineName;
    private final AbstractMatrixOperator[] stages;
    private int stageCount;

    public MatrixPipeline(String pipelineName) {
        this(pipelineName, 8);
    }

    public MatrixPipeline(String pipelineName, int capacity) {
        if (pipelineName == null || pipelineName.isBlank() || capacity <= 0) {
            throw new IllegalArgumentException("Некоректні параметри конвеєра");
        }
        this.pipelineName = pipelineName.trim();
        this.stages = new AbstractMatrixOperator[capacity];
    }

    public void addStage(AbstractMatrixOperator operator) {
        if (operator == null) {
            throw new IllegalArgumentException("Етап конвеєра не може бути null");
        }
        if (stageCount >= stages.length) {
            throw new IllegalStateException("У конвеєрі немає вільних місць");
        }
        stages[stageCount++] = operator;
    }

    public EncapsulatedMatrix runPipeline(EncapsulatedMatrix initial) {
        EncapsulatedMatrix current = initial;
        System.out.println("\n[КОНВЕЄР: " + pipelineName + "]");
        for (int i = 0; i < stageCount; i++) {
            AbstractMatrixOperator operator = stages[i];
            EncapsulatedMatrix before = current;
            current = operator.executeSafely(current);
            if (current == null) {
                return null;
            }
            String status = current == before ? "пропущено" : "виконано успішно";
            System.out.println("---> Етап " + (i + 1) + ": Оператор '"
                    + operator.getOperatorName() + "' " + status + ":");
            System.out.println(current);
        }
        return current;
    }
}
