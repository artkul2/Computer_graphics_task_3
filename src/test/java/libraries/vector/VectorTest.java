package libraries.vector;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VectorTest {

    // Дельта (точность) для сравнения чисел с плавающей точкой (double)
    private static final double EPSILON = 1e-9;

    @Nested
    @DisplayName("Тестирование конструкторов и валидации")
    class ConstructorsTest {

        @Test
        @DisplayName("Инициализация по размеру должна заполнять вектор нулями")
        void constructorWithSize_CreatesZeroVector() {
            Vector vector = new Vector(3);
            assertEquals(3, vector.size());
            assertEquals(0.0, vector.get_value(0), EPSILON);
            assertEquals(0.0, vector.get_value(1), EPSILON);
            assertEquals(0.0, vector.get_value(2), EPSILON);
        }

        @Test
        @DisplayName("Создание пустого вектора должно выбрасывать исключение")
        void constructorWithZeroSize_ThrowsIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class, () -> new Vector(0));
            assertThrows(IllegalArgumentException.class, () -> new Vector(new double[0]));
            assertThrows(IllegalArgumentException.class, () -> new Vector((double[]) null));
        }

        @Test
        @DisplayName("Конструктор копирования должен изолировать внутренний массив")
        void copyConstructor_DeepCopiesCoordinates() {
            Vector original = new Vector(new double[]{1.0, 2.0});
            Vector copy = new Vector(original);

            copy.set_value(0, 99.0);

            // Значение в оригинальном векторе не должно измениться
            assertEquals(1.0, original.get_value(0), EPSILON);
        }
    }

    @Nested
    @DisplayName("Тестирование нестатических операций (модификация состояния)")
    class InstanceMethodsTest {

        @Test
        @DisplayName("Умножение вектора на константу")
        void multiplyVectorOnConst_UpdatesCoordinates() {
            Vector vector = new Vector(new double[]{1.0, -2.5, 4.0});
            vector.multiply_vector_on_const(2.0);

            assertArrayEquals(new double[]{2.0, -5.0, 8.0}, vector.get_array(), EPSILON);
        }

        @Test
        @DisplayName("Деление вектора на ноль должно приводить к ошибке")
        void divideVectorByZero_ThrowsException() {
            Vector vector = new Vector(new double[]{1.0, 2.0});
            assertThrows(IllegalArgumentException.class, () -> vector.divide_vector_on_const(0));
        }

        @Test
        @DisplayName("Сложение векторов одинаковой длины")
        void addVector_WithSameSize_ModifiesOriginal() {
            Vector v1 = new Vector(new double[]{1.0, 2.0});
            Vector v2 = new Vector(new double[]{3.0, 4.0});

            v1.add_vector(v2);

            assertArrayEquals(new double[]{4.0, 6.0}, v1.get_array(), EPSILON);
        }

        @Test
        @DisplayName("Сложение векторов разной длины должно выбрасывать исключение")
        void addVector_WithDifferentSize_ThrowsException() {
            Vector v1 = new Vector(2);
            Vector v2 = new Vector(3);
            assertThrows(IllegalArgumentException.class, () -> v1.add_vector(v2));
        }

        @Test
        @DisplayName("Вычисление длины вектора")
        void length_ReturnsCorrectEuclideanNorm() {
            Vector vector = new Vector(new double[]{3.0, 4.0});
            assertEquals(5.0, vector.length(), EPSILON);
        }

        @Test
        @DisplayName("Нормализация изменяемого вектора")
        void normalize_OnInstance_UpdatesToUnitLength() {
            Vector vector = new Vector(new double[]{0.0, 4.0, 0.0});
            vector.normalize();

            assertEquals(1.0, vector.length(), EPSILON);
            assertArrayEquals(new double[]{0.0, 1.0, 0.0}, vector.get_array(), EPSILON);
        }
    }

    @Nested
    @DisplayName("Тестирование статических операций")
    class StaticMethodsTest {

        @Test
        @DisplayName("Статическое сложение двух векторов")
        void sumOfVectors_ReturnsNewCorrectVector() {
            Vector v1 = new Vector(new double[]{1.0, 5.0});
            Vector v2 = new Vector(new double[]{2.0, -1.0});

            Vector result = Vector.sum_of_vectors(v1, v2);

            assertArrayEquals(new double[]{3.0, 4.0}, result.get_array(), EPSILON);
            // Проверяем, что исходные векторы не изменились
            assertArrayEquals(new double[]{1.0, 5.0}, v1.get_array(), EPSILON);
        }

        @Test
        @DisplayName("Статическое скалярное произведение")
        void scalarMultiplication_ReturnsCorrectDotProduct() {
            Vector v1 = new Vector(new double[]{1.0, 3.0, -5.0});
            Vector v2 = new Vector(new double[]{4.0, -2.0, -1.0});

            // 1*4 + 3*(-2) + (-5)*(-1) = 4 - 6 + 5 = 3
            double dotProduct = Vector.scalar_multiplication_of_vectors(v1, v2);

            assertEquals(3.0, dotProduct, EPSILON);
        }

        @Test
        @DisplayName("Статическое векторное произведение в 3D")
        void vectorMultiplication_ReturnsCorrectCrossProduct() {
            Vector e1 = new Vector(new double[]{1.0, 0.0, 0.0}); // Орт i
            Vector e2 = new Vector(new double[]{0.0, 1.0, 0.0}); // Орт j

            // [i x j] должно дать орт k (0, 0, 1)
            Vector result = Vector.vector_multiplication_of_vectors(e1, e2);

            assertArrayEquals(new double[]{0.0, 0.0, 1.0}, result.get_array(), EPSILON);
        }

        @Test
        @DisplayName("Векторное произведение для не-3D векторов должно приводить к исключению")
        void vectorMultiplication_WithInvalidSize_ThrowsException() {
            Vector v1 = new Vector(2);
            Vector v2 = new Vector(2);
            assertThrows(IllegalArgumentException.class, () -> Vector.vector_multiplication_of_vectors(v1, v2));
        }
    }
}