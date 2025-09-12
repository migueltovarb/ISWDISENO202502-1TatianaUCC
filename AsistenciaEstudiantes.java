package paquetePrimerProyecto;
import java.util.Scanner;

public class AsistenciaEstudiantes {

    static final int DIAS_SEMANA = 5;
    static final int NUM_ESTUDIANTES = 4;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String[] nombres = new String[NUM_ESTUDIANTES];
        String[][] asistencia = new String[NUM_ESTUDIANTES][DIAS_SEMANA];

        boolean salir = false;

        System.out.println("Ingresa los nombres de los " + NUM_ESTUDIANTES + " estudiantes");

        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            System.out.print("Nombre del estudiante " + (i + 1) + ": ");
            nombres[i] = sc.nextLine();
        }

        while (!salir) {
            System.out.println("\nMenu");
            System.out.println("1. Ver asistencia por estudiante.");
            System.out.println("2. Ver resumen.");
            System.out.println("3. Registrar nueva asistencia.");
            System.out.println("4. Salir");
            System.out.print("Elige alguna opción: ");
            int opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    for (int i = 0; i < NUM_ESTUDIANTES; i++) {
                        System.out.print((i + 1) + ". " + nombres[i]);
                        for (int j = 0; j < DIAS_SEMANA; j++) {
                            System.out.print(asistencia[i][j] + " ");
                        }
                        System.out.println();
                    }
                    break;

                case 2:
                    for (int i = 0; i < NUM_ESTUDIANTES; i++) {
                        int totalP = 0;
                        for (int j = 0; j < DIAS_SEMANA; j++) {
                            if ("P".equals(asistencia[i][j])) totalP++;
                        }
                        System.out.println(nombres[i] + " asistió " + totalP + "/" + DIAS_SEMANA);
                    }
                    break;

                case 3:
                    for (int i = 0; i < NUM_ESTUDIANTES; i++) {
                        System.out.println("Estudiante: " + nombres[i]);
                        for (int j = 0; j < DIAS_SEMANA; j++) {
                            System.out.print("Día  " + (j + 1) + " Ingrese P para presente o A para ausente: ");
                            asistencia[i][j] = sc.nextLine();
                        }
                    }
                    break;

                case 4:
                    salir = true;
                    System.out.println("El programa ha finalizado.");
                    break;
            }
        }

        sc.close();
    }
}

