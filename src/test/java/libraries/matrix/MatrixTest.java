package libraries.matrix;

import libraries.vector.Vector;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatrixTest {

    private static final double EPSILON = 1e-9;

    @Nested
    @DisplayName("Тестирование создания и валидации")
    class InitializationTest {

        @Test
        @DisplayName("Инициализация по размеру создает нулевую квадратную матрицу")
        void constructorWithSize_CreatesZeroSquareMatrix() {
            Matrix m = new Matrix(2);
            assertEquals(2, m.size());
            assertEquals(0.0, m.get_value(0, 0), EPSILON);
            assertEquals(0.0, m.get_value(1, 1), EPSILON);
        }

        @Test
        @DisplayName("Создание неквадратной матрицы должно выбрасывать исключение")
        void nonSquareArray_ThrowsIllegalArgumentException() {
            double[][] badArray = {
                    {1.0, 2.0, 3.0},
                    {4.0, 5.0, 6.0} // Размер 2x3 вместо квадратного
            };
            assertThrows(IllegalArgumentException.class, () -> new Matrix(badArray));
        }

        @Test
        @DisplayName("Статический метод фабрики создает корректную единичную матрицу")
        void createIdentityMatrix_FillsDiagonalWithOnes() {
            Matrix identity = Matrix.create_identity_matrix(3);

            assertEquals(1.0, identity.get_value(0, 0), EPSILON);
            assertEquals(1.0, identity.get_value(1, 1), EPSILON);
            assertEquals(1.0, identity.get_value(2, 2), EPSILON);

            assertEquals(0.0, identity.get_value(0, 1), EPSILON);
            assertEquals(0.0, identity.get_value(2, 0), EPSILON);
        }
    }

    @Nested
    @DisplayName("Тестирование арифметики матриц и изменения состояния")
    class InstanceMethodsTest {

        @Test
        @DisplayName("Сложение матриц одинакового размера модифицирует оригинал")
        void addMatrix_WithSameSize_ModifiesOriginal() {
            Matrix m1 = new Matrix(new double[][]{{1, 2}, {3, 4}});
            Matrix m2 = new Matrix(new double[][]{{5, 6}, {7, 8}});

            m1.add_matrix(m2);

            assertEquals(6.0, m1.get_value(0, 0), EPSILON);
            assertEquals(8.0, m1.get_value(0, 1), EPSILON);
            assertEquals(10.0, m1.get_value(1, 0), EPSILON);
            assertEquals(12.0, m1.get_value(1, 1), EPSILON);
        }

        @Test
        @DisplayName("Попытка сложения матриц разных размеров приводит к исключению")
        void addMatrix_WithDifferentSizes_ThrowsException() {
            Matrix m1 = new Matrix(2);
            Matrix m2 = new Matrix(3);
            assertThrows(IllegalArgumentException.class, () -> m1.add_matrix(m2));
        }

        @Test
        @DisplayName("Транспонирование матрицы относительно главной диагонали")
        void transpose_SwapsRowsAndColumns() {
            Matrix m = new Matrix(new double[][]{
                    {1, 2, 3},
                    {4, 5, 6},
                    {7, 8, 9}
            });

            m.transpose();

            double[][] expected = {
                    {1, 4, 7},
                    {2, 5, 8},
                    {3, 6, 9}
            };
            assertArrayEquals(expected[0], m.get_array()[0], EPSILON);
            assertArrayEquals(expected[1], m.get_array()[1], EPSILON);
            assertArrayEquals(expected[2], m.get_array()[2], EPSILON);
        }
    }

    @Nested
    @DisplayName("Тестирование статических операций умножения")
    class MultiplicationTest {

        @Test
        @DisplayName("Умножение матрицы на вектор")
        void multiplicationOfMatrixAndVector_ReturnsCorrectVector() {
            Matrix m = new Matrix(new double[][]{
                    {1, 2},
                    {3, 4}
            });
            Vector v = new Vector(new double[]{5, 6});

            // Результат: [1*5 + 2*6, 3*5 + 4*6] = [17, 39]
            Vector result = Matrix.multiplication_of_matrix_and_vector(m, v);

            assertEquals(2, result.size());
            assertEquals(17.0, result.get_value(0), EPSILON);
            assertEquals(39.0, result.get_value(1), EPSILON);
        }

        @Test
        @DisplayName("Перемножение двух квадратных матриц")
        void multiplicationOfMatrices_ReturnsCorrectMatrixProduct() {
            Matrix m1 = new Matrix(new double[][]{{1, 2}, {3, 4}});
            Matrix m2 = new Matrix(new double[][]{{2, 0}, {1, 2}});

            // [1*2 + 2*1, 1*0 + 2*2] = [4, 4]
            // [3*2 + 4*1, 3*0 + 4*2] = [10, 8]
            Matrix result = Matrix.multiplication_of_matrices(m1, m2);

            assertEquals(4.0, result.get_value(0, 0), EPSILON);
            assertEquals(4.0, result.get_value(0, 1), EPSILON);
            assertEquals(10.0, result.get_value(1, 0), EPSILON);
            assertEquals(8.0, result.get_value(1, 1), EPSILON);
        }
    }

    @Nested
    @DisplayName("Тестирование высшей математики (Детерминант, Алг. дополнения, Обратная матрица)")
    class AdvancedMathTest {

        @Test
        @DisplayName("Вычисление определителя (детерминанта) для матриц 1x1, 2x2 и 3x3")
        void getDeterminant_ReturnsCorrectValue() {
            // Матрица 1x1
            Matrix m1 = new Matrix(new double[][]{{5.5}});
            assertEquals(5.5, Matrix.get_determinant(m1), EPSILON);

            // Матрица 2x2
            Matrix m2 = new Matrix(new double[][]{{4, 3}, {3, 2}}); // 4*2 - 3*3 = -1
            assertEquals(-1.0, Matrix.get_determinant(m2), EPSILON);

            // Матрица 3x3
            Matrix m3 = new Matrix(new double[][]{
                    {1, 2, 3},
                    {0, 1, 4},
                    {5, 6, 0}
            }); // 1*(0-24) - 2*(0-20) + 3*(0-5) = -24 + 40 - 15 = 1
            assertEquals(1.0, Matrix.get_determinant(m3), EPSILON);
        }

        @Test
        @DisplayName("Вычисление алгебраического дополнения элемента")
        void getAlgebraicComplement_ReturnsCorrectValue() {
            Matrix m = new Matrix(new double[][]{
                    {1, 2, 3},
                    {0, 4, 5},
                    {1, 0, 6}
            });
            // Для элемента (0,1) значение = 2. Минор состоит из {{0,5},{1,6}}, его det = -5.
            // Алгебраическое дополнение: (-1)^(0+1) * (-5) = 5
            double comp = Matrix.get_algebraic_complement(m, 0, 1);
            assertEquals(5.0, comp, EPSILON);
        }

        @Test
        @DisplayName("Поиск обратной матрицы для невырожденной матрицы")
        void getInverseMatrix_ReturnsCorrectInverse() {
            Matrix m = new Matrix(new double[][]{
                    {1, 2},
                    {3, 4}
            }); // det = -2

            Matrix inverse = Matrix.get_inverse_matrix(m);

            // Ожидаемая обратная матрица: {{-2, 1}, {1.5, -0.5}}
            assertEquals(-2.0, inverse.get_value(0, 0), EPSILON);
            assertEquals(1.0, inverse.get_value(0, 1), EPSILON);
            assertEquals(1.5, inverse.get_value(1, 0), EPSILON);
            assertEquals(-0.5, inverse.get_value(1, 1), EPSILON);
        }

        @Test
        @DisplayName("Попытка получить обратную матрицу при детерминанте равном 0 выбрасывает исключение")
        void getInverseMatrix_WithZeroDeterminant_ThrowsException() {
            Matrix degenerateMatrix = new Matrix(new double[][]{
                    {1, 2},
                    {2, 4} // Строки пропорциональны, det = 0
            });
            assertThrows(IllegalArgumentException.class, () -> Matrix.get_inverse_matrix(degenerateMatrix));
        }
    }
}
