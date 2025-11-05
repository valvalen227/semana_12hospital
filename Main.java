package org.example;

import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        TriageSystem triage = new TriageSystem();
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        System.out.println("Sistema de Triage - Sala de Urgencias");

        while (running) {
            System.out.println();
            System.out.println("Seleccione una opción:");
            System.out.println("1) Registrar paciente");
            System.out.println("2) Ver siguiente paciente");
            System.out.println("3) Atender siguiente");
            System.out.println("4) Deshacer última atención");
            System.out.println("5) Mostrar contadores por prioridad");
            System.out.println("6) Reporte (atendidos y en espera)");
            System.out.println("7) Listar en espera");
            System.out.println("0) Salir");
            System.out.print("Opción: ");

            String opt = sc.nextLine().trim();
            System.out.println();

            try {
                switch (opt) {
                    case "1":
                        System.out.print("Nombre del paciente: ");
                        String nombre = sc.nextLine().trim();
                        System.out.print("Prioridad (1=rojo, 2=amarillo, 3=verde): ");
                        int pr = Integer.parseInt(sc.nextLine().trim());
                        boolean ok = triage.registrarPaciente(nombre, pr);
                        if (ok) System.out.println("Paciente registrado.");
                        else System.out.println("Prioridad inválida. Use 1, 2 o 3.");
                        break;
                    case "2":
                        Patient siguiente = triage.verSiguiente();
                        if (siguiente == null) System.out.println("No hay pacientes en espera.");
                        else System.out.println("Siguiente: " + siguiente);
                        break;
                    case "3":
                        Patient atendido = triage.atender();
                        if (atendido == null) System.out.println("No hay pacientes para atender.");
                        else System.out.println("Atendido: " + atendido);
                        break;
                    case "4":
                        boolean deshecho = triage.deshacerUltimaAtencion();
                        if (deshecho) System.out.println("Se reinsertó el último atendido en la espera.");
                        else System.out.println("No hay historial para deshacer.");
                        break;
                    case "5":
                        triage.mostrarContadores();
                        break;
                    case "6":
                        triage.reporteSimple();
                        break;
                    case "7":
                        triage.listarEnEspera();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada numérica inválida.");
            }
        }

        sc.close();
        System.out.println("Saliendo. Hasta luego.");
    }
}

class Patient {
    private static long COUNTER = 0;
    private final String nombre;
    private final int prioridad; // 1 rojo, 2 amarillo, 3 verde
    private final long llegadaOrder;

    public Patient(String nombre, int prioridad) {
        this.nombre = nombre;
        this.prioridad = prioridad;
        this.llegadaOrder = ++COUNTER; // garantiza orden de llegada
    }

    public String getNombre() { return nombre; }
    public int getPrioridad() { return prioridad; }
    public long getLlegadaOrder() { return llegadaOrder; }

    @Override
    public String toString() {
        String p = switch (prioridad) {
            case 1 -> "Rojo(1)";
            case 2 -> "Amarillo(2)";
            default -> "Verde(3)";
        };
        return nombre + " - " + p + " - llegada#" + llegadaOrder;
    }
}

class TriageSystem {
    private final PriorityQueue<Patient> espera;
    private final Deque<Patient> historialAtendidos; // pila para deshacer
    private final List<Patient> atendidos;
    private final int[] contadores; // índices 1..3 usados

    public TriageSystem() {
        Comparator<Patient> cmp = Comparator
                .comparingInt(Patient::getPrioridad)
                .thenComparingLong(Patient::getLlegadaOrder);
        this.espera = new PriorityQueue<>(cmp);
        this.historialAtendidos = new ArrayDeque<>();
        this.atendidos = new ArrayList<>();
        this.contadores = new int[4];
    }

    public boolean registrarPaciente(String nombre, int prioridad) {
        if (prioridad < 1 || prioridad > 3) return false;
        Patient p = new Patient(nombre, prioridad);
        espera.add(p);
        contadores[prioridad]++;
        return true;
    }

    public Patient verSiguiente() {
        return espera.peek();
    }

    public Patient atender() {
        Patient p = espera.poll();
        if (p == null) return null;
        contadores[p.getPrioridad()]--;
        atendidos.add(p);
        historialAtendidos.push(p);
        return p;
    }

    public boolean deshacerUltimaAtencion() {
        if (historialAtendidos.isEmpty()) return false;
        Patient p = historialAtendidos.pop();
        // eliminar de la lista de atendidos la última ocurrencia igual al paciente
        for (int i = atendidos.size() - 1; i >= 0; i--) {
            if (atendidos.get(i) == p) { // referencia exacta
                atendidos.remove(i);
                break;
            }
        }
        espera.add(p);
        contadores[p.getPrioridad()]++;
        return true;
    }

    public void mostrarContadores() {
        System.out.println("Contadores en espera:");
        System.out.println("Rojo (1): " + contadores[1]);
        System.out.println("Amarillo (2): " + contadores[2]);
        System.out.println("Verde (3): " + contadores[3]);
    }

    public void reporteSimple() {
        System.out.println("--- Reporte simple ---");
        System.out.println("Atendidos (orden atendidos):");
        if (atendidos.isEmpty()) System.out.println("  (ninguno)");
        else {
            for (Patient p : atendidos) System.out.println("  " + p);
        }
        System.out.println();
        System.out.println("En espera (siguiente primero):");
        if (espera.isEmpty()) System.out.println("  (ninguno)");
        else {
            List<Patient> copia = new ArrayList<>(espera);
            copia.sort(Comparator
                    .comparingInt(Patient::getPrioridad)
                    .thenComparingLong(Patient::getLlegadaOrder));
            for (Patient p : copia) System.out.println("  " + p);
        }
        System.out.println("--- Fin reporte ---");
    }

    public void listarEnEspera() {
        System.out.println("Pacientes en espera (siguiente primero):");
        if (espera.isEmpty()) System.out.println("  (ninguno)");
        else {
            List<Patient> copia = new ArrayList<>(espera);
            copia.sort(Comparator
                    .comparingInt(Patient::getPrioridad)
                    .thenComparingLong(Patient::getLlegadaOrder));
            for (Patient p : copia) System.out.println("  " + p);
        }
    }
}