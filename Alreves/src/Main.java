
public class Main {

    public static void main(String[] args) {
        int[] numeros = {5, 12, 7, 20, 33, 8, 15, 27, 40, 3};

        System.out.print("Arreglo original: ");
        mostrarArreglo(numeros);

        invertirArreglo(numeros);

        System.out.print("Arreglo invertido: ");
        mostrarArreglo(numeros);

        imprimirResultadoBusqueda(numeros, 20);
        imprimirResultadoBusqueda(numeros, 99);
    }

    public static void mostrarArreglo(int[] arreglo) {
        for (int i = 0; i < arreglo.length; i++) {
            System.out.print(arreglo[i]);
            if (i < arreglo.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println();
    }

    public static void invertirArreglo(int[] arreglo) {
        int izquierda = 0;
        int derecha = arreglo.length - 1;

        while (izquierda < derecha) {
            int temp = arreglo[izquierda];
            arreglo[izquierda] = arreglo[derecha];
            arreglo[derecha] = temp;

            izquierda++;
            derecha--;
        }
    }

    public static int buscarNumero(int[] arreglo, int objetivo) {
        for (int i = 0; i < arreglo.length; i++) {
            if (arreglo[i] == objetivo) {
                return i + 1;
            }
        }
        return -1;
    }

    private static void imprimirResultadoBusqueda(int[] arreglo, int objetivo) {
        int posicion = buscarNumero(arreglo, objetivo);
        if (posicion != -1) {
            System.out.println("El " + objetivo + " quedó en la posición " + posicion);
        } else {
            System.out.println("El " + objetivo + " no está en el arreglo (" + posicion + ")");
        }
    }
}