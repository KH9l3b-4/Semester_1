package practice08;

/**
 * Завдання 4: Трирівнева ієрархія матриць та розв'язувач СЛАР.
 * Matrix2D -> SquareMatrix -> CramerMatrixSolver
 */

public class Task4MatrixHierarchy {

    public static void main(String[] args) {
        System.out.println("================ ІЄРАРХІЯ МАТРИЦЬ ТА СЛАР ================");

        System.out.println("--- 1. Квадратна матриця 3x3 (SquareMatrix) ---");
        SquareMatrix square = new SquareMatrix(new double[][]{
                {2, 1, 0},
                {1, 3, 1},
                {0, 1, 2}
        });
        System.out.println(square);

        System.out.println();
        System.out.println("--- 2. Розв'язувач системи Крамера (CramerMatrixSolver 2x2) ---");
        CramerMatrixSolver solver2 = new CramerMatrixSolver(
                new double[][]{
                        {2, 3},
                        {4, -1}
                },
                new double[]{8, 2}
        );
        System.out.println(solver2);

        System.out.println();
        System.out.println("--- 3. Розв'язувач системи Крамера (CramerMatrixSolver 3x3) ---");
        CramerMatrixSolver solver3 = new CramerMatrixSolver(
                new double[][]{
                        {1, 1, 1},
                        {2, -1, 1},
                        {1, 2, -1}
                },
                new double[]{6, 3, 2}
        );
        System.out.println(solver3);

    }
}

/** Рівень 1: прямокутна матриця M x N. */
class Matrix2D {
    protected double[][] data;
    private int rows;
    private int cols;

    public Matrix2D(double[][] source) {
        if (source == null || source.length == 0 || source[0] == null || source[0].length == 0) {
            throw new IllegalArgumentException("Матриця не може бути null або порожньою!");
        }
        this.rows = source.length;
        this.cols = source[0].length;
        this.data = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            if (source[i] == null || source[i].length != cols) {
                throw new IllegalArgumentException("Усі рядки матриці повинні мати однакову довжину!");
            }
            System.arraycopy(source[i], 0, this.data[i], 0, cols); // глибока копія
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    private void checkIndexes(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            throw new IndexOutOfBoundsException(
                    "Індекс [" + r + "][" + c + "] поза межами матриці " + rows + "x" + cols);
        }
    }

    public double getElement(int r, int c) {
        checkIndexes(r, c);
        return data[r][c];
    }

    public void setElement(int r, int c, double val) {
        checkIndexes(r, c);
        data[r][c] = val;
    }

    public double getSum() {
        double sum = 0.0;
        for (double[] row : data) {
            for (double v : row) {
                sum += v;
            }
        }
        return sum;
    }

    public double getMaxElement() {
        double max = data[0][0];
        for (double[] row : data) {
            for (double v : row) {
                if (v > max) {
                    max = v;
                }
            }
        }
        return max;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            sb.append("[");
            for (int j = 0; j < cols; j++) {
                if (j > 0) {
                    sb.append(" ");
                }
                sb.append(String.format("%7.2f", data[i][j]));
            }
            sb.append(" ]");
            if (i < rows - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}

/** Рівень 2: квадратна матриця N x N. */
class SquareMatrix extends Matrix2D {

    public SquareMatrix(double[][] source) {
        super(source);
        if (getRows() != getCols()) {
            System.out.println(" Увага: матриця " + getRows() + "x" + getCols()
                    + " не є квадратною!");
        }
    }

    public int getDimension() {
        return getRows();
    }

    public double getTrace() {
        double trace = 0.0;
        int n = Math.min(getRows(), getCols());
        for (int i = 0; i < n; i++) {
            trace += data[i][i];
        }
        return trace;
    }

    public boolean isSymmetric() {
        if (getRows() != getCols()) {
            return false;
        }
        for (int i = 0; i < getRows(); i++) {
            for (int j = i + 1; j < getCols(); j++) {
                if (data[i][j] != data[j][i]) {
                    return false;
                }
            }
        }
        return true;
    }

    public double getDeterminant() {
        if (getRows() != getCols()) {
            return 0.0;
        }
        if (getRows() == 2) {
            return data[0][0] * data[1][1] - data[0][1] * data[1][0];
        }
        if (getRows() == 3) {
            // Правило трикутників (Саррюса)
            return data[0][0] * data[1][1] * data[2][2]
                    + data[0][1] * data[1][2] * data[2][0]
                    + data[0][2] * data[1][0] * data[2][1]
                    - data[0][2] * data[1][1] * data[2][0]
                    - data[0][0] * data[1][2] * data[2][1]
                    - data[0][1] * data[1][0] * data[2][2];
        }
        return 0.0;
    }

    @Override
    public String toString() {
        return super.toString() + "\n"
                + String.format("Характеристики SquareMatrix: Розмір = %dx%d | Слід (Trace) = %.2f"
                        + " | Симетрична = %b | det(A) = %.2f",
                getRows(), getCols(), getTrace(), isSymmetric(), getDeterminant());
    }
}

/** Рівень 3: матриця коефіцієнтів СЛАР зі стовпчиком вільних членів; розв'язує методом Крамера. */
class CramerMatrixSolver extends SquareMatrix {
    private static final double EPS = 1e-9;
    private double[] freeTerms;

    public CramerMatrixSolver(double[][] coefficients, double[] freeTerms) {
        super(coefficients);
        if (freeTerms == null || freeTerms.length != getRows()) {
            throw new IllegalArgumentException(
                    "Кількість вільних членів має дорівнювати кількості рівнянь (" + getRows() + ")!");
        }
        this.freeTerms = new double[freeTerms.length];
        System.arraycopy(freeTerms, 0, this.freeTerms, 0, freeTerms.length);
    }

    /** Обчислення коренів без виводу в консоль; null — якщо єдиного розв'язку немає. */
    private double[] computeRoots() {
        int n = getDimension();
        if (getRows() != getCols() || (n != 2 && n != 3)) {
            return null;
        }
        double delta = getDeterminant();
        if (Math.abs(delta) < EPS) {
            return null;
        }
        double[] roots = new double[n];
        for (int col = 0; col < n; col++) {
            double[][] modified = new double[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    modified[i][j] = (j == col) ? freeTerms[i] : data[i][j];
                }
            }
            roots[col] = new SquareMatrix(modified).getDeterminant() / delta;
        }
        return roots;
    }

    public double[] solve() {
        double[] roots = computeRoots();
        if (roots == null) {
            System.out.println("Єдиного розв'язку немає: det(A) = 0 або непідтримувана розмірність системи.");
            return new double[0];
        }
        return roots;
    }

    private boolean verify(double[] roots) {
        for (int i = 0; i < getRows(); i++) {
            double sum = 0.0;
            for (int j = 0; j < getCols(); j++) {
                sum += data[i][j] * roots[j];
            }
            if (Math.abs(sum - freeTerms[i]) > 1e-6) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Розширена матриця системи [A | B]:\n");
        for (int i = 0; i < getRows(); i++) {
            sb.append("[");
            for (int j = 0; j < getCols(); j++) {
                if (j > 0) {
                    sb.append(" ");
                }
                sb.append(String.format("%7.2f", data[i][j]));
            }
            sb.append(String.format("  |%7.2f ]", freeTerms[i])).append("\n");
        }
        sb.append(String.format("Головний визначник det(A) = %.2f%n", getDeterminant()));

        double[] roots = computeRoots();
        if (roots == null) {
            sb.append("Єдиного розв'язку немає (det(A) = 0 або непідтримувана розмірність).");
        } else {
            sb.append("Розв'язок системи: ");
            for (int i = 0; i < roots.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(String.format("x%d = %.2f", i + 1, roots[i]));
            }
            sb.append(verify(roots) ? " (Перевірка пройдена!)" : " (Перевірка НЕ пройдена!)");
        }
        return sb.toString();
    }
}